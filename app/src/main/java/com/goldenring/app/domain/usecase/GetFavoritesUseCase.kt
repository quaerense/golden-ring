package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(private val repository: FavoriteRepository) {
    operator fun invoke(): Flow<List<Attraction>> = repository.observeFavorites()
}
