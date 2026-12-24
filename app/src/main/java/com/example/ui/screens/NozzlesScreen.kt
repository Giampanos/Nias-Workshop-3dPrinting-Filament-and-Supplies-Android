package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.InventoryShowFilter
import com.example.data.NozzleEntity
import com.example.data.NozzleGroup
import com.example.data.NozzleSort
import com.example.data.WorkshopFormat
import com.example.data.groupNozzles
import com.example.ui.WorkshopUiState
import com.example.ui.components.AccentInventoryCard
import com.example.ui.components.EmptyInventoryText
import com.example.ui.components.FilterToolbar
import com.example.ui.components.MintPrimaryButton
import com.example.ui.components.QuantityDropdownButton
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.CoralContainer
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.TextMuted

@Composable
fun NozzlesScreen(
    state: WorkshopUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (NozzleSort) -> Unit,
    onShowChange: (InventoryShowFilter) -> Unit,
    onAddClick: () -> Unit,
    onSetGroupQuantity: (NozzleGroup, Int) -> Unit,
    onEditClick: (NozzleEntity) -> Unit,
    onAddToShoppingClick: (NozzleEntity) -> Unit,
    onDeleteClick: (NozzleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = state.filteredNozzles
    val groups = remember(items) { items.groupNozzles() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Nozzle Inventory",
                subtitle = "Keep printer brands, systems, diameters, materials, and quantities in one place.",
            )
            Spacer(modifier = Modifier.height(18.dp))
            FilterToolbar(
                search = state.filters.nozzleSearch,
                onSearchChange = onSearchChange,
                sortLabel = state.filters.nozzleSort.label,
                sortOptions = NozzleSort.entries.map { it.label },
                onSortSelect = { onSortChange(NozzleSort.entries[it]) },
                showLabel = state.filters.nozzleShow.label,
                showOptions = InventoryShowFilter.entries.map { it.label },
                onShowSelect = { onShowChange(InventoryShowFilter.entries[it]) },
            )
            Spacer(modifier = Modifier.height(20.dp))
            MintPrimaryButton(
                text = "+  Add nozzle",
                onClick = onAddClick,
                modifier = Modifier.testTag("add_nozzle_button"),
            )
            Spacer(modifier = Modifier.height(26.dp))
            SectionEyebrow(title = "NOZZLES", count = groups.size)
        }

        if (groups.isEmpty()) {
            item {
                val emptyText = if (state.nozzles.isEmpty()) {
                    "No nozzle in inventory"
                } else {
                    "No nozzles match the current filter"
                }
                EmptyInventoryText(
                    text = emptyText,
                    hint = if (state.nozzles.isEmpty()) {
                        "Tap \"+ Add nozzle\" to track your hotend nozzles."
                    } else {
                        "Try switching Show to \"All items\" or clearing your search."
                    },
                )
            }
        } else {
            items(groups, key = { it.key }) { group ->
                val nozzle = group.representative
                NozzleItemCard(
                    nozzle = nozzle,
                    quantity = group.quantity,
                    defaultLowThreshold = state.settings.nozzleLowStockQty,
                    currencySymbol = state.settings.currencySymbol,
                    onQuantitySelect = { newQty -> onSetGroupQuantity(group, newQty) },
                    onEdit = { onEditClick(nozzle) },
                    onAddToShopping = { onAddToShoppingClick(nozzle) },
                    onDelete = { onDeleteClick(nozzle) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NozzleItemCard(
    nozzle: NozzleEntity,
    defaultLowThreshold: Int,
    currencySymbol: String,
    onQuantitySelect: (Int) -> Unit,
    onEdit: () -> Unit,
    onAddToShopping: () -> Unit,
    onDelete: () -> Unit,
    quantity: Int = nozzle.quantity,
) {
    val threshold = nozzle.lowStockThreshold ?: defaultLowThreshold
    val isOut = quantity <= 0
    val isLow = !isOut && quantity <= threshold
    val accentColor = when {
        isOut -> CoralDanger
        isLow -> AmberWarning
        else -> MaterialTheme.colorScheme.primary
    }

    AccentInventoryCard(accentColor = accentColor) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    shape = MaterialTheme.shapes.extraSmall,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                ) {
                    Text(
                        text = WorkshopFormat.mm(nozzle.diameterMm),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${nozzle.printerBrand} ${nozzle.system}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (isOut) {
                            StatusPill("OUT", CoralDanger, CoralContainer)
                        } else if (isLow) {
                            StatusPill("LOW", AmberWarning, AmberContainer)
                        }
                    }
                    Text(
                        text = nozzle.material,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                if (nozzle.unitPrice > 0.0) {
                    Text(
                        text = "${WorkshopFormat.money(nozzle.unitPrice, currencySymbol)} each",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (nozzle.location.isNotBlank()) {
                    Text(
                        text = "Loc: ${nozzle.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (nozzle.notes.isNotBlank()) {
                    Text(
                        text = nozzle.notes,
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
                QuantityDropdownButton(
                    quantity = quantity,
                    onQuantitySelect = onQuantitySelect,
                    zeroLabel = "0 (Out of stock)",
                    zeroIsDanger = false,
                    testTag = "nozzle_qty_dropdown_${nozzle.id}",
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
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
