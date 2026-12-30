package com.auroraplayer

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import com.auroraplayer.presentation.AuroraApp

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Aurora Player"
    ) {
        AuroraApp()
    }
}
