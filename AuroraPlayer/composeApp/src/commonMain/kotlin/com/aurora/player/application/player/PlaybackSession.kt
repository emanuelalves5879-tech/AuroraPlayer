package com.aurora.player.application.player

/** O que estava tocando: a fila, o item atual e o ponto em que parou. */
data class PlaybackSession(val queue: List<String>, val index: Int, val positionMs: Long)
