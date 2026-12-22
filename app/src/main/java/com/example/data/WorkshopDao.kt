package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface WorkshopDao {

    // Filaments
    @Query("SELECT * FROM filaments ORDER BY brand COLLATE NOCASE ASC, material COLLATE NOCASE ASC")
    fun observeFilaments(): Flow<List<FilamentEntity>>

    @Query("SELECT * FROM filaments")
    suspend fun getAllFilaments(): List<FilamentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFilament(item: FilamentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFilaments(items: List<FilamentEntity>)

    @Update
    suspend fun updateFilament(item: FilamentEntity)

    @Delete
    suspend fun deleteFilament(item: FilamentEntity)

    @Query("DELETE FROM filaments")
    suspend fun clearFilaments()

    // Resins
    @Query("SELECT * FROM resins ORDER BY brand COLLATE NOCASE ASC, resinType COLLATE NOCASE ASC")
    fun observeResins(): Flow<List<ResinEntity>>

    @Query("SELECT * FROM resins")
    suspend fun getAllResins(): List<ResinEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResin(item: ResinEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertResins(items: List<ResinEntity>)

    @Update
    suspend fun updateResin(item: ResinEntity)

    @Delete
    suspend fun deleteResin(item: ResinEntity)

    @Query("DELETE FROM resins")
    suspend fun clearResins()

    // Nozzles
    @Query("SELECT * FROM nozzles ORDER BY printerBrand COLLATE NOCASE ASC, diameterMm ASC")
    fun observeNozzles(): Flow<List<NozzleEntity>>

    @Query("SELECT * FROM nozzles")
    suspend fun getAllNozzles(): List<NozzleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNozzle(item: NozzleEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNozzles(items: List<NozzleEntity>)

    @Update
    suspend fun updateNozzle(item: NozzleEntity)

    @Delete
    suspend fun deleteNozzle(item: NozzleEntity)

    @Query("DELETE FROM nozzles")
    suspend fun clearNozzles()

    // Shopping list
    @Query("SELECT * FROM shopping_items ORDER BY purchased ASC, brand COLLATE NOCASE ASC, name COLLATE NOCASE ASC")
    fun observeShoppingItems(): Flow<List<ShoppingItemEntity>>

    @Query("SELECT * FROM shopping_items")
    suspend fun getAllShoppingItems(): List<ShoppingItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItem(item: ShoppingItemEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShoppingItems(items: List<ShoppingItemEntity>)

    @Update
    suspend fun updateShoppingItem(item: ShoppingItemEntity)

    @Delete
    suspend fun deleteShoppingItem(item: ShoppingItemEntity)

    @Query("DELETE FROM shopping_items")
    suspend fun clearShoppingItems()

    // History (keep latest 500 events, matching Windows app)
    @Query("SELECT * FROM history_events ORDER BY timestampMillis DESC, id DESC LIMIT 500")
    fun observeHistoryEvents(): Flow<List<HistoryEventEntity>>

    @Query("SELECT * FROM history_events ORDER BY timestampMillis DESC, id DESC LIMIT 500")
    suspend fun getAllHistoryEvents(): List<HistoryEventEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEvent(event: HistoryEventEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistoryEvents(events: List<HistoryEventEntity>)

    @Query("DELETE FROM history_events WHERE id NOT IN (SELECT id FROM history_events ORDER BY timestampMillis DESC, id DESC LIMIT 500)")
    suspend fun pruneHistoryTo500()

    @Query("DELETE FROM history_events")
    suspend fun clearHistoryEvents()

    @Transaction
    suspend fun replaceAll(
        filaments: List<FilamentEntity>,
        resins: List<ResinEntity>,
        nozzles: List<NozzleEntity>,
        shoppingItems: List<ShoppingItemEntity>,
        historyEvents: List<HistoryEventEntity>,
    ) {
        clearFilaments()
        clearResins()
        clearNozzles()
        clearShoppingItems()
        clearHistoryEvents()
        if (filaments.isNotEmpty()) insertFilaments(filaments)
        if (resins.isNotEmpty()) insertResins(resins)
        if (nozzles.isNotEmpty()) insertNozzles(nozzles)
        if (shoppingItems.isNotEmpty()) insertShoppingItems(shoppingItems)
        if (historyEvents.isNotEmpty()) {
            insertHistoryEvents(historyEvents.sortedByDescending { it.timestampMillis }.take(500))
        }
    }
}
