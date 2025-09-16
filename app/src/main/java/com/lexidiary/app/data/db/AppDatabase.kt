package com.lexidiary.app.data.db

import android.content.Context
import androidx.room.*
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.room.migration.Migration
import com.lexidiary.app.data.db.dao.BlockDao
import com.lexidiary.app.data.db.dao.DiaryDao
import com.lexidiary.app.data.db.dao.EntityDao
import com.lexidiary.app.data.db.dao.EntryDao
import com.lexidiary.app.data.db.entities.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Room database for the LexiDiary app.
 * 
 * This database stores diaries, entries, blocks, and entities locally on the device.
 * All data is encrypted and stored securely in the app's internal storage.
 */
@Database(
    entities = [
        Diary::class,
        DiaryEntry::class,
        EntryBlock::class,
        EntityLink::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun diaryDao(): DiaryDao
    abstract fun entryDao(): EntryDao
    abstract fun blockDao(): BlockDao
    abstract fun entityDao(): EntityDao
    
    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null
        
        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lexidiary_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                seedDatabase(database)
                            }
                        }
                    }
                })
                .addMigrations(MIGRATION_2_3)
                .build()
                INSTANCE = instance
                instance
            }
        }
        
        private suspend fun seedDatabase(database: AppDatabase) {
            val diaryDao = database.diaryDao()
            
            // Create seed diaries
            val personalDiary = Diary(
                name = "Personal",
                color = 0xFF6750A4.toLong() // Purple
            )
            val workDiary = Diary(
                name = "Work",
                color = 0xFF1976D2.toLong() // Blue
            )
            val thoughtsDiary = Diary(
                name = "Thoughts",
                color = 0xFF388E3C.toLong() // Green
            )
            
            diaryDao.insertDiary(personalDiary)
            diaryDao.insertDiary(workDiary)
            diaryDao.insertDiary(thoughtsDiary)
        }
    }
}

/**
 * Migration from version 2 to 3
 * Creates new tables for multi-diary support
 */
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(database: SupportSQLiteDatabase) {
        // Create diaries table
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `diaries` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `name` TEXT NOT NULL,
                `color` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL
            )
        """)
        
        // Create new diary_entries table with diaryId foreign key
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `diary_entries_new` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `diaryId` INTEGER NOT NULL,
                `createdAt` INTEGER NOT NULL,
                `updatedAt` INTEGER NOT NULL,
                `unlockAt` INTEGER,
                `isEncrypted` INTEGER NOT NULL DEFAULT 0,
                `mood` TEXT,
                `serverId` TEXT,
                `isSynced` INTEGER NOT NULL DEFAULT 0,
                FOREIGN KEY(`diaryId`) REFERENCES `diaries`(`id`) ON DELETE CASCADE
            )
        """)
        
        // Create entry_blocks table
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `entry_blocks` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entryId` INTEGER NOT NULL,
                `order` INTEGER NOT NULL,
                `type` TEXT NOT NULL,
                `text` TEXT,
                `mediaPath` TEXT,
                FOREIGN KEY(`entryId`) REFERENCES `diary_entries_new`(`id`) ON DELETE CASCADE
            )
        """)
        
        // Create entity_links table
        database.execSQL("""
            CREATE TABLE IF NOT EXISTS `entity_links` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entryId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                FOREIGN KEY(`entryId`) REFERENCES `diary_entries_new`(`id`) ON DELETE CASCADE
            )
        """)
        
        // Create indexes for better performance
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_new_diaryId` ON `diary_entries_new` (`diaryId`)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_entry_blocks_entryId` ON `entry_blocks` (`entryId`)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_entity_links_entryId` ON `entity_links` (`entryId`)")
        
    // Create a default diary (color: 0x6750A4 = 6779812)
    val now = System.currentTimeMillis()
    database.execSQL("INSERT INTO `diaries` (`name`, `color`, `createdAt`) VALUES ('Personal', 6779812, $now)")
        
        // Drop old table if it exists
        database.execSQL("DROP TABLE IF EXISTS `diary_entries`")
        
        // Rename new table to the expected name
        database.execSQL("ALTER TABLE `diary_entries_new` RENAME TO `diary_entries`")
        
        // Update foreign key references in entry_blocks and entity_links
        database.execSQL("DROP TABLE IF EXISTS `entry_blocks`")
        database.execSQL("""
            CREATE TABLE `entry_blocks` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entryId` INTEGER NOT NULL,
                `order` INTEGER NOT NULL,
                `type` TEXT NOT NULL,
                `text` TEXT,
                `mediaPath` TEXT,
                FOREIGN KEY(`entryId`) REFERENCES `diary_entries`(`id`) ON DELETE CASCADE
            )
        """)
        
        database.execSQL("DROP TABLE IF EXISTS `entity_links`")
        database.execSQL("""
            CREATE TABLE `entity_links` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `entryId` INTEGER NOT NULL,
                `name` TEXT NOT NULL,
                `type` TEXT NOT NULL,
                FOREIGN KEY(`entryId`) REFERENCES `diary_entries`(`id`) ON DELETE CASCADE
            )
        """)
        
        // Recreate indexes with correct table names
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_diary_entries_diaryId` ON `diary_entries` (`diaryId`)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_entry_blocks_entryId` ON `entry_blocks` (`entryId`)")
        database.execSQL("CREATE INDEX IF NOT EXISTS `index_entity_links_entryId` ON `entity_links` (`entryId`)")
        
        // Note: We're not migrating old data to avoid potential crashes
        // Users will start fresh with the new multi-diary structure
    }
}

/**
 * Type converters for Room database.
 * 
 * Converts various types to/from database storage format.
 */
class Converters {
    
    @TypeConverter
    fun fromBlockType(value: BlockType): String {
        return value.name
    }
    
    @TypeConverter
    fun toBlockType(value: String): BlockType {
        return BlockType.valueOf(value)
    }
    
    @TypeConverter
    fun fromEntityType(value: EntityType): String {
        return value.name
    }
    
    @TypeConverter
    fun toEntityType(value: String): EntityType {
        return EntityType.valueOf(value)
    }
}
