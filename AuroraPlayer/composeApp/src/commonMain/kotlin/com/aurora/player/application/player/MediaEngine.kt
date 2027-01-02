package com.aurora.player.application.player

/** Contrato entre o aplicativo e o mecanismo de reprodução. A interface nunca fala com a libmpv. */
interface MediaEngine {
    fun load(uri: String)
    fun play()
    fun pause()
    fun stop()
    fun seekTo(positionMs: Long)
    /** De 0 a 1. */
    fun setVolume(volume: Float)
    fun setSpeed(speed: Float)
    fun setAspect(aspect: AspectRatio)
    fun selectAudio(id: Int)
    /** `null` desliga as legendas. */
    fun selectSubtitle(id: Int?)
    fun addSubtitle(path: String)
    fun setSubtitleDelay(delayMs: Long)
    fun selectVideo(id: Int) {}
    fun setAudioDelay(delayMs: Long) {}
    fun snapshot(): PlaybackSnapshot
    fun release()
}

enum class AspectRatio(val label: String, val value: String) {
    Original("Original", "no"),
    Wide("16:9", "16:9"),
    Classic("4:3", "4:3"),
    Cinema("2,35:1", "2.35:1"),
}

enum class TrackType { Video, Audio, Subtitle }

data class Track(
    val id: Int,
    val type: TrackType,
    val label: String,
    val selected: Boolean,
    val albumArt: Boolean = false,
)

/** Dados técnicos informados pelo arquivo; o que for desconhecido fica `null`. */
data class VideoInfo(
    val width: Int,
    val height: Int,
    val codec: String?,
    val framesPerSecond: Double?,
    val audioCodec: String?,
)

data class PlaybackSnapshot(
    val positionMs: Long = 0,
    val durationMs: Long = 0,
    val paused: Boolean = false,
    val ended: Boolean = false,
    val idle: Boolean = false,
    val title: String? = null,
    val artist: String? = null,
    val tracks: List<Track> = emptyList(),
    val video: VideoInfo? = null,
) {
    val hasVideo: Boolean get() = tracks.any { it.type == TrackType.Video && !it.albumArt }
}

/** Usado quando a biblioteca de reprodução não pôde ser carregada. */
object UnavailableEngine : MediaEngine {
    override fun load(uri: String) = Unit
    override fun play() = Unit
    override fun pause() = Unit
    override fun stop() = Unit
    override fun seekTo(positionMs: Long) = Unit
    override fun setVolume(volume: Float) = Unit
    override fun setSpeed(speed: Float) = Unit
    override fun setAspect(aspect: AspectRatio) = Unit
    override fun selectAudio(id: Int) = Unit
    override fun selectSubtitle(id: Int?) = Unit
    override fun addSubtitle(path: String) = Unit
    override fun setSubtitleDelay(delayMs: Long) = Unit
    override fun snapshot() = PlaybackSnapshot()
    override fun release() = Unit
}
