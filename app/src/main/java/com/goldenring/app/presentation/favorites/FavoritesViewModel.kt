package com.goldenring.app.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goldenring.app.domain.model.Attraction
import com.goldenring.app.domain.usecase.GetFavoritesUseCase
import com.goldenring.app.domain.usecase.ToggleFavoriteUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

class FavoritesViewModel(
    getFavorites: GetFavoritesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
) : ViewModel() {

    private val _items = MutableStateFlow<List<Attraction>>(emptyList())
    val items: StateFlow<List<Attraction>> = _items.asStateFlow()

    init {
        getFavorites()
            .onEach { _items.value = it }
            .launchIn(viewModelScope)
    }

    fun remove(attraction: Attraction) {
        viewModelScope.launch { toggleFavorite(attraction.id) }
    }
}
