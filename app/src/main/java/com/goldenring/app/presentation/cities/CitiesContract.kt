package com.goldenring.app.presentation.cities

import com.goldenring.app.domain.model.City

/** MVI-контракт экрана списка городов. */
data class CitiesState(
    val isLoading: Boolean = true,
    val cities: List<City> = emptyList(),
)

sealed interface CitiesIntent {
    data object Load : CitiesIntent

    data class OpenCity(val city: City) : CitiesIntent
}

sealed interface CitiesEffect {
    data class NavigateToCity(val cityId: Long, val cityName: String) : CitiesEffect
}
