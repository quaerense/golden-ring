package com.goldenring.app.domain.model

/** Город Золотого кольца. */
data class City(
    val id: Long,
    val name: String,
    val region: String,
    val foundedYear: Int,
    val description: String,
    val latitude: Double,
    val longitude: Double,
    /** Имя ресурса изображения в res/drawable (фото добавляет пользователь). */
    val imageName: String,
)
