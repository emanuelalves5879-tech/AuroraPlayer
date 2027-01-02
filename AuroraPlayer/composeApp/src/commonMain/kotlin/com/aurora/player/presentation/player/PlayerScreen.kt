package com.aurora.player.presentation.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.design.theme.AuroraDarkColors
import com.aurora.player.domain.model.MediaItem
import kotlinx.coroutines.delay

private const val CONTROLS_TIMEOUT_MS = 7_000L

@Composable
fun PlayerScreen(
    player: PlayerController,
    item: MediaItem?,
    titleOf: (String) -> String,
    onToggleFavorite: (MediaItem) -> Unit,
    fullscreen: Boolean,
    userActivity: Int,
    onFullscreenChange: (Boolean) -> Unit,
    onClose: () -> Unit,
    onPickSubtitle: () -> Unit,
    queueOpen: Boolean,
    onToggleQueue: () -> Unit,
    videoSurface: @Composable (Modifier, Boolean) -> Unit,
) {
    var settingsTab by remember { mutableStateOf<SettingsTab?>(null) }
    // Fila e configurações dividem o mesmo espaço lateral: abrir uma fecha a outra.
    val openSettings: (SettingsTab) -> Unit = { tab ->
        if (queueOpen) onToggleQueue()
        settingsTab = if (settingsTab == tab) null else tab
    }
    val toggleQueue = {
        settingsTab = null
        onToggleQueue()
    }
    val settingsPanel: @Composable () -> Unit = {
        settingsTab?.let { tab ->
            PlayerSettingsPanel(
                player, tab,
                onTabChange = { settingsTab = it },
                onClose = { settingsTab = null },
                onPickSubtitle = onPickSubtitle,
                fullscreen = fullscreen,
                onFullscreenChange = onFullscreenChange,
            )
        }
    }
    val snapshot = player.snapshot

    if (!player.showsVideo) {
        MusicView(
            player, item, onToggleFavorite, onClose,
            queueOpen, toggleQueue,
            settingsOpen = settingsTab != null,
            onToggleSettings = { openSettings(SettingsTab.Playback) },
            settingsPanel = settingsPanel,
            titleOf = titleOf,
        )
        return
    }

    var controlsVisible by remember { mutableStateOf(true) }
    // Também some com o vídeo pausado, para os comandos do teclado mostrarem e esconderem a barra.
    val autoHide = !snapshot.ended && player.error == null && !queueOpen && settingsTab == null

    // Cada movimento do mouse ou tecla muda userActivity e reinicia a contagem.
    LaunchedEffect(userActivity, autoHide, player.current) {
        controlsVisible = true
        if (autoHide) {
            delay(CONTROLS_TIMEOUT_MS)
            controlsVisible = false
        }
    }

    val visible = controlsVisible || !autoHide
    Column(Modifier.fillMaxSize()) {
        // A caixa existe sempre, para a área do vídeo não ser recriada quando os controles somem.
        Box(Modifier.fillMaxWidth()) {
            if (visible) {
                MaterialTheme(colorScheme = AuroraDarkColors) {
                    Surface(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(item?.title ?: player.title, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            GlyphButton(AuroraIcons.OPEN_FILE, "Carregar legenda externa", onClick = onPickSubtitle)
                            GlyphButton(AuroraIcons.COLLAPSE, "Recolher player", onClick = onClose)
                        }
                    }
                }
            }
        }
        Row(Modifier.weight(1f).fillMaxWidth()) {
            videoSurface(Modifier.weight(1f).fillMaxHeight(), visible)
            if (queueOpen) QueuePanel(player, titleOf)
            MaterialTheme(colorScheme = AuroraDarkColors) { settingsPanel() }
        }
        if (visible) {
            MaterialTheme(colorScheme = AuroraDarkColors) {
                Surface(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(horizontal = 24.dp, vertical = 10.dp)) {
                        player.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                        SeekBar(player, Modifier.fillMaxWidth())
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            TextButton(onClick = { player.skip(-10_000) }) { Text("−10 s") }
                            TransportButtons(player)
                            TextButton(onClick = { player.skip(10_000) }) { Text("+10 s") }
                        }
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            VolumeControl(player)
                            Spacer(Modifier.weight(1f))
                            if (item != null) FavoriteButton(item, onToggleFavorite)
                            TextButton(onClick = { openSettings(SettingsTab.Playback) }) { Text("${player.speed}x") }
                            GlyphButton(AuroraIcons.SUBTITLES, "Legendas", active = settingsTab == SettingsTab.Subtitles) {
                                openSettings(SettingsTab.Subtitles)
                            }
                            GlyphButton(AuroraIcons.MUSIC, "Faixa de áudio", active = settingsTab == SettingsTab.Audio) {
                                openSettings(SettingsTab.Audio)
                            }
                            GlyphButton(AuroraIcons.PLAYLIST, "Fila de reprodução", active = queueOpen, onClick = toggleQueue)
                            GlyphButton(AuroraIcons.SETTINGS, "Configurações do vídeo", active = settingsTab == SettingsTab.Quality) {
                                openSettings(SettingsTab.Quality)
                            }
                            GlyphButton(
                                if (fullscreen) AuroraIcons.EXIT_FULLSCREEN else AuroraIcons.FULLSCREEN,
                                if (fullscreen) "Sair da tela cheia" else "Tela cheia",
                            ) { onFullscreenChange(!fullscreen) }
                        }
                    }
                }
            }
        }
    }
}
