package com.goldenring.app.data.mapper

import com.goldenring.app.data.local.entity.AttractionEntity
import com.goldenring.app.data.local.entity.CityEntity
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.Category
import com.goldenring.app.domain.model.City

fun CityEntity.toDomain(): City =
    City(
        id = id,
        name = name,
        region = region,
        foundedYear = foundedYear,
        description = description,
        latitude = latitude,
        longitude = longitude,
        imageName = imageName,
    )

fun AttractionEntity.toDomain(
    cityName: String,
    isFavorite: Boolean = false,
): Attraction =
    Attraction(
        id = id,
        cityId = cityId,
        cityName = cityName,
        name = name,
        category = runCatching { Category.valueOf(category) }.getOrDefault(Category.MUSEUM),
        description = description,
        rating = rating,
        visitDurationMin = visitDurationMin,
        latitude = latitude,
        longitude = longitude,
        imageName = imageName,
        isFavorite = isFavorite,
    )
