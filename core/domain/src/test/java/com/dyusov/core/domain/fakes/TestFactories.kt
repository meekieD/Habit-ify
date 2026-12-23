package com.dyusov.core.domain.fakes

import com.dyusov.core.model.Habit
import com.dyusov.core.model.HabitCompletion
import com.dyusov.core.model.HabitFrequency

fun testHabit(
    id: Long = 1L,
    name: String = "Read",
    description: String? = "Read 10 pages",
    frequency: HabitFrequency = HabitFrequency.Daily,
    isCompletedToday: Boolean = false,
    color: Int = 123456789,
    createdAt: Long = 1000L,
    updatedAt: Long = 2000L,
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

fun testCompletion(
    id: Long = 1L,
    habitId: Long = 1L,
    timestamp: Long = 0L,
): HabitCompletion = HabitCompletion(
    id = id,
    habitId = habitId,
    timestamp = timestamp,
)
