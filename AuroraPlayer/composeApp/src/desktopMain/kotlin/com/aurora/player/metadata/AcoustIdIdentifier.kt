package com.aurora.player.metadata

import com.aurora.player.domain.music.TrackName
import com.aurora.player.domain.repository.MetadataException
import com.aurora.player.domain.repository.MusicIdentifier
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.contentOrNull
import java.io.File
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

private const val LOOKUP = "https://api.acoustid.org/v2/lookup"
private const val MINIMUM_SCORE = 0.9
private const val INVALID_FINGERPRINT = 3

private fun JsonObject.text(name: String): String? = (this[name] as? JsonPrimitive)?.contentOrNull
private fun JsonObject.list(name: String): List<JsonObject> = (this[name] as? JsonArray)?.filterIsInstance<JsonObject>().orEmpty()
private fun parse(json: String) = Json.parseToJsonElement(json) as JsonObject

/** A gravação com mais fontes, entre os resultados quase idênticos ao arquivo. */
fun parseLookup(json: String): TrackName? = parse(json).list("results")
    .filter { (it.text("score")?.toDoubleOrNull() ?: 0.0) >= MINIMUM_SCORE }
    .sortedByDescending { it.text("score")?.toDoubleOrNull() }
    .firstNotNullOfOrNull { result ->
        result.list("recordings")
            .filter { it.text("title") != null && it.list("artists").isNotEmpty() }
            .maxByOrNull { it.text("sources")?.toIntOrNull() ?: 0 }
    }
    ?.let { recording ->
        val artist = recording.list("artists").mapNotNull { it.text("name") }.joinToString(", ")
        if (artist.isEmpty()) null else TrackName(artist, recording.text("title").orEmpty())
    }

/** Calcula a impressão sonora com o fpcalc, no computador, e envia só ela ao AcoustID. */
class AcoustIdIdentifier(private val fpcalc: File) : MusicIdentifier {
    private var lastRequest = 0L

    override fun identify(path: String, appKey: String, userKey: String): TrackName? {
        if (!fpcalc.isFile) throw MetadataException("O componente de identificação (fpcalc) não está instalado.")
        val (duration, fingerprint) = fingerprint(path) ?: return null
        val body = "format=json&meta=recordings+sources&duration=$duration&fingerprint=" +
            URLEncoder.encode(fingerprint, "UTF-8")

        // O serviço pede no máximo três consultas por segundo.
        val wait = lastRequest + 400 - System.currentTimeMillis()
        if (wait > 0) Thread.sleep(wait)
        lastRequest = System.currentTimeMillis()

        try {
            val connection = openConnection(LOOKUP)
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            connection.setRequestProperty("Acoustid-App-Key", appKey)
            connection.setRequestProperty("Acoustid-User-Key", userKey)
            connection.outputStream.use { it.write(body.toByteArray()) }
            val status = connection.responseCode
            if (status == 200) return parseLookup(connection.inputStream.use { it.readBytes() }.toString(Charsets.UTF_8))
            if (status == 429) throw MetadataException("O AcoustID pediu uma pausa. A busca continua na próxima abertura.")
            val code = runCatching {
                val error = connection.errorStream.use { it.readBytes() }.toString(Charsets.UTF_8)
                (parse(error)["error"] as? JsonObject)?.text("code")?.toIntOrNull()
            }.getOrNull()
            if (code == INVALID_FINGERPRINT) return null
            throw MetadataException("O AcoustID recusou a consulta (erro ${code ?: status}). Confira as duas chaves.")
        } catch (error: IOException) {
            throw MetadataException("Sem conexão com o AcoustID.")
        }
    }

    /** Duração em segundos e impressão sonora; `null` quando o arquivo não pode ser analisado. */
    private fun fingerprint(path: String): Pair<Int, String>? {
        val output = File.createTempFile("aurora-fp", ".json")
        try {
            val process = ProcessBuilder(fpcalc.absolutePath, "-json", path)
                .redirectOutput(output)
                .redirectError(ProcessBuilder.Redirect.DISCARD)
                .start()
            if (!process.waitFor(60, TimeUnit.SECONDS)) {
                process.destroyForcibly()
                return null
            }
            if (process.exitValue() != 0) return null
            val json = runCatching { parse(output.readText()) }.getOrNull() ?: return null
            val duration = json.text("duration")?.toDoubleOrNull()?.toInt() ?: return null
            return duration to (json.text("fingerprint") ?: return null)
        } finally {
            output.delete()
        }
    }
}
