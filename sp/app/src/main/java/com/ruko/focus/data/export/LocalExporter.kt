package com.ruko.focus.data.export

import com.ruko.focus.data.db.FocusSessionEntity
import com.ruko.focus.data.db.GateEventEntity
import com.ruko.focus.data.db.ParkedThoughtEntity
import com.ruko.focus.data.repository.DailyStats
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object LocalExporter {

    private val isoFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    fun toMarkdown(
        stats: DailyStats,
        events: List<GateEventEntity>,
        thoughts: List<ParkedThoughtEntity>,
        sessions: List<FocusSessionEntity>
    ): String {
        val today = dateFormat.format(Date())
        return buildString {
            appendLine("# Ruko — Local Focus Receipt ($today)")
            appendLine()
            appendLine("> 100% on-device export. Zero cloud, zero telemetry.")
            appendLine()
            appendLine("## Today's Summary")
            appendLine("- **Urges Paused:** ${stats.urgesPaused}")
            appendLine("- **Resisted / Closed:** ${stats.resistedCount}")
            appendLine("- **Opened After Gate:** ${stats.openedCount}")
            appendLine("- **Estimated Time Saved:** ~${stats.estimatedMinutesSaved} min")
            appendLine("- **Top Distracting App:** ${stats.topAppName ?: "None"}")
            appendLine("- **Peak Urge Hour:** ${stats.peakHourLabel ?: "None"}")
            appendLine()
            appendLine("> ${stats.receiptLine}")
            appendLine()

            if (thoughts.isNotEmpty()) {
                appendLine("## Thought Parking Lot")
                thoughts.forEach { t ->
                    val check = if (t.isDone) "x" else " "
                    val src = t.sourceAppName?.let { " *(from $it)*" } ?: ""
                    appendLine("- [$check] ${t.text}$src")
                }
                appendLine()
            }

            if (sessions.isNotEmpty()) {
                appendLine("## Focus Sessions")
                sessions.take(20).forEach { s ->
                    val start = isoFormat.format(Date(s.startedAtMillis))
                    val dur = s.endedAtMillis?.let { "${((it - s.startedAtMillis) / 60000L).coerceAtLeast(1)} min" } ?: "active"
                    appendLine("- **$start** — ${s.goal.ifBlank { "Deep Work" }} ($dur)")
                }
                appendLine()
            }

            if (events.isNotEmpty()) {
                appendLine("## Recent Gate Events")
                events.take(40).forEach { e ->
                    val ts = isoFormat.format(Date(e.timestampMillis))
                    val intent = e.intentChip?.let { " | intent: $it" } ?: ""
                    val note = e.intentNote?.takeIf { it.isNotBlank() }?.let { " (\"$it\")" } ?: ""
                    appendLine("- `$ts` — **${e.appName}** [#${e.attemptNumber}, ${e.pauseSeconds}s] → **${e.action}**$intent$note")
                }
            }
        }
    }

    fun toJson(
        stats: DailyStats,
        events: List<GateEventEntity>,
        thoughts: List<ParkedThoughtEntity>,
        sessions: List<FocusSessionEntity>
    ): String {
        val root = JSONObject().apply {
            put("app", "Ruko")
            put("exportedAt", isoFormat.format(Date()))
            put("privacy", "100% on-device (0 network permissions)")
            put("dailySummary", JSONObject().apply {
                put("urgesPaused", stats.urgesPaused)
                put("resistedCount", stats.resistedCount)
                put("openedCount", stats.openedCount)
                put("estimatedMinutesSaved", stats.estimatedMinutesSaved)
                put("topAppName", stats.topAppName ?: JSONObject.NULL)
                put("peakHourLabel", stats.peakHourLabel ?: JSONObject.NULL)
                put("receiptLine", stats.receiptLine)
            })
            put("gateEvents", JSONArray().apply {
                events.forEach { e ->
                    put(JSONObject().apply {
                        put("timestamp", isoFormat.format(Date(e.timestampMillis)))
                        put("packageName", e.packageName)
                        put("appName", e.appName)
                        put("attemptNumber", e.attemptNumber)
                        put("pauseSeconds", e.pauseSeconds)
                        put("duringFocusSession", e.duringFocusSession)
                        put("action", e.action)
                        put("intentChip", e.intentChip ?: JSONObject.NULL)
                        put("intentNote", e.intentNote ?: JSONObject.NULL)
                        put("passMinutes", e.passMinutes ?: JSONObject.NULL)
                    })
                }
            })
            put("parkedThoughts", JSONArray().apply {
                thoughts.forEach { t ->
                    put(JSONObject().apply {
                        put("text", t.text)
                        put("sourceAppName", t.sourceAppName ?: JSONObject.NULL)
                        put("createdAt", isoFormat.format(Date(t.createdAtMillis)))
                        put("isDone", t.isDone)
                    })
                }
            })
            put("focusSessions", JSONArray().apply {
                sessions.forEach { s ->
                    put(JSONObject().apply {
                        put("goal", s.goal)
                        put("startedAt", isoFormat.format(Date(s.startedAtMillis)))
                        put("endedAt", s.endedAtMillis?.let { isoFormat.format(Date(it)) } ?: JSONObject.NULL)
                        put("plannedMinutes", s.plannedMinutes ?: JSONObject.NULL)
                    })
                }
            })
        }
        return root.toString(2)
    }
}
