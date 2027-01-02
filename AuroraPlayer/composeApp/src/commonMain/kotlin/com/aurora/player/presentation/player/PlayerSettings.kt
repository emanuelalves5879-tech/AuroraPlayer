package com.aurora.player.presentation.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.aurora.player.design.theme.AuroraDarkColors
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.AspectRatio
import com.aurora.player.application.player.PLAYBACK_SPEEDS
import com.aurora.player.application.player.PlayerController
import com.aurora.player.application.player.TrackType
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.icons.AuroraIcons
import kotlin.math.roundToInt

enum class SettingsTab(val label: String, val videoOnly: Boolean) {
    Quality("Qualidade", true),
    Audio("Áudio", false),
    Subtitles("Legendas", true),
    Playback("Reprodução", false),
}

/** Painel lateral: um menu suspenso seria encoberto pela janela nativa do vídeo. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSettingsPanel(
    player: PlayerController,
    tab: SettingsTab,
    onTabChange: (SettingsTab) -> Unit,
    onClose: () -> Unit,
    onPickSubtitle: () -> Unit,
    fullscreen: Boolean,
    onFullscreenChange: (Boolean) -> Unit,
) {
    val hasVideo = player.showsVideo
    val shown = if (tab.videoOnly && !hasVideo) SettingsTab.Playback else tab

    // Sobre o vídeo o painel é sempre escuro, como a barra de controles.
    MaterialTheme(colorScheme = if (hasVideo) AuroraDarkColors else MaterialTheme.colorScheme) {
    Surface(
        modifier = Modifier.width(320.dp).fillMaxHeight(),
        shape = RoundedCornerShape(topStart = 16.dp, bottomStart = 16.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
        // Com transparência o Material não deduz a cor do texto, que ficaria preto.
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Configurações", Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                GlyphButton(AuroraIcons.CLOSE, "Fechar configurações", onClick = onClose)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                SettingsTab.entries.filter { hasVideo || !it.videoOnly }.forEach {
                    FilterChip(selected = it == shown, onClick = { onTabChange(it) }, label = { Text(it.label) })
                }
            }
            HorizontalDivider(Modifier.padding(top = 10.dp), color = MaterialTheme.colorScheme.outlineVariant)
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(top = 4.dp)) {
                when (shown) {
                    SettingsTab.Quality -> QualitySettings(player)
                    SettingsTab.Audio -> AudioSettings(player)
                    SettingsTab.Subtitles -> SubtitleSettings(player, onPickSubtitle)
                    SettingsTab.Playback -> PlaybackSettings(player, hasVideo, fullscreen, onFullscreenChange)
                }
            }
        }
    }
    }
}

@Composable
private fun QualitySettings(player: PlayerController) {
    val videos = player.snapshot.tracks.filter { it.type == TrackType.Video && !it.albumArt }
    // Arquivos locais só oferecem escolha quando têm mais de uma faixa de vídeo.
    if (videos.size > 1) {
        Heading("Faixa de vídeo")
        videos.forEach { Choice(it.label, it.selected) { player.selectVideo(it.id) } }
    } else {
        Text("Automática: o arquivo tem uma única resolução.")
    }
    Heading("Informações do vídeo")
    val info = player.snapshot.video
    if (info == null) {
        Text("Ainda não disponíveis.")
        return
    }
    Text("Resolução: ${info.width}×${info.height}")
    info.codec?.let { Text("Codec de vídeo: $it") }
    info.framesPerSecond?.let { Text("Quadros por segundo: ${(it * 100).roundToInt() / 100.0}") }
    info.audioCodec?.let { Text("Codec de áudio: $it") }
}

@Composable
private fun AudioSettings(player: PlayerController) {
    Heading("Faixa de áudio")
    val tracks = player.snapshot.tracks.filter { it.type == TrackType.Audio }
    if (tracks.isEmpty()) Text("Nenhuma faixa de áudio.")
    tracks.forEach { Choice(it.label, it.selected) { player.selectAudio(it.id) } }
    Heading("Sincronização")
    Delay(player.audioDelayMs, player::changeAudioDelay)
    Heading("Volume")
    VolumeControl(player)
}

@Composable
private fun SubtitleSettings(player: PlayerController, onPickSubtitle: () -> Unit) {
    val tracks = player.snapshot.tracks.filter { it.type == TrackType.Subtitle }
    val active = tracks.any { it.selected }
    Heading("Faixa de legenda")
    Choice("Desativadas", !active) { player.selectSubtitle(null) }
    tracks.forEach { Choice(it.label, it.selected) { player.selectSubtitle(it.id) } }
    TextButton(onClick = onPickSubtitle) { Text("Carregar legenda externa") }
    if (active) {
        Heading("Sincronização")
        Delay(player.subtitleDelayMs) { player.adjustSubtitleDelay(it - player.subtitleDelayMs) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PlaybackSettings(
    player: PlayerController,
    hasVideo: Boolean,
    fullscreen: Boolean,
    onFullscreenChange: (Boolean) -> Unit,
) {
    Heading("Velocidade")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        PLAYBACK_SPEEDS.forEach {
            FilterChip(selected = it == player.speed, onClick = { player.changeSpeed(it) }, label = { Text("${it}x") })
        }
    }
    if (hasVideo) {
        Heading("Proporção")
        AspectRatio.entries.forEach { Choice(it.label, it == player.aspect) { player.changeAspect(it) } }
        Heading("Tela")
        TextButton(onClick = { onFullscreenChange(!fullscreen) }) {
            Text(if (fullscreen) "Sair da tela cheia" else "Tela cheia")
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(
        text,
        Modifier.padding(top = 16.dp, bottom = 6.dp),
        color = MaterialTheme.colorScheme.primary,
        style = MaterialTheme.typography.titleSmall,
    )
}

@Composable
private fun Choice(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 2.dp).clip(MaterialTheme.shapes.medium)
            .background(if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent)
            .selectable(selected, role = Role.RadioButton, onClick = onClick).padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected, onClick = null)
        Text(label, Modifier.padding(start = 10.dp))
    }
}

@Composable
private fun Delay(valueMs: Long, onChange: (Long) -> Unit) {
    Text("Atraso: $valueMs ms")
    Row {
        TextButton(onClick = { onChange(valueMs - 100) }) { Text("−0,1 s") }
        TextButton(onClick = { onChange(valueMs + 100) }) { Text("+0,1 s") }
        TextButton(onClick = { onChange(0) }, enabled = valueMs != 0L) { Text("Zerar") }
    }
}
