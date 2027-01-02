package com.aurora.player.domain.streaming

/**
 * Dados de um filme ou série obtidos de um provedor. [externalId] `null` significa que não há
 * correspondência: ou a busca não foi conclusiva, ou o usuário a removeu ([manual]).
 */
data class WorkInfo(
    val key: String,
    val externalId: Int? = null,
    val title: String = "",
    val originalTitle: String = "",
    val year: Int? = null,
    val overview: String = "",
    val genres: List<String> = emptyList(),
    val rating: Double? = null,
    val certification: String? = null,
    val imdbId: String? = null,
    val poster: String? = null,
    val seasonCount: Int = 0,
    val manual: Boolean = false,
    val fetchedAt: Long = 0,
)

/** Temporada usada para guardar episódios procurados por numeração absoluta. */
const val ABSOLUTE_SEASON = -1

data class EpisodeInfo(
    val workKey: String,
    val season: Int,
    val episode: Int,
    val name: String,
    val overview: String = "",
    val still: String? = null,
)

data class SearchResult(val externalId: Int, val title: String, val originalTitle: String, val year: Int?, val overview: String)

private fun normalized(name: String) = name.lowercase().filter { it.isLetterOrDigit() }

/**
 * Só associa sozinho quando um único resultado tem o mesmo nome (e o mesmo ano, se conhecido).
 * Em qualquer outro caso a escolha fica com o usuário.
 */
fun confidentMatch(results: List<SearchResult>, name: String, year: Int?): SearchResult? {
    val wanted = normalized(name)
    val same = results.filter {
        (normalized(it.title) == wanted || normalized(it.originalTitle) == wanted) &&
            (year == null || it.year == null || it.year in year - 1..year + 1)
    }
    return same.singleOrNull()
}

fun workKey(type: ContentType, name: String, year: Int?): String =
    if (type == ContentType.Series) "tv/${normalized(name)}" else "movie/${normalized(name)}/${year ?: ""}"

/**
 * Localiza episódios pela posição na série, contando as temporadas regulares em ordem. Serve tanto
 * quando o provedor reinicia a contagem a cada temporada quanto quando ele a mantém contínua.
 */
fun <T> absoluteEpisodes(wanted: Set<Int>, seasonCount: Int, season: (Int) -> List<T>): List<Pair<Int, T?>> {
    val last = wanted.maxOrNull() ?: return emptyList()
    val found = mutableMapOf<Int, T>()
    var offset = 0
    var number = 1
    while (number <= seasonCount && offset < last) {
        val episodes = season(number++)
        episodes.forEachIndexed { index, episode ->
            if (offset + index + 1 in wanted) found[offset + index + 1] = episode
        }
        offset += episodes.size
    }
    return wanted.sorted().map { it to found[it] }
}
