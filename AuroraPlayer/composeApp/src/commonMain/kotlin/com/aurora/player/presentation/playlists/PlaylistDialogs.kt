package com.aurora.player.presentation.playlists

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.aurora.player.application.library.LibraryController
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.presentation.player.PlayerUiState

/** Abre a escolha de playlist para um item; `null` onde a ação não existe. */
val LocalAddToPlaylist = staticCompositionLocalOf<((MediaItem) -> Unit)?> { null }

val LocalUiState = staticCompositionLocalOf { PlayerUiState() }

@Composable
internal fun PauseShortcuts() {
    val ui = LocalUiState.current
    DisposableEffect(ui) {
        ui.dialogs++
        onDispose { ui.dialogs-- }
    }
}

@Composable
fun NameDialog(title: String, initial: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    PauseShortcuts()
    var name by remember { mutableStateOf(initial) }
    val confirm = {
        if (name.isNotBlank()) {
            onConfirm(name)
            onDismiss()
        }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { confirm() }),
            )
        },
        confirmButton = { TextButton(onClick = confirm, enabled = name.isNotBlank()) { Text("Salvar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    action: String,
    dismissLabel: String = "Cancelar",
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    PauseShortcuts()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = {
                onConfirm()
                onDismiss()
            }) { Text(action) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(dismissLabel) } },
    )
}

@Composable
fun AddToPlaylistDialog(library: LibraryController, item: MediaItem, onDismiss: () -> Unit) {
    var creating by remember { mutableStateOf(library.playlists.isEmpty()) }
    if (creating) {
        NameDialog("Nova playlist", "", { library.createPlaylist(it, item.path) }, onDismiss)
        return
    }
    PauseShortcuts()
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Adicionar à playlist") },
        text = {
            Column(Modifier.heightIn(max = 280.dp).verticalScroll(rememberScrollState())) {
                library.playlists.forEach { playlist ->
                    val added = item.path in playlist.paths
                    TextButton(
                        onClick = {
                            library.addToPlaylist(playlist.id, item.path)
                            onDismiss()
                        },
                        enabled = !added,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text(if (added) "${playlist.name} (já adicionado)" else playlist.name) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { creating = true }) { Text("Nova playlist") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}
