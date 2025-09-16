package com.lexidiary.app.data.repo.impl

import com.lexidiary.app.data.db.dao.DiaryDao
import com.lexidiary.app.data.db.entities.Diary
import com.lexidiary.app.data.repo.DiaryRepository
import kotlinx.coroutines.flow.Flow

/**
 * Implementation of DiaryRepository.
 * 
 * Provides concrete implementation for diary operations using Room DAO.
 */
class DiaryRepositoryImpl(
    private val diaryDao: DiaryDao
) : DiaryRepository {
    
    override fun getAllDiaries(): Flow<List<Diary>> = diaryDao.getAllDiaries()
    
    override fun getAllEntries(): kotlinx.coroutines.flow.Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>> {
        return diaryDao.getAllEntries()
    }
    
    override suspend fun getDiaryById(id: Long): Diary? = diaryDao.getDiaryById(id)
    
    override suspend fun createDiary(name: String, color: Long): Long {
        val diary = Diary(
            name = name,
            color = color
        )
        return diaryDao.insertDiary(diary)
    }
    
    override suspend fun updateDiary(diary: Diary) = diaryDao.updateDiary(diary)
    
    override suspend fun renameDiary(id: Long, newName: String) = diaryDao.renameDiary(id, newName)
    
    override suspend fun deleteDiary(diary: Diary) = diaryDao.deleteDiary(diary)
    
    override suspend fun deleteDiaryById(id: Long) = diaryDao.deleteDiaryById(id)
    
    override suspend fun getEntryCountForDiary(diaryId: Long): Int = diaryDao.getEntryCountForDiary(diaryId)
    
    override suspend fun getDiaryCount(): Int = diaryDao.getDiaryCount()
    
    private suspend fun deleteEntryByIdWithResult(id: Long): Result<Boolean> {
        return try {
            diaryDao.deleteEntryById(id)
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    // Helper method to create an entry with a Result wrapper
    private suspend fun createEntryWithResult(diaryId: Long, mood: String?, content: String, audioPath: String?): Result<Long> {
        return try {
            val id = createEntry(diaryId, mood, content, audioPath)
            Result.success(id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun createEntry(diaryId: Long, mood: String?, content: String, audioPath: String?): Long {
        // Create a new DiaryEntry and insert it
        val entry = com.lexidiary.app.data.db.entities.DiaryEntry(
            diaryId = diaryId,
            createdAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis(),
            mood = mood,
            transcription = content,
            audioFilePath = audioPath
        )
        return diaryDao.insertEntry(entry)
    }
    
    override suspend fun updateEntry(entry: com.lexidiary.app.data.db.entities.DiaryEntry) {
        diaryDao.updateEntry(entry)
    }
    
    override fun getEntriesByDiary(diaryId: Long): kotlinx.coroutines.flow.Flow<List<com.lexidiary.app.data.db.entities.DiaryEntry>> {
        return diaryDao.getEntriesByDiary(diaryId)
    }
    
    override suspend fun getEntryById(id: Long): com.lexidiary.app.data.db.entities.DiaryEntry? {
        return diaryDao.getEntryById(id)
    }
    
    override suspend fun deleteEntryById(id: Long) {
        deleteEntryByIdWithResult(id).getOrThrow()
    }
}

