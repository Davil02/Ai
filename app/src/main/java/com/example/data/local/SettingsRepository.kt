package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.security.CryptoVault
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.mayaDataStore: DataStore<Preferences> by preferencesDataStore(name = "maya_fortress_prefs")

enum class SuggestionFrequency { LOW, NORMAL, HIGH }

data class MayaSettings(
    val languageCode: String = "bn", // "bn" (Bengali default) or "hi" (Hindi)
    val ttsEnabled: Boolean = true,
    val offlineMode: Boolean = true,
    val flagSecureEnabled: Boolean = false,
    val clipboardAutoClear: Boolean = true,
    val pinLockEnabled: Boolean = false,
    val pinHash: String = "",
    val panicPinHash: String = "",
    val recoveryPinHash: String = "",
    val decoyModeEnabled: Boolean = true,
    val autoLockSeconds: Int = 120,
    val ownerVoiceLockEnabled: Boolean = false,
    val voiceprintSignature: String = "",
    val voiceEnrolledPhrases: Int = 0,
    val hourlyChimeEnabled: Boolean = true,
    val quietStartHour: Int = 23,
    val quietEndHour: Int = 7,
    val routineLearningEnabled: Boolean = true,
    val suggestionFrequency: SuggestionFrequency = SuggestionFrequency.NORMAL,
    val cloudSyncEnabled: Boolean = false,
    val syncServerUrl: String = "",
    val caringLevel: Float = 0.88f,
    val humorLevel: Float = 0.72f,
    val flirtyLevel: Float = 0.65f,
    val formalLevel: Float = 0.25f,
    val cyberMentorDepth: Float = 0.75f,
    val hintLevel: Float = 0.80f,
    val xpPoints: Int = 420,
    val hackerXp: Int = 180,
    val dailyStreak: Int = 12,
    val daysWithMaya: Int = 100,
    val isSeeded: Boolean = false
) {
    val friendshipLevel: Int get() = (xpPoints / 150) + 1
    val hackerLevel: Int get() = (hackerXp / 120) + 1
}

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.mayaDataStore

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val TTS_ENABLED = booleanPreferencesKey("tts_enabled")
        val OFFLINE_MODE = booleanPreferencesKey("offline_mode")
        val FLAG_SECURE = booleanPreferencesKey("flag_secure")
        val CLIPBOARD_CLEAR = booleanPreferencesKey("clipboard_clear")
        val PIN_ENABLED = booleanPreferencesKey("pin_enabled")
        val PIN_HASH = stringPreferencesKey("pin_hash")
        val PANIC_PIN_HASH = stringPreferencesKey("panic_pin_hash")
        val RECOVERY_PIN_HASH = stringPreferencesKey("recovery_pin_hash")
        val DECOY_MODE = booleanPreferencesKey("decoy_mode")
        val AUTO_LOCK_SEC = intPreferencesKey("auto_lock_sec")
        val OWNER_VOICE_LOCK = booleanPreferencesKey("owner_voice_lock")
        val VOICEPRINT_SIG = stringPreferencesKey("voiceprint_sig")
        val VOICE_PHRASES = intPreferencesKey("voice_phrases")
        val HOURLY_CHIME = booleanPreferencesKey("hourly_chime")
        val QUIET_START = intPreferencesKey("quiet_start")
        val QUIET_END = intPreferencesKey("quiet_end")
        val ROUTINE_LEARNING = booleanPreferencesKey("routine_learning")
        val SUGGESTION_FREQ = stringPreferencesKey("suggestion_freq")
        val CLOUD_SYNC = booleanPreferencesKey("cloud_sync")
        val SYNC_URL = stringPreferencesKey("sync_url")
        val CARING = floatPreferencesKey("soul_caring")
        val HUMOR = floatPreferencesKey("soul_humor")
        val FLIRTY = floatPreferencesKey("soul_flirty")
        val FORMAL = floatPreferencesKey("soul_formal")
        val CYBER_DEPTH = floatPreferencesKey("soul_cyber_depth")
        val HINT_LEVEL = floatPreferencesKey("soul_hint_level")
        val XP = intPreferencesKey("xp_points")
        val HACKER_XP = intPreferencesKey("hacker_xp")
        val STREAK = intPreferencesKey("daily_streak")
        val DAYS_WITH_MAYA = intPreferencesKey("days_with_maya")
        val SEEDED = booleanPreferencesKey("is_seeded")
    }

    val settingsFlow: Flow<MayaSettings> = dataStore.data.map { prefs ->
        val freq = runCatching {
            SuggestionFrequency.valueOf(prefs[Keys.SUGGESTION_FREQ] ?: "NORMAL")
        }.getOrDefault(SuggestionFrequency.NORMAL)

        MayaSettings(
            languageCode = prefs[Keys.LANGUAGE] ?: "bn",
            ttsEnabled = prefs[Keys.TTS_ENABLED] ?: true,
            offlineMode = prefs[Keys.OFFLINE_MODE] ?: true,
            flagSecureEnabled = prefs[Keys.FLAG_SECURE] ?: false,
            clipboardAutoClear = prefs[Keys.CLIPBOARD_CLEAR] ?: true,
            pinLockEnabled = prefs[Keys.PIN_ENABLED] ?: false,
            pinHash = prefs[Keys.PIN_HASH] ?: "",
            panicPinHash = prefs[Keys.PANIC_PIN_HASH] ?: "",
            recoveryPinHash = prefs[Keys.RECOVERY_PIN_HASH] ?: "",
            decoyModeEnabled = prefs[Keys.DECOY_MODE] ?: true,
            autoLockSeconds = prefs[Keys.AUTO_LOCK_SEC] ?: 120,
            ownerVoiceLockEnabled = prefs[Keys.OWNER_VOICE_LOCK] ?: false,
            voiceprintSignature = prefs[Keys.VOICEPRINT_SIG] ?: "",
            voiceEnrolledPhrases = prefs[Keys.VOICE_PHRASES] ?: 0,
            hourlyChimeEnabled = prefs[Keys.HOURLY_CHIME] ?: true,
            quietStartHour = prefs[Keys.QUIET_START] ?: 23,
            quietEndHour = prefs[Keys.QUIET_END] ?: 7,
            routineLearningEnabled = prefs[Keys.ROUTINE_LEARNING] ?: true,
            suggestionFrequency = freq,
            cloudSyncEnabled = prefs[Keys.CLOUD_SYNC] ?: false,
            syncServerUrl = prefs[Keys.SYNC_URL] ?: "",
            caringLevel = prefs[Keys.CARING] ?: 0.88f,
            humorLevel = prefs[Keys.HUMOR] ?: 0.72f,
            flirtyLevel = prefs[Keys.FLIRTY] ?: 0.65f,
            formalLevel = prefs[Keys.FORMAL] ?: 0.25f,
            cyberMentorDepth = prefs[Keys.CYBER_DEPTH] ?: 0.75f,
            hintLevel = prefs[Keys.HINT_LEVEL] ?: 0.80f,
            xpPoints = prefs[Keys.XP] ?: 420,
            hackerXp = prefs[Keys.HACKER_XP] ?: 180,
            dailyStreak = prefs[Keys.STREAK] ?: 12,
            daysWithMaya = prefs[Keys.DAYS_WITH_MAYA] ?: 100,
            isSeeded = prefs[Keys.SEEDED] ?: false
        )
    }

    suspend fun updateLanguage(code: String) = dataStore.edit { it[Keys.LANGUAGE] = code }
    suspend fun setTtsEnabled(enabled: Boolean) = dataStore.edit { it[Keys.TTS_ENABLED] = enabled }
    suspend fun setOfflineMode(enabled: Boolean) = dataStore.edit { it[Keys.OFFLINE_MODE] = enabled }
    suspend fun setFlagSecure(enabled: Boolean) = dataStore.edit { it[Keys.FLAG_SECURE] = enabled }
    suspend fun setClipboardAutoClear(enabled: Boolean) = dataStore.edit { it[Keys.CLIPBOARD_CLEAR] = enabled }
    suspend fun setDecoyMode(enabled: Boolean) = dataStore.edit { it[Keys.DECOY_MODE] = enabled }
    suspend fun setHourlyChime(enabled: Boolean) = dataStore.edit { it[Keys.HOURLY_CHIME] = enabled }
    suspend fun setRoutineLearning(enabled: Boolean) = dataStore.edit { it[Keys.ROUTINE_LEARNING] = enabled }
    suspend fun setSuggestionFrequency(freq: SuggestionFrequency) = dataStore.edit { it[Keys.SUGGESTION_FREQ] = freq.name }
    suspend fun setQuietHours(start: Int, end: Int) = dataStore.edit {
        it[Keys.QUIET_START] = start.coerceIn(0, 23)
        it[Keys.QUIET_END] = end.coerceIn(0, 23)
    }

    suspend fun setCloudSync(enabled: Boolean, serverUrl: String) = dataStore.edit {
        it[Keys.CLOUD_SYNC] = enabled
        it[Keys.SYNC_URL] = serverUrl.trim()
    }

    suspend fun configurePin(pin: String, panicPin: String, recoveryPin: String) = dataStore.edit {
        it[Keys.PIN_ENABLED] = pin.isNotBlank()
        it[Keys.PIN_HASH] = if (pin.isNotBlank()) CryptoVault.hashSecret(pin) else ""
        it[Keys.PANIC_PIN_HASH] = if (panicPin.isNotBlank()) CryptoVault.hashSecret(panicPin) else ""
        it[Keys.RECOVERY_PIN_HASH] = if (recoveryPin.isNotBlank()) CryptoVault.hashSecret(recoveryPin) else ""
    }

    suspend fun disablePin() = dataStore.edit {
        it[Keys.PIN_ENABLED] = false
        it[Keys.PIN_HASH] = ""
    }

    suspend fun enrollVoiceprint(phraseCount: Int, signature: String) = dataStore.edit {
        it[Keys.VOICE_PHRASES] = phraseCount
        it[Keys.VOICEPRINT_SIG] = CryptoVault.encrypt(signature)
        if (phraseCount >= 3) {
            it[Keys.OWNER_VOICE_LOCK] = true
        }
    }

    suspend fun setOwnerVoiceLock(enabled: Boolean) = dataStore.edit {
        it[Keys.OWNER_VOICE_LOCK] = enabled
    }

    suspend fun clearVoiceprint() = dataStore.edit {
        it[Keys.VOICE_PHRASES] = 0
        it[Keys.VOICEPRINT_SIG] = ""
        it[Keys.OWNER_VOICE_LOCK] = false
    }

    suspend fun updateSoul(
        caring: Float,
        humor: Float,
        flirty: Float,
        formal: Float,
        cyberDepth: Float,
        hintLevel: Float
    ) = dataStore.edit {
        it[Keys.CARING] = caring
        it[Keys.HUMOR] = humor
        it[Keys.FLIRTY] = flirty
        it[Keys.FORMAL] = formal
        it[Keys.CYBER_DEPTH] = cyberDepth
        it[Keys.HINT_LEVEL] = hintLevel
    }

    suspend fun addXp(companionXp: Int = 0, cyberXp: Int = 0) = dataStore.edit {
        if (companionXp > 0) it[Keys.XP] = (it[Keys.XP] ?: 420) + companionXp
        if (cyberXp > 0) it[Keys.HACKER_XP] = (it[Keys.HACKER_XP] ?: 180) + cyberXp
    }

    suspend fun markSeeded() = dataStore.edit { it[Keys.SEEDED] = true }

    suspend fun clearAllPreferences() = dataStore.edit { it.clear() }
}
