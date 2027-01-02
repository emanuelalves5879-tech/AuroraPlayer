package com.aurora.player.domain.model

enum class MediaKind { Audio, Video }

object MediaFormats {
    private val audio = setOf("mp3", "flac", "wav", "aac", "ogg", "m4a", "wma")
    private val video = setOf("mp4", "mkv", "avi", "mov", "webm")

    fun kindOf(path: String): MediaKind? = when (path.substringAfterLast('.', "").lowercase()) {
        in audio -> MediaKind.Audio
        in video -> MediaKind.Video
        else -> null
    }
}

data class MediaItem(
    val path: String,
    val kind: MediaKind,
    val title: String,
    val artist: String? = null,
    val albumArtist: String? = null,
    val album: String? = null,
    val track: Int = 0,
    val durationMs: Long = 0,
    val cover: String? = null,
    val size: Long = 0,
    val modified: Long = 0,
    val addedAt: Long = 0,
    val favorite: Boolean = false,
    val lastPlayed: Long = 0,
    /** Ponto em que a reprodução parou. */
    val positionMs: Long = 0,
)

data class FileStamp(val path: String, val size: Long, val modified: Long)

fun isInside(path: String, folder: String): Boolean {
    val base = folder.trimEnd('\\', '/')
    return path.startsWith(base, ignoreCase = true) && path.getOrNull(base.length).let { it == '\\' || it == '/' }
}
