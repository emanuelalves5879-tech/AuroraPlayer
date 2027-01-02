package com.aurora.player.application.library

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.music.parseTrackName
import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.repository.MusicArtProvider
import com.aurora.player.domain.repository.MusicArtRepository
import com.aurora.player.domain.repository.MusicIdentifier
import com.aurora.player.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val ENABLED = "music_art"
private const val ARTIST = "artist|"
private const val IDENTIFY = "music_id"
private const val APP_KEY = "acoustid_app"
private const val USER_KEY = "acoustid_user"
private const val SEPARATOR = '\u0001'

private fun identityKey(item: MediaItem) = "id|${item.path}|${item.size}"

private fun fileName(path: String) = path.substringAfterLast('\\').substringAfterLast('/').substringBeforeLast('.')

/** Completa nomes de artistas pelo arquivo e, se autorizado, busca capas e fotos na internet. */
class MusicArtController(
    private val library: LibraryController,
    private val repository: MusicArtRepository,
    private val preferences: PreferencesRepository,
    private val provider: MusicArtProvider,
    private val identifier: MusicIdentifier,
    private val fanartKey: () -> String,
    private val exists: (String) -> Boolean,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
) {
    private var cache = repository.musicArt()

    var enabled by mutableStateOf(preferences.preference(ENABLED) == "true")
        private set
    var busy by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    /** Fotos por nome de artista em minúsculas. */
    var artistPhotos by mutableStateOf(photos())
        private set

    private fun photos(): Map<String, String> = cache.entries
        .mapNotNull { (key, path) -> if (key.startsWith(ARTIST) && path != null) key.removePrefix(ARTIST) to path else null }
        .toMap()

    var identifying by mutableStateOf(preferences.preference(IDENTIFY) == "true")
        private set
    var appKey by mutableStateOf(preferences.preference(APP_KEY).orEmpty())
        private set
    var userKey by mutableStateOf(preferences.preference(USER_KEY).orEmpty())
        private set
    var progress by mutableStateOf("")
        private set

    fun changeIdentifying(value: Boolean) {
        identifying = value
        message = null
        preferences.setPreference(IDENTIFY, value.toString())
        sync()
    }

    fun changeAppKey(value: String) {
        appKey = value.trim()
        message = null
        preferences.setPreference(APP_KEY, appKey)
        sync()
    }

    fun changeUserKey(value: String) {
        userKey = value.trim()
        message = null
        preferences.setPreference(USER_KEY, userKey)
        sync()
    }

    fun changeEnabled(value: Boolean) {
        enabled = value
        message = null
        preferences.setPreference(ENABLED, value.toString())
        sync()
    }

    /** Sem resultado guardado, ou com a imagem apagada do disco. */
    private fun pending(key: String): Boolean = key !in cache || cache[key]?.let { !exists(it) } == true

    private fun coverKey(item: MediaItem): String? {
        val artist = (item.albumArtist ?: item.artist)?.lowercase() ?: return null
        val album = item.album?.lowercase()
        return if (album != null) "album|$artist|$album" else "song|$artist|${item.title.lowercase()}"
    }

    fun sync() {
        if (busy || library.scanning) return
        var music = library.items.filter { it.kind == MediaKind.Audio }
        // Só lê o nome do arquivo quando as tags não informam o artista.
        music.filter { it.artist == null }.forEach { item ->
            val parsed = parseTrackName(fileName(item.path))
            val artist = parsed.artist ?: return@forEach
            val title = if (item.title == fileName(item.path)) parsed.title else item.title
            library.applyNames(item.path, artist, title)
        }
        // Identificações já feitas são reaplicadas sem internet, por exemplo depois de limpar o cache.
        library.items.filter { it.kind == MediaKind.Audio && it.artist == null }.forEach { item ->
            val known = cache[identityKey(item)]?.split(SEPARATOR, limit = 2)
            if (known != null && known.size == 2) library.applyNames(item.path, known[0], known[1])
        }
        music = library.items.filter { it.kind == MediaKind.Audio }

        val unknown = if (identifying && appKey.isNotEmpty() && userKey.isNotEmpty()) {
            music.filter { it.artist == null && identityKey(it) !in cache }
        } else {
            emptyList()
        }
        val wanted = if (enabled) music else emptyList()
        val covers = wanted.filter { it.cover == null }.mapNotNull { item -> coverKey(item)?.let { it to item } }
            .groupBy({ it.first }, { it.second })
            .filter { (key, _) -> pending(key) || cache[key] != null }
        val key = fanartKey()
        val artists = if (key.isEmpty()) {
            emptyList()
        } else {
            wanted.mapNotNull { it.artist }.distinctBy { it.lowercase() }.filter { pending(ARTIST + it.lowercase()) }
        }
        if (unknown.isEmpty() && covers.isEmpty() && artists.isEmpty()) return

        busy = true
        message = null
        scope.launch {
            var identified = 0
            try {
                withContext(io) {
                    // Uma chave recusada não impede a busca de capas das músicas que já têm nome.
                    try {
                        unknown.forEachIndexed { position, item ->
                            ensureActive()
                            if (!identifying) return@withContext
                            progress = "Identificando ${position + 1} de ${unknown.size}"
                            val found = identifier.identify(item.path, appKey, userKey)
                            val artist = found?.artist
                            remember(identityKey(item), artist?.let { "$it$SEPARATOR${found.title}" })
                            if (artist != null) {
                                library.applyNames(item.path, artist, found.title)
                                identified++
                            }
                        }
                    } catch (error: MetadataException) {
                        message = error.message
                    }
                    progress = ""
                    covers.forEach { (cacheKey, tracks) ->
                        ensureActive()
                        if (!enabled) return@withContext
                        val first = tracks.first()
                        val artist = (first.albumArtist ?: first.artist).orEmpty()
                        val path = if (pending(cacheKey)) {
                            val album = first.album
                            val found = if (album != null) provider.albumCover(artist, album) else provider.songCover(artist, first.title)
                            remember(cacheKey, found)
                            found
                        } else {
                            cache[cacheKey]
                        }
                        if (path != null) tracks.forEach { library.applyCover(it.path, path) }
                    }
                    artists.forEach { artist ->
                        ensureActive()
                        if (!enabled) return@withContext
                        remember(ARTIST + artist.lowercase(), provider.artistPhoto(artist, key))
                    }
                }
            } catch (error: MetadataException) {
                message = error.message
            } catch (error: Exception) {
                ensureActive()
                message = "Não foi possível buscar as imagens: ${error.message}"
            } finally {
                progress = ""
                busy = false
                // Os nomes recém-descobertos permitem buscar as capas.
                if (identified > 0) {
                    val problem = message
                    sync()
                    if (problem != null) message = problem
                }
            }
        }
    }

    private fun remember(key: String, path: String?) {
        repository.saveMusicArt(key, path)
        cache = cache + (key to path)
        artistPhotos = photos()
    }
}
