package com.aurora.player.application.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.aurora.player.application.player.PlaybackSession
import com.aurora.player.application.player.RepeatMode
import com.aurora.player.design.theme.ThemeMode
import com.aurora.player.domain.repository.PreferencesRepository

data class PlaybackPreferences(
    val volume: Float = 1f,
    val repeat: RepeatMode = RepeatMode.Off,
    val shuffle: Boolean = false,
)

private const val THEME = "theme"
private const val NOTIFICATIONS = "notifications"
private const val VOLUME = "volume"
private const val REPEAT = "repeat"
private const val SHUFFLE = "shuffle"
private const val QUEUE = "session_queue"
private const val INDEX = "session_index"
private const val POSITION = "session_position"

/** Preferências do usuário. Valores ausentes ou inválidos voltam ao padrão. */
class SettingsController(private val repository: PreferencesRepository) {
    var theme by mutableStateOf(
        ThemeMode.entries.firstOrNull { it.name == repository.preference(THEME) } ?: ThemeMode.Dark,
    )
        private set
    var notifications by mutableStateOf(repository.preference(NOTIFICATIONS) != "false")
        private set

    fun changeTheme(mode: ThemeMode) {
        theme = mode
        repository.setPreference(THEME, mode.name)
    }

    fun changeNotifications(enabled: Boolean) {
        notifications = enabled
        repository.setPreference(NOTIFICATIONS, enabled.toString())
    }

    // Caminhos do Windows não contêm quebra de linha, que serve de separador.
    fun session(): PlaybackSession? {
        val queue = repository.preference(QUEUE)?.split('\n')?.filter { it.isNotEmpty() }.orEmpty()
        val index = repository.preference(INDEX)?.toIntOrNull() ?: 0
        if (index !in queue.indices) return null
        return PlaybackSession(queue, index, repository.preference(POSITION)?.toLongOrNull() ?: 0)
    }

    fun saveSession(session: PlaybackSession) {
        repository.setPreference(QUEUE, session.queue.joinToString("\n"))
        repository.setPreference(INDEX, session.index.toString())
        repository.setPreference(POSITION, session.positionMs.toString())
    }

    fun playback() = PlaybackPreferences(
        volume = repository.preference(VOLUME)?.toFloatOrNull()?.takeIf { it in 0f..1f } ?: 1f,
        repeat = RepeatMode.entries.firstOrNull { it.name == repository.preference(REPEAT) } ?: RepeatMode.Off,
        shuffle = repository.preference(SHUFFLE) == "true",
    )

    fun savePlayback(preferences: PlaybackPreferences) {
        repository.setPreference(VOLUME, preferences.volume.toString())
        repository.setPreference(REPEAT, preferences.repeat.name)
        repository.setPreference(SHUFFLE, preferences.shuffle.toString())
    }
}
