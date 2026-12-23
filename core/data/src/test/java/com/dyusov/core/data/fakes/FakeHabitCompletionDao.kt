package com.dyusov.core.data.fakes

import com.dyusov.core.database.dao.HabitCompletionDao
import com.dyusov.core.database.entity.HabitCompletionDbModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf

class FakeHabitCompletionDao : HabitCompletionDao {

    private val completionsByHabitIdFlows = mutableMapOf<Long, MutableStateFlow<List<HabitCompletionDbModel>>>()

    fun completionsFlowFor(habitId: Long): MutableStateFlow<List<HabitCompletionDbModel>> =
        completionsByHabitIdFlows.getOrPut(habitId) { MutableStateFlow(emptyList()) }

    val getCompletionsByHabitIdCalls = mutableListOf<Long>()

    var allCompletionsByDateResult: List<HabitCompletionDbModel> = emptyList()
    val getAllCompletionsByDateCalls = mutableListOf<Pair<Long, Long>>()

    var habitCompletionsByDateResult: List<HabitCompletionDbModel> = emptyList()
    val getHabitCompletionsByDateCalls = mutableListOf<Triple<Long, Long, Long>>()

    val insertedCompletions = mutableListOf<HabitCompletionDbModel>()
    var insertException: Throwable? = null

    val deletedCompletionIds = mutableListOf<Long>()
    val deletedCompletionsByHabitId = mutableListOf<Long>()
    val deleteByDateCalls = mutableListOf<Triple<Long, Long, Long>>()

    var countResult: Int = 0
    var countException: Throwable? = null
    val countCalls = mutableListOf<Triple<Long, Long, Long>>()

    var isCompletedResult: Boolean = false
    var isCompletedException: Throwable? = null
    val isCompletedCalls = mutableListOf<Triple<Long, Long, Long>>()

    override fun getCompletionsByHabitId(habitId: Long): Flow<List<HabitCompletionDbModel>> {
        getCompletionsByHabitIdCalls.add(habitId)
        return completionsFlowFor(habitId)
    }

    override suspend fun insertCompletion(habitCompletionDbModel: HabitCompletionDbModel) {
        insertedCompletions.add(habitCompletionDbModel)
        insertException?.let { throw it }
    }

    override suspend fun deleteCompletionById(id: Long) {
        deletedCompletionIds.add(id)
    }

    override suspend fun deleteCompletionsByHabitId(habitId: Long) {
        deletedCompletionsByHabitId.add(habitId)
    }

    override fun getAllCompletionsByDate(
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<List<HabitCompletionDbModel>> {
        getAllCompletionsByDateCalls.add(startOfDay to endOfDay)
        return flowOf(allCompletionsByDateResult)
    }

    override fun getHabitCompletionsByDate(
        habitId: Long,
        startOfDay: Long,
        endOfDay: Long,
    ): Flow<List<HabitCompletionDbModel>> {
        getHabitCompletionsByDateCalls.add(Triple(habitId, startOfDay, endOfDay))
        return flowOf(habitCompletionsByDateResult)
    }

    override suspend fun deleteHabitCompletionsByDate(habitId: Long, startOfDay: Long, endOfDay: Long) {
        deleteByDateCalls.add(Triple(habitId, startOfDay, endOfDay))
    }

    override suspend fun countHabitCompletionsInPeriod(
        habitId: Long,
        startTimestamp: Long,
        endTimestamp: Long,
    ): Int {
        countCalls.add(Triple(habitId, startTimestamp, endTimestamp))
        countException?.let { throw it }
        return countResult
    }

    override suspend fun isHabitCompletedOnDate(
        habitId: Long,
        startOfDay: Long,
        endOfDay: Long,
    ): Boolean {
        isCompletedCalls.add(Triple(habitId, startOfDay, endOfDay))
        isCompletedException?.let { throw it }
        return isCompletedResult
    }
}
