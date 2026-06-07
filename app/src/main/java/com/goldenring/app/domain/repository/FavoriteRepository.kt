package com.goldenring.app.domain.repository

import com.goldenring.app.domain.model.Attraction
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun observeFavorites(): Flow<List<Attraction>>

    suspend fun toggleFavorite(attractionId: Long)
}
