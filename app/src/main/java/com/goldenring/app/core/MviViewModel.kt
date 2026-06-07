package com.goldenring.app.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Базовый класс MVI-ViewModel.
 *  - [state] — StateFlow с текущим неизменяемым состоянием экрана (UDF).
 *  - [effects] — SharedFlow одноразовых эффектов (навигация, тосты).
 *  - [process] — единая точка входа намерений пользователя (Intent).
 *
 * Реализован в функциональном стиле: состояние пересоздаётся редьюсером,
 * мутаций нет.
 */
abstract class MviViewModel<S, I, E>(initialState: S) : ViewModel() {

    private val _state = MutableStateFlow(initialState)
    val state: StateFlow<S> = _state.asStateFlow()

    private val _effects = MutableSharedFlow<E>()
    val effects: SharedFlow<E> = _effects.asSharedFlow()

    abstract fun process(intent: I)

    protected fun setState(reducer: S.() -> S) = _state.update(reducer)

    protected fun currentState(): S = _state.value

    protected fun emitEffect(effect: E) {
        viewModelScope.launch { _effects.emit(effect) }
    }
}
