package com.lexidiary.app.data.repo

import com.lexidiary.app.data.db.entities.DiaryEntry
import com.lexidiary.app.data.db.entities.EntryBlock
import com.lexidiary.app.data.db.entities.EntityLink
import com.lexidiary.app.data.db.entities.BlockType
import com.lexidiary.app.data.db.entities.EntityType
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for entry and block operations.
 * 
 * Provides a clean API for managing diary entries, blocks, and entities in the application.
 */
interface EntryRepository {
    
    // Entry operations
    
    /**
     * Get all entries as a Flow
     */
    fun getAllEntries(): Flow<List<DiaryEntry>>
    
    /**
     * Get entries for a specific diary
     */
    fun getEntriesByDiary(diaryId: Long): Flow<List<DiaryEntry>>
    
    /**
     * Get a specific entry by ID
     */
    suspend fun getEntryById(id: Long): DiaryEntry?
    
    /**
     * Get entries within a date range
     */
    suspend fun getEntriesByDateRange(startTime: Long, endTime: Long): List<DiaryEntry>
    
    /**
     * Get entries for a specific diary within a date range
     */
    suspend fun getEntriesByDiaryAndDateRange(diaryId: Long, startTime: Long, endTime: Long): List<DiaryEntry>
    
    /**
     * Get entries that are pending sync
     */
    suspend fun getPendingSyncEntries(): List<DiaryEntry>
    
    /**
     * Search entries using FTS
     */
    suspend fun searchEntries(query: String): List<DiaryEntry>
    
    /**
     * Search entries in a specific diary using FTS
     */
    suspend fun searchEntriesInDiary(diaryId: Long, query: String): List<DiaryEntry>
    
    /**
     * Create a new entry
     */
    suspend fun createEntry(diaryId: Long, mood: String? = null): Long
    
    /**
     * Update an existing entry
     */
    suspend fun updateEntry(entry: DiaryEntry)
    
    /**
     * Delete an entry
     */
    suspend fun deleteEntry(entry: DiaryEntry)
    
    /**
     * Delete an entry by ID
     */
    suspend fun deleteEntryById(id: Long)
    
    /**
     * Update entry transcription
     */
    suspend fun updateEntryTranscription(entryId: Long, transcription: String)
    
    /**
     * Mark an entry as synced
     */
    suspend fun markEntrySynced(id: Long, synced: Boolean, serverId: String?)
    
    // Block operations
    
    /**
     * Get all blocks for a specific entry
     */
    suspend fun getBlocksByEntry(entryId: Long): List<EntryBlock>
    
    /**
     * Get a specific block by ID
     */
    suspend fun getBlockById(id: Long): EntryBlock?
    
    /**
     * Add a text block to an entry
     */
    suspend fun addTextBlock(entryId: Long, text: String): Long
    
    /**
     * Add a media block to an entry
     */
    suspend fun addMediaBlock(entryId: Long, type: BlockType, mediaPath: String): Long
    
    /**
     * Update a block
     */
    suspend fun updateBlock(block: EntryBlock)
    
    /**
     * Delete a block
     */
    suspend fun deleteBlock(block: EntryBlock)
    
    /**
     * Delete a block by ID
     */
    suspend fun deleteBlockById(id: Long)
    
    /**
     * Reorder blocks for a specific entry
     */
    suspend fun reorderBlocks(entryId: Long, newOrder: List<Long>)
    
    // Entity operations
    
    /**
     * Get all entities for a specific entry
     */
    suspend fun getEntitiesByEntry(entryId: Long): List<EntityLink>
    
    /**
     * Query entities by name
     */
    suspend fun queryEntitiesByName(name: String): List<EntityLink>
    
    /**
     * Query entities by type
     */
    suspend fun queryEntitiesByType(type: EntityType): List<EntityLink>
    
    /**
     * Query entities by name and type
     */
    suspend fun queryEntitiesByNameAndType(name: String, type: EntityType): List<EntityLink>
    
    /**
     * Upsert entities for a specific entry
     */
    suspend fun upsertEntitiesForEntry(entryId: Long, entities: List<EntityLink>)
    
    /**
     * Get all unique entity names
     */
    suspend fun getAllEntityNames(): List<String>
    
    /**
     * Get all unique entity names by type
     */
    suspend fun getEntityNamesByType(type: EntityType): List<String>
}

