package com.aurora.player.metadata

import com.aurora.player.domain.repository.ArtworkProvider
import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.streaming.ContentType
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.io.IOException
import java.net.URLEncoder

private const val API = "https://webservice.fanart.tv/v3"
private const val LIMIT = 8

private fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull

/** Endereços dos pôsteres: primeiro em português, depois em inglês, sem texto e, por fim, os demais. */
fun parsePosters(json: String, series: Boolean): List<String> {
    val list = (Json.parseToJsonElement(json) as JsonObject)[if (series) "tvposter" else "movieposter"] as? JsonArray
    val languages = listOf("pt", "en", "00")
    return list?.filterIsInstance<JsonObject>().orEmpty()
        .sortedWith(
            compareBy<JsonObject> { languages.indexOf(it.text("lang").orEmpty()).let { index -> if (index < 0) languages.size else index } }
                .thenByDescending { it.text("likes")?.toIntOrNull() ?: 0 },
        )
        .mapNotNull { it.text("url")?.takeIf { url -> url.isNotBlank() }?.replace("http://", "https://") }
}

class FanartProvider(private val key: String, private val images: File) : ArtworkProvider {
    override fun posters(type: ContentType, id: Int): List<String> {
        val series = type == ContentType.Series
        val json = request("${if (series) "tv" else "movies"}/$id") ?: return emptyList()
        return parsePosters(json, series).take(LIMIT).mapNotNull {
            downloadImage(it, File(images, "fanart-${it.substringAfterLast('/')}"))
        }
    }

    /** `null` quando o Fanart.tv não tem imagens para a obra. */
    private fun request(path: String): String? {
        try {
            val connection = openConnection("$API/$path?api_key=${URLEncoder.encode(key, "UTF-8")}")
            return when (val status = connection.responseCode) {
                200 -> connection.inputStream.use { it.readBytes() }.toString(Charsets.UTF_8)
                404 -> null
                401, 403 -> throw MetadataException("O Fanart.tv recusou a chave. Confira em Configurações.", invalidKey = true)
                else -> throw MetadataException("O Fanart.tv respondeu com o erro $status.")
            }
        } catch (error: IOException) {
            // A mensagem original pode conter o endereço com a chave, por isso não é repassada.
            throw MetadataException("Sem conexão com o Fanart.tv.")
        }
    }
}
