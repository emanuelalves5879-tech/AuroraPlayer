package com.aurora.player.design.icons

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp

/** Códigos da fonte "Segoe Fluent Icons", que já vem no Windows 11. */
object AuroraIcons {
    const val HOME = "\uE80F"
    const val LIBRARY = "\uE8F1"
    const val MUSIC = "\uE8D6"
    const val VIDEO = "\uE714"
    const val ALBUM = "\uE93C"
    const val ARTIST = "\uE77B"
    const val PLAYLIST = "\uE8FD"
    const val FAVORITE = "\uEB51"
    const val HISTORY = "\uE81C"
    const val SETTINGS = "\uE713"
    const val SUN = "\uE706"
    const val MOON = "\uE708"
    const val SEARCH = "\uE721"
    const val OPEN_FILE = "\uE8E5"
    const val SUBTITLES = "\uE7F0"
    const val SHUFFLE = "\uE8B1"
    const val REPEAT = "\uE8EE"
    const val REPEAT_ONE = "\uE8ED"
    const val MORE = "\uE712"
    const val FAVORITE_FILLED = "\uEB52"
    const val PLAY = "\uE768"
    const val PAUSE = "\uE769"
    const val PREVIOUS = "\uE892"
    const val NEXT = "\uE893"
    const val VOLUME = "\uE767"
    const val MUTE = "\uE74F"
    const val FULLSCREEN = "\uE740"
    const val EXIT_FULLSCREEN = "\uE73F"
    const val COLLAPSE = "\uE70D"
    const val EXPAND = "\uE70E"
    const val ADD = "\uE710"
    const val STREAMING = "\uE8B2"
    const val EDIT = "\uE70F"
    const val DELETE = "\uE74D"
    const val CLOSE = "\uE711"
}

val LocalIconFont = staticCompositionLocalOf<FontFamily> { FontFamily.Default }

/** Ícone decorativo: a descrição para leitores de tela fica no componente que o contém. */
@Composable
fun AuroraIcon(
    glyph: String,
    modifier: Modifier = Modifier,
    size: TextUnit = 16.sp,
    color: Color = LocalContentColor.current,
) {
    Text(
        text = glyph,
        modifier = modifier.clearAndSetSemantics { },
        color = color,
        fontSize = size,
        lineHeight = size,
        fontFamily = LocalIconFont.current,
    )
}
