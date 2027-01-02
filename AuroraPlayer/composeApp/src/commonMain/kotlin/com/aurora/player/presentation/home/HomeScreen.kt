package com.aurora.player.presentation.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.albumsOf
import com.aurora.player.application.library.sortedMusic
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.components.hoverLift
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.model.Playlist
import com.aurora.player.navigation.Destination
import com.aurora.player.presentation.library.AlbumTile
import com.aurora.player.presentation.library.MediaRow

@Composable
fun HomeScreen(
    items: List<MediaItem>,
    onOpen: (Destination) -> Unit,
    onPlay: (List<MediaItem>, Int) -> Unit,
    onAddFolder: () -> Unit,
    onOpenFiles: () -> Unit,
    playlists: List<Playlist>,
    onContinue: (List<MediaItem>, Int) -> Unit,
) {
    val played = remember(items) { items.filter { it.lastPlayed > 0 }.sortedByDescending { it.lastPlayed }.take(12) }
    val shown = remember(items) {
        played.ifEmpty { items.sortedByDescending { it.addedAt }.take(12) }
    }
    val albums = remember(items) {
        albumsOf(items).sortedByDescending { album -> album.tracks.maxOf { it.addedAt } }.take(12)
    }
    val videos = remember(items) {
        items.filter { it.kind == MediaKind.Video }.sortedByDescending { it.addedAt }.take(5)
    }

    val favorites = remember(items) { items.filter { it.favorite }.take(12) }

    LazyColumn(
        Modifier.fillMaxSize().padding(horizontal = 20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            // O destaque fixo só aparece enquanto nada foi reproduzido.
            if (played.isNotEmpty()) {
                val slides = played.take(8)
                Slideshow(slides) { onContinue(slides, it) }
            } else Hero(
                hasMedia = items.isNotEmpty(),
                onPrimary = {
                    when {
                        items.isEmpty() -> onAddFolder()
                        played.isNotEmpty() -> onContinue(played, 0)
                        else -> {
                            val music = sortedMusic(items.filter { it.kind == MediaKind.Audio })
                            onPlay(music.ifEmpty { items }, 0)
                        }
                    }
                },
                onAddFolder = onAddFolder,
                onOpenFiles = onOpenFiles,
            )
        }
        if (shown.isNotEmpty()) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (played.isEmpty()) "Adicionados recentemente" else "Continue de onde parou",
                        Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    TextButton(onClick = { onOpen(if (played.isEmpty()) Destination.Library else Destination.History) }) {
                        Text("Ver mais →")
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(shown) { index, media -> ContinueCard(media) { onContinue(shown, index) } }
                }
            }
        }
        if (favorites.isNotEmpty()) {
            item {
                SectionTitle("Favoritos") { onOpen(Destination.Favorites) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    itemsIndexed(favorites) { index, media -> ContinueCard(media) { onPlay(favorites, index) } }
                }
            }
        }
        if (playlists.isNotEmpty()) {
            item {
                SectionTitle("Playlists") { onOpen(Destination.Playlists) }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(playlists) { playlist ->
                        Column(
                            Modifier.width(180.dp).hoverLift().clip(MaterialTheme.shapes.large)
                                .background(MaterialTheme.colorScheme.surface)
                                .clickable { onOpen(Destination.Playlists) }.padding(16.dp),
                        ) {
                            AuroraIcon(AuroraIcons.PLAYLIST)
                            Text(playlist.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("${playlist.paths.size} item(ns)", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
        if (albums.isNotEmpty()) {
            item {
                Text("Álbuns adicionados", style = MaterialTheme.typography.titleLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(albums) { album -> AlbumTile(album, Modifier.width(140.dp)) { onPlay(album.tracks, 0) } }
                }
            }
        }
        if (videos.isNotEmpty()) {
            item {
                Text("Vídeos adicionados", style = MaterialTheme.typography.titleLarge)
                videos.forEachIndexed { index, video -> MediaRow(video, onClick = { onPlay(videos, index) }) }
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, onMore: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleLarge)
        TextButton(onClick = onMore) { Text("Ver mais →") }
    }
}

@Composable
private fun ContinueCard(item: MediaItem, onPlay: () -> Unit) {
    Row(
        Modifier.width(260.dp).hoverLift().clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.surface)
            .clickable(onClick = onPlay).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = if (item.kind == MediaKind.Video) AuroraIcons.VIDEO else AuroraIcons.MUSIC
        CoverImage(item.cover, icon, Modifier.size(84.dp))
        Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
            Text(item.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(
                item.artist ?: if (item.kind == MediaKind.Video) "Vídeo" else "Artista desconhecido",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
        GlyphButton(AuroraIcons.PLAY, "Reproduzir ${item.title}", onClick = onPlay)
    }
}
