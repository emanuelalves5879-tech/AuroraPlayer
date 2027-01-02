package com.aurora.player.filesystem

import com.aurora.player.domain.model.FileStamp
import com.aurora.player.domain.model.MediaFormats
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.repository.MediaScanner
import com.aurora.player.media.MpvEngine
import java.io.File
import java.io.IOException
import java.nio.file.FileVisitResult
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.SimpleFileVisitor
import java.nio.file.attribute.BasicFileAttributes

/** [probe] é uma instância da libmpv separada da que reproduz. */
class FileScanner(
    private val probe: () -> MpvEngine?,
    private val covers: CoverStore,
    private val thumbnails: () -> MpvEngine? = { null },
) : MediaScanner {
    override fun thumbnail(path: String): String? = covers.thumbnail(File(path)) { folder ->
        thumbnails()?.thumbnail(path, folder)
    }

    override fun list(folder: String): List<FileStamp>? {
        val root = File(folder)
        if (!root.isDirectory || root.list() == null) return null
        val found = mutableListOf<FileStamp>()
        Files.walkFileTree(
            root.toPath(),
            object : SimpleFileVisitor<Path>() {
                override fun visitFile(file: Path, attributes: BasicFileAttributes): FileVisitResult {
                    val path = file.toString()
                    if (attributes.isRegularFile && MediaFormats.kindOf(path) != null) {
                        found += FileStamp(path, attributes.size(), attributes.lastModifiedTime().toMillis())
                    }
                    return FileVisitResult.CONTINUE
                }

                // Sem permissão: ignora e continua nas demais pastas.
                override fun visitFileFailed(file: Path, error: IOException) = FileVisitResult.CONTINUE

                override fun postVisitDirectory(directory: Path, error: IOException?) = FileVisitResult.CONTINUE
            },
        )
        return found
    }

    override fun read(file: FileStamp): MediaItem? {
        val kind = MediaFormats.kindOf(file.path) ?: return null
        val info = probe()?.probe(file.path) ?: return null
        val source = File(file.path)
        return MediaItem(
            path = file.path,
            kind = kind,
            title = info.title?.takeIf { it.isNotBlank() } ?: source.nameWithoutExtension,
            artist = info.artist?.takeIf { it.isNotBlank() },
            albumArtist = info.albumArtist?.takeIf { it.isNotBlank() },
            album = info.album?.takeIf { it.isNotBlank() },
            track = info.track,
            durationMs = info.durationMs,
            cover = if (kind == MediaKind.Audio) covers.save(source) else null,
            size = file.size,
            modified = file.modified,
            addedAt = System.currentTimeMillis(),
        )
    }
}
