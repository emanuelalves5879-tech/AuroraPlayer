package com.aurora.player.presentation.common

import androidx.compose.runtime.Composable
import com.aurora.player.design.components.EmptyState
import com.aurora.player.navigation.Destination

@Composable
fun EmptyPage(destination: Destination) {
    EmptyState(destination.icon, destination.emptyTitle, destination.emptyMessage)
}
