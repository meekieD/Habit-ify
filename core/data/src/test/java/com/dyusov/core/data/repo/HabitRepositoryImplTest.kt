package com.dyusov.core.data.repo

import com.dyusov.core.common.utils.GeneralError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.data.fakes.FakeHabitDao
import com.dyusov.core.data.fakes.testHabit
import com.dyusov.core.data.fakes.testHabitDbModel
import com.dyusov.core.data.fakes.testHabitCompletionDbModel
import com.dyusov.core.data.fakes.testHabitWithCompletionsDbModel
import com.dyusov.core.model.FrequencyType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HabitRepositoryImplTest {

    private lateinit var dao: FakeHabitDao
    private lateinit var repository: HabitRepositoryImpl

    @Before
    fun setUp() {
        dao = FakeHabitDao()
        repository = HabitRepositoryImpl(dao)
    }

    @Test
    fun `getAllHabits maps dao models to domain entities`() = runTest {
        dao.getAllHabitsResult = listOf(
            testHabitDbModel(id = 7L, name = "Read"),
            testHabitDbModel(id = 8L, name = "Run", description = null),
        )

        val result = repository.getAllHabits()

        assertEquals(
            MyResult.Success(
                listOf(
                    testHabit(id = 7L, name = "Read"),
                    testHabit(id = 8L, name = "Run", description = null),
                ),
            ),
            result,
        )
    }

    @Test
    fun `getAllHabits maps dao runtime exception to unknown error`() = runTest {
        dao.getAllHabitsException = RuntimeException("boom")

        val result = repository.getAllHabits()

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
    }

    @Test
    fun `getAllHabits rethrows cancellation exception`() = runTest {
        dao.getAllHabitsException = CancellationException("cancelled")

        try {
            repository.getAllHabits()
            fail("Expected CancellationException")
        } catch (e: CancellationException) {
            assertEquals("cancelled", e.message)
        }
    }

    @Test
    fun `upsertHabit captures mapped db model and returns generated row id`() = runTest {
        dao.upsertResult = 99L
        val habit = testHabit(
            id = 7L,
            name = "Read",
            description = "Read 10 pages",
            createdAt = 1_700_000_000_000L,
            updatedAt = 1_700_000_060_000L,
            color = 0xFF112233.toInt(),
        )

        val result = repository.upsertHabit(habit)

        assertEquals(MyResult.Success(99L), result)
        assertEquals(1, dao.upsertedHabits.size)
        val captured = dao.upsertedHabits.single()
        assertEquals(7L, captured.id)
        assertEquals("Read", captured.name)
        assertEquals("Read 10 pages", captured.description)
        assertEquals(FrequencyType.DAILY, captured.frequencyType)
        assertEquals(1_700_000_000_000L, captured.createdAt)
        assertEquals(1_700_000_060_000L, captured.updatedAt)
        assertTrue(captured.color.equals("FF112233", ignoreCase = true))
    }

    @Test
    fun `upsertHabit maps dao exception to unknown error`() = runTest {
        dao.upsertException = RuntimeException("boom")

        val result = repository.upsertHabit(testHabit())

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
    }

    @Test
    fun `getHabitById maps correct dao entity`() = runTest {
        dao.getHabitResult = testHabitDbModel(id = 8L, name = "Run", description = null)

        val result = repository.getHabitById(8L)

        assertEquals(MyResult.Success(testHabit(id = 8L, name = "Run", description = null)), result)
        assertEquals(listOf(8L), dao.getHabitCalls)
    }

    @Test
    fun `getHabitById maps dao exception to unknown error`() = runTest {
        dao.getHabitException = RuntimeException("boom")

        val result = repository.getHabitById(8L)

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
    }

    @Test
    fun `getAllHabitsWithCompletions emits mapped values from dao flow`() = runTest {
        val initial = listOf(
            testHabitWithCompletionsDbModel(
                habit = testHabitDbModel(id = 7L),
                completions = listOf(testHabitCompletionDbModel(id = 11L, habitId = 7L)),
            ),
        )
        val changed = listOf(
            testHabitWithCompletionsDbModel(
                habit = testHabitDbModel(id = 8L, name = "Run"),
                completions = emptyList(),
            ),
        )
        dao.habitsWithCompletionsFlow.value = initial
        val results = mutableListOf<MyResult<List<com.dyusov.core.model.HabitWithCompletions>, com.dyusov.core.common.utils.MyError>>()

        backgroundScope.launch {
            repository.getAllHabitsWithCompletions().collect { results.add(it) }
        }
        runCurrent()

        assertEquals(1, results.size)
        val first = results.single() as MyResult.Success
        assertEquals(1, first.data.size)
        assertEquals(7L, first.data[0].habit.id)
        assertEquals(listOf(11L), first.data[0].completions.map { it.id })

        dao.habitsWithCompletionsFlow.value = changed
        runCurrent()

        assertEquals(2, results.size)
        val second = results[1] as MyResult.Success
        assertEquals(1, second.data.size)
        assertEquals(8L, second.data[0].habit.id)
        assertEquals("Run", second.data[0].habit.name)
        assertTrue(second.data[0].completions.isEmpty())
    }

    @Test
    fun `getAllHabitsWithCompletionsInPeriod keeps start interior and end minus one completions`() = runTest {
        val startTimestamp = 1_000L
        val endTimestamp = 5_000L
        dao.habitsWithCompletionsFlow.value = listOf(
            testHabitWithCompletionsDbModel(
                habit = testHabitDbModel(id = 7L),
                completions = listOf(
                    testHabitCompletionDbModel(id = 1L, habitId = 7L, timestamp = 999L),
                    testHabitCompletionDbModel(id = 2L, habitId = 7L, timestamp = 1_000L),
                    testHabitCompletionDbModel(id = 3L, habitId = 7L, timestamp = 2_500L),
                    testHabitCompletionDbModel(id = 4L, habitId = 7L, timestamp = 4_999L),
                    testHabitCompletionDbModel(id = 5L, habitId = 7L, timestamp = 5_001L),
                ),
            ),
        )
        val results = mutableListOf<MyResult<List<com.dyusov.core.model.HabitWithCompletions>, com.dyusov.core.common.utils.MyError>>()

        backgroundScope.launch {
            repository.getAllHabitsWithCompletionsInPeriod(startTimestamp, endTimestamp).collect { results.add(it) }
        }
        runCurrent()

        assertEquals(1, results.size)
        val success = results.single() as MyResult.Success
        assertEquals(1, success.data.size)
        assertEquals(7L, success.data[0].habit.id)
        assertEquals(
            listOf(1_000L, 2_500L, 4_999L),
            success.data[0].completions.map { it.timestamp },
        )
        assertEquals(
            listOf(2L, 3L, 4L),
            success.data[0].completions.map { it.id },
        )
    }
}
