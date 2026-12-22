package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.FilamentEntity
import com.example.data.FilamentSort
import com.example.data.InventoryShowFilter
import com.example.data.NozzleEntity
import com.example.data.ResinEntity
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
    onLogResinUsage: (ResinEntity) -> Unit,
    onEditResin: (ResinEntity) -> Unit,
    onAddResinToShopping: (ResinEntity) -> Unit,
    onDeleteResin: (ResinEntity) -> Unit,
    onStepNozzleQty: (NozzleEntity, Int) -> Unit,
    onEditNozzle: (NozzleEntity) -> Unit,
    onAddNozzleToShopping: (NozzleEntity) -> Unit,
    onDeleteNozzle: (NozzleEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val filaments = state.filteredOverviewFilaments
    val resins = state.filteredOverviewResins
    val nozzles = state.filteredOverviewNozzles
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
            SectionEyebrow(title = "FILAMENT", count = filaments.size)
        }

        if (filaments.isEmpty()) {
            item { EmptyInventoryText("No filament in inventory") }
        } else {
            items(filaments, key = { "ov_f_${it.id}" }) { filament ->
                FilamentItemCard(
                    filament = filament,
                    defaultLowThresholdG = state.settings.filamentLowStockG,
                    currencySymbol = state.settings.currencySymbol,
                    forecast = forecastMap[filament.id],
                    onLogUsage = { onLogFilamentUsage(filament) },
                    onEdit = { onEditFilament(filament) },
                    onAddToShopping = { onAddFilamentToShopping(filament) },
                    onDelete = { onDeleteFilament(filament) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            SectionEyebrow(title = "RESIN", count = resins.size)
        }

        if (resins.isEmpty()) {
            item { EmptyInventoryText("No resin in inventory") }
        } else {
            items(resins, key = { "ov_r_${it.id}" }) { resin ->
                ResinItemCard(
                    resin = resin,
                    defaultLowThresholdMl = state.settings.resinLowStockMl,
                    currencySymbol = state.settings.currencySymbol,
                    onLogUsage = { onLogResinUsage(resin) },
                    onEdit = { onEditResin(resin) },
                    onAddToShopping = { onAddResinToShopping(resin) },
                    onDelete = { onDeleteResin(resin) },
                )
            }
        }

        item {
            Spacer(modifier = Modifier.height(10.dp))
            SectionEyebrow(title = "NOZZLES", count = nozzles.size)
        }

        if (nozzles.isEmpty()) {
            item { EmptyInventoryText("No nozzle in inventory") }
        } else {
            items(nozzles, key = { "ov_n_${it.id}" }) { nozzle ->
                NozzleItemCard(
                    nozzle = nozzle,
                    defaultLowThreshold = state.settings.nozzleLowStockQty,
                    currencySymbol = state.settings.currencySymbol,
                    onDecrement = { onStepNozzleQty(nozzle, -1) },
                    onIncrement = { onStepNozzleQty(nozzle, +1) },
                    onEdit = { onEditNozzle(nozzle) },
                    onAddToShopping = { onAddNozzleToShopping(nozzle) },
                    onDelete = { onDeleteNozzle(nozzle) },
                )
            }
        }
    }
}
