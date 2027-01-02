package com.aurora.player.application.player

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.domain.model.MediaFormats
import com.aurora.player.domain.model.MediaKind
import kotlin.random.Random

enum class RepeatMode(val label: String) { Off("Repetição desligada"), All("Repetir fila"), One("Repetir uma") }

private const val POLLS_BEFORE_LOAD_ERROR = 12
val PLAYBACK_SPEEDS = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)

/** Fila e estado de reprodução. [tick] deve ser chamado periodicamente pela interface. */
class PlayerController(
    private val engine: MediaEngine,
    private val unavailableReason: String? = null,
    private val random: Random = Random.Default,
) {
    var queue by mutableStateOf(emptyList<String>())
        private set
    var index by mutableStateOf(-1)
        private set
    var snapshot by mutableStateOf(PlaybackSnapshot())
        private set
    var volume by mutableStateOf(1f)
        private set
    var speed by mutableStateOf(1f)
        private set
    var aspect by mutableStateOf(AspectRatio.Original)
        private set
    var subtitleDelayMs by mutableStateOf(0L)
        private set
    var audioDelayMs by mutableStateOf(0L)
        private set
    var repeat by mutableStateOf(RepeatMode.Off)
        private set
    var shuffle by mutableStateOf(false)
        private set
    var error by mutableStateOf(unavailableReason)
        private set

    private var polls = 0
    /** Posição a aplicar assim que o arquivo retomado terminar de carregar. */
    private var resumeAtMs: Long? = null
    private val played = mutableSetOf<Int>()

    val current: String? get() = queue.getOrNull(index)

    /** Enquanto o arquivo carrega, a extensão decide; depois valem as faixas lidas. */
    val showsVideo: Boolean
        get() = if (snapshot.tracks.isEmpty()) {
            current?.let(MediaFormats::kindOf) == MediaKind.Video
        } else {
            snapshot.hasVideo
        }
    val title: String get() = snapshot.title ?: current?.substringAfterLast('\\')?.substringAfterLast('/') ?: ""

    fun open(uris: List<String>, startAt: Int = 0) {
        if (uris.isEmpty() || unavailableReason != null) return
        queue = uris
        played.clear()
        start(startAt.coerceIn(0, uris.lastIndex))
    }

    private fun start(target: Int) {
        index = target
        played += target
        polls = 0
        resumeAtMs = null
        error = null
        subtitleDelayMs = 0
        audioDelayMs = 0
        snapshot = PlaybackSnapshot()
        engine.load(queue[target])
        engine.play()
    }

    fun resume(session: PlaybackSession) {
        open(session.queue, session.index)
        if (current != null) resumeAtMs = session.positionMs.takeIf { it > 0 }
    }

    /** `null` quando nada foi aberto; fila vazia quando não há o que continuar. */
    fun session(): PlaybackSession? = when {
        current == null -> null
        snapshot.ended -> PlaybackSession(emptyList(), 0, 0)
        else -> PlaybackSession(queue, index, resumeAtMs ?: snapshot.positionMs)
    }

    fun playAt(position: Int) {
        if (position in queue.indices) start(position)
    }

    fun togglePlay() {
        if (current == null) return
        if (snapshot.ended) {
            engine.seekTo(0)
            engine.play()
            snapshot = snapshot.copy(paused = false, ended = false, positionMs = 0)
        } else if (snapshot.paused) {
            engine.play()
            snapshot = snapshot.copy(paused = false)
        } else {
            engine.pause()
            snapshot = snapshot.copy(paused = true)
        }
    }

    fun next() {
        nextIndex()?.let(::start)
    }

    fun previous() {
        if (current == null) return
        if (snapshot.positionMs > 3_000 || index == 0) seekTo(0) else start(index - 1)
    }

    private fun nextIndex(): Int? {
        if (current == null) return null
        if (!shuffle) {
            return when {
                index < queue.lastIndex -> index + 1
                repeat == RepeatMode.All -> 0
                else -> null
            }
        }
        var remaining = queue.indices.filter { it !in played }
        if (remaining.isEmpty() && repeat == RepeatMode.All) {
            played.clear()
            remaining = queue.indices.filter { it != index || queue.size == 1 }
        }
        return if (remaining.isEmpty()) null else remaining.random(random)
    }

    fun seekTo(positionMs: Long) {
        if (current == null) return
        val target = positionMs.coerceIn(0, snapshot.durationMs.coerceAtLeast(0))
        engine.seekTo(target)
        snapshot = snapshot.copy(positionMs = target, ended = false)
    }

    fun skip(deltaMs: Long) = seekTo(snapshot.positionMs + deltaMs)

    fun changeVolume(value: Float) {
        volume = value.coerceIn(0f, 1f)
        engine.setVolume(volume)
    }

    /** Aplica o que foi salvo na última execução. */
    fun restore(volume: Float, repeat: RepeatMode, shuffle: Boolean) {
        changeVolume(volume)
        this.repeat = repeat
        this.shuffle = shuffle
    }

    private var volumeBeforeMute = 1f

    fun toggleMute() {
        if (volume > 0f) {
            volumeBeforeMute = volume
            changeVolume(0f)
        } else {
            changeVolume(volumeBeforeMute)
        }
    }

    fun cycleSpeed() {
        speed = PLAYBACK_SPEEDS[(PLAYBACK_SPEEDS.indexOf(speed) + 1) % PLAYBACK_SPEEDS.size]
        engine.setSpeed(speed)
    }

    fun cycleAspect() {
        aspect = AspectRatio.entries[(aspect.ordinal + 1) % AspectRatio.entries.size]
        engine.setAspect(aspect)
    }

    fun cycleRepeat() {
        repeat = RepeatMode.entries[(repeat.ordinal + 1) % RepeatMode.entries.size]
    }

    fun toggleShuffle() {
        shuffle = !shuffle
        played.clear()
        if (index >= 0) played += index
    }

    fun cycleAudio() {
        val tracks = snapshot.tracks.filter { it.type == TrackType.Audio }
        if (tracks.isEmpty()) return
        engine.selectAudio(tracks[(tracks.indexOfFirst { it.selected } + 1) % tracks.size].id)
    }

    fun cycleSubtitle() {
        val tracks = snapshot.tracks.filter { it.type == TrackType.Subtitle }
        if (tracks.isEmpty()) return
        engine.selectSubtitle(tracks.getOrNull(tracks.indexOfFirst { it.selected } + 1)?.id)
    }

    fun selectVideo(id: Int) = engine.selectVideo(id)
    fun selectAudio(id: Int) = engine.selectAudio(id)
    fun selectSubtitle(id: Int?) = engine.selectSubtitle(id)

    fun changeSpeed(value: Float) {
        speed = value
        engine.setSpeed(value)
    }

    fun changeAspect(value: AspectRatio) {
        aspect = value
        engine.setAspect(value)
    }

    fun changeAudioDelay(delayMs: Long) {
        audioDelayMs = delayMs
        engine.setAudioDelay(delayMs)
    }

    fun addSubtitle(path: String) {
        if (current != null) engine.addSubtitle(path)
    }

    fun adjustSubtitleDelay(deltaMs: Long) {
        subtitleDelayMs += deltaMs
        engine.setSubtitleDelay(subtitleDelayMs)
    }

    fun tick() {
        if (current == null) return
        val latest = engine.snapshot()
        polls++
        val justEnded = polls > 1 && latest.ended && !snapshot.ended
        snapshot = latest
        val target = resumeAtMs
        if (target != null && latest.durationMs > 0) {
            resumeAtMs = null
            seekTo(target)
        }
        if (latest.idle && polls >= POLLS_BEFORE_LOAD_ERROR) {
            error = "Não foi possível reproduzir “$title”. O arquivo pode estar corrompido ou inacessível."
        }
        if (justEnded) onEnded()
    }

    private fun onEnded() {
        val target = if (repeat == RepeatMode.One) index else nextIndex()
        when (target) {
            null -> Unit
            index -> {
                engine.seekTo(0)
                engine.play()
            }
            else -> start(target)
        }
    }
}
