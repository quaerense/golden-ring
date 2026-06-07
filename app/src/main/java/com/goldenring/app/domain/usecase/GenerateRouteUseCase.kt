package com.goldenring.app.domain.usecase

import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.model.Category
import com.goldenring.app.domain.model.RouteDay
import com.goldenring.app.domain.model.RoutePlan
import com.goldenring.app.domain.repository.CityRepository

/**
 * Ключевой инновационный элемент приложения: формирование персонального
 * сценария поездки по Золотому кольцу под интересы туриста.
 *
 * Алгоритм (чистая функция [buildPlan], легко тестируется):
 *  1. Отбираем достопримечательности, попадающие в выбранные категории.
 *  2. Сортируем по рейтингу (по убыванию).
 *  3. Группируем по городам, чтобы день = один город (минимум переездов).
 *  4. Раскладываем города по дням, ограничивая день бюджетом времени.
 */
class GenerateRouteUseCase(private val repository: CityRepository) {

    suspend operator fun invoke(params: Params): RoutePlan {
        val all = repository.getAllAttractions()
        return buildPlan(all, params)
    }

    data class Params(
        val categories: Set<Category>,
        val days: Int,
        val dailyBudgetMin: Int = DEFAULT_DAILY_BUDGET_MIN,
    )

    companion object {
        const val DEFAULT_DAILY_BUDGET_MIN = 360 // 6 часов активного осмотра в день

        /** Чистая функция планирования — вынесена для модульного тестирования. */
        fun buildPlan(source: List<Attraction>, params: Params): RoutePlan {
            require(params.days >= 1) { "Количество дней должно быть >= 1" }

            val matched =
                source
                    .filter { params.categories.isEmpty() || it.category in params.categories }
                    .sortedByDescending { it.rating }

            // Группируем по городам, сохраняя порядок по суммарному рейтингу города.
            val byCity =
                matched
                    .groupBy { it.cityName }
                    .toList()
                    .sortedByDescending { (_, items) -> items.sumOf { it.rating } }

            val days = ArrayList<RouteDay>()
            var dayNumber = 1
            for ((cityName, items) in byCity) {
                if (dayNumber > params.days) break
                val picked = ArrayList<Attraction>()
                var spent = 0
                for (a in items) {
                    if (spent + a.visitDurationMin <= params.dailyBudgetMin) {
                        picked.add(a)
                        spent += a.visitDurationMin
                    }
                }
                if (picked.isNotEmpty()) {
                    days.add(RouteDay(dayNumber, cityName, picked))
                    dayNumber++
                }
            }

            val title =
                if (params.categories.isEmpty()) {
                    "Сценарий на ${params.days} дн."
                } else {
                    "Сценарий: " + params.categories.joinToString(", ") { it.title }
                }
            return RoutePlan(title = title, days = days)
        }
    }
}
