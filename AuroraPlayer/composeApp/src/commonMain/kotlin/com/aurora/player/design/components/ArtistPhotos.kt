package com.aurora.player.design.components

import androidx.compose.runtime.compositionLocalOf

/** Fotos de artistas, indexadas pelo nome em minúsculas. */
val LocalArtistPhotos = compositionLocalOf<Map<String, String>> { emptyMap() }
