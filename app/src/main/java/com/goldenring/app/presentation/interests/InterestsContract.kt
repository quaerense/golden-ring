package com.goldenring.app.presentation.interests

import com.goldenring.app.domain.model.Category

data class InterestsState(
    val selected: Set<Category> = emptySet(),
    val days: Int = 2,
)

sealed interface InterestsIntent {
    data class Toggle(val category: Category) : InterestsIntent

    data class SetDays(val days: Int) : InterestsIntent

    data object Generate : InterestsIntent
}

sealed interface InterestsEffect {
    data class NavigateToRoute(val categories: Set<Category>, val days: Int) : InterestsEffect
}
