package com.photoiq.ai.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.photoiq.ai.BuildConfig
import com.photoiq.ai.domain.model.ThemeMode
import com.photoiq.ai.domain.model.UserPreferences
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "photoiq_prefs")

@Singleton
class PreferencesManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val CLOUD_CONSENT = booleanPreferencesKey("cloud_ai_consent")
        val LOCATION_ENABLED = booleanPreferencesKey("location_context_enabled")
        val GRID_DEFAULT = booleanPreferencesKey("grid_overlay_default")
        val LEVEL_DEFAULT = booleanPreferencesKey("level_indicator_default")
        val BACKEND_URL = stringPreferencesKey("backend_base_url")
        val LANGUAGE = stringPreferencesKey("language_code")
        val VOICE_INPUT = booleanPreferencesKey("voice_input_enabled")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.DARK.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.DARK)
        UserPreferences(
            themeMode = theme,
            cloudAiConsentGranted = prefs[Keys.CLOUD_CONSENT] ?: false,
            locationContextEnabled = prefs[Keys.LOCATION_ENABLED] ?: false,
            gridOverlayDefault = prefs[Keys.GRID_DEFAULT] ?: true,
            levelIndicatorDefault = prefs[Keys.LEVEL_DEFAULT] ?: true,
            backendBaseUrl = prefs[Keys.BACKEND_URL]?.takeIf { it.isNotBlank() }
                ?: BuildConfig.DEFAULT_BACKEND_URL,
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            voiceInputEnabled = prefs[Keys.VOICE_INPUT] ?: true
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setCloudAiConsent(granted: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_CONSENT] = granted }
    }

    suspend fun setLocationEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LOCATION_ENABLED] = enabled }
    }

    suspend fun setGridDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GRID_DEFAULT] = enabled }
    }

    suspend fun setLevelDefault(enabled: Boolean) {
        context.dataStore.edit { it[Keys.LEVEL_DEFAULT] = enabled }
    }

    suspend fun setBackendBaseUrl(url: String) {
        context.dataStore.edit { it[Keys.BACKEND_URL] = url.trim() }
    }

    suspend fun setLanguageCode(code: String) {
        context.dataStore.edit { it[Keys.LANGUAGE] = code }
    }

    suspend fun setVoiceInputEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VOICE_INPUT] = enabled }
    }
}
