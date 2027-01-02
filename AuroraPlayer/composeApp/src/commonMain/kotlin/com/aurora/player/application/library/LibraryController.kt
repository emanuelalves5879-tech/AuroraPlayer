package com.aurora.player.application.library

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.model.isInside
import com.aurora.player.domain.repository.LibraryRepository
import com.aurora.player.domain.repository.MediaScanner
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LibraryController(
    private val repository: LibraryRepository,
    private val scanner: MediaScanner,
    private val scope: CoroutineScope,
    private val io: CoroutineDispatcher,
    initialMessage: String? = null,
) {
    var folders by mutableStateOf(repository.folders())
        private set
    var items by mutableStateOf(repository.items())
        private set
    var playlists by mutableStateOf(repository.playlists())
        private set
    var scanning by mutableStateOf(false)
        private set
    var progress by mutableStateOf("")
        private set
    var message by mutableStateOf(initialMessage)
        private set

    private var scanAgain = false
    // Vídeos sem miniatura possível. Só tenta de novo se o arquivo mudar ou o app reiniciar.
    private val withoutThumbnail = mutableSetOf<String>()

    fun addFolder(path: String) {
        repository.addFolder(path)
        folders = repository.folders()
        rescan()
    }

    fun removeFolder(path: String) {
        if (scanning) return
        repository.removeFolder(path)
        folders = repository.folders()
        items = repository.items()
    }

    fun markPlayed(path: String) {
        repository.markPlayed(path)
        items = repository.items()
    }

    fun savePosition(path: String, positionMs: Long) {
        val item = items.firstOrNull { it.path == path } ?: return
        if (item.positionMs == positionMs) return
        repository.setPosition(path, positionMs)
        items = items.map { if (it.path == path) it.copy(positionMs = positionMs) else it }
    }

    fun toggleFavorite(item: MediaItem) {
        repository.setFavorite(item.path, !item.favorite)
        items = repository.items()
    }

    fun applyCover(path: String, cover: String) {
        repository.setCover(path, cover)
        items = items.map { if (it.path == path) it.copy(cover = cover) else it }
    }

    fun applyNames(path: String, artist: String, title: String) {
        repository.setNames(path, artist, title)
        items = items.map { if (it.path == path) it.copy(artist = artist, title = title) else it }
    }

    fun hide(item: MediaItem) {
        repository.hide(item.path)
        items = items.filterNot { it.path == item.path }
    }

    fun createPlaylist(name: String, firstPath: String? = null) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        val id = repository.createPlaylist(clean)
        if (firstPath != null) repository.setPlaylistPaths(id, listOf(firstPath))
        playlists = repository.playlists()
    }

    fun renamePlaylist(id: Long, name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        repository.renamePlaylist(id, clean)
        playlists = repository.playlists()
    }

    fun deletePlaylist(id: Long) {
        repository.deletePlaylist(id)
        playlists = repository.playlists()
    }

    fun addToPlaylist(id: Long, path: String) = editPlaylist(id) { if (path in it) it else it + path }

    fun removeFromPlaylist(id: Long, path: String) = editPlaylist(id) { it - path }

    /** Troca dois arquivos de lugar; os que estão ocultos na tela não mudam de posição. */
    fun swapInPlaylist(id: Long, first: String, second: String) = editPlaylist(id) { paths ->
        paths.map { if (it == first) second else if (it == second) first else it }
    }

    private fun editPlaylist(id: Long, change: (List<String>) -> List<String>) {
        val playlist = playlists.firstOrNull { it.id == id } ?: return
        repository.setPlaylistPaths(id, change(playlist.paths))
        playlists = repository.playlists()
    }

    /** [deleteFiles] apaga as imagens geradas; em seguida elas são criadas novamente. */
    fun clearCache(deleteFiles: () -> Unit) {
        if (scanning) return
        withoutThumbnail.clear()
        repository.resetCache()
        deleteFiles()
        items = repository.items()
        rescan()
    }

    fun rescan() {
        if (scanning) {
            scanAgain = true
            return
        }
        scanning = true
        message = null
        scope.launch {
            try {
                sync()
            } catch (error: Exception) {
                ensureActive()
                message = "A atualização da biblioteca falhou: ${error.message}"
            } finally {
                progress = ""
                scanning = false
                if (scanAgain) {
                    scanAgain = false
                    rescan()
                }
            }
        }
    }

    private fun thumbnailKey(item: MediaItem) = "${item.path}|${item.size}|${item.modified}"

    /** Feito depois da leitura, para os arquivos aparecerem logo na lista. */
    private fun CoroutineScope.createThumbnails() {
        val missing = repository.items()
            .filter { it.kind == MediaKind.Video && it.cover == null && thumbnailKey(it) !in withoutThumbnail }
        missing.forEachIndexed { position, item ->
            ensureActive()
            progress = "Criando miniatura ${position + 1} de ${missing.size}"
            val image = scanner.thumbnail(item.path)
            if (image == null) withoutThumbnail += thumbnailKey(item) else repository.setCover(item.path, image)
            if (position % 10 == 9) items = repository.items()
        }
        items = repository.items()
    }

    private suspend fun sync(): Unit = withContext(io) {
        val known = repository.stamps().associateBy { it.path }
        val problems = mutableListOf<String>()
        var unreadable = 0
        for (folder in folders) {
            progress = "Examinando $folder"
            val files = scanner.list(folder)
            if (files == null) {
                problems += "Pasta inacessível: $folder"
                continue
            }
            val changed = files.filter { known[it.path] != it }
            changed.forEachIndexed { position, file ->
                ensureActive()
                progress = "Lendo ${position + 1} de ${changed.size}"
                val item = scanner.read(file)
                if (item == null) unreadable++ else repository.save(item)
                if (position % 25 == 24) items = repository.items()
            }
            val present = files.mapTo(HashSet()) { it.path }
            known.keys.filter { isInside(it, folder) && it !in present }.forEach(repository::delete)
            items = repository.items()
        }
        createThumbnails()
        if (unreadable > 0) problems += "$unreadable arquivo(s) não puderam ser lidos."
        message = problems.joinToString("\n").ifEmpty { null }
    }
}
