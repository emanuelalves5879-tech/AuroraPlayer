package com.aurora.player.filesystem

import java.io.File
import java.io.RandomAccessFile
import java.nio.ByteBuffer

private const val LIMIT = 16 * 1024 * 1024

/** Lê a capa embutida em MP3 (ID3v2.3/2.4), FLAC e M4A; senão, procura uma imagem na pasta. */
object CoverExtractor {
    fun extract(file: File): ByteArray? = runCatching { embedded(file) }.getOrNull() ?: folderImage(file)

    private fun embedded(file: File): ByteArray? = RandomAccessFile(file, "r").use { input ->
        when (file.extension.lowercase()) {
            "mp3", "aac" -> id3(input)
            "flac" -> flac(input)
            "m4a" -> mp4(input)
            else -> null
        }
    }

    private fun folderImage(file: File): ByteArray? {
        val images = file.parentFile?.listFiles { it ->
            it.isFile && it.nameWithoutExtension.lowercase() in setOf("cover", "folder", "front") &&
                it.extension.lowercase() in setOf("jpg", "jpeg", "png")
        }
        return images?.firstOrNull { it.length() <= LIMIT }?.readBytes()
    }

    private fun RandomAccessFile.bytes(count: Int): ByteArray {
        require(count in 0..LIMIT)
        return ByteArray(count).also { readFully(it) }
    }

    private fun syncSafe(value: Int): Int =
        (value and 0x7F) or (value and 0x7F00 shr 1) or (value and 0x7F0000 shr 2) or (value and 0x7F000000 shr 3)

    private fun id3(input: RandomAccessFile): ByteArray? {
        if (String(input.bytes(3), Charsets.ISO_8859_1) != "ID3") return null
        val version = input.read()
        input.read()
        val flags = input.read()
        if (version !in 3..4 || flags and 0x80 != 0) return null
        val tag = ByteBuffer.wrap(input.bytes(syncSafe(input.readInt())))
        if (flags and 0x40 != 0) {
            val size = tag.getInt()
            tag.position(if (version == 4) syncSafe(size) else size + 4)
        }
        while (tag.remaining() >= 10) {
            val id = String(ByteArray(4).also { tag.get(it) }, Charsets.ISO_8859_1)
            val raw = tag.getInt()
            val size = if (version == 4) syncSafe(raw) else raw
            tag.getShort()
            if (size <= 0 || size > tag.remaining()) return null
            val body = ByteArray(size).also { tag.get(it) }
            if (id == "APIC") return picture(body)
        }
        return null
    }

    /** Corpo do quadro APIC: codificação, tipo MIME, tipo da imagem, descrição e dados. */
    private fun picture(body: ByteArray): ByteArray? {
        val wide = body[0].toInt() == 1 || body[0].toInt() == 2
        var position = 1
        while (body[position].toInt() != 0) position++
        position += 2
        if (wide) {
            while (body[position].toInt() != 0 || body[position + 1].toInt() != 0) position += 2
            position += 2
        } else {
            while (body[position].toInt() != 0) position++
            position++
        }
        return body.copyOfRange(position, body.size)
    }

    private fun flac(input: RandomAccessFile): ByteArray? {
        if (String(input.bytes(4), Charsets.ISO_8859_1) != "fLaC") return null
        do {
            val header = input.readInt()
            val length = header and 0xFFFFFF
            if (header ushr 24 and 0x7F == 6) {
                val block = ByteBuffer.wrap(input.bytes(length))
                block.getInt()
                repeat(2) {
                    val skip = block.getInt()
                    block.position(block.position() + skip)
                }
                block.position(block.position() + 16)
                return ByteArray(block.getInt()).also { block.get(it) }
            }
            input.seek(input.filePointer + length)
        } while (header >= 0) // o bit mais alto marca o último bloco
        return null
    }

    private fun mp4(input: RandomAccessFile): ByteArray? {
        var range = 0L to input.length()
        for (name in listOf("moov", "udta", "meta", "ilst", "covr", "data")) {
            range = child(input, range, name) ?: return null
            if (name == "meta") range = range.first + 4 to range.second
        }
        input.seek(range.first + 8)
        return input.bytes((range.second - range.first - 8).toInt())
    }

    private fun child(input: RandomAccessFile, range: Pair<Long, Long>, name: String): Pair<Long, Long>? {
        var position = range.first
        while (position + 8 <= range.second) {
            input.seek(position)
            var size = input.readInt().toLong() and 0xFFFFFFFFL
            val type = String(input.bytes(4), Charsets.ISO_8859_1)
            var header = 8L
            if (size == 1L) {
                size = input.readLong()
                header = 16L
            } else if (size == 0L) {
                size = range.second - position
            }
            if (size < header || position + size > range.second) return null
            if (type == name) return position + header to position + size
            position += size
        }
        return null
    }
}
