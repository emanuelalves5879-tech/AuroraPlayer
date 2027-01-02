package com.aurora.player.presentation.playlists

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.LibraryController
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.Playlist
import com.aurora.player.presentation.library.MediaRow

@Composable
fun PlaylistsScreen(library: LibraryController, onPlay: (List<MediaItem>, Int) -> Unit) {
    var openId by remember { mutableStateOf<Long?>(null) }
    var creating by remember { mutableStateOf(false) }
    val open = library.playlists.firstOrNull { it.id == openId }

    if (open != null) {
        PlaylistDetail(library, open, onPlay) { openId = null }
    } else {
        Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            Button(onClick = { creating = true }) { Text("Nova playlist") }
            if (library.playlists.isEmpty()) {
                Text(
                    "Nenhuma playlist. Crie uma aqui ou use o botão + nas listas de músicas e vídeos.",
                    Modifier.padding(vertical = 16.dp),
                )
            }
            LazyColumn(Modifier.padding(top = 8.dp)) {
                items(library.playlists, key = { it.id }) { playlist ->
                    Row(
                        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                            .clickable { openId = playlist.id }.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        AuroraIcon(AuroraIcons.PLAYLIST)
                        Spacer(Modifier.width(16.dp))
                        Text(playlist.name, Modifier.weight(1f), maxLines = 1)
                        Text("${playlist.paths.size} item(ns)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
    if (creating) NameDialog("Nova playlist", "", { library.createPlaylist(it) }) { creating = false }
}

@Composable
private fun PlaylistDetail(
    library: LibraryController,
    playlist: Playlist,
    onPlay: (List<MediaItem>, Int) -> Unit,
    onBack: () -> Unit,
) {
    var renaming by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf(false) }
    // Arquivos fora da biblioteca ficam guardados na playlist, mas não aparecem.
    val tracks = remember(playlist, library.items) {
        val byPath = library.items.associateBy { it.path }
        playlist.paths.mapNotNull(byPath::get)
    }

    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 16.dp)) { Text("← Voltar") }
        Row(Modifier.padding(horizontal = 24.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(playlist.name, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge, maxLines = 1)
            Button(onClick = { onPlay(tracks, 0) }, enabled = tracks.isNotEmpty()) { Text("Reproduzir") }
            GlyphButton(AuroraIcons.EDIT, "Renomear playlist") { renaming = true }
            GlyphButton(AuroraIcons.DELETE, "Excluir playlist") { deleting = true }
        }
        if (tracks.isEmpty()) {
            Text("Playlist vazia. Use o botão + nas listas de músicas e vídeos.", Modifier.padding(24.dp))
        }
        LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            itemsIndexed(tracks, key = { _, item -> item.path }) { index, item ->
                MediaRow(item, onClick = { onPlay(tracks, index) }) {
                    if (index > 0) {
                        GlyphButton(AuroraIcons.EXPAND, "Mover para cima") {
                            library.swapInPlaylist(playlist.id, item.path, tracks[index - 1].path)
                        }
                    }
                    if (index < tracks.lastIndex) {
                        GlyphButton(AuroraIcons.COLLAPSE, "Mover para baixo") {
                            library.swapInPlaylist(playlist.id, item.path, tracks[index + 1].path)
                        }
                    }
                    GlyphButton(AuroraIcons.CLOSE, "Tirar da playlist") {
                        library.removeFromPlaylist(playlist.id, item.path)
                    }
                }
            }
        }
    }
    if (renaming) {
        NameDialog("Renomear playlist", playlist.name, { library.renamePlaylist(playlist.id, it) }) { renaming = false }
    }
    if (deleting) {
        ConfirmDialog(
            "Excluir playlist?",
            "“${playlist.name}” será excluída. Os arquivos continuam no computador e na biblioteca.",
            "Excluir",
            onConfirm = {
                library.deletePlaylist(playlist.id)
                onBack()
            },
        ) { deleting = false }
    }
}
