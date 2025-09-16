package com.lexidiary.app.data.repo.impl

import com.lexidiary.app.data.db.dao.BlockDao
import com.lexidiary.app.data.db.dao.EntityDao
import com.lexidiary.app.data.db.dao.EntryDao
import com.lexidiary.app.data.db.entities.*
import com.lexidiary.app.data.repo.EntryRepository
import kotlinx.coroutines.flow.Flow

/**
 * Implementation of EntryRepository.
 * 
 * Provides concrete implementation for entry, block, and entity operations using Room DAOs.
 */
class EntryRepositoryImpl(
    private val entryDao: EntryDao,
    private val blockDao: BlockDao,
    private val entityDao: EntityDao
) : EntryRepository {
    
    // Entry operations
    
    override fun getAllEntries(): Flow<List<DiaryEntry>> = entryDao.getAllEntries()
    
    override fun getEntriesByDiary(diaryId: Long): Flow<List<DiaryEntry>> = entryDao.getEntriesByDiary(diaryId)
    
    override suspend fun getEntryById(id: Long): DiaryEntry? = entryDao.getEntryById(id)
    
    override suspend fun getEntriesByDateRange(startTime: Long, endTime: Long): List<DiaryEntry> = 
        entryDao.getEntriesByDateRange(startTime, endTime)
    
    override suspend fun getEntriesByDiaryAndDateRange(diaryId: Long, startTime: Long, endTime: Long): List<DiaryEntry> = 
        entryDao.getEntriesByDiaryAndDateRange(diaryId, startTime, endTime)
    
    override suspend fun getPendingSyncEntries(): List<DiaryEntry> = entryDao.getPendingSyncEntries()
    
    override suspend fun searchEntries(query: String): List<DiaryEntry> = entryDao.searchEntries(query)
    
    override suspend fun searchEntriesInDiary(diaryId: Long, query: String): List<DiaryEntry> = 
        entryDao.searchEntriesInDiary(diaryId, query)
    
    override suspend fun createEntry(diaryId: Long, mood: String?): Long {
        val entry = DiaryEntry(
            diaryId = diaryId,
            mood = mood
        )
        return entryDao.insertEntry(entry)
    }
    
    override suspend fun updateEntry(entry: DiaryEntry) = entryDao.updateEntry(entry)
    
    override suspend fun updateEntryTranscription(entryId: Long, transcription: String) {
        val entry = entryDao.getEntryById(entryId)
        if (entry != null) {
            val updatedEntry = entry.copy(transcription = transcription)
            entryDao.updateEntry(updatedEntry)
        }
    }
    
    override suspend fun deleteEntry(entry: DiaryEntry) = entryDao.deleteEntry(entry)
    
    override suspend fun deleteEntryById(id: Long) = entryDao.deleteEntryById(id)
    
    override suspend fun markEntrySynced(id: Long, synced: Boolean, serverId: String?) = 
        entryDao.markSynced(id, synced, serverId, System.currentTimeMillis())
    
    // Block operations
    
    override suspend fun getBlocksByEntry(entryId: Long): List<EntryBlock> = blockDao.getBlocksByEntry(entryId)
    
    override suspend fun getBlockById(id: Long): EntryBlock? = blockDao.getBlockById(id)
    
    override suspend fun addTextBlock(entryId: Long, text: String): Long {
        val maxOrder = blockDao.getMaxOrderForEntry(entryId) ?: -1
        val block = EntryBlock(
            entryId = entryId,
            order = maxOrder + 1,
            type = BlockType.TEXT,
            text = text
        )
        return blockDao.insertBlock(block)
    }
    
    override suspend fun addMediaBlock(entryId: Long, type: BlockType, mediaPath: String): Long {
        val maxOrder = blockDao.getMaxOrderForEntry(entryId) ?: -1
        val block = EntryBlock(
            entryId = entryId,
            order = maxOrder + 1,
            type = type,
            mediaPath = mediaPath
        )
        return blockDao.insertBlock(block)
    }
    
    override suspend fun updateBlock(block: EntryBlock) = blockDao.updateBlock(block)
    
    override suspend fun deleteBlock(block: EntryBlock) = blockDao.deleteBlock(block)
    
    override suspend fun deleteBlockById(id: Long) = blockDao.deleteBlockById(id)
    
    override suspend fun reorderBlocks(entryId: Long, newOrder: List<Long>) = blockDao.reorderBlocks(entryId, newOrder)
    
    // Entity operations
    
    override suspend fun getEntitiesByEntry(entryId: Long): List<EntityLink> = entityDao.getEntitiesByEntry(entryId)
    
    override suspend fun queryEntitiesByName(name: String): List<EntityLink> = entityDao.queryEntitiesByName(name)
    
    override suspend fun queryEntitiesByType(type: EntityType): List<EntityLink> = entityDao.queryEntitiesByType(type)
    
    override suspend fun queryEntitiesByNameAndType(name: String, type: EntityType): List<EntityLink> = 
        entityDao.queryEntitiesByNameAndType(name, type)
    
    override suspend fun upsertEntitiesForEntry(entryId: Long, entities: List<EntityLink>) = 
        entityDao.upsertEntitiesForEntry(entryId, entities)
    
    override suspend fun getAllEntityNames(): List<String> = entityDao.getAllEntityNames()
    
    override suspend fun getEntityNamesByType(type: EntityType): List<String> = entityDao.getEntityNamesByType(type)
}

