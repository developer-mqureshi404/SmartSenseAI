package com.example.smartsenseai.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.smartsenseai.domain.model.GeminiModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences>
    by preferencesDataStore(name = "settings")

@Singleton
class ThemePreferenceRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        private val KEY_DARK_MODE     = booleanPreferencesKey("dark_mode")
        private val KEY_NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
        private val KEY_GEMINI_MODEL  = stringPreferencesKey("gemini_model")
    }

    // ── Dark mode ─────────────────────────────────────────────────────────

    val isDarkMode: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_DARK_MODE] ?: false
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[KEY_DARK_MODE] = enabled }
    }

    // ── Notifications ─────────────────────────────────────────────────────

    val isNotificationsEnabled: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[KEY_NOTIFICATIONS] ?: true
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[KEY_NOTIFICATIONS] = enabled }
    }

    // ── Gemini model ──────────────────────────────────────────────────────

    val selectedModel: Flow<GeminiModel> = context.dataStore.data.map { prefs ->
        GeminiModel.fromId(prefs[KEY_GEMINI_MODEL] ?: GeminiModel.default.id)
    }

    suspend fun setSelectedModel(model: GeminiModel) {
        context.dataStore.edit { it[KEY_GEMINI_MODEL] = model.id }
    }
}
