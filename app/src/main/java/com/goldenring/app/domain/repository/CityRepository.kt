package com.goldenring.app.domain.repository

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.City
import kotlinx.coroutines.flow.Flow

interface CityRepository {
    fun observeCities(): Flow<List<City>>

    fun observeAttractions(cityId: Long): Flow<List<Attraction>>

    suspend fun getAllAttractions(): List<Attraction>

    suspend fun getCity(cityId: Long): City?
}
