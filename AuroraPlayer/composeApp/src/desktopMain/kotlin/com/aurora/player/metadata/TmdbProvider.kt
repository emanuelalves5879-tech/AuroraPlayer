package com.aurora.player.metadata

import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.streaming.ABSOLUTE_SEASON
import com.aurora.player.domain.streaming.absoluteEpisodes
import com.aurora.player.domain.repository.MetadataProvider
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.EpisodeInfo
import com.aurora.player.domain.streaming.SearchResult
import com.aurora.player.domain.streaming.WorkInfo
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.io.IOException
import java.net.URLEncoder

private const val API = "https://api.themoviedb.org/3"
private const val IMAGES = "https://image.tmdb.org/t/p"
private const val LANGUAGE = "pt-BR"

private fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull?.takeIf { it.isNotBlank() }
private fun JsonObject.number(name: String): Int? = text(name)?.toIntOrNull()
private fun JsonObject.child(name: String): JsonObject? = this[name] as? JsonObject
private fun JsonObject.list(name: String): List<JsonObject> = (this[name] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()
private fun year(date: String?): Int? = date?.take(4)?.toIntOrNull()

fun parseSearch(json: String): List<SearchResult> = (Json.parseToJsonElement(json) as JsonObject).list("results").mapNotNull {
    val id = it.number("id") ?: return@mapNotNull null
    val title = it.text("title") ?: it.text("name") ?: return@mapNotNull null
    SearchResult(
        externalId = id,
        title = title,
        originalTitle = it.text("original_title") ?: it.text("original_name") ?: title,
        year = year(it.text("release_date") ?: it.text("first_air_date")),
        overview = it.text("overview").orEmpty(),
    )
}

/** Classificação indicativa brasileira, quando informada. */
private fun certification(details: JsonObject): String? {
    fun brazil(container: String) = details.child(container)?.list("results")?.firstOrNull { it.text("iso_3166_1") == "BR" }
    return brazil("content_ratings")?.text("rating")
        ?: brazil("release_dates")?.list("release_dates")?.firstNotNullOfOrNull { it.text("certification") }
}

fun parseDetails(json: String, key: String): WorkInfo {
    val details = Json.parseToJsonElement(json) as JsonObject
    val title = details.text("title") ?: details.text("name").orEmpty()
    val votes = details.number("vote_count") ?: 0
    return WorkInfo(
        key = key,
        externalId = details.number("id"),
        title = title,
        originalTitle = details.text("original_title") ?: details.text("original_name") ?: title,
        year = year(details.text("release_date") ?: details.text("first_air_date")),
        overview = details.text("overview").orEmpty(),
        genres = details.list("genres").mapNotNull { it.text("name") },
        rating = details.text("vote_average")?.toDoubleOrNull()?.takeIf { votes > 0 },
        certification = certification(details),
        // Na série o tconst vem em external_ids; ele identifica a obra, não os episódios.
        imdbId = details.text("imdb_id") ?: details.child("external_ids")?.text("imdb_id"),
        seasonCount = details.number("number_of_seasons") ?: 0,
    )
}

/** [credential] pode ser a API Key (v3) ou o token de leitura (começa com "ey"). */
class TmdbProvider(private val credential: String, private val images: File) : MetadataProvider {
    override fun search(type: ContentType, name: String, year: Int?): List<SearchResult> {
        val series = type == ContentType.Series
        val filter = year?.let { "&${if (series) "first_air_date_year" else "year"}=$it" }.orEmpty()
        val query = URLEncoder.encode(name, "UTF-8")
        return parseSearch(request("/search/${if (series) "tv" else "movie"}?query=$query&language=$LANGUAGE$filter"))
    }

    override fun fetch(
        type: ContentType,
        externalId: Int,
        key: String,
        seasons: Set<Int>,
        absolute: Set<Int>,
    ): Pair<WorkInfo, List<EpisodeInfo>> {
        val series = type == ContentType.Series
        val path = if (series) "tv/$externalId" else "movie/$externalId"
        val extra = if (series) "external_ids,content_ratings" else "release_dates"
        val json = request("/$path?language=$LANGUAGE&append_to_response=$extra")
        val poster = (Json.parseToJsonElement(json) as JsonObject).text("poster_path")
        val work = parseDetails(json, key).copy(poster = download(poster, "w342"), fetchedAt = System.currentTimeMillis())
        if (!series) return work to emptyList()

        val cache = mutableMapOf<Int, List<JsonObject>>()
        fun season(number: Int) = cache.getOrPut(number) {
            val response = request("/tv/$externalId/season/$number?language=$LANGUAGE")
            (Json.parseToJsonElement(response) as JsonObject).list("episodes")
                .sortedBy { it.number("episode_number") ?: 0 }
        }
        fun episode(raw: JsonObject, season: Int, number: Int) = EpisodeInfo(
            key, season, number,
            name = raw.text("name").orEmpty(),
            overview = raw.text("overview").orEmpty(),
            still = download(raw.text("still_path"), "w300"),
        )

        val regular = seasons.filter { it <= work.seasonCount }.flatMap { number ->
            season(number).mapNotNull { raw -> raw.number("episode_number")?.let { episode(raw, number, it) } }
        }
        return work to regular + absoluteEpisodes(absolute, work.seasonCount, ::season).map { (number, raw) ->
            // Números que o TMDb não tem ficam registrados em branco, para não serem pedidos a cada início.
            if (raw == null) EpisodeInfo(key, ABSOLUTE_SEASON, number, "") else episode(raw, ABSOLUTE_SEASON, number)
        }
    }

    override fun tvdbId(externalId: Int): Int? =
        (Json.parseToJsonElement(request("/tv/$externalId/external_ids?language=$LANGUAGE")) as JsonObject).number("tvdb_id")

    private fun download(path: String?, size: String): String? = path?.let {
        downloadImage("$IMAGES/$size$it", File(images, "$size-${it.trimStart('/').replace('/', '-')}"))
    }

    private fun request(path: String): String {
        val token = credential.startsWith("ey")
        val address = API + path + if (token) "" else "&api_key=${URLEncoder.encode(credential, "UTF-8")}"
        try {
            val connection = openConnection(address)
            connection.setRequestProperty("Accept", "application/json")
            if (token) connection.setRequestProperty("Authorization", "Bearer $credential")
            when (val status = connection.responseCode) {
                200 -> return connection.inputStream.use { it.readBytes() }.toString(Charsets.UTF_8)
                401 -> throw MetadataException("O TMDb recusou a chave. Confira em Configurações.", invalidKey = true)
                429 -> throw MetadataException("O TMDb pediu uma pausa. Tente novamente em alguns minutos.")
                else -> throw MetadataException("O TMDb respondeu com o erro $status.")
            }
        } catch (error: IOException) {
            // A mensagem original pode conter o endereço com a chave, por isso não é repassada.
            throw MetadataException("Sem conexão com o TMDb. Os dados já salvos continuam disponíveis.")
        }
    }
}
