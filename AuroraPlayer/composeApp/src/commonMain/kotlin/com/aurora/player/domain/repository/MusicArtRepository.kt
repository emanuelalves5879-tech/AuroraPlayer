package com.aurora.player.domain.repository

import com.aurora.player.domain.music.TrackName

/** Resultados das buscas de imagens. Caminho `null` registra que nada foi encontrado. */
interface MusicArtRepository {
    fun musicArt(): Map<String, String?>
    fun saveMusicArt(key: String, path: String?)
}

/** Reconhece uma música pelo som do arquivo. `null` quando não há resultado seguro. */
interface MusicIdentifier {
    fun identify(path: String, appKey: String, userKey: String): TrackName?
}

/** Fonte de imagens de músicas. `null` quando não há resultado seguro; falhas são [MetadataException]. */
interface MusicArtProvider {
    fun albumCover(artist: String, album: String): String?
    fun songCover(artist: String, title: String): String?
    fun artistPhoto(artist: String, fanartKey: String): String?
}
