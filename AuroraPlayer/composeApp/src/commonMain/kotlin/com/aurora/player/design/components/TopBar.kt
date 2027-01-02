package com.aurora.player.design.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.design.icons.AuroraIcons

@Composable
fun TopBar(
    query: String,
    onQueryChange: (String) -> Unit,
    dark: Boolean,
    onDarkChange: (Boolean) -> Unit,
    onOpenFiles: () -> Unit,
    onSearchFocus: (Boolean) -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.weight(1f)) {
            Row(
                Modifier.widthIn(max = 560.dp).fillMaxWidth().height(38.dp)
                    .clip(MaterialTheme.shapes.medium)
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AuroraIcon(AuroraIcons.SEARCH)
                Spacer(Modifier.width(14.dp))
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface),
                    cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                    modifier = Modifier.weight(1f).onFocusChanged { onSearchFocus(it.isFocused) }.semantics { contentDescription = "Pesquisar" },
                    decorationBox = { field ->
                        if (query.isEmpty()) {
                            Text("Pesquisar no Aurora Player...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        field()
                    },
                )
            }
        }
        GlyphButton(AuroraIcons.OPEN_FILE, "Abrir arquivos", onClick = onOpenFiles)
        Spacer(Modifier.width(8.dp))
        AuroraIcon(AuroraIcons.SUN)
        Switch(
            checked = dark,
            onCheckedChange = onDarkChange,
            modifier = Modifier.padding(horizontal = 8.dp).semantics { contentDescription = "Tema escuro" },
        )
        AuroraIcon(AuroraIcons.MOON)
    }
}
