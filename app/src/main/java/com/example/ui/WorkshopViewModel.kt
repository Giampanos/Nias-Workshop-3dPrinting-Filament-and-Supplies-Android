package com.example.ui

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import java.io.File
import com.example.data.AppSettings
import com.example.data.BackupSyncManager
import com.example.data.BrandUsage
import com.example.data.DriveAuthResult
import com.example.data.FilamentEntity
import com.example.data.FilamentGroup
import com.example.data.FilamentSort
import com.example.data.GoogleDriveSyncManager
import com.example.data.HistoryEventEntity
import com.example.data.HistoryEventType
import com.example.data.InventoryShowFilter
import com.example.data.InventorySnapshot
import com.example.data.LocalBackupMeta
import com.example.data.MonthlySpend
import com.example.data.MonthlyUsage
import com.example.data.NavDestination
import com.example.data.NozzleEntity
import com.example.data.NozzleGroup
import com.example.data.NozzleSort
import com.example.data.ResinEntity
import com.example.data.ResinGroup
import com.example.data.ResinSort
import com.example.data.RunOutForecast
import com.example.data.SettingsStore
import com.example.data.ShoppingItemEntity
import com.example.data.ShoppingItemType
import com.example.data.ShoppingSort
import com.example.data.UpdateCheckState
import com.example.data.UpdateChecker
import com.example.data.WorkshopDatabase
import com.example.data.WorkshopFormat
import com.example.data.WorkshopRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class FilterState(
    val filamentSearch: String = "",
    val filamentSort: FilamentSort = FilamentSort.BRAND_ASC,
    val filamentShow: InventoryShowFilter = InventoryShowFilter.IN_STOCK,
    val resinSearch: String = "",
    val resinSort: ResinSort = ResinSort.BRAND_ASC,
    val resinShow: InventoryShowFilter = InventoryShowFilter.IN_STOCK,
    val nozzleSearch: String = "",
    val nozzleSort: NozzleSort = NozzleSort.BRAND_ASC,
    val nozzleShow: InventoryShowFilter = InventoryShowFilter.IN_STOCK,
    val overviewSearch: String = "",
    val overviewSort: FilamentSort = FilamentSort.BRAND_ASC,
    val overviewShow: InventoryShowFilter = InventoryShowFilter.IN_STOCK,
    val shoppingSearch: String = "",
    val shoppingSort: ShoppingSort = ShoppingSort.BRAND_ASC,
)

data class WorkshopUiState(
    val destination: NavDestination = NavDestination.FILAMENT,
    val filters: FilterState = FilterState(),
    val filaments: List<FilamentEntity> = emptyList(),
    val resins: List<ResinEntity> = emptyList(),
    val nozzles: List<NozzleEntity> = emptyList(),
    val shoppingItems: List<ShoppingItemEntity> = emptyList(),
    val historyEvents: List<HistoryEventEntity> = emptyList(),
    val settings: AppSettings = AppSettings(),
    val localBackups: List<LocalBackupMeta> = emptyList(),
    val canUndo: Boolean = false,
    val undoLabel: String = "",
    val updateCheckState: UpdateCheckState = UpdateCheckState.Idle,
    val showUpdateDialog: Boolean = false,
    val isDriveSyncing: Boolean = false,
    val driveStatusMessage: String? = null,
    val driveStatusIsError: Boolean = false,
) {
    val totalInventoryValue: Double
        get() = filaments.sumOf {
            if (it.totalWeightG > 0.0) it.price * (it.remainingWeightG / it.totalWeightG) else 0.0
        } + resins.sumOf {
            if (it.totalVolumeMl > 0.0) it.price * (it.remainingVolumeMl / it.totalVolumeMl) else 0.0
        } + nozzles.sumOf { it.unitPrice * it.quantity }

    val totalGramsUsedLifetime: Double
        get() = historyEvents.filter { it.eventType == HistoryEventType.USE }.sumOf { abs(it.gramsDelta) }

    val currentMonthKey: String
        get() = WorkshopFormat.monthKey(System.currentTimeMillis())

    val currentMonthGramsUsed: Double
        get() = historyEvents
            .filter { it.eventType == HistoryEventType.USE && WorkshopFormat.monthKey(it.timestampMillis) == currentMonthKey }
            .sumOf { abs(it.gramsDelta) }

    val currentMonthUseEvents: Int
        get() = historyEvents
            .count { it.eventType == HistoryEventType.USE && WorkshopFormat.monthKey(it.timestampMillis) == currentMonthKey }

    val totalRecordedSpend: Double
        get() = historyEvents.filter { it.eventType == HistoryEventType.PURCHASE }.sumOf { it.spendAmount }

    val purchaseEventCount: Int
        get() = historyEvents.count { it.eventType == HistoryEventType.PURCHASE }

    val monthlyUsage: List<MonthlyUsage>
        get() = historyEvents
            .filter { it.eventType == HistoryEventType.USE }
            .groupBy { WorkshopFormat.monthKey(it.timestampMillis) }
            .map { (month, events) ->
                MonthlyUsage(month, events.sumOf { abs(it.gramsDelta) }, events.size)
            }
            .sortedByDescending { it.monthKey }

    val monthlySpend: List<MonthlySpend>
        get() = historyEvents
            .filter { it.eventType == HistoryEventType.PURCHASE }
            .groupBy { WorkshopFormat.monthKey(it.timestampMillis) }
            .map { (month, events) ->
                MonthlySpend(month, events.sumOf { it.spendAmount }, events.size)
            }
            .sortedByDescending { it.monthKey }

    val usageByBrandLast90Days: List<BrandUsage>
        get() {
            val cutoff = System.currentTimeMillis() - 90L * 24L * 60L * 60L * 1000L
            return historyEvents
                .filter { it.eventType == HistoryEventType.USE && it.timestampMillis >= cutoff && it.brand.isNotBlank() }
                .groupBy { it.brand.trim() }
                .map { (brand, events) -> BrandUsage(brand, events.sumOf { abs(it.gramsDelta) }) }
                .sortedByDescending { it.gramsUsed }
        }

    val finishedSpools: List<HistoryEventEntity>
        get() = historyEvents
            .filter { it.eventType == HistoryEventType.FINISHED }
            .sortedByDescending { it.timestampMillis }

    val runOutForecasts: List<RunOutForecast>
        get() {
            val now = System.currentTimeMillis()
            val windowMs = 90L * 24L * 60L * 60L * 1000L
            val cutoff = now - windowMs
            return filaments.mapNotNull { f ->
                val threshold = f.lowStockThresholdG ?: settings.filamentLowStockG
                if (f.remainingWeightG <= 0.0 || f.remainingWeightG > threshold) return@mapNotNull null
                val recentUses = historyEvents.filter {
                    it.eventType == HistoryEventType.USE && it.filamentId == f.id && it.timestampMillis >= cutoff
                }
                if (recentUses.isEmpty()) return@mapNotNull null
                val earliest = recentUses.minOf { it.timestampMillis }
                val elapsedDays = ((now - earliest) / 86_400_000.0).coerceAtLeast(1.0)
                val totalUsed = recentUses.sumOf { abs(it.gramsDelta) }
                val avgPerDay = totalUsed / elapsedDays
                if (avgPerDay <= 0.0) return@mapNotNull null
                val daysLeft = f.remainingWeightG / avgPerDay
                val projectedMillis = now + (daysLeft * 86_400_000.0).toLong()
                RunOutForecast(
                    filament = f,
                    avgGramsPerDay = avgPerDay,
                    daysRemaining = daysLeft,
                    projectedDate = WorkshopFormat.dateShort(projectedMillis),
                )
            }.sortedBy { it.daysRemaining }
        }

    val filteredFilaments: List<FilamentEntity>
        get() = filterAndSortFilaments(filaments, filters.filamentSearch, filters.filamentSort, filters.filamentShow, settings.filamentLowStockG)

    val filteredResins: List<ResinEntity>
        get() = filterAndSortResins(resins, filters.resinSearch, filters.resinSort, filters.resinShow, settings.resinLowStockMl)

    val filteredNozzles: List<NozzleEntity>
        get() = filterAndSortNozzles(nozzles, filters.nozzleSearch, filters.nozzleSort, filters.nozzleShow, settings.nozzleLowStockQty)

    val filteredOverviewFilaments: List<FilamentEntity>
        get() = filterAndSortFilaments(filaments, filters.overviewSearch, filters.overviewSort, filters.overviewShow, settings.filamentLowStockG)

    val filteredOverviewResins: List<ResinEntity>
        get() {
            val mappedSort = when (filters.overviewSort) {
                FilamentSort.BRAND_DESC -> ResinSort.BRAND_DESC
                FilamentSort.MATERIAL_ASC -> ResinSort.TYPE_ASC
                FilamentSort.REMAINING_ASC -> ResinSort.REMAINING_ASC
                FilamentSort.REMAINING_DESC -> ResinSort.REMAINING_DESC
                FilamentSort.PRICE_DESC -> ResinSort.PRICE_DESC
                FilamentSort.UPDATED_DESC -> ResinSort.UPDATED_DESC
                else -> ResinSort.BRAND_ASC
            }
            return filterAndSortResins(resins, filters.overviewSearch, mappedSort, filters.overviewShow, settings.resinLowStockMl)
        }

    val filteredOverviewNozzles: List<NozzleEntity>
        get() {
            val mappedSort = when (filters.overviewSort) {
                FilamentSort.BRAND_DESC -> NozzleSort.BRAND_DESC
                FilamentSort.REMAINING_ASC -> NozzleSort.QUANTITY_ASC
                FilamentSort.REMAINING_DESC -> NozzleSort.QUANTITY_DESC
                else -> NozzleSort.BRAND_ASC
            }
            return filterAndSortNozzles(nozzles, filters.overviewSearch, mappedSort, filters.overviewShow, settings.nozzleLowStockQty)
        }

    val filteredShoppingItems: List<ShoppingItemEntity>
        get() {
            val q = filters.shoppingSearch.trim().lowercase()
            val list = shoppingItems.filter {
                q.isEmpty() ||
                    it.brand.lowercase().contains(q) ||
                    it.name.lowercase().contains(q) ||
                    it.spec.lowercase().contains(q) ||
                    it.notes.lowercase().contains(q)
            }
            return when (filters.shoppingSort) {
                ShoppingSort.BRAND_ASC -> list.sortedWith(compareBy({ it.purchased }, { it.brand.lowercase() }, { it.name.lowercase() }))
                ShoppingSort.NAME_ASC -> list.sortedWith(compareBy({ it.purchased }, { it.name.lowercase() }, { it.brand.lowercase() }))
                ShoppingSort.COST_DESC -> list.sortedWith(compareBy({ it.purchased }, { -(it.estimatedUnitPrice * it.quantity) }))
                ShoppingSort.TYPE -> list.sortedWith(compareBy({ it.purchased }, { it.itemType }, { it.brand.lowercase() }))
                ShoppingSort.STATUS -> list.sortedWith(compareBy({ it.purchased }, { it.createdAtMillis }))
            }
        }

    private fun filterAndSortFilaments(
        source: List<FilamentEntity>,
        search: String,
        sort: FilamentSort,
        show: InventoryShowFilter,
        defaultThreshold: Double,
    ): List<FilamentEntity> {
        val q = search.trim().lowercase()
        val filtered = source.filter { f ->
            val threshold = f.lowStockThresholdG ?: defaultThreshold
            val matchesShow = when (show) {
                InventoryShowFilter.IN_STOCK -> f.remainingWeightG > 0.0
                InventoryShowFilter.LOW_STOCK -> f.remainingWeightG in 0.01..threshold
                InventoryShowFilter.OUT_OF_STOCK -> f.remainingWeightG <= 0.0
                InventoryShowFilter.ALL -> true
            }
            val matchesQuery = q.isEmpty() ||
                f.brand.lowercase().contains(q) ||
                f.material.lowercase().contains(q) ||
                f.colorName.lowercase().contains(q) ||
                f.location.lowercase().contains(q) ||
                f.notes.lowercase().contains(q)
            matchesShow && matchesQuery
        }
        return when (sort) {
            FilamentSort.BRAND_ASC -> filtered.sortedWith(compareBy({ it.brand.lowercase() }, { it.material.lowercase() }, { it.colorName.lowercase() }))
            FilamentSort.BRAND_DESC -> filtered.sortedByDescending { it.brand.lowercase() }
            FilamentSort.MATERIAL_ASC -> filtered.sortedWith(compareBy({ it.material.lowercase() }, { it.brand.lowercase() }))
            FilamentSort.REMAINING_ASC -> filtered.sortedBy { it.remainingWeightG }
            FilamentSort.REMAINING_DESC -> filtered.sortedByDescending { it.remainingWeightG }
            FilamentSort.PRICE_DESC -> filtered.sortedByDescending { it.price }
            FilamentSort.UPDATED_DESC -> filtered.sortedByDescending { it.updatedAtMillis }
        }
    }

    private fun filterAndSortResins(
        source: List<ResinEntity>,
        search: String,
        sort: ResinSort,
        show: InventoryShowFilter,
        defaultThreshold: Double,
    ): List<ResinEntity> {
        val q = search.trim().lowercase()
        val filtered = source.filter { r ->
            val threshold = r.lowStockThresholdMl ?: defaultThreshold
            val matchesShow = when (show) {
                InventoryShowFilter.IN_STOCK -> r.remainingVolumeMl > 0.0
                InventoryShowFilter.LOW_STOCK -> r.remainingVolumeMl in 0.01..threshold
                InventoryShowFilter.OUT_OF_STOCK -> r.remainingVolumeMl <= 0.0
                InventoryShowFilter.ALL -> true
            }
            val matchesQuery = q.isEmpty() ||
                r.brand.lowercase().contains(q) ||
                r.resinType.lowercase().contains(q) ||
                r.colorName.lowercase().contains(q) ||
                "${r.wavelengthNm}".contains(q) ||
                r.location.lowercase().contains(q) ||
                r.notes.lowercase().contains(q)
            matchesShow && matchesQuery
        }
        return when (sort) {
            ResinSort.BRAND_ASC -> filtered.sortedWith(compareBy({ it.brand.lowercase() }, { it.resinType.lowercase() }, { it.colorName.lowercase() }))
            ResinSort.BRAND_DESC -> filtered.sortedByDescending { it.brand.lowercase() }
            ResinSort.TYPE_ASC -> filtered.sortedWith(compareBy({ it.resinType.lowercase() }, { it.brand.lowercase() }))
            ResinSort.REMAINING_ASC -> filtered.sortedBy { it.remainingVolumeMl }
            ResinSort.REMAINING_DESC -> filtered.sortedByDescending { it.remainingVolumeMl }
            ResinSort.PRICE_DESC -> filtered.sortedByDescending { it.price }
            ResinSort.UPDATED_DESC -> filtered.sortedByDescending { it.updatedAtMillis }
        }
    }

    private fun filterAndSortNozzles(
        source: List<NozzleEntity>,
        search: String,
        sort: NozzleSort,
        show: InventoryShowFilter,
        defaultThreshold: Int,
    ): List<NozzleEntity> {
        val q = search.trim().lowercase()
        val filtered = source.filter { n ->
            val threshold = n.lowStockThreshold ?: defaultThreshold
            val matchesShow = when (show) {
                InventoryShowFilter.IN_STOCK -> n.quantity > 0
                InventoryShowFilter.LOW_STOCK -> n.quantity in 1..threshold
                InventoryShowFilter.OUT_OF_STOCK -> n.quantity <= 0
                InventoryShowFilter.ALL -> true
            }
            val matchesQuery = q.isEmpty() ||
                n.printerBrand.lowercase().contains(q) ||
                n.system.lowercase().contains(q) ||
                n.material.lowercase().contains(q) ||
                n.location.lowercase().contains(q) ||
                n.notes.lowercase().contains(q) ||
                WorkshopFormat.mm(n.diameterMm).lowercase().contains(q)
            matchesShow && matchesQuery
        }
        return when (sort) {
            NozzleSort.BRAND_ASC -> filtered.sortedWith(compareBy({ it.printerBrand.lowercase() }, { it.system.lowercase() }, { it.diameterMm }))
            NozzleSort.BRAND_DESC -> filtered.sortedByDescending { it.printerBrand.lowercase() }
            NozzleSort.DIAMETER_ASC -> filtered.sortedBy { it.diameterMm }
            NozzleSort.DIAMETER_DESC -> filtered.sortedByDescending { it.diameterMm }
            NozzleSort.QUANTITY_ASC -> filtered.sortedBy { it.quantity }
            NozzleSort.QUANTITY_DESC -> filtered.sortedByDescending { it.quantity }
        }
    }
}

sealed interface PendingExportAction {
    data object ExportBackupJson : PendingExportAction
    data object ExportInventoryCsv : PendingExportAction
    data object ExportCsvTemplate : PendingExportAction
    data object ExportReadableList : PendingExportAction
    data object ExportShoppingCsv : PendingExportAction
    data object ExportHistoryCsv : PendingExportAction
}

class WorkshopViewModel(application: Application) : AndroidViewModel(application) {
    private val db = WorkshopDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    val syncManager = BackupSyncManager()
    private val repository = WorkshopRepository(application, db.dao(), settingsStore, syncManager)

    private val destinationFlow = MutableStateFlow(NavDestination.FILAMENT)
    private val filtersFlow = MutableStateFlow(FilterState())
    private val undoStack = MutableStateFlow<List<InventorySnapshot>>(emptyList())
    private val localBackupsFlow = MutableStateFlow<List<LocalBackupMeta>>(emptyList())
    private val updateCheckFlow = MutableStateFlow<UpdateCheckState>(UpdateCheckState.Idle)
    private val showUpdateDialogFlow = MutableStateFlow(false)
    private val driveSyncingFlow = MutableStateFlow(false)
    private val driveStatusFlow = MutableStateFlow<Pair<String?, Boolean>>(null to false)

    private val _messages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    val uiState: StateFlow<WorkshopUiState> = combine(
        combine(
            destinationFlow,
            filtersFlow,
            repository.filaments,
            repository.resins,
            repository.nozzles,
        ) { dest, filters, filaments, resins, nozzles ->
            listOf(dest, filters, filaments, resins, nozzles)
        },
        combine(
            repository.shoppingItems,
            repository.historyEvents,
            repository.settings,
            localBackupsFlow,
            undoStack,
        ) { shopping, history, settings, backups, undo ->
            listOf(shopping, history, settings, backups, undo)
        },
        combine(updateCheckFlow, showUpdateDialogFlow, driveSyncingFlow, driveStatusFlow) { updateState, showDialog, driveBusy, driveStatus ->
            listOf(updateState, showDialog, driveBusy, driveStatus)
        },
    ) { first, second, extra ->
        val dest = first[0] as NavDestination
        val filters = first[1] as FilterState
        @Suppress("UNCHECKED_CAST")
        val filaments = first[2] as List<FilamentEntity>
        @Suppress("UNCHECKED_CAST")
        val resins = first[3] as List<ResinEntity>
        @Suppress("UNCHECKED_CAST")
        val nozzles = first[4] as List<NozzleEntity>
        @Suppress("UNCHECKED_CAST")
        val shopping = second[0] as List<ShoppingItemEntity>
        @Suppress("UNCHECKED_CAST")
        val history = second[1] as List<HistoryEventEntity>
        val settings = second[2] as AppSettings
        @Suppress("UNCHECKED_CAST")
        val backups = second[3] as List<LocalBackupMeta>
        @Suppress("UNCHECKED_CAST")
        val undo = second[4] as List<InventorySnapshot>
        val updateState = extra[0] as UpdateCheckState
        val showUpdate = extra[1] as Boolean
        val driveBusy = extra[2] as Boolean
        @Suppress("UNCHECKED_CAST")
        val driveStatus = extra[3] as Pair<String?, Boolean>
        WorkshopUiState(
            destination = dest,
            filters = filters,
            filaments = filaments,
            resins = resins,
            nozzles = nozzles,
            shoppingItems = shopping,
            historyEvents = history,
            settings = settings,
            localBackups = backups,
            canUndo = undo.isNotEmpty(),
            undoLabel = undo.lastOrNull()?.label.orEmpty(),
            updateCheckState = updateState,
            showUpdateDialog = showUpdate,
            isDriveSyncing = driveBusy,
            driveStatusMessage = driveStatus.first,
            driveStatusIsError = driveStatus.second,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkshopUiState(),
    )

    init {
        refreshLocalBackups()
        viewModelScope.launch {
            val settings = settingsStore.getSettings()
            if (settings.checkUpdatesOnStart) {
                checkForUpdates()
            }
            if (settings.googleDriveEnabled && settings.googleDriveAutoSync) {
                when (val auth = GoogleDriveSyncManager.authorize(getApplication())) {
                    is DriveAuthResult.Token -> {
                        driveSyncingFlow.value = true
                        val res = repository.smartSyncWithGoogleDrive(auth.accessToken)
                        driveSyncingFlow.value = false
                        res.onSuccess {
                            refreshLocalBackups()
                            driveStatusFlow.value = it to false
                            emit(it)
                        }.onFailure { err ->
                            val msg = err.message ?: "Google Drive sync failed."
                            driveStatusFlow.value = msg to true
                        }
                    }
                    is DriveAuthResult.Error -> {
                        driveStatusFlow.value = auth.message to true
                    }
                    is DriveAuthResult.NeedsResolution -> {
                        driveStatusFlow.value = "Tap Sync now to refresh Google Drive sign-in." to false
                    }
                }
            }
        }
    }

    fun navigateTo(destination: NavDestination) {
        destinationFlow.value = destination
    }

    fun updateFilters(transform: (FilterState) -> FilterState) {
        filtersFlow.update(transform)
    }

    private suspend fun pushUndo(label: String) {
        val snap = repository.captureSnapshot(label)
        undoStack.update { (it + snap).takeLast(12) }
    }

    fun undoLastAction() {
        val stack = undoStack.value
        if (stack.isEmpty()) return
        val last = stack.last()
        viewModelScope.launch {
            repository.restoreSnapshot(last)
            undoStack.update { it.dropLast(1) }
            emit("Undone: ${last.label}")
        }
    }

    // Filament CRUD
    fun saveFilament(item: FilamentEntity, quantity: Int = 1) {
        val isNew = item.id == 0L
        val qty = if (isNew) quantity.coerceIn(1, 999) else 1
        viewModelScope.launch {
            pushUndo(if (isNew) "Add ${item.brand} ${item.material}" else "Edit ${item.brand} ${item.material}")
            repository.saveFilament(item, isNew, qty)
            refreshLocalBackups()
            emit(
                when {
                    !isNew -> "Updated spool."
                    qty > 1 -> "Added $qty spools to inventory."
                    else -> "Added spool to inventory."
                },
            )
        }
    }

    fun deleteFilament(item: FilamentEntity) {
        viewModelScope.launch {
            pushUndo("Delete ${item.brand} ${item.material}")
            repository.deleteFilament(item)
            refreshLocalBackups()
            emit("Removed spool from inventory.")
        }
    }

    fun setFilamentGroupQuantity(group: FilamentGroup, targetQuantity: Int) {
        val clamped = targetQuantity.coerceAtLeast(0)
        if (clamped == group.quantity) return
        val rep = group.representative
        viewModelScope.launch {
            pushUndo("Set ${rep.brand} ${rep.material} qty to $clamped")
            repository.setFilamentGroupQuantity(group.items, clamped)
            refreshLocalBackups()
            val msg = if (clamped == 0) {
                "Removed ${rep.brand} ${rep.material} (${rep.colorName}) spools."
            } else {
                "Updated ${rep.brand} ${rep.material} quantity to $clamped."
            }
            emit(msg)
        }
    }

    fun logFilamentUsage(item: FilamentEntity, grams: Double, note: String) {
        if (grams <= 0.0) return
        viewModelScope.launch {
            pushUndo("Use ${WorkshopFormat.grams(grams)} of ${item.brand}")
            repository.logFilamentUsage(item, grams, note)
            refreshLocalBackups()
            emit("Logged ${WorkshopFormat.grams(grams)} used.")
        }
    }

    fun addFilamentToShopping(item: FilamentEntity) {
        viewModelScope.launch {
            pushUndo("Add ${item.brand} to shopping list")
            repository.saveShoppingItem(
                ShoppingItemEntity(
                    itemType = ShoppingItemType.FILAMENT,
                    brand = item.brand,
                    name = item.material,
                    spec = item.colorName,
                    colorHex = item.colorHex,
                    diameterMm = item.diameterMm,
                    weightG = item.totalWeightG,
                    quantity = 1,
                    estimatedUnitPrice = item.price,
                    notes = "Reorder spool",
                ),
            )
            emit("Added ${item.brand} ${item.material} to shopping list.")
        }
    }

    // Resin CRUD
    fun saveResin(item: ResinEntity, quantity: Int = 1) {
        val isNew = item.id == 0L
        val qty = if (isNew) quantity.coerceIn(1, 999) else 1
        viewModelScope.launch {
            pushUndo(if (isNew) "Add ${item.brand} ${item.resinType}" else "Edit ${item.brand} ${item.resinType}")
            repository.saveResin(item, isNew, qty)
            refreshLocalBackups()
            emit(
                when {
                    !isNew -> "Updated resin bottle."
                    qty > 1 -> "Added $qty resin bottles to inventory."
                    else -> "Added resin bottle to inventory."
                },
            )
        }
    }

    fun deleteResin(item: ResinEntity) {
        viewModelScope.launch {
            pushUndo("Delete ${item.brand} ${item.resinType}")
            repository.deleteResin(item)
            refreshLocalBackups()
            emit("Removed resin bottle from inventory.")
        }
    }

    fun setResinGroupQuantity(group: ResinGroup, targetQuantity: Int) {
        val clamped = targetQuantity.coerceAtLeast(0)
        if (clamped == group.quantity) return
        val rep = group.representative
        viewModelScope.launch {
            pushUndo("Set ${rep.brand} ${rep.resinType} qty to $clamped")
            repository.setResinGroupQuantity(group.items, clamped)
            refreshLocalBackups()
            val msg = if (clamped == 0) {
                "Removed ${rep.brand} ${rep.resinType} (${rep.colorName}) bottles."
            } else {
                "Updated ${rep.brand} ${rep.resinType} quantity to $clamped."
            }
            emit(msg)
        }
    }

    fun logResinUsage(item: ResinEntity, ml: Double, note: String) {
        if (ml <= 0.0) return
        viewModelScope.launch {
            pushUndo("Use ${WorkshopFormat.ml(ml)} of ${item.brand}")
            repository.logResinUsage(item, ml, note)
            refreshLocalBackups()
            emit("Logged ${WorkshopFormat.ml(ml)} used.")
        }
    }

    fun addResinToShopping(item: ResinEntity) {
        viewModelScope.launch {
            pushUndo("Add ${item.brand} resin to shopping list")
            repository.saveShoppingItem(
                ShoppingItemEntity(
                    itemType = ShoppingItemType.RESIN,
                    brand = item.brand,
                    name = item.resinType,
                    spec = item.colorName,
                    colorHex = item.colorHex,
                    weightG = item.totalVolumeMl,
                    quantity = 1,
                    estimatedUnitPrice = item.price,
                    notes = "Reorder resin (${item.wavelengthNm} nm)",
                ),
            )
            emit("Added ${item.brand} ${item.resinType} to shopping list.")
        }
    }

    // Nozzle CRUD
    fun saveNozzle(item: NozzleEntity) {
        val isNew = item.id == 0L
        viewModelScope.launch {
            pushUndo(if (isNew) "Add ${item.printerBrand} nozzle" else "Edit ${item.printerBrand} nozzle")
            repository.saveNozzle(item, isNew)
            refreshLocalBackups()
            emit(if (isNew) "Added nozzle to inventory." else "Updated nozzle.")
        }
    }

    fun stepNozzleQuantity(item: NozzleEntity, delta: Int) {
        viewModelScope.launch {
            pushUndo("Adjust ${item.printerBrand} nozzle qty")
            repository.updateNozzleQuantity(item, delta)
        }
    }

    fun deleteNozzle(item: NozzleEntity) {
        viewModelScope.launch {
            pushUndo("Delete ${item.printerBrand} nozzle")
            repository.deleteNozzle(item)
            refreshLocalBackups()
            emit("Removed nozzle from inventory.")
        }
    }

    fun setNozzleGroupQuantity(group: NozzleGroup, targetQuantity: Int) {
        val clamped = targetQuantity.coerceAtLeast(0)
        if (clamped == group.quantity && group.items.size == 1) return
        val rep = group.representative
        viewModelScope.launch {
            pushUndo("Set ${rep.printerBrand} ${WorkshopFormat.mm(rep.diameterMm)} nozzle qty to $clamped")
            repository.setNozzleGroupQuantity(group.items, clamped)
            refreshLocalBackups()
            emit("Updated ${rep.printerBrand} ${rep.system} nozzle quantity to $clamped.")
        }
    }

    fun addNozzleToShopping(item: NozzleEntity) {
        viewModelScope.launch {
            pushUndo("Add ${item.printerBrand} nozzle to shopping list")
            repository.saveShoppingItem(
                ShoppingItemEntity(
                    itemType = ShoppingItemType.NOZZLE,
                    brand = item.printerBrand,
                    name = item.system,
                    spec = item.material,
                    diameterMm = item.diameterMm,
                    quantity = 1,
                    estimatedUnitPrice = item.unitPrice,
                    notes = "Reorder nozzle",
                ),
            )
            emit("Added ${item.printerBrand} ${WorkshopFormat.mm(item.diameterMm)} nozzle to shopping list.")
        }
    }

    // Shopping list CRUD
    fun saveShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            pushUndo(if (item.id == 0L) "Add shopping item" else "Edit shopping item")
            repository.saveShoppingItem(item)
            emit(if (item.id == 0L) "Added to shopping list." else "Updated shopping item.")
        }
    }

    fun deleteShoppingItem(item: ShoppingItemEntity) {
        viewModelScope.launch {
            pushUndo("Delete shopping item")
            repository.deleteShoppingItem(item)
            emit("Removed from shopping list.")
        }
    }

    fun markShoppingItemBought(item: ShoppingItemEntity) {
        if (item.purchased) return
        viewModelScope.launch {
            pushUndo("Mark ${item.brand} ${item.name} bought")
            repository.markShoppingItemBought(item)
            refreshLocalBackups()
            emit("Marked as bought and added to inventory.")
        }
    }

    fun clearShoppingList() {
        viewModelScope.launch {
            pushUndo("Clear shopping list")
            repository.clearShoppingList()
            emit("Cleared shopping list.")
        }
    }

    fun addLowStockToShoppingList() {
        viewModelScope.launch {
            pushUndo("Add low-stock items to list")
            val added = repository.addLowStockToShoppingList()
            if (added == 0) {
                undoStack.update { it.dropLast(1) }
                emit("No new low-stock items to add.")
            } else {
                emit("Added $added low-stock item${if (added == 1) "" else "s"} to shopping list.")
            }
        }
    }

    // Settings
    fun saveSettings(settings: AppSettings) {
        viewModelScope.launch {
            repository.updateSettings(settings)
            emit("Settings saved.")
        }
    }

    fun setCheckUpdatesOnStart(enabled: Boolean) {
        viewModelScope.launch {
            repository.setCheckUpdatesOnStart(enabled)
        }
    }

    fun checkForUpdates() {
        val current = updateCheckFlow.value
        if (current is UpdateCheckState.Checking || current is UpdateCheckState.Downloading) return
        viewModelScope.launch {
            updateCheckFlow.value = UpdateCheckState.Checking
            val result = UpdateChecker.checkLatestRelease()
            updateCheckFlow.value = result
            if (result is UpdateCheckState.UpdateAvailable) {
                showUpdateDialogFlow.value = true
            }
        }
    }

    fun openUpdateDialog() {
        val state = updateCheckFlow.value
        if (state is UpdateCheckState.UpdateAvailable ||
            state is UpdateCheckState.Downloading ||
            state is UpdateCheckState.ReadyToInstall
        ) {
            showUpdateDialogFlow.value = true
        }
    }

    fun dismissUpdateDialog() {
        showUpdateDialogFlow.value = false
    }

    fun downloadAndInstallUpdate(context: Context, latestVersion: String, apkUrl: String) {
        if (updateCheckFlow.value is UpdateCheckState.Downloading) return
        showUpdateDialogFlow.value = true
        updateCheckFlow.value = UpdateCheckState.Downloading(latestVersion, 0f)
        viewModelScope.launch {
            val result = UpdateChecker.downloadApk(context.applicationContext, apkUrl) { progress ->
                updateCheckFlow.value = UpdateCheckState.Downloading(latestVersion, progress)
            }
            result.onSuccess { file ->
                updateCheckFlow.value = UpdateCheckState.ReadyToInstall(latestVersion, file.absolutePath)
                val launched = runCatching { UpdateChecker.installApk(context, file) }.getOrElse {
                    emit("Could not open installer: ${it.message ?: "unknown error"}")
                    return@onSuccess
                }
                if (launched) {
                    showUpdateDialogFlow.value = false
                } else {
                    emit("Allow \"Install unknown apps\" for Nias Workshop, then tap Install now.")
                }
            }.onFailure { err ->
                showUpdateDialogFlow.value = false
                updateCheckFlow.value = UpdateCheckState.Error(
                    "Download failed: ${err.message ?: "please try again later."}",
                )
                emit("Update download failed.")
            }
        }
    }

    fun installDownloadedUpdate(context: Context, latestVersion: String, apkFilePath: String) {
        val file = File(apkFilePath)
        if (!file.exists()) {
            emit("Downloaded file not found. Checking for update again...")
            checkForUpdates()
            return
        }
        viewModelScope.launch {
            val launched = runCatching { UpdateChecker.installApk(context, file) }.getOrElse {
                emit("Could not open installer: ${it.message ?: "unknown error"}")
                return@launch
            }
            if (launched) {
                showUpdateDialogFlow.value = false
            } else {
                emit("Allow \"Install unknown apps\" for Nias Workshop, then tap Install now.")
            }
        }
    }

    fun saveUpdateToDownloads(context: Context, latestVersion: String, apkFilePath: String) {
        val file = File(apkFilePath)
        if (!file.exists()) {
            emit("Downloaded file not found. Checking for update again...")
            checkForUpdates()
            return
        }
        viewModelScope.launch {
            val res = UpdateChecker.saveApkToDownloads(context, file, latestVersion)
            res.onSuccess { msg ->
                showUpdateDialogFlow.value = false
                emit(msg)
            }.onFailure { err ->
                emit("Could not save APK: ${err.message ?: "unknown error"}")
            }
        }
    }

    // Export / Import / Sync
    fun performExport(uri: Uri, action: PendingExportAction) {
        val state = uiState.value
        viewModelScope.launch {
            val content = when (action) {
                PendingExportAction.ExportBackupJson -> repository.buildBackupJson()
                PendingExportAction.ExportInventoryCsv -> syncManager.exportInventoryCsv(state.filaments, state.nozzles, state.resins)
                PendingExportAction.ExportCsvTemplate -> syncManager.csvTemplate()
                PendingExportAction.ExportReadableList -> syncManager.formatReadableList(state.filaments, state.nozzles, state.settings.currencySymbol, state.resins)
                PendingExportAction.ExportShoppingCsv -> syncManager.exportShoppingCsv(state.shoppingItems)
                PendingExportAction.ExportHistoryCsv -> syncManager.exportHistoryCsv(state.historyEvents)
            }
            val result = repository.writeToUri(uri, content)
            if (result.isSuccess) {
                emit("Export saved successfully.")
            } else {
                emit("Export failed: ${result.exceptionOrNull()?.message ?: "unknown error"}")
            }
        }
    }

    fun importBackupFromUri(uri: Uri) {
        viewModelScope.launch {
            pushUndo("Import backup")
            val text = repository.readFromUri(uri).getOrElse {
                undoStack.update { s -> s.dropLast(1) }
                emit("Could not read backup file.")
                return@launch
            }
            val result = repository.importBackupJson(text)
            if (result.isSuccess) {
                refreshLocalBackups()
                emit("Imported ${result.getOrDefault(0)} items from backup.")
            } else {
                undoStack.update { s -> s.dropLast(1) }
                emit(result.exceptionOrNull()?.message ?: "Backup import failed.")
            }
        }
    }

    fun importCsvFromUri(uri: Uri) {
        viewModelScope.launch {
            pushUndo("Import CSV")
            val text = repository.readFromUri(uri).getOrElse {
                undoStack.update { s -> s.dropLast(1) }
                emit("Could not read CSV file.")
                return@launch
            }
            val result = repository.importCsv(text)
            if (result.isSuccess) {
                refreshLocalBackups()
                emit("Imported ${result.getOrDefault(0)} rows from CSV.")
            } else {
                undoStack.update { s -> s.dropLast(1) }
                emit(result.exceptionOrNull()?.message ?: "CSV import failed.")
            }
        }
    }

    fun linkSyncFile(context: Context, uri: Uri, autoSync: Boolean = true) {
        runCatching {
            val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            context.contentResolver.takePersistableUriPermission(uri, flags)
        }
        val displayName = resolveDisplayName(context, uri)
        viewModelScope.launch {
            repository.setSyncFile(uri.toString(), displayName, autoSync)
            emit("Linked sync file: $displayName")
        }
    }

    fun setAutoSync(enabled: Boolean) {
        val current = uiState.value.settings
        viewModelScope.launch {
            repository.setSyncFile(current.syncFileUri, current.syncFileName, enabled)
        }
    }

    fun unlinkSyncFile() {
        viewModelScope.launch {
            repository.setSyncFile("", "", false)
            emit("Unlinked sync file.")
        }
    }

    fun pushToSyncFile() {
        viewModelScope.launch {
            val res = repository.pushToLinkedSyncFile()
            if (res.isSuccess) {
                emit("Saved inventory to linked sync file.")
            } else {
                emit(res.exceptionOrNull()?.message ?: "Sync save failed.")
            }
        }
    }

    fun pullFromSyncFile() {
        viewModelScope.launch {
            pushUndo("Load from sync file")
            val res = repository.pullFromLinkedSyncFile()
            if (res.isSuccess) {
                refreshLocalBackups()
                emit("Loaded ${res.getOrDefault(0)} items from linked sync file.")
            } else {
                undoStack.update { it.dropLast(1) }
                emit(res.exceptionOrNull()?.message ?: "Sync load failed.")
            }
        }
    }

    // Google Drive API sync
    fun performDriveSmartSync(accessToken: String) {
        if (driveSyncingFlow.value) return
        viewModelScope.launch {
            driveSyncingFlow.value = true
            driveStatusFlow.value = "Syncing with Google Drive..." to false
            val res = repository.smartSyncWithGoogleDrive(accessToken)
            driveSyncingFlow.value = false
            res.onSuccess { msg ->
                refreshLocalBackups()
                driveStatusFlow.value = msg to false
                emit(msg)
            }.onFailure { err ->
                val msg = err.message ?: "Google Drive sync failed."
                driveStatusFlow.value = msg to true
                emit(msg)
            }
        }
    }

    fun pushToGoogleDrive(accessToken: String) {
        if (driveSyncingFlow.value) return
        viewModelScope.launch {
            driveSyncingFlow.value = true
            driveStatusFlow.value = "Uploading to Google Drive..." to false
            val res = repository.pushToGoogleDrive(accessToken)
            driveSyncingFlow.value = false
            res.onSuccess {
                val msg = "Uploaded inventory to Google Drive (Nias Workshop/NiasWorkshop-sync.json)."
                driveStatusFlow.value = msg to false
                emit(msg)
            }.onFailure { err ->
                val msg = err.message ?: "Google Drive upload failed."
                driveStatusFlow.value = msg to true
                emit(msg)
            }
        }
    }

    fun pullFromGoogleDrive(accessToken: String) {
        if (driveSyncingFlow.value) return
        viewModelScope.launch {
            driveSyncingFlow.value = true
            driveStatusFlow.value = "Downloading from Google Drive..." to false
            pushUndo("Load from Google Drive")
            val res = repository.pullFromGoogleDrive(accessToken)
            driveSyncingFlow.value = false
            res.onSuccess { count ->
                refreshLocalBackups()
                val msg = "Loaded $count items from Google Drive."
                driveStatusFlow.value = msg to false
                emit(msg)
            }.onFailure { err ->
                undoStack.update { it.dropLast(1) }
                val msg = err.message ?: "Google Drive download failed."
                driveStatusFlow.value = msg to true
                emit(msg)
            }
        }
    }

    fun setDriveStatus(message: String?, isError: Boolean = false) {
        driveStatusFlow.value = message to isError
    }

    fun setGoogleDriveAutoSync(enabled: Boolean) {
        viewModelScope.launch {
            repository.setGoogleDriveAutoSync(enabled)
        }
    }

    fun disconnectGoogleDrive() {
        viewModelScope.launch {
            repository.disconnectGoogleDrive()
            driveStatusFlow.value = "Disconnected Google Drive." to false
            emit("Disconnected Google Drive.")
        }
    }

    fun createLocalBackupNow() {
        viewModelScope.launch {
            val file = repository.saveLocalAutoBackup("manual")
            refreshLocalBackups()
            emit(if (file != null) "Snapshot saved locally." else "Could not create snapshot.")
        }
    }

    fun restoreLocalBackup(fileName: String) {
        viewModelScope.launch {
            pushUndo("Restore snapshot")
            val res = repository.restoreLocalBackup(fileName)
            if (res.isSuccess) {
                refreshLocalBackups()
                emit("Restored ${res.getOrDefault(0)} items from snapshot.")
            } else {
                undoStack.update { it.dropLast(1) }
                emit(res.exceptionOrNull()?.message ?: "Could not restore snapshot.")
            }
        }
    }

    fun deleteLocalBackup(fileName: String) {
        viewModelScope.launch {
            repository.deleteLocalBackup(fileName)
            refreshLocalBackups()
            emit("Deleted snapshot.")
        }
    }

    fun refreshLocalBackups() {
        viewModelScope.launch {
            localBackupsFlow.value = repository.listLocalBackups()
        }
    }

    fun emitMessage(msg: String) = emit(msg)

    private fun emit(message: String) {
        _messages.tryEmit(message)
    }

    private fun resolveDisplayName(context: Context, uri: Uri): String {
        return runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) cursor.getString(idx) else null
            }
        }.getOrNull() ?: uri.lastPathSegment?.substringAfterLast('/') ?: "nias_workshop_backup.json"
    }
}
