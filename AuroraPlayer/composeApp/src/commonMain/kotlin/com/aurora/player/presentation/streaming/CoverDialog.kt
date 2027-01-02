package com.aurora.player.presentation.streaming

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aurora.player.application.streaming.Lookup
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.presentation.playlists.PauseShortcuts

/** [pickImage] abre o seletor de arquivos e devolve a cópia guardada pelo aplicativo. */
@Composable
fun CoverDialog(metadata: MetadataController, lookup: Lookup, pickImage: () -> String?, onDismiss: () -> Unit) {
    PauseShortcuts()
    var posters by remember { mutableStateOf<List<String>?>(null) }
    val matched = metadata.works[lookup.key]?.externalId != null
    fun choose(path: String?) {
        metadata.setCover(lookup.key, path)
        onDismiss()
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Trocar capa") },
        text = {
            Column {
                TextButton(onClick = { pickImage()?.let(::choose) }) { Text("Escolher imagem do computador") }
                if (lookup.key in metadata.covers) {
                    TextButton(onClick = { choose(null) }) { Text("Voltar à capa automática") }
                }
                when {
                    metadata.artworkKey.isEmpty() ->
                        Text("Para ver pôsteres do Fanart.tv, informe a chave em Configurações.")
                    !metadata.enabled || !matched ->
                        Text("Os pôsteres do Fanart.tv exigem uma correspondência no TMDb.")
                    else -> TextButton(
                        onClick = { metadata.posters(lookup) { posters = it } },
                        enabled = !metadata.busy,
                    ) { Text("Buscar no Fanart.tv") }
                }
                if (metadata.busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                metadata.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                if (posters?.isEmpty() == true) Text("Nenhum pôster encontrado.")
                Row(
                    Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    posters.orEmpty().forEach { path ->
                        CoverImage(
                            path, AuroraIcons.VIDEO,
                            Modifier.width(100.dp).aspectRatio(2f / 3f).clickable { choose(path) },
                        )
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Fechar") } },
    )
}
