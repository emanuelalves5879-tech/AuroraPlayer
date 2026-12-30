package com.auroraplayer.application

import androidx.compose.runtime.mutableStateListOf
import com.auroraplayer.domain.MediaItem

/**
 * Temporary in-memory state for the first UI milestone.
 * Replace with a repository backed by SQLite in the persistence milestone.
 */
class LibraryState {
    val items = mutableStateListOf<MediaItem>()

    fun add(item: MediaItem) {
        if (items.none { it.path == item.path }) items.add(item)
    }

    fun clear() = items.clear()
}
