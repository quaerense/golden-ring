package com.goldenring.app.presentation.cities

import androidx.lifecycle.viewModelScope
import com.goldenring.app.core.MviViewModel
import com.goldenring.app.domain.usecase.GetCitiesUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

class CitiesViewModel(
    private val getCities: GetCitiesUseCase,
) : MviViewModel<CitiesState, CitiesIntent, CitiesEffect>(CitiesState()) {

    init {
        process(CitiesIntent.Load)
    }

    override fun process(intent: CitiesIntent) {
        when (intent) {
            CitiesIntent.Load -> observeCities()
            is CitiesIntent.OpenCity ->
                emitEffect(CitiesEffect.NavigateToCity(intent.city.id, intent.city.name))
        }
    }

    private fun observeCities() {
        getCities()
            .onEach { list -> setState { copy(isLoading = false, cities = list) } }
            .launchIn(viewModelScope)
    }
}
