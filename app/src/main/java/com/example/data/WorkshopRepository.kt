package com.example.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import java.io.File

class WorkshopRepository(
    private val context: Context,
    private val dao: WorkshopDao,
    private val settingsStore: SettingsStore,
    private val syncManager: BackupSyncManager = BackupSyncManager(),
) {
    val filaments: Flow<List<FilamentEntity>> = dao.observeFilaments()
    val resins: Flow<List<ResinEntity>> = dao.observeResins()
    val nozzles: Flow<List<NozzleEntity>> = dao.observeNozzles()
    val shoppingItems: Flow<List<ShoppingItemEntity>> = dao.observeShoppingItems()
    val historyEvents: Flow<List<HistoryEventEntity>> = dao.observeHistoryEvents()
    val settings: Flow<AppSettings> = settingsStore.settingsFlow

    private val localBackupsDir: File
        get() = File(context.filesDir, "backups").apply { mkdirs() }

    suspend fun captureSnapshot(label: String): InventorySnapshot = InventorySnapshot(
        label = label,
        timestampMillis = System.currentTimeMillis(),
        filaments = dao.getAllFilaments(),
        resins = dao.getAllResins(),
        nozzles = dao.getAllNozzles(),
        shoppingItems = dao.getAllShoppingItems(),
        historyEvents = dao.getAllHistoryEvents(),
    )

    suspend fun restoreSnapshot(snapshot: InventorySnapshot) {
        dao.replaceAll(
            filaments = snapshot.filaments,
            resins = snapshot.resins,
            nozzles = snapshot.nozzles,
            shoppingItems = snapshot.shoppingItems,
            historyEvents = snapshot.historyEvents,
        )
        maybeAutoSync()
    }

    suspend fun saveFilament(item: FilamentEntity, isNew: Boolean, quantity: Int = 1): Long {
        val now = System.currentTimeMillis()
        val qty = if (isNew) quantity.coerceIn(1, 999) else 1
        val id = dao.insertFilament(item.copy(updatedAtMillis = now))
        if (isNew && qty > 1) {
            dao.insertFilaments(List(qty - 1) { item.copy(id = 0L, updatedAtMillis = now) })
        }
        if (isNew && item.price > 0.0) {
            addHistory(
                HistoryEventEntity(
                    timestampMillis = now,
                    eventType = HistoryEventType.PURCHASE,
                    brand = item.brand,
                    itemLabel = if (qty > 1) {
                        "${item.brand} ${item.material} (${item.colorName}) ×$qty"
                    } else {
                        "${item.brand} ${item.material} (${item.colorName})"
                    },
                    filamentId = id,
                    gramsDelta = item.totalWeightG * qty,
                    spendAmount = item.price * qty,
                    note = if (qty > 1) "Added $qty spools" else "Added new spool",
                ),
            )
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
        return id
    }

    suspend fun deleteFilament(item: FilamentEntity) {
        dao.deleteFilament(item)
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun setFilamentGroupQuantity(items: List<FilamentEntity>, targetQuantity: Int) {
        if (items.isEmpty()) return
        val newQty = targetQuantity.coerceAtLeast(0)
        val currentQty = items.size
        if (newQty == currentQty) return

        val now = System.currentTimeMillis()
        val template = items.first()
        if (newQty > currentQty) {
            val copies = List(newQty - currentQty) {
                template.copy(id = 0L, updatedAtMillis = now)
            }
            dao.insertFilaments(copies)
        } else {
            val toDelete = items.sortedByDescending { it.id }.take(currentQty - newQty)
            toDelete.forEach { dao.deleteFilament(it) }
        }
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = if (newQty > currentQty) HistoryEventType.PURCHASE else HistoryEventType.USE,
                brand = template.brand,
                itemLabel = "${template.brand} ${template.material} (${template.colorName})",
                filamentId = template.id,
                note = "Spool quantity $currentQty → $newQty (${WorkshopFormat.grams(template.remainingWeightG)} each)",
            ),
        )
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun logFilamentUsage(item: FilamentEntity, gramsUsed: Double, note: String) {
        val now = System.currentTimeMillis()
        val actualUsed = gramsUsed.coerceIn(0.0, item.remainingWeightG)
        val newRemaining = (item.remainingWeightG - actualUsed).coerceAtLeast(0.0)
        dao.updateFilament(item.copy(remainingWeightG = newRemaining, updatedAtMillis = now))
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = HistoryEventType.USE,
                brand = item.brand,
                itemLabel = "${item.brand} ${item.material} (${item.colorName})",
                filamentId = item.id,
                gramsDelta = -actualUsed,
                note = note.ifBlank { "Logged print usage" },
            ),
        )
        if (newRemaining <= 0.0 && item.remainingWeightG > 0.0) {
            addHistory(
                HistoryEventEntity(
                    timestampMillis = now + 1,
                    eventType = HistoryEventType.FINISHED,
                    brand = item.brand,
                    itemLabel = "${item.brand} ${item.material} (${item.colorName})",
                    filamentId = item.id,
                    gramsDelta = 0.0,
                    note = "Spool finished",
                ),
            )
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun saveResin(item: ResinEntity, isNew: Boolean, quantity: Int = 1): Long {
        val now = System.currentTimeMillis()
        val qty = if (isNew) quantity.coerceIn(1, 999) else 1
        val id = dao.insertResin(item.copy(updatedAtMillis = now))
        if (isNew && qty > 1) {
            dao.insertResins(List(qty - 1) { item.copy(id = 0L, updatedAtMillis = now) })
        }
        if (isNew && item.price > 0.0) {
            addHistory(
                HistoryEventEntity(
                    timestampMillis = now,
                    eventType = HistoryEventType.PURCHASE,
                    brand = item.brand,
                    itemLabel = if (qty > 1) {
                        "${item.brand} ${item.resinType} (${item.colorName}) ×$qty"
                    } else {
                        "${item.brand} ${item.resinType} (${item.colorName})"
                    },
                    resinId = id,
                    mlDelta = item.totalVolumeMl * qty,
                    spendAmount = item.price * qty,
                    note = if (qty > 1) "Added $qty resin bottles" else "Added new resin bottle",
                ),
            )
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
        return id
    }

    suspend fun deleteResin(item: ResinEntity) {
        dao.deleteResin(item)
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun setResinGroupQuantity(items: List<ResinEntity>, targetQuantity: Int) {
        if (items.isEmpty()) return
        val newQty = targetQuantity.coerceAtLeast(0)
        val currentQty = items.size
        if (newQty == currentQty) return

        val now = System.currentTimeMillis()
        val template = items.first()
        if (newQty > currentQty) {
            val copies = List(newQty - currentQty) {
                template.copy(id = 0L, updatedAtMillis = now)
            }
            dao.insertResins(copies)
        } else {
            val toDelete = items.sortedByDescending { it.id }.take(currentQty - newQty)
            toDelete.forEach { dao.deleteResin(it) }
        }
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = if (newQty > currentQty) HistoryEventType.PURCHASE else HistoryEventType.RESIN,
                brand = template.brand,
                itemLabel = "${template.brand} ${template.resinType} (${template.colorName})",
                resinId = template.id,
                note = "Bottle quantity $currentQty → $newQty (${WorkshopFormat.ml(template.remainingVolumeMl)} each)",
            ),
        )
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun logResinUsage(item: ResinEntity, mlUsed: Double, note: String) {
        val now = System.currentTimeMillis()
        val actualUsed = mlUsed.coerceIn(0.0, item.remainingVolumeMl)
        val newRemaining = (item.remainingVolumeMl - actualUsed).coerceAtLeast(0.0)
        dao.updateResin(item.copy(remainingVolumeMl = newRemaining, updatedAtMillis = now))
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = HistoryEventType.RESIN,
                brand = item.brand,
                itemLabel = "${item.brand} ${item.resinType} (${item.colorName})",
                resinId = item.id,
                mlDelta = -actualUsed,
                note = note.ifBlank { "Logged resin usage" },
            ),
        )
        if (newRemaining <= 0.0 && item.remainingVolumeMl > 0.0) {
            addHistory(
                HistoryEventEntity(
                    timestampMillis = now + 1,
                    eventType = HistoryEventType.FINISHED,
                    brand = item.brand,
                    itemLabel = "${item.brand} ${item.resinType} (${item.colorName})",
                    resinId = item.id,
                    note = "Resin bottle finished",
                ),
            )
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun saveNozzle(item: NozzleEntity, isNew: Boolean): Long {
        val now = System.currentTimeMillis()
        val id = dao.insertNozzle(item.copy(updatedAtMillis = now))
        if (isNew && item.unitPrice > 0.0 && item.quantity > 0) {
            addHistory(
                HistoryEventEntity(
                    timestampMillis = now,
                    eventType = HistoryEventType.PURCHASE,
                    brand = item.printerBrand,
                    itemLabel = "${item.printerBrand} ${item.system} ${WorkshopFormat.mm(item.diameterMm)} ${item.material} (×${item.quantity})",
                    spendAmount = item.unitPrice * item.quantity,
                    note = "Added nozzle stock",
                ),
            )
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
        return id
    }

    suspend fun updateNozzleQuantity(item: NozzleEntity, delta: Int) {
        val newQty = (item.quantity + delta).coerceAtLeast(0)
        if (newQty == item.quantity) return
        val now = System.currentTimeMillis()
        dao.updateNozzle(item.copy(quantity = newQty, updatedAtMillis = now))
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = HistoryEventType.NOZZLE,
                brand = item.printerBrand,
                itemLabel = "${item.printerBrand} ${item.system} ${WorkshopFormat.mm(item.diameterMm)} ${item.material}",
                note = "Quantity ${item.quantity} → $newQty",
            ),
        )
        maybeAutoSync()
    }

    suspend fun deleteNozzle(item: NozzleEntity) {
        dao.deleteNozzle(item)
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun setNozzleGroupQuantity(items: List<NozzleEntity>, targetQuantity: Int) {
        if (items.isEmpty()) return
        val newQty = targetQuantity.coerceAtLeast(0)
        val currentQty = items.sumOf { it.quantity }
        if (newQty == currentQty && items.size == 1) return

        val now = System.currentTimeMillis()
        val primary = items.first()
        dao.updateNozzle(primary.copy(quantity = newQty, updatedAtMillis = now))
        if (items.size > 1) {
            items.drop(1).forEach { dao.deleteNozzle(it) }
        }
        addHistory(
            HistoryEventEntity(
                timestampMillis = now,
                eventType = HistoryEventType.NOZZLE,
                brand = primary.printerBrand,
                itemLabel = "${primary.printerBrand} ${primary.system} ${WorkshopFormat.mm(primary.diameterMm)} ${primary.material}",
                note = "Quantity $currentQty → $newQty",
            ),
        )
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun saveShoppingItem(item: ShoppingItemEntity): Long {
        val id = dao.insertShoppingItem(item)
        maybeAutoSync()
        return id
    }

    suspend fun deleteShoppingItem(item: ShoppingItemEntity) {
        dao.deleteShoppingItem(item)
        maybeAutoSync()
    }

    suspend fun clearShoppingList() {
        dao.clearShoppingItems()
        maybeAutoSync()
    }

    suspend fun markShoppingItemBought(item: ShoppingItemEntity) {
        val now = System.currentTimeMillis()
        dao.updateShoppingItem(item.copy(purchased = true))
        when (item.itemType) {
            ShoppingItemType.FILAMENT -> {
                repeat(item.quantity.coerceAtLeast(1)) {
                    val fId = dao.insertFilament(
                        FilamentEntity(
                            brand = item.brand,
                            material = item.name,
                            colorName = item.spec.ifBlank { "Standard" },
                            colorHex = item.colorHex,
                            diameterMm = item.diameterMm,
                            totalWeightG = item.weightG,
                            remainingWeightG = item.weightG,
                            price = item.estimatedUnitPrice,
                            purchaseDate = WorkshopFormat.dateShort(now),
                            notes = item.notes,
                            updatedAtMillis = now,
                        ),
                    )
                    addHistory(
                        HistoryEventEntity(
                            timestampMillis = now,
                            eventType = HistoryEventType.PURCHASE,
                            brand = item.brand,
                            itemLabel = "${item.brand} ${item.name} (${item.spec.ifBlank { "Standard" }})",
                            filamentId = fId,
                            gramsDelta = item.weightG,
                            spendAmount = item.estimatedUnitPrice,
                            note = "Purchased from shopping list",
                        ),
                    )
                }
            }

            ShoppingItemType.RESIN -> {
                repeat(item.quantity.coerceAtLeast(1)) {
                    val rId = dao.insertResin(
                        ResinEntity(
                            brand = item.brand,
                            resinType = item.name,
                            colorName = item.spec.ifBlank { "Grey" },
                            colorHex = item.colorHex,
                            wavelengthNm = ResinCatalog.defaultWavelengthForBrand(item.brand, item.name),
                            totalVolumeMl = item.weightG,
                            remainingVolumeMl = item.weightG,
                            price = item.estimatedUnitPrice,
                            purchaseDate = WorkshopFormat.dateShort(now),
                            notes = item.notes,
                            updatedAtMillis = now,
                        ),
                    )
                    addHistory(
                        HistoryEventEntity(
                            timestampMillis = now,
                            eventType = HistoryEventType.PURCHASE,
                            brand = item.brand,
                            itemLabel = "${item.brand} ${item.name} (${item.spec.ifBlank { "Grey" }})",
                            resinId = rId,
                            mlDelta = item.weightG,
                            spendAmount = item.estimatedUnitPrice,
                            note = "Purchased resin from shopping list",
                        ),
                    )
                }
            }

            ShoppingItemType.NOZZLE -> {
                dao.insertNozzle(
                    NozzleEntity(
                        printerBrand = item.brand,
                        system = item.name,
                        diameterMm = item.diameterMm,
                        material = item.spec.ifBlank { "Brass" },
                        quantity = item.quantity.coerceAtLeast(1),
                        unitPrice = item.estimatedUnitPrice,
                        notes = item.notes,
                        updatedAtMillis = now,
                    ),
                )
                addHistory(
                    HistoryEventEntity(
                        timestampMillis = now,
                        eventType = HistoryEventType.PURCHASE,
                        brand = item.brand,
                        itemLabel = "${item.brand} ${item.name} ${WorkshopFormat.mm(item.diameterMm)} (×${item.quantity})",
                        spendAmount = item.estimatedUnitPrice * item.quantity,
                        note = "Purchased from shopping list",
                    ),
                )
            }

            else -> {
                addHistory(
                    HistoryEventEntity(
                        timestampMillis = now,
                        eventType = HistoryEventType.PURCHASE,
                        brand = item.brand,
                        itemLabel = "${item.brand} ${item.name} (×${item.quantity})",
                        spendAmount = item.estimatedUnitPrice * item.quantity,
                        note = "Purchased supply from shopping list",
                    ),
                )
            }
        }
        saveLocalAutoBackup("auto")
        maybeAutoSync()
    }

    suspend fun addLowStockToShoppingList(): Int {
        val settings = settingsStore.getSettings()
        val existing = dao.getAllShoppingItems().filterNot { it.purchased }
        val filaments = dao.getAllFilaments()
        val resins = dao.getAllResins()
        val nozzles = dao.getAllNozzles()
        var added = 0

        filaments.forEach { f ->
            val threshold = f.lowStockThresholdG ?: settings.filamentLowStockG
            if (f.remainingWeightG <= threshold) {
                val alreadyListed = existing.any {
                    it.itemType == ShoppingItemType.FILAMENT &&
                        it.brand.equals(f.brand, true) &&
                        it.name.equals(f.material, true) &&
                        it.spec.equals(f.colorName, true)
                }
                if (!alreadyListed) {
                    dao.insertShoppingItem(
                        ShoppingItemEntity(
                            itemType = ShoppingItemType.FILAMENT,
                            brand = f.brand,
                            name = f.material,
                            spec = f.colorName,
                            colorHex = f.colorHex,
                            diameterMm = f.diameterMm,
                            weightG = f.totalWeightG,
                            quantity = 1,
                            estimatedUnitPrice = f.price,
                            notes = "Auto-added (low stock: ${WorkshopFormat.grams(f.remainingWeightG)})",
                        ),
                    )
                    added++
                }
            }
        }

        resins.forEach { r ->
            val threshold = r.lowStockThresholdMl ?: settings.resinLowStockMl
            if (r.remainingVolumeMl <= threshold) {
                val alreadyListed = existing.any {
                    it.itemType == ShoppingItemType.RESIN &&
                        it.brand.equals(r.brand, true) &&
                        it.name.equals(r.resinType, true) &&
                        it.spec.equals(r.colorName, true)
                }
                if (!alreadyListed) {
                    dao.insertShoppingItem(
                        ShoppingItemEntity(
                            itemType = ShoppingItemType.RESIN,
                            brand = r.brand,
                            name = r.resinType,
                            spec = r.colorName,
                            colorHex = r.colorHex,
                            weightG = r.totalVolumeMl,
                            quantity = 1,
                            estimatedUnitPrice = r.price,
                            notes = "Auto-added (low stock: ${WorkshopFormat.ml(r.remainingVolumeMl)})",
                        ),
                    )
                    added++
                }
            }
        }

        nozzles.forEach { n ->
            val threshold = n.lowStockThreshold ?: settings.nozzleLowStockQty
            if (n.quantity <= threshold) {
                val alreadyListed = existing.any {
                    it.itemType == ShoppingItemType.NOZZLE &&
                        it.brand.equals(n.printerBrand, true) &&
                        it.name.equals(n.system, true) &&
                        it.diameterMm == n.diameterMm &&
                        it.spec.equals(n.material, true)
                }
                if (!alreadyListed) {
                    dao.insertShoppingItem(
                        ShoppingItemEntity(
                            itemType = ShoppingItemType.NOZZLE,
                            brand = n.printerBrand,
                            name = n.system,
                            spec = n.material,
                            diameterMm = n.diameterMm,
                            quantity = 1,
                            estimatedUnitPrice = n.unitPrice,
                            notes = "Auto-added (low stock: ${n.quantity} left)",
                        ),
                    )
                    added++
                }
            }
        }
        if (added > 0) maybeAutoSync()
        return added
    }

    suspend fun updateSettings(settings: AppSettings) = settingsStore.updateSettings(settings)

    suspend fun setCheckUpdatesOnStart(enabled: Boolean) = settingsStore.setCheckUpdatesOnStart(enabled)

    @Volatile
    private var cachedDriveAccessToken: String? = null

    fun setDriveAccessToken(token: String?) {
        cachedDriveAccessToken = token
    }

    suspend fun setSyncFile(uri: String, displayName: String, autoSync: Boolean) =
        settingsStore.setSyncFile(uri, displayName, autoSync)

    suspend fun setGoogleDriveAutoSync(enabled: Boolean) =
        settingsStore.setGoogleDriveAutoSync(enabled)

    suspend fun disconnectGoogleDrive() {
        cachedDriveAccessToken = null
        settingsStore.disconnectGoogleDrive()
    }

    suspend fun buildBackupJson(): String {
        val backup = WorkshopBackup(
            schemaVersion = 2,
            appVersion = UpdateChecker.CURRENT_VERSION,
            platform = "android",
            exportedAtMillis = System.currentTimeMillis(),
            filaments = dao.getAllFilaments(),
            resins = dao.getAllResins(),
            nozzles = dao.getAllNozzles(),
            shoppingItems = dao.getAllShoppingItems(),
            historyEvents = dao.getAllHistoryEvents(),
            settings = settingsStore.getSettings().copy(syncFileUri = "", syncFileName = ""),
        )
        return syncManager.encodeBackup(backup)
    }

    /**
     * Builds JSON in the exact Windows .NET "NiasWorkshopInventoryBackup" (Version 1 / SchemaVersion 2)
     * format so Google Drive sync works directly with the Windows desktop app.
     */
    suspend fun buildWindowsBackupJson(): String = withContext(Dispatchers.IO) {
        WindowsBackupConverter.encodeAsWindowsBackup(
            filaments = dao.getAllFilaments(),
            resins = dao.getAllResins(),
            nozzles = dao.getAllNozzles(),
            shoppingItems = dao.getAllShoppingItems(),
            historyEvents = dao.getAllHistoryEvents(),
            exportedAtMillis = System.currentTimeMillis(),
        )
    }

    suspend fun importBackupJson(json: String): Result<Int> = withContext(Dispatchers.IO) {
        val backup = if (WindowsBackupConverter.isWindowsBackup(json)) {
            WindowsBackupConverter.decodeWindowsBackup(json)
        } else {
            syncManager.decodeBackup(json)
        } ?: return@withContext Result.failure(
            IllegalArgumentException("File is not a valid Nias Workshop JSON backup."),
        )
        saveLocalAutoBackup("pre_import")
        dao.replaceAll(
            filaments = backup.filaments,
            resins = backup.resins,
            nozzles = backup.nozzles,
            shoppingItems = backup.shoppingItems,
            historyEvents = backup.historyEvents,
        )
        backup.settings?.let { imported ->
            val current = settingsStore.getSettings()
            settingsStore.updateSettings(
                imported.copy(
                    syncFileUri = current.syncFileUri,
                    syncFileName = current.syncFileName,
                    autoSyncToFile = current.autoSyncToFile,
                    lastSyncedAtMillis = System.currentTimeMillis(),
                    googleDriveEnabled = current.googleDriveEnabled,
                    googleDriveAutoSync = current.googleDriveAutoSync,
                    googleDriveFolderId = current.googleDriveFolderId,
                    googleDriveFileId = current.googleDriveFileId,
                    googleDriveLastSyncedMillis = current.googleDriveLastSyncedMillis,
                ),
            )
        }
        Result.success(backup.filaments.size + backup.resins.size + backup.nozzles.size + backup.shoppingItems.size)
    }

    suspend fun importCsv(csv: String): Result<Int> = withContext(Dispatchers.IO) {
        val (filaments, resins, nozzles) = syncManager.parseInventoryCsv(csv)
        if (filaments.isEmpty() && resins.isEmpty() && nozzles.isEmpty()) {
            return@withContext Result.failure(IllegalArgumentException("No valid FILAMENT, RESIN, or NOZZLE rows found in CSV."))
        }
        if (filaments.isNotEmpty()) dao.insertFilaments(filaments)
        if (resins.isNotEmpty()) dao.insertResins(resins)
        if (nozzles.isNotEmpty()) dao.insertNozzles(nozzles)
        saveLocalAutoBackup("pre_csv")
        maybeAutoSync()
        Result.success(filaments.size + resins.size + nozzles.size)
    }

    suspend fun saveLocalAutoBackup(prefix: String): File? = withContext(Dispatchers.IO) {
        runCatching {
            val json = buildBackupJson()
            val stamp = System.currentTimeMillis()
            val file = File(localBackupsDir, "${prefix}_$stamp.json")
            file.writeText(json)
            // Keep latest 15 local snapshots
            localBackupsDir.listFiles()
                ?.sortedByDescending { it.lastModified() }
                ?.drop(15)
                ?.forEach { it.delete() }
            file
        }.getOrNull()
    }

    suspend fun listLocalBackups(): List<LocalBackupMeta> = withContext(Dispatchers.IO) {
        localBackupsDir.listFiles()
            ?.filter { it.extension == "json" }
            ?.sortedByDescending { it.lastModified() }
            ?.map { f ->
                val count = runCatching {
                    val text = f.readText()
                    val b = if (WindowsBackupConverter.isWindowsBackup(text)) {
                        WindowsBackupConverter.decodeWindowsBackup(text)
                    } else {
                        syncManager.decodeBackup(text)
                    }
                    b?.let { it.filaments.size + it.resins.size + it.nozzles.size + it.shoppingItems.size } ?: 0
                }.getOrDefault(0)
                LocalBackupMeta(
                    fileName = f.name,
                    timestampMillis = f.lastModified(),
                    sizeBytes = f.length(),
                    itemCount = count,
                )
            } ?: emptyList()
    }

    suspend fun restoreLocalBackup(fileName: String): Result<Int> = withContext(Dispatchers.IO) {
        val file = File(localBackupsDir, fileName)
        if (!file.exists()) return@withContext Result.failure(IllegalArgumentException("Backup snapshot not found."))
        importBackupJson(file.readText())
    }

    suspend fun deleteLocalBackup(fileName: String) = withContext(Dispatchers.IO) {
        File(localBackupsDir, fileName).delete()
    }

    suspend fun writeToUri(uri: Uri, content: String): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openOutputStream(uri, "wt")?.bufferedWriter()?.use {
                it.write(content)
            } ?: error("Could not open file for writing.")
        }
    }

    suspend fun readFromUri(uri: Uri): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                it.readText()
            } ?: error("Could not open file for reading.")
        }
    }

    suspend fun pushToLinkedSyncFile(): Result<Unit> {
        val settings = settingsStore.getSettings()
        if (settings.syncFileUri.isBlank()) {
            return Result.failure(IllegalStateException("No sync file linked yet."))
        }
        val uri = Uri.parse(settings.syncFileUri)
        val json = buildWindowsBackupJson()
        val result = writeToUri(uri, json)
        if (result.isSuccess) {
            settingsStore.setLastSynced(System.currentTimeMillis())
        }
        return result
    }

    suspend fun pullFromLinkedSyncFile(): Result<Int> {
        val settings = settingsStore.getSettings()
        if (settings.syncFileUri.isBlank()) {
            return Result.failure(IllegalStateException("No sync file linked yet."))
        }
        val uri = Uri.parse(settings.syncFileUri)
        val read = readFromUri(uri)
        val text = read.getOrElse { return Result.failure(it) }
        return importBackupJson(text)
    }

    suspend fun pushToGoogleDrive(accessToken: String): Result<Unit> = withContext(Dispatchers.IO) {
        cachedDriveAccessToken = accessToken
        val settings = settingsStore.getSettings()
        val json = buildWindowsBackupJson()
        val uploaded = GoogleDriveSyncManager.uploadBackup(
            accessToken = accessToken,
            cachedFolderId = settings.googleDriveFolderId,
            cachedFileId = settings.googleDriveFileId,
            jsonContent = json,
        )
        uploaded.map { meta ->
            val now = maxOf(meta.modifiedTimeMillis, System.currentTimeMillis())
            settingsStore.setGoogleDriveState(
                enabled = true,
                folderId = meta.folderId,
                fileId = meta.fileId,
                lastSyncedMillis = now,
            )
        }
    }

    suspend fun pullFromGoogleDrive(accessToken: String): Result<Int> = withContext(Dispatchers.IO) {
        cachedDriveAccessToken = accessToken
        val settings = settingsStore.getSettings()
        val payload = GoogleDriveSyncManager.downloadBackup(
            accessToken = accessToken,
            cachedFolderId = settings.googleDriveFolderId,
            cachedFileId = settings.googleDriveFileId,
        ).getOrElse { return@withContext Result.failure(it) }
        val importResult = importBackupJson(payload.json)
        if (importResult.isSuccess) {
            val syncedAt = maxOf(payload.modifiedTimeMillis, System.currentTimeMillis())
            settingsStore.setGoogleDriveState(
                enabled = true,
                folderId = payload.folderId,
                fileId = payload.fileId,
                lastSyncedMillis = syncedAt,
            )
        }
        importResult
    }

    /**
     * Compares Google Drive's sync file timestamp against the last sync time:
     * - If Drive has no file yet -> uploads local inventory as NiasWorkshop-sync.json.
     * - If Drive is newer than our last sync -> pulls and imports from Drive (saving a local snapshot first).
     * - Otherwise -> uploads local inventory to keep Drive up to date.
     */
    suspend fun smartSyncWithGoogleDrive(accessToken: String): Result<String> = withContext(Dispatchers.IO) {
        cachedDriveAccessToken = accessToken
        val settings = settingsStore.getSettings()
        val metaResult = GoogleDriveSyncManager.findSyncFileMetadata(
            accessToken = accessToken,
            cachedFolderId = settings.googleDriveFolderId,
            cachedFileId = settings.googleDriveFileId,
        )
        val meta = metaResult.getOrElse { return@withContext Result.failure(it) }
        if (meta == null) {
            return@withContext pushToGoogleDrive(accessToken).map {
                "Created Nias Workshop/NiasWorkshop-sync.json in Google Drive."
            }
        }

        val lastLocalSync = settings.googleDriveLastSyncedMillis
        val localCount = dao.getAllFilaments().size + dao.getAllResins().size + dao.getAllNozzles().size + dao.getAllShoppingItems().size
        val driveIsNewer = (lastLocalSync == 0L && localCount == 0) ||
            meta.modifiedTimeMillis > lastLocalSync + 2000L

        if (driveIsNewer) {
            pullFromGoogleDrive(accessToken).map { count ->
                "Synced $count items from Google Drive."
            }
        } else {
            pushToGoogleDrive(accessToken).map {
                "Uploaded latest inventory to Google Drive."
            }
        }
    }

    private suspend fun maybeAutoSync() {
        val settings = settingsStore.getSettings()
        if (settings.autoSyncToFile && settings.syncFileUri.isNotBlank()) {
            runCatching {
                val json = buildWindowsBackupJson()
                writeToUri(Uri.parse(settings.syncFileUri), json)
                settingsStore.setLastSynced(System.currentTimeMillis())
            }
        }
        val driveToken = cachedDriveAccessToken
        if (settings.googleDriveEnabled && settings.googleDriveAutoSync && !driveToken.isNullOrBlank()) {
            runCatching {
                val json = buildWindowsBackupJson()
                val res = GoogleDriveSyncManager.uploadBackup(
                    accessToken = driveToken,
                    cachedFolderId = settings.googleDriveFolderId,
                    cachedFileId = settings.googleDriveFileId,
                    jsonContent = json,
                )
                res.onSuccess { meta ->
                    settingsStore.setGoogleDriveState(
                        enabled = true,
                        folderId = meta.folderId,
                        fileId = meta.fileId,
                        lastSyncedMillis = maxOf(meta.modifiedTimeMillis, System.currentTimeMillis()),
                    )
                }
            }
        }
    }

    private suspend fun addHistory(event: HistoryEventEntity) {
        dao.insertHistoryEvent(event)
        dao.pruneHistoryTo500()
    }
}
