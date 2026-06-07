package com.goldenring.app.data.repository

import com.goldenring.app.data.local.dao.AttractionDao
import com.goldenring.app.data.local.dao.CityDao
import com.goldenring.app.data.local.dao.FavoriteDao
import com.goldenring.app.data.mapper.toDomain
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.City
import com.goldenring.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class CityRepositoryImpl(
    private val cityDao: CityDao,
    private val attractionDao: AttractionDao,
    private val favoriteDao: FavoriteDao,
) : CityRepository {

    override fun observeCities(): Flow<List<City>> =
        cityDao.observeCities().map { list -> list.map { it.toDomain() } }

    override fun observeAttractions(cityId: Long): Flow<List<Attraction>> =
        combine(
            attractionDao.observeByCity(cityId),
            favoriteDao.observeIds(),
        ) { attractions, favoriteIds ->
            attractions.map { entity ->
                entity.toDomain(cityName = "", isFavorite = entity.id in favoriteIds)
            }
        }.map { withNames(it) }

    override suspend fun getAllAttractions(): List<Attraction> {
        val names = cityDao.getAll().associate { it.id to it.name }
        return attractionDao.getAll().map { it.toDomain(names[it.cityId] ?: "") }
    }

    override suspend fun getCity(cityId: Long): City? = cityDao.getById(cityId)?.toDomain()

    private suspend fun withNames(items: List<Attraction>): List<Attraction> {
        if (items.isEmpty()) return items
        val cityId = items.first().cityId
        val name = cityDao.nameOf(cityId) ?: ""
        return items.map { it.copy(cityName = name) }
    }
}
