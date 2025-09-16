package com.lexidiary.app.data.repo

import com.lexidiary.app.data.db.entities.Diary
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for diary operations.
 * 
 * Provides a clean API for managing diaries in the application.
 */
interface DiaryRepository {
    
    /**
     * Get all diaries as a Flow
     */
    fun getAllDiaries(): Flow<List<Diary>>
    
    /**
     * Get all entries as a Flow
     */
    fun getAllEntries(): kotlinx.coroutines.flow.Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>>
    
    /**
     * Get a specific diary by ID
     */
    suspend fun getDiaryById(id: Long): Diary?
    
    /**
     * Create a new diary
     */
    suspend fun createDiary(name: String, color: Long): Long
    
    /**
     * Update an existing diary
     */
    suspend fun updateDiary(diary: Diary)
    
    /**
     * Rename a diary
     */
    suspend fun renameDiary(id: Long, newName: String)
    
    /**
     * Delete a diary
     */
    suspend fun deleteDiary(diary: Diary)
    
    /**
     * Delete a diary by ID
     */
    suspend fun deleteDiaryById(id: Long)
    
    /**
     * Get the count of entries for a specific diary
     */
    suspend fun getEntryCountForDiary(diaryId: Long): Int
    
    /**
     * Get the total count of diaries
     */
    suspend fun getDiaryCount(): Int
    
    /**
     * Create a new entry
     */
    suspend fun createEntry(diaryId: Long, mood: String?, content: String, audioPath: String?): Long
    
    /**
     * Delete an entry by ID
     */
    suspend fun deleteEntryById(id: Long)
    
    /**
     * Update an entry
     */
    suspend fun updateEntry(entry: com.lexidiary.app.data.db.entities.DiaryEntry)
    
    /**
     * Get entries for a specific diary
     */
    fun getEntriesByDiary(diaryId: Long): kotlinx.coroutines.flow.Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>>
    
    /**
     * Get a specific entry by ID
     */
    suspend fun getEntryById(id: Long): com.lexidiary.app.data.db.entities.DiaryEntry?
}

