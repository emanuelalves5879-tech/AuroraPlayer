package com.aurora.player.application.streaming

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.domain.repository.StreamingRepository
import com.aurora.player.domain.streaming.MediaIdentity

class StreamingController(private val repository: StreamingRepository) {
    var corrections by mutableStateOf(repository.corrections())
        private set

    fun correct(paths: List<String>, change: (String) -> MediaIdentity) {
        paths.forEach { repository.saveCorrection(it, change(it).copy(manual = true, uncertain = false)) }
        corrections = repository.corrections()
    }

    fun restoreAutomatic(paths: List<String>) {
        paths.forEach(repository::removeCorrection)
        corrections = repository.corrections()
    }
}
