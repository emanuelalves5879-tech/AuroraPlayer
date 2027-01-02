package com.aurora.player.presentation.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/** Estado da interface que os atalhos de teclado também precisam consultar. */
class PlayerUiState {
    var expanded by mutableStateOf(false)
    var searchFocused by mutableStateOf(false)
    /** Janelas de diálogo abertas; enquanto houver alguma, os atalhos ficam desligados. */
    var dialogs by mutableStateOf(0)
}
