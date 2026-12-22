package com.ruko.focus.data.db

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TrackedAppDao {
    @Query("SELECT * FROM tracked_apps ORDER BY appName ASC")
    fun observeAll(): Flow<List<TrackedAppEntity>>

    @Query("SELECT * FROM tracked_apps WHERE enabled = 1")
    fun observeEnabled(): Flow<List<TrackedAppEntity>>

    @Query("SELECT * FROM tracked_apps WHERE enabled = 1")
    suspend fun getEnabledOnce(): List<TrackedAppEntity>

    @Query("SELECT * FROM tracked_apps WHERE packageName = :pkg LIMIT 1")
    suspend fun getByPackage(pkg: String): TrackedAppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(app: TrackedAppEntity)

    @Query("DELETE FROM tracked_apps WHERE packageName = :pkg")
    suspend fun deleteByPackage(pkg: String)
}

@Dao
interface GateEventDao {
    @Query("SELECT * FROM gate_events WHERE timestampMillis >= :startMillis ORDER BY timestampMillis DESC")
    fun observeSince(startMillis: Long): Flow<List<GateEventEntity>>

    @Query("SELECT * FROM gate_events ORDER BY timestampMillis DESC LIMIT :limit")
    fun observeRecent(limit: Int = 50): Flow<List<GateEventEntity>>

    @Query("SELECT * FROM gate_events ORDER BY timestampMillis DESC")
    suspend fun getAllOnce(): List<GateEventEntity>

    @Query("SELECT COUNT(*) FROM gate_events WHERE packageName = :pkg AND timestampMillis >= :sinceMillis")
    suspend fun countRecentAttempts(pkg: String, sinceMillis: Long): Int

    @Insert
    suspend fun insert(event: GateEventEntity): Long

    @Query("DELETE FROM gate_events")
    suspend fun clearAll()
}

@Dao
interface ParkedThoughtDao {
    @Query("SELECT * FROM parked_thoughts ORDER BY isDone ASC, createdAtMillis DESC")
    fun observeAll(): Flow<List<ParkedThoughtEntity>>

    @Query("SELECT COUNT(*) FROM parked_thoughts WHERE isDone = 0")
    fun observeOpenCount(): Flow<Int>

    @Query("SELECT * FROM parked_thoughts ORDER BY createdAtMillis DESC")
    suspend fun getAllOnce(): List<ParkedThoughtEntity>

    @Insert
    suspend fun insert(thought: ParkedThoughtEntity): Long

    @Update
    suspend fun update(thought: ParkedThoughtEntity)

    @Delete
    suspend fun delete(thought: ParkedThoughtEntity)
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC LIMIT 30")
    fun observeRecent(): Flow<List<FocusSessionEntity>>

    @Query("SELECT * FROM focus_sessions WHERE endedAtMillis IS NULL ORDER BY startedAtMillis DESC LIMIT 1")
    suspend fun getActiveOnce(): FocusSessionEntity?

    @Query("SELECT * FROM focus_sessions ORDER BY startedAtMillis DESC")
    suspend fun getAllOnce(): List<FocusSessionEntity>

    @Insert
    suspend fun insert(session: FocusSessionEntity): Long

    @Query("UPDATE focus_sessions SET endedAtMillis = :endMillis WHERE id = :id")
    suspend fun endSession(id: Long, endMillis: Long)
}
