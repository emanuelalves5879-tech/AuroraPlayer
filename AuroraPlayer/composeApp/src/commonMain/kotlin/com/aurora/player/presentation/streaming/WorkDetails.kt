package com.aurora.player.presentation.streaming

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.streaming.Lookup
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.streaming.SearchResult
import com.aurora.player.domain.streaming.WorkInfo
import com.aurora.player.presentation.playlists.PauseShortcuts

/** Pôster e informações de um filme ou série; [actions] são os botões da página. */
@Composable
fun WorkHeader(info: WorkInfo?, name: String, cover: String?, actions: @Composable () -> Unit) {
    Row(Modifier.padding(vertical = 8.dp)) {
        CoverImage(cover, AuroraIcons.VIDEO, Modifier.width(120.dp).aspectRatio(2f / 3f))
        Column(Modifier.weight(1f).padding(start = 16.dp)) {
            Text(info?.title ?: name, style = MaterialTheme.typography.headlineMedium, maxLines = 2)
            if (info != null) {
                if (info.originalTitle != info.title) Text(info.originalTitle, style = MaterialTheme.typography.bodySmall)
                Text(
                    listOfNotNull(
                        info.year?.toString(),
                        info.genres.joinToString(", ").ifEmpty { null },
                        info.rating?.let { "Nota ${(it * 10).toInt() / 10.0}" },
                        info.certification?.let { "Classificação $it" },
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                )
                info.imdbId?.let { Text("IMDb: $it", style = MaterialTheme.typography.bodySmall) }
                if (info.overview.isNotEmpty()) {
                    Text(info.overview, Modifier.padding(top = 6.dp), maxLines = 5, overflow = TextOverflow.Ellipsis)
                }
            }
            Row { actions() }
        }
    }
}

/** Escolha manual da obra. A escolha, ou a remoção, não é desfeita pela busca automática. */
@Composable
fun MatchDialog(metadata: MetadataController, lookup: Lookup, onDismiss: () -> Unit) {
    PauseShortcuts()
    var name by remember { mutableStateOf(lookup.name) }
    var results by remember { mutableStateOf<List<SearchResult>?>(null) }
    val current = metadata.works[lookup.key]?.externalId

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Correspondência no TMDb") },
        text = {
            Column(Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                OutlinedTextField(name, { name = it }, label = { Text("Nome da obra") }, singleLine = true)
                TextButton(
                    onClick = { metadata.search(lookup.type, name) { results = it } },
                    enabled = name.isNotBlank() && !metadata.busy,
                ) { Text("Pesquisar") }
                if (metadata.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                metadata.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (results?.isEmpty() == true) Text("Nenhum resultado.")
                results.orEmpty().take(10).forEach { result ->
                    Column(
                        Modifier.fillMaxWidth().clickable(enabled = !metadata.busy) {
                            metadata.choose(lookup, result.externalId)
                            onDismiss()
                        }.padding(vertical = 8.dp),
                    ) {
                        Text(result.title + (result.year?.let { " ($it)" } ?: ""))
                        Text(result.overview, style = MaterialTheme.typography.bodySmall, maxLines = 2)
                    }
                }
                if (current != null) {
                    TextButton(
                        onClick = {
                            metadata.choose(lookup, current)
                            onDismiss()
                        },
                        enabled = !metadata.busy,
                    ) { Text("Atualizar os dados atuais") }
                    TextButton(
                        onClick = {
                            metadata.removeMatch(lookup.key)
                            onDismiss()
                        },
                        enabled = !metadata.busy,
                    ) { Text("Remover correspondência") }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}
