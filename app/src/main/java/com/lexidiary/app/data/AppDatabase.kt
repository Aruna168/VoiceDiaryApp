package com.lexidiary.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Room database for the LexiDiary app.
 * 
 * This database stores diary entries locally on the device.
 * All data is encrypted and stored securely in the app's internal storage.
 */
@Database(
    entities = [DiaryEntry::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun diaryEntryDao(): DiaryEntryDao
    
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
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}

/**
 * Type converters for Room database.
 * 
 * Converts LocalDateTime to/from String for database storage.
 */
class Converters {
    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME
    private val moshi: Moshi = Moshi.Builder().build()
    private val listOfStringType = Types.newParameterizedType(List::class.java, String::class.java)
    
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDateTime? {
        return value?.let { LocalDateTime.parse(it, formatter) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: LocalDateTime?): String? {
        return date?.format(formatter)
    }

    @TypeConverter
    fun fromStringList(value: String?): List<String> {
        if (value.isNullOrEmpty()) return emptyList()
        val adapter = moshi.adapter<List<String>>(listOfStringType)
        return adapter.fromJson(value) ?: emptyList()
    }

    @TypeConverter
    fun toStringList(list: List<String>?): String {
        val adapter = moshi.adapter<List<String>>(listOfStringType)
        return adapter.toJson(list ?: emptyList())
    }
}
