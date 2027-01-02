package com.aurora.player.domain.model

/** [paths] guarda a ordem escolhida pelo usuário. */
data class Playlist(val id: Long, val name: String, val paths: List<String> = emptyList())
