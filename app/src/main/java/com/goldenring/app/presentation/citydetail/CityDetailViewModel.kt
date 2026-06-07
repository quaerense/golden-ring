package com.goldenring.app.presentation.citydetail

import androidx.lifecycle.viewModelScope
import com.goldenring.app.core.MviViewModel
import com.goldenring.app.domain.usecase.GetAttractionsUseCase
import com.goldenring.app.domain.usecase.GetCityUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class CityDetailViewModel(
    private val getCity: GetCityUseCase,
    private val getAttractions: GetAttractionsUseCase,
) : MviViewModel<CityDetailState, CityDetailIntent, Nothing>(CityDetailState()) {

    override fun process(intent: CityDetailIntent) {
        when (intent) {
            is CityDetailIntent.Load -> load(intent.cityId)
        }
    }

    private fun load(cityId: Long) {
        viewModelScope.launch {
            val city = getCity(cityId)
            setState { copy(city = city) }
        }
        getAttractions(cityId)
            .onEach { setState { copy(isLoading = false, attractions = it) } }
            .launchIn(viewModelScope)
    }
}
