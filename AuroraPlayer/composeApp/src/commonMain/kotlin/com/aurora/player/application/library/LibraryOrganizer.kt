package com.aurora.player.application.library

import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind

const val UNKNOWN_ARTIST = "Artista desconhecido"

data class Album(val title: String, val artist: String, val cover: String?, val tracks: List<MediaItem>)

data class Artist(val name: String, val tracks: List<MediaItem>)

private val albumOrder = compareBy<MediaItem>({ it.track }, { it.title.lowercase() })

fun albumsOf(items: List<MediaItem>): List<Album> = items
    .filter { it.kind == MediaKind.Audio && !it.album.isNullOrBlank() }
    .groupBy { it.album!!.lowercase() to (it.albumArtist ?: it.artist ?: UNKNOWN_ARTIST).lowercase() }
    .values
    .map { tracks ->
        val first = tracks.first()
        Album(
            title = first.album!!,
            artist = first.albumArtist ?: first.artist ?: UNKNOWN_ARTIST,
            cover = tracks.firstNotNullOfOrNull { it.cover },
            tracks = tracks.sortedWith(albumOrder),
        )
    }
    .sortedBy { fold(it.title) }

fun artistsOf(items: List<MediaItem>): List<Artist> = items
    .filter { it.kind == MediaKind.Audio }
    .groupBy { (it.artist ?: UNKNOWN_ARTIST).lowercase() }
    .values
    .map { tracks -> Artist(tracks.first().artist ?: UNKNOWN_ARTIST, sortedMusic(tracks)) }
    .sortedBy { fold(it.name) }

fun sortedMusic(items: List<MediaItem>): List<MediaItem> = items.sortedWith(
    compareBy<MediaItem>({ fold(it.artist.orEmpty()) }, { fold(it.album.orEmpty()) }).then(albumOrder),
)

private const val ACCENTED = "áàâãäéèêëíìîïóòôõöúùûüçñ"
private const val PLAIN = "aaaaaeeeeiiiiooooouuuucn"

private fun fold(text: String): String = text.lowercase()
    .map { char -> ACCENTED.indexOf(char).let { if (it >= 0) PLAIN[it] else char } }
    .joinToString("")

/** Busca sem diferenciar maiúsculas nem acentos; todas as palavras precisam aparecer. */
fun search(items: List<MediaItem>, query: String): List<MediaItem> {
    val words = fold(query).split(' ').filter { it.isNotBlank() }
    if (words.isEmpty()) return items
    return items.filter { item ->
        val text = fold(listOfNotNull(item.title, item.artist, item.album).joinToString(" "))
        words.all { it in text }
    }
}
