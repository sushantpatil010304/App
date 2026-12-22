package com.ruko.focus.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.view.accessibility.AccessibilityEvent
import com.ruko.focus.RukoApplication
import com.ruko.focus.data.prefs.RukoPreferences
import com.ruko.focus.data.prefs.UserSettings
import com.ruko.focus.ui.gate.GateActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Privacy-minimal AccessibilityService:
 * - Only observes foreground package name on window state changes
 * - canRetrieveWindowContent="false" in XML config (never reads screen text)
 * - Enforces timed passes and re-gates immediately with escalating friction on expiry
 */
class RukoAccessibilityService : AccessibilityService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var trackedApps: Map<String, String> = emptyMap()

    @Volatile
    private var currentSettings: UserSettings = UserSettings()

    @Volatile
    private var activePasses: Map<String, Long> = emptyMap()

    @Volatile
    private var currentForegroundPkg: String? = null

    private var lastTriggerPkg: String? = null
    private var lastTriggerTime: Long = 0L
    private var expiryWatchJob: Job? = null

    override fun onServiceConnected() {
        super.onServiceConnected()
        val repo = (application as RukoApplication).repository

        serviceScope.launch {
            repo.enabledAppsFlow.collectLatest { apps ->
                trackedApps = apps.associate { it.packageName to it.appName }
            }
        }
        serviceScope.launch {
            repo.settingsFlow.collectLatest { settings ->
                currentSettings = settings
                activePasses = RukoPreferences.parsePasses(settings.activePassesRaw)
                    .filterValues { it > System.currentTimeMillis() }
                rescheduleExpiryWatcher()
            }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_WINDOW_STATE_CHANGED) return
        val pkg = event.packageName?.toString() ?: return

        // Ignore our own app & system UI overlays (notifications shade, volume, keyboards)
        if (pkg == packageName || pkg in IGNORED_PACKAGES) return

        currentForegroundPkg = pkg

        if (!currentSettings.masterEnabled) {
            expiryWatchJob?.cancel()
            return
        }

        val appName = trackedApps[pkg] ?: run {
            expiryWatchJob?.cancel()
            return
        }

        val now = System.currentTimeMillis()

        // Respect temporary exit suppression (prevents gate loop when user taps "Go Back Home")
        val suppressUntil = suppressMap[pkg] ?: 0L
        if (now < suppressUntil) return

        // Respect active timed pass, while scheduling automatic re-gate on expiry
        val passExpiry = activePasses[pkg] ?: 0L
        if (passExpiry > now) {
            schedulePassExpiryReGate(pkg, appName, passExpiry)
            return
        }

        // Debounce rapid duplicate window events inside the same app
        if (pkg == lastTriggerPkg && (now - lastTriggerTime) < DEBOUNCE_MS) return
        lastTriggerPkg = pkg
        lastTriggerTime = now

        launchFrictionGate(pkg, appName, expiredPass = false)
    }

    private fun rescheduleExpiryWatcher() {
        val pkg = currentForegroundPkg ?: return
        val appName = trackedApps[pkg] ?: return
        val passExpiry = activePasses[pkg] ?: return
        if (passExpiry > System.currentTimeMillis()) {
            schedulePassExpiryReGate(pkg, appName, passExpiry)
        }
    }

    private fun schedulePassExpiryReGate(pkg: String, appName: String, expiryMillis: Long) {
        expiryWatchJob?.cancel()
        val waitMs = (expiryMillis - System.currentTimeMillis()).coerceAtLeast(500L)
        expiryWatchJob = serviceScope.launch {
            delay(waitMs)
            // Re-gate immediately if user is still inside that distracting app
            if (currentSettings.masterEnabled && currentForegroundPkg == pkg) {
                FocusNotificationHelper.showPassExpiredNudge(this@RukoAccessibilityService, appName)
                launchFrictionGate(pkg, appName, expiredPass = true)
            }
        }
    }

    private fun launchFrictionGate(pkg: String, appName: String, expiredPass: Boolean) {
        val intent = Intent(this, GateActivity::class.java).apply {
            addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            )
            putExtra(GateActivity.EXTRA_PACKAGE_NAME, pkg)
            putExtra(GateActivity.EXTRA_APP_NAME, appName)
            putExtra(GateActivity.EXTRA_PASS_EXPIRED, expiredPass)
            putExtra(GateActivity.EXTRA_IS_PREVIEW, false)
        }
        startActivity(intent)
    }

    override fun onInterrupt() {
        expiryWatchJob?.cancel()
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.cancel()
    }

    companion object {
        private const val DEBOUNCE_MS = 900L

        private val IGNORED_PACKAGES = setOf(
            "com.android.systemui",
            "com.google.android.inputmethod.latin",
            "com.samsung.android.honeyboard",
            "android"
        )

        private val suppressMap = mutableMapOf<String, Long>()

        fun suppressTemporarily(packageName: String, durationMs: Long = 2200L) {
            suppressMap[packageName] = System.currentTimeMillis() + durationMs
        }
    }
}
