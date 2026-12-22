package com.ruko.focus.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ruko.focus.data.memes.RoastEngine
import com.ruko.focus.data.prefs.UserSettings
import com.ruko.focus.data.repository.DailyStats
import com.ruko.focus.ui.components.OneUiCard
import com.ruko.focus.ui.components.StatTile
import com.ruko.focus.ui.theme.RukoBlue
import com.ruko.focus.ui.theme.RukoEmerald
import com.ruko.focus.ui.theme.RukoSaffron
import kotlinx.coroutines.delay
import java.util.Calendar

@Composable
fun HomeScreen(
    settings: UserSettings,
    stats: DailyStats,
    trackedCount: Int,
    openThoughtsCount: Int,
    accessibilityEnabled: Boolean,
    onStartFocus: (String, Int) -> Unit,
    onEndFocus: () -> Unit,
    onAddThought: (String) -> Unit,
    onPreviewGate: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenApps: () -> Unit,
    modifier: Modifier = Modifier
) {
    var goalInput by remember { mutableStateOf("") }
    var selectedDuration by remember { mutableIntStateOf(25) } // 0 = open flow
    var quickThought by remember { mutableStateOf("") }
    var elapsedSec by remember { mutableLongStateOf(0L) }

    LaunchedEffect(settings.focusSessionActive, settings.focusSessionStartedAt) {
        if (settings.focusSessionActive && settings.focusSessionStartedAt > 0L) {
            while (true) {
                elapsedSec = ((System.currentTimeMillis() - settings.focusSessionStartedAt) / 1000L).coerceAtLeast(0L)
                delay(1000L)
            }
        } else {
            elapsedSec = 0L
        }
    }

    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Subah bakhair ☀️"
            in 12..16 -> "Namaste, focus mode? ☕"
            in 17..20 -> "Shaam ka final sprint 🎯"
            else -> "Late night grind 🦉"
        }
    }

    val dailyMeme = remember(settings.roastLevel) {
        RoastEngine.pickMeme(
            level = settings.roastLevel,
            attemptNumber = 1,
            appName = "Instagram",
            focusSessionActive = false,
            focusGoal = "",
            seed = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // One UI generous header
        Text(
            text = greeting,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Ruko",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )

            // Live status pill
            val isGuarding = accessibilityEnabled && settings.masterEnabled && trackedCount > 0
            Surface(
                onClick = if (!accessibilityEnabled) onOpenSettings else onOpenApps,
                shape = RoundedCornerShape(50),
                color = if (isGuarding) RukoEmerald.copy(alpha = 0.14f) else RukoSaffron.copy(alpha = 0.15f),
                border = BorderStroke(
                    0.8.dp,
                    if (isGuarding) RukoEmerald.copy(alpha = 0.4f) else RukoSaffron.copy(alpha = 0.45f)
                )
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (isGuarding) RukoEmerald else RukoSaffron)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            !accessibilityEnabled -> "Enable Gate"
                            !settings.masterEnabled -> "Paused"
                            trackedCount == 0 -> "Pick Apps"
                            else -> "Guarding $trackedCount"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isGuarding) RukoEmerald else RukoSaffron
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Setup prompt card if Accessibility isn't active yet
        AnimatedVisibility(visible = !accessibilityEnabled) {
            OneUiCard(
                containerColor = RukoSaffron.copy(alpha = 0.10f),
                borderColor = RukoSaffron.copy(alpha = 0.35f),
                onClick = onOpenSettings,
                modifier = Modifier.padding(bottom = 14.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = RukoSaffron,
                        modifier = Modifier.size(26.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "One quick step to activate",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Enable Ruko Focus Gate in Accessibility so it can pause distracting apps instantly.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Hero Focus Session Card (Apple / One UI smooth gradient tint)
        val focusAccent = if (settings.focusSessionActive) RukoEmerald else RukoBlue
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, focusAccent.copy(alpha = 0.25f))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                focusAccent.copy(alpha = 0.16f),
                                Color.Transparent
                            )
                        )
                    )
                    .padding(20.dp)
            ) {
                if (settings.focusSessionActive) {
                    val mins = elapsedSec / 60L
                    val secs = elapsedSec % 60L
                    val plannedLabel = if (settings.focusSessionPlannedMinutes > 0) {
                        "/ ${settings.focusSessionPlannedMinutes}m"
                    } else {
                        "Open Flow"
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = RukoEmerald,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "FOCUS SESSION ACTIVE · STRICTER GATE",
                                style = MaterialTheme.typography.labelSmall,
                                color = RukoEmerald
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = settings.focusSessionGoal.ifBlank { "Deep Work" },
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            Text(
                                text = String.format("%02d:%02d", mins, secs),
                                style = MaterialTheme.typography.displaySmall.copy(
                                    fontSize = 38.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = RukoEmerald
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = plannedLabel,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onEndFocus,
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("End Focus Session", fontWeight = FontWeight.SemiBold)
                        }
                    }
                } else {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Bolt,
                                contentDescription = null,
                                tint = RukoBlue,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "FOCUS SESSION",
                                style = MaterialTheme.typography.labelSmall,
                                color = RukoBlue
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Kya niptana hai abhi?",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = goalInput,
                            onValueChange = { goalInput = it },
                            placeholder = {
                                Text("e.g. Finish DSA sheet, Reply to client...")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(18.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RukoBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                                focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
                                unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf(25 to "25m", 45 to "45m", 60 to "60m", 0 to "Flow").forEach { (min, label) ->
                                val selected = selectedDuration == min
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(
                                            if (selected) RukoBlue else MaterialTheme.colorScheme.surfaceVariant
                                        )
                                        .clickable { selectedDuration = min }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Button(
                            onClick = {
                                onStartFocus(goalInput.ifBlank { "Deep Focus" }, selectedDuration)
                                goalInput = ""
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RukoBlue,
                                contentColor = Color.White
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Start Focus Session", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Today's Quick Receipt
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                title = "Urges Paused",
                value = "${stats.urgesPaused}",
                subtitle = "${stats.resistedCount} closed",
                accentColor = RukoBlue,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                title = "Time Saved",
                value = "~${stats.estimatedMinutesSaved}m",
                subtitle = "$openThoughtsCount parked",
                accentColor = RukoEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // 1-Line Thought Parking Lot Quick Capture
        OneUiCard {
            Text(
                text = "THOUGHT PARKING LOT",
                style = MaterialTheme.typography.labelSmall,
                color = RukoSaffron
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Dimag mein kuch aaya? Yahan park karo.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = quickThought,
                    onValueChange = { quickThought = it },
                    placeholder = { Text("Quick note for later...") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = {
                        if (quickThought.isNotBlank()) {
                            onAddThought(quickThought)
                            quickThought = ""
                        }
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(RukoSaffron)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Park thought",
                        tint = Color.Black
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Live Preview of Hinglish Friction Gate
        OneUiCard(onClick = onPreviewGate) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(dailyMeme.accentHex).copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PauseCircle,
                        contentDescription = null,
                        tint = Color(dailyMeme.accentHex),
                        modifier = Modifier.size(26.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Preview Friction Gate",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Test today's ${settings.roastLevel.label} Hinglish roast ${settings.roastLevel.emoji}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Subtle Zero-Network badge
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = RukoEmerald,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "100% On-Device · No Internet Permission",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    letterSpacing = 0.sp
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Spacer(modifier = Modifier.height(110.dp))
    }
}
