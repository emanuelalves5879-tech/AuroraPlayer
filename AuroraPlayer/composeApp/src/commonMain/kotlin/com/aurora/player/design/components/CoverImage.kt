package com.aurora.player.design.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.aurora.player.design.icons.AuroraIcon

val LocalCoverLoader = staticCompositionLocalOf<suspend (String) -> ImageBitmap?> { { null } }

/** Capa da mídia, ou um ícone quando não há imagem. */
@Composable
fun CoverImage(path: String?, fallback: String, modifier: Modifier = Modifier) {
    val loader = LocalCoverLoader.current
    val image by produceState<ImageBitmap?>(null, path) { value = path?.let { loader(it) } }

    Box(
        modifier.clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val bitmap = image
        if (bitmap == null) {
            AuroraIcon(fallback)
        } else {
            Image(bitmap, contentDescription = null, contentScale = ContentScale.Crop)
        }
    }
}
