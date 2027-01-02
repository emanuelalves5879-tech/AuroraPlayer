package com.aurora.player.windows

import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.platform.Font
import java.io.File

/** Carrega as fontes já instaladas no Windows; nada é redistribuído com o aplicativo. */
object WindowsFonts {
    private val folder = File(System.getenv("WINDIR") ?: "C:\\Windows", "Fonts")

    private val regular = if (File(folder, "SegUIVar.ttf").isFile) "SegUIVar.ttf" else "segoeui.ttf"

    val text: FontFamily = load(regular to FontWeight.Normal, "seguisb.ttf" to FontWeight.SemiBold)

    val icons: FontFamily = load("SegoeIcons.ttf" to FontWeight.Normal)

    private fun load(vararg files: Pair<String, FontWeight>): FontFamily {
        val fonts = files.mapNotNull { (name, weight) ->
            File(folder, name).takeIf { it.isFile }?.let { Font(it, weight) }
        }
        return if (fonts.isEmpty()) FontFamily.Default else FontFamily(fonts)
    }
}
