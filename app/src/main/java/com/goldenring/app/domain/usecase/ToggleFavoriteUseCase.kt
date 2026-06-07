package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.repository.FavoriteRepository

class ToggleFavoriteUseCase(private val repository: FavoriteRepository) {
    suspend operator fun invoke(attractionId: Long) = repository.toggleFavorite(attractionId)
}
