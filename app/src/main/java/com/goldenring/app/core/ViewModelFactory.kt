package com.goldenring.app.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/** Универсальная фабрика ViewModel для ручного DI. */
@Suppress("UNCHECKED_CAST")
class ViewModelFactory(private val creator: () -> ViewModel) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}
