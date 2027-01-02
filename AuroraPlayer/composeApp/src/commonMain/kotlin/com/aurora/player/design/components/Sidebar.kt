package com.aurora.player.design.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aurora.player.design.icons.AuroraIcon
import com.aurora.player.navigation.Destination

@Composable
fun Sidebar(
    current: Destination,
    compact: Boolean,
    onSelect: (Destination) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .width(if (compact) 56.dp else 208.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
            .verticalScroll(rememberScrollState())
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Row(Modifier.padding(start = 10.dp, top = 8.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Logo(Modifier.size(22.dp))
            if (!compact) {
                Spacer(Modifier.width(12.dp))
                Text("Aurora Player", style = MaterialTheme.typography.titleMedium)
            }
        }
        Destination.entries.forEach { destination ->
            if (destination == Destination.Settings) {
                HorizontalDivider(Modifier.padding(vertical = 6.dp, horizontal = 10.dp))
            }
            SidebarItem(destination, destination == current, compact) { onSelect(destination) }
        }
    }
}

@Composable
private fun SidebarItem(
    destination: Destination,
    selected: Boolean,
    compact: Boolean,
    onClick: () -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val focused by interaction.collectIsFocusedAsState()
    // Color.Transparent é preto transparente: animar a partir dele escurece o item no meio da transição.
    val highlight = MaterialTheme.colorScheme.surfaceVariant
    val background by animateColorAsState(if (selected || hovered) highlight else highlight.copy(alpha = 0f))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(38.dp)
            .clip(MaterialTheme.shapes.medium)
            .background(background)
            .border(1.dp, if (focused) MaterialTheme.colorScheme.primary else Color.Transparent, MaterialTheme.shapes.medium)
            .hoverable(interaction)
            .selectable(
                selected = selected,
                interactionSource = interaction,
                indication = null,
                role = Role.Tab,
                onClick = onClick,
            )
            .semantics { contentDescription = destination.title },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .width(3.dp)
                .fillMaxHeight()
                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent),
        )
        Spacer(Modifier.width(10.dp))
        AuroraIcon(destination.icon)
        if (!compact) {
            Spacer(Modifier.width(16.dp))
            Text(destination.title, style = MaterialTheme.typography.bodyMedium, maxLines = 1)
        }
    }
}
