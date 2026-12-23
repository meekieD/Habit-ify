package com.dyusov.core.domain.streak

import com.dyusov.core.domain.fakes.FakeDateTimeProvider
import com.dyusov.core.domain.fakes.testHabit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class DailyStreakCalculatorTest {

    private fun calculator(today: LocalDate) =
        StreakCalculator.DailyStreakCalculator(FakeDateTimeProvider(today, TimeZone.UTC))

    private val habit = testHabit()

    @Test
    fun todayYesterdayAndDayBeforeGiveCurrentAndBestThree() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(
            LocalDate(2026, 3, 7),
            LocalDate(2026, 3, 8),
            LocalDate(2026, 3, 9),
        )

        assertEquals(3, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(3, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun endingYesterdayStillCountsAsThree() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(
            LocalDate(2026, 3, 6),
            LocalDate(2026, 3, 7),
            LocalDate(2026, 3, 8),
        )

        assertEquals(3, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(3, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun gapYesterdayGivesCurrentAndBestOne() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(
            LocalDate(2026, 3, 7),
            LocalDate(2026, 3, 9),
        )

        assertEquals(1, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(1, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun currentTwoWithEarlierBestThree() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(
            LocalDate(2026, 3, 4),
            LocalDate(2026, 3, 5),
            LocalDate(2026, 3, 6),
            LocalDate(2026, 3, 8),
            LocalDate(2026, 3, 9),
        )

        assertEquals(2, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(3, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun emptyDatesGiveZeroAndZero() {
        val calc = calculator(LocalDate(2026, 3, 9))

        assertEquals(0, calc.calculate(emptySet(), habit, TimeZone.UTC))
        assertEquals(0, calc.calculateBest(emptySet(), habit, TimeZone.UTC))
    }

    @Test
    fun isolatedOldCompletionGivesCurrentZeroBestOne() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(LocalDate(2026, 3, 1))

        assertEquals(0, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(1, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun leapDaySequenceGivesThree() {
        val calc = calculator(LocalDate(2024, 3, 1))
        val dates = setOf(
            LocalDate(2024, 2, 28),
            LocalDate(2024, 2, 29),
            LocalDate(2024, 3, 1),
        )

        assertEquals(3, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(3, calc.calculateBest(dates, habit, TimeZone.UTC))
    }
}
