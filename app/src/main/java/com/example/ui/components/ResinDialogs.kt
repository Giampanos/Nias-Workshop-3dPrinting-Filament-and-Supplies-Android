package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ResinCatalog
import com.example.data.ResinEntity
import com.example.data.WorkshopFormat
import com.example.ui.theme.MintContainer

@Composable
fun AddEditResinDialog(
    initial: ResinEntity?,
    availableBrands: List<String>,
    defaultBottleVolumeMl: Double,
    onSave: (ResinEntity, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var brand by remember { mutableStateOf(initial?.brand.orEmpty()) }
    var resinType by remember { mutableStateOf(initial?.resinType ?: "") }
    var colorName by remember { mutableStateOf(initial?.colorName.orEmpty()) }
    var colorHex by remember { mutableStateOf(initial?.colorHex ?: "#80878F") }
    var wavelengthNm by remember { mutableStateOf(initial?.wavelengthNm ?: 405) }
    var quantity by remember { mutableStateOf("1") }
    var totalVolume by remember { mutableStateOf((initial?.totalVolumeMl ?: defaultBottleVolumeMl).toInt().toString()) }
    var remainingVolume by remember { mutableStateOf((initial?.remainingVolumeMl ?: defaultBottleVolumeMl).toInt().toString()) }
    var price by remember { mutableStateOf(initial?.price?.takeIf { it > 0.0 }?.toString().orEmpty()) }
    var lowAlert by remember { mutableStateOf(initial?.lowStockThresholdMl?.toInt()?.toString().orEmpty()) }
    var location by remember { mutableStateOf(initial?.location.orEmpty()) }
    var purchaseDate by remember {
        mutableStateOf(initial?.purchaseDate ?: WorkshopFormat.dateShort(System.currentTimeMillis()))
    }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    val typeOptions = remember(brand) { ResinCatalog.resinTypesForBrand(brand) }
    val colorOptions = remember(brand, resinType) {
        ResinCatalog.colorsForBrandAndType(brand, resinType)
    }

    WorkshopModalShell(
        title = if (initial == null) "Add resin" else "Edit resin",
        subtitle = "Pick a brand, resin type, and color — or enter custom values.",
        onDismiss = onDismiss,
    ) {
        WorkshopDropdownSelector(
            label = "Brand *",
            value = brand,
            options = availableBrands,
            placeholder = "Select resin brand...",
            onValueChange = { selectedBrand ->
                val changed = !selectedBrand.equals(brand, ignoreCase = true)
                brand = selectedBrand
                error = null
                if (changed) {
                    val updatedTypes = ResinCatalog.resinTypesForBrand(selectedBrand)
                    val nextType = if (resinType.isBlank() || updatedTypes.none { it.equals(resinType, ignoreCase = true) }) {
                        updatedTypes.firstOrNull().orEmpty()
                    } else {
                        resinType
                    }
                    resinType = nextType
                    wavelengthNm = ResinCatalog.defaultWavelengthForBrand(selectedBrand, nextType)
                    val updatedColors = ResinCatalog.colorsForBrandAndType(selectedBrand, nextType)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(colorName, ignoreCase = true) }) {
                        val first = updatedColors.first()
                        colorName = first.name
                        colorHex = first.hex
                    }
                }
            },
            testTag = "resin_brand_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        WorkshopDropdownSelector(
            label = "Resin type / line *",
            value = resinType,
            options = typeOptions,
            placeholder = "Select resin type...",
            onValueChange = { selectedType ->
                val changed = !selectedType.equals(resinType, ignoreCase = true)
                resinType = selectedType
                error = null
                if (changed) {
                    wavelengthNm = ResinCatalog.defaultWavelengthForBrand(brand, selectedType)
                    val updatedColors = ResinCatalog.colorsForBrandAndType(brand, selectedType)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(colorName, ignoreCase = true) }) {
                        val first = updatedColors.first()
                        colorName = first.name
                        colorHex = first.hex
                    }
                }
            },
            testTag = "resin_type_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        WorkshopColorDropdownSelector(
            label = "Color *",
            colorName = colorName,
            colorHex = colorHex,
            options = colorOptions,
            placeholder = "Select resin color...",
            onSelect = { pickedName, pickedHex ->
                colorName = pickedName
                colorHex = pickedHex
                error = null
            },
            onCustomNameChange = { colorName = it },
            testTag = "resin_color_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopDropdownSelector(
                label = "Wavelength",
                value = "$wavelengthNm nm",
                options = ResinCatalog.wavelengthsNm.map { "$it nm" },
                placeholder = "405 nm",
                allowCustom = false,
                onValueChange = { wavelengthNm = it.removeSuffix(" nm").trim().toIntOrNull() ?: 405 },
                testTag = "resin_wavelength_dropdown",
                modifier = Modifier.weight(1f),
            )
            WorkshopDropdownSelector(
                label = "Bottle size",
                value = "${totalVolume} mL",
                options = ResinCatalog.bottleVolumesMl.map { "$it mL" },
                placeholder = "1000 mL",
                allowCustom = true,
                onValueChange = { picked ->
                    val cleaned = picked.removeSuffix(" mL").removeSuffix("ml").trim()
                    if (cleaned.isNotEmpty()) {
                        totalVolume = cleaned
                        if (initial == null) remainingVolume = cleaned
                    }
                },
                testTag = "resin_volume_dropdown",
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = totalVolume,
                onValueChange = {
                    totalVolume = it
                    if (initial == null) remainingVolume = it
                },
                label = { Text("Total volume (mL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = remainingVolume,
                onValueChange = { remainingVolume = it },
                label = { Text("Remaining (mL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        if (initial == null) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { raw -> quantity = raw.filter { it.isDigit() }.take(3) },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(1f).testTag("resin_quantity_input"),
                )
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price (each)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = lowAlert,
                onValueChange = { lowAlert = it },
                label = { Text("Low alert (mL)") },
                placeholder = { Text("Default") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(10.dp))
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = price,
                    onValueChange = { price = it },
                    label = { Text("Price") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                    value = lowAlert,
                    onValueChange = { lowAlert = it },
                    label = { Text("Low alert (mL)") },
                    placeholder = { Text("Default") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / cabinet") },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = purchaseDate,
                onValueChange = { purchaseDate = it },
                label = { Text("Purchase date") },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes / exposure settings") },
            minLines = 2,
            maxLines = 3,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )

        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopSecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
            MintPrimaryButton(
                text = if (initial == null) "Save resin" else "Update resin",
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_resin_button"),
                onClick = {
                    val b = brand.trim()
                    val t = resinType.trim()
                    if (b.isBlank() || t.isBlank()) {
                        error = "Brand and resin type are required."
                        return@MintPrimaryButton
                    }
                    val total = totalVolume.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(1.0)
                        ?: defaultBottleVolumeMl
                    val rem = remainingVolume.replace(',', '.').toDoubleOrNull()?.coerceIn(0.0, maxOf(total, 100000.0))
                        ?: total
                    val qty = if (initial == null) quantity.toIntOrNull()?.coerceIn(1, 999) ?: 1 else 1
                    onSave(
                        ResinEntity(
                            id = initial?.id ?: 0L,
                            brand = b,
                            resinType = t,
                            colorName = colorName.trim().ifBlank { "Grey" },
                            colorHex = colorHex,
                            wavelengthNm = wavelengthNm,
                            totalVolumeMl = total,
                            remainingVolumeMl = rem,
                            price = price.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            lowStockThresholdMl = lowAlert.replace(',', '.').toDoubleOrNull()?.takeIf { it > 0.0 },
                            location = location.trim(),
                            purchaseDate = purchaseDate.trim(),
                            notes = notes.trim(),
                        ),
                        qty,
                    )
                    onDismiss()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogResinUsageDialog(
    resin: ResinEntity,
    onLog: (Double, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var mlText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    WorkshopModalShell(
        title = "Log resin usage",
        subtitle = "${resin.brand} ${resin.resinType} (${resin.colorName}) — ${WorkshopFormat.ml(resin.remainingVolumeMl)} left",
        onDismiss = onDismiss,
    ) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(25, 50, 100, 200, 500).forEach { quick ->
                FilterChip(
                    selected = mlText == quick.toString(),
                    onClick = { mlText = quick.toString(); error = null },
                    label = { Text("$quick mL") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MintContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = mlText,
            onValueChange = { mlText = it; error = null },
            label = { Text("Milliliters used (mL)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("resin_usage_ml_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Note / print job (optional)") },
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        error?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopSecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
            MintPrimaryButton(
                text = "Log usage",
                modifier = Modifier
                    .weight(1f)
                    .testTag("confirm_resin_usage_button"),
                onClick = {
                    val ml = mlText.replace(',', '.').toDoubleOrNull()
                    if (ml == null || ml <= 0.0) {
                        error = "Enter a valid volume greater than 0 mL."
                        return@MintPrimaryButton
                    }
                    onLog(ml, note.trim())
                    onDismiss()
                },
            )
        }
    }
}
