package com.dyusov.core.domain.fakes

import com.dyusov.core.common.utils.MyError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.data.repo.HabitRepository
import com.dyusov.core.model.Habit
import com.dyusov.core.model.HabitWithCompletions
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

class FakeHabitRepository : HabitRepository {

    var allHabitsResult: MyResult<List<Habit>, MyError> = MyResult.Success(emptyList())
    var habitByIdResult: MyResult<Habit, MyError> = MyResult.Success(
        testHabit(id = 1L)
    )
    var upsertResult: MyResult<Long, MyError> = MyResult.Success(42L)

    val upsertedHabits = mutableListOf<Habit>()
    val deletedHabitIds = mutableListOf<Long>()
    val getHabitByIdRequests = mutableListOf<Long>()

    override suspend fun getAllHabits(): MyResult<List<Habit>, MyError> = allHabitsResult

    override fun getAllHabitsWithCompletions(): Flow<MyResult<List<HabitWithCompletions>, MyError>> =
        flowOf(MyResult.Success(emptyList()))

    override fun getAllHabitsWithCompletionsInPeriod(
        startTimestamp: Long,
        endTimestamp: Long
    ): Flow<MyResult<List<HabitWithCompletions>, MyError>> =
        flowOf(MyResult.Success(emptyList()))

    override suspend fun getHabitById(habitId: Long): MyResult<Habit, MyError> {
        getHabitByIdRequests += habitId
        return habitByIdResult
    }

    override suspend fun getHabitWithCompletions(
        habitId: Long
    ): Flow<MyResult<HabitWithCompletions, MyError>> =
        flowOf(MyResult.Success(HabitWithCompletions(testHabit(id = habitId), emptyList())))

    override suspend fun upsertHabit(habit: Habit): MyResult<Long, MyError> {
        upsertedHabits += habit
        return upsertResult
    }

    override suspend fun deleteHabit(habitId: Long) {
        deletedHabitIds += habitId
    }
}
