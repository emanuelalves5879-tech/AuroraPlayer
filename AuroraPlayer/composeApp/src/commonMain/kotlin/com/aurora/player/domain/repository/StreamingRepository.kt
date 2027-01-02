package com.aurora.player.domain.repository

import com.aurora.player.domain.streaming.MediaIdentity

/** Correções manuais. A identificação automática nunca grava aqui. */
interface StreamingRepository {
    fun corrections(): Map<String, MediaIdentity>
    fun saveCorrection(path: String, identity: MediaIdentity)
    fun removeCorrection(path: String)
}
