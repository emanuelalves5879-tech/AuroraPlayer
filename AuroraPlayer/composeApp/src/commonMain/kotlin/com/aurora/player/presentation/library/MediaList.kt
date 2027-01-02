package com.aurora.player.presentation.library

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.presentation.player.FavoriteButton
import com.aurora.player.presentation.player.formatTime
import com.aurora.player.presentation.playlists.LocalAddToPlaylist

@Composable
fun MediaList(
    items: List<MediaItem>,
    onPlay: (List<MediaItem>, Int) -> Unit,
    onHide: (MediaItem) -> Unit,
    onFavorite: (MediaItem) -> Unit,
) {
    if (items.isEmpty()) {
        Text("Nada encontrado.", Modifier.padding(24.dp))
        return
    }
    LazyColumn(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        itemsIndexed(items, key = { _, item -> item.path }) { index, item ->
            MediaRow(item, onClick = { onPlay(items, index) }, onHide = { onHide(item) }, onFavorite = onFavorite)
        }
    }
}

@Composable
fun MediaRow(
    item: MediaItem,
    onClick: () -> Unit,
    onHide: (() -> Unit)? = null,
    onFavorite: ((MediaItem) -> Unit)? = null,
    actions: @Composable () -> Unit = {},
) {
    val addToPlaylist = LocalAddToPlaylist.current
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onClick).padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val icon = if (item.kind == MediaKind.Video) AuroraIcons.VIDEO else AuroraIcons.MUSIC
        CoverImage(item.cover, icon, Modifier.size(40.dp))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(item.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
            val details = listOfNotNull(item.artist, item.album).joinToString(" · ")
            if (details.isNotEmpty()) {
                Text(
                    details,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Text(formatTime(item.durationMs), style = MaterialTheme.typography.bodySmall)
        if (onFavorite != null) {
            FavoriteButton(item, onFavorite)
            if (addToPlaylist != null) {
                GlyphButton(AuroraIcons.ADD, "Adicionar à playlist") { addToPlaylist(item) }
            }
        }
        actions()
        if (onHide != null) TextButton(onClick = onHide) { Text("Remover") }
    }
}
