package com.aurora.player.presentation.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aurora.player.application.player.PlayerController

@Composable
fun QueuePanel(player: PlayerController, titleOf: (String) -> String) {
    Surface(
        modifier = Modifier.width(280.dp).fillMaxHeight(),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.88f),
        // Com transparência o Material não deduz a cor do texto, que ficaria preto.
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Column(Modifier.padding(12.dp)) {
            Text("Fila de reprodução", style = MaterialTheme.typography.titleMedium)
            LazyColumn {
                itemsIndexed(player.queue) { index, path ->
                    Text(
                        titleOf(path),
                        modifier = Modifier.fillMaxWidth().clickable { player.playAt(index) }.padding(vertical = 8.dp),
                        color = if (index == player.index) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
