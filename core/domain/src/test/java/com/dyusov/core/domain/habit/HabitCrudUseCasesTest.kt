package com.dyusov.core.domain.habit

import com.dyusov.core.common.utils.GeneralError
import com.dyusov.core.common.utils.MyResult
import com.dyusov.core.domain.fakes.FakeHabitRepository
import com.dyusov.core.domain.fakes.testHabit
import com.dyusov.core.model.HabitFrequency
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HabitCrudUseCasesTest {

    @Test
    fun createReturnsUpsertResultAndCapturesHabit() = runTest {
        val repository = FakeHabitRepository().apply {
            upsertResult = MyResult.Success(99L)
        }
        val useCase = CreateHabitUseCase(repository)
        val frequency = HabitFrequency.Weekly(
            setOf(kotlinx.datetime.DayOfWeek.TUESDAY)
        )

        val before = System.currentTimeMillis()
        val result = useCase(
            name = "Meditate",
            description = "Ten minutes",
            frequency = frequency,
            color = 4242,
        )
        val after = System.currentTimeMillis()

        assertEquals(MyResult.Success(99L), result)
        assertEquals(1, repository.upsertedHabits.size)
        val captured = repository.upsertedHabits.single()
        assertEquals(0L, captured.id)
        assertFalse(captured.isCompletedToday)
        assertEquals("Meditate", captured.name)
        assertEquals("Ten minutes", captured.description)
        assertEquals(frequency, captured.frequency)
        assertEquals(4242, captured.color)
        assertEquals(captured.createdAt, captured.updatedAt)
        assertTrue(captured.createdAt in before..after)
    }

    @Test
    fun createRepositoryErrorPassesThrough() = runTest {
        val repository = FakeHabitRepository().apply {
            upsertResult = MyResult.Error(GeneralError.UNKNOWN)
        }
        val useCase = CreateHabitUseCase(repository)

        val result = useCase(
            name = "Meditate",
            description = null,
            frequency = HabitFrequency.Daily,
            color = 1,
        )

        assertEquals(MyResult.Error(GeneralError.UNKNOWN), result)
        assertEquals(1, repository.upsertedHabits.size)
    }

    @Test
    fun updatePreservesFieldsExceptUpdatedAtAndReturnsRepoResult() = runTest {
        val repository = FakeHabitRepository().apply {
            upsertResult = MyResult.Success(55L)
        }
        val useCase = UpdateHabitUseCase(repository)
        val original = testHabit(
            id = 8L,
            name = "Run",
            description = "Morning run",
            frequency = HabitFrequency.Daily,
            isCompletedToday = true,
            color = 777,
            createdAt = 111L,
            updatedAt = 222L,
        )

        val before = System.currentTimeMillis()
        val result = useCase(original)
        val after = System.currentTimeMillis()

        assertEquals(MyResult.Success(55L), result)
        assertEquals(1, repository.upsertedHabits.size)
        val captured = repository.upsertedHabits.single()
        assertEquals(original.id, captured.id)
        assertEquals(original.name, captured.name)
        assertEquals(original.description, captured.description)
        assertEquals(original.frequency, captured.frequency)
        assertEquals(original.isCompletedToday, captured.isCompletedToday)
        assertEquals(original.color, captured.color)
        assertEquals(original.createdAt, captured.createdAt)
        assertTrue(captured.updatedAt in before..after)
    }

    @Test
    fun deleteRecordsExactId() = runTest {
        val repository = FakeHabitRepository()
        val useCase = DeleteHabitUseCase(repository)

        useCase(123L)

        assertEquals(listOf(123L), repository.deletedHabitIds)
    }

    @Test
    fun getReturnsRepoResultAndRecordsExactId() = runTest {
        val habit = testHabit(id = 31L, name = "Swim")
        val repository = FakeHabitRepository().apply {
            habitByIdResult = MyResult.Success(habit)
        }
        val useCase = GetHabitUseCase(repository)

        val result = useCase(31L)

        assertEquals(MyResult.Success(habit), result)
        assertEquals(listOf(31L), repository.getHabitByIdRequests)
    }
}
