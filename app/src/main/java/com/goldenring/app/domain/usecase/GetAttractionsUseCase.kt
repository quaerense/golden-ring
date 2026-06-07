package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.repository.CityRepository
import kotlinx.coroutines.flow.Flow

class GetAttractionsUseCase(private val repository: CityRepository) {
    operator fun invoke(cityId: Long): Flow<List<Attraction>> = repository.observeAttractions(cityId)
}
