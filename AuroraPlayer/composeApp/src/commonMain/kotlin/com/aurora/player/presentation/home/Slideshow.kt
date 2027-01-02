package com.aurora.player.presentation.home

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.design.components.AccentGradient
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.LocalCoverLoader
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import kotlinx.coroutines.delay

private const val SLIDE_MS = 7_000L

/** Destaque com o que já foi visto ou ouvido, trocando sozinho. [items] não pode ser vazio. */
@Composable
fun Slideshow(items: List<MediaItem>, onContinue: (Int) -> Unit) {
    var selected by remember { mutableStateOf(0) }
    val index = selected.coerceIn(0, items.lastIndex)
    // A contagem recomeça quando o usuário escolhe um slide.
    LaunchedEffect(index, items.size) {
        delay(SLIDE_MS)
        selected = (index + 1) % items.size
    }

    Box(Modifier.fillMaxWidth().height(250.dp).clip(MaterialTheme.shapes.large).background(Color(0xFF151B46))) {
        Crossfade(items[index], animationSpec = tween(600)) { item -> Slide(item) { onContinue(items.indexOf(item).coerceAtLeast(0)) } }
        if (items.size > 1) {
            Row(Modifier.align(Alignment.BottomEnd).padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Arrow("‹", "Slide anterior") { selected = (index - 1 + items.size) % items.size }
                items.indices.forEach {
                    Box(
                        Modifier.padding(horizontal = 3.dp).size(if (it == index) 10.dp else 7.dp).clip(CircleShape)
                            .background(if (it == index) Color.White else Color(0x77FFFFFF))
                            .clickable { selected = it }.semantics { contentDescription = "Slide ${it + 1}" },
                    )
                }
                Arrow("›", "Próximo slide") { selected = (index + 1) % items.size }
            }
        }
    }
}

@Composable
private fun Arrow(symbol: String, label: String, onClick: () -> Unit) {
    Box(
        Modifier.padding(horizontal = 6.dp).size(30.dp).clip(CircleShape).background(Color(0x55000000))
            .clickable(onClick = onClick).semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) { Text(symbol, color = Color.White, style = MaterialTheme.typography.titleLarge) }
}

@Composable
private fun Slide(item: MediaItem, onPlay: () -> Unit) {
    val loader = LocalCoverLoader.current
    val image by produceState<ImageBitmap?>(null, item.cover) { value = item.cover?.let { loader(it) } }
    val video = item.kind == MediaKind.Video
    val icon = if (video) AuroraIcons.VIDEO else AuroraIcons.MUSIC

    Box(Modifier.fillMaxSize()) {
        image?.let {
            Image(
                it,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize().blur(if (video) 2.dp else 40.dp),
            )
        }
        Box(Modifier.fillMaxSize().background(Brush.horizontalGradient(listOf(Color(0xF20F1430), Color(0x660F1430)))))
        Row(Modifier.fillMaxSize().padding(28.dp), verticalAlignment = Alignment.CenterVertically) {
            CoverImage(item.cover, icon, Modifier.size(width = if (video) 250.dp else 180.dp, height = if (video) 141.dp else 180.dp))
            Column(Modifier.weight(1f).padding(start = 24.dp)) {
                Text("Aurora Player · Continue de onde parou", color = Color(0xFFB9C4FF), style = MaterialTheme.typography.labelLarge)
                Text(
                    item.title,
                    color = Color.White,
                    style = MaterialTheme.typography.headlineMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(item.artist ?: if (video) "Vídeo" else "Artista desconhecido", color = Color(0xFFE5E7F5), maxLines = 1)
                if (item.durationMs > 0 && item.positionMs > 0) {
                    LinearProgressIndicator(
                        progress = { (item.positionMs.toFloat() / item.durationMs).coerceIn(0f, 1f) },
                        modifier = Modifier.padding(top = 10.dp).width(220.dp),
                    )
                }
                Row(
                    Modifier.padding(top = 16.dp).clip(MaterialTheme.shapes.large).background(AccentGradient)
                        .clickable(onClick = onPlay).padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AuroraIcon(AuroraIcons.PLAY, color = Color.White)
                    Text("Continuar", color = Color.White)
                }
            }
        }
    }
}
