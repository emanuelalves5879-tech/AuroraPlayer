package com.aurora.player.filesystem

import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.File
import java.nio.file.Files
import java.security.MessageDigest
import javax.imageio.ImageIO

/** Guarda uma cópia reduzida de cada capa; capas iguais ocupam um único arquivo. */
class CoverStore(private val folder: File) {
    /** [produce] grava o quadro em uma pasta temporária; o resultado é guardado junto das capas. */
    fun thumbnail(media: File, produce: (File) -> File?): String? = runCatching {
        val target = File(folder, "video-${sha1("${media.absolutePath}|${media.lastModified()}".toByteArray())}.jpg")
        if (!target.isFile) {
            val temporary = Files.createTempDirectory("aurora-quadro").toFile()
            try {
                val frame = produce(temporary) ?: return@runCatching null
                folder.mkdirs()
                frame.copyTo(target, overwrite = true)
            } finally {
                temporary.deleteRecursively()
            }
        }
        target.absolutePath
    }.getOrNull()

    private fun sha1(bytes: ByteArray) =
        MessageDigest.getInstance("SHA-1").digest(bytes).joinToString("") { "%02x".format(it) }

    fun save(media: File): String? = runCatching {
        val bytes = CoverExtractor.extract(media) ?: return@runCatching null
        val name = sha1(bytes)
        val target = File(folder, "$name.jpg")
        if (!target.isFile) {
            val source = ImageIO.read(ByteArrayInputStream(bytes)) ?: return@runCatching null
            val scale = minOf(1.0, 400.0 / maxOf(source.width, source.height))
            val width = (source.width * scale).toInt().coerceAtLeast(1)
            val height = (source.height * scale).toInt().coerceAtLeast(1)
            val small = BufferedImage(width, height, BufferedImage.TYPE_INT_RGB)
            val graphics = small.createGraphics()
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
            graphics.drawImage(source, 0, 0, width, height, null)
            graphics.dispose()
            folder.mkdirs()
            ImageIO.write(small, "jpg", target)
        }
        target.absolutePath
    }.getOrNull()
}
