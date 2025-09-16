package com.lexidiary.app.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for diary entries.
 * 
 * Provides methods to interact with the diary entries table in the Room database.
 * All operations are asynchronous and use Kotlin coroutines.
 */
@Dao
interface DiaryEntryDao {
    
    /**
     * Get all diary entries ordered by timestamp (newest first)
     */
    @Query("SELECT * FROM diary_entries ORDER BY timestamp DESC")
    fun getAllEntries(): Flow<List<DiaryEntry>>
    
    /**
     * Get a specific diary entry by its ID
     */
    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): DiaryEntry?
    
    /**
     * Insert a new diary entry
     */
    @Insert
    suspend fun insertEntry(entry: DiaryEntry): Long
    
    /**
     * Update an existing diary entry
     */
    @Update
    suspend fun updateEntry(entry: DiaryEntry)
    
    /**
     * Delete a diary entry
     */
    @Delete
    suspend fun deleteEntry(entry: DiaryEntry)
    
    /**
     * Delete a diary entry by ID
     */
    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
    
    /**
     * Get the total count of diary entries
     */
    @Query("SELECT COUNT(*) FROM diary_entries")
    suspend fun getEntryCount(): Int

    @Query("SELECT * FROM diary_entries WHERE isSynced = 0 ORDER BY lastModified ASC")
    suspend fun getPendingSyncEntries(): List<DiaryEntry>

    @Query("UPDATE diary_entries SET isSynced = :synced, serverId = :serverId, lastModified = :lastModified WHERE id = :id")
    suspend fun markSynced(id: Long, synced: Boolean, serverId: Long?, lastModified: java.time.LocalDateTime)
}
