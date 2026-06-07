package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Тесты фиксации посещения в [CheckInUseCase]. */
class CheckInUseCaseTest {

    private class FakeVisitRepository : VisitRepository {
        val recorded = mutableListOf<Long>()

        override fun observeVisitedIds(): Flow<List<Long>> = flowOf(recorded.toList())

        override suspend fun recordVisit(attractionId: Long) {
            recorded.add(attractionId)
        }
    }

    @Test
    fun `чек-ин фиксирует посещение указанного объекта`() = runTest {
        val repo = FakeVisitRepository()
        CheckInUseCase(repo).invoke(attractionId = 42)
        assertEquals(listOf(42L), repo.recorded)
    }

    @Test
    fun `повторный чек-ин добавляет ещё одну запись`() = runTest {
        val repo = FakeVisitRepository()
        val useCase = CheckInUseCase(repo)
        useCase.invoke(7)
        useCase.invoke(7)
        assertEquals(2, repo.recorded.size)
        assertTrue(repo.recorded.all { it == 7L })
    }
}
