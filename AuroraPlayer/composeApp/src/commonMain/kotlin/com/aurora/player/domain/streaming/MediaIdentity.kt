package com.aurora.player.domain.streaming

enum class ContentType(val label: String) { Series("Séries"), Movie("Filmes"), Other("Outros") }

/**
 * O que um arquivo de vídeo é. [season] 0 indica especiais e OVAs; `null`, numeração absoluta.
 * [uncertain] marca palpites que o usuário deve conferir; [manual] marca correções do usuário.
 */
data class MediaIdentity(
    val type: ContentType,
    val name: String,
    val season: Int? = null,
    val episode: Int? = null,
    val year: Int? = null,
    val resolution: String? = null,
    val uncertain: Boolean = false,
    val manual: Boolean = false,
)
