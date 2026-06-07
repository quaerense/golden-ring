package com.goldenring.app.presentation.route

import androidx.lifecycle.viewModelScope
import com.goldenring.app.core.MviViewModel
import com.goldenring.app.domain.model.Category
import com.goldenring.app.domain.usecase.GenerateRouteUseCase
import kotlinx.coroutines.launch

class RouteViewModel(
    private val generateRoute: GenerateRouteUseCase,
) : MviViewModel<RouteState, RouteIntent, Nothing>(RouteState()) {

    override fun process(intent: RouteIntent) {
        when (intent) {
            is RouteIntent.Generate -> generate(intent.categories, intent.days)
        }
    }

    private fun generate(categoryCodes: Set<String>, days: Int) {
        viewModelScope.launch {
            val categories = categoryCodes.mapNotNull { code ->
                runCatching { Category.valueOf(code) }.getOrNull()
            }.toSet()
            val plan = generateRoute(GenerateRouteUseCase.Params(categories, days))
            setState { copy(isLoading = false, plan = plan) }
        }
    }
}
