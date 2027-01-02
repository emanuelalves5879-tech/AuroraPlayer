package com.aurora.player.domain.repository

interface PreferencesRepository {
    fun preference(key: String): String?
    fun setPreference(key: String, value: String)
}
