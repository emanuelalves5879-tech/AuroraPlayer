package com.auroraplayer.media

import com.auroraplayer.domain.MediaItem

/**
 * Boundary between the application and the eventual native media backend.
 *
 * Implementations must be evaluated for Windows compatibility, codec coverage,
 * licensing, native dependency packaging and clean-machine deployment.
 */
interface MediaEngine {
    fun load(item: MediaItem)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMillis: Long)
    fun setVolume(volume: Float)
    fun release()
}

enum class PlaybackState {
    IDLE,
    READY,
    PLAYING,
    PAUSED,
    STOPPED,
    ERROR
}
