package com.auroraplayer.domain

import java.nio.file.Path

enum class MediaType {
    AUDIO,
    VIDEO,
    UNKNOWN
}

data class MediaItem(
    val path: Path,
    val title: String,
    val type: MediaType,
    val durationMillis: Long? = null
)
