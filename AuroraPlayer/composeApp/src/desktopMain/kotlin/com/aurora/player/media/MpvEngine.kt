package com.aurora.player.media

import com.aurora.player.application.player.AspectRatio
import com.aurora.player.application.player.MediaEngine
import com.aurora.player.application.player.PlaybackSnapshot
import com.aurora.player.application.player.Track
import com.aurora.player.application.player.TrackType
import com.aurora.player.application.player.VideoInfo
import com.sun.jna.Library
import com.sun.jna.Native
import com.sun.jna.Pointer
import java.io.File

data class MediaInfo(
    val title: String?,
    val artist: String?,
    val albumArtist: String?,
    val album: String?,
    val track: Int,
    val durationMs: Long,
)

class MpvEngine private constructor(private val mpv: LibMpv, private val handle: Pointer) : MediaEngine {
    private var released = false
    private var surfaceAttached = false

    @Synchronized
    override fun load(uri: String) {
        set("aid", "auto")
        set("sid", "auto")
        set("sub-delay", "0")
        set("audio-delay", "0")
        set("vid", if (surfaceAttached) "auto" else "no")
        command("loadfile", uri, "replace")
    }

    override fun play() = set("pause", "no")
    override fun pause() = set("pause", "yes")
    override fun stop() = command("stop")
    override fun seekTo(positionMs: Long) = command("seek", (positionMs / 1000.0).toString(), "absolute")
    override fun setVolume(volume: Float) = set("volume", (volume * 100).toString())
    override fun setSpeed(speed: Float) = set("speed", speed.toString())
    override fun setAspect(aspect: AspectRatio) = set("video-aspect-override", aspect.value)
    override fun selectAudio(id: Int) = set("aid", id.toString())
    override fun selectSubtitle(id: Int?) = set("sid", id?.toString() ?: "no")
    override fun selectVideo(id: Int) = set("vid", id.toString())
    override fun setAudioDelay(delayMs: Long) = set("audio-delay", (delayMs / 1000.0).toString())
    override fun addSubtitle(path: String) = command("sub-add", path, "select")
    override fun setSubtitleDelay(delayMs: Long) = set("sub-delay", (delayMs / 1000.0).toString())

    fun setCursorVisible(visible: Boolean) = set("cursor-autohide", if (visible) "no" else "always")

    /** Liga o vídeo a uma janela nativa. */
    @Synchronized
    fun attachSurface(windowId: Long) {
        surfaceAttached = true
        set("wid", windowId.toString())
        set("vid", "auto")
    }

    /** Precisa ser chamado antes de a janela nativa ser destruída. */
    @Synchronized
    fun detachSurface() {
        surfaceAttached = false
        set("vid", "no")
    }

    @Synchronized
    override fun snapshot(): PlaybackSnapshot {
        if (released) return PlaybackSnapshot()
        drainEvents()
        val count = get("track-list/count")?.toIntOrNull() ?: 0
        return PlaybackSnapshot(
            positionMs = millis("time-pos"),
            durationMs = millis("duration"),
            paused = get("pause") == "yes",
            ended = get("eof-reached") == "yes",
            idle = get("idle-active") == "yes",
            title = get("media-title"),
            artist = get("metadata/by-key/artist"),
            tracks = (0 until count).mapNotNull(::track),
            video = videoInfo(),
        )
    }

    /** Lê os metadados de um arquivo. Usar só em uma instância criada com `probe = true`. */
    @Synchronized
    fun probe(path: String): MediaInfo? {
        if (released) return null
        command("stop")
        command("loadfile", path, "replace")
        for (attempt in 0 until 500) {
            drainEvents()
            val loaded = get("path") == path && (get("track-list/count")?.toIntOrNull() ?: 0) > 0
            if (loaded) {
                return MediaInfo(
                    title = get("metadata/by-key/title"),
                    artist = get("metadata/by-key/artist"),
                    albumArtist = get("metadata/by-key/album_artist"),
                    album = get("metadata/by-key/album"),
                    track = get("metadata/by-key/track")?.takeWhile { it.isDigit() }?.toIntOrNull() ?: 0,
                    durationMs = millis("duration"),
                ).also { command("stop") }
            }
            if (attempt > 20 && get("idle-active") == "yes") return null
            Thread.sleep(10)
        }
        command("stop")
        return null
    }

    /** Grava um quadro do vídeo em [folder]. Usar só em uma instância criada com `thumbnail = true`. */
    @Synchronized
    fun thumbnail(path: String, folder: File): File? {
        if (released) return null
        command("stop")
        set("vo-image-outdir", folder.absolutePath)
        command("loadfile", path, "replace")
        for (attempt in 0 until 500) {
            drainEvents()
            val written = folder.listFiles()?.any { it.length() > 0 } == true
            val loaded = get("path") == path
            if (written || (attempt > 50 && !loaded && get("idle-active") == "yes")) break
            Thread.sleep(10)
        }
        command("stop") // encerra a saída de vídeo e conclui a gravação
        return folder.listFiles()?.firstOrNull { it.length() > 0 }
    }

    @Synchronized
    override fun release() {
        if (released) return
        set("vid", "no")
        released = true
        mpv.mpv_terminate_destroy(handle)
    }

    private fun videoInfo(): VideoInfo? {
        val width = get("video-params/w")?.toIntOrNull() ?: return null
        val height = get("video-params/h")?.toIntOrNull() ?: return null
        return VideoInfo(
            width = width,
            height = height,
            codec = get("video-format"),
            framesPerSecond = get("container-fps")?.toDoubleOrNull(),
            audioCodec = get("audio-codec-name"),
        )
    }

    private fun track(position: Int): Track? {
        val prefix = "track-list/$position"
        val type = when (get("$prefix/type")) {
            "video" -> TrackType.Video
            "audio" -> TrackType.Audio
            "sub" -> TrackType.Subtitle
            else -> return null
        }
        val id = get("$prefix/id")?.toIntOrNull() ?: return null
        val size = get("$prefix/demux-w")?.let { width -> get("$prefix/demux-h")?.let { "$width×$it" } }
        val label = listOfNotNull(size, get("$prefix/lang"), get("$prefix/title")).joinToString(" · ").ifEmpty { "Faixa $id" }
        return Track(id, type, label, get("$prefix/selected") == "yes", get("$prefix/albumart") == "yes")
    }

    /** A interface consulta propriedades; os eventos são apenas descartados para a fila não encher. */
    private fun drainEvents() {
        repeat(100) { if (mpv.mpv_wait_event(handle, 0.0).getInt(0) == 0) return }
    }

    private fun millis(name: String): Long = ((get(name)?.toDoubleOrNull() ?: 0.0) * 1000).toLong()

    private fun get(name: String): String? {
        if (released) return null
        val pointer = mpv.mpv_get_property_string(handle, name) ?: return null
        return try {
            pointer.getString(0, "UTF-8")
        } finally {
            mpv.mpv_free(pointer)
        }
    }

    @Synchronized
    private fun set(name: String, value: String) {
        if (!released) mpv.mpv_set_property_string(handle, name, value)
    }

    @Synchronized
    private fun command(vararg args: String) {
        if (!released) mpv.mpv_command(handle, arrayOf(*args))
    }

    companion object {
        /** [silent] descarta o áudio; usado no teste automático, em máquinas sem placa de som. */
        fun create(library: File, silent: Boolean = false, probe: Boolean = false, thumbnail: Boolean = false): MpvEngine {
            require(library.isFile) { "Arquivo não encontrado: ${library.absolutePath}" }
            val mpv = Native.load(
                library.absolutePath,
                LibMpv::class.java,
                mapOf(Library.OPTION_STRING_ENCODING to "UTF-8"),
            )
            val handle = checkNotNull(mpv.mpv_create()) { "A libmpv não pôde ser iniciada." }
            val options = buildMap {
                put("config", "no")
                put("terminal", "no")
                put("idle", "yes")
                put("keep-open", "yes")
                put("vid", "no")
                put("force-window", "no")
                put("audio-display", "no")
                put("hwdec", "auto-safe")
                put("input-default-bindings", "no")
                put("input-vo-keyboard", "no")
                put("osc", "no")
                put("cursor-autohide", "no")
                if (silent) put("ao", "null")
                if (probe) {
                    put("ao", "null")
                    put("vo", "null")
                    put("vid", "auto")
                    put("pause", "yes")
                    put("hwdec", "no")
                }
            }
            val thumbnailOptions = mapOf(
                "ao" to "null", "aid" to "no", "sid" to "no", "vo" to "image", "vid" to "auto",
                "vo-image-format" to "jpg", "frames" to "1", "start" to "10%", "hwdec" to "no",
                "vf" to "scale=480:-2", "keep-open" to "no",
            )
            val chosen = if (thumbnail) options + thumbnailOptions else options
            chosen.forEach { (name, value) -> mpv.mpv_set_option_string(handle, name, value) }
            check(mpv.mpv_initialize(handle) >= 0) { "A libmpv falhou ao inicializar." }
            return MpvEngine(mpv, handle)
        }
    }
}
