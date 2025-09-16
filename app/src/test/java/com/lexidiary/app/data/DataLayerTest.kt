package com.lexidiary.app.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.lexidiary.app.data.db.AppDatabase
import com.lexidiary.app.data.db.entities.BlockType
import com.lexidiary.app.data.db.entities.EntityType
import com.lexidiary.app.data.repo.DiaryRepository
import com.lexidiary.app.data.repo.EntryRepository
import com.lexidiary.app.data.repo.impl.DiaryRepositoryImpl
import com.lexidiary.app.data.repo.impl.EntryRepositoryImpl
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Test class to verify the data layer functionality.
 * 
 * This test demonstrates:
 * 1. Creating diaries
 * 2. Creating entries with blocks
 * 3. Adding entities
 * 4. Searching entries
 */
@RunWith(AndroidJUnit4::class)
class DataLayerTest {
    
    private lateinit var database: AppDatabase
    private lateinit var diaryRepository: DiaryRepository
    private lateinit var entryRepository: EntryRepository
    
    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = AppDatabase.getDatabase(context)
        diaryRepository = DiaryRepositoryImpl(database.diaryDao())
        entryRepository = EntryRepositoryImpl(
            database.entryDao(),
            database.blockDao(),
            database.entityDao()
        )
    }
    
    @Test
    fun testCreateDiaryAndEntryWithBlocks() = runBlocking {
        // 1. Create a diary
        val diaryId = diaryRepository.createDiary("Test Diary", 0xFF6750A4.toLong())
        assertTrue("Diary should be created with valid ID", diaryId > 0)
        
        // 2. Create an entry
        val entryId = entryRepository.createEntry(diaryId, "Happy")
        assertTrue("Entry should be created with valid ID", entryId > 0)
        
        // 3. Add text blocks to the entry
        val block1Id = entryRepository.addTextBlock(entryId, "Today was a great day!")
        val block2Id = entryRepository.addTextBlock(entryId, "I went to the park with John.")
        val block3Id = entryRepository.addTextBlock(entryId, "The weather was perfect.")
        
        assertTrue("Text blocks should be created with valid IDs", 
            block1Id > 0 && block2Id > 0 && block3Id > 0)
        
        // 4. Verify blocks are retrieved in correct order
        val blocks = entryRepository.getBlocksByEntry(entryId)
        assertEquals("Should have 3 blocks", 3, blocks.size)
        assertEquals("First block should be text", BlockType.TEXT, blocks[0].type)
        assertEquals("First block should contain 'great day'", "Today was a great day!", blocks[0].text)
        
        // 5. Add entities
        val entities = listOf(
            com.lexidiary.app.data.db.entities.EntityLink(
                entryId = entryId,
                name = "John",
                type = EntityType.PERSON
            ),
            com.lexidiary.app.data.db.entities.EntityLink(
                entryId = entryId,
                name = "park",
                type = EntityType.PLACE
            ),
            com.lexidiary.app.data.db.entities.EntityLink(
                entryId = entryId,
                name = "weather",
                type = EntityType.TOPIC
            )
        )
        entryRepository.upsertEntitiesForEntry(entryId, entities)
        
        // 6. Verify entities are saved
        val savedEntities = entryRepository.getEntitiesByEntry(entryId)
        assertEquals("Should have 3 entities", 3, savedEntities.size)
        assertTrue("Should contain John", savedEntities.any { it.name == "John" && it.type == EntityType.PERSON })
        assertTrue("Should contain park", savedEntities.any { it.name == "park" && it.type == EntityType.PLACE })
        
        // 7. Test search functionality
        val searchResults = entryRepository.searchEntries("great")
        assertTrue("Search should find entry with 'great'", searchResults.isNotEmpty())
        assertTrue("Search result should contain our entry", searchResults.any { it.id == entryId })
        
        // 8. Test diary-specific search
        val diarySearchResults = entryRepository.searchEntriesInDiary(diaryId, "park")
        assertTrue("Diary search should find entry with 'park'", diarySearchResults.isNotEmpty())
        assertTrue("Diary search result should contain our entry", diarySearchResults.any { it.id == entryId })
        
        // 9. Verify entry count
        val entryCount = diaryRepository.getEntryCountForDiary(diaryId)
        assertEquals("Diary should have 1 entry", 1, entryCount)
        
        println("✅ Data layer test passed! Created diary $diaryId with entry $entryId containing 3 blocks and 3 entities.")
    }
    
    @Test
    fun testSeedDataExists() = runBlocking {
        // Verify that seed data was created
        val diaries = diaryRepository.getAllDiaries().first()
        assertTrue("Should have seed diaries", diaries.isNotEmpty())
        
        val personalDiary = diaries.find { it.name == "Personal" }
        assertNotNull("Personal diary should exist", personalDiary)
        assertEquals("Personal diary should have purple color", 0xFF6750A4.toLong(), personalDiary!!.color)
        
        val workDiary = diaries.find { it.name == "Work" }
        assertNotNull("Work diary should exist", workDiary)
        assertEquals("Work diary should have blue color", 0xFF1976D2.toLong(), workDiary!!.color)
        
        val thoughtsDiary = diaries.find { it.name == "Thoughts" }
        assertNotNull("Thoughts diary should exist", thoughtsDiary)
        assertEquals("Thoughts diary should have green color", 0xFF388E3C.toLong(), thoughtsDiary!!.color)
        
        println("✅ Seed data test passed! Found ${diaries.size} diaries: ${diaries.map { it.name }}")
    }
}
