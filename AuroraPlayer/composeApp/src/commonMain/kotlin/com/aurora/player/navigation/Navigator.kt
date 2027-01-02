package com.aurora.player.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class Navigator(start: Destination = Destination.Home) {
    var current by mutableStateOf(start)
        private set

    fun navigateTo(destination: Destination) {
        current = destination
    }
}
