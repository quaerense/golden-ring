package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.repository.VisitRepository

/**
 * Фиксация подтверждённого посещения достопримечательности.
 * Вызывается только после успешной проверки геолокации (см. [ValidateCheckInUseCase]).
 */
class CheckInUseCase(private val repository: VisitRepository) {
    suspend operator fun invoke(attractionId: Long) {
        repository.recordVisit(attractionId)
    }
}
