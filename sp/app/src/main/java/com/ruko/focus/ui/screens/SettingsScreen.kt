package com.ruko.focus.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ruko.focus.data.memes.RoastEngine
import com.ruko.focus.data.prefs.RoastLevel
import com.ruko.focus.data.prefs.ThemeMode
import com.ruko.focus.data.prefs.UserSettings
import com.ruko.focus.ui.components.MemePosterCard
import com.ruko.focus.ui.components.OneUiCard
import com.ruko.focus.ui.theme.RukoBlue
import com.ruko.focus.ui.theme.RukoEmerald
import com.ruko.focus.ui.theme.RukoSaffron

@Composable
fun SettingsScreen(
    settings: UserSettings,
    accessibilityEnabled: Boolean,
    overlayEnabled: Boolean,
    notificationsEnabled: Boolean,
    hasInternetPermission: Boolean,
    onToggleMaster: (Boolean) -> Unit,
    onChangeBasePause: (Int) -> Unit,
    onChangeRoastLevel: (RoastLevel) -> Unit,
    onChangeThemeMode: (ThemeMode) -> Unit,
    onOpenAccessibility: () -> Unit,
    onOpenOverlay: () -> Unit,
    onRequestNotifications: () -> Unit,
    onPreviewGate: () -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    var previewSeed by remember { mutableIntStateOf(1) }
    val sampleMeme = remember(settings.roastLevel, previewSeed) {
        RoastEngine.pickMeme(
            level = settings.roastLevel,
            attemptNumber = ((previewSeed - 1) % 3) + 1,
            appName = "Instagram",
            focusSessionActive = false,
            focusGoal = "",
            seed = previewSeed
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Settings",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Trust-based controls. No harsh lockouts.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Master Pause Toggle
        OneUiCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Friction Gate Active",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Turn off anytime if you genuinely need a break.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = settings.masterEnabled,
                    onCheckedChange = onToggleMaster,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = RukoEmerald
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Roast Spice Level + Live Indian Meme Preview Card
        Text(
            text = "HINGLISH ROAST SPICE",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RoastLevel.entries.forEach { level ->
                val selected = settings.roastLevel == level
                Surface(
                    onClick = { onChangeRoastLevel(level) },
                    shape = RoundedCornerShape(20.dp),
                    color = if (selected) RukoSaffron.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        if (selected) 1.5.dp else 0.8.dp,
                        if (selected) RukoSaffron else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = level.emoji, style = MaterialTheme.typography.titleLarge)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = level.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) RukoSaffron else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Box {
            MemePosterCard(meme = sampleMeme, attemptBadge = "SAMPLE")
            IconButton(
                onClick = { previewSeed++ },
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 6.dp, end = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Refresh,
                    contentDescription = "Next meme",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Button(
            onClick = onPreviewGate,
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = RukoBlue,
                contentColor = Color.White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("Launch Live Gate Preview", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Base Pause Duration Slider
        OneUiCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Base pause timer",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${settings.basePauseSeconds}s",
                    style = MaterialTheme.typography.titleMedium,
                    color = RukoBlue
                )
            }
            Text(
                text = "Escalates automatically on retry: ${settings.basePauseSeconds}s → ${(settings.basePauseSeconds * 2).coerceAtMost(60)}s → ${(settings.basePauseSeconds * 4).coerceAtMost(60)}s",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Slider(
                value = settings.basePauseSeconds.toFloat(),
                onValueChange = { onChangeBasePause(it.toInt()) },
                valueRange = 5f..30f,
                steps = 4,
                colors = SliderDefaults.colors(thumbColor = RukoBlue, activeTrackColor = RukoBlue)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Permissions Health Checklist
        OneUiCard {
            Text(
                text = "ANDROID PERMISSIONS",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))

            PermissionRow(
                title = "Accessibility Service",
                subtitle = "Instant app launch detection (reads zero text)",
                enabled = accessibilityEnabled,
                onClick = onOpenAccessibility
            )
            Spacer(modifier = Modifier.height(10.dp))
            PermissionRow(
                title = "Display Over Other Apps",
                subtitle = "Optional reliability boost on One UI / MIUI",
                enabled = overlayEnabled,
                onClick = onOpenOverlay
            )
            Spacer(modifier = Modifier.height(10.dp))
            PermissionRow(
                title = "Notifications",
                subtitle = "Subtle nudge when a timed pass expires",
                enabled = notificationsEnabled,
                onClick = onRequestNotifications
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Theme Mode (Apple / One UI Light, Dark, System)
        OneUiCard {
            Text(
                text = "APPEARANCE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ThemeMode.entries.forEach { mode ->
                    val selected = settings.themeMode == mode
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (selected) RukoBlue else MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { onChangeThemeMode(mode) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Verified Privacy Shield
        OneUiCard(
            containerColor = RukoEmerald.copy(alpha = 0.08f),
            borderColor = RukoEmerald.copy(alpha = 0.35f)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (!hasInternetPermission) Icons.Rounded.VerifiedUser else Icons.Rounded.Shield,
                    contentDescription = null,
                    tint = RukoEmerald,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = if (!hasInternetPermission) {
                            "Verified: 0 Network Permissions"
                        } else {
                            "Local Storage Mode"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = RukoEmerald
                    )
                    Text(
                        text = "No INTERNET permission in AndroidManifest. Cloud backup disabled. Your habits literally cannot leave this device.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Surface(
            onClick = onClearHistory,
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier.padding(vertical = 14.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Clear Local Gate History",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(110.dp))
    }
}

@Composable
private fun PermissionRow(
    title: String,
    subtitle: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        if (enabled) {
            Icon(
                imageVector = Icons.Rounded.CheckCircle,
                contentDescription = "Enabled",
                tint = RukoEmerald
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.ChevronRight,
                contentDescription = "Enable",
                tint = RukoSaffron
            )
        }
    }
}
