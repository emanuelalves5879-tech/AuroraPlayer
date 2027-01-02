package com.aurora.player.domain.repository

import com.aurora.player.domain.streaming.ContentType
import com.aurora.player.domain.streaming.EpisodeInfo
import com.aurora.player.domain.streaming.SearchResult
import com.aurora.player.domain.streaming.WorkInfo

interface MetadataRepository {
    fun works(): Map<String, WorkInfo>
    fun episodes(): List<EpisodeInfo>
    /** Substitui a obra e todos os seus episódios. */
    fun saveWork(work: WorkInfo, episodes: List<EpisodeInfo>)
    /** Capas escolhidas pelo usuário, por obra. Têm prioridade sobre as automáticas. */
    fun covers(): Map<String, String>
    fun setCustomCover(key: String, path: String?)
}

/** Fonte de metadados. Falhas de rede ou de autenticação são lançadas como [MetadataException]. */
interface MetadataProvider {
    fun search(type: ContentType, name: String, year: Int?): List<SearchResult>
    /** Detalhes e imagens já salvas no computador. */
    fun fetch(
        type: ContentType,
        externalId: Int,
        key: String,
        seasons: Set<Int>,
        absolute: Set<Int> = emptySet(),
    ): Pair<WorkInfo, List<EpisodeInfo>>
    /** Identificador da série no TheTVDB, usado por outros serviços de imagens. */
    fun tvdbId(externalId: Int): Int?
}

/** Fonte de pôsteres alternativos. [id] é o do TMDb para filmes e o do TheTVDB para séries. */
interface ArtworkProvider {
    /** Arquivos já salvos no computador. */
    fun posters(type: ContentType, id: Int): List<String>
}

class MetadataException(message: String, val invalidKey: Boolean = false) : Exception(message)
