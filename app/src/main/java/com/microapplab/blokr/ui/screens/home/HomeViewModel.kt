package com.microapplab.blokr.ui.screens.home

import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel

/**
 * ViewModel for the Home screen - Manages focus session state and quick actions
 */
class HomeViewModel : ViewModel() {

    private val _homeState = mutableStateOf(HomeUiState())
    val homeState: State<HomeUiState> = _homeState

    fun updateWelcomeMessage(message: String) {
        _homeState.value = _homeState.value.copy(welcomeMessage = message)
    }
}

/**
 * UI state for the Home screen
 */
data class HomeUiState(
    val welcomeMessage: String = "Welcome to Blokr - Your Focus Companion",
    val isBlockingActive: Boolean = false,
    val activeSessionCount: Int = 0
)