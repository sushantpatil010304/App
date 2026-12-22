package com.ruko.focus

import android.Manifest
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.ruko.focus.data.export.LocalExporter
import com.ruko.focus.data.prefs.UserSettings
import com.ruko.focus.data.repository.DailyStats
import com.ruko.focus.data.repository.InstalledAppInfo
import com.ruko.focus.service.PermissionHelper
import com.ruko.focus.ui.gate.GateActivity
import com.ruko.focus.ui.screens.AppsScreen
import com.ruko.focus.ui.screens.HomeScreen
import com.ruko.focus.ui.screens.InsightsScreen
import com.ruko.focus.ui.screens.ParkingLotScreen
import com.ruko.focus.ui.screens.SettingsScreen
import com.ruko.focus.ui.theme.RukoBlue
import com.ruko.focus.ui.theme.RukoTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class RukoTab(val label: String, val icon: ImageVector) {
    HOME("Focus", Icons.Rounded.Home),
    APPS("Apps", Icons.Rounded.Apps),
    PARKING("Park", Icons.Rounded.Bookmark),
    INSIGHTS("Stats", Icons.Rounded.BarChart),
    SETTINGS("Tune", Icons.Rounded.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repo = (application as RukoApplication).repository

        setContent {
            val settings by repo.settingsFlow.collectAsState(initial = UserSettings())
            val stats by repo.observeTodayStats().collectAsState(initial = DailyStats())
            val trackedApps by repo.trackedAppsFlow.collectAsState(initial = emptyList())
            val thoughts by repo.parkedThoughtsFlow.collectAsState(initial = emptyList())
            val openThoughtsCount by repo.openThoughtsCountFlow.collectAsState(initial = 0)
            val recentEvents by repo.recentEventsFlow.collectAsState(initial = emptyList())

            RukoTheme(themeMode = settings.themeMode) {
                val context = LocalContext.current
                val scope = rememberCoroutineScope()
                val lifecycleOwner = LocalLifecycleOwner.current

                var currentTab by remember { mutableStateOf(RukoTab.HOME) }
                var installedApps by remember { mutableStateOf<List<InstalledAppInfo>>(emptyList()) }
                var accessibilityEnabled by remember { mutableStateOf(PermissionHelper.isAccessibilityEnabled(context)) }
                var overlayEnabled by remember { mutableStateOf(PermissionHelper.isOverlayEnabled(context)) }
                var notificationsEnabled by remember { mutableStateOf(PermissionHelper.isNotificationsEnabled(context)) }
                val hasInternetPerm = remember { PermissionHelper.hasInternetPermissionInManifest(context) }

                // Refresh live permission state whenever user returns from Android Settings
                DisposableEffect(lifecycleOwner) {
                    val observer = LifecycleEventObserver { _, event ->
                        if (event == Lifecycle.Event.ON_RESUME) {
                            accessibilityEnabled = PermissionHelper.isAccessibilityEnabled(context)
                            overlayEnabled = PermissionHelper.isOverlayEnabled(context)
                            notificationsEnabled = PermissionHelper.isNotificationsEnabled(context)
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
                }

                LaunchedEffect(Unit) {
                    installedApps = repo.getInstalledLaunchableApps()
                }

                // Runtime permission launcher for Android 13+ notifications
                val notifPermissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestPermission()
                ) { granted ->
                    notificationsEnabled = granted
                }

                // Storage Access Framework local exporters (no storage permission required!)
                val dateSlug = remember { SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date()) }

                val exportMarkdownLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("text/markdown")
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val events = repo.getAllEventsOnce()
                            val allThoughts = repo.getAllThoughtsOnce()
                            val sessions = repo.getAllSessionsOnce()
                            val md = LocalExporter.toMarkdown(stats, events, allThoughts, sessions)
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(md.toByteArray(Charsets.UTF_8))
                            }
                            Toast.makeText(context, "Saved Markdown receipt locally!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                val exportJsonLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.CreateDocument("application/json")
                ) { uri ->
                    if (uri != null) {
                        scope.launch {
                            val events = repo.getAllEventsOnce()
                            val allThoughts = repo.getAllThoughtsOnce()
                            val sessions = repo.getAllSessionsOnce()
                            val json = LocalExporter.toJson(stats, events, allThoughts, sessions)
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(json.toByteArray(Charsets.UTF_8))
                            }
                            Toast.makeText(context, "Saved JSON export locally!", Toast.LENGTH_SHORT).show()
                        }
                    }
                }

                val openPreviewGate: () -> Unit = {
                    val intent = Intent(context, GateActivity::class.java).apply {
                        putExtra(GateActivity.EXTRA_PACKAGE_NAME, "com.instagram.android")
                        putExtra(GateActivity.EXTRA_APP_NAME, "Instagram")
                        putExtra(GateActivity.EXTRA_IS_PREVIEW, true)
                    }
                    context.startActivity(intent)
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                ) {
                    Crossfade(targetState = currentTab, label = "tabCrossfade") { tab ->
                        when (tab) {
                            RukoTab.HOME -> HomeScreen(
                                settings = settings,
                                stats = stats,
                                trackedCount = trackedApps.count { it.enabled },
                                openThoughtsCount = openThoughtsCount,
                                accessibilityEnabled = accessibilityEnabled,
                                onStartFocus = { goal, min ->
                                    scope.launch { repo.startFocusSession(goal, min) }
                                },
                                onEndFocus = {
                                    scope.launch { repo.endFocusSession() }
                                },
                                onAddThought = { text ->
                                    scope.launch {
                                        repo.addParkedThought(text)
                                        Toast.makeText(context, "Parked for later!", Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onPreviewGate = openPreviewGate,
                                onOpenSettings = { currentTab = RukoTab.SETTINGS },
                                onOpenApps = { currentTab = RukoTab.APPS }
                            )

                            RukoTab.APPS -> AppsScreen(
                                installedApps = installedApps,
                                trackedApps = trackedApps,
                                onToggleApp = { pkg, name, tracked ->
                                    scope.launch { repo.setAppTracked(pkg, name, tracked) }
                                }
                            )

                            RukoTab.PARKING -> ParkingLotScreen(
                                thoughts = thoughts,
                                onAddThought = { text ->
                                    scope.launch { repo.addParkedThought(text) }
                                },
                                onToggleDone = { thought ->
                                    scope.launch { repo.toggleThoughtDone(thought) }
                                },
                                onDeleteThought = { thought ->
                                    scope.launch { repo.deleteThought(thought) }
                                }
                            )

                            RukoTab.INSIGHTS -> InsightsScreen(
                                stats = stats,
                                recentEvents = recentEvents,
                                onExportMarkdown = {
                                    exportMarkdownLauncher.launch("ruko-receipt-$dateSlug.md")
                                },
                                onExportJson = {
                                    exportJsonLauncher.launch("ruko-data-$dateSlug.json")
                                }
                            )

                            RukoTab.SETTINGS -> SettingsScreen(
                                settings = settings,
                                accessibilityEnabled = accessibilityEnabled,
                                overlayEnabled = overlayEnabled,
                                notificationsEnabled = notificationsEnabled,
                                hasInternetPermission = hasInternetPerm,
                                onToggleMaster = { enabled ->
                                    scope.launch { repo.prefs.setMasterEnabled(enabled) }
                                },
                                onChangeBasePause = { sec ->
                                    scope.launch { repo.prefs.setBasePauseSeconds(sec) }
                                },
                                onChangeRoastLevel = { level ->
                                    scope.launch { repo.prefs.setRoastLevel(level) }
                                },
                                onChangeThemeMode = { mode ->
                                    scope.launch { repo.prefs.setThemeMode(mode) }
                                },
                                onOpenAccessibility = { PermissionHelper.openAccessibilitySettings(context) },
                                onOpenOverlay = { PermissionHelper.openOverlaySettings(context) },
                                onRequestNotifications = {
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                        notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                    }
                                },
                                onPreviewGate = openPreviewGate,
                                onClearHistory = {
                                    scope.launch {
                                        repo.clearGateHistory()
                                        Toast.makeText(context, "Local history cleared", Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        }
                    }

                    // Floating pill bottom navigation bar (Apple / Samsung One UI 7 inspired)
                    FloatingBottomBar(
                        currentTab = currentTab,
                        onSelectTab = { currentTab = it },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingBottomBar(
    currentTab: RukoTab,
    onSelectTab: (RukoTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)),
        shadowElevation = 10.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            RukoTab.entries.forEach { tab ->
                val selected = tab == currentTab
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(24.dp))
                        .background(
                            if (selected) RukoBlue.copy(alpha = 0.14f) else Color.Transparent
                        )
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onSelectTab(tab) }
                        .padding(vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = if (selected) RukoBlue else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = tab.label,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.sp
                        ),
                        color = if (selected) RukoBlue else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
