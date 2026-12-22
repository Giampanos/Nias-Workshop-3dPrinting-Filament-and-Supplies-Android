package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        FilamentEntity::class,
        ResinEntity::class,
        NozzleEntity::class,
        ShoppingItemEntity::class,
        HistoryEventEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class WorkshopDatabase : RoomDatabase() {
    abstract fun dao(): WorkshopDao

    companion object {
        @Volatile
        private var instance: WorkshopDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `resins` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `brand` TEXT NOT NULL,
                        `resinType` TEXT NOT NULL,
                        `colorName` TEXT NOT NULL,
                        `colorHex` TEXT NOT NULL,
                        `wavelengthNm` INTEGER NOT NULL,
                        `totalVolumeMl` REAL NOT NULL,
                        `remainingVolumeMl` REAL NOT NULL,
                        `price` REAL NOT NULL,
                        `lowStockThresholdMl` REAL,
                        `location` TEXT NOT NULL,
                        `purchaseDate` TEXT NOT NULL,
                        `notes` TEXT NOT NULL,
                        `updatedAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent(),
                )
                db.execSQL("ALTER TABLE `history_events` ADD COLUMN `resinId` INTEGER")
                db.execSQL("ALTER TABLE `history_events` ADD COLUMN `mlDelta` REAL NOT NULL DEFAULT 0.0")
            }
        }

        fun getInstance(context: Context): WorkshopDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    WorkshopDatabase::class.java,
                    "nias_workshop_inventory.db",
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
