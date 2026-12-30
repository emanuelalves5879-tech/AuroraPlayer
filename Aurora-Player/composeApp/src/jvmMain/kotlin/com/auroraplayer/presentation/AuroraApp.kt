package com.auroraplayer.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.auroraplayer.application.LibraryState
import com.auroraplayer.domain.MediaItem
import com.auroraplayer.domain.MediaType
import java.awt.FileDialog
import java.awt.Frame
import java.nio.file.Paths

private val WindowBackground = Color(0xFF10141D)
private val PanelBackground = Color(0xFF191F2B)
private val Accent = Color(0xFF78A9FF)

@Composable
fun AuroraApp() {
    val library = remember { LibraryState() }
    var selectedSection by remember { mutableStateOf("Início") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Accent,
            background = WindowBackground,
            surface = PanelBackground
        )
    ) {
        Row(
            modifier = Modifier.fillMaxSize().background(WindowBackground)
        ) {
            Column(
                modifier = Modifier.width(190.dp).fillMaxHeight().background(PanelBackground).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "AURORA",
                    style = MaterialTheme.typography.titleLarge,
                    color = Accent,
                    modifier = Modifier.padding(vertical = 18.dp)
                )
                listOf("Início", "Biblioteca", "Playlists", "Favoritos").forEach { section ->
                    TextButton(
                        onClick = { selectedSection = section },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (selectedSection == section) "•  $section" else section,
                            color = if (selectedSection == section) Accent else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.fillMaxSize().padding(28.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("Aurora Player", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Sua mídia, em um só lugar.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(onClick = { chooseMediaFiles(library) }) {
                        Text("Adicionar arquivos")
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = PanelBackground)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(selectedSection, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "A fundação do Aurora Player está pronta para evoluir.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            "Esta versão inicial apresenta a estrutura visual. A reprodução de mídia será integrada em uma próxima etapa.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Text("Arquivos adicionados", style = MaterialTheme.typography.titleMedium)

                if (library.items.isEmpty()) {
                    Box(
                        modifier = Modifier.fillMaxWidth().weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Sua biblioteca está vazia.\nAdicione arquivos de áudio ou vídeo para começar.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(library.items) { item ->
                            Card(
                                colors = CardDefaults.cardColors(containerColor = PanelBackground),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(item.title)
                                        Text(
                                            item.type.name,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    }
                                    Text(
                                        item.path.fileName.toString(),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = Color(0xFF30394A))
                Text(
                    "Aurora Player • 0.1.0 • Fundação inicial",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

private fun chooseMediaFiles(library: LibraryState) {
    val dialog = FileDialog(null as Frame?, "Selecionar arquivos de mídia", FileDialog.LOAD)
    dialog.isMultipleMode = true
    dialog.isVisible = true

    val directory = dialog.directory ?: return
    dialog.files.forEach { file ->
        val path = Paths.get(directory, file.name)
        val extension = path.fileName.toString().substringAfterLast('.', "").lowercase()
        val type = when (extension) {
            "mp3", "wav", "flac", "m4a", "aac", "ogg", "opus" -> MediaType.AUDIO
            "mp4", "mkv", "avi", "mov", "webm", "mpeg", "mpg" -> MediaType.VIDEO
            else -> MediaType.UNKNOWN
        }
        library.add(
            MediaItem(
                path = path,
                title = path.fileName.toString().substringBeforeLast('.'),
                type = type
            )
        )
    }
}
