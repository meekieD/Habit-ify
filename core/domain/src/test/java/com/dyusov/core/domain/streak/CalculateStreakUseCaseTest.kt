package com.dyusov.core.domain.streak

import com.dyusov.core.common.datetime.minus
import com.dyusov.core.common.datetime.now
import com.dyusov.core.common.utils.GeneralError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.domain.fakes.FakeDateTimeProvider
import com.dyusov.core.domain.fakes.FakeHabitCompletionRepository
import com.dyusov.core.domain.fakes.testCompletion
import com.dyusov.core.domain.fakes.testHabit
import com.dyusov.core.model.HabitFrequency
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.YearMonth
import kotlinx.datetime.atStartOfDayIn
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Instant

class CalculateStreakUseCaseTest {

    private fun useCase(
        repository: FakeHabitCompletionRepository,
        today: LocalDate,
        zone: TimeZone = TimeZone.UTC,
    ): CalculateStreakUseCase {
        val provider = FakeDateTimeProvider(today, zone)
        return CalculateStreakUseCase(
            habitCompletionRepository = repository,
            dailyStreakCalculator = StreakCalculator.DailyStreakCalculator(provider),
            weeklyStreakCalculator = StreakCalculator.WeeklyStreakCalculator(provider),
            monthlyStreakCalculator = StreakCalculator.MonthlyStreakCalculator(provider),
            dateTimeProvider = provider,
        )
    }

    private fun millis(iso: String): Long = Instant.parse(iso).toEpochMilliseconds()

    private fun date(month: YearMonth, day: Int) =
        LocalDate(month.year, month.month, day)

    private fun startOfDayMillis(date: LocalDate): Long =
        date.atStartOfDayIn(TimeZone.UTC).toEpochMilliseconds()

    @Test
    fun dailyMar7Mar8Mar9GivesStreak3() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(
                listOf(
                    testCompletion(id = 1, timestamp = 1772841600000L),
                    testCompletion(id = 2, timestamp = 1772928000000L),
                    testCompletion(id = 3, timestamp = 1773014400000L),
                )
            )
        }
        val useCase = useCase(repository, LocalDate(2026, 3, 9))

        val result = useCase(testHabit()).first()

        assertEquals(MyResult.Success(StreakResult(3, 3)), result)
    }

    @Test
    fun repositoryErrorPassesThrough() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Error(GeneralError.UNKNOWN)
        }
        val useCase = useCase(repository, LocalDate(2026, 3, 9))

        val result = useCase(testHabit()).first()

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
    }

    @Test
    fun twoCompletionsOnSameDatePlusNextDateCountAsTwo() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(
                listOf(
                    testCompletion(id = 1, timestamp = 1772928000000L),
                    testCompletion(id = 2, timestamp = 1772960000000L),
                    testCompletion(id = 3, timestamp = 1773014400000L),
                )
            )
        }
        val useCase = useCase(repository, LocalDate(2026, 3, 9))

        val result = useCase(testHabit()).first()

        assertEquals(MyResult.Success(StreakResult(2, 2)), result)
    }

    @Test
    fun timezoneConversionNewYorkVsUtc() = runTest {
        val completions = listOf(
            testCompletion(id = 1, timestamp = millis("2026-03-09T02:00:00Z")),
            testCompletion(id = 2, timestamp = millis("2026-03-07T12:00:00Z")),
        )

        val nyRepository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(completions)
        }
        val nyResult = useCase(
            nyRepository,
            LocalDate(2026, 3, 9),
            TimeZone.of("America/New_York"),
        )(testHabit()).first()

        val utcRepository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(completions)
        }
        val utcResult = useCase(
            utcRepository,
            LocalDate(2026, 3, 9),
            TimeZone.UTC,
        )(testHabit()).first()

        assertEquals(MyResult.Success(StreakResult(2, 2)), nyResult)
        assertEquals(MyResult.Success(StreakResult(1, 1)), utcResult)
    }

    @Test
    fun weeklyDispatchGivesFour() = runTest {
        val repository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(
                listOf(
                    testCompletion(id = 1, timestamp = 1772409600000L),
                    testCompletion(id = 2, timestamp = 1772582400000L),
                    testCompletion(id = 3, timestamp = 1773014400000L),
                    testCompletion(id = 4, timestamp = 1773187200000L),
                )
            )
        }
        val useCase = useCase(repository, LocalDate(2026, 3, 11))
        val habit = testHabit(
            frequency = HabitFrequency.Weekly(
                setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY)
            )
        )

        val result = useCase(habit).first()

        assertEquals(MyResult.Success(StreakResult(4, 4)), result)
    }

    @Test
    fun customDispatchGivesFour() = runTest {
        val currentMonth = YearMonth.now(TimeZone.UTC)
        val previousMonth = currentMonth.minus(1)
        val twoMonthsAgo = currentMonth.minus(2)
        val repository = FakeHabitCompletionRepository().apply {
            completionsResult = MyResult.Success(
                listOf(
                    testCompletion(id = 1, timestamp = startOfDayMillis(date(twoMonthsAgo, 5))),
                    testCompletion(id = 2, timestamp = startOfDayMillis(date(previousMonth, 5))),
                    testCompletion(id = 3, timestamp = startOfDayMillis(date(previousMonth, 20))),
                    testCompletion(id = 4, timestamp = startOfDayMillis(date(currentMonth, 5))),
                    testCompletion(id = 5, timestamp = startOfDayMillis(date(currentMonth, 20))),
                )
            )
        }
        val useCase = useCase(
            repository,
            date(currentMonth, currentMonth.numberOfDays),
        )
        val habit = testHabit(frequency = HabitFrequency.Custom(setOf(5, 20)))

        val result = useCase(habit).first()

        assertEquals(MyResult.Success(StreakResult(4, 4)), result)
    }

    @Test
    fun emptyCompletionsGiveZeroForEachFrequency() = runTest {
        val repository = FakeHabitCompletionRepository()
        val useCase = useCase(repository, LocalDate(2026, 3, 22))

        assertEquals(
            MyResult.Success(StreakResult(0, 0)),
            useCase(testHabit(frequency = HabitFrequency.Daily)).first()
        )
        assertEquals(
            MyResult.Success(StreakResult(0, 0)),
            useCase(
                testHabit(
                    frequency = HabitFrequency.Weekly(setOf(DayOfWeek.MONDAY))
                )
            ).first()
        )
        assertEquals(
            MyResult.Success(StreakResult(0, 0)),
            useCase(
                testHabit(frequency = HabitFrequency.Custom(setOf(5, 20)))
            ).first()
        )
    }
}
