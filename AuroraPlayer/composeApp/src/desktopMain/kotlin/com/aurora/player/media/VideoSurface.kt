package com.aurora.player.media

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.awt.SwingPanel
import androidx.compose.ui.graphics.Color
import com.sun.jna.Native
import java.awt.Canvas
import java.awt.Cursor
import java.awt.Point
import java.awt.Toolkit
import java.awt.image.BufferedImage

private class VideoCanvas(private val engine: MpvEngine) : Canvas() {
    override fun addNotify() {
        super.addNotify()
        engine.attachSurface(Native.getComponentID(this))
    }

    override fun removeNotify() {
        engine.detachSurface()
        super.removeNotify()
    }
}

@Composable
fun VideoSurface(engine: MpvEngine, modifier: Modifier, cursorVisible: Boolean) {
    val canvas = remember(engine) {
        VideoCanvas(engine).apply {
            background = java.awt.Color.BLACK
            isFocusable = false // o teclado continua com a janela principal
        }
    }
    val blankCursor = remember {
        Toolkit.getDefaultToolkit()
            .createCustomCursor(BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB), Point(0, 0), "vazio")
    }

    // O cursor sobre o vídeo pode ser desenhado pelo Java ou pela libmpv; os dois são ajustados.
    LaunchedEffect(cursorVisible) {
        canvas.cursor = if (cursorVisible) Cursor.getDefaultCursor() else blankCursor
        engine.setCursorVisible(cursorVisible)
    }
    DisposableEffect(Unit) {
        onDispose { engine.setCursorVisible(true) }
    }

    SwingPanel(background = Color.Black, factory = { canvas }, modifier = modifier)
}
