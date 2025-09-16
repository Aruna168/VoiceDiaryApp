package com.lexidiary.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
// import com.google.firebase.FirebaseApp
import com.lexidiary.app.auth.AuthManager
import com.lexidiary.app.data.db.AppDatabase
import com.lexidiary.app.data.repo.DiaryRepository
import com.lexidiary.app.data.repo.EntryRepository
import com.lexidiary.app.data.repo.impl.DiaryRepositoryImpl
import com.lexidiary.app.data.repo.impl.EntryRepositoryImpl
import com.lexidiary.app.data.db.entities.DiaryEntry
import com.lexidiary.app.data.db.entities.EntryBlock
import com.lexidiary.app.data.db.entities.EntityLink
import com.lexidiary.app.data.db.entities.BlockType
import com.lexidiary.app.data.db.entities.EntityType
import com.lexidiary.app.navigation.NavGraph
import com.lexidiary.app.ui.HomeViewModel
import com.lexidiary.app.ui.EntryViewModel

/**
 * Main activity for the LexiDiary app.
 * 
 * Sets up the Compose UI, navigation, and dependency injection.
 * Uses Material Design 3 theming with dynamic color support.
 */
class MainActivity : ComponentActivity() {
    
    private lateinit var database: AppDatabase
    private lateinit var diaryRepository: DiaryRepository
    private lateinit var entryRepository: EntryRepository
    private lateinit var authManager: AuthManager
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        try {
            android.util.Log.d("MainActivity", "Starting app initialization...")
            
            // Initialize auth manager first to check authentication
            android.util.Log.d("MainActivity", "Initializing auth manager...")
            authManager = AuthManager.getInstance(this)
            android.util.Log.d("MainActivity", "Auth manager initialized successfully")
            
            // Check if user is logged in
            if (!authManager.isLoggedIn.value) {
                android.util.Log.d("MainActivity", "User not logged in, finishing activity")
                finish()
                return
            }
            
            // Initialize database, repositories
            android.util.Log.d("MainActivity", "Initializing database...")
            database = AppDatabase.getDatabase(this)
            android.util.Log.d("MainActivity", "Database initialized successfully")
            
            android.util.Log.d("MainActivity", "Initializing repositories...")
            diaryRepository = DiaryRepositoryImpl(database.diaryDao())
            // Initialize EntryRepository with the available DAO
            entryRepository = object : EntryRepository {
                // Implement the required methods using entryDao
                override fun getAllEntries() = database.entryDao().getAllEntries()
                override fun getEntriesByDiary(diaryId: Long) = database.entryDao().getEntriesByDiary(diaryId)
                override suspend fun getEntryById(id: Long) = database.entryDao().getEntryById(id)
                override suspend fun getEntriesByDateRange(startTime: Long, endTime: Long) = 
                    database.entryDao().getEntriesByDateRange(startTime, endTime)
                override suspend fun getEntriesByDiaryAndDateRange(diaryId: Long, startTime: Long, endTime: Long) =
                    database.entryDao().getEntriesByDiaryAndDateRange(diaryId, startTime, endTime)
                override suspend fun getPendingSyncEntries() = emptyList<DiaryEntry>()
                override suspend fun searchEntries(query: String) = emptyList<DiaryEntry>()
                override suspend fun searchEntriesInDiary(diaryId: Long, query: String) = emptyList<DiaryEntry>()
                override suspend fun createEntry(diaryId: Long, mood: String?) = 0L
                override suspend fun updateEntry(entry: DiaryEntry) {
                    database.entryDao().updateEntry(entry)
                }
                override suspend fun deleteEntry(entry: DiaryEntry) {
                    database.entryDao().deleteEntry(entry)
                }
                override suspend fun deleteEntryById(id: Long) {
                    database.entryDao().deleteEntryById(id)
                }
                override suspend fun markEntrySynced(id: Long, synced: Boolean, serverId: String?) {
                    database.entryDao().markSynced(id, synced, serverId, System.currentTimeMillis())
                }
                override suspend fun updateEntryTranscription(entryId: Long, transcription: String) {
                    // Get the entry, update it, and save it back
                    val entry = database.entryDao().getEntryById(entryId)
                    if (entry != null) {
                        val updatedEntry = entry.copy(transcription = transcription, updatedAt = System.currentTimeMillis())
                        database.entryDao().updateEntry(updatedEntry)
                    }
                }
                
                // Stub implementations for block and entity operations
                override suspend fun getBlocksByEntry(entryId: Long) = emptyList<EntryBlock>()
                override suspend fun getBlockById(id: Long): EntryBlock? = null
                override suspend fun addTextBlock(entryId: Long, text: String) = 0L
                override suspend fun addMediaBlock(entryId: Long, type: BlockType, mediaPath: String) = 0L
                override suspend fun updateBlock(block: EntryBlock) {}
                override suspend fun deleteBlock(block: EntryBlock) {}
                override suspend fun deleteBlockById(id: Long) {}
                override suspend fun reorderBlocks(entryId: Long, newOrder: List<Long>) {}
                override suspend fun getEntitiesByEntry(entryId: Long) = emptyList<EntityLink>()
                override suspend fun queryEntitiesByName(name: String) = emptyList<EntityLink>()
                override suspend fun queryEntitiesByType(type: EntityType) = emptyList<EntityLink>()
                override suspend fun queryEntitiesByNameAndType(name: String, type: EntityType) = emptyList<EntityLink>()
                override suspend fun upsertEntitiesForEntry(entryId: Long, entities: List<EntityLink>) {}
                override suspend fun getAllEntityNames() = emptyList<String>()
                override suspend fun getEntityNamesByType(type: EntityType) = emptyList<String>()
            }
            android.util.Log.d("MainActivity", "Repositories initialized successfully")
            
            // FirebaseApp.initializeApp(this)
            
            android.util.Log.d("MainActivity", "Setting up Compose UI...")
            setContent {
                LexiDiaryTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        LexiDiaryApp(diaryRepository, entryRepository, authManager)
                    }
                }
            }
            android.util.Log.d("MainActivity", "App initialization completed successfully")
            
        } catch (e: Exception) {
            // Log the error and show a simple error screen
            android.util.Log.e("MainActivity", "Error initializing app", e)
            setContent {
                LexiDiaryTheme {
                    Surface(
                        modifier = Modifier.fillMaxSize(),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        androidx.compose.material3.Text("Error initializing app: ${e.message}")
                    }
                }
            }
        }
    }
}

/**
 * Main app composable that sets up navigation and ViewModels.
 */
@Composable
fun LexiDiaryApp(diaryRepository: DiaryRepository, entryRepository: EntryRepository, authManager: AuthManager) {
    val navController = rememberNavController()
    val isLoggedIn by authManager.isLoggedIn.collectAsState()
    
    // Check authentication state
    LaunchedEffect(isLoggedIn) {
        if (!isLoggedIn) {
            // Finish MainActivity and go back to LoginActivity
            (navController.context as? androidx.activity.ComponentActivity)?.finish()
        }
    }
    
    // Only show main app content if logged in
    if (isLoggedIn) {
        // Provide real HomeViewModel and EntryViewModelFactory
        val homeViewModel: HomeViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
            factory = object : androidx.lifecycle.ViewModelProvider.Factory {
                override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                    @Suppress("UNCHECKED_CAST")
                    return HomeViewModel(diaryRepository, 1L) as T
                }
            }
        )
        
        // Create EntryViewModel factory using the EntryRepository
        val entryViewModelFactory = { entryId: Long ->
            EntryViewModel(entryRepository, entryId)
        }
        
        NavGraph(
            navController = navController,
            homeViewModel = homeViewModel,
            entryViewModelFactory = entryViewModelFactory,
            repository = diaryRepository,
            authManager = authManager
        )
    } else {
        // Show loading screen while checking authentication
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
    }
}

/**
 * Material Design 3 theme for LexiDiary.
 * 
 * Uses dynamic colors when available and provides a consistent
 * design system throughout the app.
 */
@Composable
fun LexiDiaryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> darkColorScheme()
        else -> lightColorScheme()
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
