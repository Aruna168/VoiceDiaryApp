package com.lexidiary.app.data.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entity representing a diary in the Room database.
 * 
 * Each diary can contain multiple entries and has its own color theme.
 */
@Entity(tableName = "diaries")
data class Diary(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** The name of the diary */
    val name: String,
    
    /** Color value for the diary theme (stored as Long) */
    val color: Long,
    
    /** Timestamp when the diary was created */
    val createdAt: Long = System.currentTimeMillis()
)

