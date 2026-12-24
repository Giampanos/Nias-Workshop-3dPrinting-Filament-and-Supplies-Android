<p align="center">
  <img src="screenshots/brand-mark.png" alt="Nias Workshop logo" width="220" />
</p>

# Nias Workshop – 3D Printing Filament & Supplies (Android)

[![Android APK](https://img.shields.io/badge/Android-APK-2ea44f?style=for-the-badge&logo=android&logoColor=white)](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/download/latest/Filament-and-Supplies.apk)
[![Windows EXE](https://img.shields.io/badge/Windows-EXE-2ea44f?style=for-the-badge&logo=windows11&logoColor=white)](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies/releases/latest/download/Nias.Workshop.3dPrinting.Filament.and.Supplies.exe)
[![Latest release](https://img.shields.io/badge/release-v1.0.4-blue?style=for-the-badge)](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/latest)
[![Build](https://img.shields.io/badge/build-passing-brightgreen?style=for-the-badge&logo=githubactions&logoColor=white)](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/actions)
[![Donate with PayPal](https://img.shields.io/badge/Donate-PayPal-0070ba?style=for-the-badge&logo=paypal&logoColor=white)](https://paypal.me/NiasWorkshop?locale.x=en_US&country.x=GR)

An offline-first Android companion app for tracking **3D-printing filament spools, SLA/MSLA resin bottles, spare nozzles, shopping lists, and usage history**—built with **Kotlin, Jetpack Compose, Material 3, and Room**.

Version **1.0.4**. No developer backend servers, no ads, no tracking, and optional **direct two-way Google Drive sync** with the [companion Windows `.NET` desktop app](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies)—with zero extra helper apps needed on Android.

![Nias Workshop hero banner featuring a matte black filament spool, translucent resin bottle, and brass hotend nozzle with mint emerald accents](screenshots/hero-banner.jpg)

---

## Visual Overview

![Obsidian-dark inventory cards with mint and amber left accent bars, progress bars, color swatches, and compact quantity dropdown selectors](screenshots/inventory-preview.jpg)
*Obsidian-dark & mint-emerald Material 3 design matched to the Windows desktop app: grouped inventory cards with left status accent bars (`mint` in stock, `amber` low stock, `coral` empty/out) and inline **Qty [ N ▾ ]** dropdown selectors across **Filament**, **Resin**, and **Nozzles**.*

![Two-way Google Drive sync diagram linking Android smartphone and Windows desktop via Google Drive](screenshots/sync-diagram.jpg)
*Two-way cloud sync via your **own** Google Drive (`My Drive/Nias Workshop/NiasWorkshop-sync.json`) in the exact Windows `NiasWorkshopInventoryBackup` JSON format—no extra sync apps needed on Android.*

---

## Highlights

- **Grouped Inventory Cards & Inline Quantity Dropdowns**
  - Identical **Filament** spools (same brand, material, color, diameter, spool size, and remaining grams) and identical **Resin** bottles (same brand, type, color, wavelength, volume, and remaining mL) automatically group into a single card. Items with different remaining grams/mL stay in separate cards so partial spools remain individually tracked.
  - Identical **Nozzles** (same printer brand, system, diameter, and material) combine cleanly into one card.
  - Every card features a left status accent stripe and a **Qty [ N ▾ ]** dropdown menu to adjust stock instantly (with **Undo** support).
- **Add Multiple Items at Once**
  - **Add filament**, **Add resin**, and **Add nozzle** dialogs all include a **Quantity** field so you can log multi-pack purchases in one step and record combined spend/weight in History.
- **Offline Brand, Material & Color Catalogs**
  - **Filament:** 44+ brand catalogs with per-material color swatches, diameters (`1.75 mm` / `2.85 mm`), and custom free-text entry.
  - **Resin:** 41 SLA/MSLA brands, resin types, wavelengths (`405 nm`, etc.), bottle sizes, and color palettes.
  - **Nozzles:** 30+ FDM printer brands, hotend/nozzle systems (including Bambu Lab, Creality, Prusa, E3D, and more), diameters, and materials.
- **Overview, Search, Filters & Sorting**
  - Unified **Overview** tab showing Filament, Resin, and Nozzles together, plus per-tab search, sort, and stock-level filters (`In stock`, `Low stock`, `Out of stock`, `All items`).
- **Usage Logging, Spend History & Run-Out Forecasts**
  - Track remaining grams/mL per spool or bottle, monthly spend and usage summaries, recently finished spools, and trailing-90-day projected run-out dates.
- **Shopping List**
  - Queue filament, resin, nozzle, and supply restock items with estimated prices and mark items as purchased to move them directly into inventory.
- **Direct Google Drive Sync (Android ↔ Windows)**
  - Connects directly to Google Drive API v3 using the non-sensitive `drive.file` scope (each user connects strictly to **their own** Drive—never shared with the developer or other users).
  - Full two-way compatibility with the Windows `.NET` `NiasWorkshopInventoryBackup` (`Version: 1`, `SchemaVersion: 2`) JSON format.
  - Inline status and error feedback directly inside the **Backups & Sync** dialog.
- **Local Snapshots, File Sync & CSV/JSON Exports**
  - Rotating automatic local backups with one-click restore, manual JSON backup/import (accepts both Android and Windows backup files), CSV import/export, and an optional SAF linked-file sync option.
- **Permanent Release Signing & In-App Auto-Updates**
  - Built automatically via GitHub Actions using a permanent release keystore. Checks the latest GitHub release on startup (configurable), validates package & signing certificate match, downloads `Filament-and-Supplies.apk`, and launches the native Android installer (plus a **Save to Downloads** fallback).

---

## How to Install on Android

1. Tap **[Download APK](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies-Android/releases/download/latest/Filament-and-Supplies.apk)** above to grab the latest release-signed `Filament-and-Supplies.apk`.
2. Open the downloaded file on your phone and allow installation from your browser or Files app if prompted.
3. Future updates install seamlessly right over the existing app via the built-in update checker.

*(If you previously installed an older debug build, export a backup first, uninstall the old debug APK once, then install the release-signed APK.)*

---

## Google Drive Sync Setup (Android + Windows)

1. **On Android:** Open **Backups & Sync → Connect Google Drive**, sign in with your Google account, and tap **Push to Drive** first so Android creates and owns `My Drive/Nias Workshop/NiasWorkshop-sync.json`.
2. **On Windows:** Install **[Google Drive for Desktop](https://www.google.com/drive/download/)** signed into the same Google account, then point the [Windows `.NET` app](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies) at `My Drive\Nias Workshop\NiasWorkshop-sync.json` (updating the file in place so Android keeps access to it).
3. Both apps now read and write the exact same JSON file—no third-party sync apps required on your phone.

---

## Project Structure

```text
app/src/main/java/com/example/
├── data/
│   ├── Models.kt                 Room entities, FilamentGroup/ResinGroup/NozzleGroup, AppSettings
│   ├── WorkshopDatabase.kt       Room database setup (schema v2)
│   ├── WorkshopDao.kt            DAO queries and batch operations
│   ├── WorkshopRepository.kt     Inventory CRUD, grouped qty updates, backups & sync
│   ├── GoogleDriveSyncManager.kt Direct Google Drive API v3 REST sync (drive.file scope)
│   ├── WindowsBackupConverter.kt Two-way NiasWorkshopInventoryBackup JSON converter
│   ├── BackupSyncManager.kt      Android JSON backup & CSV import/export
│   ├── SettingsStore.kt          DataStore preferences persistence
│   ├── UpdateChecker.kt          GitHub release checker, validator & native installer
│   ├── WorkshopCatalog.kt        Filament & nozzle brand/system catalogs
│   ├── FilamentColorCatalog*.kt  Per-material filament color swatches
│   └── ResinCatalog*.kt          SLA/MSLA resin brands, types & color palettes
├── ui/
│   ├── WorkshopApp.kt            Adaptive navigation shell, dialogs & Drive auth flow
│   ├── WorkshopViewModel.kt      StateFlow UI state, undo stack, forecasts & sync actions
│   ├── screens/
│   │   ├── FilamentScreen.kt     Grouped filament cards & Qty dropdowns
│   │   ├── ResinScreen.kt        Grouped resin cards & Qty dropdowns
│   │   ├── NozzlesScreen.kt      Grouped nozzle cards & Qty dropdowns
│   │   ├── OverviewScreen.kt     Combined inventory view
│   │   ├── ShoppingListScreen.kt Restock queue with move-to-inventory
│   │   ├── HistoryScreen.kt      Usage/spend insights & run-out forecasts
│   │   ├── AboutScreen.kt        Version info, update check & links
│   │   └── SplashScreen.kt       Launch brand screen
│   ├── components/
│   │   ├── QuantityDropdown.kt   Shared Windows-style Qty dropdown & AccentInventoryCard
│   │   ├── WorkshopDialogs.kt    Add/edit filament, nozzle, shopping, settings & sync UI
│   │   ├── ResinDialogs.kt       Add/edit resin & usage logging dialogs
│   │   ├── UpdateDialog.kt       In-app download progress & install dialog
│   │   └── WorkshopComponents.kt Shared cards, toolbars, dropdowns & chrome
│   └── theme/                    Obsidian-dark & mint-emerald Material 3 theme
.github/workflows/build-apk.yml   Release-signed APK build, GitHub Release & run pruning
screenshots/                      README showcase graphics & brand mark
PRIVACY.md                        Privacy policy for Google Drive OAuth sync
```

---

## Privacy & Data Safety

- All inventory data is stored locally on your device by default.
- Optional Google Drive sync requests only the non-sensitive `https://www.googleapis.com/auth/drive.file` permission and accesses only `Nias Workshop/NiasWorkshop-sync.json` inside **your own** Drive.
- Read the full **[Privacy Policy](PRIVACY.md)**.

---

## Support

If this app helps in your workshop, you can [donate via PayPal](https://paypal.me/NiasWorkshop?locale.x=en_US&country.x=GR) or check out the [companion Windows desktop app](https://github.com/Giampanos/Nias-Workshop-3dPrinting-Filament-and-Supplies).
