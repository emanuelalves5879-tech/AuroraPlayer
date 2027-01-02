package com.aurora.player.database

import com.aurora.player.domain.model.FileStamp
import com.aurora.player.domain.model.MediaItem
import com.aurora.player.domain.model.MediaKind
import com.aurora.player.domain.model.Playlist
import com.aurora.player.domain.model.isInside
import com.aurora.player.domain.repository.LibraryRepository
import com.aurora.player.domain.repository.PreferencesRepository
import com.aurora.player.domain.repository.MetadataRepository
import com.aurora.player.domain.repository.MusicArtRepository
import com.aurora.player.domain.streaming.EpisodeInfo
import com.aurora.player.domain.streaming.WorkInfo
import com.aurora.player.domain.repository.StreamingRepository
import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.MediaIdentity
import java.io.File
import java.sql.Connection
import java.sql.DriverManager
import java.sql.ResultSet

/** [file] `null` cria um banco apenas em memória. */
class SqliteLibraryRepository(file: File?) : LibraryRepository, PreferencesRepository, StreamingRepository, MetadataRepository,
    MusicArtRepository {
    private val connection: Connection

    init {
        Class.forName("org.sqlite.JDBC")
        file?.parentFile?.mkdirs()
        connection = DriverManager.getConnection("jdbc:sqlite:${file?.absolutePath ?: ":memory:"}")
        update("CREATE TABLE IF NOT EXISTS folders (path TEXT PRIMARY KEY)")
        update(
            """CREATE TABLE IF NOT EXISTS media (
                path TEXT PRIMARY KEY, kind TEXT NOT NULL, title TEXT NOT NULL,
                artist TEXT, album_artist TEXT, album TEXT, track INTEGER NOT NULL,
                duration_ms INTEGER NOT NULL, cover TEXT, size INTEGER NOT NULL,
                modified INTEGER NOT NULL, added_at INTEGER NOT NULL, hidden INTEGER NOT NULL DEFAULT 0
            )""",
        )
        // Gravações feitas durante o uso (histórico, posição) ficam bem mais rápidas com o diário WAL.
        update("PRAGMA journal_mode = WAL")
        update("PRAGMA synchronous = NORMAL")
        val version = query("PRAGMA user_version") { it.getInt(1) }.first()
        // Versão 2: favoritos. Bancos criados na versão anterior são atualizados sem perder dados.
        if (version < 2) {
            update("ALTER TABLE media ADD COLUMN favorite INTEGER NOT NULL DEFAULT 0")
            update("PRAGMA user_version = 2")
        }
        // Versão 3: histórico.
        if (version < 3) {
            update("ALTER TABLE media ADD COLUMN last_played INTEGER NOT NULL DEFAULT 0")
            update("PRAGMA user_version = 3")
        }
        // Versão 4: playlists.
        if (version < 4) {
            update("CREATE TABLE IF NOT EXISTS playlists (id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT NOT NULL)")
            update(
                """CREATE TABLE IF NOT EXISTS playlist_items (
                    playlist_id INTEGER NOT NULL, position INTEGER NOT NULL, path TEXT NOT NULL,
                    PRIMARY KEY (playlist_id, path)
                )""",
            )
            update("PRAGMA user_version = 4")
        }
        // Versão 5: preferências.
        if (version < 5) {
            update("CREATE TABLE IF NOT EXISTS preferences (key TEXT PRIMARY KEY, value TEXT NOT NULL)")
            update("PRAGMA user_version = 5")
        }
        // Versão 6: ponto de parada de cada mídia.
        if (version < 6) {
            update("ALTER TABLE media ADD COLUMN position_ms INTEGER NOT NULL DEFAULT 0")
            update("PRAGMA user_version = 6")
        }
        // Versão 7: correções da página Streaming.
        if (version < 7) {
            update(
                """CREATE TABLE IF NOT EXISTS corrections (
                    path TEXT PRIMARY KEY, type TEXT NOT NULL, name TEXT NOT NULL,
                    season INTEGER, episode INTEGER, year INTEGER
                )""",
            )
            update("PRAGMA user_version = 7")
        }
        // Versão 8: metadados online.
        if (version < 8) {
            update(
                """CREATE TABLE IF NOT EXISTS works (
                    key TEXT PRIMARY KEY, external_id INTEGER, title TEXT NOT NULL, original_title TEXT NOT NULL,
                    year INTEGER, overview TEXT NOT NULL, genres TEXT NOT NULL, rating REAL, certification TEXT,
                    imdb_id TEXT, poster TEXT, season_count INTEGER NOT NULL, manual INTEGER NOT NULL,
                    fetched_at INTEGER NOT NULL
                )""",
            )
            update(
                """CREATE TABLE IF NOT EXISTS episodes (
                    work_key TEXT NOT NULL, season INTEGER NOT NULL, episode INTEGER NOT NULL,
                    name TEXT NOT NULL, overview TEXT NOT NULL, still TEXT,
                    PRIMARY KEY (work_key, season, episode)
                )""",
            )
            update("PRAGMA user_version = 8")
        }
        // Versão 9: capas escolhidas pelo usuário.
        if (version < 9) {
            update("CREATE TABLE IF NOT EXISTS custom_covers (key TEXT PRIMARY KEY, path TEXT NOT NULL)")
            update("PRAGMA user_version = 9")
        }
        // Versão 10: resultados das buscas de imagens de músicas.
        if (version < 10) {
            update("CREATE TABLE IF NOT EXISTS music_art (key TEXT PRIMARY KEY, path TEXT)")
            update("PRAGMA user_version = 10")
        }
    }

    @Synchronized
    override fun folders(): List<String> = query("SELECT path FROM folders ORDER BY path") { it.getString(1) }

    @Synchronized
    override fun addFolder(path: String) = update("INSERT OR IGNORE INTO folders VALUES (?)", path)

    @Synchronized
    override fun removeFolder(path: String) {
        update("DELETE FROM folders WHERE path = ?", path)
        val remaining = folders()
        stamps()
            .filter { file -> isInside(file.path, path) && remaining.none { isInside(file.path, it) } }
            .forEach { delete(it.path) }
    }

    @Synchronized
    override fun items(): List<MediaItem> = query("SELECT * FROM media WHERE hidden = 0") {
        MediaItem(
            path = it.getString("path"),
            kind = MediaKind.valueOf(it.getString("kind")),
            title = it.getString("title"),
            artist = it.getString("artist"),
            albumArtist = it.getString("album_artist"),
            album = it.getString("album"),
            track = it.getInt("track"),
            durationMs = it.getLong("duration_ms"),
            cover = it.getString("cover"),
            size = it.getLong("size"),
            modified = it.getLong("modified"),
            addedAt = it.getLong("added_at"),
            favorite = it.getInt("favorite") == 1,
            lastPlayed = it.getLong("last_played"),
            positionMs = it.getLong("position_ms"),
        )
    }

    @Synchronized
    override fun stamps(): List<FileStamp> = query("SELECT path, size, modified FROM media") {
        FileStamp(it.getString(1), it.getLong(2), it.getLong(3))
    }

    // Em uma atualização, "added_at" e "hidden" são preservados.
    @Synchronized
    override fun save(item: MediaItem) = update(
        """INSERT INTO media (path, kind, title, artist, album_artist, album, track, duration_ms, cover, size, modified, added_at)
           VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
           ON CONFLICT(path) DO UPDATE SET kind = excluded.kind, title = excluded.title, artist = excluded.artist,
           album_artist = excluded.album_artist, album = excluded.album, track = excluded.track,
           duration_ms = excluded.duration_ms, cover = excluded.cover, size = excluded.size, modified = excluded.modified""",
        item.path, item.kind.name, item.title, item.artist, item.albumArtist, item.album, item.track,
        item.durationMs, item.cover, item.size, item.modified, item.addedAt,
    )

    @Synchronized
    override fun delete(path: String) = update("DELETE FROM media WHERE path = ?", path)

    @Synchronized
    override fun hide(path: String) = update("UPDATE media SET hidden = 1 WHERE path = ?", path)

    @Synchronized
    override fun setCover(path: String, cover: String) = update("UPDATE media SET cover = ? WHERE path = ?", cover, path)

    @Synchronized
    override fun setPosition(path: String, positionMs: Long) =
        update("UPDATE media SET position_ms = ? WHERE path = ?", positionMs, path)

    // Favoritos, histórico, posições e itens ocultos não são alterados.
    @Synchronized
    override fun resetCache() = update("UPDATE media SET cover = NULL, modified = 0")

    @Synchronized
    override fun setFavorite(path: String, favorite: Boolean) =
        update("UPDATE media SET favorite = ? WHERE path = ?", if (favorite) 1 else 0, path)

    @Synchronized
    override fun markPlayed(path: String) =
        update("UPDATE media SET last_played = ? WHERE path = ?", System.currentTimeMillis(), path)

    @Synchronized
    override fun playlists(): List<Playlist> {
        val paths = query("SELECT playlist_id, path FROM playlist_items ORDER BY position") {
            it.getLong(1) to it.getString(2)
        }.groupBy({ it.first }, { it.second })
        return query("SELECT id, name FROM playlists ORDER BY name COLLATE NOCASE") {
            val id = it.getLong(1)
            Playlist(id, it.getString(2), paths[id].orEmpty())
        }
    }

    @Synchronized
    override fun createPlaylist(name: String): Long {
        update("INSERT INTO playlists (name) VALUES (?)", name)
        return query("SELECT last_insert_rowid()") { it.getLong(1) }.firstOrNull() ?: -1
    }

    @Synchronized
    override fun renamePlaylist(id: Long, name: String) = update("UPDATE playlists SET name = ? WHERE id = ?", name, id)

    @Synchronized
    override fun deletePlaylist(id: Long) {
        update("DELETE FROM playlist_items WHERE playlist_id = ?", id)
        update("DELETE FROM playlists WHERE id = ?", id)
    }

    @Synchronized
    override fun setPlaylistPaths(id: Long, paths: List<String>) {
        transaction {
            update("DELETE FROM playlist_items WHERE playlist_id = ?", id)
            paths.distinct().forEachIndexed { position, path ->
                update("INSERT INTO playlist_items VALUES (?, ?, ?)", id, position, path)
            }
        }
    }

    // As chaves são constantes do próprio aplicativo, por isso a filtragem é feita aqui.
    @Synchronized
    override fun preference(key: String): String? =
        query("SELECT key, value FROM preferences") { it.getString(1) to it.getString(2) }.toMap()[key]

    @Synchronized
    override fun setPreference(key: String, value: String) =
        update("INSERT OR REPLACE INTO preferences VALUES (?, ?)", key, value)

    @Synchronized
    override fun corrections(): Map<String, MediaIdentity> =
        query("SELECT path, type, name, season, episode, year FROM corrections") {
            it.getString(1) to MediaIdentity(
                type = ContentType.valueOf(it.getString(2)),
                name = it.getString(3),
                season = (it.getObject(4) as Number?)?.toInt(),
                episode = (it.getObject(5) as Number?)?.toInt(),
                year = (it.getObject(6) as Number?)?.toInt(),
                manual = true,
            )
        }.toMap()

    @Synchronized
    override fun saveCorrection(path: String, identity: MediaIdentity) = update(
        "INSERT OR REPLACE INTO corrections VALUES (?, ?, ?, ?, ?, ?)",
        path, identity.type.name, identity.name, identity.season, identity.episode, identity.year,
    )

    @Synchronized
    override fun removeCorrection(path: String) = update("DELETE FROM corrections WHERE path = ?", path)

    @Synchronized
    override fun works(): Map<String, WorkInfo> = query("SELECT * FROM works") {
        WorkInfo(
            key = it.getString("key"),
            externalId = (it.getObject("external_id") as Number?)?.toInt(),
            title = it.getString("title"),
            originalTitle = it.getString("original_title"),
            year = (it.getObject("year") as Number?)?.toInt(),
            overview = it.getString("overview"),
            genres = it.getString("genres").split('|').filter { genre -> genre.isNotEmpty() },
            rating = (it.getObject("rating") as Number?)?.toDouble(),
            certification = it.getString("certification"),
            imdbId = it.getString("imdb_id"),
            poster = it.getString("poster"),
            seasonCount = it.getInt("season_count"),
            manual = it.getInt("manual") == 1,
            fetchedAt = it.getLong("fetched_at"),
        )
    }.associateBy { it.key }

    @Synchronized
    override fun episodes(): List<EpisodeInfo> = query("SELECT * FROM episodes") {
        EpisodeInfo(
            workKey = it.getString("work_key"),
            season = it.getInt("season"),
            episode = it.getInt("episode"),
            name = it.getString("name"),
            overview = it.getString("overview"),
            still = it.getString("still"),
        )
    }

    @Synchronized
    override fun saveWork(work: WorkInfo, episodes: List<EpisodeInfo>) = transaction {
        update(
            "INSERT OR REPLACE INTO works VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
            work.key, work.externalId, work.title, work.originalTitle, work.year, work.overview,
            work.genres.joinToString("|"), work.rating, work.certification, work.imdbId, work.poster,
            work.seasonCount, if (work.manual) 1 else 0, work.fetchedAt,
        )
        update("DELETE FROM episodes WHERE work_key = ?", work.key)
        episodes.forEach {
            update(
                "INSERT OR REPLACE INTO episodes VALUES (?, ?, ?, ?, ?, ?)",
                it.workKey, it.season, it.episode, it.name, it.overview, it.still,
            )
        }
    }

    @Synchronized
    override fun covers(): Map<String, String> =
        query("SELECT key, path FROM custom_covers") { it.getString(1) to it.getString(2) }.toMap()

    @Synchronized
    override fun setCustomCover(key: String, path: String?) =
        if (path == null) update("DELETE FROM custom_covers WHERE key = ?", key)
        else update("INSERT OR REPLACE INTO custom_covers VALUES (?, ?)", key, path)

    @Synchronized
    override fun setNames(path: String, artist: String, title: String) =
        update("UPDATE media SET artist = ?, title = ? WHERE path = ?", artist, title, path)

    @Synchronized
    override fun musicArt(): Map<String, String?> =
        query("SELECT key, path FROM music_art") { it.getString(1) to it.getString(2) as String? }.toMap()

    @Synchronized
    override fun saveMusicArt(key: String, path: String?) = update("INSERT OR REPLACE INTO music_art VALUES (?, ?)", key, path)

    @Synchronized
    override fun close() = connection.close()

    private fun transaction(block: () -> Unit) {
        if (connection.isClosed) return
        connection.autoCommit = false
        try {
            block()
            connection.commit()
        } catch (error: Exception) {
            connection.rollback()
            throw error
        } finally {
            connection.autoCommit = true
        }
    }

    private fun update(sql: String, vararg values: Any?) {
        if (connection.isClosed) return
        connection.prepareStatement(sql).use { statement ->
            values.forEachIndexed { index, value -> statement.setObject(index + 1, value) }
            statement.execute()
        }
    }

    private fun <T> query(sql: String, map: (ResultSet) -> T): List<T> {
        if (connection.isClosed) return emptyList()
        return connection.createStatement().use { statement ->
            statement.executeQuery(sql).use { rows ->
                buildList { while (rows.next()) add(map(rows)) }
            }
        }
    }
}
