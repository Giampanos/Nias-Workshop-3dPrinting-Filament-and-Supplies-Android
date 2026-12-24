package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

enum class NavDestination(val label: String) {
    FILAMENT("Filament"),
    RESIN("Resin"),
    NOZZLES("Nozzles"),
    OVERVIEW("Overview"),
    SHOPPING("Shopping list"),
    HISTORY("History"),
    ABOUT("About"),
}

enum class InventoryShowFilter(val label: String) {
    IN_STOCK("In stock"),
    LOW_STOCK("Low stock"),
    OUT_OF_STOCK("Out / finished"),
    ALL("All items"),
}

enum class FilamentSort(val label: String) {
    BRAND_ASC("Brand (A–Z)"),
    BRAND_DESC("Brand (Z–A)"),
    MATERIAL_ASC("Material (A–Z)"),
    REMAINING_ASC("Remaining (low–high)"),
    REMAINING_DESC("Remaining (high–low)"),
    PRICE_DESC("Price (high–low)"),
    UPDATED_DESC("Recently updated"),
}

enum class ResinSort(val label: String) {
    BRAND_ASC("Brand (A–Z)"),
    BRAND_DESC("Brand (Z–A)"),
    TYPE_ASC("Type (A–Z)"),
    REMAINING_ASC("Remaining (low–high)"),
    REMAINING_DESC("Remaining (high–low)"),
    PRICE_DESC("Price (high–low)"),
    UPDATED_DESC("Recently updated"),
}

enum class NozzleSort(val label: String) {
    BRAND_ASC("Brand (A–Z)"),
    BRAND_DESC("Brand (Z–A)"),
    DIAMETER_ASC("Diameter (small–large)"),
    DIAMETER_DESC("Diameter (large–small)"),
    QUANTITY_ASC("Quantity (low–high)"),
    QUANTITY_DESC("Quantity (high–low)"),
}

enum class ShoppingSort(val label: String) {
    BRAND_ASC("Brand (A–Z)"),
    NAME_ASC("Name (A–Z)"),
    COST_DESC("Est. cost (high–low)"),
    TYPE("Type"),
    STATUS("Status"),
}

object HistoryEventType {
    const val USE = "USE"
    const val PURCHASE = "PURCHASE"
    const val FINISHED = "FINISHED"
    const val RESTOCK = "RESTOCK"
    const val ADJUST = "ADJUST"
    const val NOZZLE = "NOZZLE"
    const val RESIN = "RESIN"
}

object ShoppingItemType {
    const val FILAMENT = "FILAMENT"
    const val RESIN = "RESIN"
    const val NOZZLE = "NOZZLE"
    const val SUPPLY = "SUPPLY"
}

@JsonClass(generateAdapter = true)
@Entity(tableName = "filaments")
data class FilamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val brand: String,
    val material: String,
    val colorName: String,
    val colorHex: String = "#5CE6B4",
    val diameterMm: Double = 1.75,
    val totalWeightG: Double = 1000.0,
    val remainingWeightG: Double = 1000.0,
    val price: Double = 0.0,
    val lowStockThresholdG: Double? = null,
    val location: String = "",
    val purchaseDate: String = "",
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "resins")
data class ResinEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val brand: String,
    val resinType: String,
    val colorName: String,
    val colorHex: String = "#5CE6B4",
    val wavelengthNm: Int = 405,
    val totalVolumeMl: Double = 1000.0,
    val remainingVolumeMl: Double = 1000.0,
    val price: Double = 0.0,
    val lowStockThresholdMl: Double? = null,
    val location: String = "",
    val purchaseDate: String = "",
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "nozzles")
data class NozzleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val printerBrand: String,
    val system: String,
    val diameterMm: Double = 0.4,
    val material: String = "Brass",
    val quantity: Int = 1,
    val unitPrice: Double = 0.0,
    val lowStockThreshold: Int? = null,
    val location: String = "",
    val notes: String = "",
    val updatedAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "shopping_items")
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val itemType: String = ShoppingItemType.FILAMENT,
    val brand: String,
    val name: String,
    val spec: String = "",
    val colorHex: String = "#5CE6B4",
    val diameterMm: Double = 1.75,
    val weightG: Double = 1000.0,
    val quantity: Int = 1,
    val estimatedUnitPrice: Double = 0.0,
    val purchased: Boolean = false,
    val notes: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
)

@JsonClass(generateAdapter = true)
@Entity(tableName = "history_events")
data class HistoryEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val timestampMillis: Long = System.currentTimeMillis(),
    val eventType: String,
    val brand: String = "",
    val itemLabel: String,
    val filamentId: Long? = null,
    val resinId: Long? = null,
    val gramsDelta: Double = 0.0,
    val mlDelta: Double = 0.0,
    val spendAmount: Double = 0.0,
    val note: String = "",
)

@JsonClass(generateAdapter = true)
data class AppSettings(
    val filamentLowStockG: Double = 200.0,
    val resinLowStockMl: Double = 200.0,
    val nozzleLowStockQty: Int = 2,
    val defaultSpoolWeightG: Double = 1000.0,
    val defaultBottleVolumeMl: Double = 1000.0,
    val currencySymbol: String = "",
    val checkUpdatesOnStart: Boolean = true,
    val autoSyncToFile: Boolean = false,
    val syncFileUri: String = "",
    val syncFileName: String = "",
    val lastSyncedAtMillis: Long = 0L,
    val googleDriveEnabled: Boolean = false,
    val googleDriveAutoSync: Boolean = true,
    val googleDriveFolderId: String = "",
    val googleDriveFileId: String = "",
    val googleDriveLastSyncedMillis: Long = 0L,
)

@JsonClass(generateAdapter = true)
data class WorkshopBackup(
    val schemaVersion: Int = 2,
    val appVersion: String = "1.0",
    val platform: String = "android",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val filaments: List<FilamentEntity> = emptyList(),
    val resins: List<ResinEntity> = emptyList(),
    val nozzles: List<NozzleEntity> = emptyList(),
    val shoppingItems: List<ShoppingItemEntity> = emptyList(),
    val historyEvents: List<HistoryEventEntity> = emptyList(),
    val settings: AppSettings? = null,
)

data class InventorySnapshot(
    val label: String,
    val timestampMillis: Long,
    val filaments: List<FilamentEntity>,
    val resins: List<ResinEntity>,
    val nozzles: List<NozzleEntity>,
    val shoppingItems: List<ShoppingItemEntity>,
    val historyEvents: List<HistoryEventEntity>,
)

data class LocalBackupMeta(
    val fileName: String,
    val timestampMillis: Long,
    val sizeBytes: Long,
    val itemCount: Int,
)

data class MonthlyUsage(
    val monthKey: String,
    val gramsUsed: Double,
    val eventCount: Int,
)

data class MonthlySpend(
    val monthKey: String,
    val totalSpend: Double,
    val eventCount: Int,
)

data class BrandUsage(
    val brand: String,
    val gramsUsed: Double,
)

data class RunOutForecast(
    val filament: FilamentEntity,
    val avgGramsPerDay: Double,
    val daysRemaining: Double,
    val projectedDate: String,
)

sealed interface UpdateCheckState {
    data object Idle : UpdateCheckState
    data object Checking : UpdateCheckState
    data class UpToDate(val currentVersion: String) : UpdateCheckState
    data class UpdateAvailable(
        val latestVersion: String,
        val releaseUrl: String,
        val apkDownloadUrl: String,
        val notes: String,
    ) : UpdateCheckState
    data class Downloading(val latestVersion: String, val progress: Float) : UpdateCheckState
    data class ReadyToInstall(val latestVersion: String, val apkFilePath: String) : UpdateCheckState
    data class Error(val message: String) : UpdateCheckState
}

data class FilamentSwatch(val name: String, val hex: String)

val PresetFilamentColors = listOf(
    FilamentSwatch("Black", "#1B1E22"),
    FilamentSwatch("White", "#EEF2F5"),
    FilamentSwatch("Gray", "#7E8890"),
    FilamentSwatch("Silver", "#B5BDC4"),
    FilamentSwatch("Mint", "#5CE6B4"),
    FilamentSwatch("Cyan", "#00A3F5"),
    FilamentSwatch("Blue", "#2F6CE5"),
    FilamentSwatch("Navy", "#1A325C"),
    FilamentSwatch("Red", "#E64545"),
    FilamentSwatch("Orange", "#F2802E"),
    FilamentSwatch("Yellow", "#F2C94C"),
    FilamentSwatch("Green", "#2FB86E"),
    FilamentSwatch("Purple", "#8E5CE6"),
    FilamentSwatch("Pink", "#E66BA3"),
    FilamentSwatch("Brown", "#7A5238"),
    FilamentSwatch("Gold", "#C9A14A"),
)

val FilamentDiameters = listOf(1.75, 2.85)

data class FilamentGroup(
    val key: String,
    val representative: FilamentEntity,
    val items: List<FilamentEntity>,
) {
    val quantity: Int get() = items.size
}

/**
 * Groups identical filament spools (same brand, material, color, diameter, total spool weight,
 * and remaining grams) into a single card. Spools with different grams stay in separate cards.
 */
fun List<FilamentEntity>.groupFilaments(): List<FilamentGroup> {
    return groupBy { f ->
        val remRounded = kotlin.math.round(f.remainingWeightG * 100.0).toLong()
        val totalRounded = kotlin.math.round(f.totalWeightG * 100.0).toLong()
        val diaRounded = kotlin.math.round(f.diameterMm * 100.0).toLong()
        "${f.brand.trim().lowercase()}|${f.material.trim().lowercase()}|${f.colorName.trim().lowercase()}|$diaRounded|$totalRounded|$remRounded"
    }.entries.map { (key, list) ->
        FilamentGroup(
            key = key,
            representative = list.first(),
            items = list,
        )
    }
}

data class ResinGroup(
    val key: String,
    val representative: ResinEntity,
    val items: List<ResinEntity>,
) {
    val quantity: Int get() = items.size
}

/**
 * Groups identical resin bottles (same brand, type, color, wavelength, bottle volume,
 * and remaining mL) into a single card. Bottles with different mL stay in separate cards.
 */
fun List<ResinEntity>.groupResins(): List<ResinGroup> {
    return groupBy { r ->
        val remRounded = kotlin.math.round(r.remainingVolumeMl * 100.0).toLong()
        val totalRounded = kotlin.math.round(r.totalVolumeMl * 100.0).toLong()
        "${r.brand.trim().lowercase()}|${r.resinType.trim().lowercase()}|${r.colorName.trim().lowercase()}|${r.wavelengthNm}|$totalRounded|$remRounded"
    }.entries.map { (key, list) ->
        ResinGroup(
            key = key,
            representative = list.first(),
            items = list,
        )
    }
}

data class NozzleGroup(
    val key: String,
    val representative: NozzleEntity,
    val items: List<NozzleEntity>,
) {
    val quantity: Int get() = items.sumOf { it.quantity }
}

/**
 * Groups identical nozzles (same printer brand, system, diameter, and material) into one card
 * summing quantities across duplicate entries.
 */
fun List<NozzleEntity>.groupNozzles(): List<NozzleGroup> {
    return groupBy { n ->
        val diaRounded = kotlin.math.round(n.diameterMm * 100.0).toLong()
        "${n.printerBrand.trim().lowercase()}|${n.system.trim().lowercase()}|$diaRounded|${n.material.trim().lowercase()}"
    }.entries.map { (key, list) ->
        NozzleGroup(
            key = key,
            representative = list.first(),
            items = list,
        )
    }
}

