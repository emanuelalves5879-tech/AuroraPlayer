package com.aurora.player.presentation.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.LibraryController
import com.aurora.player.domain.model.MediaKind

@Composable
fun LibraryScreen(library: LibraryController, onAddFolder: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val videos = library.items.count { it.kind == MediaKind.Video }
        Text("${library.items.size - videos} músicas · $videos vídeos")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = onAddFolder, enabled = !library.scanning) { Text("Adicionar pasta") }
            OutlinedButton(onClick = library::rescan, enabled = !library.scanning && library.folders.isNotEmpty()) {
                Text("Atualizar")
            }
        }
        if (library.scanning) {
            LinearProgressIndicator(Modifier.fillMaxWidth())
            Text(library.progress, style = MaterialTheme.typography.bodySmall)
        }
        library.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        library.folders.forEach { folder ->
            Surface(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
                Row(Modifier.padding(start = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(folder, Modifier.weight(1f))
                    TextButton(onClick = { library.removeFolder(folder) }, enabled = !library.scanning) {
                        Text("Remover pasta")
                    }
                }
            }
        }
        Text(
            "Remover da biblioteca nunca apaga os arquivos do computador.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
