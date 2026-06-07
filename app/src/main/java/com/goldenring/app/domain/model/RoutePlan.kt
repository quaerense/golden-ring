package com.goldenring.app.domain.model

/** Сформированный персональный сценарий поездки. */
data class RoutePlan(
    val title: String,
    val days: List<RouteDay>,
) {
    val totalAttractions: Int get() = days.sumOf { it.attractions.size }
    val totalDurationMin: Int get() = days.sumOf { day -> day.attractions.sumOf { it.visitDurationMin } }
}

/** Один день сценария. */
data class RouteDay(
    val dayNumber: Int,
    val cityName: String,
    val attractions: List<Attraction>,
) {
    val durationMin: Int get() = attractions.sumOf { it.visitDurationMin }
}
