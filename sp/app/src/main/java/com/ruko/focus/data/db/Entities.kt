package com.ruko.focus.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracked_apps")
data class TrackedAppEntity(
    @PrimaryKey val packageName: String,
    val appName: String,
    val enabled: Boolean = true,
    val customBasePauseSec: Int? = null,
    val addedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "gate_events")
data class GateEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val packageName: String,
    val appName: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val attemptNumber: Int,
    val pauseSeconds: Int,
    val duringFocusSession: Boolean,
    val action: String, // "RESISTED" | "OPENED" | "PARKED_AND_LEFT"
    val intentChip: String? = null,
    val intentNote: String? = null,
    val passMinutes: Int? = null
)

@Entity(tableName = "parked_thoughts")
data class ParkedThoughtEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val text: String,
    val sourceAppName: String? = null,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val isDone: Boolean = false
)

@Entity(tableName = "focus_sessions")
data class FocusSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val goal: String,
    val startedAtMillis: Long,
    val endedAtMillis: Long? = null,
    val plannedMinutes: Int? = null // null = open flow
)
