package com.dyusov.core.domain.tracking

import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.domain.fakes.FakeHabitCompletionRepository
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.LocalDate
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.TimeZone

class ToggleHabitCompletionOnDateUseCaseTest {

    private lateinit var originalTimeZone: TimeZone

    @Before
    fun setUp() {
        originalTimeZone = TimeZone.getDefault()
        TimeZone.setDefault(TimeZone.getTimeZone("UTC"))
    }

    @After
    fun tearDown() {
        TimeZone.setDefault(originalTimeZone)
    }

    @Test
    fun completedSuccessDeletesByDateOnly() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            isCompletedResult = MyResult.Success(true)
        }
        val useCase = ToggleHabitCompletionOnDateUseCase(repository)
        val date = LocalDate(2026, 3, 9)

        useCase(7L, date)

        assertEquals(listOf(7L to date), repository.deleteCompletionByDateCalls)
        assertTrue(repository.addCompletionCalls.isEmpty())
        assertEquals(listOf(7L to date), repository.isHabitCompletedOnDateCalls)
    }

    @Test
    fun notCompletedSuccessAddsAtStartOfDayOnly() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            isCompletedResult = MyResult.Success(false)
        }
        val useCase = ToggleHabitCompletionOnDateUseCase(repository)
        val date = LocalDate(2026, 3, 9)

        useCase(7L, date)

        assertEquals(listOf(7L to 1773014400000L), repository.addCompletionCalls)
        assertTrue(repository.deleteCompletionByDateCalls.isEmpty())
        assertEquals(listOf(7L to date), repository.isHabitCompletedOnDateCalls)
    }
}
