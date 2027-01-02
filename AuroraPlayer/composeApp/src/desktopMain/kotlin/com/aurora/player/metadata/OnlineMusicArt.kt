package com.aurora.player.metadata

import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.repository.MusicArtProvider
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.io.IOException
import java.net.URL
import java.net.URLEncoder

private const val MUSICBRAINZ = "https://musicbrainz.org/ws/2"
private const val COVERS = "https://coverartarchive.org/release-group"
private const val FANART_MUSIC = "https://webservice.fanart.tv/v3/music"
private const val MINIMUM_SCORE = 90

private fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
private fun JsonObject.list(name: String): List<JsonObject> = (this[name] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()
private fun normalized(text: String) = text.lowercase().filter { it.isLetterOrDigit() }

private fun JsonObject.sure() = (text("score")?.toIntOrNull() ?: 0) >= MINIMUM_SCORE
private fun JsonObject.by(artist: String) =
    list("artist-credit").any { normalized(it.text("name").orEmpty()) == normalized(artist) }

private fun parse(json: String) = Json.parseToJsonElement(json) as JsonObject

fun parseReleaseGroups(json: String, artist: String, album: String): List<String> = parse(json).list("release-groups")
    .filter { it.sure() && it.by(artist) && normalized(it.text("title").orEmpty()) == normalized(album) }
    .mapNotNull { it.text("id") }

fun parseRecordings(json: String, artist: String, title: String): List<String> = parse(json).list("recordings")
    .filter { it.sure() && it.by(artist) && normalized(it.text("title").orEmpty()) == normalized(title) }
    .flatMap { it.list("releases") }
    .mapNotNull { (it["release-group"] as? JsonObject)?.text("id") }
    .distinct()

fun parseArtist(json: String, artist: String): String? = parse(json).list("artists")
    .firstOrNull { it.sure() && normalized(it.text("name").orEmpty()) == normalized(artist) }
    ?.text("id")

/** Capas do Cover Art Archive (via MusicBrainz) e fotos de artistas do Fanart.tv. */
class OnlineMusicArt(private val images: File) : MusicArtProvider {
    private var lastSearch = 0L

    override fun albumCover(artist: String, album: String): String? {
        val json = search("release-group", "releasegroup:${quoted(album)} AND artist:${quoted(artist)}") ?: return null
        return cover(parseReleaseGroups(json, artist, album))
    }

    override fun songCover(artist: String, title: String): String? {
        val json = search("recording", "recording:${quoted(title)} AND artist:${quoted(artist)}") ?: return null
        return cover(parseRecordings(json, artist, title))
    }

    override fun artistPhoto(artist: String, fanartKey: String): String? {
        val json = search("artist", "artist:${quoted(artist)}") ?: return null
        val id = parseArtist(json, artist) ?: return null
        val response = get("$FANART_MUSIC/$id?api_key=${encoded(fanartKey)}", "Fanart.tv") ?: return null
        val url = parse(response.toString(Charsets.UTF_8)).list("artistthumb")
            .maxByOrNull { it.text("likes")?.toIntOrNull() ?: 0 }?.text("url") ?: return null
        return save(url.replace("http://", "https://"), "artist-$id.jpg", "Fanart.tv")
    }

    private fun cover(releaseGroups: List<String>): String? = releaseGroups.take(3).firstNotNullOfOrNull {
        save("$COVERS/$it/front-500", "album-$it.jpg", "Cover Art Archive")
    }

    private fun save(address: String, name: String, service: String): String? {
        val target = File(images, name)
        if (target.isFile) return target.absolutePath
        val bytes = get(address, service) ?: return null
        images.mkdirs()
        target.writeBytes(bytes)
        return target.absolutePath
    }

    /** O MusicBrainz pede no máximo uma consulta por segundo. */
    private fun search(entity: String, query: String): String? {
        val wait = lastSearch + 1100 - System.currentTimeMillis()
        if (wait > 0) Thread.sleep(wait)
        lastSearch = System.currentTimeMillis()
        return get("$MUSICBRAINZ/$entity/?query=${encoded(query)}&fmt=json&limit=5", "MusicBrainz")?.toString(Charsets.UTF_8)
    }

    private fun quoted(text: String) = "\"" + text.replace("\\", "\\\\").replace("\"", "\\\"") + "\""
    private fun encoded(text: String) = URLEncoder.encode(text, "UTF-8")

    /** `null` quando não existe. Redirecionamentos são seguidos sempre por HTTPS. */
    private fun get(address: String, service: String): ByteArray? {
        var current = address
        try {
            repeat(6) {
                val connection = openConnection(current)
                connection.instanceFollowRedirects = false
                when (val status = connection.responseCode) {
                    200 -> return connection.inputStream.use { it.readBytes() }
                    301, 302, 303, 307, 308 -> {
                        val next = connection.getHeaderField("Location") ?: return null
                        current = URL(URL(current), next).toString().replace("http://", "https://")
                    }
                    404 -> return null
                    401, 403 -> throw MetadataException("O $service recusou o acesso. Confira a chave em Configurações.", invalidKey = true)
                    429, 503 -> throw MetadataException("O $service pediu uma pausa. A busca continua na próxima abertura.")
                    else -> throw MetadataException("O $service respondeu com o erro $status.")
                }
            }
            return null
        } catch (error: IOException) {
            // A mensagem original pode conter o endereço com a chave, por isso não é repassada.
            throw MetadataException("Sem conexão com o $service.")
        }
    }
}
