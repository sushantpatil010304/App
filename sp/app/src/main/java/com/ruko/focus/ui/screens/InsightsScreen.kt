package com.ruko.focus.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ruko.focus.data.db.GateEventEntity
import com.ruko.focus.data.repository.DailyStats
import com.ruko.focus.ui.components.OneUiCard
import com.ruko.focus.ui.components.StatTile
import com.ruko.focus.ui.theme.RukoBlue
import com.ruko.focus.ui.theme.RukoCoral
import com.ruko.focus.ui.theme.RukoEmerald
import com.ruko.focus.ui.theme.RukoSaffron
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun InsightsScreen(
    stats: DailyStats,
    recentEvents: List<GateEventEntity>,
    onExportMarkdown: () -> Unit,
    onExportJson: () -> Unit,
    modifier: Modifier = Modifier
) {
    val timeFmt = remember { SimpleDateFormat("h:mm a", Locale.getDefault()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Insights",
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Today's local receipt · Computed privately on your phone.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Summary 2x2 grid (minimal & scannable)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatTile(
                title = "Urges Paused",
                value = "${stats.urgesPaused}",
                accentColor = RukoBlue,
                modifier = Modifier.weight(1f)
            )
            StatTile(
                title = "Resisted",
                value = "${stats.resistedCount}",
                subtitle = "${stats.openedCount} opened",
                accentColor = RukoEmerald,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        OneUiCard {
            Text(
                text = "DAILY CHAI RECEIPT",
                style = MaterialTheme.typography.labelSmall,
                color = RukoSaffron
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "~${stats.estimatedMinutesSaved} min saved today",
                style = MaterialTheme.typography.headlineMedium,
                color = RukoEmerald
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stats.receiptLine,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Top Distracting App + Peak Urge Hour
        OneUiCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = RukoCoral)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Top Distracting App",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stats.topAppName?.let { "$it (${stats.topAppCount} pauses)" } ?: "None yet today",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = RukoBlue)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = "Peak Urge Hour",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stats.peakHourLabel ?: "No pattern yet",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        if (stats.intentBreakdown.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            OneUiCard {
                Text(
                    text = "TOP REASONS YOU GAVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                val maxVal = stats.intentBreakdown.maxOf { it.second }.coerceAtLeast(1)
                stats.intentBreakdown.forEach { (chip, count) ->
                    Column(modifier = Modifier.padding(vertical = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(chip, style = MaterialTheme.typography.bodyMedium)
                            Text("$count", style = MaterialTheme.typography.labelLarge, color = RukoBlue)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(50))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(count.toFloat() / maxVal.toFloat())
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(RukoBlue)
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Local Export Card (JSON / Markdown via Android Storage Access Framework)
        OneUiCard {
            Text(
                text = "LOCAL EXPORT",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Your logs belong to you. Save a copy right on your phone.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onExportMarkdown,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RukoBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Markdown", fontWeight = FontWeight.SemiBold)
                }
                OutlinedButton(
                    onClick = onExportJson,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Code, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("JSON", fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (recentEvents.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            OneUiCard {
                Text(
                    text = "RECENT GATE ACTIVITY",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                recentEvents.take(12).forEach { event ->
                    val badgeColor = when (event.action) {
                        "RESISTED", "PARKED_AND_LEFT" -> RukoEmerald
                        else -> RukoSaffron
                    }
                    val actionLabel = when (event.action) {
                        "RESISTED" -> "Closed"
                        "PARKED_AND_LEFT" -> "Parked & left"
                        else -> "Opened (${event.passMinutes ?: 5}m)"
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${event.appName} · #${event.attemptNumber}",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = buildString {
                                    append(timeFmt.format(Date(event.timestampMillis)))
                                    event.intentChip?.let { append(" · $it") }
                                },
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(badgeColor.copy(alpha = 0.14f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = actionLabel,
                                style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 0.sp),
                                color = badgeColor
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(110.dp))
    }
}
