package com.aurora.player.navigation

import com.aurora.player.design.icons.AuroraIcons

enum class Destination(
    val title: String,
    val icon: String,
    val emptyTitle: String,
    val emptyMessage: String,
) {
    Home("Início", AuroraIcons.HOME, "", ""),
    Library("Biblioteca", AuroraIcons.LIBRARY, "Sua biblioteca está vazia", "Adicione uma pasta com músicas ou vídeos."),
    Music("Músicas", AuroraIcons.MUSIC, "Nenhuma música", "Adicione uma pasta na página Biblioteca."),
    Videos("Vídeos", AuroraIcons.VIDEO, "Nenhum vídeo", "Adicione uma pasta na página Biblioteca."),
    Streaming("Streaming", AuroraIcons.STREAMING, "Nenhum vídeo", "Adicione uma pasta com filmes, séries ou animes."),
    Albums("Álbuns", AuroraIcons.ALBUM, "Nenhum álbum", "Os álbuns serão organizados a partir das suas músicas."),
    Artists("Artistas", AuroraIcons.ARTIST, "Nenhum artista", "Os artistas serão organizados a partir das suas músicas."),
    Playlists("Playlists", AuroraIcons.PLAYLIST, "Nenhuma playlist", "Crie uma playlist para organizar músicas e vídeos."),
    Favorites("Favoritos", AuroraIcons.FAVORITE, "Nenhum favorito", "Use o coração nas listas ou no player."),
    History("Histórico", AuroraIcons.HISTORY, "Histórico vazio", "O que você ouvir ou assistir da biblioteca aparece aqui."),
    Settings("Configurações", AuroraIcons.SETTINGS, "", ""),
}
