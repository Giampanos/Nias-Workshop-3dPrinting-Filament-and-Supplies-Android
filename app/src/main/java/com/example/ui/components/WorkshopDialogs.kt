package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppSettings
import com.example.data.FilamentColorOption
import com.example.data.FilamentDiameters
import com.example.data.FilamentEntity
import com.example.data.LocalBackupMeta
import com.example.data.NozzleEntity
import com.example.data.ResinCatalog
import com.example.data.ShoppingItemEntity
import com.example.data.ShoppingItemType
import com.example.data.WorkshopCatalog
import com.example.data.WorkshopFormat
import com.example.ui.theme.MintBorder
import com.example.ui.theme.MintContainer
import com.example.ui.theme.TextMuted

@Composable
internal fun workshopFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
    focusedLabelColor = MaterialTheme.colorScheme.primary,
    unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
    focusedTextColor = MaterialTheme.colorScheme.onSurface,
    unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    cursorColor = MaterialTheme.colorScheme.primary,
)

@Composable
internal fun WorkshopModalShell(
    title: String,
    subtitle: String? = null,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .padding(vertical = 20.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.small,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Outlined.Close,
                            contentDescription = "Close dialog",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(14.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
internal fun WorkshopDropdownSelector(
    label: String,
    value: String,
    options: List<String>,
    placeholder: String,
    allowCustom: Boolean = true,
    onValueChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val customOption = "Other (custom)..."
    val normalizedOptions = remember(options) {
        options.map { it.trim() }.filter { it.isNotEmpty() }.distinctBy { it.lowercase() }
    }
    var expanded by remember { mutableStateOf(false) }
    var useCustom by remember(allowCustom) {
        mutableStateOf(
            allowCustom &&
                value.isNotBlank() &&
                normalizedOptions.none { it.equals(value, ignoreCase = true) },
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = when {
                    useCustom -> customOption
                    value.isNotBlank() -> value
                    else -> ""
                },
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                placeholder = { Text(placeholder, color = TextMuted) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Open $label dropdown",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = true },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .heightIn(max = 320.dp),
            ) {
                normalizedOptions.forEach { option ->
                    val isSelected = !useCustom && value.equals(option, ignoreCase = true)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = option,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                            )
                        },
                        onClick = {
                            useCustom = false
                            expanded = false
                            onValueChange(option)
                        },
                    )
                }
                if (allowCustom) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = customOption,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        },
                        onClick = {
                            useCustom = true
                            expanded = false
                            if (normalizedOptions.any { it.equals(value, ignoreCase = true) }) {
                                onValueChange("")
                            }
                        },
                    )
                }
            }
        }
        if (allowCustom && useCustom) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { Text("Custom $label") },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTag}_custom"),
            )
        }
    }
}

@Composable
internal fun WorkshopColorDropdownSelector(
    label: String,
    colorName: String,
    colorHex: String,
    options: List<FilamentColorOption>,
    placeholder: String,
    onSelect: (String, String) -> Unit,
    onCustomNameChange: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val customOption = "Other (custom)..."
    var expanded by remember { mutableStateOf(false) }
    var useCustom by remember(options) {
        mutableStateOf(
            colorName.isNotBlank() && options.none { it.name.equals(colorName, ignoreCase = true) },
        )
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = when {
                    useCustom -> customOption
                    colorName.isNotBlank() -> colorName
                    else -> ""
                },
                onValueChange = {},
                readOnly = true,
                label = { Text(label) },
                placeholder = { Text(placeholder, color = TextMuted) },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(colorHex))
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Outlined.KeyboardArrowDown,
                        contentDescription = "Open $label dropdown",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag),
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .heightIn(min = 48.dp)
                    .clickable { expanded = true },
            )
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                modifier = Modifier
                    .fillMaxWidth(0.84f)
                    .heightIn(max = 320.dp),
            ) {
                options.forEach { option ->
                    val isSelected = !useCustom && colorName.equals(option.name, ignoreCase = true)
                    DropdownMenuItem(
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(option.hex))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                                        shape = CircleShape,
                                    ),
                            )
                        },
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = option.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    ),
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    text = option.hex,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                        },
                        onClick = {
                            useCustom = false
                            expanded = false
                            onSelect(option.name, option.hex)
                        },
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                DropdownMenuItem(
                    text = {
                        Text(
                            text = customOption,
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.primary,
                        )
                    },
                    onClick = {
                        useCustom = true
                        expanded = false
                        if (options.any { it.name.equals(colorName, ignoreCase = true) }) {
                            onCustomNameChange("")
                        }
                    },
                )
            }
        }
        if (useCustom) {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = colorName,
                onValueChange = onCustomNameChange,
                label = { Text("Custom $label") },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(colorHex))
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("${testTag}_custom"),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditFilamentDialog(
    initial: FilamentEntity?,
    availableBrands: List<String>,
    defaultSpoolWeightG: Double,
    onSave: (FilamentEntity, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    var brand by remember { mutableStateOf(initial?.brand.orEmpty()) }
    var material by remember { mutableStateOf(initial?.material.orEmpty()) }
    var colorName by remember { mutableStateOf(initial?.colorName.orEmpty()) }
    var colorHex by remember { mutableStateOf(initial?.colorHex ?: "#5CE6B4") }
    var diameter by remember { mutableStateOf(initial?.diameterMm ?: 1.75) }
    var quantity by remember { mutableStateOf("1") }
    var totalWeight by remember { mutableStateOf((initial?.totalWeightG ?: defaultSpoolWeightG).toInt().toString()) }
    var remainingWeight by remember { mutableStateOf((initial?.remainingWeightG ?: defaultSpoolWeightG).toInt().toString()) }
    var price by remember { mutableStateOf(initial?.price?.takeIf { it > 0 }?.toString().orEmpty()) }
    var lowThreshold by remember { mutableStateOf(initial?.lowStockThresholdG?.toInt()?.toString().orEmpty()) }
    var location by remember { mutableStateOf(initial?.location.orEmpty()) }
    var purchaseDate by remember { mutableStateOf(initial?.purchaseDate ?: WorkshopFormat.dateShort(System.currentTimeMillis())) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    val materialOptions = remember(brand) {
        WorkshopCatalog.materialsForBrand(brand)
    }
    val colorOptions = remember(brand, material) {
        WorkshopCatalog.colorsForBrandAndMaterial(brand, material)
    }

    WorkshopModalShell(
        title = if (initial == null) "Add filament spool" else "Edit filament spool",
        subtitle = "Brand-specific material lines update automatically when you pick a brand.",
        onDismiss = onDismiss,
    ) {
        WorkshopDropdownSelector(
            label = "Brand *",
            value = brand,
            options = availableBrands,
            placeholder = "Select filament brand...",
            onValueChange = { selectedBrand ->
                val changed = !selectedBrand.equals(brand, ignoreCase = true)
                brand = selectedBrand
                error = null
                if (changed) {
                    val updatedList = WorkshopCatalog.materialsForBrand(selectedBrand)
                    val nextMaterial = if (material.isNotBlank() && updatedList.none { it.equals(material, ignoreCase = true) }) {
                        updatedList.firstOrNull().orEmpty()
                    } else {
                        material
                    }
                    material = nextMaterial
                    val updatedColors = WorkshopCatalog.colorsForBrandAndMaterial(selectedBrand, nextMaterial)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(colorName, ignoreCase = true) }) {
                        colorName = ""
                    }
                }
            },
            testTag = "filament_brand_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        WorkshopDropdownSelector(
            label = "Material / Line *",
            value = material,
            options = materialOptions,
            placeholder = if (brand.isBlank()) "Select material..." else "Select $brand line...",
            onValueChange = { selectedMaterial ->
                val changed = !selectedMaterial.equals(material, ignoreCase = true)
                material = selectedMaterial
                error = null
                if (changed) {
                    val updatedColors = WorkshopCatalog.colorsForBrandAndMaterial(brand, selectedMaterial)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(colorName, ignoreCase = true) }) {
                        colorName = ""
                    }
                }
            },
            testTag = "filament_material_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (colorOptions.isNotEmpty()) {
            WorkshopColorDropdownSelector(
                label = "Color name *",
                colorName = colorName,
                colorHex = colorHex,
                options = colorOptions,
                placeholder = "Select $material color...",
                onSelect = { name, hex ->
                    colorName = name
                    colorHex = hex
                },
                onCustomNameChange = { colorName = it },
                testTag = "filament_color_dropdown",
            )
        } else {
            OutlinedTextField(
                value = colorName,
                onValueChange = { colorName = it },
                label = { Text("Color name *") },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(parseHexColor(colorHex))
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                    )
                },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.fillMaxWidth().testTag("filament_color_input"),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopDropdownSelector(
                label = "Diameter",
                value = "$diameter mm",
                options = FilamentDiameters.map { "$it mm" },
                placeholder = "Select diameter...",
                allowCustom = false,
                onValueChange = { picked ->
                    diameter = picked.removeSuffix(" mm").toDoubleOrNull() ?: 1.75
                },
                testTag = "filament_diameter_dropdown",
                modifier = if (initial == null) Modifier.weight(0.6f) else Modifier.fillMaxWidth(),
            )
            if (initial == null) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { raw -> quantity = raw.filter { it.isDigit() }.take(3) },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(0.4f).testTag("filament_quantity_input"),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = totalWeight,
                onValueChange = { totalWeight = it },
                label = { Text("Total (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = remainingWeight,
                onValueChange = { remainingWeight = it },
                label = { Text("Remaining (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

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
                value = lowThreshold,
                onValueChange = { lowThreshold = it },
                label = { Text("Low alert (g)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Storage location") },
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
            label = { Text("Notes (temps, dry box, print profile...)") },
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
                text = if (initial == null) "Save spool" else "Update spool",
                modifier = Modifier.weight(1f).testTag("save_filament_button"),
                onClick = {
                    val b = brand.trim()
                    if (b.isBlank()) {
                        error = "Please select or enter a filament brand."
                        return@MintPrimaryButton
                    }
                    val totalG = totalWeight.toDoubleOrNull()?.coerceAtLeast(1.0) ?: defaultSpoolWeightG
                    val remG = remainingWeight.toDoubleOrNull()?.coerceIn(0.0, totalG) ?: totalG
                    val qty = if (initial == null) quantity.toIntOrNull()?.coerceIn(1, 999) ?: 1 else 1
                    onSave(
                        FilamentEntity(
                            id = initial?.id ?: 0L,
                            brand = b,
                            material = material.trim().ifBlank { "PLA" },
                            colorName = colorName.trim().ifBlank { "Standard" },
                            colorHex = colorHex,
                            diameterMm = diameter,
                            totalWeightG = totalG,
                            remainingWeightG = remG,
                            price = price.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            lowStockThresholdG = lowThreshold.toDoubleOrNull()?.takeIf { it > 0.0 },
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
fun LogUsageDialog(
    filament: FilamentEntity,
    onLog: (Double, String) -> Unit,
    onDismiss: () -> Unit,
) {
    var gramsText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    WorkshopModalShell(
        title = "Log filament usage",
        subtitle = "${filament.brand} ${filament.material} • ${filament.colorName} (${WorkshopFormat.grams(filament.remainingWeightG)} left)",
        onDismiss = onDismiss,
    ) {
        Text("Quick deduct", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(10, 25, 50, 100, 250).forEach { amount ->
                WorkshopSecondaryButton("$amount g", onClick = { gramsText = amount.toString(); error = null })
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = gramsText,
            onValueChange = { gramsText = it; error = null },
            label = { Text("Grams used *") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth().testTag("usage_grams_input"),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = note,
            onValueChange = { note = it },
            label = { Text("Print name / note (optional)") },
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
                text = "Record usage",
                modifier = Modifier.weight(1f).testTag("record_usage_button"),
                onClick = {
                    val g = gramsText.replace(',', '.').toDoubleOrNull() ?: 0.0
                    if (g <= 0.0) {
                        error = "Enter grams greater than 0."
                        return@MintPrimaryButton
                    }
                    onLog(g, note.trim())
                    onDismiss()
                },
            )
        }
    }
}

@Composable
fun AddEditNozzleDialog(
    initial: NozzleEntity?,
    availablePrinterBrands: List<String>,
    onSave: (NozzleEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var brand by remember { mutableStateOf(initial?.printerBrand.orEmpty()) }
    var system by remember { mutableStateOf(initial?.system.orEmpty()) }
    var diameter by remember { mutableStateOf(initial?.diameterMm ?: 0.4) }
    var material by remember { mutableStateOf(initial?.material ?: "Brass") }
    var quantity by remember { mutableStateOf((initial?.quantity ?: 1).toString()) }
    var unitPrice by remember { mutableStateOf(initial?.unitPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var lowAlert by remember { mutableStateOf(initial?.lowStockThreshold?.toString().orEmpty()) }
    var location by remember { mutableStateOf(initial?.location.orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    val nozzleModelOptions = remember(brand) {
        WorkshopCatalog.nozzleModelsForBrand(brand)
    }

    WorkshopModalShell(
        title = if (initial == null) "Add nozzle" else "Edit nozzle",
        subtitle = "Nozzle models update automatically for your selected printer brand.",
        onDismiss = onDismiss,
    ) {
        WorkshopDropdownSelector(
            label = "Printer brand *",
            value = brand,
            options = availablePrinterBrands,
            placeholder = "Select printer brand...",
            onValueChange = { selectedBrand ->
                val changed = !selectedBrand.equals(brand, ignoreCase = true)
                brand = selectedBrand
                error = null
                if (changed) {
                    val models = WorkshopCatalog.nozzleModelsForBrand(selectedBrand)
                    if (system.isNotBlank() && models.none { it.equals(system, ignoreCase = true) }) {
                        system = models.firstOrNull().orEmpty()
                    }
                }
            },
            testTag = "nozzle_brand_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        WorkshopDropdownSelector(
            label = "Nozzle model / System *",
            value = system,
            options = nozzleModelOptions,
            placeholder = if (brand.isBlank()) "Select nozzle model..." else "Select $brand model...",
            onValueChange = { system = it; error = null },
            testTag = "nozzle_model_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopDropdownSelector(
                label = "Diameter",
                value = WorkshopFormat.mm(diameter),
                options = WorkshopCatalog.nozzleDiameters.map { WorkshopFormat.mm(it) },
                placeholder = "0.4 mm",
                allowCustom = false,
                onValueChange = { picked ->
                    diameter = picked.removeSuffix(" mm").trim().toDoubleOrNull() ?: 0.4
                },
                testTag = "nozzle_diameter_dropdown",
                modifier = Modifier.weight(0.45f),
            )
            WorkshopDropdownSelector(
                label = "Material",
                value = material,
                options = WorkshopCatalog.nozzleMaterials,
                placeholder = "Select material...",
                onValueChange = { material = it },
                testTag = "nozzle_material_dropdown",
                modifier = Modifier.weight(0.55f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = quantity,
                onValueChange = { quantity = it },
                label = { Text("Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = unitPrice,
                onValueChange = { unitPrice = it },
                label = { Text("Unit price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = lowAlert,
                onValueChange = { lowAlert = it },
                label = { Text("Low alert qty") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text("Location / drawer") },
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes") },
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
                text = if (initial == null) "Save nozzle" else "Update nozzle",
                modifier = Modifier.weight(1f).testTag("save_nozzle_button"),
                onClick = {
                    val b = brand.trim()
                    if (b.isBlank()) {
                        error = "Please select or enter a printer brand."
                        return@MintPrimaryButton
                    }
                    onSave(
                        NozzleEntity(
                            id = initial?.id ?: 0L,
                            printerBrand = b,
                            system = system.trim().ifBlank { "Standard" },
                            diameterMm = diameter,
                            material = material.trim().ifBlank { "Brass" },
                            quantity = quantity.toIntOrNull()?.coerceAtLeast(0) ?: 1,
                            unitPrice = unitPrice.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            lowStockThreshold = lowAlert.toIntOrNull()?.takeIf { it > 0 },
                            location = location.trim(),
                            notes = notes.trim(),
                        ),
                    )
                    onDismiss()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AddEditShoppingItemDialog(
    initial: ShoppingItemEntity?,
    filamentBrands: List<String>,
    resinBrands: List<String>,
    printerBrands: List<String>,
    defaultSpoolWeightG: Double,
    defaultBottleVolumeMl: Double,
    onSave: (ShoppingItemEntity) -> Unit,
    onDismiss: () -> Unit,
) {
    var type by remember { mutableStateOf(initial?.itemType ?: ShoppingItemType.FILAMENT) }
    var brand by remember { mutableStateOf(initial?.brand.orEmpty()) }
    var name by remember { mutableStateOf(initial?.name.orEmpty()) }
    var spec by remember { mutableStateOf(initial?.spec.orEmpty()) }
    var colorHex by remember { mutableStateOf(initial?.colorHex ?: "#5CE6B4") }
    var diameter by remember { mutableStateOf(initial?.diameterMm ?: if (type == ShoppingItemType.NOZZLE) 0.4 else 1.75) }
    var weight by remember {
        mutableStateOf(
            (initial?.weightG ?: if (type == ShoppingItemType.RESIN) defaultBottleVolumeMl else defaultSpoolWeightG)
                .toInt().toString(),
        )
    }
    var qty by remember { mutableStateOf((initial?.quantity ?: 1).toString()) }
    var price by remember { mutableStateOf(initial?.estimatedUnitPrice?.takeIf { it > 0 }?.toString().orEmpty()) }
    var notes by remember { mutableStateOf(initial?.notes.orEmpty()) }
    var error by remember { mutableStateOf<String?>(null) }

    val brandOptions = remember(type, filamentBrands, resinBrands, printerBrands) {
        when (type) {
            ShoppingItemType.FILAMENT -> filamentBrands
            ShoppingItemType.RESIN -> resinBrands
            ShoppingItemType.NOZZLE -> printerBrands
            else -> (filamentBrands + resinBrands + printerBrands).distinctBy { it.lowercase() }.sortedBy { it.lowercase() }
        }
    }
    val materialOptions = remember(type, brand) {
        if (type == ShoppingItemType.RESIN) ResinCatalog.resinTypesForBrand(brand)
        else WorkshopCatalog.materialsForBrand(brand)
    }
    val nozzleModelOptions = remember(brand) { WorkshopCatalog.nozzleModelsForBrand(brand) }
    val shoppingColorOptions = remember(type, brand, name) {
        when (type) {
            ShoppingItemType.FILAMENT -> WorkshopCatalog.colorsForBrandAndMaterial(brand, name)
            ShoppingItemType.RESIN -> ResinCatalog.colorsForBrandAndType(brand, name)
            else -> emptyList()
        }
    }

    WorkshopModalShell(
        title = if (initial == null) "Add shopping item" else "Edit shopping item",
        subtitle = "Items marked as bought can move directly into your inventory.",
        onDismiss = onDismiss,
    ) {
        Text("Category", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(4.dp))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(
                ShoppingItemType.FILAMENT,
                ShoppingItemType.RESIN,
                ShoppingItemType.NOZZLE,
                ShoppingItemType.SUPPLY,
            ).forEach { t ->
                FilterChip(
                    selected = type == t,
                    onClick = {
                        type = t
                        diameter = if (t == ShoppingItemType.NOZZLE) 0.4 else 1.75
                        if (initial == null) {
                            weight = (if (t == ShoppingItemType.RESIN) defaultBottleVolumeMl else defaultSpoolWeightG)
                                .toInt().toString()
                        }
                    },
                    label = { Text(t.lowercase().replaceFirstChar(Char::uppercase)) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MintContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.primary,
                    ),
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))

        WorkshopDropdownSelector(
            label = if (type == ShoppingItemType.NOZZLE) "Printer brand *" else "Brand *",
            value = brand,
            options = brandOptions,
            placeholder = when (type) {
                ShoppingItemType.NOZZLE -> "Select printer brand..."
                ShoppingItemType.RESIN -> "Select resin brand..."
                else -> "Select brand..."
            },
            onValueChange = { selectedBrand ->
                val changed = !selectedBrand.equals(brand, ignoreCase = true)
                brand = selectedBrand
                error = null
                if (changed && type == ShoppingItemType.FILAMENT) {
                    val updatedList = WorkshopCatalog.materialsForBrand(selectedBrand)
                    val nextMaterial = if (name.isNotBlank() && updatedList.none { it.equals(name, ignoreCase = true) }) {
                        updatedList.firstOrNull().orEmpty()
                    } else {
                        name
                    }
                    name = nextMaterial
                    val updatedColors = WorkshopCatalog.colorsForBrandAndMaterial(selectedBrand, nextMaterial)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(spec, ignoreCase = true) }) {
                        spec = ""
                    }
                } else if (changed && type == ShoppingItemType.RESIN) {
                    val updatedList = ResinCatalog.resinTypesForBrand(selectedBrand)
                    val nextType = if (name.isNotBlank() && updatedList.none { it.equals(name, ignoreCase = true) }) {
                        updatedList.firstOrNull().orEmpty()
                    } else {
                        name
                    }
                    name = nextType
                    val updatedColors = ResinCatalog.colorsForBrandAndType(selectedBrand, nextType)
                    if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(spec, ignoreCase = true) }) {
                        spec = ""
                    }
                }
            },
            testTag = "shopping_brand_dropdown",
        )
        Spacer(modifier = Modifier.height(10.dp))

        when (type) {
            ShoppingItemType.FILAMENT, ShoppingItemType.RESIN -> {
                WorkshopDropdownSelector(
                    label = if (type == ShoppingItemType.RESIN) "Resin type / Line *" else "Material / Line *",
                    value = name,
                    options = materialOptions,
                    placeholder = if (type == ShoppingItemType.RESIN) "Select resin type..." else "Select filament line...",
                    onValueChange = { selectedMaterial ->
                        val changed = !selectedMaterial.equals(name, ignoreCase = true)
                        name = selectedMaterial
                        error = null
                        if (changed) {
                            val updatedColors = if (type == ShoppingItemType.RESIN) {
                                ResinCatalog.colorsForBrandAndType(brand, selectedMaterial)
                            } else {
                                WorkshopCatalog.colorsForBrandAndMaterial(brand, selectedMaterial)
                            }
                            if (updatedColors.isNotEmpty() && updatedColors.none { it.name.equals(spec, ignoreCase = true) }) {
                                spec = ""
                            }
                        }
                    },
                    testTag = "shopping_material_dropdown",
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (shoppingColorOptions.isNotEmpty()) {
                    WorkshopColorDropdownSelector(
                        label = "Color name",
                        colorName = spec,
                        colorHex = colorHex,
                        options = shoppingColorOptions,
                        placeholder = "Select $name color...",
                        onSelect = { pickedName, pickedHex ->
                            spec = pickedName
                            colorHex = pickedHex
                        },
                        onCustomNameChange = { spec = it },
                        testTag = "shopping_color_dropdown",
                    )
                } else {
                    OutlinedTextField(
                        value = spec,
                        onValueChange = { spec = it },
                        label = { Text("Color name") },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(parseHexColor(colorHex))
                                    .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape),
                            )
                        },
                        singleLine = true,
                        colors = workshopFieldColors(),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            ShoppingItemType.NOZZLE -> {
                WorkshopDropdownSelector(
                    label = "Nozzle model / System *",
                    value = name,
                    options = nozzleModelOptions,
                    placeholder = "Select nozzle model...",
                    onValueChange = { name = it; error = null },
                    testTag = "shopping_nozzle_model_dropdown",
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    WorkshopDropdownSelector(
                        label = "Diameter",
                        value = WorkshopFormat.mm(diameter),
                        options = WorkshopCatalog.nozzleDiameters.map { WorkshopFormat.mm(it) },
                        placeholder = "0.4 mm",
                        allowCustom = false,
                        onValueChange = { diameter = it.removeSuffix(" mm").trim().toDoubleOrNull() ?: 0.4 },
                        testTag = "shopping_nozzle_diameter_dropdown",
                        modifier = Modifier.weight(0.45f),
                    )
                    WorkshopDropdownSelector(
                        label = "Material",
                        value = spec,
                        options = WorkshopCatalog.nozzleMaterials,
                        placeholder = "Brass...",
                        onValueChange = { spec = it },
                        testTag = "shopping_nozzle_material_dropdown",
                        modifier = Modifier.weight(0.55f),
                    )
                }
            }

            else -> {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Item name *") },
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = spec,
                    onValueChange = { spec = it },
                    label = { Text("Specification / size") },
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = qty,
                onValueChange = { qty = it },
                label = { Text("Quantity") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Est. unit price") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.weight(1f),
            )
        }
        if (type == ShoppingItemType.FILAMENT) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(
                    value = weight,
                    onValueChange = { weight = it },
                    label = { Text("Spool weight (g)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    colors = workshopFieldColors(),
                    modifier = Modifier.weight(1f),
                )
                WorkshopDropdownSelector(
                    label = "Diameter",
                    value = "$diameter mm",
                    options = FilamentDiameters.map { "$it mm" },
                    placeholder = "1.75 mm",
                    allowCustom = false,
                    onValueChange = { diameter = it.removeSuffix(" mm").toDoubleOrNull() ?: 1.75 },
                    testTag = "shopping_filament_diameter_dropdown",
                    modifier = Modifier.weight(1f),
                )
            }
        } else if (type == ShoppingItemType.RESIN) {
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text("Bottle volume (mL)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                colors = workshopFieldColors(),
                modifier = Modifier.fillMaxWidth(),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = notes,
            onValueChange = { notes = it },
            label = { Text("Notes / vendor") },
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
                text = if (initial == null) "Add item" else "Update item",
                modifier = Modifier.weight(1f).testTag("save_shopping_button"),
                onClick = {
                    if (brand.isBlank() || name.isBlank()) {
                        error = "Brand and material/model name are required."
                        return@MintPrimaryButton
                    }
                    onSave(
                        ShoppingItemEntity(
                            id = initial?.id ?: 0L,
                            itemType = type,
                            brand = brand.trim(),
                            name = name.trim(),
                            spec = spec.trim(),
                            colorHex = colorHex,
                            diameterMm = diameter,
                            weightG = weight.toDoubleOrNull()?.coerceAtLeast(1.0)
                                ?: if (type == ShoppingItemType.RESIN) defaultBottleVolumeMl else defaultSpoolWeightG,
                            quantity = qty.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            estimatedUnitPrice = price.replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0,
                            purchased = initial?.purchased ?: false,
                            notes = notes.trim(),
                        ),
                    )
                    onDismiss()
                },
            )
        }
    }
}

@Composable
fun SettingsDialog(
    settings: AppSettings,
    onSave: (AppSettings) -> Unit,
    onDismiss: () -> Unit,
) {
    var lowFilament by remember { mutableStateOf(settings.filamentLowStockG.toInt().toString()) }
    var lowResin by remember { mutableStateOf(settings.resinLowStockMl.toInt().toString()) }
    var lowNozzle by remember { mutableStateOf(settings.nozzleLowStockQty.toString()) }
    var defaultWeight by remember { mutableStateOf(settings.defaultSpoolWeightG.toInt().toString()) }
    var defaultBottle by remember { mutableStateOf(settings.defaultBottleVolumeMl.toInt().toString()) }
    var currency by remember { mutableStateOf(settings.currencySymbol) }
    var checkUpdates by remember { mutableStateOf(settings.checkUpdatesOnStart) }

    WorkshopModalShell(
        title = "Settings",
        subtitle = "Low-stock thresholds, default spool/bottle sizes, and display preferences.",
        onDismiss = onDismiss,
    ) {
        OutlinedTextField(
            value = lowFilament,
            onValueChange = { lowFilament = it },
            label = { Text("Filament low-stock threshold (g)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = lowResin,
            onValueChange = { lowResin = it },
            label = { Text("Resin low-stock threshold (mL)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = lowNozzle,
            onValueChange = { lowNozzle = it },
            label = { Text("Nozzle low-stock threshold (qty)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = defaultWeight,
            onValueChange = { defaultWeight = it },
            label = { Text("Default spool weight (g)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = defaultBottle,
            onValueChange = { defaultBottle = it },
            label = { Text("Default resin bottle volume (mL)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedTextField(
            value = currency,
            onValueChange = { currency = it.take(4) },
            label = { Text("Currency symbol (e.g. €, \$, £ — optional)") },
            singleLine = true,
            colors = workshopFieldColors(),
            modifier = Modifier.fillMaxWidth(),
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .clickable { checkUpdates = !checkUpdates },
        ) {
            Checkbox(
                checked = checkUpdates,
                onCheckedChange = { checkUpdates = it },
                colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary),
            )
            Text(
                text = "Check for updates on startup",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopSecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
            MintPrimaryButton(
                text = "Save settings",
                modifier = Modifier.weight(1f).testTag("save_settings_button"),
                onClick = {
                    onSave(
                        settings.copy(
                            filamentLowStockG = lowFilament.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 200.0,
                            resinLowStockMl = lowResin.toDoubleOrNull()?.coerceAtLeast(0.0) ?: 200.0,
                            nozzleLowStockQty = lowNozzle.toIntOrNull()?.coerceAtLeast(0) ?: 2,
                            defaultSpoolWeightG = defaultWeight.toDoubleOrNull()?.coerceAtLeast(50.0) ?: 1000.0,
                            defaultBottleVolumeMl = defaultBottle.toDoubleOrNull()?.coerceAtLeast(50.0) ?: 1000.0,
                            currencySymbol = currency.trim(),
                            checkUpdatesOnStart = checkUpdates,
                        ),
                    )
                    onDismiss()
                },
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupsSyncDialog(
    settings: AppSettings,
    isDriveSyncing: Boolean,
    driveStatusMessage: String?,
    driveStatusIsError: Boolean,
    localBackups: List<LocalBackupMeta>,
    onConnectDrive: () -> Unit,
    onDriveSyncNow: () -> Unit,
    onDrivePush: () -> Unit,
    onDrivePull: () -> Unit,
    onToggleDriveAutoSync: (Boolean) -> Unit,
    onDisconnectDrive: () -> Unit,
    onLinkSyncFile: () -> Unit,
    onUnlinkSyncFile: () -> Unit,
    onToggleAutoSync: (Boolean) -> Unit,
    onPushSync: () -> Unit,
    onPullSync: () -> Unit,
    onCreateSnapshot: () -> Unit,
    onRestoreSnapshot: (String) -> Unit,
    onDeleteSnapshot: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    WorkshopModalShell(
        title = "Backups & File Sync",
        subtitle = "Sync directly with Google Drive (no extra apps) or link a single Windows-compatible JSON file.",
        onDismiss = onDismiss,
    ) {
        Surface(
            color = MintContainer.copy(alpha = 0.72f),
            shape = MaterialTheme.shapes.extraSmall,
            border = BorderStroke(1.dp, MintBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "GOOGLE DRIVE SYNC (WINDOWS + ANDROID)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (!settings.googleDriveEnabled) {
                    Text(
                        text = "Connect Google Drive once to auto-sync \"Nias Workshop/NiasWorkshop-sync.json\" in the exact Windows .NET backup format—no helper apps needed on Android.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    MintPrimaryButton(
                        text = if (isDriveSyncing) "Connecting..." else "Connect Google Drive",
                        onClick = onConnectDrive,
                        modifier = Modifier.testTag("drive_connect_button"),
                    )
                } else {
                    Text(
                        text = if (isDriveSyncing) "Syncing with Google Drive..." else "Connected • Nias Workshop/NiasWorkshop-sync.json",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (settings.googleDriveLastSyncedMillis > 0L) {
                        Text(
                            text = "Last synced: ${WorkshopFormat.dateTimeShort(settings.googleDriveLastSyncedMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Auto-sync changes to Google Drive",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Switch(
                            checked = settings.googleDriveAutoSync,
                            onCheckedChange = onToggleDriveAutoSync,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MintPrimaryButton(
                            text = if (isDriveSyncing) "Syncing..." else "Sync now",
                            onClick = onDriveSyncNow,
                            modifier = Modifier.testTag("drive_sync_now_button"),
                        )
                        WorkshopSecondaryButton("Pull from Drive", onClick = onDrivePull)
                        WorkshopSecondaryButton("Push to Drive", onClick = onDrivePush)
                        WorkshopSecondaryButton("Disconnect", onClick = onDisconnectDrive, isDanger = true)
                    }
                }
                if (!driveStatusMessage.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        color = if (driveStatusIsError) {
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.85f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHigh
                        },
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(
                            1.dp,
                            if (driveStatusIsError) MaterialTheme.colorScheme.error.copy(alpha = 0.6f) else MintBorder,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = driveStatusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (driveStatusIsError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(10.dp),
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Surface(
            color = MintContainer.copy(alpha = 0.65f),
            shape = MaterialTheme.shapes.extraSmall,
            border = BorderStroke(1.dp, MintBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text(
                    text = "LINKED SINGLE-FILE SYNC",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(6.dp))
                if (settings.syncFileUri.isBlank()) {
                    Text(
                        text = "No shared backup file linked yet. Pick a nias_workshop_backup.json file stored in a shared folder to keep Android and Windows synced.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    MintPrimaryButton("Link sync file...", onClick = onLinkSyncFile)
                } else {
                    Text(
                        text = settings.syncFileName.ifBlank { "Linked JSON file" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (settings.lastSyncedAtMillis > 0L) {
                        Text(
                            text = "Last synced: ${WorkshopFormat.dateTimeShort(settings.lastSyncedAtMillis)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = "Auto-save changes to file",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Switch(
                            checked = settings.autoSyncToFile,
                            onCheckedChange = onToggleAutoSync,
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MintPrimaryButton("Save to file", onClick = onPushSync)
                        WorkshopSecondaryButton("Load from file", onClick = onPullSync)
                        WorkshopSecondaryButton("Change file", onClick = onLinkSyncFile)
                        WorkshopSecondaryButton("Unlink", onClick = onUnlinkSyncFile, isDanger = true)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "LOCAL SNAPSHOTS (${localBackups.size})",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            WorkshopSecondaryButton("Create snapshot", onClick = onCreateSnapshot)
        }
        Spacer(modifier = Modifier.height(8.dp))
        if (localBackups.isEmpty()) {
            EmptyInventoryText("No local snapshots yet. Snapshots are created automatically when you add, edit, or import items.")
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                localBackups.forEach { snap ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        shape = MaterialTheme.shapes.extraSmall,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = WorkshopFormat.dateTimeShort(snap.timestampMillis),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "${snap.itemCount} items • ${(snap.sizeBytes / 1024.0).let { if (it < 1.0) "${snap.sizeBytes} B" else String.format("%.1f KB", it) }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            IconButton(onClick = { onRestoreSnapshot(snap.fileName) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Restore,
                                    contentDescription = "Restore snapshot",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = { onDeleteSnapshot(snap.fileName) }) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = "Delete snapshot",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    WorkshopModalShell(title = title, onDismiss = onDismiss) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            WorkshopSecondaryButton("Cancel", onClick = onDismiss, modifier = Modifier.weight(1f))
            WorkshopSecondaryButton(
                text = confirmText,
                isDanger = true,
                modifier = Modifier.weight(1f),
                onClick = {
                    onConfirm()
                    onDismiss()
                },
            )
        }
    }
}
