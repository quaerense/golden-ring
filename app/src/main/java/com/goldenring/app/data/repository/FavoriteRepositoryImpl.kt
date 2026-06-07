package com.goldenring.app.data.repository

import com.goldenring.app.data.local.dao.AttractionDao
import com.goldenring.app.data.local.dao.CityDao
import com.goldenring.app.data.local.dao.FavoriteDao
import com.goldenring.app.data.local.entity.FavoriteEntity
import com.goldenring.app.data.mapper.toDomain
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.repository.FavoriteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FavoriteRepositoryImpl(
    private val favoriteDao: FavoriteDao,
    private val attractionDao: AttractionDao,
    private val cityDao: CityDao,
) : FavoriteRepository {

    override fun observeFavorites(): Flow<List<Attraction>> =
        favoriteDao.observeIds().flatMapLatest { ids ->
            attractionDao.observeByIds(ids).map { attractions ->
                val names = cityDao.getAll().associate { it.id to it.name }
                attractions.map { it.toDomain(names[it.cityId] ?: "", isFavorite = true) }
            }
        }

    override suspend fun toggleFavorite(attractionId: Long) {
        if (favoriteDao.isFavorite(attractionId)) {
            favoriteDao.remove(attractionId)
        } else {
            favoriteDao.add(FavoriteEntity(attractionId, System.currentTimeMillis()))
        }
    }
}
