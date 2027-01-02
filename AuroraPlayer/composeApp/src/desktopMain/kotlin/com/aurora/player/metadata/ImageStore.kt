package com.aurora.player.metadata

import com.aurora.player.AppInfo
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

internal fun openConnection(address: String) = (URL(address).openConnection() as HttpURLConnection).apply {
    connectTimeout = 10_000
    readTimeout = 20_000
    // O MusicBrainz exige que o aplicativo se identifique, com um contato.
    setRequestProperty("User-Agent", "${AppInfo.NAME}/${AppInfo.VERSION} ( ${AppInfo.REPOSITORY_URL} )")
}

/** Imagens já baixadas não são pedidas de novo; uma imagem ausente não impede o restante. */
internal fun downloadImage(address: String, target: File): String? {
    if (target.isFile) return target.absolutePath
    return runCatching {
        val bytes = openConnection(address).inputStream.use { it.readBytes() }
        target.parentFile.mkdirs()
        target.writeBytes(bytes)
        target.absolutePath
    }.getOrNull()
}

/** Copia uma imagem escolhida pelo usuário, para a capa não depender do arquivo original. */
fun importImage(source: File, folder: File): String? = runCatching {
    val target = File(folder, "custom-${System.currentTimeMillis()}.${source.extension.lowercase()}")
    source.copyTo(target)
    target.absolutePath
}.getOrNull()
