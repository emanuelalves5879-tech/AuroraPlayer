package com.aurora.player.presentation.player

import androidx.compose.animation.Crossfade
import com.aurora.player.presentation.playlists.LocalAddToPlaylist
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.aurora.player.design.components.LocalArtistPhotos
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.components.LocalCoverLoader
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.design.theme.dominantColor
import com.aurora.player.domain.model.MediaItem

@Composable
fun MusicView(
    player: PlayerController,
    item: MediaItem?,
    onToggleFavorite: (MediaItem) -> Unit,
    onClose: () -> Unit,
    queueOpen: Boolean,
    onToggleQueue: () -> Unit,
    settingsOpen: Boolean,
    onToggleSettings: () -> Unit,
    settingsPanel: @Composable () -> Unit,
    titleOf: (String) -> String,
) {
    val loader = LocalCoverLoader.current
    val cover by produceState<ImageBitmap?>(null, item?.cover) { value = item?.cover?.let { loader(it) } }
    val colors = MaterialTheme.colorScheme
    val image = cover
    // A cor da capa é puxada para a cor do texto, para continuar visível nos dois temas.
    val target = if (image == null) colors.primary else lerp(dominantColor(image), colors.onBackground, 0.3f)
    val accent by animateColorAsState(target, tween(500))

    val entrance = remember { Animatable(0f) }
    LaunchedEffect(Unit) { entrance.animateTo(1f, tween(220)) }
    val info = TrackInfo(
        title = item?.title ?: player.title,
        artist = item?.artist ?: player.snapshot.artist ?: "Artista desconhecido",
        album = item?.album,
        cover = item?.cover,
    )

    Box(Modifier.fillMaxSize().graphicsLayer { alpha = entrance.value }.background(colors.background)) {
        Crossfade(image, animationSpec = tween(500)) { bitmap ->
            if (bitmap != null) {
                Image(
                    bitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alpha = 0.45f,
                    modifier = Modifier.fillMaxSize().blur(64.dp),
                )
            }
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.verticalGradient(listOf(accent.copy(alpha = 0.18f), colors.background.copy(alpha = 0.85f))),
            ),
        )
        Row(Modifier.fillMaxSize()) {
            Column(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 32.dp, vertical = 12.dp)) {
                GlyphButton(AuroraIcons.COLLAPSE, "Recolher player", onClick = onClose)
                BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
                    val coverSize = minOf(maxHeight, maxWidth * 0.46f, 420.dp)
                    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        Crossfade(info.cover, animationSpec = tween(250)) { path ->
                            CoverImage(
                                path,
                                AuroraIcons.MUSIC,
                                Modifier.size(coverSize).shadow(24.dp, MaterialTheme.shapes.large)
                                    .clip(MaterialTheme.shapes.large),
                            )
                        }
                        Spacer(Modifier.width(32.dp))
                        Column(Modifier.weight(1f)) {
                            Crossfade(info, animationSpec = tween(250)) { shown ->
                                Column(Modifier.fillMaxWidth()) {
                                    Text(
                                        shown.title,
                                        style = MaterialTheme.typography.headlineMedium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        LocalArtistPhotos.current[shown.artist.lowercase()]?.let { photo ->
                                            CoverImage(photo, AuroraIcons.ARTIST, Modifier.padding(end = 8.dp).size(36.dp).clip(CircleShape))
                                        }
                                        Text(shown.artist, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                                    }
                                    shown.album?.let { Text(it, color = colors.onSurfaceVariant, maxLines = 1) }
                                }
                            }
                            player.error?.let { Text(it, color = colors.error) }
                            Row(Modifier.padding(top = 12.dp)) {
                                if (item != null) FavoriteButton(item, onToggleFavorite)
                                if (item != null) {
                                    LocalAddToPlaylist.current?.let { add ->
                                        GlyphButton(AuroraIcons.ADD, "Adicionar à playlist") { add(item) }
                                    }
                                }
                                GlyphButton(AuroraIcons.MORE, "Mais opções", active = settingsOpen, onClick = onToggleSettings)
                            }
                        }
                    }
                }
                SeekBar(player, Modifier.fillMaxWidth().padding(top = 8.dp), accent)
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.weight(1f), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        ShuffleButton(player)
                        TransportButtons(player)
                        RepeatButton(player)
                    }
                    VolumeControl(player)
                    GlyphButton(AuroraIcons.PLAYLIST, "Fila de reprodução", active = queueOpen, onClick = onToggleQueue)
                }
            }
            AnimatedVisibility(queueOpen, enter = expandHorizontally() + fadeIn(), exit = shrinkHorizontally() + fadeOut()) {
                QueuePanel(player, titleOf)
            }
            settingsPanel()
        }
    }
}

private data class TrackInfo(val title: String, val artist: String, val album: String?, val cover: String?)

@Composable
fun FavoriteButton(item: MediaItem, onToggle: (MediaItem) -> Unit) {
    GlyphButton(
        if (item.favorite) AuroraIcons.FAVORITE_FILLED else AuroraIcons.FAVORITE,
        if (item.favorite) "Remover dos favoritos" else "Adicionar aos favoritos",
        active = item.favorite,
    ) { onToggle(item) }
}
