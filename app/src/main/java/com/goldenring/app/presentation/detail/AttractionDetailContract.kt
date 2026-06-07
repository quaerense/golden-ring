package com.goldenring.app.presentation.detail

data class AttractionDetailState(
    val isFavorite: Boolean = false,
    val isVisited: Boolean = false,
    val isChecking: Boolean = false,
)

sealed interface AttractionDetailIntent {
    data object ToggleFavorite : AttractionDetailIntent

    /** Запрос чек-ина: фрагмент передаёт текущие координаты пользователя. */
    data class AttemptCheckIn(val userLat: Double, val userLon: Double) : AttractionDetailIntent
}

sealed interface AttractionDetailEffect {
    data class Message(val text: String) : AttractionDetailEffect

    /** Нужно запросить геолокацию (фрагмент инициирует получение координат). */
    data object RequestLocation : AttractionDetailEffect
}
