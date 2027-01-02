package com.aurora.player.domain.music

private val NOISE = Regex(
    """(?i)\s*[\[(][^\])]*(official|oficial|video|vídeo|clipe|lyric|letra|audio|áudio|hd|4k|kbps)[^\])]*[\])]""",
)
private val TRACK_NUMBER = Regex("""^\s*\d{1,3}\s*[._-]\s*""")

data class TrackName(val artist: String?, val title: String)

/** Lê "Artista - Música" do nome de um arquivo sem tags. Sem o separador, o artista fica desconhecido. */
fun parseTrackName(fileName: String): TrackName {
    val clean = fileName.replace(NOISE, "").replace('_', ' ').replace(TRACK_NUMBER, "")
        .replace(Regex("\\s+"), " ").trim()
    val parts = clean.split(" - ", limit = 2).map { it.trim() }
    return if (parts.size == 2 && parts[0].any { it.isLetter() } && parts[1].isNotEmpty()) {
        TrackName(parts[0], parts[1])
    } else {
        TrackName(null, clean.ifEmpty { fileName })
    }
}
