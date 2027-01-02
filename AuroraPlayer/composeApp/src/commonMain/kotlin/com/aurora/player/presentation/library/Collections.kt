package com.aurora.player.presentation.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.aurora.player.design.components.LocalArtistPhotos
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Alignment
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.Album
import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.library.albumsOf
import com.aurora.player.application.library.artistsOf
import com.aurora.player.application.library.sortedMusic
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.EmptyState
import com.aurora.player.design.components.hoverLift
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.navigation.Destination
import com.aurora.player.presentation.common.EmptyPage

private typealias Play = (List<MediaItem>, Int) -> Unit

@Composable
fun MusicScreen(library: LibraryController, onPlay: Play) {
    val music = remember(library.items) { sortedMusic(library.items.filter { it.kind == MediaKind.Audio }) }
    if (music.isEmpty()) EmptyPage(Destination.Music) else MediaList(music, onPlay, library::hide, library::toggleFavorite)
}

@Composable
fun VideosScreen(library: LibraryController, onPlay: Play) {
    val videos = remember(library.items) {
        library.items.filter { it.kind == MediaKind.Video }.sortedBy { it.title.lowercase() }
    }
    if (videos.isEmpty()) EmptyPage(Destination.Videos) else MediaList(videos, onPlay, library::hide, library::toggleFavorite)
}

@Composable
fun FavoritesScreen(library: LibraryController, onPlay: Play) {
    val favorites = library.items.filter { it.favorite }
    if (favorites.isEmpty()) {
        EmptyPage(Destination.Favorites)
    } else {
        MediaList(favorites, onPlay, library::hide, library::toggleFavorite)
    }
}

@Composable
fun HistoryScreen(library: LibraryController, onPlay: Play) {
    val history = library.items.filter { it.lastPlayed > 0 }.sortedByDescending { it.lastPlayed }
    if (history.isEmpty()) {
        EmptyPage(Destination.History)
    } else {
        MediaList(history, onPlay, library::hide, library::toggleFavorite)
    }
}

@Composable
fun AlbumsScreen(library: LibraryController, onPlay: Play) {
    val albums = remember(library.items) { albumsOf(library.items) }
    var selected by remember { mutableStateOf<Pair<String, String>?>(null) }
    val open = albums.firstOrNull { it.title to it.artist == selected }

    when {
        albums.isEmpty() -> EmptyPage(Destination.Albums)
        open != null -> Detail("${open.title} · ${open.artist}", open.tracks, onPlay, library) { selected = null }
        else -> LazyVerticalGrid(
            columns = GridCells.Adaptive(160.dp),
            modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            items(albums) { album -> AlbumTile(album, Modifier.fillMaxWidth()) { selected = album.title to album.artist } }
        }
    }
}

@Composable
fun AlbumTile(album: Album, modifier: Modifier, onClick: () -> Unit) {
    Column(modifier.hoverLift().clickable(onClick = onClick)) {
        CoverImage(album.cover, AuroraIcons.ALBUM, Modifier.fillMaxWidth().aspectRatio(1f))
        Text(album.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(
            album.artist,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
        )
    }
}

@Composable
fun ArtistsScreen(library: LibraryController, onPlay: Play) {
    val artists = remember(library.items) { artistsOf(library.items) }
    var selected by remember { mutableStateOf<String?>(null) }
    val open = artists.firstOrNull { it.name == selected }
    val photos = LocalArtistPhotos.current

    when {
        artists.isEmpty() -> EmptyState(AuroraIcons.ARTIST, Destination.Artists.emptyTitle, Destination.Artists.emptyMessage)
        open != null -> Detail(open.name, open.tracks, onPlay, library) { selected = null }
        else -> LazyColumn(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
            items(artists, key = { it.name }) { artist ->
                Row(
                    Modifier.fillMaxWidth().clickable { selected = artist.name }.padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CoverImage(
                        photos[artist.name.lowercase()] ?: artist.tracks.firstNotNullOfOrNull { it.cover },
                        AuroraIcons.ARTIST,
                        Modifier.size(52.dp).clip(CircleShape),
                    )
                    Column(Modifier.weight(1f).padding(start = 14.dp)) {
                        Text(artist.name)
                        Text("${artist.tracks.size} música(s)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
private fun Detail(
    title: String,
    tracks: List<MediaItem>,
    onPlay: Play,
    library: LibraryController,
    onBack: () -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        TextButton(onClick = onBack, modifier = Modifier.padding(horizontal = 16.dp)) { Text("← Voltar") }
        Text(title, Modifier.padding(horizontal = 24.dp), style = MaterialTheme.typography.titleLarge)
        MediaList(tracks, onPlay, library::hide, library::toggleFavorite)
    }
}
