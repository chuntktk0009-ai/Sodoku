package com.example.storage

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.progress.SupportMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chiBiPrefs: DataStore<Preferences> by preferencesDataStore(name = "chibi_prefs")

data class UserSettings(
    val isNumberMode: Boolean = false,
    val soundEnabled: Boolean = true,
    val effectsEnabled: Boolean = true,
    val supportMode: SupportMode = SupportMode.EASY,
    val totalPoints: Int = 0,
    val numberModeWins: Int = 0,
    val noHintWins: Int = 0,
    val endlessWins: Int = 0,
    val activeCompanionId: Int = 1
)

class PreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_NUMBER_MODE = booleanPreferencesKey("is_number_mode")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val EFFECTS_ENABLED = booleanPreferencesKey("effects_enabled")
        val SUPPORT_MODE = stringPreferencesKey("support_mode")
        val TOTAL_POINTS = intPreferencesKey("total_points")
        val NUMBER_MODE_WINS = intPreferencesKey("number_mode_wins")
        val NO_HINT_WINS = intPreferencesKey("no_hint_wins")
        val ENDLESS_WINS = intPreferencesKey("endless_wins")
        val ACTIVE_COMPANION_ID = intPreferencesKey("active_companion_id")
    }

    val settingsFlow: Flow<UserSettings> = context.chiBiPrefs.data.map { prefs ->
        val modeStr = prefs[Keys.SUPPORT_MODE] ?: SupportMode.EASY.name
        val supportMode = runCatching { SupportMode.valueOf(modeStr) }.getOrDefault(SupportMode.EASY)
        UserSettings(
            isNumberMode = prefs[Keys.IS_NUMBER_MODE] ?: false,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            effectsEnabled = prefs[Keys.EFFECTS_ENABLED] ?: true,
            supportMode = supportMode,
            totalPoints = prefs[Keys.TOTAL_POINTS] ?: 0,
            numberModeWins = prefs[Keys.NUMBER_MODE_WINS] ?: 0,
            noHintWins = prefs[Keys.NO_HINT_WINS] ?: 0,
            endlessWins = prefs[Keys.ENDLESS_WINS] ?: 0,
            activeCompanionId = prefs[Keys.ACTIVE_COMPANION_ID] ?: 1
        )
    }

    suspend fun setNumberMode(isNumberMode: Boolean) {
        context.chiBiPrefs.edit { it[Keys.IS_NUMBER_MODE] = isNumberMode }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.chiBiPrefs.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setEffectsEnabled(enabled: Boolean) {
        context.chiBiPrefs.edit { it[Keys.EFFECTS_ENABLED] = enabled }
    }

    suspend fun setSupportMode(mode: SupportMode) {
        context.chiBiPrefs.edit { it[Keys.SUPPORT_MODE] = mode.name }
    }

    suspend fun setActiveCompanionId(id: Int) {
        context.chiBiPrefs.edit { it[Keys.ACTIVE_COMPANION_ID] = id }
    }

    suspend fun recordWinStats(
        pointsEarned: Int,
        usedNumberMode: Boolean,
        usedNoHints: Boolean,
        isEndless: Boolean
    ) {
        context.chiBiPrefs.edit { prefs ->
            prefs[Keys.TOTAL_POINTS] = (prefs[Keys.TOTAL_POINTS] ?: 0) + pointsEarned
            if (usedNumberMode) {
                prefs[Keys.NUMBER_MODE_WINS] = (prefs[Keys.NUMBER_MODE_WINS] ?: 0) + 1
            }
            if (usedNoHints) {
                prefs[Keys.NO_HINT_WINS] = (prefs[Keys.NO_HINT_WINS] ?: 0) + 1
            }
            if (isEndless) {
                prefs[Keys.ENDLESS_WINS] = (prefs[Keys.ENDLESS_WINS] ?: 0) + 1
            }
        }
    }

    suspend fun resetAllStats() {
        context.chiBiPrefs.edit { prefs ->
            prefs[Keys.TOTAL_POINTS] = 0
            prefs[Keys.NUMBER_MODE_WINS] = 0
            prefs[Keys.NO_HINT_WINS] = 0
            prefs[Keys.ENDLESS_WINS] = 0
            prefs[Keys.ACTIVE_COMPANION_ID] = 1
        }
    }
}
