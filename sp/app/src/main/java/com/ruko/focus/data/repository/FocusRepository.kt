package com.ruko.focus.data.repository

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import com.ruko.focus.data.db.FocusSessionEntity
import com.ruko.focus.data.db.GateEventEntity
import com.ruko.focus.data.db.ParkedThoughtEntity
import com.ruko.focus.data.db.RukoDatabase
import com.ruko.focus.data.db.TrackedAppEntity
import com.ruko.focus.data.memes.RoastEngine
import com.ruko.focus.data.prefs.RukoPreferences
import com.ruko.focus.data.prefs.UserSettings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.Calendar

data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val isCommonDistraction: Boolean
)

data class DailyStats(
    val urgesPaused: Int = 0,
    val resistedCount: Int = 0,
    val openedCount: Int = 0,
    val estimatedMinutesSaved: Int = 0,
    val topAppName: String? = null,
    val topAppCount: Int = 0,
    val peakHourLabel: String? = null,
    val intentBreakdown: List<Pair<String, Int>> = emptyList(),
    val receiptLine: String = RoastEngine.getDailyReceiptLine(0, 0, 0)
)

class FocusRepository(private val context: Context) {

    private val db = RukoDatabase.getInstance(context)
    val prefs = RukoPreferences(context)

    val settingsFlow: Flow<UserSettings> = prefs.settingsFlow
    val trackedAppsFlow: Flow<List<TrackedAppEntity>> = db.trackedAppDao().observeAll()
    val enabledAppsFlow: Flow<List<TrackedAppEntity>> = db.trackedAppDao().observeEnabled()
    val recentEventsFlow: Flow<List<GateEventEntity>> = db.gateEventDao().observeRecent(50)
    val parkedThoughtsFlow: Flow<List<ParkedThoughtEntity>> = db.parkedThoughtDao().observeAll()
    val openThoughtsCountFlow: Flow<Int> = db.parkedThoughtDao().observeOpenCount()
    val recentSessionsFlow: Flow<List<FocusSessionEntity>> = db.focusSessionDao().observeRecent()

    fun observeTodayStats(): Flow<DailyStats> {
        return db.gateEventDao().observeSince(startOfTodayMillis()).map { events ->
            computeDailyStats(events)
        }
    }

    suspend fun computeDailyStats(events: List<GateEventEntity>): DailyStats {
        if (events.isEmpty()) return DailyStats()
        val resisted = events.count { it.action == "RESISTED" || it.action == "PARKED_AND_LEFT" }
        val opened = events.count { it.action == "OPENED" }
        // Conservative estimate: each resisted urge saves ~5 minutes of mindless scrolling
        val savedMinutes = resisted * 5

        val topAppEntry = events.groupingBy { it.appName }.eachCount().maxByOrNull { it.value }

        val cal = Calendar.getInstance()
        val peakHour = events.groupingBy {
            cal.timeInMillis = it.timestampMillis
            cal.get(Calendar.HOUR_OF_DAY)
        }.eachCount().maxByOrNull { it.value }?.key

        val intentBreakdown = events
            .mapNotNull { it.intentChip }
            .groupingBy { it }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .map { it.key to it.value }

        return DailyStats(
            urgesPaused = events.size,
            resistedCount = resisted,
            openedCount = opened,
            estimatedMinutesSaved = savedMinutes,
            topAppName = topAppEntry?.key,
            topAppCount = topAppEntry?.value ?: 0,
            peakHourLabel = peakHour?.let { formatHourWindow(it) },
            intentBreakdown = intentBreakdown,
            receiptLine = RoastEngine.getDailyReceiptLine(resisted, events.size, savedMinutes)
        )
    }

    suspend fun getAttemptNumber(packageName: String, windowMinutes: Int = 20): Int {
        val since = System.currentTimeMillis() - windowMinutes * 60_000L
        return db.gateEventDao().countRecentAttempts(packageName, since) + 1
    }

    suspend fun getEnabledAppsOnce(): List<TrackedAppEntity> = db.trackedAppDao().getEnabledOnce()

    suspend fun setAppTracked(packageName: String, appName: String, tracked: Boolean) {
        if (tracked) {
            db.trackedAppDao().upsert(TrackedAppEntity(packageName = packageName, appName = appName, enabled = true))
        } else {
            db.trackedAppDao().deleteByPackage(packageName)
        }
    }

    suspend fun logGateEvent(
        packageName: String,
        appName: String,
        attemptNumber: Int,
        pauseSeconds: Int,
        duringFocusSession: Boolean,
        action: String,
        intentChip: String? = null,
        intentNote: String? = null,
        passMinutes: Int? = null
    ) {
        db.gateEventDao().insert(
            GateEventEntity(
                packageName = packageName,
                appName = appName,
                attemptNumber = attemptNumber,
                pauseSeconds = pauseSeconds,
                duringFocusSession = duringFocusSession,
                action = action,
                intentChip = intentChip,
                intentNote = intentNote?.trim()?.takeIf { it.isNotEmpty() },
                passMinutes = passMinutes
            )
        )
    }

    suspend fun grantTimedPass(packageName: String, minutes: Int) {
        val expiry = System.currentTimeMillis() + minutes * 60_000L
        prefs.setActivePass(packageName, expiry)
    }

    suspend fun addParkedThought(text: String, sourceAppName: String? = null) {
        val cleaned = text.trim()
        if (cleaned.isEmpty()) return
        db.parkedThoughtDao().insert(
            ParkedThoughtEntity(text = cleaned, sourceAppName = sourceAppName)
        )
    }

    suspend fun toggleThoughtDone(thought: ParkedThoughtEntity) {
        db.parkedThoughtDao().update(thought.copy(isDone = !thought.isDone))
    }

    suspend fun deleteThought(thought: ParkedThoughtEntity) {
        db.parkedThoughtDao().delete(thought)
    }

    suspend fun startFocusSession(goal: String, plannedMinutes: Int) {
        val id = db.focusSessionDao().insert(
            FocusSessionEntity(
                goal = goal.trim().ifEmpty { "Deep Focus" },
                startedAtMillis = System.currentTimeMillis(),
                plannedMinutes = plannedMinutes.takeIf { it > 0 }
            )
        )
        prefs.startFocusSession(id, goal.trim().ifEmpty { "Deep Focus" }, plannedMinutes)
    }

    suspend fun endFocusSession() {
        val settings = prefs.getSettingsOnce()
        if (settings.focusSessionId > 0) {
            db.focusSessionDao().endSession(settings.focusSessionId, System.currentTimeMillis())
        }
        prefs.endFocusSession()
    }

    suspend fun getAllEventsOnce(): List<GateEventEntity> = db.gateEventDao().getAllOnce()
    suspend fun getAllThoughtsOnce(): List<ParkedThoughtEntity> = db.parkedThoughtDao().getAllOnce()
    suspend fun getAllSessionsOnce(): List<FocusSessionEntity> = db.focusSessionDao().getAllOnce()

    suspend fun clearGateHistory() {
        db.gateEventDao().clearAll()
    }

    suspend fun getInstalledLaunchableApps(): List<InstalledAppInfo> = withContext(Dispatchers.IO) {
        val pm = context.packageManager
        val mainIntent = Intent(Intent.ACTION_MAIN, null).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
        }
        val resolveInfos = pm.queryIntentActivities(mainIntent, PackageManager.MATCH_ALL)
        val ownPkg = context.packageName

        resolveInfos
            .mapNotNull { info ->
                val pkg = info.activityInfo?.packageName ?: return@mapNotNull null
                if (pkg == ownPkg) return@mapNotNull null
                val label = info.loadLabel(pm).toString().ifBlank { pkg }
                InstalledAppInfo(
                    packageName = pkg,
                    appName = label,
                    isCommonDistraction = pkg in COMMON_DISTRACTIONS
                )
            }
            .distinctBy { it.packageName }
            .sortedWith(compareByDescending<InstalledAppInfo> { it.isCommonDistraction }.thenBy { it.appName.lowercase() })
    }

    fun getAppIcon(packageName: String): Drawable? {
        return try {
            context.packageManager.getApplicationIcon(packageName)
        } catch (_: Exception) {
            null
        }
    }

    private fun startOfTodayMillis(): Long {
        return Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private fun formatHourWindow(hour: Int): String {
        fun fmt(h: Int): String {
            val h12 = when {
                h % 12 == 0 -> 12
                else -> h % 12
            }
            val ampm = if (h % 24 < 12) "AM" else "PM"
            return "$h12 $ampm"
        }
        return "${fmt(hour)} – ${fmt(hour + 1)}"
    }

    companion object {
        val COMMON_DISTRACTIONS = setOf(
            "com.instagram.android",
            "com.google.android.youtube",
            "com.reddit.frontpage",
            "com.twitter.android",
            "com.zhiliaoapp.musically",
            "com.snapchat.android",
            "com.facebook.katana",
            "com.facebook.orca",
            "com.netflix.mediaclient",
            "in.startv.hotstar",
            "com.jio.media.ondemand",
            "com.amazon.avod.thirdpartyclient",
            "com.linkedin.android",
            "com.pinterest",
            "com.whatsapp",
            "org.telegram.messenger",
            "com.android.chrome"
        )
    }
}
