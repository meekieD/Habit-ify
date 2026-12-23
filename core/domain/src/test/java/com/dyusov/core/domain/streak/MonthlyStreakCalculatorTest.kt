package com.dyusov.core.domain.streak

import com.dyusov.core.common.datetime.minus
import com.dyusov.core.common.datetime.now
import com.dyusov.core.domain.fakes.FakeDateTimeProvider
import com.dyusov.core.domain.fakes.testHabit
import com.dyusov.core.model.HabitFrequency
import kotlinx.datetime.LocalDate
import kotlinx.datetime.Month
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class MonthlyStreakCalculatorTest {

    private fun calculator(today: LocalDate) =
        StreakCalculator.MonthlyStreakCalculator(FakeDateTimeProvider(today, TimeZone.UTC))

    private fun habit(days: Set<Int>) =
        testHabit(frequency = HabitFrequency.Custom(days))

    private fun date(month: YearMonth, day: Int) =
        LocalDate(month.year, month.month, day)

    private fun lastDayOf(month: YearMonth) = date(month, month.numberOfDays)

    private fun mostRecentMonthWith31Days(atOrBefore: YearMonth): YearMonth {
        var month = atOrBefore
        while (month.numberOfDays < 31) {
            month = month.minus(1)
        }
        return month
    }

    private fun mostRecentLeapMarch(atOrBefore: YearMonth): YearMonth {
        var march = atOrBefore
        while (march.month != Month.MARCH) {
            march = march.minus(1)
        }
        while (YearMonth(march.year, Month.FEBRUARY).numberOfDays != 29) {
            march = march.minus(12)
        }
        return march
    }

    @Test
    fun threeMonthsWithFinalFifthAndTwentiethGiveFour() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val previousMonth = currentMonth.minus(1)
        val twoMonthsAgo = currentMonth.minus(2)
        val calc = calculator(lastDayOf(currentMonth))
        val dates = setOf(
            date(twoMonthsAgo, 5),
            date(previousMonth, 5),
            date(previousMonth, 20),
            date(currentMonth, 5),
            date(currentMonth, 20),
        )

        assertEquals(4, calc.calculate(dates, habit(setOf(5, 20)), TimeZone.UTC))
        assertEquals(4, calc.calculateBest(dates, habit(setOf(5, 20)), TimeZone.UTC))
    }

    @Test
    fun missingTwentiethOfCurrentMonthGivesZeroCurrentBestTwo() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val previousMonth = currentMonth.minus(1)
        val twoMonthsAgo = currentMonth.minus(2)
        val calc = calculator(lastDayOf(currentMonth))
        val dates = setOf(
            date(twoMonthsAgo, 5),
            date(previousMonth, 5),
            date(previousMonth, 20),
            date(currentMonth, 5),
        )

        assertEquals(0, calc.calculate(dates, habit(setOf(5, 20)), TimeZone.UTC))
        assertEquals(2, calc.calculateBest(dates, habit(setOf(5, 20)), TimeZone.UTC))
    }

    @Test
    fun beforeRequiredDaysOfCurrentMonthKeepsPreviousMonthStreak() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val previousMonth = currentMonth.minus(1)
        val calc = calculator(date(currentMonth, 3))
        val dates = setOf(
            date(previousMonth, 5),
            date(previousMonth, 20),
        )

        assertEquals(2, calc.calculate(dates, habit(setOf(5, 20)), TimeZone.UTC))
        assertEquals(2, calc.calculateBest(dates, habit(setOf(5, 20)), TimeZone.UTC))
    }

    @Test
    fun thirtyFirstSkipsMonthsWithoutIt() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val monthWith31 = mostRecentMonthWith31Days(currentMonth)
        val calc = calculator(lastDayOf(currentMonth))
        val dates = setOf(date(monthWith31, 31))

        assertEquals(1, calc.calculate(dates, habit(setOf(31)), TimeZone.UTC))
        assertEquals(1, calc.calculateBest(dates, habit(setOf(31)), TimeZone.UTC))
    }

    @Test
    fun leapFebruaryTwentyNinthAndMarchTwentyNinthGiveBestTwo() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val march = mostRecentLeapMarch(currentMonth)
        val february = march.minus(1)
        val calc = calculator(lastDayOf(currentMonth))
        val dates = setOf(
            date(february, 29),
            date(march, 29),
        )

        assertEquals(2, calc.calculateBest(dates, habit(setOf(29)), TimeZone.UTC))
    }

    @Test
    fun emptyFrequencyGivesZero() {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val calc = calculator(lastDayOf(currentMonth))

        assertEquals(0, calc.calculate(emptySet(), habit(emptySet()), TimeZone.UTC))
        assertEquals(0, calc.calculateBest(emptySet(), habit(emptySet()), TimeZone.UTC))
    }
}
