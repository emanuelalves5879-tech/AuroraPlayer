package com.aurora.player.presentation.player

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.components.ThinSlider
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem

@Composable
fun MiniPlayer(
    player: PlayerController,
    item: MediaItem?,
    onToggleFavorite: (MediaItem) -> Unit,
    onOpenFiles: () -> Unit,
    onShowQueue: () -> Unit,
    onExpand: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shadowElevation = 8.dp,
    ) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 6.dp)) {
            player.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            if (player.current == null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Nada tocando", Modifier.weight(1f))
                    TextButton(onClick = onOpenFiles) { Text("Abrir arquivos") }
                }
            } else {
                BoxWithConstraints {
                    val wide = maxWidth >= 1000.dp
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            val icon = if (player.snapshot.hasVideo) AuroraIcons.VIDEO else AuroraIcons.MUSIC
                            CoverImage(item?.cover, icon, Modifier.size(52.dp).clickable(onClick = onExpand))
                            Spacer(Modifier.width(12.dp))
                            val title = item?.title ?: player.title
                            val subtitle = item?.artist ?: player.snapshot.artist
                                ?: if (player.snapshot.hasVideo) "Vídeo" else "Áudio"
                            Crossfade(
                                title to subtitle,
                                Modifier.weight(1f).clickable(onClick = onExpand),
                                animationSpec = tween(200),
                            ) { (name, detail) ->
                                Column(Modifier.fillMaxWidth()) {
                                    Text(name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        detail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                    )
                                }
                            }
                            if (item != null) FavoriteButton(item, onToggleFavorite)
                        }
                        Column(Modifier.weight(1.4f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShuffleButton(player)
                                TransportButtons(player)
                                RepeatButton(player)
                            }
                            SeekLine(player, Modifier.fillMaxWidth().padding(horizontal = 24.dp))
                        }
                        Row(Modifier.weight(1f), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                            if (wide) {
                                Text(
                                    "${formatTime(player.snapshot.positionMs)} / ${formatTime(player.snapshot.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                                Spacer(Modifier.width(12.dp))
                                VolumeControl(player)
                            } else {
                                GlyphButton(
                                    if (player.volume == 0f) AuroraIcons.MUTE else AuroraIcons.VOLUME,
                                    if (player.volume == 0f) "Ativar som" else "Silenciar",
                                    onClick = player::toggleMute,
                                )
                            }
                            GlyphButton(AuroraIcons.PLAYLIST, "Fila de reprodução", onClick = onShowQueue)
                            GlyphButton(AuroraIcons.EXPAND, "Expandir player", onClick = onExpand)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SeekLine(player: PlayerController, modifier: Modifier) {
    val duration = player.snapshot.durationMs
    val fraction = if (duration > 0) player.snapshot.positionMs.toFloat() / duration else 0f
    ThinSlider(
        value = fraction.coerceIn(0f, 1f),
        label = "Posição",
        onChange = { player.seekTo((it * duration).toLong()) },
        modifier = modifier,
    )
}
