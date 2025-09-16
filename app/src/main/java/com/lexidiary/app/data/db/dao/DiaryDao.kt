package com.lexidiary.app.data.db.dao

import androidx.room.*
import com.lexidiary.app.data.db.entities.Diary
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for diary operations.
 * 
 * Provides methods to interact with the diaries table in the Room database.
 */
@Dao
interface DiaryDao {
    
    /**
     * Get all diaries ordered by creation date (newest first)
     */
    @Query("SELECT * FROM diaries ORDER BY createdAt DESC")
    fun getAllDiaries(): Flow<List<Diary>>
    
    /**
     * Get a specific diary by its ID
     */
    @Query("SELECT * FROM diaries WHERE id = :id")
    suspend fun getDiaryById(id: Long): Diary?
    
    /**
     * Create a new diary
     */
    @Insert
    suspend fun insertDiary(diary: Diary): Long
    
    /**
     * Update an existing diary
     */
    @Update
    suspend fun updateDiary(diary: Diary)
    
    /**
     * Delete a diary
     */
    @Delete
    suspend fun deleteDiary(diary: Diary)
    
    /**
     * Delete a diary by ID
     */
    @Query("DELETE FROM diaries WHERE id = :id")
    suspend fun deleteDiaryById(id: Long)
    
    /**
     * Get all entries ordered by timestamp (newest first)
     */
    @Query("SELECT * FROM diary_entries ORDER BY createdAt DESC")
    fun getAllEntries(): Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>>
    
    /**
     * Insert a new entry
     */
    @Insert
    suspend fun insertEntry(entry: com.lexidiary.app.data.db.entities.DiaryEntry): Long
    
    /**
     * Delete an entry by ID
     */
    @Query("DELETE FROM diary_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)
    
    /**
     * Rename a diary
     */
    @Query("UPDATE diaries SET name = :newName WHERE id = :id")
    suspend fun renameDiary(id: Long, newName: String)
    
    /**
     * Get the count of entries for a specific diary
     */
    @Query("SELECT COUNT(*) FROM diary_entries WHERE diaryId = :diaryId")
    suspend fun getEntryCountForDiary(diaryId: Long): Int
    
    /**
     * Get the total count of diaries
     */
    @Query("SELECT COUNT(*) FROM diaries")
    suspend fun getDiaryCount(): Int
    
    /**
     * Update an entry
     */
    @Update
    suspend fun updateEntry(entry: com.lexidiary.app.data.db.entities.DiaryEntry)
    
    /**
     * Get entries for a specific diary
     */
    @Query("SELECT * FROM diary_entries WHERE diaryId = :diaryId ORDER BY createdAt DESC")
    fun getEntriesByDiary(diaryId: Long): Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>>
    
    /**
     * Get a specific entry by ID
     */
    @Query("SELECT * FROM diary_entries WHERE id = :id")
    suspend fun getEntryById(id: Long): com.lexidiary.app.data.db.entities.DiaryEntry?
}

