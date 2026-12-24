package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Scale
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.FilamentEntity
import com.example.data.FilamentGroup
import com.example.data.FilamentSort
import com.example.data.InventoryShowFilter
import com.example.data.RunOutForecast
import com.example.data.WorkshopFormat
import com.example.data.groupFilaments
import com.example.ui.WorkshopUiState
import com.example.ui.components.AccentInventoryCard
import com.example.ui.components.EmptyInventoryText
import com.example.ui.components.FilterToolbar
import com.example.ui.components.MintPrimaryButton
import com.example.ui.components.QuantityDropdownButton
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.parseHexColor
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.TextMuted

@Composable
fun FilamentScreen(
    state: WorkshopUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (FilamentSort) -> Unit,
    onShowChange: (InventoryShowFilter) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (FilamentEntity) -> Unit,
    onLogUsageClick: (FilamentEntity) -> Unit,
    onAddToShoppingClick: (FilamentEntity) -> Unit,
    onDeleteClick: (FilamentEntity) -> Unit,
    onSetGroupQuantity: (FilamentGroup, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = state.filteredFilaments
    val groups = remember(items) { items.groupFilaments() }
    val forecastMap = state.runOutForecasts.associateBy { it.filament.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Filament Inventory",
                subtitle = "Track spools, remaining grams, low-stock levels, and projected run-out dates.",
            )
            Spacer(modifier = Modifier.height(18.dp))
            FilterToolbar(
                search = state.filters.filamentSearch,
                onSearchChange = onSearchChange,
                sortLabel = state.filters.filamentSort.label,
                sortOptions = FilamentSort.entries.map { it.label },
                onSortSelect = { onSortChange(FilamentSort.entries[it]) },
                showLabel = state.filters.filamentShow.label,
                showOptions = InventoryShowFilter.entries.map { it.label },
                onShowSelect = { onShowChange(InventoryShowFilter.entries[it]) },
            )
            Spacer(modifier = Modifier.height(20.dp))
            MintPrimaryButton(
                text = "+  Add filament",
                onClick = onAddClick,
                modifier = Modifier.testTag("add_filament_button"),
            )
            Spacer(modifier = Modifier.height(26.dp))
            SectionEyebrow(title = "FILAMENT", count = groups.size)
        }

        if (groups.isEmpty()) {
            item {
                val emptyText = if (state.filaments.isEmpty()) {
                    "No filament in inventory"
                } else {
                    "No filament spools match the current filter"
                }
                EmptyInventoryText(
                    text = emptyText,
                    hint = if (state.filaments.isEmpty()) {
                        "Tap \"+ Add filament\" to add your first spool."
                    } else {
                        "Try switching Show to \"All items\" or clearing your search."
                    },
                )
            }
        } else {
            items(groups, key = { it.key }) { group ->
                val filament = group.representative
                val groupForecast = group.items.mapNotNull { forecastMap[it.id] }.minByOrNull { it.daysRemaining }
                FilamentItemCard(
                    filament = filament,
                    quantity = group.quantity,
                    defaultLowThresholdG = state.settings.filamentLowStockG,
                    currencySymbol = state.settings.currencySymbol,
                    forecast = groupForecast,
                    onQuantitySelect = { newQty -> onSetGroupQuantity(group, newQty) },
                    onLogUsage = { onLogUsageClick(filament) },
                    onEdit = { onEditClick(filament) },
                    onAddToShopping = { onAddToShoppingClick(filament) },
                    onDelete = { onDeleteClick(filament) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FilamentItemCard(
    filament: FilamentEntity,
    defaultLowThresholdG: Double,
    currencySymbol: String,
    forecast: RunOutForecast?,
    onLogUsage: () -> Unit,
    onEdit: () -> Unit,
    onAddToShopping: () -> Unit,
    onDelete: () -> Unit,
    quantity: Int = 1,
    onQuantitySelect: ((Int) -> Unit)? = null,
) {
    val threshold = filament.lowStockThresholdG ?: defaultLowThresholdG
    val ratio = if (filament.totalWeightG > 0.0) {
        (filament.remainingWeightG / filament.totalWeightG).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val isEmpty = filament.remainingWeightG <= 0.0
    val isLow = !isEmpty && filament.remainingWeightG <= threshold
    val barColor = when {
        isEmpty -> CoralDanger
        isLow -> AmberWarning
        else -> MaterialTheme.colorScheme.primary
    }

    AccentInventoryCard(accentColor = barColor) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(filament.colorHex))
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${filament.brand} ${filament.material}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (isEmpty) {
                            StatusPill("EMPTY", CoralDanger, CoralContainer)
                        } else if (isLow) {
                            StatusPill("LOW", AmberWarning, AmberContainer)
                        }
                    }
                    Text(
                        text = "${filament.colorName} • ${WorkshopFormat.mm(filament.diameterMm)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = WorkshopFormat.grams(filament.remainingWeightG),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = barColor,
                    )
                    Text(
                        text = if (quantity > 1) {
                            "of ${WorkshopFormat.grams(filament.totalWeightG)} ea"
                        } else {
                            "of ${WorkshopFormat.grams(filament.totalWeightG)}"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { ratio },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(MaterialTheme.shapes.extraSmall),
                color = barColor,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            )

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (quantity > 1) {
                    Text(
                        text = "${WorkshopFormat.grams(filament.remainingWeightG * quantity)} total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (filament.price > 0.0) {
                    Text(
                        text = WorkshopFormat.money(filament.price, currencySymbol),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (filament.location.isNotBlank()) {
                    Text(
                        text = "Loc: ${filament.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (forecast != null) {
                    Text(
                        text = "Run-out: ~${forecast.projectedDate} (${forecast.daysRemaining.toInt()}d)",
                        style = MaterialTheme.typography.labelSmall,
                        color = AmberWarning,
                    )
                }
                if (filament.notes.isNotBlank()) {
                    Text(
                        text = filament.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (onQuantitySelect != null) {
                    QuantityDropdownButton(
                        quantity = quantity,
                        onQuantitySelect = onQuantitySelect,
                        zeroLabel = "0 (Remove all)",
                        zeroIsDanger = true,
                        testTag = "filament_qty_dropdown_button",
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(onClick = onLogUsage) {
                        Icon(
                            imageVector = Icons.Outlined.Scale,
                            contentDescription = stringResource(R.string.cd_log_usage),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onAddToShopping) {
                        Icon(
                            imageVector = Icons.Outlined.AddShoppingCart,
                            contentDescription = stringResource(R.string.cd_add_to_shopping),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.cd_delete),
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    contentColor: androidx.compose.ui.graphics.Color,
    bgColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        color = bgColor,
        shape = MaterialTheme.shapes.extraSmall,
        border = BorderStroke(1.dp, contentColor.copy(alpha = 0.5f)),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = contentColor,
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}
