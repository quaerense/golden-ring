package com.goldenring.app.presentation.interests

import com.goldenring.app.core.MviViewModel
import com.goldenring.app.domain.model.Category

class InterestsViewModel :
    MviViewModel<InterestsState, InterestsIntent, InterestsEffect>(InterestsState()) {

    override fun process(intent: InterestsIntent) {
        when (intent) {
            is InterestsIntent.Toggle -> setState {
                val next = if (intent.category in selected) selected - intent.category else selected + intent.category
                copy(selected = next)
            }
            is InterestsIntent.SetDays -> setState { copy(days = intent.days.coerceIn(1, 8)) }
            InterestsIntent.Generate -> {
                val s = currentState()
                emitEffect(InterestsEffect.NavigateToRoute(s.selected, s.days))
            }
        }
    }
}
