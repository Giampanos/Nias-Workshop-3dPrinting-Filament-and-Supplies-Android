package com.example.data

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object WorkshopFormat {
    private val commaDecimalSymbols = DecimalFormatSymbols(Locale.US).apply {
        decimalSeparator = ','
        groupingSeparator = ' '
    }

    fun money(value: Double, currencySymbol: String = ""): String {
        val df = DecimalFormat("#,##0.00", commaDecimalSymbols)
        val formatted = df.format(value)
        return if (currencySymbol.isBlank()) formatted else "$currencySymbol$formatted"
    }

    fun grams(value: Double): String {
        return if (value % 1.0 == 0.0) {
            "${value.toLong()} g"
        } else {
            String.format(Locale.US, "%.1f g", value)
        }
    }

    fun ml(value: Double): String {
        return if (value % 1.0 == 0.0) {
            "${value.toLong()} mL"
        } else {
            String.format(Locale.US, "%.1f mL", value)
        }
    }

    fun mm(value: Double): String = String.format(Locale.US, "%.2f mm", value).replace(".00 mm", " mm")

    fun dateShort(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(millis))

    fun dateTimeShort(millis: Long): String =
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date(millis))

    fun monthKey(millis: Long): String =
        SimpleDateFormat("yyyy-MM", Locale.US).format(Date(millis))
}

class BackupSyncManager {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val backupAdapter = moshi.adapter(WorkshopBackup::class.java).indent("  ")

    fun encodeBackup(backup: WorkshopBackup): String = backupAdapter.toJson(backup)

    fun decodeBackup(json: String): WorkshopBackup? {
        return runCatching { backupAdapter.fromJson(json) }.getOrNull()
    }

    fun exportInventoryCsv(
        filaments: List<FilamentEntity>,
        nozzles: List<NozzleEntity>,
        resins: List<ResinEntity> = emptyList(),
    ): String {
        val sb = StringBuilder()
        sb.appendLine("type,brand,material_or_system,color_or_label,color_hex,diameter_mm_or_nm,total_g_or_ml_or_qty,remaining_g_or_ml,price,location,purchase_date,notes")
        filaments.forEach { f ->
            sb.appendLine(
                listOf(
                    "FILAMENT",
                    f.brand,
                    f.material,
                    f.colorName,
                    f.colorHex,
                    f.diameterMm.toString(),
                    f.totalWeightG.toString(),
                    f.remainingWeightG.toString(),
                    f.price.toString(),
                    f.location,
                    f.purchaseDate,
                    f.notes,
                ).joinToString(",") { escapeCsv(it) },
            )
        }
        resins.forEach { r ->
            sb.appendLine(
                listOf(
                    "RESIN",
                    r.brand,
                    r.resinType,
                    r.colorName,
                    r.colorHex,
                    r.wavelengthNm.toString(),
                    r.totalVolumeMl.toString(),
                    r.remainingVolumeMl.toString(),
                    r.price.toString(),
                    r.location,
                    r.purchaseDate,
                    r.notes,
                ).joinToString(",") { escapeCsv(it) },
            )
        }
        nozzles.forEach { n ->
            sb.appendLine(
                listOf(
                    "NOZZLE",
                    n.printerBrand,
                    n.system,
                    n.material,
                    "",
                    n.diameterMm.toString(),
                    n.quantity.toString(),
                    "",
                    n.unitPrice.toString(),
                    n.location,
                    "",
                    n.notes,
                ).joinToString(",") { escapeCsv(it) },
            )
        }
        return sb.toString()
    }

    fun csvTemplate(): String {
        return buildString {
            appendLine("type,brand,material_or_system,color_or_label,color_hex,diameter_mm_or_nm,total_g_or_ml_or_qty,remaining_g_or_ml,price,location,purchase_date,notes")
            appendLine("FILAMENT,Bambu Lab,PLA Basic,Jade White,#EEF2F5,1.75,1000,1000,19.99,Shelf A1,2026-12-01,Example spool row")
            appendLine("RESIN,Elegoo,ABS-Like V3.0,Grey,#7B828A,405,1000,1000,24.99,Cabinet C1,2026-12-01,Example resin row")
            appendLine("NOZZLE,Bambu Lab,X1/P1,Hardened Steel,,0.4,4,,14.99,Drawer B2,,Example nozzle row")
        }
    }

    fun parseInventoryCsv(csv: String): Triple<List<FilamentEntity>, List<ResinEntity>, List<NozzleEntity>> {
        val lines = csv.lineSequence().map { it.trim() }.filter { it.isNotEmpty() }.toList()
        if (lines.size <= 1) return Triple(emptyList(), emptyList(), emptyList())
        val filaments = mutableListOf<FilamentEntity>()
        val resins = mutableListOf<ResinEntity>()
        val nozzles = mutableListOf<NozzleEntity>()
        lines.drop(1).forEach { line ->
            val cols = parseCsvLine(line)
            if (cols.size < 6) return@forEach
            val type = cols.getOrNull(0).orEmpty().uppercase(Locale.US)
            when (type) {
                "FILAMENT" -> {
                    val brand = cols.getOrNull(1).orEmpty().trim()
                    val material = cols.getOrNull(2).orEmpty().ifBlank { "PLA" }.trim()
                    if (brand.isBlank()) return@forEach
                    val total = cols.getOrNull(6)?.toDoubleOrNull() ?: 1000.0
                    val rem = cols.getOrNull(7)?.toDoubleOrNull() ?: total
                    filaments.add(
                        FilamentEntity(
                            brand = brand,
                            material = material,
                            colorName = cols.getOrNull(3).orEmpty().ifBlank { "Standard" }.trim(),
                            colorHex = cols.getOrNull(4).orEmpty().ifBlank { "#5CE6B4" }.trim(),
                            diameterMm = cols.getOrNull(5)?.toDoubleOrNull() ?: 1.75,
                            totalWeightG = total.coerceAtLeast(0.0),
                            remainingWeightG = rem.coerceIn(0.0, maxOf(total, rem)),
                            price = cols.getOrNull(8)?.toDoubleOrNull() ?: 0.0,
                            location = cols.getOrNull(9).orEmpty().trim(),
                            purchaseDate = cols.getOrNull(10).orEmpty().trim(),
                            notes = cols.getOrNull(11).orEmpty().trim(),
                        ),
                    )
                }

                "RESIN" -> {
                    val brand = cols.getOrNull(1).orEmpty().trim()
                    val resinType = cols.getOrNull(2).orEmpty().ifBlank { "Standard" }.trim()
                    if (brand.isBlank()) return@forEach
                    val total = cols.getOrNull(6)?.toDoubleOrNull() ?: 1000.0
                    val rem = cols.getOrNull(7)?.toDoubleOrNull() ?: total
                    resins.add(
                        ResinEntity(
                            brand = brand,
                            resinType = resinType,
                            colorName = cols.getOrNull(3).orEmpty().ifBlank { "Grey" }.trim(),
                            colorHex = cols.getOrNull(4).orEmpty().ifBlank { "#80878F" }.trim(),
                            wavelengthNm = cols.getOrNull(5)?.toDoubleOrNull()?.toInt() ?: 405,
                            totalVolumeMl = total.coerceAtLeast(0.0),
                            remainingVolumeMl = rem.coerceIn(0.0, maxOf(total, rem)),
                            price = cols.getOrNull(8)?.toDoubleOrNull() ?: 0.0,
                            location = cols.getOrNull(9).orEmpty().trim(),
                            purchaseDate = cols.getOrNull(10).orEmpty().trim(),
                            notes = cols.getOrNull(11).orEmpty().trim(),
                        ),
                    )
                }

                "NOZZLE" -> {
                    val brand = cols.getOrNull(1).orEmpty().trim()
                    if (brand.isBlank()) return@forEach
                    nozzles.add(
                        NozzleEntity(
                            printerBrand = brand,
                            system = cols.getOrNull(2).orEmpty().ifBlank { "Standard" }.trim(),
                            material = cols.getOrNull(3).orEmpty().ifBlank { "Brass" }.trim(),
                            diameterMm = cols.getOrNull(5)?.toDoubleOrNull() ?: 0.4,
                            quantity = (cols.getOrNull(6)?.toIntOrNull() ?: 1).coerceAtLeast(0),
                            unitPrice = cols.getOrNull(8)?.toDoubleOrNull() ?: 0.0,
                            location = cols.getOrNull(9).orEmpty().trim(),
                            notes = cols.getOrNull(11).orEmpty().trim(),
                        ),
                    )
                }
            }
        }
        return Triple(filaments, resins, nozzles)
    }

    fun exportShoppingCsv(items: List<ShoppingItemEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("type,brand,name,spec,color_hex,diameter_mm,weight_g,quantity,estimated_unit_price,purchased,notes")
        items.forEach { i ->
            sb.appendLine(
                listOf(
                    i.itemType,
                    i.brand,
                    i.name,
                    i.spec,
                    i.colorHex,
                    i.diameterMm.toString(),
                    i.weightG.toString(),
                    i.quantity.toString(),
                    i.estimatedUnitPrice.toString(),
                    i.purchased.toString(),
                    i.notes,
                ).joinToString(",") { escapeCsv(it) },
            )
        }
        return sb.toString()
    }

    fun exportHistoryCsv(events: List<HistoryEventEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("timestamp,event_type,brand,item_label,grams_delta,ml_delta,spend_amount,note")
        events.take(500).forEach { e ->
            sb.appendLine(
                listOf(
                    WorkshopFormat.dateTimeShort(e.timestampMillis),
                    e.eventType,
                    e.brand,
                    e.itemLabel,
                    e.gramsDelta.toString(),
                    e.mlDelta.toString(),
                    e.spendAmount.toString(),
                    e.note,
                ).joinToString(",") { escapeCsv(it) },
            )
        }
        return sb.toString()
    }

    fun formatReadableList(
        filaments: List<FilamentEntity>,
        nozzles: List<NozzleEntity>,
        currencySymbol: String,
        resins: List<ResinEntity> = emptyList(),
    ): String {
        return buildString {
            appendLine("Nias Workshop 3D Printing Filament & Supplies")
            appendLine("Exported: ${WorkshopFormat.dateTimeShort(System.currentTimeMillis())}")
            appendLine()
            appendLine("FILAMENT (${filaments.size})")
            if (filaments.isEmpty()) {
                appendLine("  No filament in inventory")
            } else {
                filaments.forEach { f ->
                    appendLine("  - ${f.brand} ${f.material} • ${f.colorName} (${WorkshopFormat.mm(f.diameterMm)}) — ${WorkshopFormat.grams(f.remainingWeightG)} / ${WorkshopFormat.grams(f.totalWeightG)} — ${WorkshopFormat.money(f.price, currencySymbol)}")
                }
            }
            appendLine()
            appendLine("RESIN (${resins.size})")
            if (resins.isEmpty()) {
                appendLine("  No resin in inventory")
            } else {
                resins.forEach { r ->
                    appendLine("  - ${r.brand} ${r.resinType} • ${r.colorName} (${r.wavelengthNm} nm) — ${WorkshopFormat.ml(r.remainingVolumeMl)} / ${WorkshopFormat.ml(r.totalVolumeMl)} — ${WorkshopFormat.money(r.price, currencySymbol)}")
                }
            }
            appendLine()
            appendLine("NOZZLES (${nozzles.size})")
            if (nozzles.isEmpty()) {
                appendLine("  No nozzle in inventory")
            } else {
                nozzles.forEach { n ->
                    appendLine("  - ${n.printerBrand} ${n.system} • ${WorkshopFormat.mm(n.diameterMm)} ${n.material} × ${n.quantity} — ${WorkshopFormat.money(n.unitPrice, currencySymbol)} each")
                }
            }
        }
    }

    fun formatShoppingText(items: List<ShoppingItemEntity>, currencySymbol: String): String {
        if (items.isEmpty()) return "Nias Workshop — Shopping list is empty"
        val total = items.filterNot { it.purchased }.sumOf { it.estimatedUnitPrice * it.quantity }
        return buildString {
            appendLine("Nias Workshop — Shopping list")
            items.forEach { i ->
                val check = if (i.purchased) "[x]" else "[ ]"
                val spec = if (i.spec.isBlank()) "" else " (${i.spec})"
                appendLine("$check ${i.quantity}× ${i.brand} ${i.name}$spec — ${WorkshopFormat.money(i.estimatedUnitPrice * i.quantity, currencySymbol)}")
            }
            appendLine("Estimated remaining total: ${WorkshopFormat.money(total, currencySymbol)}")
        }
    }

    fun printHtml(context: Context, jobName: String, html: String) {
        val webView = WebView(context)
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView, url: String) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = view.createPrintDocumentAdapter(jobName)
                printManager.print(jobName, adapter, PrintAttributes.Builder().build())
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/HTML", "UTF-8", null)
    }

    fun buildInventoryHtml(
        filaments: List<FilamentEntity>,
        nozzles: List<NozzleEntity>,
        currencySymbol: String,
        resins: List<ResinEntity> = emptyList(),
    ): String {
        val fRows = if (filaments.isEmpty()) {
            "<tr><td colspan='5'>No filament in inventory</td></tr>"
        } else {
            filaments.joinToString("") { f ->
                "<tr><td>${esc(f.brand)}</td><td>${esc(f.material)}</td><td>${esc(f.colorName)}</td><td>${WorkshopFormat.grams(f.remainingWeightG)} / ${WorkshopFormat.grams(f.totalWeightG)}</td><td>${WorkshopFormat.money(f.price, currencySymbol)}</td></tr>"
            }
        }
        val rRows = if (resins.isEmpty()) {
            "<tr><td colspan='5'>No resin in inventory</td></tr>"
        } else {
            resins.joinToString("") { r ->
                "<tr><td>${esc(r.brand)}</td><td>${esc(r.resinType)}</td><td>${esc(r.colorName)} (${r.wavelengthNm} nm)</td><td>${WorkshopFormat.ml(r.remainingVolumeMl)} / ${WorkshopFormat.ml(r.totalVolumeMl)}</td><td>${WorkshopFormat.money(r.price, currencySymbol)}</td></tr>"
            }
        }
        val nRows = if (nozzles.isEmpty()) {
            "<tr><td colspan='5'>No nozzle in inventory</td></tr>"
        } else {
            nozzles.joinToString("") { n ->
                "<tr><td>${esc(n.printerBrand)}</td><td>${esc(n.system)}</td><td>${WorkshopFormat.mm(n.diameterMm)}</td><td>${esc(n.material)}</td><td>${n.quantity}</td></tr>"
            }
        }
        return wrapHtml(
            "Nias Workshop Inventory",
            "<h2>Filament</h2><table><tr><th>Brand</th><th>Material</th><th>Color</th><th>Remaining</th><th>Price</th></tr>$fRows</table>" +
                "<h2>Resin</h2><table><tr><th>Brand</th><th>Type</th><th>Color</th><th>Remaining</th><th>Price</th></tr>$rRows</table>" +
                "<h2>Nozzles</h2><table><tr><th>Printer Brand</th><th>System</th><th>Diameter</th><th>Material</th><th>Qty</th></tr>$nRows</table>",
        )
    }

    fun buildLabelsHtml(
        filaments: List<FilamentEntity>,
        nozzles: List<NozzleEntity>,
        resins: List<ResinEntity> = emptyList(),
    ): String {
        val cards = buildString {
            filaments.forEach { f ->
                append(
                    "<div class='label'><div class='tag'>FILAMENT • ${WorkshopFormat.mm(f.diameterMm)}</div>" +
                        "<div class='title'>${esc(f.brand)} ${esc(f.material)}</div>" +
                        "<div class='sub'><span class='dot' style='background:${esc(f.colorHex)}'></span>${esc(f.colorName)} — ${WorkshopFormat.grams(f.remainingWeightG)}</div>" +
                        (if (f.location.isNotBlank()) "<div class='loc'>Loc: ${esc(f.location)}</div>" else "") +
                        "</div>",
                )
            }
            resins.forEach { r ->
                append(
                    "<div class='label'><div class='tag'>RESIN • ${r.wavelengthNm} nm</div>" +
                        "<div class='title'>${esc(r.brand)} ${esc(r.resinType)}</div>" +
                        "<div class='sub'><span class='dot' style='background:${esc(r.colorHex)}'></span>${esc(r.colorName)} — ${WorkshopFormat.ml(r.remainingVolumeMl)}</div>" +
                        (if (r.location.isNotBlank()) "<div class='loc'>Loc: ${esc(r.location)}</div>" else "") +
                        "</div>",
                )
            }
            nozzles.forEach { n ->
                append(
                    "<div class='label'><div class='tag'>NOZZLE • ${WorkshopFormat.mm(n.diameterMm)}</div>" +
                        "<div class='title'>${esc(n.printerBrand)} ${esc(n.system)}</div>" +
                        "<div class='sub'>${esc(n.material)} • Qty: ${n.quantity}</div>" +
                        (if (n.location.isNotBlank()) "<div class='loc'>Loc: ${esc(n.location)}</div>" else "") +
                        "</div>",
                )
            }
            if (filaments.isEmpty() && resins.isEmpty() && nozzles.isEmpty()) {
                append("<p>No items in inventory to generate labels.</p>")
            }
        }
        return """
            <html><head><style>
            body{font-family:sans-serif;margin:16px;color:#111;}
            h1{font-size:16px;margin-bottom:12px;}
            .grid{display:flex;flex-wrap:wrap;gap:10px;}
            .label{border:1.5px solid #222;border-radius:4px;padding:10px 12px;width:220px;box-sizing:border-box;page-break-inside:avoid;}
            .tag{font-size:9px;letter-spacing:1px;color:#0A7E56;font-weight:bold;}
            .title{font-size:14px;font-weight:bold;margin:4px 0;}
            .sub{font-size:12px;color:#333;}
            .dot{display:inline-block;width:10px;height:10px;border-radius:50%;border:1px solid #444;margin-right:6px;vertical-align:middle;}
            .loc{font-size:10px;color:#666;margin-top:4px;}
            </style></head><body><h1>Nias Workshop — Inventory Labels</h1><div class='grid'>$cards</div></body></html>
        """.trimIndent()
    }

    fun buildShoppingHtml(items: List<ShoppingItemEntity>, currencySymbol: String): String {
        val rows = if (items.isEmpty()) {
            "<tr><td colspan='5'>Your shopping list is empty</td></tr>"
        } else {
            items.joinToString("") { i ->
                val status = if (i.purchased) "Bought" else "Pending"
                "<tr><td>${esc(i.itemType)}</td><td>${esc(i.brand)} ${esc(i.name)}</td><td>${i.quantity}</td><td>${WorkshopFormat.money(i.estimatedUnitPrice * i.quantity, currencySymbol)}</td><td>$status</td></tr>"
            }
        }
        return wrapHtml(
            "Nias Workshop Shopping List",
            "<table><tr><th>Type</th><th>Item</th><th>Qty</th><th>Est. Total</th><th>Status</th></tr>$rows</table>",
        )
    }

    fun buildHistoryHtml(events: List<HistoryEventEntity>, currencySymbol: String): String {
        val rows = if (events.isEmpty()) {
            "<tr><td colspan='5'>No history events recorded yet</td></tr>"
        } else {
            events.take(500).joinToString("") { e ->
                val delta = when {
                    e.mlDelta != 0.0 -> WorkshopFormat.ml(e.mlDelta)
                    e.gramsDelta != 0.0 -> WorkshopFormat.grams(e.gramsDelta)
                    else -> "—"
                }
                val spend = if (e.spendAmount != 0.0) WorkshopFormat.money(e.spendAmount, currencySymbol) else "—"
                "<tr><td>${WorkshopFormat.dateTimeShort(e.timestampMillis)}</td><td>${esc(e.eventType)}</td><td>${esc(e.itemLabel)}</td><td>$delta</td><td>$spend</td></tr>"
            }
        }
        return wrapHtml(
            "Nias Workshop Usage History",
            "<table><tr><th>Date</th><th>Event</th><th>Item</th><th>Amount</th><th>Spend</th></tr>$rows</table>",
        )
    }

    private fun wrapHtml(title: String, body: String): String = """
        <html><head><style>
        body{font-family:sans-serif;margin:20px;color:#111;}
        h1{font-size:18px;margin-bottom:2px;}
        h2{font-size:14px;color:#0A7E56;margin-top:18px;margin-bottom:6px;text-transform:uppercase;letter-spacing:0.5px;}
        p.meta{font-size:11px;color:#666;margin-top:0;}
        table{width:100%;border-collapse:collapse;font-size:11px;}
        th,td{border:1px solid #ccc;padding:6px 8px;text-align:left;}
        th{background:#f0f4f3;font-weight:bold;}
        </style></head><body><h1>$title</h1><p class='meta'>Generated ${WorkshopFormat.dateTimeShort(System.currentTimeMillis())} • Nias Workshop v1.6.9.6</p>$body</body></html>
    """.trimIndent()

    private fun escapeCsv(value: String): String {
        val clean = value.replace("\n", " ").replace("\r", " ")
        return if (clean.contains(",") || clean.contains("\"")) {
            "\"${clean.replace("\"", "\"\"")}\""
        } else {
            clean
        }
    }

    private fun parseCsvLine(line: String): List<String> {
        val result = mutableListOf<String>()
        val current = StringBuilder()
        var inQuotes = false
        var i = 0
        while (i < line.length) {
            val ch = line[i]
            when {
                ch == '"' && inQuotes && i + 1 < line.length && line[i + 1] == '"' -> {
                    current.append('"')
                    i++
                }
                ch == '"' -> inQuotes = !inQuotes
                ch == ',' && !inQuotes -> {
                    result.add(current.toString())
                    current.clear()
                }
                else -> current.append(ch)
            }
            i++
        }
        result.add(current.toString())
        return result
    }

    private fun esc(s: String): String =
        s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")
}
