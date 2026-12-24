package com.example.data

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

/**
 * Two-way converter between Android [WorkshopBackup] and the Windows .NET
 * "NiasWorkshopInventoryBackup" (Version 1 / SchemaVersion 2) JSON format.
 */
object WindowsBackupConverter {
    private const val FORMAT_NAME = "NiasWorkshopInventoryBackup"
    private const val FORMAT_VERSION = 1
    private const val SCHEMA_VERSION = 2

    private val isoUtcFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private val dateOnlyFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }

    private val fallbackIsoPatterns = listOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'",
        "yyyy-MM-dd'T'HH:mm:ss'Z'",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss",
        "yyyy-MM-dd",
    )

    fun isWindowsBackup(json: String): Boolean = runCatching {
        val root = JSONObject(json)
        root.optString("Format", "") == FORMAT_NAME && root.has("Data")
    }.getOrDefault(false)

    fun extractExportedAtMillis(json: String): Long = runCatching {
        val root = JSONObject(json)
        if (root.has("ExportedAtUtc")) {
            parseIsoUtcMillis(root.optString("ExportedAtUtc")) ?: 0L
        } else {
            root.optLong("exportedAtMillis", 0L)
        }
    }.getOrDefault(0L)

    fun decodeWindowsBackup(json: String): WorkshopBackup? = runCatching {
        val root = JSONObject(json)
        if (root.optString("Format", "") != FORMAT_NAME) return null
        val data = root.optJSONObject("Data") ?: return null
        val exportedAtMillis = parseIsoUtcMillis(root.optString("ExportedAtUtc"))
            ?: System.currentTimeMillis()

        val filaments = decodeSpools(data.optJSONArray("Spools"), exportedAtMillis)
        val resins = decodeResinBottles(data.optJSONArray("ResinBottles"), exportedAtMillis)
        val nozzles = decodeNozzles(data.optJSONArray("Nozzles"), exportedAtMillis)
        val shopping = decodeShoppingList(data.optJSONArray("ShoppingList"), exportedAtMillis)
        val history = decodeHistory(data.optJSONArray("History"), exportedAtMillis)

        WorkshopBackup(
            schemaVersion = data.optInt("SchemaVersion", SCHEMA_VERSION),
            appVersion = UpdateChecker.CURRENT_VERSION,
            platform = "windows",
            exportedAtMillis = exportedAtMillis,
            filaments = filaments,
            resins = resins,
            nozzles = nozzles,
            shoppingItems = shopping,
            historyEvents = history,
            settings = null,
        )
    }.getOrNull()

    fun encodeAsWindowsBackup(
        filaments: List<FilamentEntity>,
        resins: List<ResinEntity>,
        nozzles: List<NozzleEntity>,
        shoppingItems: List<ShoppingItemEntity>,
        historyEvents: List<HistoryEventEntity>,
        exportedAtMillis: Long = System.currentTimeMillis(),
    ): String {
        val data = JSONObject().apply {
            put("SchemaVersion", SCHEMA_VERSION)
            put("Spools", encodeSpools(filaments))
            put("ResinBottles", encodeResinBottles(resins))
            put("Nozzles", encodeNozzles(nozzles))
            put("ShoppingList", encodeShoppingList(shoppingItems))
            put("History", encodeHistory(historyEvents))
            put("HistoryTotals", encodeHistoryTotals(historyEvents))
        }

        val root = JSONObject().apply {
            put("Format", FORMAT_NAME)
            put("Version", FORMAT_VERSION)
            put("ExportedAtUtc", formatIsoUtc(exportedAtMillis))
            put("Data", data)
        }
        return root.toString(2)
    }

    // --- Decoders ---

    private fun decodeSpools(array: JSONArray?, fallbackMillis: Long): List<FilamentEntity> {
        if (array == null) return emptyList()
        val result = mutableListOf<FilamentEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val brand = obj.optString("Brand", "").ifBlank { "Other" }.trim()
            val material = obj.optString("Type", "").ifBlank { obj.optString("Material", "PLA") }.trim()
            val colorName = obj.optString("Color", "").ifBlank { "Standard" }.trim()
            val colorHex = obj.optString("ColorHex", "").ifBlank {
                resolveFilamentHex(brand, material, colorName)
            }
            val diameterMm = parseDoubleWithUnit(obj.optString("Diameter", "1.75 mm"), 1.75)
            val totalWeightG = obj.optDouble("SpoolWeightGrams", 1000.0).takeIf { it > 0.0 } ?: 1000.0
            val defaultRemainingG = obj.optDouble("RemainingGrams", totalWeightG).coerceAtLeast(0.0)
            val price = obj.optDouble("PricePerSpool", 0.0).coerceAtLeast(0.0)
            val notes = obj.optString("Notes", "")
            val location = obj.optString("Location", "")
            val addedMillis = parseIsoUtcMillis(obj.optString("AddedAt")) ?: fallbackMillis
            val purchaseDate = formatDateOnly(addedMillis)

            val remainingsArr = obj.optJSONArray("SpoolRemainings")
            val quantity = obj.optInt("Quantity", 1).coerceAtLeast(1)

            if (remainingsArr != null && remainingsArr.length() > 0) {
                for (j in 0 until remainingsArr.length()) {
                    val rem = remainingsArr.optDouble(j, defaultRemainingG).coerceAtLeast(0.0)
                    result.add(
                        FilamentEntity(
                            brand = brand,
                            material = material,
                            colorName = colorName,
                            colorHex = colorHex,
                            diameterMm = diameterMm,
                            totalWeightG = maxOf(totalWeightG, rem),
                            remainingWeightG = rem,
                            price = price,
                            location = location,
                            purchaseDate = purchaseDate,
                            notes = notes,
                            updatedAtMillis = addedMillis,
                        ),
                    )
                }
            } else {
                repeat(quantity) {
                    result.add(
                        FilamentEntity(
                            brand = brand,
                            material = material,
                            colorName = colorName,
                            colorHex = colorHex,
                            diameterMm = diameterMm,
                            totalWeightG = maxOf(totalWeightG, defaultRemainingG),
                            remainingWeightG = defaultRemainingG,
                            price = price,
                            location = location,
                            purchaseDate = purchaseDate,
                            notes = notes,
                            updatedAtMillis = addedMillis,
                        ),
                    )
                }
            }
        }
        return result
    }

    private fun decodeResinBottles(array: JSONArray?, fallbackMillis: Long): List<ResinEntity> {
        if (array == null) return emptyList()
        val result = mutableListOf<ResinEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val brand = obj.optString("Brand", "").ifBlank { "Other" }.trim()
            val resinType = obj.optString("Type", "").ifBlank { obj.optString("ResinType", "Standard") }.trim()
            val colorName = obj.optString("Color", "").ifBlank { "Grey" }.trim()
            val colorHex = obj.optString("ColorHex", "").ifBlank {
                resolveResinHex(brand, resinType, colorName)
            }
            val wavelengthNm = obj.optInt("WavelengthNm", 405).takeIf { it > 0 } ?: 405
            val totalMl = obj.optDouble("BottleVolumeMl", obj.optDouble("VolumeMl", 1000.0))
                .takeIf { it > 0.0 } ?: 1000.0
            val defaultRemMl = obj.optDouble("RemainingMl", obj.optDouble("RemainingGrams", totalMl))
                .coerceAtLeast(0.0)
            val price = obj.optDouble("PricePerBottle", obj.optDouble("Price", 0.0)).coerceAtLeast(0.0)
            val notes = obj.optString("Notes", "")
            val location = obj.optString("Location", "")
            val addedMillis = parseIsoUtcMillis(obj.optString("AddedAt")) ?: fallbackMillis
            val purchaseDate = formatDateOnly(addedMillis)
            val quantity = obj.optInt("Quantity", 1).coerceAtLeast(1)

            repeat(quantity) {
                result.add(
                    ResinEntity(
                        brand = brand,
                        resinType = resinType,
                        colorName = colorName,
                        colorHex = colorHex,
                        wavelengthNm = wavelengthNm,
                        totalVolumeMl = maxOf(totalMl, defaultRemMl),
                        remainingVolumeMl = defaultRemMl,
                        price = price,
                        location = location,
                        purchaseDate = purchaseDate,
                        notes = notes,
                        updatedAtMillis = addedMillis,
                    ),
                )
            }
        }
        return result
    }

    private fun decodeNozzles(array: JSONArray?, fallbackMillis: Long): List<NozzleEntity> {
        if (array == null) return emptyList()
        val result = mutableListOf<NozzleEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val brand = obj.optString("PrinterBrand", obj.optString("Brand", "Other")).ifBlank { "Other" }.trim()
            val system = obj.optString("System", obj.optString("Printer", obj.optString("Type", "Standard")))
                .ifBlank { "Standard" }.trim()
            val diameter = if (obj.has("DiameterMm")) {
                obj.optDouble("DiameterMm", 0.4)
            } else {
                parseDoubleWithUnit(obj.optString("Diameter", "0.4 mm"), 0.4)
            }
            val material = obj.optString("Material", "Brass").ifBlank { "Brass" }.trim()
            val quantity = obj.optInt("Quantity", 1).coerceAtLeast(0)
            val price = obj.optDouble("UnitPrice", obj.optDouble("Price", 0.0)).coerceAtLeast(0.0)
            val location = obj.optString("Location", "")
            val notes = obj.optString("Notes", "")
            val addedMillis = parseIsoUtcMillis(obj.optString("AddedAt")) ?: fallbackMillis

            result.add(
                NozzleEntity(
                    printerBrand = brand,
                    system = system,
                    diameterMm = diameter,
                    material = material,
                    quantity = quantity,
                    unitPrice = price,
                    location = location,
                    notes = notes,
                    updatedAtMillis = addedMillis,
                ),
            )
        }
        return result
    }

    private fun decodeShoppingList(array: JSONArray?, fallbackMillis: Long): List<ShoppingItemEntity> {
        if (array == null) return emptyList()
        val result = mutableListOf<ShoppingItemEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val rawCat = obj.optString("Category", obj.optString("ItemType", "FILAMENT")).uppercase(Locale.US)
            val itemType = when {
                rawCat.contains("RESIN") -> ShoppingItemType.RESIN
                rawCat.contains("NOZZLE") -> ShoppingItemType.NOZZLE
                rawCat.contains("SUPPLY") || rawCat.contains("OTHER") -> ShoppingItemType.SUPPLY
                else -> ShoppingItemType.FILAMENT
            }
            val brand = obj.optString("Brand", "Other").ifBlank { "Other" }.trim()
            val name = obj.optString("Type", obj.optString("Name", "PLA")).ifBlank { "Item" }.trim()
            val spec = obj.optString("Color", obj.optString("Spec", "")).trim()
            val colorHex = obj.optString("ColorHex", "").ifBlank {
                if (itemType == ShoppingItemType.RESIN) resolveResinHex(brand, name, spec)
                else resolveFilamentHex(brand, name, spec)
            }
            val diameter = parseDoubleWithUnit(obj.optString("Diameter", "1.75 mm"), 1.75)
            val weight = obj.optDouble("SpoolWeightGrams", obj.optDouble("WeightG", 1000.0)).takeIf { it > 0.0 } ?: 1000.0
            val quantity = obj.optInt("Quantity", 1).coerceAtLeast(1)
            val price = obj.optDouble("EstimatedPrice", obj.optDouble("Price", 0.0)).coerceAtLeast(0.0)
            val purchased = obj.optBoolean("Purchased", obj.optBoolean("IsPurchased", false))
            val notes = obj.optString("Notes", "")
            val createdMillis = parseIsoUtcMillis(obj.optString("AddedAt")) ?: fallbackMillis

            result.add(
                ShoppingItemEntity(
                    itemType = itemType,
                    brand = brand,
                    name = name,
                    spec = spec,
                    colorHex = colorHex,
                    diameterMm = diameter,
                    weightG = weight,
                    quantity = quantity,
                    estimatedUnitPrice = price,
                    purchased = purchased,
                    notes = notes,
                    createdAtMillis = createdMillis,
                ),
            )
        }
        return result
    }

    private fun decodeHistory(array: JSONArray?, fallbackMillis: Long): List<HistoryEventEntity> {
        if (array == null) return emptyList()
        val result = mutableListOf<HistoryEventEntity>()
        for (i in 0 until array.length()) {
            val obj = array.optJSONObject(i) ?: continue
            val ts = parseIsoUtcMillis(obj.optString("TimestampUtc")) ?: fallbackMillis
            val rawEvent = obj.optString("EventType", "").uppercase(Locale.US)
            val category = obj.optString("Category", "").uppercase(Locale.US)
            val eventType = when {
                rawEvent.contains("USE") || rawEvent.contains("CONSUM") ->
                    if (category.contains("RESIN")) HistoryEventType.RESIN else HistoryEventType.USE
                rawEvent.contains("FINISH") || rawEvent.contains("EMPTY") -> HistoryEventType.FINISHED
                rawEvent.contains("PURCH") || rawEvent.contains("ADD") -> HistoryEventType.PURCHASE
                rawEvent.contains("RESTOCK") -> HistoryEventType.RESTOCK
                category.contains("NOZZLE") -> HistoryEventType.NOZZLE
                category.contains("RESIN") -> HistoryEventType.RESIN
                else -> HistoryEventType.ADJUST
            }
            val summary = obj.optString("Summary", "").ifBlank { "$rawEvent $category".trim() }
            val brand = obj.optString("Brand", "")
            val grams = obj.optDouble("Grams", 0.0)
            val isResin = category.contains("RESIN")
            val amount = obj.optDouble("Amount", 0.0)
            val note = obj.optString("Notes", "")

            result.add(
                HistoryEventEntity(
                    timestampMillis = ts,
                    eventType = eventType,
                    brand = brand,
                    itemLabel = summary,
                    gramsDelta = if (isResin) 0.0 else if (eventType == HistoryEventType.USE && grams > 0.0) -grams else grams,
                    mlDelta = if (isResin) (if (rawEvent.contains("USE") && grams > 0.0) -grams else grams) else 0.0,
                    spendAmount = amount,
                    note = note,
                ),
            )
        }
        return result
    }

    // --- Encoders ---

    private fun encodeSpools(filaments: List<FilamentEntity>): JSONArray {
        data class SpoolGroupKey(
            val brand: String,
            val material: String,
            val colorName: String,
            val diameterMm: Double,
            val totalWeightG: Double,
            val price: Double,
            val notes: String,
        )

        val arr = JSONArray()
        filaments.groupBy {
            SpoolGroupKey(
                brand = it.brand.trim(),
                material = it.material.trim(),
                colorName = it.colorName.trim(),
                diameterMm = it.diameterMm,
                totalWeightG = it.totalWeightG,
                price = it.price,
                notes = it.notes.trim(),
            )
        }.forEach { (key, group) ->
            val remainings = JSONArray()
            group.forEach { spool -> remainings.put(cleanNumber(spool.remainingWeightG)) }
            val avgRemaining = group.first().remainingWeightG
            val addedMillis = group.minOf { it.updatedAtMillis }
            val obj = JSONObject().apply {
                put("Id", UUID.randomUUID().toString())
                put("Brand", key.brand)
                put("Type", key.material)
                put("Color", key.colorName)
                put("Diameter", "${trimTrailingZeros(key.diameterMm)} mm")
                put("SpoolWeightGrams", cleanNumber(key.totalWeightG))
                put("Quantity", group.size)
                put("RemainingGrams", cleanNumber(avgRemaining))
                put("SpoolRemainings", remainings)
                put("PricePerSpool", cleanNumber(key.price))
                put("Notes", key.notes)
                put("AddedAt", formatIsoUtc(addedMillis))
            }
            arr.put(obj)
        }
        return arr
    }

    private fun encodeResinBottles(resins: List<ResinEntity>): JSONArray {
        val arr = JSONArray()
        resins.forEach { r ->
            val obj = JSONObject().apply {
                put("Id", UUID.randomUUID().toString())
                put("Brand", r.brand)
                put("Type", r.resinType)
                put("Color", r.colorName)
                put("ColorHex", r.colorHex)
                put("WavelengthNm", r.wavelengthNm)
                put("BottleVolumeMl", cleanNumber(r.totalVolumeMl))
                put("RemainingMl", cleanNumber(r.remainingVolumeMl))
                put("Quantity", 1)
                put("PricePerBottle", cleanNumber(r.price))
                put("Location", r.location)
                put("Notes", r.notes)
                put("AddedAt", formatIsoUtc(r.updatedAtMillis))
            }
            arr.put(obj)
        }
        return arr
    }

    private fun encodeNozzles(nozzles: List<NozzleEntity>): JSONArray {
        val arr = JSONArray()
        nozzles.forEach { n ->
            val obj = JSONObject().apply {
                put("Id", UUID.randomUUID().toString())
                put("PrinterBrand", n.printerBrand)
                put("System", n.system)
                put("Diameter", "${trimTrailingZeros(n.diameterMm)} mm")
                put("DiameterMm", cleanNumber(n.diameterMm))
                put("Material", n.material)
                put("Quantity", n.quantity)
                put("UnitPrice", cleanNumber(n.unitPrice))
                put("Location", n.location)
                put("Notes", n.notes)
                put("AddedAt", formatIsoUtc(n.updatedAtMillis))
            }
            arr.put(obj)
        }
        return arr
    }

    private fun encodeShoppingList(items: List<ShoppingItemEntity>): JSONArray {
        val arr = JSONArray()
        items.forEach { item ->
            val category = when (item.itemType) {
                ShoppingItemType.RESIN -> "Resin"
                ShoppingItemType.NOZZLE -> "Nozzle"
                ShoppingItemType.SUPPLY -> "Supply"
                else -> "Filament"
            }
            val obj = JSONObject().apply {
                put("Id", UUID.randomUUID().toString())
                put("Category", category)
                put("Brand", item.brand)
                put("Type", item.name)
                put("Color", item.spec)
                put("ColorHex", item.colorHex)
                put("Diameter", "${trimTrailingZeros(item.diameterMm)} mm")
                put("SpoolWeightGrams", cleanNumber(item.weightG))
                put("Quantity", item.quantity)
                put("EstimatedPrice", cleanNumber(item.estimatedUnitPrice))
                put("Purchased", item.purchased)
                put("Notes", item.notes)
                put("AddedAt", formatIsoUtc(item.createdAtMillis))
            }
            arr.put(obj)
        }
        return arr
    }

    private fun encodeHistory(events: List<HistoryEventEntity>): JSONArray {
        val arr = JSONArray()
        events.forEach { e ->
            val category = when {
                e.resinId != null || e.mlDelta != 0.0 || e.eventType == HistoryEventType.RESIN -> "Resin"
                e.eventType == HistoryEventType.NOZZLE -> "Nozzle"
                else -> "Filament"
            }
            val windowsType = when (e.eventType) {
                HistoryEventType.PURCHASE, HistoryEventType.RESTOCK -> "Added"
                HistoryEventType.USE, HistoryEventType.RESIN -> "Used"
                HistoryEventType.FINISHED -> "Finished"
                else -> "Edited"
            }
            val delta = if (category == "Resin") kotlin.math.abs(e.mlDelta) else kotlin.math.abs(e.gramsDelta)
            val obj = JSONObject().apply {
                put("Id", UUID.randomUUID().toString())
                put("TimestampUtc", formatIsoUtc(e.timestampMillis))
                put("EventType", windowsType)
                put("Category", category)
                put("Summary", e.itemLabel)
                put("Brand", e.brand)
                put("Type", "")
                put("Color", "")
                put("Grams", cleanNumber(delta))
                put("Quantity", 1)
                put("Amount", cleanNumber(e.spendAmount))
                put("Notes", e.note)
            }
            arr.put(obj)
        }
        return arr
    }

    private fun encodeHistoryTotals(events: List<HistoryEventEntity>): JSONObject {
        val totalFilamentUsed = events
            .filter { it.gramsDelta < 0.0 }
            .sumOf { kotlin.math.abs(it.gramsDelta) }
        val totalResinUsed = events
            .filter { it.mlDelta < 0.0 }
            .sumOf { kotlin.math.abs(it.mlDelta) }
        val totalSpend = events.sumOf { it.spendAmount }
        val purchaseCount = events.count { it.eventType == HistoryEventType.PURCHASE || it.spendAmount > 0.0 }

        return JSONObject().apply {
            put("TotalFilamentUsedGrams", cleanNumber(totalFilamentUsed))
            put("TotalResinUsedGrams", cleanNumber(totalResinUsed))
            put("TotalPurchaseSpend", cleanNumber(totalSpend))
            put("PurchaseCount", purchaseCount)
            put("Months", JSONObject())
        }
    }

    // --- Helpers ---

    private fun resolveFilamentHex(brand: String, material: String, colorName: String): String {
        val match = WorkshopCatalog.colorsForBrandAndMaterial(brand, material)
            .firstOrNull { it.name.equals(colorName, ignoreCase = true) }
            ?: WorkshopCatalog.colorsForBrandAndMaterial(brand, "PLA")
                .firstOrNull { it.name.equals(colorName, ignoreCase = true) }
        return match?.hex ?: basicColorHex(colorName)
    }

    private fun resolveResinHex(brand: String, resinType: String, colorName: String): String {
        val match = ResinCatalog.colorsForBrandAndType(brand, resinType)
            .firstOrNull { it.name.equals(colorName, ignoreCase = true) }
        return match?.hex ?: basicColorHex(colorName)
    }

    private fun basicColorHex(name: String): String {
        val lower = name.lowercase(Locale.US)
        return when {
            "black" in lower -> "#1A1D21"
            "white" in lower -> "#F2F4F7"
            "pink" in lower -> "#F472B6"
            "red" in lower -> "#EF4444"
            "blue" in lower -> "#3B82F6"
            "green" in lower -> "#22C55E"
            "yellow" in lower -> "#FACC15"
            "orange" in lower -> "#F97316"
            "purple" in lower || "violet" in lower -> "#A855F7"
            "grey" in lower || "gray" in lower || "silver" in lower -> "#8B939C"
            "brown" in lower -> "#92400E"
            "gold" in lower -> "#D4AF37"
            "clear" in lower || "transparent" in lower -> "#DCE8F0"
            else -> "#5CE6B4"
        }
    }

    private fun parseDoubleWithUnit(raw: String, default: Double): Double {
        val cleaned = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
        return cleaned.toDoubleOrNull() ?: default
    }

    private fun trimTrailingZeros(value: Double): String {
        return if (value % 1.0 == 0.0) value.toLong().toString() else value.toString()
    }

    private fun cleanNumber(value: Double): Number {
        return if (value % 1.0 == 0.0) value.toLong() else value
    }

    private fun formatIsoUtc(millis: Long): String = isoUtcFormat.format(Date(millis))

    private fun formatDateOnly(millis: Long): String = dateOnlyFormat.format(Date(millis))

    fun parseIsoUtcMillis(raw: String): Long? {
        if (raw.isBlank()) return null
        // Trim .NET 7-digit fractional seconds down to 3 digits for SimpleDateFormat
        val normalized = raw.trim().replace(Regex("""(\.\d{3})\d+"""), "$1")
        for (pattern in fallbackIsoPatterns) {
            val fmt = SimpleDateFormat(pattern, Locale.US).apply {
                timeZone = TimeZone.getTimeZone("UTC")
                isLenient = true
            }
            val parsed = runCatching { fmt.parse(normalized)?.time }.getOrNull()
            if (parsed != null) return parsed
        }
        return null
    }
}
