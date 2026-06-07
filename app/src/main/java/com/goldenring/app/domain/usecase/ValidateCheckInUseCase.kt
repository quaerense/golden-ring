package com.goldenring.app.domain.usecase

import com.goldenring.app.core.Geo

/**
 * Проверка возможности чек-ина по текущему местоположению пользователя.
 * Допустимая область немного больше точного местоположения объекта (буфер).
 * Чистая логика — легко тестируется.
 */
class ValidateCheckInUseCase {

    data class Result(val allowed: Boolean, val distanceMeters: Double)

    operator fun invoke(
        userLat: Double,
        userLon: Double,
        targetLat: Double,
        targetLon: Double,
        radiusMeters: Double = Geo.CHECK_IN_RADIUS_METERS,
    ): Result {
        val distance = Geo.distanceMeters(userLat, userLon, targetLat, targetLon)
        return Result(allowed = distance <= radiusMeters, distanceMeters = distance)
    }
}
