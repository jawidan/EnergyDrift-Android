package com.energydrift.android

import android.content.Context

/** Persists the mock-server base URL across sessions. */
class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var baseUrl: String
        get() = prefs.getString(KEY_BASE_URL, DEFAULT_BASE_URL) ?: DEFAULT_BASE_URL
        set(value) = prefs.edit().putString(KEY_BASE_URL, value).apply()

    companion object {
        const val DEFAULT_BASE_URL = "http://192.168.1.100:5000"
        private const val PREFS_NAME = "energydrift_settings"
        private const val KEY_BASE_URL = "base_url"
    }
}
