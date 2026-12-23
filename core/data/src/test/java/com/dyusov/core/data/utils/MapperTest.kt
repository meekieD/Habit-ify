package com.dyusov.core.data.utils

import com.dyusov.core.database.entity.HabitWithCompletionsDbModel
import com.dyusov.core.model.FrequencyType
import com.dyusov.core.model.HabitFrequency
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

class MapperTest {

    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("America/New_York"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `daily habit round trip preserves fields`() {
        val habit = com.dyusov.core.data.fakes.testHabit(
            id = 7L,
            name = "Read",
            description = "Read 10 pages",
            frequency = HabitFrequency.Daily,
            color = 0xFF112233.toInt(),
            createdAt = 1_700_000_000_000L,
            updatedAt = 1_700_000_060_000L,
            isCompletedToday = false,
        )

        val dbModel = habit.toDbModel()
        assertEquals(7L, dbModel.id)
        assertEquals("Read", dbModel.name)
        assertEquals("Read 10 pages", dbModel.description)
        assertEquals(FrequencyType.DAILY, dbModel.frequencyType)
        assertNull(dbModel.weeklyDays)
        assertNull(dbModel.monthlyDays)
        assertEquals(1_700_000_000_000L, dbModel.createdAt)
        assertEquals(1_700_000_060_000L, dbModel.updatedAt)
        assertTrue(dbModel.color.equals("FF112233", ignoreCase = true))

        val result = dbModel.toEntity()
        assertEquals(7L, result.id)
        assertEquals("Read", result.name)
        assertEquals("Read 10 pages", result.description)
        assertEquals(HabitFrequency.Daily, result.frequency)
        assertEquals(0xFF112233.toInt(), result.color)
        assertEquals(1_700_000_000_000L, result.createdAt)
        assertEquals(1_700_000_060_000L, result.updatedAt)
    }

    @Test
    fun `weekly habit round trip preserves weekdays`() {
        val habit = com.dyusov.core.data.fakes.testHabit(
            id = 8L,
            frequency = HabitFrequency.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)),
            isCompletedToday = false,
        )

        val dbModel = habit.toDbModel()
        assertEquals(FrequencyType.WEEKLY, dbModel.frequencyType)
        assertEquals(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY), dbModel.weeklyDays)
        assertNull(dbModel.monthlyDays)

        val result = dbModel.toEntity()
        assertEquals(8L, result.id)
        assertEquals("Read", result.name)
        assertEquals("Read 10 pages", result.description)
        assertEquals(HabitFrequency.Weekly(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)), result.frequency)
        assertEquals(0xFF112233.toInt(), result.color)
        assertEquals(1_700_000_000_000L, result.createdAt)
        assertEquals(1_700_000_060_000L, result.updatedAt)
    }

    @Test
    fun `custom habit round trip preserves days of month`() {
        val habit = com.dyusov.core.data.fakes.testHabit(
            id = 9L,
            frequency = HabitFrequency.Custom(setOf(5, 20)),
            isCompletedToday = false,
        )

        val dbModel = habit.toDbModel()
        assertEquals(FrequencyType.CUSTOM, dbModel.frequencyType)
        assertNull(dbModel.weeklyDays)
        assertEquals(setOf(5, 20), dbModel.monthlyDays)

        val result = dbModel.toEntity()
        assertEquals(9L, result.id)
        assertEquals(HabitFrequency.Custom(setOf(5, 20)), result.frequency)
    }

    @Test
    fun `valid non-default color is preserved through round trip`() {
        val habit = com.dyusov.core.data.fakes.testHabit(
            color = 0xFF010203.toInt(),
            isCompletedToday = false,
        )

        val result = habit.toDbModel().toEntity()

        assertEquals(0xFF010203.toInt(), result.color)
    }

    @Test
    fun `habit with completions mapping preserves ids and timestamps`() {
        val dbModel = HabitWithCompletionsDbModel(
            habit = com.dyusov.core.data.fakes.testHabitDbModel(id = 7L),
            completions = listOf(
                com.dyusov.core.data.fakes.testHabitCompletionDbModel(
                    id = 11L,
                    habitId = 7L,
                    timestamp = 1_700_000_100_000L,
                ),
                com.dyusov.core.data.fakes.testHabitCompletionDbModel(
                    id = 12L,
                    habitId = 7L,
                    timestamp = 1_700_000_200_000L,
                ),
            ),
        )

        val result = dbModel.toEntity()

        assertEquals(7L, result.habit.id)
        assertEquals("Read", result.habit.name)
        assertEquals(2, result.completions.size)
        assertEquals(11L, result.completions[0].id)
        assertEquals(7L, result.completions[0].habitId)
        assertEquals(1_700_000_100_000L, result.completions[0].timestamp)
        assertEquals(12L, result.completions[1].id)
        assertEquals(7L, result.completions[1].habitId)
        assertEquals(1_700_000_200_000L, result.completions[1].timestamp)
    }

    @Test
    fun `day timestamps span 23 hours on DST spring forward day in America New York`() {
        val date = LocalDate(2026, 3, 8)

        assertEquals(
            Instant.parse("2026-03-08T05:00:00Z").toEpochMilli(),
            date.toStartOfDayTimestamp(),
        )
        assertEquals(
            Instant.parse("2026-03-09T04:00:00Z").toEpochMilli(),
            date.toEndOfDayTimestamp(),
        )
    }
}
