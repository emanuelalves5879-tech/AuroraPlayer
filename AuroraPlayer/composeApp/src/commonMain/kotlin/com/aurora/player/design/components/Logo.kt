package com.aurora.player.design.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter

private val AccentColors = listOf(Color(0xFF3B78F0), Color(0xFF7C3AED))

val AccentGradient = Brush.horizontalGradient(AccentColors)

/**
 * Símbolo único do Aurora Player: triângulo de reprodução com cantos suaves em azul e violeta.
 * O ícone do executável e o da bandeja do Windows seguem as mesmas proporções.
 */
object LogoPainter : Painter() {
    override val intrinsicSize = Size(256f, 256f)

    override fun DrawScope.onDraw() {
        val path = Path().apply {
            moveTo(size.width * 0.22f, size.height * 0.15f)
            lineTo(size.width * 0.86f, size.height * 0.5f)
            lineTo(size.width * 0.22f, size.height * 0.85f)
            close()
        }
        val brush = Brush.linearGradient(AccentColors, Offset.Zero, Offset(size.width, size.height))
        drawPath(path, brush)
        drawPath(path, brush, style = Stroke(width = size.width * 0.16f, join = StrokeJoin.Round))
    }
}

@Composable
fun Logo(modifier: Modifier = Modifier) {
    Image(LogoPainter, contentDescription = null, modifier = modifier)
}
