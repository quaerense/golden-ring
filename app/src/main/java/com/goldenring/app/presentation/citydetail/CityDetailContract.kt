package com.goldenring.app.presentation.citydetail

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.City

data class CityDetailState(
    val isLoading: Boolean = true,
    val city: City? = null,
    val attractions: List<Attraction> = emptyList(),
) {
    /** Примерное время на осмотр города — сумма длительностей его объектов. */
    val recommendedMinutes: Int get() = attractions.sumOf { it.visitDurationMin }
}

sealed interface CityDetailIntent {
    data class Load(val cityId: Long) : CityDetailIntent
}
