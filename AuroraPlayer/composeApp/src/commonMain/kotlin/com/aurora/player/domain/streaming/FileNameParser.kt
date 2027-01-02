package com.aurora.player.domain.streaming

private val RESOLUTION = Regex("""(?i)(?<![a-z0-9])(2160p|1440p|1080p|720p|480p|4k)(?![a-z0-9])""")
/** Dimensões como 1920x1080 não são ano nem episódio. */
private val DIMENSIONS = Regex("""(?<!\d)\d{3,4}x\d{3,4}(?!\d)""")
private val BRACKETS = Regex("""\[[^\]]*]|\{[^}]*}""")
private val SEASON_EPISODE = Regex("""(?i)s(\d{1,2})[ -]?e(\d{1,4})(?!\d)""")
private val CROSS = Regex("""(?<![0-9A-Za-z])(\d{1,2})x(\d{2,3})(?!\d)""")
private val SPECIAL = Regex("""(?i)(?<![a-z])(ova|oad|special|especial)(?![a-z])(?: ?(\d{1,3}))?(?=$| - )""")
private val NAMED_EPISODE = Regex("""(?i)(?<![a-z])(?:epis[oó]dio|episode|ep)\.? ?(\d{1,4})(?!\d)""")
private val DASH_EPISODE = Regex("""^(.+?) - (\d{1,4})(?:v\d)?(?: .*)?$""")
private val SEASON_FOLDER = Regex("""(?i)^(?:season|temporada|s)[ ._-]?(\d{1,2})$""")
private val LEADING_NUMBER = Regex("""^(\d{1,3})(?!\d)""")
private val YEAR = Regex("""(?<!\d)(19|20)\d{2}(?!\d)""")

/** Interpreta o nome do arquivo e, quando necessário, o das pastas acima dele. */
fun identify(path: String): MediaIdentity {
    val parts = path.split('\\', '/').filter { it.isNotEmpty() }
    val file = parts.last().substringBeforeLast('.')
    val parent = parts.getOrNull(parts.size - 2).orEmpty()
    val folderSeason = SEASON_FOLDER.find(parent)?.groupValues?.get(1)?.toInt()
    val seriesFolder = tidy(parts.getOrNull(parts.size - 3).orEmpty())

    val resolution = RESOLUTION.find(file)?.value?.lowercase()
    val text = file.replace(BRACKETS, " ").replace(RESOLUTION, " ")
        .replace(DIMENSIONS, " ").replace(Regex("[._]+"), " ")
        .replace('(', ' ').replace(')', ' ').replace(Regex("\\s+"), " ").trim()

    fun episode(before: String, season: Int?, number: Int, uncertain: Boolean = false): MediaIdentity {
        var name = tidy(before)
        val year = YEAR.findAll(name).lastOrNull()?.takeIf { it.range.first > 0 }
        if (year != null) name = tidy(name.removeRange(year.range))
        if (name.isEmpty()) name = if (folderSeason != null) seriesFolder else tidy(parent)
        return MediaIdentity(
            ContentType.Series, name.ifEmpty { text }, season, number,
            year?.value?.toInt(), resolution, uncertain || name.isEmpty(),
        )
    }

    SEASON_EPISODE.find(text)?.let {
        return episode(text.substring(0, it.range.first), it.groupValues[1].toInt(), it.groupValues[2].toInt())
    }
    CROSS.find(text)?.let {
        return episode(text.substring(0, it.range.first), it.groupValues[1].toInt(), it.groupValues[2].toInt())
    }
    SPECIAL.find(text)?.let {
        return episode(text.substring(0, it.range.first), 0, it.groupValues[2].toIntOrNull() ?: 1, uncertain = true)
    }
    NAMED_EPISODE.find(text)?.let {
        return episode(text.substring(0, it.range.first), folderSeason, it.groupValues[1].toInt(), uncertain = true)
    }
    DASH_EPISODE.find(text)?.let {
        val number = it.groupValues[2].toInt()
        if (number !in 1900..2099) return episode(it.groupValues[1], folderSeason, number, uncertain = true)
    }
    if (folderSeason != null && seriesFolder.isNotEmpty()) {
        LEADING_NUMBER.find(text)?.let {
            return MediaIdentity(
                ContentType.Series, seriesFolder, folderSeason, it.value.toInt(),
                resolution = resolution, uncertain = true,
            )
        }
    }
    // O último ano do nome é o de lançamento; no começo, ele faz parte do título.
    YEAR.findAll(text).lastOrNull()?.takeIf { it.range.first > 0 }?.let {
        return MediaIdentity(
            ContentType.Movie, tidy(text.substring(0, it.range.first)),
            year = it.value.toInt(), resolution = resolution,
        )
    }
    return MediaIdentity(ContentType.Other, tidy(text).ifEmpty { file }, resolution = resolution)
}

private fun tidy(name: String): String =
    name.replace(BRACKETS, " ").replace(Regex("[._]+"), " ").replace(Regex("\\s+"), " ").trim(' ', '-')
