package com.aurora.player.design.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap

/** Cor predominante da capa; pixels mais saturados pesam mais. */
fun dominantColor(image: ImageBitmap): Color {
    val pixels = image.toPixelMap()
    var red = 0f
    var green = 0f
    var blue = 0f
    var total = 0f
    for (x in 0 until pixels.width step maxOf(1, pixels.width / 24)) {
        for (y in 0 until pixels.height step maxOf(1, pixels.height / 24)) {
            val color = pixels[x, y]
            val saturation = maxOf(color.red, color.green, color.blue) - minOf(color.red, color.green, color.blue)
            val weight = 0.05f + saturation * saturation
            red += color.red * weight
            green += color.green * weight
            blue += color.blue * weight
            total += weight
        }
    }
    return Color(red / total, green / total, blue / total)
}
