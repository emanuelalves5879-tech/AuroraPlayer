package com.aurora.player.presentation.streaming

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aurora.player.application.streaming.StreamingController
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.Title
import com.aurora.player.presentation.playlists.PauseShortcuts

@Composable
fun CorrectionDialog(title: Title, streaming: StreamingController, onDismiss: () -> Unit) {
    PauseShortcuts()
    val identity = title.identity
    val paths = title.files.map { it.path }
    var type by remember { mutableStateOf(identity.type) }
    var name by remember { mutableStateOf(identity.name) }
    var season by remember { mutableStateOf(identity.season?.toString().orEmpty()) }
    var episode by remember { mutableStateOf(identity.episode?.toString().orEmpty()) }
    var year by remember { mutableStateOf(identity.year?.toString().orEmpty()) }
    val valid = name.isNotBlank() && (type != ContentType.Series || episode.toIntOrNull() != null)
    fun digits(value: String) = value.filter { it.isDigit() }.take(4)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Corrigir identificação") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(title.main.path, style = MaterialTheme.typography.bodySmall)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ContentType.entries.forEach {
                        FilterChip(selected = it == type, onClick = { type = it }, label = { Text(it.label) })
                    }
                }
                OutlinedTextField(name, { name = it }, label = { Text("Nome") }, singleLine = true)
                if (type == ContentType.Series) {
                    OutlinedTextField(
                        season, { season = digits(it) },
                        label = { Text("Temporada (0 = especiais; vazio = absoluta)") }, singleLine = true,
                    )
                    OutlinedTextField(episode, { episode = digits(it) }, label = { Text("Episódio") }, singleLine = true)
                } else {
                    OutlinedTextField(year, { year = digits(it) }, label = { Text("Ano") }, singleLine = true)
                }
                if (identity.manual) {
                    TextButton(onClick = {
                        streaming.restoreAutomatic(paths)
                        onDismiss()
                    }) { Text("Voltar à identificação automática") }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    val series = type == ContentType.Series
                    streaming.correct(paths) {
                        identity.copy(
                            type = type,
                            name = name.trim(),
                            season = if (series) season.toIntOrNull() else null,
                            episode = if (series) episode.toIntOrNull() else null,
                            year = if (series) identity.year else year.toIntOrNull(),
                        )
                    }
                    onDismiss()
                },
            ) { Text("Salvar") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
