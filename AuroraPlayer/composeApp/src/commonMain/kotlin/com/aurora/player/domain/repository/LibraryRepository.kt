package com.aurora.player.domain.repository

import com.aurora.player.domain.model.FileStamp
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.Playlist

interface LibraryRepository {
    fun folders(): List<String>
    fun addFolder(path: String)
    fun removeFolder(path: String)
    /** Itens visíveis na biblioteca. */
    fun items(): List<MediaItem>
    /** Todos os arquivos conhecidos, inclusive os ocultados pelo usuário. */
    fun stamps(): List<FileStamp>
    fun save(item: MediaItem)
    fun delete(path: String)
    fun markPlayed(path: String)
    fun setFavorite(path: String, favorite: Boolean)
    /** Tira da biblioteca sem apagar o arquivo; uma nova varredura não o traz de volta. */
    fun hide(path: String)
    fun setCover(path: String, cover: String)
    fun setNames(path: String, artist: String, title: String)
    /** Esquece as capas e faz a próxima varredura reler todos os arquivos. */
    fun resetCache()
    fun setPosition(path: String, positionMs: Long)
    fun playlists(): List<Playlist>
    fun createPlaylist(name: String): Long
    fun renamePlaylist(id: Long, name: String)
    fun deletePlaylist(id: Long)
    /** Substitui o conteúdo da playlist, preservando a ordem recebida. */
    fun setPlaylistPaths(id: Long, paths: List<String>)
    fun close()
}

interface MediaScanner {
    /** `null` quando a pasta não está acessível. */
    fun list(folder: String): List<FileStamp>?
    /** `null` quando o arquivo não pode ser lido. */
    fun read(file: FileStamp): MediaItem?
    /** Imagem de um vídeo; `null` quando não for possível gerá-la. */
    fun thumbnail(path: String): String? = null
}
