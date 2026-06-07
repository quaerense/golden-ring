package com.goldenring.app.domain.usecase

import com.goldenring.app.TestData.attraction
import com.goldenring.app.domain.model.Category
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Модульные тесты ключевого алгоритма формирования персонального сценария
 * поездки (инновационный элемент приложения).
 */
class GenerateRouteUseCaseTest {

    private val sample =
        listOf(
            attraction(1, cityId = 1, cityName = "Суздаль", category = Category.RELIGION, rating = 4.9, visitDurationMin = 120),
            attraction(2, cityId = 1, cityName = "Суздаль", category = Category.MUSEUM, rating = 4.6, visitDurationMin = 90),
            attraction(3, cityId = 2, cityName = "Владимир", category = Category.ARCHITECTURE, rating = 4.8, visitDurationMin = 60),
            attraction(4, cityId = 2, cityName = "Владимир", category = Category.FOOD, rating = 4.2, visitDurationMin = 45),
            attraction(5, cityId = 3, cityName = "Ярославль", category = Category.NATURE, rating = 4.7, visitDurationMin = 90),
        )

    @Test
    fun `пустой набор категорий берёт все достопримечательности`() {
        val plan =
            GenerateRouteUseCase.buildPlan(
                sample,
                GenerateRouteUseCase.Params(categories = emptySet(), days = 3),
            )
        assertEquals(5, plan.totalAttractions)
    }

    @Test
    fun `фильтрация по категории оставляет только подходящие объекты`() {
        val plan =
            GenerateRouteUseCase.buildPlan(
                sample,
                GenerateRouteUseCase.Params(categories = setOf(Category.RELIGION, Category.MUSEUM), days = 3),
            )
        assertTrue(plan.days.all { day -> day.attractions.all { it.category in setOf(Category.RELIGION, Category.MUSEUM) } })
        assertEquals(2, plan.totalAttractions)
    }

    @Test
    fun `один день = один город минимизирует переезды`() {
        val plan =
            GenerateRouteUseCase.buildPlan(
                sample,
                GenerateRouteUseCase.Params(categories = emptySet(), days = 3),
            )
        // В каждом дне все объекты из одного города.
        plan.days.forEach { day ->
            assertEquals(1, day.attractions.map { it.cityName }.distinct().size)
            assertEquals(day.cityName, day.attractions.first().cityName)
        }
    }

    @Test
    fun `число дней в плане не превышает запрошенного`() {
        val plan =
            GenerateRouteUseCase.buildPlan(
                sample,
                GenerateRouteUseCase.Params(categories = emptySet(), days = 1),
            )
        assertTrue(plan.days.size <= 1)
    }

    @Test
    fun `дневной бюджет времени не превышается`() {
        val heavy =
            listOf(
                attraction(1, cityName = "Суздаль", rating = 5.0, visitDurationMin = 300),
                attraction(2, cityName = "Суздаль", rating = 4.9, visitDurationMin = 300),
                attraction(3, cityName = "Суздаль", rating = 4.8, visitDurationMin = 300),
            )
        val plan =
            GenerateRouteUseCase.buildPlan(
                heavy,
                GenerateRouteUseCase.Params(categories = emptySet(), days = 1, dailyBudgetMin = 360),
            )
        plan.days.forEach { assertTrue(it.durationMin <= 360) }
        // При бюджете 360 и объектах по 300 мин в день влезает только один.
        assertEquals(1, plan.days.first().attractions.size)
    }

    @Test
    fun `города сортируются по суммарному рейтингу - сильнейший в первый день`() {
        val plan =
            GenerateRouteUseCase.buildPlan(
                sample,
                GenerateRouteUseCase.Params(categories = emptySet(), days = 3),
            )
        // Суздаль: 4.9+4.6=9.5 — наибольшая сумма, должен быть первым днём.
        assertEquals("Суздаль", plan.days.first().cityName)
    }

    @Test(expected = IllegalArgumentException::class)
    fun `нулевое число дней приводит к исключению`() {
        GenerateRouteUseCase.buildPlan(
            sample,
            GenerateRouteUseCase.Params(categories = emptySet(), days = 0),
        )
    }
}
