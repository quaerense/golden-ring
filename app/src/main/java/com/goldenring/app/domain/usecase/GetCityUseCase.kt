package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.model.City
import com.goldenring.app.domain.repository.CityRepository

class GetCityUseCase(private val repository: CityRepository) {
    suspend operator fun invoke(cityId: Long): City? = repository.getCity(cityId)
}
