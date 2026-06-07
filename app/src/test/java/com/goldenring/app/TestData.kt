package com.goldenring.app

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.Category

/** Утилиты для построения тестовых данных. */
object TestData {
    fun attraction(
        id: Long,
        cityId: Long = 1,
        cityName: String = "Суздаль",
        name: String = "Объект $id",
        category: Category = Category.ARCHITECTURE,
        rating: Double = 4.5,
        visitDurationMin: Int = 60,
        latitude: Double = 56.0,
        longitude: Double = 40.0,
        imageName: String = "",
    ): Attraction =
        Attraction(
            id = id,
            cityId = cityId,
            cityName = cityName,
            name = name,
            category = category,
            description = "Описание $id",
            rating = rating,
            visitDurationMin = visitDurationMin,
            latitude = latitude,
            longitude = longitude,
            imageName = imageName,
        )
}
