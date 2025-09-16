package com.lexidiary.app.data.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Enum representing the different types of NLP entities
 */
enum class EntityType {
    PERSON,
    PLACE,
    TOPIC,
    MOOD
}

/**
 * Entity representing NLP-extracted entities linked to diary entries.
 * 
 * These entities are automatically extracted from entry content and can be used
 * for search, analytics, and organization.
 */
@Entity(
    tableName = "entity_links",
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["entryId"])
    ]
)
data class EntityLink(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    /** Foreign key to the entry this entity is linked to */
    val entryId: Long,
    
    /** Name of the entity (e.g., "John", "Paris", "Work") */
    val name: String,
    
    /** Type of entity (PERSON, PLACE, TOPIC, MOOD) */
    val type: EntityType
)
