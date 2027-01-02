package com.aurora.player.presentation.streaming

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.aurora.player.domain.streaming.workKey
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.application.streaming.Lookup
import com.aurora.player.application.streaming.lookup
import com.aurora.player.domain.streaming.ABSOLUTE_SEASON
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.streaming.StreamingController
import com.aurora.player.design.components.CoverImage
import com.aurora.player.design.components.GlyphButton
import com.aurora.player.design.components.hoverLift
import com.aurora.player.design.icons.AuroraIcons
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.Show
import com.aurora.player.domain.streaming.Title
import com.aurora.player.domain.streaming.buildCatalog
import com.aurora.player.presentation.player.formatTime
import com.aurora.player.presentation.playlists.NameDialog

private enum class SortOrder(val label: String) { Name("Nome"), Recent("Adicionados"), Year("Ano") }

private data class Card(
    val name: String,
    val detail: String,
    val cover: String?,
    val addedAt: Long,
    val year: Int?,
    val missing: Boolean,
    val genres: List<String>,
    val poster: Boolean,
    val open: () -> Unit,
    val edit: (() -> Unit)?,
)

@Composable
fun StreamingScreen(
    library: LibraryController,
    streaming: StreamingController,
    metadata: MetadataController,
    query: String,
    onResume: (List<MediaItem>, Int) -> Unit,
    onAddFolder: () -> Unit,
    findMissing: suspend (List<String>) -> Set<String>,
    pickImage: () -> String?,
) {
    val catalog = remember(library.items, streaming.corrections) { buildCatalog(library.items, streaming.corrections) }
    // Verificado fora da interface; unidades desconectadas podem demorar a responder.
    val missing by produceState(emptySet<String>(), library.items, library.scanning) {
        value = findMissing(library.items.map { it.path })
    }
    var type by remember { mutableStateOf(ContentType.Series) }
    var order by remember { mutableStateOf(SortOrder.Name) }
    var openShow by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<Title?>(null) }
    var openMovie by remember { mutableStateOf<String?>(null) }
    var matching by remember { mutableStateOf<Lookup?>(null) }
    var genre by remember { mutableStateOf<String?>(null) }
    var changingCover by remember { mutableStateOf<Lookup?>(null) }
    val show = catalog.shows.firstOrNull { it.name == openShow }
    fun movieKey(title: Title) = workKey(ContentType.Movie, title.identity.name, title.identity.year)
    val movie = catalog.movies.firstOrNull { movieKey(it) == openMovie }
    // Só considera dados de uma correspondência confirmada.
    fun info(key: String) = metadata.works[key]?.takeIf { it.externalId != null }
    LaunchedEffect(catalog, metadata.apiKey) { metadata.sync(catalog) }

    fun unavailable(title: Title) = title.files.all { it.path in missing }
    // Reproduz a sequência a partir do item escolhido, usando a primeira cópia disponível de cada um.
    fun play(titles: List<Title>, chosen: Title) {
        val available = titles.filterNot(::unavailable)
        val index = available.indexOf(chosen)
        if (index < 0) return
        onResume(available.map { title -> title.files.first { it.path !in missing } }, index)
    }

    fun titleCard(title: Title, list: List<Title>) = Card(
        name = title.identity.name,
        detail = listOfNotNull(
            title.identity.year?.toString(),
            title.identity.resolution,
            "${title.files.size} cópias".takeIf { title.files.size > 1 },
        ).joinToString(" · "),
        cover = title.main.cover,
        addedAt = title.main.addedAt,
        year = title.identity.year,
        missing = unavailable(title),
        genres = emptyList(),
        poster = false,
        open = { play(list, title) },
        edit = { editing = title },
    )

    Column(Modifier.fillMaxSize().padding(horizontal = 24.dp)) {
        if (show != null) {
            ShowDetail(
                show, streaming, metadata, ::unavailable,
                onBack = { openShow = null },
                onRenamed = { openShow = it },
                onPlay = ::play,
                onMatch = { matching = it },
                onCover = { changingCover = it },
                onEdit = { editing = it },
            )
        } else if (movie != null) {
            TextButton(onClick = { openMovie = null }) { Text("← Voltar") }
            val key = movieKey(movie)
            val movieLookup = Lookup(ContentType.Movie, movie.identity.name, movie.identity.year, emptySet())
            WorkHeader(info(key), movie.identity.name, metadata.covers[key] ?: info(key)?.poster ?: movie.main.cover) {
                Button(onClick = { play(listOf(movie), movie) }, enabled = !unavailable(movie)) {
                    Text(if (unavailable(movie)) "Indisponível" else "Assistir")
                }
                TextButton(onClick = { editing = movie }) { Text("Corrigir arquivo") }
                TextButton(onClick = { changingCover = movieLookup }) { Text("Trocar capa") }
                if (metadata.enabled) {
                    TextButton(onClick = { matching = movieLookup }) { Text("Corrigir no TMDb") }
                }
            }
            Text(
                listOfNotNull(movie.identity.resolution, formatTime(movie.main.durationMs), movie.main.path)
                    .joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
            )
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                ContentType.entries.forEach {
                    FilterChip(selected = it == type, onClick = { type = it }, label = { Text(it.label) })
                }
                Spacer(Modifier.weight(1f))
                TextButton(onClick = { order = SortOrder.entries[(order.ordinal + 1) % SortOrder.entries.size] }) {
                    Text("Ordem: ${order.label}")
                }
                Button(onClick = onAddFolder) { Text("Adicionar pasta") }
                TextButton(onClick = library::rescan, enabled = !library.scanning) { Text("Atualizar") }
            }
            if (library.scanning) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
                Text(library.progress, style = MaterialTheme.typography.bodySmall, maxLines = 1)
            }
            Text(
                if (library.folders.isEmpty()) "Nenhuma pasta monitorada." else "Pastas: ${library.folders.joinToString("  ·  ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )

            if (metadata.busy) Text("Buscando pôsteres e sinopses…", style = MaterialTheme.typography.bodySmall)
            metadata.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            val cards = when (type) {
                ContentType.Series -> catalog.shows.map { entry ->
                    val key = workKey(ContentType.Series, entry.name, entry.year)
                    val data = info(key)
                    Card(
                        name = data?.title ?: entry.name,
                        detail = "${entry.episodes.size} episódio(s)" + if (entry.uncertain) " · verificar" else "",
                        cover = metadata.covers[key] ?: data?.poster ?: entry.cover,
                        addedAt = entry.addedAt,
                        year = data?.year ?: entry.year,
                        missing = entry.episodes.all(::unavailable),
                        genres = data?.genres.orEmpty(),
                        poster = true,
                        open = { openShow = entry.name },
                        edit = null,
                    )
                }
                ContentType.Movie -> catalog.movies.map { title ->
                    val key = movieKey(title)
                    val data = info(key)
                    val base = titleCard(title, listOf(title))
                    base.copy(
                        name = data?.title ?: base.name,
                        cover = metadata.covers[key] ?: data?.poster ?: base.cover,
                        year = data?.year ?: base.year,
                        genres = data?.genres.orEmpty(),
                        poster = true,
                        open = { openMovie = key },
                    )
                }
                ContentType.Other -> catalog.others.map { titleCard(it, listOf(it)) }
            }
            val genres = cards.flatMap { it.genres }.distinct().sorted()
            val chosenGenre = genre?.takeIf { it in genres }
            if (genres.isNotEmpty()) {
                TextButton(onClick = {
                    genre = genres.getOrNull(genres.indexOf(chosenGenre) + 1)
                }) { Text("Gênero: ${chosenGenre ?: "todos"}") }
            }
            val shown = cards.filter {
                it.name.contains(query.trim(), ignoreCase = true) && (chosenGenre == null || chosenGenre in it.genres)
            }.let { list ->
                when (order) {
                    SortOrder.Name -> list.sortedBy { it.name.lowercase() }
                    SortOrder.Recent -> list.sortedByDescending { it.addedAt }
                    SortOrder.Year -> list.sortedByDescending { it.year ?: 0 }
                }
            }
            if (shown.isEmpty()) {
                Text("Nada encontrado nesta categoria.", Modifier.padding(vertical = 24.dp))
            }
            LazyVerticalGrid(
                columns = GridCells.Adaptive(if (type == ContentType.Other) 200.dp else 150.dp),
                modifier = Modifier.fillMaxSize().padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(shown) { PosterCard(it) }
            }
        }
    }
    editing?.let { title -> CorrectionDialog(title, streaming) { editing = null } }
    matching?.let { lookup -> MatchDialog(metadata, lookup) { matching = null } }
    changingCover?.let { target -> CoverDialog(metadata, target, pickImage) { changingCover = null } }
}

@Composable
private fun PosterCard(card: Card) {
    Column(Modifier.hoverLift().clip(MaterialTheme.shapes.medium).clickable(onClick = card.open)) {
        CoverImage(card.cover, AuroraIcons.VIDEO, Modifier.fillMaxWidth().aspectRatio(if (card.poster) 2f / 3f else 16f / 9f))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(card.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    if (card.missing) "Indisponível" else card.detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (card.missing) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )
            }
            card.edit?.let { GlyphButton(AuroraIcons.EDIT, "Corrigir identificação", onClick = it) }
        }
    }
}

private fun seasonName(season: Int?) = when (season) {
    null -> "Episódios"
    0 -> "Especiais"
    else -> "Temporada $season"
}

@Composable
private fun ShowDetail(
    show: Show,
    streaming: StreamingController,
    metadata: MetadataController,
    unavailable: (Title) -> Boolean,
    onBack: () -> Unit,
    onRenamed: (String) -> Unit,
    onPlay: (List<Title>, Title) -> Unit,
    onMatch: (Lookup) -> Unit,
    onCover: (Lookup) -> Unit,
    onEdit: (Title) -> Unit,
) {
    var selected by remember(show.name) { mutableStateOf(show.seasons.first()) }
    var renaming by remember { mutableStateOf(false) }
    val season = if (selected in show.seasons) selected else show.seasons.first()
    val episodes = show.episodesOf(season)

    val key = workKey(ContentType.Series, show.name, show.year)
    val info = metadata.works[key]?.takeIf { it.externalId != null }
    // Alterna a série inteira entre "temporada" e "numeração absoluta"; especiais ficam como estão.
    val regular = show.seasons.filter { it != 0 }
    fun renumber(target: Int?) {
        val current = show.episodes.filter { it.identity.season != 0 }
            .flatMap { title -> title.files.map { it.path to title.identity } }.toMap()
        streaming.correct(current.keys.toList()) { current.getValue(it).copy(season = target) }
    }

    TextButton(onClick = onBack) { Text("← Voltar") }
    WorkHeader(info, show.name, metadata.covers[key] ?: info?.poster ?: show.cover) {
        GlyphButton(AuroraIcons.EDIT, "Renomear série") { renaming = true }
        TextButton(onClick = { onCover(lookup(show)) }) { Text("Trocar capa") }
        if (metadata.enabled) {
            TextButton(onClick = { onMatch(lookup(show)) }) { Text("Corrigir no TMDb") }
        }
        if (regular == listOf<Int?>(null)) {
            TextButton(onClick = { renumber(1) }) { Text("Tratar como temporada 1") }
        } else if (regular.size == 1) {
            TextButton(onClick = { renumber(null) }) { Text("Usar numeração absoluta") }
        }
    }
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        show.seasons.forEach {
            FilterChip(selected = it == season, onClick = { selected = it }, label = { Text(seasonName(it)) })
        }
    }
    LazyColumn(Modifier.fillMaxSize()) {
        items(episodes, key = { it.main.path }) { episode ->
            val details = episode.identity.episode?.let {
                metadata.episodes[Triple(key, episode.identity.season ?: ABSOLUTE_SEASON, it)]
            }
            Row(
                Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium)
                    .clickable { onPlay(episodes, episode) }.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                CoverImage(details?.still ?: episode.main.cover, AuroraIcons.VIDEO, Modifier.width(128.dp).aspectRatio(16f / 9f))
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text("Episódio ${episode.identity.episode ?: "?"}" + (details?.name?.takeIf { it.isNotEmpty() }?.let { " · $it" } ?: ""))
                    Text(
                        details?.overview?.takeIf { it.isNotEmpty() } ?: episode.main.title,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (unavailable(episode)) {
                        Text("Indisponível", color = MaterialTheme.colorScheme.error)
                    } else if (episode.identity.uncertain) {
                        Text("Verificar identificação", style = MaterialTheme.typography.bodySmall)
                    }
                }
                Text(formatTime(episode.main.durationMs), style = MaterialTheme.typography.bodySmall)
                GlyphButton(AuroraIcons.EDIT, "Corrigir identificação") { onEdit(episode) }
            }
        }
    }
    if (renaming) {
        NameDialog("Renomear série", show.name, { name ->
            val current = show.episodes.flatMap { title -> title.files.map { it.path to title.identity } }.toMap()
            streaming.correct(current.keys.toList()) { current.getValue(it).copy(name = name.trim()) }
            onRenamed(name.trim())
        }) { renaming = false }
    }
}
