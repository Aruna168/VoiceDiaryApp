package com.lexidiary.app.data.db.dao

import androidx.room.*
import com.lexidiary.app.data.db.entities.DiaryEntry
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for diary entry operations.
 * 
 * Provides methods to interact with the diary_entries table in the Room database.
 */
@Dao
interface EntryDao {
    
    /**
     * Get all entries ordered by creation date (newest first)
     */
    @Query("SELECT * FROM diary_entries ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<DiaryEntry>>
    
    /**
     * Get entries for a specific diary
     */
    @Query("SELECT * FROM diary_entries WHERE diaryId = :diaryId ORDER BY createdAt DESC")
    fun getEntriesByDiary(diaryId: Long): Flow<List<DiaryEntry>>
    
    /**
     * Get a specific entry by its ID
     */
    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): DiaryEntry?
    
    /**
     * Get entries within a date range
     */
    @Query("SELECT * FROM diary_entries WHERE createdAt BETWEEN :startTime AND :endTime ORDER BY createdAt DESC")
    suspend fun getEntriesByDateRange(startTime: Long, endTime: Long): List<DiaryEntry>
    
    /**
     * Get entries for a specific diary within a date range
     */
    @Query("SELECT * FROM diary_entries WHERE diaryId = :diaryId AND createdAt BETWEEN :startTime AND :endTime ORDER BY createdAt DESC")
    suspend fun getEntriesByDiaryAndDateRange(diaryId: Long, startTime: Long, endTime: Long): List<DiaryEntry>
    
    /**
     * Get entries that are pending sync
     */
    @Query("SELECT * FROM diary_entries WHERE isSynced = 0 ORDER BY updatedAt ASC")
    suspend fun getPendingSyncEntries(): List<DiaryEntry>
    
    /**
     * Search entries using text matching (simplified without FTS)
     */
    @Query("SELECT * FROM diary_entries WHERE id IN (SELECT entryId FROM entry_blocks WHERE type = 'TEXT' AND text LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    suspend fun searchEntries(query: String): List<DiaryEntry>
    
    /**
     * Search entries in a specific diary using text matching (simplified without FTS)
     */
    @Query("SELECT * FROM diary_entries WHERE diaryId = :diaryId AND id IN (SELECT entryId FROM entry_blocks WHERE type = 'TEXT' AND text LIKE '%' || :query || '%') ORDER BY createdAt DESC")
    suspend fun searchEntriesInDiary(diaryId: Long, query: String): List<DiaryEntry>
    
    /**
     * Insert a new entry
     */
    @Insert
    suspend fun insertEntry(entry: DiaryEntry): Long
    
    /**
     * Update an existing entry
     */
    @Update
    suspend fun updateEntry(entry: DiaryEntry)
    
    /**
     * Delete an entry
     */
    @Delete
    suspend fun deleteEntry(entry: DiaryEntry)
    
    /**
     * Delete an entry by ID
     */
    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
    
    /**
     * Mark an entry as synced
     */
    @Query("UPDATE diary_entries SET isSynced = :synced, serverId = :serverId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun markSynced(id: Long, synced: Boolean, serverId: String?, updatedAt: Long)
    
    /**
     * Get the total count of entries
     */
    @Query("SELECT COUNT(*) FROM diary_entries")
    suspend fun getEntryCount(): Int
    
    /**
     * Get the count of entries for a specific diary
     */
    @Query("SELECT COUNT(*) FROM diary_entries WHERE diaryId = :diaryId")
    suspend fun getEntryCountForDiary(diaryId: Long): Int
}
