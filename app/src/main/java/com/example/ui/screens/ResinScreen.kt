package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.example.data.InventoryShowFilter
import com.example.data.ResinEntity
import com.example.data.ResinGroup
import com.example.data.ResinSort
import com.example.data.WorkshopFormat
import com.example.data.groupResins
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
fun ResinScreen(
    state: WorkshopUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (ResinSort) -> Unit,
    onShowChange: (InventoryShowFilter) -> Unit,
    onAddClick: () -> Unit,
    onEditClick: (ResinEntity) -> Unit,
    onLogUsageClick: (ResinEntity) -> Unit,
    onAddToShoppingClick: (ResinEntity) -> Unit,
    onDeleteClick: (ResinEntity) -> Unit,
    onSetGroupQuantity: (ResinGroup, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = state.filteredResins
    val groups = remember(items) { items.groupResins() }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Resin Inventory",
                subtitle = "Track SLA/MSLA bottles, remaining mL, wavelengths, and low-stock alerts.",
            )
            Spacer(modifier = Modifier.height(18.dp))
            FilterToolbar(
                search = state.filters.resinSearch,
                onSearchChange = onSearchChange,
                sortLabel = state.filters.resinSort.label,
                sortOptions = ResinSort.entries.map { it.label },
                onSortSelect = { onSortChange(ResinSort.entries[it]) },
                showLabel = state.filters.resinShow.label,
                showOptions = InventoryShowFilter.entries.map { it.label },
                onShowSelect = { onShowChange(InventoryShowFilter.entries[it]) },
            )
            Spacer(modifier = Modifier.height(20.dp))
            MintPrimaryButton(
                text = "+  Add resin",
                onClick = onAddClick,
                modifier = Modifier.testTag("add_resin_button"),
            )
            Spacer(modifier = Modifier.height(26.dp))
            SectionEyebrow(title = "RESIN", count = groups.size)
        }

        if (groups.isEmpty()) {
            item {
                val emptyText = if (state.resins.isEmpty()) {
                    "No resin in inventory"
                } else {
                    "No resin bottles match the current filter"
                }
                EmptyInventoryText(
                    text = emptyText,
                    hint = if (state.resins.isEmpty()) {
                        "Tap \"+ Add resin\" to add your first SLA bottle."
                    } else {
                        "Try switching Show to \"All items\" or clearing your search."
                    },
                )
            }
        } else {
            items(groups, key = { it.key }) { group ->
                val resin = group.representative
                ResinItemCard(
                    resin = resin,
                    quantity = group.quantity,
                    defaultLowThresholdMl = state.settings.resinLowStockMl,
                    currencySymbol = state.settings.currencySymbol,
                    onQuantitySelect = { newQty -> onSetGroupQuantity(group, newQty) },
                    onLogUsage = { onLogUsageClick(resin) },
                    onEdit = { onEditClick(resin) },
                    onAddToShopping = { onAddToShoppingClick(resin) },
                    onDelete = { onDeleteClick(resin) },
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ResinItemCard(
    resin: ResinEntity,
    defaultLowThresholdMl: Double,
    currencySymbol: String,
    onLogUsage: () -> Unit,
    onEdit: () -> Unit,
    onAddToShopping: () -> Unit,
    onDelete: () -> Unit,
    quantity: Int = 1,
    onQuantitySelect: ((Int) -> Unit)? = null,
) {
    val threshold = resin.lowStockThresholdMl ?: defaultLowThresholdMl
    val ratio = if (resin.totalVolumeMl > 0.0) {
        (resin.remainingVolumeMl / resin.totalVolumeMl).toFloat().coerceIn(0f, 1f)
    } else {
        0f
    }
    val isEmpty = resin.remainingVolumeMl <= 0.0
    val isLow = !isEmpty && resin.remainingVolumeMl <= threshold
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
                        .background(parseHexColor(resin.colorHex))
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "${resin.brand} ${resin.resinType}",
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
                        text = "${resin.colorName} • ${resin.wavelengthNm} nm",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = WorkshopFormat.ml(resin.remainingVolumeMl),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = barColor,
                    )
                    Text(
                        text = if (quantity > 1) {
                            "of ${WorkshopFormat.ml(resin.totalVolumeMl)} ea"
                        } else {
                            "of ${WorkshopFormat.ml(resin.totalVolumeMl)}"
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
                        text = "${WorkshopFormat.ml(resin.remainingVolumeMl * quantity)} total",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (resin.price > 0.0) {
                    Text(
                        text = WorkshopFormat.money(resin.price, currencySymbol),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (resin.location.isNotBlank()) {
                    Text(
                        text = "Loc: ${resin.location}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (resin.purchaseDate.isNotBlank()) {
                    Text(
                        text = "Bought: ${resin.purchaseDate}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (resin.notes.isNotBlank()) {
                    Text(
                        text = resin.notes,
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
                        testTag = "resin_qty_dropdown_${resin.id}",
                    )
                } else {
                    Spacer(modifier = Modifier.width(1.dp))
                }
                Row(
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    IconButton(
                        onClick = onLogUsage,
                        modifier = Modifier.testTag("resin_log_usage_${resin.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WaterDrop,
                            contentDescription = stringResource(R.string.cd_log_resin_usage),
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onAddToShopping,
                        modifier = Modifier.testTag("resin_add_shopping_${resin.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddShoppingCart,
                            contentDescription = stringResource(R.string.cd_add_to_shopping),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.testTag("resin_edit_${resin.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.testTag("resin_delete_${resin.id}"),
                    ) {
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
