package com.goldenring.app.presentation.detail

import androidx.lifecycle.viewModelScope
import com.goldenring.app.core.MviViewModel
import com.goldenring.app.domain.usecase.CheckInUseCase
import com.goldenring.app.domain.usecase.ObserveVisitedUseCase
import com.goldenring.app.domain.usecase.ToggleFavoriteUseCase
import com.goldenring.app.domain.usecase.ValidateCheckInUseCase
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

class AttractionDetailViewModel(
    private val arg: AttractionArg,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val checkIn: CheckInUseCase,
    private val validateCheckIn: ValidateCheckInUseCase,
    observeVisited: ObserveVisitedUseCase,
) : MviViewModel<AttractionDetailState, AttractionDetailIntent, AttractionDetailEffect>(
    AttractionDetailState(isFavorite = arg.isFavorite),
) {

    init {
        observeVisited()
            .onEach { ids -> setState { copy(isVisited = arg.id in ids) } }
            .launchIn(viewModelScope)
    }

    override fun process(intent: AttractionDetailIntent) {
        when (intent) {
            AttractionDetailIntent.ToggleFavorite ->
                viewModelScope.launch {
                    toggleFavorite(arg.id)
                    val nowFav = !currentState().isFavorite
                    setState { copy(isFavorite = nowFav) }
                    emitEffect(
                        AttractionDetailEffect.Message(
                            if (nowFav) "Добавлено в избранное" else "Удалено из избранного",
                        ),
                    )
                }
            is AttractionDetailIntent.AttemptCheckIn -> attemptCheckIn(intent.userLat, intent.userLon)
        }
    }

    private fun attemptCheckIn(userLat: Double, userLon: Double) {
        viewModelScope.launch {
            setState { copy(isChecking = true) }
            val result = validateCheckIn(userLat, userLon, arg.latitude, arg.longitude)
            if (result.allowed) {
                checkIn(arg.id)
                setState { copy(isChecking = false, isVisited = true) }
                emitEffect(AttractionDetailEffect.Message("Посещение подтверждено: «${arg.name}»"))
            } else {
                setState { copy(isChecking = false) }
                val km = (result.distanceMeters / 100).roundToInt() / 10.0
                emitEffect(
                    AttractionDetailEffect.Message(
                        "Вы слишком далеко (~$km км). Подойдите ближе к объекту для отметки.",
                    ),
                )
            }
        }
    }
}
