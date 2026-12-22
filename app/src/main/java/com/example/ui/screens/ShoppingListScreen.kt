package com.example.ui.screens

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
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ShoppingItemEntity
import com.example.data.ShoppingSort
import com.example.data.WorkshopFormat
import com.example.ui.WorkshopUiState
import com.example.ui.components.EmptyInventoryText
import com.example.ui.components.FilterToolbar
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.WorkshopCardContainer
import com.example.ui.components.WorkshopSecondaryButton
import com.example.ui.theme.MintContainer
import com.example.ui.theme.TextMuted

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShoppingListScreen(
    state: WorkshopUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (ShoppingSort) -> Unit,
    onAddItem: () -> Unit,
    onClearAll: () -> Unit,
    onMarkBought: (ShoppingItemEntity) -> Unit,
    onEditItem: (ShoppingItemEntity) -> Unit,
    onDeleteItem: (ShoppingItemEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val items = state.filteredShoppingItems
    val estimatedTotal = state.shoppingItems
        .filterNot { it.purchased }
        .sumOf { it.estimatedUnitPrice * it.quantity }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Shopping list",
                subtitle = "Plan purchases, estimate costs, and mark items as bought when they arrive.",
            )
            Spacer(modifier = Modifier.height(18.dp))
            FilterToolbar(
                search = state.filters.shoppingSearch,
                onSearchChange = onSearchChange,
                sortLabel = state.filters.shoppingSort.label,
                sortOptions = ShoppingSort.entries.map { it.label },
                onSortSelect = { onSortChange(ShoppingSort.entries[it]) },
            )
            Spacer(modifier = Modifier.height(18.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                WorkshopSecondaryButton(
                    text = "+  Add shopping item",
                    onClick = onAddItem,
                    modifier = Modifier.testTag("add_shopping_item_button"),
                )
                WorkshopSecondaryButton(
                    text = "Clear all",
                    onClick = onClearAll,
                    isDanger = true,
                    modifier = Modifier.testTag("clear_shopping_button"),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionEyebrow(
                title = "SHOPPING LIST",
                count = items.size,
                trailing = if (estimatedTotal > 0.0) {
                    {
                        Text(
                            text = "EST. ${WorkshopFormat.money(estimatedTotal, state.settings.currencySymbol)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                } else {
                    null
                },
            )
        }

        if (items.isEmpty()) {
            item {
                EmptyInventoryText(
                    text = "Your shopping list is empty",
                    hint = "Add items manually or use \"Add low-stock to list\" from Overview.",
                )
            }
        } else {
            items(items, key = { it.id }) { item ->
                WorkshopCardContainer {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    StatusPill(
                                        text = item.itemType,
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        bgColor = MintContainer,
                                    )
                                    if (item.purchased) {
                                        StatusPill(
                                            text = "BOUGHT",
                                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            bgColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${item.brand} ${item.name}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        textDecoration = if (item.purchased) TextDecoration.LineThrough else TextDecoration.None,
                                    ),
                                    color = if (item.purchased) TextMuted else MaterialTheme.colorScheme.onSurface,
                                )
                                val specLine = buildString {
                                    if (item.spec.isNotBlank()) append(item.spec)
                                    if (item.spec.isNotBlank()) append(" • ")
                                    append("Qty: ${item.quantity}")
                                }
                                Text(
                                    text = specLine,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                if (item.notes.isNotBlank()) {
                                    Text(
                                        text = item.notes,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted,
                                    )
                                }
                            }
                            if (item.estimatedUnitPrice > 0.0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = WorkshopFormat.money(item.estimatedUnitPrice * item.quantity, state.settings.currencySymbol),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (!item.purchased) {
                                IconButton(onClick = { onMarkBought(item) }) {
                                    Icon(
                                        imageVector = Icons.Outlined.CheckCircle,
                                        contentDescription = stringResource(R.string.cd_mark_bought),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            IconButton(onClick = { onEditItem(item) }) {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = stringResource(R.string.cd_edit),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                            IconButton(onClick = { onDeleteItem(item) }) {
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
    }
}
