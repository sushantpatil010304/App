package com.ruko.focus.data.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ruko_settings")

enum class RoastLevel(val label: String, val subtitle: String, val emoji: String) {
    SANSKARI("Sanskari", "Calm chai-buddy nudges", "🍵"),
    DESI_MOM("Desi Mom", "Classic ghar ka guilt-trip", "🩴"),
    BRUTAL_DOST("Brutal Dost", "Peak hostel savage roasts", "🔥")
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserSettings(
    val masterEnabled: Boolean = true,
    val basePauseSeconds: Int = 10,
    val roastLevel: RoastLevel = RoastLevel.DESI_MOM,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val focusSessionActive: Boolean = false,
    val focusSessionId: Long = -1L,
    val focusSessionGoal: String = "",
    val focusSessionStartedAt: Long = 0L,
    val focusSessionPlannedMinutes: Int = 0, // 0 = open flow
    val escalationWindowMinutes: Int = 20,
    val activePassesRaw: String = "" // format: "pkg=expiryMillis;pkg2=expiryMillis"
)

class RukoPreferences(private val context: Context) {

    private object Keys {
        val MASTER_ENABLED = booleanPreferencesKey("master_enabled")
        val BASE_PAUSE_SECONDS = intPreferencesKey("base_pause_seconds")
        val ROAST_LEVEL = stringPreferencesKey("roast_level")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val FOCUS_ACTIVE = booleanPreferencesKey("focus_active")
        val FOCUS_SESSION_ID = longPreferencesKey("focus_session_id")
        val FOCUS_GOAL = stringPreferencesKey("focus_goal")
        val FOCUS_STARTED_AT = longPreferencesKey("focus_started_at")
        val FOCUS_PLANNED_MINUTES = intPreferencesKey("focus_planned_minutes")
        val ACTIVE_PASSES = stringPreferencesKey("active_passes")
    }

    val settingsFlow: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            masterEnabled = prefs[Keys.MASTER_ENABLED] ?: true,
            basePauseSeconds = (prefs[Keys.BASE_PAUSE_SECONDS] ?: 10).coerceIn(5, 30),
            roastLevel = prefs[Keys.ROAST_LEVEL]?.let { name ->
                RoastLevel.entries.firstOrNull { it.name == name }
            } ?: RoastLevel.DESI_MOM,
            themeMode = prefs[Keys.THEME_MODE]?.let { name ->
                ThemeMode.entries.firstOrNull { it.name == name }
            } ?: ThemeMode.SYSTEM,
            focusSessionActive = prefs[Keys.FOCUS_ACTIVE] ?: false,
            focusSessionId = prefs[Keys.FOCUS_SESSION_ID] ?: -1L,
            focusSessionGoal = prefs[Keys.FOCUS_GOAL] ?: "",
            focusSessionStartedAt = prefs[Keys.FOCUS_STARTED_AT] ?: 0L,
            focusSessionPlannedMinutes = prefs[Keys.FOCUS_PLANNED_MINUTES] ?: 0,
            activePassesRaw = prefs[Keys.ACTIVE_PASSES] ?: ""
        )
    }

    suspend fun getSettingsOnce(): UserSettings = settingsFlow.first()

    suspend fun setMasterEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MASTER_ENABLED] = enabled }
    }

    suspend fun setBasePauseSeconds(seconds: Int) {
        context.dataStore.edit { it[Keys.BASE_PAUSE_SECONDS] = seconds.coerceIn(5, 30) }
    }

    suspend fun setRoastLevel(level: RoastLevel) {
        context.dataStore.edit { it[Keys.ROAST_LEVEL] = level.name }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun startFocusSession(sessionId: Long, goal: String, plannedMinutes: Int) {
        context.dataStore.edit {
            it[Keys.FOCUS_ACTIVE] = true
            it[Keys.FOCUS_SESSION_ID] = sessionId
            it[Keys.FOCUS_GOAL] = goal
            it[Keys.FOCUS_STARTED_AT] = System.currentTimeMillis()
            it[Keys.FOCUS_PLANNED_MINUTES] = plannedMinutes
        }
    }

    suspend fun endFocusSession() {
        context.dataStore.edit {
            it[Keys.FOCUS_ACTIVE] = false
            it[Keys.FOCUS_SESSION_ID] = -1L
            it[Keys.FOCUS_GOAL] = ""
            it[Keys.FOCUS_STARTED_AT] = 0L
            it[Keys.FOCUS_PLANNED_MINUTES] = 0
        }
    }

    suspend fun setActivePass(packageName: String, expiryMillis: Long) {
        context.dataStore.edit { prefs ->
            val current = parsePasses(prefs[Keys.ACTIVE_PASSES] ?: "").toMutableMap()
            val now = System.currentTimeMillis()
            current.entries.removeAll { it.value <= now }
            current[packageName] = expiryMillis
            prefs[Keys.ACTIVE_PASSES] = serializePasses(current)
        }
    }

    suspend fun clearPass(packageName: String) {
        context.dataStore.edit { prefs ->
            val current = parsePasses(prefs[Keys.ACTIVE_PASSES] ?: "").toMutableMap()
            current.remove(packageName)
            prefs[Keys.ACTIVE_PASSES] = serializePasses(current)
        }
    }

    suspend fun getActivePasses(): Map<String, Long> {
        val raw = getSettingsOnce().activePassesRaw
        val now = System.currentTimeMillis()
        return parsePasses(raw).filterValues { it > now }
    }

    companion object {
        fun parsePasses(raw: String): Map<String, Long> {
            if (raw.isBlank()) return emptyMap()
            return raw.split(";")
                .mapNotNull { entry ->
                    val parts = entry.split("=")
                    if (parts.size == 2) {
                        val expiry = parts[1].toLongOrNull() ?: return@mapNotNull null
                        parts[0] to expiry
                    } else null
                }
                .toMap()
        }

        fun serializePasses(map: Map<String, Long>): String {
            return map.entries.joinToString(";") { "${it.key}=${it.value}" }
        }
    }
}
