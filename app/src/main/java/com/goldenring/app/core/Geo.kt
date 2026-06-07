package com.goldenring.app.core

import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Геопространственные утилиты (чистые функции, легко тестируются).
 */
object Geo {

    /** Радиус допустимой зоны чек-ина: точка достопримечательности + запас. */
    const val CHECK_IN_RADIUS_METERS = 350.0

    /** Радиус зоны для города (крупнее, чем для отдельного объекта). */
    const val CITY_RADIUS_METERS = 1500.0

    private const val EARTH_RADIUS_METERS = 6_371_000.0

    /** Расстояние между двумя точками на сфере (формула гаверсинуса), в метрах. */
    fun distanceMeters(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double,
    ): Double {
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return EARTH_RADIUS_METERS * c
    }

    /** Находится ли пользователь в пределах допустимого радиуса контрольной точки. */
    fun isWithinRadius(
        userLat: Double,
        userLon: Double,
        targetLat: Double,
        targetLon: Double,
        radiusMeters: Double = CHECK_IN_RADIUS_METERS,
    ): Boolean = distanceMeters(userLat, userLon, targetLat, targetLon) <= radiusMeters
}
