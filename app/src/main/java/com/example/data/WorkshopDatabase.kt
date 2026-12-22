package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        FilamentEntity::class,
        NozzleEntity::class,
        ShoppingItemEntity::class,
        HistoryEventEntity::class,
    ],
    version = 1,
    exportSchema = false,
)
abstract class WorkshopDatabase : RoomDatabase() {
    abstract fun dao(): WorkshopDao

    companion object {
        @Volatile
        private var instance: WorkshopDatabase? = null

        fun getInstance(context: Context): WorkshopDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WorkshopDatabase::class.java,
                    "nias_workshop_inventory.db",
                ).build().also { instance = it }
            }
    }
}
