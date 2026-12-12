package com.example.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.util.Locale

private val Context.devaMaxPrefs: DataStore<Preferences> by preferencesDataStore(name = "devamax_settings")

data class UserPreferences(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val themeMode: AppThemeMode = AppThemeMode.DARK,
    val skipSeconds: Int = 10,
    val autoResume: Boolean = true,
    val autoPlayNext: Boolean = true,
    val gestureControlsEnabled: Boolean = true,
    val backgroundPlayEnabled: Boolean = true,
    val subtitleFontSizeSp: Float = 18f,
    val subtitleBgAlpha: Float = 0.65f,
    val subtitleTextColorHex: Long = 0xFFFFFFFF,
    val eqEnabled: Boolean = true,
    val eqPresetId: Int = 0,
    val eqCustomGainsCsv: String = "0,0,0,0,0",
    val bassBoostStrength: Int = 250,
    val virtualizerStrength: Int = 200,
    val preampGainMb: Int = 0,
    val linkedFolderUris: Set<String> = emptySet(),
    val hasSeenMediaPrompt: Boolean = false
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("app_language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SKIP_SECONDS = intPreferencesKey("skip_seconds")
        val AUTO_RESUME = booleanPreferencesKey("auto_resume")
        val AUTO_PLAY_NEXT = booleanPreferencesKey("auto_play_next")
        val GESTURE_CONTROLS = booleanPreferencesKey("gesture_controls")
        val BACKGROUND_PLAY = booleanPreferencesKey("background_play")
        val SUBTITLE_FONT_SP = floatPreferencesKey("subtitle_font_sp")
        val SUBTITLE_BG_ALPHA = floatPreferencesKey("subtitle_bg_alpha")
        val SUBTITLE_COLOR = stringPreferencesKey("subtitle_color_hex")
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET_ID = intPreferencesKey("eq_preset_id")
        val EQ_BANDS_CSV = stringPreferencesKey("eq_bands_csv")
        val BASS_BOOST = intPreferencesKey("bass_boost_strength")
        val VIRTUALIZER = intPreferencesKey("virtualizer_strength")
        val PREAMP_GAIN = intPreferencesKey("preamp_gain_mb")
        val LINKED_FOLDERS = stringSetPreferencesKey("linked_folder_uris")
        val HAS_SEEN_MEDIA_PROMPT = booleanPreferencesKey("has_seen_media_prompt")
    }

    val preferences: Flow<UserPreferences> = context.devaMaxPrefs.data.map { prefs ->
        val defaultLang = AppLanguage.fromCode(Locale.getDefault().language)
        val langCode = prefs[Keys.LANGUAGE] ?: defaultLang.code
        val themeStr = prefs[Keys.THEME_MODE] ?: AppThemeMode.DARK.name
        val colorLong = prefs[Keys.SUBTITLE_COLOR]?.toLongOrNull() ?: 0xFFFFFFFFL
        UserPreferences(
            language = AppLanguage.fromCode(langCode),
            themeMode = runCatching { AppThemeMode.valueOf(themeStr) }.getOrDefault(AppThemeMode.DARK),
            skipSeconds = prefs[Keys.SKIP_SECONDS] ?: 10,
            autoResume = prefs[Keys.AUTO_RESUME] ?: true,
            autoPlayNext = prefs[Keys.AUTO_PLAY_NEXT] ?: true,
            gestureControlsEnabled = prefs[Keys.GESTURE_CONTROLS] ?: true,
            backgroundPlayEnabled = prefs[Keys.BACKGROUND_PLAY] ?: true,
            subtitleFontSizeSp = prefs[Keys.SUBTITLE_FONT_SP] ?: 18f,
            subtitleBgAlpha = prefs[Keys.SUBTITLE_BG_ALPHA] ?: 0.65f,
            subtitleTextColorHex = colorLong,
            eqEnabled = prefs[Keys.EQ_ENABLED] ?: true,
            eqPresetId = prefs[Keys.EQ_PRESET_ID] ?: 0,
            eqCustomGainsCsv = prefs[Keys.EQ_BANDS_CSV] ?: "0,0,0,0,0",
            bassBoostStrength = prefs[Keys.BASS_BOOST] ?: 250,
            virtualizerStrength = prefs[Keys.VIRTUALIZER] ?: 200,
            preampGainMb = prefs[Keys.PREAMP_GAIN] ?: 0,
            linkedFolderUris = prefs[Keys.LINKED_FOLDERS] ?: emptySet(),
            hasSeenMediaPrompt = prefs[Keys.HAS_SEEN_MEDIA_PROMPT] ?: false
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.devaMaxPrefs.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setThemeMode(mode: AppThemeMode) {
        context.devaMaxPrefs.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setSkipSeconds(seconds: Int) {
        context.devaMaxPrefs.edit { it[Keys.SKIP_SECONDS] = seconds }
    }

    suspend fun setAutoResume(enabled: Boolean) {
        context.devaMaxPrefs.edit { it[Keys.AUTO_RESUME] = enabled }
    }

    suspend fun setAutoPlayNext(enabled: Boolean) {
        context.devaMaxPrefs.edit { it[Keys.AUTO_PLAY_NEXT] = enabled }
    }

    suspend fun setGestureControls(enabled: Boolean) {
        context.devaMaxPrefs.edit { it[Keys.GESTURE_CONTROLS] = enabled }
    }

    suspend fun setBackgroundPlay(enabled: Boolean) {
        context.devaMaxPrefs.edit { it[Keys.BACKGROUND_PLAY] = enabled }
    }

    suspend fun updateSubtitleStyle(fontSizeSp: Float, bgAlpha: Float, colorHex: Long) {
        context.devaMaxPrefs.edit {
            it[Keys.SUBTITLE_FONT_SP] = fontSizeSp
            it[Keys.SUBTITLE_BG_ALPHA] = bgAlpha
            it[Keys.SUBTITLE_COLOR] = colorHex.toString()
        }
    }

    suspend fun updateEqSettings(
        enabled: Boolean,
        presetId: Int,
        gainsCsv: String,
        bassStrength: Int,
        virtualizerStrength: Int,
        preampGainMb: Int
    ) {
        context.devaMaxPrefs.edit {
            it[Keys.EQ_ENABLED] = enabled
            it[Keys.EQ_PRESET_ID] = presetId
            it[Keys.EQ_BANDS_CSV] = gainsCsv
            it[Keys.BASS_BOOST] = bassStrength
            it[Keys.VIRTUALIZER] = virtualizerStrength
            it[Keys.PREAMP_GAIN] = preampGainMb
        }
    }

    suspend fun addLinkedFolderUri(uriString: String) {
        context.devaMaxPrefs.edit { prefs ->
            val current = prefs[Keys.LINKED_FOLDERS] ?: emptySet()
            prefs[Keys.LINKED_FOLDERS] = current + uriString
        }
    }

    suspend fun removeLinkedFolderUri(uriString: String) {
        context.devaMaxPrefs.edit { prefs ->
            val current = prefs[Keys.LINKED_FOLDERS] ?: emptySet()
            prefs[Keys.LINKED_FOLDERS] = current - uriString
        }
    }

    suspend fun setHasSeenMediaPrompt(seen: Boolean) {
        context.devaMaxPrefs.edit { it[Keys.HAS_SEEN_MEDIA_PROMPT] = seen }
    }
}
