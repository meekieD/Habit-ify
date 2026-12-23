package com.dyusov.core.domain.streak

import com.dyusov.core.domain.fakes.FakeDateTimeProvider
import com.dyusov.core.domain.fakes.testHabit
import com.dyusov.core.model.HabitFrequency
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Test

class WeeklyStreakCalculatorTest {

    private fun calculator(today: LocalDate) =
        StreakCalculator.WeeklyStreakCalculator(FakeDateTimeProvider(today, TimeZone.UTC))

    private fun habit(days: Set<DayOfWeek>) =
        testHabit(frequency = HabitFrequency.Weekly(days))

    @Test
    fun twoFullWeeksMonWedGiveFour() {
        val calc = calculator(LocalDate(2026, 3, 11))
        val dates = setOf(
            LocalDate(2026, 3, 2),
            LocalDate(2026, 3, 4),
            LocalDate(2026, 3, 9),
            LocalDate(2026, 3, 11),
        )
        val habit = habit(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))

        assertEquals(4, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(4, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun missingTodayWedBreaksCurrentButBestIsTwo() {
        val calc = calculator(LocalDate(2026, 3, 11))
        val dates = setOf(
            LocalDate(2026, 3, 2),
            LocalDate(2026, 3, 4),
            LocalDate(2026, 3, 9),
        )
        val habit = habit(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY))

        assertEquals(0, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(2, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun currentWeekNotDueYetKeepsPreviousWeek() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(LocalDate(2026, 3, 4))
        val habit = habit(setOf(DayOfWeek.WEDNESDAY))

        assertEquals(1, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(1, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun missingCurrentMondayGivesZeroCurrentBestThree() {
        val calc = calculator(LocalDate(2026, 3, 11))
        val dates = setOf(
            LocalDate(2026, 2, 16),
            LocalDate(2026, 2, 23),
            LocalDate(2026, 3, 2),
        )
        val habit = habit(setOf(DayOfWeek.MONDAY))

        assertEquals(0, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(3, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun extraNonRequiredDatesWithoutMondaysGiveZero() {
        val calc = calculator(LocalDate(2026, 3, 11))
        val dates = setOf(
            LocalDate(2026, 3, 3),
            LocalDate(2026, 3, 10),
        )
        val habit = habit(setOf(DayOfWeek.MONDAY))

        assertEquals(0, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(0, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun todayMondayWithLastMondayGivesTwo() {
        val calc = calculator(LocalDate(2026, 3, 9))
        val dates = setOf(
            LocalDate(2026, 3, 2),
            LocalDate(2026, 3, 9),
        )
        val habit = habit(setOf(DayOfWeek.MONDAY))

        assertEquals(2, calc.calculate(dates, habit, TimeZone.UTC))
        assertEquals(2, calc.calculateBest(dates, habit, TimeZone.UTC))
    }

    @Test
    fun emptyFrequencyGivesZero() {
        val calc = calculator(LocalDate(2026, 3, 11))
        val habit = habit(emptySet())

        assertEquals(0, calc.calculate(emptySet(), habit, TimeZone.UTC))
        assertEquals(0, calc.calculateBest(emptySet(), habit, TimeZone.UTC))
    }
}
