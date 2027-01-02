package com.aurora.player.presentation.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aurora.player.design.components.AccentGradient
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons

/** Destaque da tela inicial. O céu e a cidade são desenhados pelo próprio aplicativo. */
@Composable
fun Hero(hasMedia: Boolean, onPrimary: () -> Unit, onAddFolder: () -> Unit, onOpenFiles: () -> Unit) {
    var menuOpen by remember { mutableStateOf(false) }
    Box(Modifier.fillMaxWidth().height(230.dp).clip(MaterialTheme.shapes.large)) {
        Skyline(Modifier.fillMaxSize())
        Column(Modifier.align(Alignment.CenterStart).padding(start = 32.dp)) {
            Text("Aurora Player", color = Color.White, style = MaterialTheme.typography.headlineLarge)
            Text("Sua música e vídeos, ainda melhores.", color = Color(0xFFE5E7F5))
            Row(
                Modifier.padding(top = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    Modifier.clip(MaterialTheme.shapes.large).background(AccentGradient)
                        .clickable(onClick = onPrimary).padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    AuroraIcon(AuroraIcons.PLAY, color = Color.White)
                    Text(if (hasMedia) "Reproduzir agora" else "Adicionar pasta", color = Color.White)
                }
                Box {
                    Box(
                        Modifier.size(42.dp).clip(CircleShape).background(Color(0x55FFFFFF))
                            .clickable { menuOpen = true }.semantics { contentDescription = "Mais ações" },
                        contentAlignment = Alignment.Center,
                    ) { AuroraIcon(AuroraIcons.MORE, size = 18.sp, color = Color.White) }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(text = { Text("Adicionar pasta") }, onClick = { menuOpen = false; onAddFolder() })
                        DropdownMenuItem(text = { Text("Abrir arquivos") }, onClick = { menuOpen = false; onOpenFiles() })
                    }
                }
            }
        }
    }
}

@Composable
private fun Skyline(modifier: Modifier) {
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(Color(0xFF151B46), Color(0xFF4A3A86), Color(0xFFD9798F))))
        drawCircle(
            Brush.radialGradient(listOf(Color(0xAAFFC9A8), Color(0x00FFC9A8)), Offset(size.width * 0.74f, size.height * 0.8f), size.height * 0.7f),
            radius = size.height * 0.7f,
            center = Offset(size.width * 0.74f, size.height * 0.8f),
        )
        // Posições pseudoaleatórias fixas, para o desenho não mudar a cada quadro.
        for (i in 0 until 50) {
            val star = Offset((i * 137 % 997) / 997f * size.width, (i * 71 % 101) / 101f * size.height * 0.5f)
            drawCircle(Color.White.copy(alpha = 0.3f + i % 4 * 0.15f), 1.2f, star)
        }
        val width = size.width / 36
        for (i in 0 until 36) {
            val height = size.height * (0.1f + (i * 53 % 17) / 17f * 0.28f)
            val x = i * width
            drawRect(Color(0xFF121735), Offset(x, size.height - height), Size(width * 0.86f, height))
            if (i % 2 == 0) {
                drawRect(Color(0xFFFFC978), Offset(x + width * 0.3f, size.height - height * 0.7f), Size(3f, 4f))
            }
        }
        drawRect(Brush.horizontalGradient(listOf(Color(0xCC0F1430), Color(0x000F1430)), endX = size.width * 0.65f))
    }
}
