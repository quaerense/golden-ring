package com.goldenring.app.domain.model

/** Достопримечательность, привязанная к городу. */
data class Attraction(
    val id: Long,
    val cityId: Long,
    val cityName: String,
    val name: String,
    val category: Category,
    val description: String,
    val rating: Double,
    val visitDurationMin: Int,
    val latitude: Double,
    val longitude: Double,
    /** Имя ресурса изображения в res/drawable (фото добавляет пользователь). */
    val imageName: String,
    val isFavorite: Boolean = false,
)
