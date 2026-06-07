package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.repository.VisitRepository
import kotlinx.coroutines.flow.Flow

class ObserveVisitedUseCase(private val repository: VisitRepository) {
    operator fun invoke(): Flow<List<Long>> = repository.observeVisitedIds()
}
