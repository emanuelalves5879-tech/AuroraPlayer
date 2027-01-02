package com.aurora.player.presentation.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.aurora.player.presentation.playlists.LocalUiState
import com.aurora.player.application.streaming.MetadataController
import com.aurora.player.application.library.MusicArtController
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material3.OutlinedTextField
import com.aurora.player.presentation.playlists.ConfirmDialog
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.aurora.player.AppInfo
import com.aurora.player.design.components.Logo
import com.aurora.player.application.settings.SettingsController
import com.aurora.player.design.theme.ThemeMode

@Composable
fun SettingsScreen(
    settings: SettingsController,
    metadata: MetadataController,
    musicArt: MusicArtController,
    cacheBytes: () -> Long,
    clearingDisabled: Boolean,
    onClearCache: () -> Unit,
) {
    var confirmingClear by remember { mutableStateOf(false) }
    // Recalculado quando uma atualização da biblioteca começa ou termina.
    val size = remember(clearingDisabled) { cacheBytes() }
    val links = LocalUriHandler.current
    val themeMode = settings.theme
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
        Text("Aparência", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Surface(shape = MaterialTheme.shapes.medium, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(8.dp)) {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = mode == themeMode,
                                role = Role.RadioButton,
                                onClick = { settings.changeTheme(mode) },
                            )
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = mode == themeMode, onClick = null)
                        Spacer(Modifier.width(12.dp))
                        Text(mode.label)
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
        Text("Notificações", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth()
                .toggleable(settings.notifications, role = Role.Switch, onValueChange = settings::changeNotifications)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Avisar a troca de mídia quando o Aurora estiver em segundo plano", Modifier.weight(1f))
            Switch(checked = settings.notifications, onCheckedChange = null)
        }
        Text(
            "Tema, volume, repetição e ordem aleatória ficam salvos.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(24.dp))
        Text("Atalhos de teclado", style = MaterialTheme.typography.titleMedium)
        listOf(
            "Espaço ou K: reproduzir ou pausar",
            "← ou J: voltar 10 s · → ou L: avançar 10 s",
            "↑ e ↓: volume · M: silenciar",
            "N: próxima · P: anterior",
            "F11: tela cheia em qualquer tela · F: no player",
            "Esc: sair da tela cheia, do player ou da janela maximizada",
        ).forEach { Text(it) }
        Spacer(Modifier.height(24.dp))
        ApiTutorial()
        Spacer(Modifier.height(16.dp))
        MetadataSettings(metadata)
        Spacer(Modifier.height(24.dp))
        Text("Músicas", style = MaterialTheme.typography.titleMedium)
        Row(
            Modifier.fillMaxWidth()
                .toggleable(musicArt.enabled, role = Role.Switch, onValueChange = musicArt::changeEnabled)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Buscar capas e fotos na internet", Modifier.weight(1f))
            Switch(checked = musicArt.enabled, onCheckedChange = null)
        }
        Text(
            "Envia nomes de artistas, álbuns e músicas ao MusicBrainz. Fotos de artistas exigem a chave do Fanart.tv.",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(
            Modifier.fillMaxWidth()
                .toggleable(musicArt.identifying, role = Role.Switch, onValueChange = musicArt::changeIdentifying)
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Identificar pelo som as músicas sem nome", Modifier.weight(1f))
            Switch(checked = musicArt.identifying, onCheckedChange = null)
        }
        Text(
            "Envia ao AcoustID a impressão sonora e a duração, nunca o arquivo. Precisa das duas chaves abaixo.",
            style = MaterialTheme.typography.bodySmall,
        )
        KeySetting(
            title = "AcoustID: chave do aplicativo",
            description = if (musicArt.appKey.isEmpty()) "Não informada." else "Salva.",
            name = "aplicativo",
            saved = musicArt.appKey.isNotEmpty(),
            onChange = musicArt::changeAppKey,
        )
        KeySetting(
            title = "AcoustID: sua chave de usuário",
            description = if (musicArt.userKey.isEmpty()) "Não informada." else "Salva.",
            name = "usuário",
            saved = musicArt.userKey.isNotEmpty(),
            onChange = musicArt::changeUserKey,
        )
        if (musicArt.progress.isNotEmpty()) Text(musicArt.progress, style = MaterialTheme.typography.bodySmall)
        if (musicArt.busy) Text("Buscando informações das músicas…", style = MaterialTheme.typography.bodySmall)
        musicArt.message?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Spacer(Modifier.height(24.dp))
        Text("Armazenamento", style = MaterialTheme.typography.titleMedium)
        Text("Capas e miniaturas em cache: ${formatSize(size)}")
        OutlinedButton(onClick = { confirmingClear = true }, enabled = !clearingDisabled) { Text("Limpar cache") }
        if (clearingDisabled) {
            Text("Aguarde a atualização da biblioteca terminar.", style = MaterialTheme.typography.bodySmall)
        }
        Spacer(Modifier.height(24.dp))
        Text("Sobre", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo(Modifier.size(28.dp))
            Spacer(Modifier.width(12.dp))
            Text("${AppInfo.NAME} ${AppInfo.VERSION}")
        }
        Text(
            "This product uses the TMDB API but is not endorsed or certified by TMDB.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text("Imagens opcionais: fanart.tv e Cover Art Archive. Dados musicais: MusicBrainz e AcoustID.", style = MaterialTheme.typography.bodySmall)
        Text("Projeto no GitHub:")
        // Se não houver navegador disponível, o endereço continua visível.
        TextButton(onClick = { runCatching { links.openUri(AppInfo.REPOSITORY_URL) } }) {
            Text(AppInfo.REPOSITORY_URL)
        }
        Spacer(Modifier.height(24.dp))
    }
    if (confirmingClear) {
        ConfirmDialog(
            "Limpar cache?",
            "As capas e miniaturas serão apagadas e criadas novamente. Seus arquivos, playlists, " +
                "favoritos, histórico e configurações não são alterados.",
            "Limpar",
            onConfirm = onClearCache,
        ) { confirmingClear = false }
    }
}

@Composable
private fun MetadataSettings(metadata: MetadataController) {
    KeySetting(
        title = "Pôsteres e sinopses (TMDb)",
        description = if (metadata.enabled) {
            "Ativado. Os nomes dos filmes e séries são enviados ao TMDb para a busca."
        } else {
            "Desativado. Informe sua API Key ou token de leitura do themoviedb.org. " +
                "Com ela, os nomes dos filmes e séries passam a ser enviados ao TMDb."
        },
        name = "TMDb",
        saved = metadata.enabled,
        onChange = metadata::changeKey,
    )
    Spacer(Modifier.height(16.dp))
    KeySetting(
        title = "Capas alternativas (Fanart.tv)",
        description = "Opcional. Com sua chave do fanart.tv, o botão Trocar capa oferece outros pôsteres. " +
            "Ao buscar, o identificador da obra é enviado ao Fanart.tv.",
        name = "Fanart.tv",
        saved = metadata.artworkKey.isNotEmpty(),
        onChange = metadata::changeArtworkKey,
    )
}

@Composable
private fun KeySetting(title: String, description: String, name: String, saved: Boolean, onChange: (String) -> Unit) {
    var typed by remember { mutableStateOf("") }
    val ui = LocalUiState.current
    // Enquanto se digita, os atalhos do player ficam desligados.
    DisposableEffect(ui) { onDispose { ui.searchFocused = false } }

    Text(title, style = MaterialTheme.typography.titleMedium)
    Text(description, style = MaterialTheme.typography.bodySmall)
    Row(verticalAlignment = Alignment.CenterVertically) {
        OutlinedTextField(
            value = typed,
            onValueChange = { typed = it },
            label = { Text(if (saved) "Substituir a chave" else "Chave do $name") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.weight(1f).onFocusChanged { ui.searchFocused = it.isFocused },
        )
        TextButton(
            enabled = typed.isNotBlank(),
            onClick = {
                onChange(typed)
                typed = ""
            },
        ) { Text("Salvar") }
        if (saved) TextButton(onClick = { onChange("") }) { Text("Remover") }
    }
}

private fun formatSize(bytes: Long): String = when {
    bytes < 1024 * 1024 -> "${bytes / 1024} KB"
    else -> "${bytes * 10 / (1024 * 1024) / 10.0} MB"
}
