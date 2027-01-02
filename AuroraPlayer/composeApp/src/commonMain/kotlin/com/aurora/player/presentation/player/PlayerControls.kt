package com.aurora.player.presentation.player

import androidx.compose.foundation.background
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.border
import androidx.compose.foundation.LocalIndication
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController
import com.aurora.player.application.player.RepeatMode
import com.aurora.player.design.components.AccentGradient
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.components.ThinSlider
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons

fun formatTime(ms: Long): String {
    val total = ms / 1000
    val hours = total / 3600
    val minutes = total / 60 % 60
    val seconds = (total % 60).toString().padStart(2, '0')
    return if (hours > 0) "$hours:${minutes.toString().padStart(2, '0')}:$seconds" else "$minutes:$seconds"
}

@Composable
fun SeekBar(player: PlayerController, modifier: Modifier = Modifier, color: Color = MaterialTheme.colorScheme.primary) {
    var dragged by remember { mutableStateOf<Float?>(null) }
    val duration = player.snapshot.durationMs
    val fraction = if (duration > 0) player.snapshot.positionMs.toFloat() / duration else 0f
    val shown = dragged ?: fraction.coerceIn(0f, 1f)

    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        Text(formatTime((shown * duration).toLong()), style = MaterialTheme.typography.bodySmall)
        ThinSlider(
            value = shown,
            label = "Posição",
            color = color,
            onChange = { if (duration > 0) dragged = it },
            onFinished = {
                dragged?.let { player.seekTo((it * duration).toLong()) }
                dragged = null
            },
            modifier = Modifier.weight(1f).padding(horizontal = 12.dp),
        )
        Text(formatTime(duration), style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun TransportButtons(player: PlayerController, modifier: Modifier = Modifier) {
    val playing = !player.snapshot.paused && !player.snapshot.ended
    Row(modifier, horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        GlyphButton(AuroraIcons.PREVIOUS, "Anterior", onClick = player::previous)
        val label = if (playing) "Pausar" else "Reproduzir"
        val interaction = remember { MutableInteractionSource() }
        val hovered by interaction.collectIsHoveredAsState()
        val pressed by interaction.collectIsPressedAsState()
        val focused by interaction.collectIsFocusedAsState()
        val scale by animateFloatAsState(if (pressed) 0.94f else if (hovered) 1.06f else 1f, tween(150))
        Box(
            Modifier.padding(horizontal = 6.dp).size(44.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape).background(AccentGradient)
                .border(2.dp, if (focused) MaterialTheme.colorScheme.onSurface else Color.Transparent, CircleShape)
                .hoverable(interaction)
                .clickable(interaction, LocalIndication.current, onClick = player::togglePlay)
                .semantics { contentDescription = label },
            contentAlignment = Alignment.Center,
        ) {
            AuroraIcon(if (playing) AuroraIcons.PAUSE else AuroraIcons.PLAY, size = 18.sp, color = Color.White)
        }
        GlyphButton(AuroraIcons.NEXT, "Próximo", onClick = player::next)
    }
}

@Composable
fun VolumeControl(player: PlayerController) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        val muted = player.volume == 0f
        GlyphButton(
            if (muted) AuroraIcons.MUTE else AuroraIcons.VOLUME,
            if (muted) "Ativar som" else "Silenciar",
            onClick = player::toggleMute,
        )
        ThinSlider(player.volume, "Volume", player::changeVolume, Modifier.width(80.dp))
    }
}

@Composable
fun ShuffleButton(player: PlayerController) {
    GlyphButton(AuroraIcons.SHUFFLE, "Aleatório", active = player.shuffle, onClick = player::toggleShuffle)
}

@Composable
fun RepeatButton(player: PlayerController) {
    GlyphButton(
        if (player.repeat == RepeatMode.One) AuroraIcons.REPEAT_ONE else AuroraIcons.REPEAT,
        player.repeat.label,
        active = player.repeat != RepeatMode.Off,
        onClick = player::cycleRepeat,
    )
}
