package com.dyusov.core.domain.fakes

import com.dyusov.core.common.utils.MyError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.data.repo.HabitCompletionRepository
import com.dyusov.core.model.HabitCompletion
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.datetime.LocalDate

class FakeHabitCompletionRepository : HabitCompletionRepository {

    var completionsResult: MyResult<List<HabitCompletion>, MyError> =
        MyResult.Success(emptyList())

    var isCompletedResult: MyResult<Boolean, MyError> = MyResult.Success(false)

    val getCompletionsByHabitIdRequests = mutableListOf<Long>()
    val addCompletionCalls = mutableListOf<Pair<Long, Long>>()
    val deleteCompletionByDateCalls = mutableListOf<Pair<Long, LocalDate>>()
    val deleteCompletionByIdCalls = mutableListOf<Long>()
    val deleteCompletionByHabitIdCalls = mutableListOf<Long>()
    val isHabitCompletedOnDateCalls = mutableListOf<Pair<Long, LocalDate>>()

    override fun getCompletionsByHabitId(
        habitId: Long
    ): Flow<MyResult<List<HabitCompletion>, MyError>> {
        getCompletionsByHabitIdRequests += habitId
        return flowOf(completionsResult)
    }

    override fun getCompletionsByDate(
        date: LocalDate
    ): Flow<MyResult<List<HabitCompletion>, MyError>> = flowOf(completionsResult)

    override fun getCompletionsForHabitOnDate(
        habitId: Long,
        date: LocalDate
    ): Flow<MyResult<List<HabitCompletion>, MyError>> = flowOf(completionsResult)

    override suspend fun addCompletion(habitId: Long, timestamp: Long) {
        addCompletionCalls += habitId to timestamp
    }

    override suspend fun deleteCompletionById(completionId: Long) {
        deleteCompletionByIdCalls += completionId
    }

    override suspend fun deleteCompletionByHabitId(habitId: Long) {
        deleteCompletionByHabitIdCalls += habitId
    }

    override suspend fun deleteCompletionByDate(habitId: Long, date: LocalDate) {
        deleteCompletionByDateCalls += habitId to date
    }

    override suspend fun countCompletionsInPeriod(
        habitId: Long,
        startTimestamp: Long,
        endTimestamp: Long
    ): MyResult<Int, MyError> = MyResult.Success(0)

    override suspend fun isHabitCompletedOnDate(
        habitId: Long,
        date: LocalDate
    ): MyResult<Boolean, MyError> {
        isHabitCompletedOnDateCalls += habitId to date
        return isCompletedResult
    }
}
