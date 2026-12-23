package com.dyusov.core.data.fakes

import com.dyusov.core.database.entity.HabitCompletionDbModel
import com.dyusov.core.database.entity.HabitDbModel
import com.dyusov.core.database.entity.HabitWithCompletionsDbModel
import com.dyusov.core.model.FrequencyType
import com.dyusov.core.model.Habit
import com.dyusov.core.model.HabitCompletion
import com.dyusov.core.model.HabitFrequency
import com.dyusov.core.model.HabitWithCompletions
import kotlinx.datetime.DayOfWeek

fun testHabitDbModel(
    id: Long = 7L,
    name: String = "Read",
    description: String? = "Read 10 pages",
    frequencyType: FrequencyType = FrequencyType.DAILY,
    weeklyDays: Set<DayOfWeek>? = null,
    monthlyDays: Set<Int>? = null,
    createdAt: Long = 1_700_000_000_000L,
    updatedAt: Long = 1_700_000_060_000L,
    color: String? = "FF112233",
): HabitDbModel = HabitDbModel(
    id = id,
    name = name,
    description = description,
    frequencyType = frequencyType,
    weeklyDays = weeklyDays,
    monthlyDays = monthlyDays,
    createdAt = createdAt,
    updatedAt = updatedAt,
    color = color,
)

fun testHabitCompletionDbModel(
    id: Long = 11L,
    habitId: Long = 7L,
    timestamp: Long = 1_700_000_100_000L,
): HabitCompletionDbModel = HabitCompletionDbModel(
    id = id,
    habitId = habitId,
    timestamp = timestamp,
)

fun testHabitWithCompletionsDbModel(
    habit: HabitDbModel = testHabitDbModel(),
    completions: List<HabitCompletionDbModel> = listOf(testHabitCompletionDbModel()),
): HabitWithCompletionsDbModel = HabitWithCompletionsDbModel(
    habit = habit,
    completions = completions,
)

fun testHabit(
    id: Long = 7L,
    name: String = "Read",
    description: String? = "Read 10 pages",
    frequency: HabitFrequency = HabitFrequency.Daily,
    isCompletedToday: Boolean = false,
    color: Int = 0xFF112233.toInt(),
    createdAt: Long = 1_700_000_000_000L,
    updatedAt: Long = 1_700_000_060_000L,
): Habit = Habit(
    id = id,
    name = name,
    description = description,
    frequency = frequency,
    isCompletedToday = isCompletedToday,
    color = color,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

fun testHabitCompletion(
    id: Long = 11L,
    habitId: Long = 7L,
    timestamp: Long = 1_700_000_100_000L,
): HabitCompletion = HabitCompletion(
    id = id,
    habitId = habitId,
    timestamp = timestamp,
)

fun testHabitWithCompletions(
    habit: Habit = testHabit(),
    completions: List<HabitCompletion> = listOf(testHabitCompletion()),
): HabitWithCompletions = HabitWithCompletions(
    habit = habit,
    completions = completions,
)
