package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HistoryEventType
import com.example.data.WorkshopFormat
import com.example.ui.WorkshopUiState
import com.example.ui.components.EmptyInventoryText
import com.example.ui.components.ScreenHeaderBlock
import com.example.ui.components.SectionEyebrow
import com.example.ui.components.WorkshopCardContainer
import com.example.ui.components.WorkshopSecondaryButton
import com.example.ui.theme.AmberWarning
import com.example.ui.theme.MintContainer
import com.example.ui.theme.TextMuted

@Composable
fun HistoryScreen(
    state: WorkshopUiState,
    onExportHistoryCsv: () -> Unit,
    onPrintHistory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val currency = state.settings.currencySymbol
    val monthlyUsage = state.monthlyUsage
    val maxMonthUsage = monthlyUsage.maxOfOrNull { it.gramsUsed }?.takeIf { it > 0.0 } ?: 1.0
    val brandUsage = state.usageByBrandLast90Days
    val maxBrandUsage = brandUsage.maxOfOrNull { it.gramsUsed }?.takeIf { it > 0.0 } ?: 1.0

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            ScreenHeaderBlock(
                title = "Usage history",
                subtitle = "Lifetime filament used, spend, monthly usage, and the latest 500 recorded events.",
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                WorkshopSecondaryButton(
                    text = "Export history CSV",
                    onClick = onExportHistoryCsv,
                    modifier = Modifier.testTag("export_history_csv_button"),
                )
                Text(
                    text = "Exports the latest 500 recorded events to a CSV file you choose.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                WorkshopSecondaryButton(
                    text = "Print history",
                    onClick = onPrintHistory,
                    modifier = Modifier.testTag("print_history_button"),
                )
                Text(
                    text = "Stored locally with the inventory; keeps the latest 500 events.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
            SectionEyebrow("HISTORY INSIGHTS")
            Spacer(modifier = Modifier.height(10.dp))

            // FILAMENT Insight Card (exact replica of Screenshot 5)
            WorkshopCardContainer(
                accentLeft = true,
                modifier = Modifier.height(IntrinsicSize.Min),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "FILAMENT",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(86.dp),
                    )
                    Column {
                        Text(
                            text = "${WorkshopFormat.grams(state.totalGramsUsedLifetime)} used in total",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${state.currentMonthKey}: ${WorkshopFormat.grams(state.currentMonthGramsUsed)} across ${state.currentMonthUseEvents} use events",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // SPEND Insight Card (exact replica of Screenshot 5)
            WorkshopCardContainer(
                accentLeft = true,
                modifier = Modifier.height(IntrinsicSize.Min),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "SPEND",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.width(86.dp),
                    )
                    Column {
                        Text(
                            text = "${WorkshopFormat.money(state.totalRecordedSpend, currency)} recorded purchase spend",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${state.purchaseEventCount} purchase events in history",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))
            SectionEyebrow("FILAMENT USED PER MONTH")
            Spacer(modifier = Modifier.height(6.dp))
            if (monthlyUsage.isEmpty()) {
                EmptyInventoryText("No filament usage events recorded yet")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    monthlyUsage.forEach { m ->
                        WorkshopCardContainer {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(m.monthKey, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        "${WorkshopFormat.grams(m.gramsUsed)} (${m.eventCount} uses)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (m.gramsUsed / maxMonthUsage).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(MaterialTheme.shapes.extraSmall),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionEyebrow("SPEND HISTORY")
            Spacer(modifier = Modifier.height(6.dp))
            if (state.monthlySpend.isEmpty()) {
                EmptyInventoryText("No purchase events recorded yet")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.monthlySpend.forEach { s ->
                        WorkshopCardContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(s.monthKey, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(
                                    "${WorkshopFormat.money(s.totalSpend, currency)} (${s.eventCount} purchases)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionEyebrow("USAGE BY BRAND (LAST 90 DAYS)")
            Spacer(modifier = Modifier.height(6.dp))
            if (brandUsage.isEmpty()) {
                EmptyInventoryText("No filament usage recorded in the last 90 days")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    brandUsage.forEach { b ->
                        WorkshopCardContainer {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(b.brand, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                    Text(
                                        WorkshopFormat.grams(b.gramsUsed),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                LinearProgressIndicator(
                                    progress = { (b.gramsUsed / maxBrandUsage).toFloat().coerceIn(0f, 1f) },
                                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(MaterialTheme.shapes.extraSmall),
                                    color = MaterialTheme.colorScheme.secondary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionEyebrow("PROJECTED RUN-OUT")
            Spacer(modifier = Modifier.height(6.dp))
            if (state.runOutForecasts.isEmpty()) {
                EmptyInventoryText("No low-stock spool has enough recent usage to forecast a run-out date")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.runOutForecasts.forEach { fc ->
                        WorkshopCardContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${fc.filament.brand} ${fc.filament.material} (${fc.filament.colorName})",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        "${WorkshopFormat.grams(fc.filament.remainingWeightG)} left • ~${String.format("%.1f", fc.avgGramsPerDay)} g/day",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Text(
                                    text = fc.projectedDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = AmberWarning,
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
            SectionEyebrow("RECENTLY FINISHED SPOOLS")
            Spacer(modifier = Modifier.height(6.dp))
            if (state.finishedSpools.isEmpty()) {
                EmptyInventoryText("No finished spools recorded yet")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    state.finishedSpools.take(10).forEach { e ->
                        WorkshopCardContainer {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Text(e.itemLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                                Text(WorkshopFormat.dateShort(e.timestampMillis), style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            }
                        }
                    }
                }
            }
        }

        if (state.historyEvents.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(10.dp))
                SectionEyebrow("RECENT EVENTS", count = state.historyEvents.size)
            }
            items(state.historyEvents.take(50), key = { it.id }) { event ->
                WorkshopCardContainer {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                StatusPill(event.eventType, MaterialTheme.colorScheme.primary, MintContainer)
                                Text(
                                    text = WorkshopFormat.dateTimeShort(event.timestampMillis),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted,
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(event.itemLabel, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
                            if (event.note.isNotBlank()) {
                                Text(event.note, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            if (event.mlDelta != 0.0) {
                                Text(
                                    text = (if (event.mlDelta > 0) "+" else "") + WorkshopFormat.ml(event.mlDelta),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (event.eventType == HistoryEventType.RESIN) AmberWarning else MaterialTheme.colorScheme.primary,
                                )
                            } else if (event.gramsDelta != 0.0) {
                                Text(
                                    text = (if (event.gramsDelta > 0) "+" else "") + WorkshopFormat.grams(event.gramsDelta),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (event.eventType == HistoryEventType.USE) AmberWarning else MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (event.spendAmount > 0.0) {
                                Text(
                                    text = WorkshopFormat.money(event.spendAmount, currency),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
