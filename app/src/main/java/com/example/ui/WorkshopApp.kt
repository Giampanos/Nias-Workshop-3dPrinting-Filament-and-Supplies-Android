package com.example.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.data.DriveAuthResult
import com.example.data.FilamentEntity
import com.example.data.GoogleDriveSyncManager
import com.example.data.NavDestination
import com.example.data.NozzleEntity
import com.example.data.ResinCatalog
import com.example.data.ResinEntity
import com.example.data.ShoppingItemEntity
import com.example.data.WorkshopCatalog
import com.example.ui.components.AddEditFilamentDialog
import com.example.ui.components.AddEditNozzleDialog
import com.example.ui.components.AddEditResinDialog
import com.example.ui.components.AddEditShoppingItemDialog
import com.example.ui.components.BackupsSyncDialog
import com.example.ui.components.BrandLogoMark
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.LogResinUsageDialog
import com.example.ui.components.LogUsageDialog
import com.example.ui.components.SettingsDialog
import com.example.ui.components.StatusFooterBar
import com.example.ui.components.UpdateDialog
import com.example.ui.components.WorkshopSidebar
import com.example.ui.components.navIcon
import com.example.ui.screens.AboutScreen
import com.example.ui.screens.FilamentScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.NozzlesScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ResinScreen
import com.example.ui.screens.ShoppingListScreen
import com.example.ui.theme.MintContainer
import kotlinx.coroutines.launch

@Composable
fun WorkshopApp(
    viewModel: WorkshopViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)

    // Dialog states
    var showFilamentDialog by remember { mutableStateOf(false) }
    var editingFilament by remember { mutableStateOf<FilamentEntity?>(null) }
    var usageFilament by remember { mutableStateOf<FilamentEntity?>(null) }

    var showResinDialog by remember { mutableStateOf(false) }
    var editingResin by remember { mutableStateOf<ResinEntity?>(null) }
    var usageResin by remember { mutableStateOf<ResinEntity?>(null) }

    var showNozzleDialog by remember { mutableStateOf(false) }
    var editingNozzle by remember { mutableStateOf<NozzleEntity?>(null) }

    var showShoppingDialog by remember { mutableStateOf(false) }
    var editingShopping by remember { mutableStateOf<ShoppingItemEntity?>(null) }

    var showSettingsDialog by remember { mutableStateOf(false) }
    var showBackupsDialog by remember { mutableStateOf(false) }
    var showClearShoppingConfirm by remember { mutableStateOf(false) }

    var pendingExport by remember { mutableStateOf<PendingExportAction?>(null) }

    // SAF zero-permission document launchers
    val createDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("*/*"),
    ) { uri ->
        val action = pendingExport
        pendingExport = null
        if (uri != null && action != null) {
            viewModel.performExport(uri, action)
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importBackupFromUri(uri)
    }

    val importCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) viewModel.importCsvFromUri(uri)
    }

    val linkSyncFileLauncher = rememberLauncherForActivityResult(
        contract = object : ActivityResultContracts.OpenDocument() {
            override fun createIntent(context: Context, input: Array<String>): Intent {
                return super.createIntent(context, input).apply {
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION or Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION)
                }
            }
        },
    ) { uri ->
        if (uri != null) viewModel.linkSyncFile(context, uri, autoSync = true)
    }

    var pendingDriveAction by remember { mutableStateOf("sync") }

    val dispatchDriveToken: (String, String) -> Unit = { action, token ->
        when (action) {
            "push" -> viewModel.pushToGoogleDrive(token)
            "pull" -> viewModel.pullFromGoogleDrive(token)
            else -> viewModel.performDriveSmartSync(token)
        }
    }

    val driveAuthLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult(),
    ) { result ->
        val activity = context as? Activity
        if (result.resultCode == Activity.RESULT_OK && activity != null) {
            when (val extracted = GoogleDriveSyncManager.extractTokenFromIntent(activity, result.data)) {
                is DriveAuthResult.Token -> dispatchDriveToken(pendingDriveAction, extracted.accessToken)
                is DriveAuthResult.Error -> {
                    viewModel.setDriveStatus(extracted.message, isError = true)
                    viewModel.emitMessage(extracted.message)
                }
                is DriveAuthResult.NeedsResolution -> {
                    val msg = "Additional Google permission required."
                    viewModel.setDriveStatus(msg, isError = true)
                    viewModel.emitMessage(msg)
                }
            }
        } else {
            val msg = "Google Drive sign-in cancelled."
            viewModel.setDriveStatus(msg, isError = true)
            viewModel.emitMessage(msg)
        }
    }

    val runDriveAction: (String) -> Unit = { action ->
        pendingDriveAction = action
        viewModel.setDriveStatus("Connecting to Google Drive...", isError = false)
        scope.launch {
            when (val auth = GoogleDriveSyncManager.authorize(context)) {
                is DriveAuthResult.Token -> dispatchDriveToken(action, auth.accessToken)
                is DriveAuthResult.NeedsResolution -> {
                    runCatching {
                        driveAuthLauncher.launch(IntentSenderRequest.Builder(auth.pendingIntent).build())
                    }.onFailure { err ->
                        val msg = "Could not open Google sign-in: ${err.message ?: "unknown error"}"
                        viewModel.setDriveStatus(msg, isError = true)
                        viewModel.emitMessage(msg)
                    }
                }
                is DriveAuthResult.Error -> {
                    viewModel.setDriveStatus(auth.message, isError = true)
                    viewModel.emitMessage(auth.message)
                }
            }
        }
    }

    val launchExport: (String, PendingExportAction) -> Unit = { suggestedName, action ->
        pendingExport = action
        createDocLauncher.launch(suggestedName)
    }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // Back handler returns secondary tabs to Filament home
    BackHandler(enabled = state.destination != NavDestination.FILAMENT) {
        viewModel.navigateTo(NavDestination.FILAMENT)
    }

    val renderContent: @Composable (Modifier) -> Unit = { contentModifier ->
        when (state.destination) {
            NavDestination.FILAMENT -> FilamentScreen(
                state = state,
                onSearchChange = { q -> viewModel.updateFilters { it.copy(filamentSearch = q) } },
                onSortChange = { s -> viewModel.updateFilters { it.copy(filamentSort = s) } },
                onShowChange = { sh -> viewModel.updateFilters { it.copy(filamentShow = sh) } },
                onAddClick = {
                    editingFilament = null
                    showFilamentDialog = true
                },
                onEditClick = { f ->
                    editingFilament = f
                    showFilamentDialog = true
                },
                onLogUsageClick = { f -> usageFilament = f },
                onAddToShoppingClick = { f -> viewModel.addFilamentToShopping(f) },
                onDeleteClick = { f -> viewModel.deleteFilament(f) },
                onSetGroupQuantity = { group, qty -> viewModel.setFilamentGroupQuantity(group, qty) },
                modifier = contentModifier,
            )

            NavDestination.RESIN -> ResinScreen(
                state = state,
                onSearchChange = { q -> viewModel.updateFilters { it.copy(resinSearch = q) } },
                onSortChange = { s -> viewModel.updateFilters { it.copy(resinSort = s) } },
                onShowChange = { sh -> viewModel.updateFilters { it.copy(resinShow = sh) } },
                onAddClick = {
                    editingResin = null
                    showResinDialog = true
                },
                onEditClick = { r ->
                    editingResin = r
                    showResinDialog = true
                },
                onLogUsageClick = { r -> usageResin = r },
                onAddToShoppingClick = { r -> viewModel.addResinToShopping(r) },
                onDeleteClick = { r -> viewModel.deleteResin(r) },
                onSetGroupQuantity = { group, qty -> viewModel.setResinGroupQuantity(group, qty) },
                modifier = contentModifier,
            )

            NavDestination.NOZZLES -> NozzlesScreen(
                state = state,
                onSearchChange = { q -> viewModel.updateFilters { it.copy(nozzleSearch = q) } },
                onSortChange = { s -> viewModel.updateFilters { it.copy(nozzleSort = s) } },
                onShowChange = { sh -> viewModel.updateFilters { it.copy(nozzleShow = sh) } },
                onAddClick = {
                    editingNozzle = null
                    showNozzleDialog = true
                },
                onSetGroupQuantity = { group, qty -> viewModel.setNozzleGroupQuantity(group, qty) },
                onEditClick = { n ->
                    editingNozzle = n
                    showNozzleDialog = true
                },
                onAddToShoppingClick = { n -> viewModel.addNozzleToShopping(n) },
                onDeleteClick = { n -> viewModel.deleteNozzle(n) },
                modifier = contentModifier,
            )

            NavDestination.OVERVIEW -> OverviewScreen(
                state = state,
                onSearchChange = { q -> viewModel.updateFilters { it.copy(overviewSearch = q) } },
                onSortChange = { s -> viewModel.updateFilters { it.copy(overviewSort = s) } },
                onShowChange = { sh -> viewModel.updateFilters { it.copy(overviewShow = sh) } },
                onLogFilamentUsage = { usageFilament = it },
                onEditFilament = { editingFilament = it; showFilamentDialog = true },
                onAddFilamentToShopping = { viewModel.addFilamentToShopping(it) },
                onDeleteFilament = { viewModel.deleteFilament(it) },
                onSetFilamentGroupQuantity = { group, qty -> viewModel.setFilamentGroupQuantity(group, qty) },
                onLogResinUsage = { usageResin = it },
                onEditResin = { editingResin = it; showResinDialog = true },
                onAddResinToShopping = { viewModel.addResinToShopping(it) },
                onDeleteResin = { viewModel.deleteResin(it) },
                onSetResinGroupQuantity = { group, qty -> viewModel.setResinGroupQuantity(group, qty) },
                onSetNozzleGroupQuantity = { group, qty -> viewModel.setNozzleGroupQuantity(group, qty) },
                onEditNozzle = { editingNozzle = it; showNozzleDialog = true },
                onAddNozzleToShopping = { viewModel.addNozzleToShopping(it) },
                onDeleteNozzle = { viewModel.deleteNozzle(it) },
                modifier = contentModifier,
            )

            NavDestination.SHOPPING -> ShoppingListScreen(
                state = state,
                onSearchChange = { q -> viewModel.updateFilters { it.copy(shoppingSearch = q) } },
                onSortChange = { s -> viewModel.updateFilters { it.copy(shoppingSort = s) } },
                onAddItem = {
                    editingShopping = null
                    showShoppingDialog = true
                },
                onClearAll = {
                    if (state.shoppingItems.isEmpty()) {
                        viewModel.emitMessage("Shopping list is already empty.")
                    } else {
                        showClearShoppingConfirm = true
                    }
                },
                onMarkBought = { viewModel.markShoppingItemBought(it) },
                onEditItem = { editingShopping = it; showShoppingDialog = true },
                onDeleteItem = { viewModel.deleteShoppingItem(it) },
                modifier = contentModifier,
            )

            NavDestination.HISTORY -> HistoryScreen(
                state = state,
                onExportHistoryCsv = { launchExport("nias_workshop_history.csv", PendingExportAction.ExportHistoryCsv) },
                onPrintHistory = {
                    val html = viewModel.syncManager.buildHistoryHtml(state.historyEvents, state.settings.currencySymbol)
                    viewModel.syncManager.printHtml(context, "Nias Workshop Usage History", html)
                },
                modifier = contentModifier,
            )

            NavDestination.ABOUT -> AboutScreen(
                state = state,
                onToggleCheckUpdates = { viewModel.setCheckUpdatesOnStart(it) },
                onCheckForUpdates = { viewModel.checkForUpdates() },
                onOpenUpdateDialog = { viewModel.openUpdateDialog() },
                onOpenBackups = {
                    viewModel.refreshLocalBackups()
                    showBackupsDialog = true
                },
                onOpenSettings = { showSettingsDialog = true },
                modifier = contentModifier,
            )
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        val isWide = maxWidth >= 720.dp

        if (isWide) {
            // Exact Windows desktop layout: persistent left sidebar + main pane + bottom status bar
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    WorkshopSidebar(
                        current = state.destination,
                        onSelect = { viewModel.navigateTo(it) },
                        onOpenSettings = { showSettingsDialog = true },
                        onOpenBackups = {
                            viewModel.refreshLocalBackups()
                            showBackupsDialog = true
                        },
                    )
                    Column(modifier = Modifier.weight(1f).fillMaxSize()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            renderContent(Modifier.fillMaxSize())
                        }
                        StatusFooterBar(
                            totalValue = state.totalInventoryValue,
                            currencySymbol = state.settings.currencySymbol,
                            canUndo = state.canUndo,
                            undoLabel = state.undoLabel,
                            onUndo = { viewModel.undoLastAction() },
                            showRightNote = true,
                        )
                    }
                }
            }
        } else {
            // Compact handheld layout: full obsidian sidebar inside Drawer + top bar + bottom NavigationBar
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        drawerContentColor = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.windowInsetsPadding(WindowInsets.safeDrawing),
                    ) {
                        WorkshopSidebar(
                            current = state.destination,
                            onSelect = { dest ->
                                viewModel.navigateTo(dest)
                                scope.launch { drawerState.close() }
                            },
                            onOpenSettings = {
                                scope.launch { drawerState.close() }
                                showSettingsDialog = true
                            },
                            onOpenBackups = {
                                scope.launch { drawerState.close() }
                                viewModel.refreshLocalBackups()
                                showBackupsDialog = true
                            },
                        )
                    }
                },
            ) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing.only(WindowInsetsSides.Horizontal),
                    snackbarHost = {
                        SnackbarHost(snackbarHostState) { data ->
                            Snackbar(
                                snackbarData = data,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    },
                    topBar = {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLowest,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                                    .padding(horizontal = 6.dp, vertical = 8.dp),
                            ) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier
                                        .align(Alignment.CenterStart)
                                        .testTag("open_drawer_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Menu,
                                        contentDescription = stringResource(R.string.cd_open_menu),
                                        tint = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(horizontal = 52.dp),
                                ) {
                                    BrandLogoMark(sizeDp = 30)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = "Nias Workshop",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.navigateTo(NavDestination.ABOUT) },
                                    modifier = Modifier
                                        .align(Alignment.CenterEnd)
                                        .testTag("topbar_about_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = "About",
                                        tint = if (state.destination == NavDestination.ABOUT) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                }
                            }
                        }
                    },
                    bottomBar = {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                .navigationBarsPadding(),
                        ) {
                            StatusFooterBar(
                                totalValue = state.totalInventoryValue,
                                currencySymbol = state.settings.currencySymbol,
                                canUndo = state.canUndo,
                                undoLabel = state.undoLabel,
                                onUndo = { viewModel.undoLastAction() },
                                showRightNote = false,
                            )
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                tonalElevation = 0.dp,
                                windowInsets = WindowInsets(0, 0, 0, 0),
                            ) {
                                val primaryTabs = listOf(
                                    NavDestination.FILAMENT,
                                    NavDestination.RESIN,
                                    NavDestination.NOZZLES,
                                    NavDestination.OVERVIEW,
                                    NavDestination.SHOPPING,
                                )
                                primaryTabs.forEach { dest ->
                                    val selected = state.destination == dest
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = navIcon(dest),
                                                contentDescription = dest.label,
                                                modifier = Modifier.size(20.dp),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = if (dest == NavDestination.SHOPPING) "Shopping" else dest.label,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                style = MaterialTheme.typography.labelSmall,
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MaterialTheme.colorScheme.primary,
                                            selectedTextColor = MaterialTheme.colorScheme.primary,
                                            indicatorColor = MintContainer,
                                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${dest.name.lowercase()}"),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(MaterialTheme.colorScheme.background),
                    ) {
                        renderContent(Modifier.fillMaxSize())
                    }
                }
            }
        }
    }

    val filamentBrands = remember(state.filaments, state.shoppingItems) {
        WorkshopCatalog.allFilamentBrands(
            state.filaments.map { it.brand } +
                state.shoppingItems.filter { it.itemType == "FILAMENT" }.map { it.brand },
        )
    }
    val resinBrands = remember(state.resins, state.shoppingItems) {
        ResinCatalog.allResinBrands(
            state.resins.map { it.brand } +
                state.shoppingItems.filter { it.itemType == "RESIN" }.map { it.brand },
        )
    }
    val printerBrands = remember(state.nozzles, state.shoppingItems) {
        WorkshopCatalog.allPrinterBrands(
            state.nozzles.map { it.printerBrand } +
                state.shoppingItems.filter { it.itemType == "NOZZLE" }.map { it.brand },
        )
    }

    // Dialogs
    if (showFilamentDialog) {
        AddEditFilamentDialog(
            initial = editingFilament,
            availableBrands = filamentBrands,
            defaultSpoolWeightG = state.settings.defaultSpoolWeightG,
            onSave = { item, qty -> viewModel.saveFilament(item, qty) },
            onDismiss = { showFilamentDialog = false },
        )
    }

    usageFilament?.let { target ->
        LogUsageDialog(
            filament = target,
            onLog = { g, note -> viewModel.logFilamentUsage(target, g, note) },
            onDismiss = { usageFilament = null },
        )
    }

    if (showResinDialog) {
        AddEditResinDialog(
            initial = editingResin,
            availableBrands = resinBrands,
            defaultBottleVolumeMl = state.settings.defaultBottleVolumeMl,
            onSave = { item, qty -> viewModel.saveResin(item, qty) },
            onDismiss = { showResinDialog = false },
        )
    }

    usageResin?.let { target ->
        LogResinUsageDialog(
            resin = target,
            onLog = { ml, note -> viewModel.logResinUsage(target, ml, note) },
            onDismiss = { usageResin = null },
        )
    }

    if (showNozzleDialog) {
        AddEditNozzleDialog(
            initial = editingNozzle,
            availablePrinterBrands = printerBrands,
            onSave = { viewModel.saveNozzle(it) },
            onDismiss = { showNozzleDialog = false },
        )
    }

    if (showShoppingDialog) {
        AddEditShoppingItemDialog(
            initial = editingShopping,
            filamentBrands = filamentBrands,
            resinBrands = resinBrands,
            printerBrands = printerBrands,
            defaultSpoolWeightG = state.settings.defaultSpoolWeightG,
            defaultBottleVolumeMl = state.settings.defaultBottleVolumeMl,
            onSave = { viewModel.saveShoppingItem(it) },
            onDismiss = { showShoppingDialog = false },
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            settings = state.settings,
            onSave = { viewModel.saveSettings(it) },
            onDismiss = { showSettingsDialog = false },
        )
    }

    if (showBackupsDialog) {
        BackupsSyncDialog(
            settings = state.settings,
            isDriveSyncing = state.isDriveSyncing,
            driveStatusMessage = state.driveStatusMessage,
            driveStatusIsError = state.driveStatusIsError,
            localBackups = state.localBackups,
            onConnectDrive = { runDriveAction("sync") },
            onDriveSyncNow = { runDriveAction("sync") },
            onDrivePush = { runDriveAction("push") },
            onDrivePull = { runDriveAction("pull") },
            onToggleDriveAutoSync = { viewModel.setGoogleDriveAutoSync(it) },
            onDisconnectDrive = { viewModel.disconnectGoogleDrive() },
            onLinkSyncFile = { linkSyncFileLauncher.launch(arrayOf("application/json", "*/*")) },
            onUnlinkSyncFile = { viewModel.unlinkSyncFile() },
            onToggleAutoSync = { viewModel.setAutoSync(it) },
            onPushSync = { viewModel.pushToSyncFile() },
            onPullSync = { viewModel.pullFromSyncFile() },
            onCreateSnapshot = { viewModel.createLocalBackupNow() },
            onRestoreSnapshot = { viewModel.restoreLocalBackup(it) },
            onDeleteSnapshot = { viewModel.deleteLocalBackup(it) },
            onDismiss = { showBackupsDialog = false },
        )
    }

    if (showClearShoppingConfirm) {
        ConfirmDialog(
            title = "Clear shopping list",
            message = "Remove all ${state.shoppingItems.size} items from your shopping list? You can still press Undo afterward.",
            confirmText = "Clear all",
            onConfirm = { viewModel.clearShoppingList() },
            onDismiss = { showClearShoppingConfirm = false },
        )
    }

    if (state.showUpdateDialog) {
        UpdateDialog(
            state = state.updateCheckState,
            onConfirmDownload = { version, url ->
                viewModel.downloadAndInstallUpdate(context, version, url)
            },
            onInstallNow = { version, path ->
                viewModel.installDownloadedUpdate(context, version, path)
            },
            onSaveToDownloads = { version, path ->
                viewModel.saveUpdateToDownloads(context, version, path)
            },
            onDismiss = { viewModel.dismissUpdateDialog() },
        )
    }
}
