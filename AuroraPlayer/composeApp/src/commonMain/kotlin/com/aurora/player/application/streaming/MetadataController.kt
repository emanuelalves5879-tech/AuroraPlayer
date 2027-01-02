package com.aurora.player.application.streaming

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.streaming.Show
import com.aurora.player.domain.streaming.ABSOLUTE_SEASON
import com.aurora.player.domain.repository.ArtworkProvider
import com.aurora.player.domain.repository.MetadataProvider
import com.aurora.player.domain.repository.MetadataRepository
import com.aurora.player.domain.repository.PreferencesRepository
import com.aurora.player.domain.streaming.Catalog
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.EpisodeInfo
import com.aurora.player.domain.streaming.SearchResult
import com.aurora.player.domain.streaming.WorkInfo
import com.aurora.player.domain.streaming.confidentMatch
import com.aurora.player.domain.streaming.workKey
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val KEY = "tmdb_key"
private const val ARTWORK_KEY = "fanart_key"
private const val REFRESH_AFTER_MS = 180L * 24 * 60 * 60 * 1000

/** O que pedir ao provedor para uma obra do catálogo. */
data class Lookup(
    val type: ContentType,
    val name: String,
    val year: Int?,
    val seasons: Set<Int>,
    val absolute: Set<Int> = emptySet(),
) {
    val key: String get() = workKey(type, name, year)
}

/** Especiais (temporada 0) não são pedidos; episódios sem temporada usam numeração absoluta. */
fun lookup(show: Show): Lookup = Lookup(
    ContentType.Series,
    show.name,
    show.year,
    seasons = show.seasons.filterNotNull().filter { it > 0 }.toSet(),
    absolute = show.episodesOf(null).mapNotNull { it.identity.episode }.filter { it > 0 }.toSet(),
)

fun lookups(catalog: Catalog): List<Lookup> =
    catalog.shows.map(::lookup) + catalog.movies.map { Lookup(ContentType.Movie, it.identity.name, it.identity.year, emptySet()) }

class MetadataController(
    private val repository: MetadataRepository,
    private val preferences: PreferencesRepository,
    private val provider: (String) -> MetadataProvider,
    private val artwork: (String) -> ArtworkProvider,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
) {
    var apiKey by mutableStateOf(preferences.preference(KEY).orEmpty())
        private set
    var works by mutableStateOf(repository.works())
        private set
    var episodes by mutableStateOf(repository.episodes().associateBy { Triple(it.workKey, it.season, it.episode) })
        private set
    var artworkKey by mutableStateOf(preferences.preference(ARTWORK_KEY).orEmpty())
        private set
    var covers by mutableStateOf(repository.covers())
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    // Catálogo que mudou durante uma busca; é processado quando ela termina sem erro.
    private var queued: Catalog? = null

    val enabled: Boolean get() = apiKey.isNotEmpty()

    fun changeKey(value: String) {
        apiKey = value.trim()
        message = null
        preferences.setPreference(KEY, apiKey)
    }

    fun changeArtworkKey(value: String) {
        artworkKey = value.trim()
        preferences.setPreference(ARTWORK_KEY, artworkKey)
    }

    /** [path] `null` volta à capa automática. */
    fun setCover(key: String, path: String?) {
        repository.setCustomCover(key, path)
        covers = if (path == null) covers - key else covers + (key to path)
    }

    fun posters(lookup: Lookup, onResult: (List<String>) -> Unit) = launchTask {
        val id = works[lookup.key]?.externalId
        val artworkId = if (id == null || lookup.type == ContentType.Movie) id else provider(apiKey).tvdbId(id)
        onResult(artworkId?.let { artwork(artworkKey).posters(lookup.type, it) }.orEmpty())
    }

    /** Busca o que ainda falta. Correspondências escolhidas ou removidas pelo usuário não são trocadas. */
    fun sync(catalog: Catalog) {
        if (busy) {
            queued = catalog
            return
        }
        val now = System.currentTimeMillis()
        val pending = lookups(catalog).filter { lookup ->
            val known = works[lookup.key]
            when {
                known == null -> true
                known.externalId == null -> false
                // Dados antigos ou uma temporada nova são atualizados mantendo a mesma obra.
                else -> now - known.fetchedAt > REFRESH_AFTER_MS ||
                    lookup.seasons.any { season ->
                        season <= known.seasonCount && episodes.keys.none { it.first == lookup.key && it.second == season }
                    } || lookup.absolute.any { Triple(lookup.key, ABSOLUTE_SEASON, it) !in episodes }
            }
        }
        if (pending.isEmpty()) return
        launchTask {
            pending.forEach { lookup ->
                ensureActive()
                val source = provider(apiKey)
                val known = works[lookup.key]
                val id = known?.externalId
                    ?: confidentMatch(source.search(lookup.type, lookup.name, lookup.year), lookup.name, lookup.year)?.externalId
                if (id == null) {
                    store(WorkInfo(lookup.key, fetchedAt = now), emptyList())
                } else {
                    val (work, list) = source.fetch(lookup.type, id, lookup.key, lookup.seasons, lookup.absolute)
                    store(work.copy(manual = known?.manual == true), list)
                }
            }
        }
    }

    fun search(type: ContentType, name: String, onResult: (List<SearchResult>) -> Unit) = launchTask {
        onResult(provider(apiKey).search(type, name.trim(), null))
    }

    fun choose(lookup: Lookup, externalId: Int) = launchTask {
        val (work, list) = provider(apiKey).fetch(lookup.type, externalId, lookup.key, lookup.seasons, lookup.absolute)
        store(work.copy(manual = true), list)
    }

    /** Remove os dados e impede que a busca automática os traga de volta. */
    fun removeMatch(key: String) {
        if (!busy) store(WorkInfo(key, manual = true), emptyList())
    }

    private fun store(work: WorkInfo, list: List<EpisodeInfo>) {
        repository.saveWork(work, list)
        works = works + (work.key to work)
        episodes = episodes.filterKeys { it.first != work.key } +
            list.associateBy { Triple(it.workKey, it.season, it.episode) }
    }

    private fun launchTask(block: suspend CoroutineScope.() -> Unit) {
        if (busy || !enabled) return
        busy = true
        message = null
        scope.launch {
            try {
                withContext(io) { block() }
            } catch (error: MetadataException) {
                message = error.message
            } catch (error: Exception) {
                ensureActive()
                message = "Não foi possível obter os dados: ${error.message}"
            } finally {
                busy = false
                val next = queued
                queued = null
                if (next != null && message == null) sync(next)
            }
        }
    }
}
