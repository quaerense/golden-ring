package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.model.City
import com.goldenring.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class GetCitiesUseCase(private val repository: CityRepository) {
    operator fun invoke(): Flow<List<City>> = repository.observeCities()
}
