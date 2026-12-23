package com.dyusov.core.data.repo

import com.dyusov.core.common.utils.GeneralError
import com.dyusov.core.common.utils.MyError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.data.fakes.FakeHabitCompletionDao
import com.dyusov.core.data.fakes.testHabitCompletion
import com.dyusov.core.data.fakes.testHabitCompletionDbModel
import com.dyusov.core.database.entity.HabitCompletionDbModel
import com.dyusov.core.model.HabitCompletion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.fail
import org.junit.Before
import org.junit.Test
import java.time.Instant
import java.util.TimeZone

@OptIn(ExperimentalCoroutinesApi::class)
class HabitCompletionRepositoryImplTest {

    private lateinit var dao: FakeHabitCompletionDao
    private lateinit var repository: HabitCompletionRepositoryImpl
    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        dao = FakeHabitCompletionDao()
        repository = HabitCompletionRepositoryImpl(dao)
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun `addCompletion inserts db model with id zero and exact habit and timestamp`() = runTest {
        repository.addCompletion(habitId = 7L, timestamp = 1_234_567L)

        assertEquals(
            listOf(HabitCompletionDbModel(0L, 7L, 1_234_567L)),
            dao.insertedCompletions,
        )
    }

    @Test
    fun `getCompletionsByHabitId maps emitted db completions to domain`() = runTest {
        dao.completionsFlowFor(7L).value = listOf(
            testHabitCompletionDbModel(id = 11L, habitId = 7L, timestamp = 1_700_000_100_000L),
        )
        val results = mutableListOf<MyResult<List<HabitCompletion>, MyError>>()

        backgroundScope.launch {
            repository.getCompletionsByHabitId(7L).collect { results.add(it) }
        }
        runCurrent()

        assertEquals(1, results.size)
        assertEquals(
            MyResult.Success(
                listOf(testHabitCompletion(id = 11L, habitId = 7L, timestamp = 1_700_000_100_000L)),
            ),
            results.single(),
        )
        assertEquals(listOf(7L), dao.getCompletionsByHabitIdCalls)

        dao.completionsFlowFor(7L).value = listOf(
            testHabitCompletionDbModel(id = 12L, habitId = 7L, timestamp = 1_700_000_200_000L),
        )
        runCurrent()

        assertEquals(2, results.size)
        assertEquals(
            MyResult.Success(
                listOf(testHabitCompletion(id = 12L, habitId = 7L, timestamp = 1_700_000_200_000L)),
            ),
            results[1],
        )
    }

    @Test
    fun `getCompletionsByDate passes start of day and next day start arguments`() = runTest {
        dao.allCompletionsByDateResult = listOf(
            testHabitCompletionDbModel(id = 11L, habitId = 7L, timestamp = 1_700_000_100_000L),
        )
        val date = LocalDate(2026, 3, 8)
        val expectedStart = Instant.parse("2026-03-08T00:00:00Z").toEpochMilli()
        val expectedEnd = Instant.parse("2026-03-09T00:00:00Z").toEpochMilli()

        val result = repository.getCompletionsByDate(date).first()

        assertEquals(listOf(expectedStart to expectedEnd), dao.getAllCompletionsByDateCalls)
        assertEquals(
            MyResult.Success(
                listOf(testHabitCompletion(id = 11L, habitId = 7L, timestamp = 1_700_000_100_000L)),
            ),
            result,
        )
    }

    @Test
    fun `countCompletionsInPeriod passes exact arguments and returns dao count`() = runTest {
        dao.countResult = 3

        val result = repository.countCompletionsInPeriod(
            habitId = 7L,
            startTimestamp = 111L,
            endTimestamp = 222L,
        )

        assertEquals(MyResult.Success(3), result)
        assertEquals(listOf(Triple(7L, 111L, 222L)), dao.countCalls)
    }

    @Test
    fun `countCompletionsInPeriod maps dao runtime exception to unknown error`() = runTest {
        dao.countException = RuntimeException("boom")

        val result = repository.countCompletionsInPeriod(
            habitId = 7L,
            startTimestamp = 111L,
            endTimestamp = 222L,
        )

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
        assertEquals(listOf(Triple(7L, 111L, 222L)), dao.countCalls)
    }

    @Test
    fun `countCompletionsInPeriod rethrows cancellation exception`() = runTest {
        dao.countException = CancellationException("cancelled")

        try {
            repository.countCompletionsInPeriod(
                habitId = 7L,
                startTimestamp = 111L,
                endTimestamp = 222L,
            )
            fail("Expected CancellationException")
        } catch (e: CancellationException) {
            assertEquals("cancelled", e.message)
        }
    }

    @Test
    fun `deleteCompletionById records exact completion id`() = runTest {
        repository.deleteCompletionById(9L)

        assertEquals(listOf(9L), dao.deletedCompletionIds)
    }

    @Test
    fun `deleteCompletionByHabitId records exact habit id`() = runTest {
        repository.deleteCompletionByHabitId(7L)

        assertEquals(listOf(7L), dao.deletedCompletionsByHabitId)
    }

    @Test
    fun `deleteCompletionByDate records habit and day range arguments`() = runTest {
        val date = LocalDate(2026, 3, 8)
        val expectedStart = Instant.parse("2026-03-08T00:00:00Z").toEpochMilli()
        val expectedEnd = Instant.parse("2026-03-09T00:00:00Z").toEpochMilli()

        repository.deleteCompletionByDate(habitId = 7L, date = date)

        assertEquals(listOf(Triple(7L, expectedStart, expectedEnd)), dao.deleteByDateCalls)
    }
}
