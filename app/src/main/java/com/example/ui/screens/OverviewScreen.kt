package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.FilamentEntity
import com.example.data.FilamentGroup
import com.example.data.FilamentSort
import com.example.data.InventoryShowFilter
import com.example.data.NozzleEntity
import com.example.data.NozzleGroup
import com.example.data.ResinEntity
import com.example.data.ResinGroup
import com.example.data.groupFilaments
import com.example.data.groupNozzles
import com.example.data.groupResins
import com.example.ui.WorkshopUiState
import com.example.ui.components.EmptyInventoryText
import com.example.ui.components.FilterToolbar
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow

@Composable
fun OverviewScreen(
    state: WorkshopUiState,
    onSearchChange: (String) -> Unit,
    onSortChange: (FilamentSort) -> Unit,
    onShowChange: (InventoryShowFilter) -> Unit,
    onLogFilamentUsage: (FilamentEntity) -> Unit,
    onEditFilament: (FilamentEntity) -> Unit,
    onAddFilamentToShopping: (FilamentEntity) -> Unit,
    onDeleteFilament: (FilamentEntity) -> Unit,
    onSetFilamentGroupQuantity: (FilamentGroup, Int) -> Unit,
    onLogResinUsage: (ResinEntity) -> Unit,
    onEditResin: (ResinEntity) -> Unit,
    onAddResinToShopping: (ResinEntity) -> Unit,
    onDeleteResin: (ResinEntity) -> Unit,
    onSetResinGroupQuantity: (ResinGroup, Int) -> Unit,
    onSetNozzleGroupQuantity: (NozzleGroup, Int) -> Unit,
    onEditNozzle: (NozzleEntity) -> Unit,
    onAddNozzleToShopping: (NozzleEntity) -> Unit,
    onDeleteNozzle: (NozzleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filaments = state.filteredOverviewFilaments
    val filamentGroups = remember(filaments) { filaments.groupFilaments() }
    val resins = state.filteredOverviewResins
    val resinGroups = remember(resins) { resins.groupResins() }
    val nozzles = state.filteredOverviewNozzles
    val nozzleGroups = remember(nozzles) { nozzles.groupNozzles() }
    val forecastMap = state.runOutForecasts.associateBy { it.filament.id }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Inventory Overview",
                subtitle = "Every spool, resin bottle, and nozzle at a glance.",
            )
            Spacer(modifier = Modifier.height(18.dp))
            FilterToolbar(
                search = state.filters.overviewSearch,
                onSearchChange = onSearchChange,
                sortLabel = state.filters.overviewSort.label,
                sortOptions = FilamentSort.entries.map { it.label },
                onSortSelect = { onSortChange(FilamentSort.entries[it]) },
                showLabel = state.filters.overviewShow.label,
                showOptions = InventoryShowFilter.entries.map { it.label },
                onShowSelect = { onShowChange(InventoryShowFilter.entries[it]) },
            )
            Spacer(modifier = Modifier.height(24.dp))
            SectionEyebrow(title = "FILAMENT", count = filamentGroups.size)
        }

        if (filamentGroups.isEmpty()) {
            item { EmptyInventoryText("No filament in inventory") }
        } else {
            items(filamentGroups, key = { "ov_fg_${it.key}" }) { group ->
                val filament = group.representative
                val groupForecast = group.items.mapNotNull { forecastMap[it.id] }.minByOrNull { it.daysRemaining }
                FilamentItemCard(
                    filament = filament,
                    quantity = group.quantity,
                    defaultLowThresholdG = state.settings.filamentLowStockG,
                    currencySymbol = state.settings.currencySymbol,
                    forecast = groupForecast,
                    onQuantitySelect = { newQty -> onSetFilamentGroupQuantity(group, newQty) },
                    onLogUsage = { onLogFilamentUsage(filament) },
                    onEdit = { onEditFilament(filament) },
                    onAddToShopping = { onAddFilamentToShopping(filament) },
                    onDelete = { onDeleteFilament(filament) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            SectionEyebrow(title = "RESIN", count = resinGroups.size)
        }

        if (resinGroups.isEmpty()) {
            item { EmptyInventoryText("No resin in inventory") }
        } else {
            items(resinGroups, key = { "ov_rg_${it.key}" }) { group ->
                val resin = group.representative
                ResinItemCard(
                    resin = resin,
                    quantity = group.quantity,
                    defaultLowThresholdMl = state.settings.resinLowStockMl,
                    currencySymbol = state.settings.currencySymbol,
                    onQuantitySelect = { newQty -> onSetResinGroupQuantity(group, newQty) },
                    onLogUsage = { onLogResinUsage(resin) },
                    onEdit = { onEditResin(resin) },
                    onAddToShopping = { onAddResinToShopping(resin) },
                    onDelete = { onDeleteResin(resin) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            SectionEyebrow(title = "NOZZLES", count = nozzleGroups.size)
        }

        if (nozzleGroups.isEmpty()) {
            item { EmptyInventoryText("No nozzle in inventory") }
        } else {
            items(nozzleGroups, key = { "ov_ng_${it.key}" }) { group ->
                val nozzle = group.representative
                NozzleItemCard(
                    nozzle = nozzle,
                    quantity = group.quantity,
                    defaultLowThreshold = state.settings.nozzleLowStockQty,
                    currencySymbol = state.settings.currencySymbol,
                    onQuantitySelect = { newQty -> onSetNozzleGroupQuantity(group, newQty) },
                    onEdit = { onEditNozzle(nozzle) },
                    onAddToShopping = { onAddNozzleToShopping(nozzle) },
                    onDelete = { onDeleteNozzle(nozzle) },
                )
            }
        }
    }
}
