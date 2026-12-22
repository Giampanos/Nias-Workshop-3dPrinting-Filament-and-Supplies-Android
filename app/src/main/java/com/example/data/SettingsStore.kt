package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.workshopDataStore by preferencesDataStore(name = "nias_workshop_settings")

class SettingsStore(private val context: Context) {

    private object Keys {
        val filamentLowStockG = doublePreferencesKey("filament_low_stock_g")
        val resinLowStockMl = doublePreferencesKey("resin_low_stock_ml")
        val nozzleLowStockQty = intPreferencesKey("nozzle_low_stock_qty")
        val defaultSpoolWeightG = doublePreferencesKey("default_spool_weight_g")
        val defaultBottleVolumeMl = doublePreferencesKey("default_bottle_volume_ml")
        val currencySymbol = stringPreferencesKey("currency_symbol")
        val checkUpdatesOnStart = booleanPreferencesKey("check_updates_on_start")
        val autoSyncToFile = booleanPreferencesKey("auto_sync_to_file")
        val syncFileUri = stringPreferencesKey("sync_file_uri")
        val syncFileName = stringPreferencesKey("sync_file_name")
        val lastSyncedAtMillis = longPreferencesKey("last_synced_at_millis")
    }

    val settingsFlow: Flow<AppSettings> = context.workshopDataStore.data.map { prefs ->
        AppSettings(
            filamentLowStockG = prefs[Keys.filamentLowStockG] ?: 200.0,
            resinLowStockMl = prefs[Keys.resinLowStockMl] ?: 200.0,
            nozzleLowStockQty = prefs[Keys.nozzleLowStockQty] ?: 2,
            defaultSpoolWeightG = prefs[Keys.defaultSpoolWeightG] ?: 1000.0,
            defaultBottleVolumeMl = prefs[Keys.defaultBottleVolumeMl] ?: 1000.0,
            currencySymbol = prefs[Keys.currencySymbol] ?: "",
            checkUpdatesOnStart = prefs[Keys.checkUpdatesOnStart] ?: true,
            autoSyncToFile = prefs[Keys.autoSyncToFile] ?: false,
            syncFileUri = prefs[Keys.syncFileUri] ?: "",
            syncFileName = prefs[Keys.syncFileName] ?: "",
            lastSyncedAtMillis = prefs[Keys.lastSyncedAtMillis] ?: 0L,
        )
    }

    suspend fun getSettings(): AppSettings = settingsFlow.first()

    suspend fun updateSettings(settings: AppSettings) {
        context.workshopDataStore.edit { prefs ->
            prefs[Keys.filamentLowStockG] = settings.filamentLowStockG
            prefs[Keys.resinLowStockMl] = settings.resinLowStockMl
            prefs[Keys.nozzleLowStockQty] = settings.nozzleLowStockQty
            prefs[Keys.defaultSpoolWeightG] = settings.defaultSpoolWeightG
            prefs[Keys.defaultBottleVolumeMl] = settings.defaultBottleVolumeMl
            prefs[Keys.currencySymbol] = settings.currencySymbol
            prefs[Keys.checkUpdatesOnStart] = settings.checkUpdatesOnStart
            prefs[Keys.autoSyncToFile] = settings.autoSyncToFile
            prefs[Keys.syncFileUri] = settings.syncFileUri
            prefs[Keys.syncFileName] = settings.syncFileName
            prefs[Keys.lastSyncedAtMillis] = settings.lastSyncedAtMillis
        }
    }

    suspend fun setCheckUpdatesOnStart(enabled: Boolean) {
        context.workshopDataStore.edit { prefs ->
            prefs[Keys.checkUpdatesOnStart] = enabled
        }
    }

    suspend fun setSyncFile(uri: String, displayName: String, autoSync: Boolean) {
        context.workshopDataStore.edit { prefs ->
            prefs[Keys.syncFileUri] = uri
            prefs[Keys.syncFileName] = displayName
            prefs[Keys.autoSyncToFile] = autoSync
        }
    }

    suspend fun setLastSynced(timestampMillis: Long) {
        context.workshopDataStore.edit { prefs ->
            prefs[Keys.lastSyncedAtMillis] = timestampMillis
        }
    }
}
