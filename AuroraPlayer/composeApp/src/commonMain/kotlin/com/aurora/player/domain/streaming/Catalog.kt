package com.aurora.player.domain.streaming

import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind

/** Um episódio ou filme; [files] tem mais de um item quando há cópias em resoluções ou pastas diferentes. */
data class Title(val identity: MediaIdentity, val files: List<MediaItem>) {
    val main: MediaItem get() = files.first()
}

data class Show(val name: String, val episodes: List<Title>) {
    /** Temporadas em ordem, com os especiais no fim. */
    val seasons: List<Int?> get() = episodes.map { it.identity.season }.distinct()
        .sortedBy { if (it == 0) Int.MAX_VALUE else it ?: -1 }

    fun episodesOf(season: Int?): List<Title> =
        episodes.filter { it.identity.season == season }.sortedBy { it.identity.episode ?: 0 }

    val cover: String? get() = episodes.firstNotNullOfOrNull { it.main.cover }
    val addedAt: Long get() = episodes.maxOf { it.main.addedAt }
    val year: Int? get() = episodes.firstNotNullOfOrNull { it.identity.year }
    val uncertain: Boolean get() = episodes.any { it.identity.uncertain }
}

data class Catalog(val shows: List<Show>, val movies: List<Title>, val others: List<Title>)

/** Ignora espaços, pontuação e maiúsculas: "BlackClover" e "Black Clover" são a mesma obra. */
private fun key(name: String) = name.lowercase().filter { it.isLetterOrDigit() }

fun buildCatalog(items: List<MediaItem>, corrections: Map<String, MediaIdentity>): Catalog {
    val videos = items.filter { it.kind == MediaKind.Video }
        .map { (corrections[it.path] ?: identify(it.path)) to it }

    fun titles(entries: List<Pair<MediaIdentity, MediaItem>>, id: (MediaIdentity, MediaItem) -> String) =
        entries.groupBy { id(it.first, it.second) }.values.map { copies ->
            // A correção manual prevalece; entre cópias, a maior vem primeiro.
            val ordered = copies.sortedByDescending { it.second.size }
            val identity = ordered.firstOrNull { it.first.manual }?.first ?: ordered.first().first
            Title(identity, ordered.map { it.second })
        }

    val shows = videos.filter { it.first.type == ContentType.Series }
        .groupBy { key(it.first.name) }.values.map { entries ->
            // "Black Clover" é preferido a "BlackClover" como nome exibido.
            val name = entries.map { it.first.name }.maxBy { it.count { char -> char == ' ' } }
            Show(name, titles(entries) { identity, item ->
                identity.episode?.let { "${identity.season}/$it" } ?: item.path
            })
        }
    val movies = titles(videos.filter { it.first.type == ContentType.Movie }) { identity, _ ->
        "${key(identity.name)}/${identity.year}"
    }
    val others = titles(videos.filter { it.first.type == ContentType.Other }) { _, item -> item.path }
    return Catalog(shows, movies, others)
}
