package com.aurora.player

import androidx.compose.runtime.CompositionLocalProvider
import com.aurora.player.presentation.splash.SplashScreen
import com.aurora.player.design.components.LogoPainter
import androidx.compose.ui.window.FrameWindowScope
import androidx.compose.ui.Modifier
import androidx.compose.runtime.Composable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import com.aurora.player.windows.Notifier
import com.aurora.player.application.settings.SettingsController
import com.aurora.player.application.streaming.StreamingController
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.metadata.AcoustIdIdentifier
import com.aurora.player.metadata.FanartProvider
import com.aurora.player.metadata.OnlineMusicArt
import com.aurora.player.application.library.MusicArtController
import com.aurora.player.metadata.TmdbProvider
import com.aurora.player.metadata.importImage
import com.aurora.player.application.settings.PlaybackPreferences
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.snapshotFlow
import java.awt.KeyboardFocusManager
import java.awt.KeyEventDispatcher
import com.aurora.player.presentation.player.PlayerUiState
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.player.PlayerController
import com.aurora.player.application.player.UnavailableEngine
import com.aurora.player.database.SqliteLibraryRepository
import com.aurora.player.design.components.LocalCoverLoader
import com.aurora.player.filesystem.CoverStore
import com.aurora.player.filesystem.FileDialogs
import com.aurora.player.filesystem.FileScanner
import com.aurora.player.media.MpvEngine
import com.aurora.player.media.VideoSurface
import com.aurora.player.navigation.Destination
import com.aurora.player.navigation.Navigator
import com.aurora.player.windows.WindowsFonts
import com.aurora.player.windows.applyTitleBar
import java.awt.AWTEvent
import java.awt.Dimension
import java.awt.MouseInfo
import java.awt.Toolkit
import java.awt.event.AWTEventListener
import java.awt.event.KeyEvent
import java.awt.event.MouseEvent
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import java.time.LocalDateTime
import javax.sound.sampled.AudioFileFormat
import javax.sound.sampled.AudioFormat
import javax.sound.sampled.AudioInputStream
import javax.sound.sampled.AudioSystem
import kotlin.system.exitProcess
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.jetbrains.skia.Image

/** Partes lentas da inicialização, abertas fora da thread da interface enquanto a tela inicial aparece. */
private class Backend(
    val mpv: MpvEngine?,
    val mpvError: Throwable?,
    val repository: SqliteLibraryRepository,
    val databaseError: Throwable?,
)

private fun openBackend(resources: String, dataFolder: File, smokeTest: Boolean): Backend {
    val engine = runCatching { MpvEngine.create(File(resources, "libmpv-2.dll"), silent = smokeTest) }
    if (smokeTest && engine.isFailure) {
        engine.exceptionOrNull()?.printStackTrace()
        exitProcess(1)
    }
    val database = runCatching { SqliteLibraryRepository(File(dataFolder, "library.db")) }
    return Backend(
        mpv = engine.getOrNull(),
        mpvError = engine.exceptionOrNull(),
        repository = database.getOrElse { SqliteLibraryRepository(null) },
        databaseError = database.exceptionOrNull(),
    )
}

/** Controladores do aplicativo. Criados na thread da interface, depois que o [Backend] está pronto. */
private class Services(private val backend: Backend, resources: String, dataFolder: File) {
    val mpv = backend.mpv
    val covers = File(dataFolder, "covers")
    val posters = File(dataFolder, "posters")
    val player = PlayerController(
        engine = mpv ?: UnavailableEngine,
        unavailableReason = backend.mpvError?.let { "Reprodução indisponível: ${it.message}" },
    )
    private val probe = lazy {
        runCatching { MpvEngine.create(File(resources, "libmpv-2.dll"), probe = true) }.getOrNull()
    }
    private val thumbnails = lazy {
        runCatching { MpvEngine.create(File(resources, "libmpv-2.dll"), thumbnail = true) }.getOrNull()
    }
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val library = LibraryController(
        repository = backend.repository,
        scanner = FileScanner({ probe.value }, CoverStore(covers), { thumbnails.value }),
        scope = scope,
        io = Dispatchers.IO,
        initialMessage = backend.databaseError?.let {
            "Não foi possível abrir o banco da biblioteca; as alterações não serão salvas. ${it.message}"
        },
    )
    val settings = SettingsController(backend.repository)
    val streaming = StreamingController(backend.repository)
    val metadata = MetadataController(
        repository = backend.repository,
        preferences = backend.repository,
        provider = { TmdbProvider(it, posters) },
        artwork = { FanartProvider(it, posters) },
        scope = scope,
        io = Dispatchers.IO,
    )

    val musicArt = MusicArtController(
        library = library,
        repository = backend.repository,
        preferences = backend.repository,
        provider = OnlineMusicArt(File(covers, "online")),
        identifier = AcoustIdIdentifier(File(resources, "fpcalc.exe")),
        fanartKey = { metadata.artworkKey },
        exists = { File(it).isFile },
        scope = scope,
        io = Dispatchers.IO,
    )

    init {
        settings.playback().let { player.restore(it.volume, it.repeat, it.shuffle) }
    }

    // Arquivos apagados ou movidos saem da fila; sem o item atual não há o que retomar.
    val savedSession = settings.session()?.let { saved ->
        val path = saved.queue[saved.index]
        val existing = saved.queue.filter { File(it).isFile }
        if (path in existing) saved.copy(queue = existing, index = existing.indexOf(path)) else null
    }

    fun currentPlayback() = PlaybackPreferences(player.volume, player.repeat, player.shuffle)

    fun saveSession() {
        val session = player.session()
        val path = player.current
        if (session != null && path != null) {
            settings.saveSession(session)
            // Fila encerrada: a mídia atual volta a começar do início.
            library.savePosition(path, if (session.queue.isEmpty()) 0 else session.positionMs)
        }
    }

    fun close() {
        settings.savePlayback(currentPlayback())
        saveSession()
        scope.cancel()
        if (probe.isInitialized()) probe.value?.release()
        if (thumbnails.isInitialized()) thumbnails.value?.release()
        backend.repository.close()
        mpv?.release()
    }
}

/** `--smoke-test` percorre as páginas, abre um áudio de teste e encerra. Usado na validação automática. */
fun main(args: Array<String>) {
    val smokeTest = "--smoke-test" in args
    val resources = System.getProperty("compose.application.resources.dir") ?: "resources/windows-x64"
    // No teste automático a biblioteca vai para uma pasta temporária, sem tocar na do usuário.
    val dataFolder = if (smokeTest) {
        Files.createTempDirectory("aurora-dados").toFile()
    } else {
        File(System.getenv("LOCALAPPDATA") ?: System.getProperty("user.home"), "AuroraPlayer")
    }
    logErrors(File(dataFolder, "erros.log"))

    application {
        val navigator = remember { Navigator() }
        val ui = remember { PlayerUiState() }
        val windowState = rememberWindowState(size = DpSize(1100.dp, 720.dp))
        var services by remember { mutableStateOf<Services?>(null) }
        var notifier by remember { mutableStateOf<Notifier?>(null) }
        val close = {
            notifier?.close()
            services?.close()
            exitApplication()
        }
        Window(onCloseRequest = close, title = AppInfo.NAME, icon = LogoPainter, state = windowState) {
            LaunchedEffect(Unit) {
                window.minimumSize = Dimension(800, 560)
                val backend = withContext(Dispatchers.IO) { openBackend(resources, dataFolder, smokeTest) }
                services = Services(backend, resources, dataFolder)
            }
            Box(Modifier.fillMaxSize()) {
                services?.let {
                    AuroraContent(it, navigator, ui, windowState, smokeTest, { created -> notifier = created }, close)
                }
                // Sai com um esmaecimento assim que tudo está pronto, sem espera artificial.
                AnimatedVisibility(services == null, enter = EnterTransition.None, exit = fadeOut(tween(250))) {
                    SplashScreen(WindowsFonts.text)
                }
            }
        }
    }
}

@Composable
private fun FrameWindowScope.AuroraContent(
    services: Services,
    navigator: Navigator,
    ui: PlayerUiState,
    windowState: WindowState,
    smokeTest: Boolean,
    onNotifier: (Notifier) -> Unit,
    close: () -> Unit,
) {
    val player = services.player
    val library = services.library
    val settings = services.settings
    val mpv = services.mpv
    var userActivity by remember { mutableStateOf(0) }

    // Espera o controle parar de ser arrastado antes de gravar.
    LaunchedEffect(Unit) {
        snapshotFlow(services::currentPlayback).collectLatest {
            delay(500)
            settings.savePlayback(it)
        }
    }
    // Grava também durante o uso, para não depender de o app ser fechado normalmente.
    LaunchedEffect(Unit) {
        while (true) {
            delay(5_000)
            services.saveSession()
        }
    }
    // Consulta periódica: continua funcionando com a janela minimizada.
    LaunchedEffect(Unit) {
        val messages = Notifier(AppInfo.NAME) {
            windowState.isMinimized = false
            window.toFront()
        }
        onNotifier(messages)
        var last: String? = null
        while (true) {
            delay(1_500) // dá tempo de ler o título e o artista
            val current = player.current
            if (current != last) {
                last = current
                if (current != null && settings.notifications && !window.isActive) {
                    messages.notify(player.title, player.snapshot.artist ?: "Reproduzindo agora")
                }
            }
        }
    }

    // Procura arquivos novos ao abrir, quando uma unidade volta a aparecer e a cada 5 minutos.
    LaunchedEffect(Unit) {
        if (smokeTest) return@LaunchedEffect
        var connected = emptySet<String>()
        var waited = 0
        while (true) {
            val now = withContext(Dispatchers.IO) { library.folders.filter { File(it).isDirectory }.toSet() }
            if ((now - connected).isNotEmpty() || waited >= 300) {
                library.rescan()
                waited = 0
            }
            connected = now
            delay(10_000)
            waited += 10
        }
    }

    // O vídeo é uma janela nativa que recebe o mouse, por isso a posição do ponteiro é consultada.
    LaunchedEffect(Unit) {
        var last = MouseInfo.getPointerInfo()?.location
        while (true) {
            delay(150)
            val now = MouseInfo.getPointerInfo()?.location
            if (now != last && window.isActive) userActivity++
            last = now
        }
    }
    DisposableEffect(Unit) {
        val listener = AWTEventListener { event ->
            if (event.id == MouseEvent.MOUSE_PRESSED) userActivity++
        }
        val toolkit = Toolkit.getDefaultToolkit()
        toolkit.addAWTEventListener(listener, AWTEvent.MOUSE_EVENT_MASK)

        val focus = KeyboardFocusManager.getCurrentKeyboardFocusManager()
        val shortcuts = KeyEventDispatcher { event ->
            if (focus.activeWindow !== window) return@KeyEventDispatcher false
            if (event.id == KeyEvent.KEY_PRESSED) userActivity++
            handleShortcut(event, player, ui, windowState)
        }
        focus.addKeyEventDispatcher(shortcuts)
        onDispose {
            toolkit.removeAWTEventListener(listener)
            focus.removeKeyEventDispatcher(shortcuts)
        }
    }
    LaunchedEffect(Unit) {
        if (smokeTest) {
            Destination.entries.forEach { destination ->
                navigator.navigateTo(destination)
                repeat(2) { withFrameNanos { } }
            }
            player.open(listOf(testTone().absolutePath))
            var attempts = 0
            while (player.snapshot.durationMs <= 0 && attempts++ < 40) delay(250)
            // application() encerra o processo com código 0, então a falha sai daqui.
            if (player.snapshot.durationMs <= 0) {
                mpv?.release()
                exitProcess(1)
            }
            val media = Files.createTempDirectory("aurora-midia").toFile()
            testTone().copyTo(File(media, "teste.wav"))
            library.addFolder(media.absolutePath)
            var waits = 0
            while (library.scanning && waits++ < 80) delay(250)
            if (library.items.size != 1) {
                System.err.println("A biblioteca não importou o arquivo de teste: ${library.message}")
                exitProcess(1)
            }
            repeat(2) { withFrameNanos { } }
            close()
        }
    }
    CompositionLocalProvider(LocalCoverLoader provides ::loadCover) {
        App(
            navigator = navigator,
            ui = ui,
            player = player,
            library = library,
            settings = settings,
            savedSession = services.savedSession,
            cacheBytes = { services.covers.walkTopDown().filter { it.isFile }.sumOf { it.length() } },
            onClearCache = {
                library.clearCache {
                    services.covers.deleteRecursively()
                    clearCovers()
                }
            },
            onAddFolder = { FileDialogs.pickFolders(window).forEach(library::addFolder) },
            streaming = services.streaming,
            metadata = services.metadata,
            musicArt = services.musicArt,
            pickImage = {
                FileDialogs.pickImage(window)?.let { importImage(File(it), services.posters) }
            },
            findMissing = { paths ->
                withContext(Dispatchers.IO) { paths.filterNot { File(it).isFile }.toSet() }
            },
            textFont = WindowsFonts.text,
            iconFont = WindowsFonts.icons,
            fullscreen = windowState.placement == WindowPlacement.Fullscreen,
            userActivity = userActivity,
            onFullscreenChange = windowState::setFullscreen,
            onOpenFiles = { player.open(FileDialogs.openMedia(window)) },
            onPickSubtitle = { FileDialogs.openSubtitle(window)?.let(player::addSubtitle) },
            videoSurface = { modifier, cursor -> if (mpv != null) VideoSurface(mpv, modifier, cursor) },
            onDarkChange = { applyTitleBar(window, it) },
        )
    }
}

/** Sair da tela cheia sempre leva à janela normal; sem estar nela, o estado da janela não muda. */
private fun WindowState.setFullscreen(enabled: Boolean) {
    if (enabled) {
        placement = WindowPlacement.Fullscreen
    } else if (placement == WindowPlacement.Fullscreen) {
        placement = WindowPlacement.Floating
    }
}

/** F11 e Esc valem mesmo sem mídia aberta ou com o cursor na pesquisa. `null` se a tecla for outra. */
private fun handleWindowKeys(event: KeyEvent, player: PlayerController, ui: PlayerUiState, window: WindowState): Boolean? {
    val pressed = event.id == KeyEvent.KEY_PRESSED
    return when (event.keyCode) {
        KeyEvent.VK_F11 -> {
            if (pressed) window.setFullscreen(window.placement != WindowPlacement.Fullscreen)
            true
        }
        KeyEvent.VK_ESCAPE -> when {
            !pressed -> false
            window.placement == WindowPlacement.Fullscreen -> {
                window.setFullscreen(false)
                true
            }
            ui.dialogs > 0 -> false // o Esc fecha o diálogo
            ui.expanded && player.current != null -> {
                ui.expanded = false
                true
            }
            window.placement == WindowPlacement.Maximized -> {
                window.placement = WindowPlacement.Floating
                true
            }
            else -> false
        }
        else -> null
    }
}

/** Devolve `true` quando a tecla foi usada, para que nenhum botão reaja a ela também. */
private fun handleShortcut(event: KeyEvent, player: PlayerController, ui: PlayerUiState, window: WindowState): Boolean {
    handleWindowKeys(event, player, ui, window)?.let { return it }
    val typing = ui.searchFocused && !ui.expanded
    if (player.current == null || typing || ui.dialogs > 0 || event.isControlDown || event.isAltDown || event.isMetaDown) return false
    if (event.id == KeyEvent.KEY_TYPED) return event.keyChar == ' '

    val fullscreen = window.placement == WindowPlacement.Fullscreen
    val action: () -> Unit = when (event.keyCode) {
        KeyEvent.VK_SPACE, KeyEvent.VK_K -> player::togglePlay
        KeyEvent.VK_LEFT, KeyEvent.VK_J -> ({ player.skip(-10_000) })
        KeyEvent.VK_RIGHT, KeyEvent.VK_L -> ({ player.skip(10_000) })
        KeyEvent.VK_UP -> ({ player.changeVolume(player.volume + 0.05f) })
        KeyEvent.VK_DOWN -> ({ player.changeVolume(player.volume - 0.05f) })
        KeyEvent.VK_M -> player::toggleMute
        KeyEvent.VK_N -> player::next
        KeyEvent.VK_P -> player::previous
        KeyEvent.VK_F -> {
            if (!ui.expanded) return false
            ({ window.setFullscreen(!fullscreen) })
        }
        else -> return false
    }
    // Age ao pressionar; o soltar também é consumido.
    if (event.id == KeyEvent.KEY_PRESSED) action()
    return true
}

/** Capas usadas há pouco ficam na memória, para a rolagem não reler o disco. */
private val coverCache = LinkedHashMap<String, ImageBitmap>(64, 0.75f, true)
private var coverBytes = 0L
private const val COVER_LIMIT = 96L * 1024 * 1024

private fun bytesOf(image: ImageBitmap) = image.width.toLong() * image.height * 4

private fun keepCover(path: String, image: ImageBitmap) {
    synchronized(coverCache) {
        coverCache.put(path, image)?.let { coverBytes -= bytesOf(it) }
        coverBytes += bytesOf(image)
        // As usadas há mais tempo saem primeiro.
        val oldest = coverCache.values.iterator()
        while (coverBytes > COVER_LIMIT && oldest.hasNext()) {
            coverBytes -= bytesOf(oldest.next())
            oldest.remove()
        }
    }
}

private fun clearCovers() {
    synchronized(coverCache) {
        coverCache.clear()
        coverBytes = 0
    }
}

private suspend fun loadCover(path: String): ImageBitmap? = withContext(Dispatchers.IO) {
    synchronized(coverCache) { coverCache[path] }
        ?: runCatching { Image.makeFromEncoded(File(path).readBytes()).toComposeImageBitmap() }.getOrNull()
            ?.also { keepCover(path, it) }
}

/** Registra falhas inesperadas em um arquivo, para poderem ser enviadas junto de um relato. */
private fun logErrors(file: File) {
    val previous = Thread.getDefaultUncaughtExceptionHandler()
    Thread.setDefaultUncaughtExceptionHandler { thread, error ->
        runCatching {
            file.parentFile?.mkdirs()
            // Rotação: guarda o log atual e o anterior, com cerca de 1 MB cada.
            if (file.length() > 1_000_000) {
                val old = File(file.path + ".1")
                old.delete()
                file.renameTo(old)
            }
            file.appendText("${LocalDateTime.now()} ${AppInfo.VERSION} [${thread.name}]\n${error.stackTraceToString()}\n")
        }
        previous?.uncaughtException(thread, error) ?: error.printStackTrace()
    }
}

/** Um segundo de silêncio em WAV. */
private fun testTone(): File {
    val format = AudioFormat(8_000f, 16, 1, true, false)
    val file = File.createTempFile("aurora-teste", ".wav").apply { deleteOnExit() }
    val data = ByteArray(16_000)
    AudioInputStream(ByteArrayInputStream(data), format, 8_000).use {
        AudioSystem.write(it, AudioFileFormat.Type.WAVE, file)
    }
    return file
}
