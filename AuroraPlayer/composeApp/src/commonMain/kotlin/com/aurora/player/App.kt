package com.aurora.player

import androidx.compose.animation.Crossfade
import com.aurora.player.presentation.library.HistoryScreen
import com.aurora.player.design.components.TopBar
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController
import com.aurora.player.presentation.playlists.ConfirmDialog
import com.aurora.player.presentation.player.formatTime
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.model.MediaFormats
import com.aurora.player.application.player.PlaybackSession
import com.aurora.player.presentation.library.VideosScreen
import com.aurora.player.presentation.library.MusicScreen
import com.aurora.player.presentation.library.MediaList
import com.aurora.player.presentation.library.LibraryScreen
import com.aurora.player.presentation.library.ArtistsScreen
import com.aurora.player.presentation.library.AlbumsScreen
import com.aurora.player.presentation.library.FavoritesScreen
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.application.library.search
import com.aurora.player.application.library.LibraryController
import com.aurora.player.application.library.MusicArtController
import com.aurora.player.design.components.LocalArtistPhotos
import com.aurora.player.application.settings.SettingsController
import com.aurora.player.application.streaming.StreamingController
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.presentation.streaming.StreamingScreen
import com.aurora.player.design.components.Sidebar
import com.aurora.player.design.theme.AuroraTheme
import com.aurora.player.design.theme.ThemeMode
import com.aurora.player.design.theme.isDark
import com.aurora.player.navigation.Destination
import com.aurora.player.navigation.Navigator
import com.aurora.player.presentation.playlists.AddToPlaylistDialog
import com.aurora.player.presentation.playlists.LocalAddToPlaylist
import com.aurora.player.presentation.playlists.LocalUiState
import com.aurora.player.presentation.playlists.PlaylistsScreen
import com.aurora.player.presentation.home.HomeScreen
import com.aurora.player.presentation.player.MiniPlayer
import com.aurora.player.presentation.player.PlayerScreen
import com.aurora.player.presentation.player.PlayerUiState
import com.aurora.player.presentation.settings.SettingsScreen
import kotlinx.coroutines.delay

@Composable
fun App(
    navigator: Navigator,
    ui: PlayerUiState,
    player: PlayerController,
    library: LibraryController,
    settings: SettingsController,
    savedSession: PlaybackSession?,
    cacheBytes: () -> Long,
    onClearCache: () -> Unit,
    streaming: StreamingController,
    metadata: MetadataController,
    musicArt: MusicArtController,
    findMissing: suspend (List<String>) -> Set<String>,
    pickImage: () -> String?,
    onAddFolder: () -> Unit,
    textFont: FontFamily,
    iconFont: FontFamily,
    fullscreen: Boolean,
    userActivity: Int,
    onFullscreenChange: (Boolean) -> Unit,
    onOpenFiles: () -> Unit,
    onPickSubtitle: () -> Unit,
    videoSurface: @Composable (Modifier, Boolean) -> Unit,
    onDarkChange: (Boolean) -> Unit,
) {
    val themeMode = settings.theme
    var query by remember { mutableStateOf("") }
    var queueOpen by remember { mutableStateOf(false) }
    var offer by remember { mutableStateOf(savedSession) }
    var adding by remember { mutableStateOf<MediaItem?>(null) }
    val open: (Destination) -> Unit = {
        onFullscreenChange(false)
        ui.expanded = false
        query = ""
        navigator.navigateTo(it)
    }
    val play: (List<MediaItem>, Int) -> Unit = { list, index -> player.open(list.map { it.path }, index) }

    // Volta ao ponto salvo; perto do fim, começa do início.
    val resume: (List<MediaItem>, Int) -> Unit = { list, index ->
        val item = list[index]
        val finished = item.durationMs > 0 && item.positionMs >= item.durationMs - 10_000
        player.resume(PlaybackSession(list.map { it.path }, index, if (finished) 0 else item.positionMs))
    }

    // Registra o histórico dos arquivos que fazem parte da biblioteca.
    LaunchedEffect(player.current) {
        player.current?.let {
            offer = null
            library.markPlayed(it)
        }
    }
    LaunchedEffect(player) {
        while (true) {
            player.tick()
            delay(250)
        }
    }
    // Um vídeo abre o player expandido; o usuário pode recolher depois.
    LaunchedEffect(player.current, player.snapshot.hasVideo) {
        if (player.snapshot.hasVideo) ui.expanded = true
    }

    LaunchedEffect(library.items, library.scanning, metadata.artworkKey) { musicArt.sync() }

    // Consultado a cada quadro e por linha da fila; um índice evita percorrer a biblioteca toda vez.
    val byPath = remember(library.items) { library.items.associateBy { it.path } }
    val currentItem = byPath[player.current]

    AuroraTheme(themeMode, textFont, iconFont) {
        val dark = isDark(themeMode)
        LaunchedEffect(dark) { onDarkChange(dark) }
        CompositionLocalProvider(
            LocalUiState provides ui,
            LocalArtistPhotos provides musicArt.artistPhotos,
            LocalAddToPlaylist provides { item: MediaItem -> adding = item },
        ) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val showPlayer = ui.expanded && player.current != null
            BoxWithConstraints {
                val compact = maxWidth < 900.dp
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(1f).fillMaxWidth()) {
                        // No vídeo e em tela cheia o player ocupa a janela inteira.
                        if (!(showPlayer && (fullscreen || player.showsVideo))) {
                            Sidebar(navigator.current, compact, onSelect = open)
                        }
                        Column(Modifier.weight(1f)) {
                            if (showPlayer) {
                                PlayerScreen(
                                    player = player,
                                    item = currentItem,
                                    titleOf = { path ->
                                        byPath[path]?.title
                                            ?: path.substringAfterLast('\\').substringAfterLast('/')
                                    },
                                    onToggleFavorite = library::toggleFavorite,
                                    fullscreen = fullscreen,
                                    userActivity = userActivity,
                                    onFullscreenChange = onFullscreenChange,
                                    onClose = {
                                        onFullscreenChange(false)
                                        ui.expanded = false
                                    },
                                    onPickSubtitle = onPickSubtitle,
                                    queueOpen = queueOpen,
                                    onToggleQueue = { queueOpen = !queueOpen },
                                    videoSurface = videoSurface,
                                )
                            } else {
                                TopBar(
                                    query = query,
                                    onQueryChange = { query = it },
                                    dark = dark,
                                    onDarkChange = { settings.changeTheme(if (it) ThemeMode.Dark else ThemeMode.Light) },
                                    onOpenFiles = onOpenFiles,
                                    onSearchFocus = { ui.searchFocused = it },
                                )
                                if (navigator.current != Destination.Home) {
                                    Text(
                                        navigator.current.title,
                                        Modifier.padding(start = 24.dp, bottom = 8.dp),
                                        style = MaterialTheme.typography.headlineMedium,
                                    )
                                }
                                Crossfade(navigator.current, Modifier.weight(1f)) { destination ->
                                    // Streaming filtra os próprios cartões com o texto pesquisado.
                                    if (query.isNotBlank() && destination != Destination.Settings &&
                                        destination != Destination.Streaming
                                    ) {
                                        MediaList(search(library.items, query), play, library::hide, library::toggleFavorite)
                                    } else {
                                        when (destination) {
                                            Destination.Home -> HomeScreen(library.items, open, play, onAddFolder, onOpenFiles, library.playlists, resume)
                                            Destination.Library -> LibraryScreen(library, onAddFolder)
                                            Destination.Music -> MusicScreen(library, play)
                                            Destination.Videos -> VideosScreen(library, play)
                                            Destination.Albums -> AlbumsScreen(library, play)
                                            Destination.Artists -> ArtistsScreen(library, play)
                                            Destination.Favorites -> FavoritesScreen(library, play)
                                            Destination.History -> HistoryScreen(library, play)
                                            Destination.Settings -> SettingsScreen(settings, metadata, musicArt, cacheBytes, library.scanning, onClearCache)
                                            Destination.Streaming ->
                                                StreamingScreen(library, streaming, metadata, query, resume, onAddFolder, findMissing, pickImage)
                                            Destination.Playlists -> PlaylistsScreen(library, play)
                                        }
                                    }
                                }
                            }
                        }
                    }
                    if (!showPlayer) {
                        MiniPlayer(
                            player, currentItem, library::toggleFavorite, onOpenFiles,
                            onShowQueue = {
                                queueOpen = true
                                ui.expanded = true
                            },
                            onExpand = { ui.expanded = true },
                        )
                    }
                }
            }
        }
        offer?.let { session ->
            val path = session.queue[session.index]
            val video = MediaFormats.kindOf(path) == MediaKind.Video
            val title = library.items.firstOrNull { it.path == path }?.title
                ?: path.substringAfterLast('\\').substringAfterLast('/')
            ConfirmDialog(
                if (video) "Continuar assistindo?" else "Continuar ouvindo?",
                "$title, a partir de ${formatTime(session.positionMs)}",
                "Continuar",
                dismissLabel = "Agora não",
                onConfirm = { player.resume(session) },
            ) { offer = null }
        }
        adding?.let { item -> AddToPlaylistDialog(library, item) { adding = null } }
        }
    }
}
