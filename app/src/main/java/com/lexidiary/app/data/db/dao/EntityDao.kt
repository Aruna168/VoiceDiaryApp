package com.lexidiary.app.data.db.dao

import androidx.room.*
import com.lexidiary.app.data.db.entities.EntityLink
import com.lexidiary.app.data.db.entities.EntityType

/**
 * Data Access Object for entity link operations.
 * 
 * Provides methods to interact with the entity_links table in the Room database.
 */
@Dao
interface EntityDao {
    
    /**
     * Get all entity links for a specific entry
     */
    @Query("SELECT * FROM entity_links WHERE entryId = :entryId")
    suspend fun getEntitiesByEntry(entryId: Long): List<EntityLink>
    
    /**
     * Get a specific entity link by its ID
     */
    @Query("SELECT * FROM entity_links WHERE id = :id")
    suspend fun getEntityById(id: Long): EntityLink?
    
    /**
     * Insert a new entity link
     */
    @Insert
    suspend fun insertEntity(entity: EntityLink): Long
    
    /**
     * Insert multiple entity links
     */
    @Insert
    suspend fun insertEntities(entities: List<EntityLink>)
    
    /**
     * Update an existing entity link
     */
    @Update
    suspend fun updateEntity(entity: EntityLink)
    
    /**
     * Upsert (insert or update) an entity link
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntity(entity: EntityLink): Long
    
    /**
     * Upsert multiple entity links
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEntities(entities: List<EntityLink>)
    
    /**
     * Upsert entity links for a specific entry
     * This method replaces all existing entities for the entry with the new ones
     */
    @Transaction
    suspend fun upsertEntitiesForEntry(entryId: Long, entities: List<EntityLink>) {
        // Delete existing entities for this entry
        deleteEntitiesByEntry(entryId)
        
        // Insert new entities
        val entitiesWithEntryId = entities.map { it.copy(entryId = entryId) }
        insertEntities(entitiesWithEntryId)
    }
    
    /**
     * Delete an entity link
     */
    @Delete
    suspend fun deleteEntity(entity: EntityLink)
    
    /**
     * Delete an entity link by ID
     */
    @Query("DELETE FROM entity_links WHERE id = :id")
    suspend fun deleteEntityById(id: Long)
    
    /**
     * Delete all entity links for a specific entry
     */
    @Query("DELETE FROM entity_links WHERE entryId = :entryId")
    suspend fun deleteEntitiesByEntry(entryId: Long)
    
    /**
     * Query entities by name
     */
    @Query("SELECT * FROM entity_links WHERE name LIKE '%' || :name || '%'")
    suspend fun queryEntitiesByName(name: String): List<EntityLink>
    
    /**
     * Query entities by type
     */
    @Query("SELECT * FROM entity_links WHERE type = :type")
    suspend fun queryEntitiesByType(type: EntityType): List<EntityLink>
    
    /**
     * Query entities by name and type
     */
    @Query("SELECT * FROM entity_links WHERE name LIKE '%' || :name || '%' AND type = :type")
    suspend fun queryEntitiesByNameAndType(name: String, type: EntityType): List<EntityLink>
    
    /**
     * Get all unique entity names
     */
    @Query("SELECT DISTINCT name FROM entity_links ORDER BY name ASC")
    suspend fun getAllEntityNames(): List<String>
    
    /**
     * Get all unique entity names by type
     */
    @Query("SELECT DISTINCT name FROM entity_links WHERE type = :type ORDER BY name ASC")
    suspend fun getEntityNamesByType(type: EntityType): List<String>
    
    /**
     * Get the count of entities for a specific entry
     */
    @Query("SELECT COUNT(*) FROM entity_links WHERE entryId = :entryId")
    suspend fun getEntityCountForEntry(entryId: Long): Int
    
    /**
     * Get the total count of entities
     */
    @Query("SELECT COUNT(*) FROM entity_links")
    suspend fun getTotalEntityCount(): Int
}

