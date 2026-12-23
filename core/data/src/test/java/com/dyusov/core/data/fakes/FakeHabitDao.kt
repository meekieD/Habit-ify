package com.dyusov.core.data.fakes

import com.dyusov.core.database.dao.HabitDao
import com.dyusov.core.database.entity.HabitDbModel
import com.dyusov.core.database.entity.HabitWithCompletionsDbModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeHabitDao : HabitDao {

    var getAllHabitsResult: List<HabitDbModel> = emptyList()
    var getAllHabitsException: Throwable? = null

    var getHabitResult: HabitDbModel = testHabitDbModel()
    var getHabitException: Throwable? = null
    val getHabitCalls = mutableListOf<Long>()

    var upsertResult: Long = 42L
    var upsertException: Throwable? = null
    val upsertedHabits = mutableListOf<HabitDbModel>()

    val deletedHabitIds = mutableListOf<Long>()
    var deleteException: Throwable? = null

    val habitsWithCompletionsFlow = MutableStateFlow<List<HabitWithCompletionsDbModel>>(emptyList())
    var habitWithCompletionsFlow = MutableStateFlow(testHabitWithCompletionsDbModel())
    val getHabitWithCompletionsCalls = mutableListOf<Long>()

    override suspend fun getAllHabits(): List<HabitDbModel> {
        getAllHabitsException?.let { throw it }
        return getAllHabitsResult
    }

    override suspend fun upsertHabit(habit: HabitDbModel): Long {
        upsertedHabits.add(habit)
        upsertException?.let { throw it }
        return upsertResult
    }

    override suspend fun deleteHabit(habitId: Long) {
        deletedHabitIds.add(habitId)
        deleteException?.let { throw it }
    }

    override suspend fun getHabit(habitId: Long): HabitDbModel {
        getHabitCalls.add(habitId)
        getHabitException?.let { throw it }
        return getHabitResult
    }

    override fun getHabitWithCompletions(habitId: Long): Flow<HabitWithCompletionsDbModel> {
        getHabitWithCompletionsCalls.add(habitId)
        return habitWithCompletionsFlow
    }

    override fun getAllHabitsWithCompletions(): Flow<List<HabitWithCompletionsDbModel>> =
        habitsWithCompletionsFlow
}
