package com.goldenring.app.core

import com.goldenring.app.domain.usecase.ValidateCheckInUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** Тесты геопространственной логики чек-ина. */
class GeoTest {

    @Test
    fun `расстояние между одинаковыми точками равно нулю`() {
        val d = Geo.distanceMeters(56.0, 40.0, 56.0, 40.0)
        assertEquals(0.0, d, 0.001)
    }

    @Test
    fun `гаверсинус даёт корректное расстояние между Суздалем и Владимиром`() {
        // ~30 км по прямой
        val d = Geo.distanceMeters(56.4194, 40.4490, 56.1290, 40.4070)
        assertTrue("ожидали 25–40 км, получили ${d / 1000} км", d in 25_000.0..40_000.0)
    }

    @Test
    fun `точка в пределах радиуса распознаётся как доступная`() {
        // ~100 м севернее цели
        val within = Geo.isWithinRadius(56.4203, 40.4490, 56.4194, 40.4490)
        assertTrue(within)
    }

    @Test
    fun `далёкая точка отклоняется`() {
        val within = Geo.isWithinRadius(56.1290, 40.4070, 56.4194, 40.4490)
        assertFalse(within)
    }

    @Test
    fun `валидатор разрешает чек-ин внутри буферной зоны и возвращает дистанцию`() {
        val result = ValidateCheckInUseCase().invoke(
            userLat = 56.4196,
            userLon = 40.4492,
            targetLat = 56.4194,
            targetLon = 40.4490,
        )
        assertTrue(result.allowed)
        assertTrue(result.distanceMeters < Geo.CHECK_IN_RADIUS_METERS)
    }

    @Test
    fun `валидатор запрещает чек-ин за пределами радиуса`() {
        val result = ValidateCheckInUseCase().invoke(
            userLat = 56.1290,
            userLon = 40.4070,
            targetLat = 56.4194,
            targetLon = 40.4490,
        )
        assertFalse(result.allowed)
    }
}
