package com.goldenring.app.presentation.route

import com.goldenring.app.domain.model.RoutePlan

data class RouteState(
    val isLoading: Boolean = true,
    val plan: RoutePlan? = null,
)

sealed interface RouteIntent {
    data class Generate(val categories: Set<String>, val days: Int) : RouteIntent
}
