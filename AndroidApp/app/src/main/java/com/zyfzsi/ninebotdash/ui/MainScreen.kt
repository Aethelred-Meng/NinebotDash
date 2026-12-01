package com.zyfzsi.ninebotdash.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.zyfzsi.ninebotdash.BuildConfig
import com.zyfzsi.ninebotdash.ble.AndroidBleTransport
import com.zyfzsi.ninebotdash.core.battery.BatterySourceKind
import com.zyfzsi.ninebotdash.core.ble.NinebotBLEConnectionState
import com.zyfzsi.ninebotdash.core.controller.ExternalControllerConnectionState
import com.zyfzsi.ninebotdash.core.navigation.NavigationStatus
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.core.telemetry.DashboardTheme
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySource
import com.zyfzsi.ninebotdash.core.update.AppReleaseInfo
import com.zyfzsi.ninebotdash.core.update.AppUpdateChecker
import com.zyfzsi.ninebotdash.service.DashboardRuntime
import com.zyfzsi.ninebotdash.service.DashboardUiState
import com.zyfzsi.ninebotdash.stream.LinkMode
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    runtime: DashboardRuntime,
    onRequestP2pPermissions: () -> Unit,
    onRequestBlePermissions: () -> Unit,
    onRequestLocationPermissions: () -> Unit,
    onRequestBackgroundLocation: () -> Unit,
    onCopyText: (String, String) -> Unit,
    onOpenUrl: (String) -> Unit,
    onShareLogsFile: () -> Unit,
    onOpenBatteryOptimization: () -> Unit
) {
    val context = LocalContext.current
    val state by runtime.uiState.collectAsState()

    var showSettings by remember { mutableStateOf(false) }
    var showBleSettings by remember { mutableStateOf(false) }
    var showControllerSettings by remember { mutableStateOf(false) }
    var showBatterySettings by remember { mutableStateOf(false) }
    var showNavigationSheet by remember { mutableStateOf(false) }
    var showP2pScanner by remember { mutableStateOf(false) }
    var showLogs by remember { mutableStateOf(true) }

    Scaffold(
        containerColor = DashColors.BgObsidian,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("NinebotDash", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 19.sp)
                        Surface(
                            color = DashColors.CyanMuted,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                "Android",
                                color = DashColors.Cyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = DashColors.BgObsidian),
                actions = {
                    IconButton(onClick = { showSettings = true }) {
                        Icon(Icons.Default.Tune, contentDescription = "设置", tint = DashColors.Cyan)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            val latestUpdate = state.updateCheck.latestRelease
            if (state.updateCheck.isUpdateAvailable && !state.updateCheck.bannerDismissed && latestUpdate != null) {
                UpdateNotificationBanner(
                    release = latestUpdate,
                    onOpenReleasePage = {
                        onOpenUrl(AppUpdateChecker.sanitizedReleaseUrl(latestUpdate.releaseUrl))
                    },
                    onDismiss = { runtime.dismissUpdateBanner() }
                )
            }

            PreviewBezelCard(runtime = runtime, state = state)

            PrimaryControlCard(
                state = state,
                onSelectLinkMode = { runtime.setLinkMode(it) },
                onOpenP2pScanner = {
                    if (!NinebotP2pManager.hasPermissions(context)) {
                        onRequestP2pPermissions()
                    }
                    showP2pScanner = true
                },
                onReconnectLastP2p = {
                    if (!NinebotP2pManager.hasPermissions(context)) {
                        onRequestP2pPermissions()
                    } else {
                        runtime.reconnectLastP2p()
                    }
                },
                onDisconnectP2p = { runtime.disconnectP2pGroup() },
                onTrustCurrentP2p = { runtime.trustCurrentP2pGroup() },
                onRetryPortRebind = { runtime.retryExclusivePortRebind() },
                onSwitchSuggestedModel = { runtime.setDashboardModel(it) },
                onToggleStream = {
                    if (!state.isStreamingToNinebot && !state.isAutoConnectingP2p) {
                        onRequestLocationPermissions()
                        if (state.linkMode == LinkMode.WIFI_DIRECT_P2P &&
                            !state.p2pState.isGroupFormed &&
                            state.p2pState.savedDashboard != null &&
                            !NinebotP2pManager.hasPermissions(context)
                        ) {
                            onRequestP2pPermissions()
                            return@PrimaryControlCard
                        }
                    }
                    runtime.toggleNinebotStreaming()
                }
            )

            NavigationHomeCard(
                state = state,
                onOpenNavigation = {
                    onRequestLocationPermissions()
                    runtime.clearNavigationMessages()
                    showNavigationSheet = true
                },
                onSwitchToNavTheme = { runtime.selectTheme(DashboardTheme.NAV_HUD) },
                onStopNavigation = { runtime.stopNavigation() }
            )

            BleTelemetryCard(
                state = state,
                onToggleBle = {
                    if (!AndroidBleTransport.hasPermissions(context)) {
                        onRequestBlePermissions()
                        return@BleTelemetryCard
                    }
                    if (state.hasValidBleCredentials || state.isBleActive) {
                        runtime.toggleBleConnection()
                    } else {
                        showBleSettings = true
                    }
                },
                onOpenSettings = { showBleSettings = true }
            )

            if (state.externalControllerConfig.enabled) {
                ExternalControllerCard(
                    state = state,
                    onToggleController = {
                        if (!AndroidBleTransport.hasPermissions(context)) {
                            onRequestBlePermissions()
                            return@ExternalControllerCard
                        }
                        if (state.externalControllerConfig.isDeviceConfigured || state.isControllerActive) {
                            runtime.toggleExternalControllerConnection()
                        } else {
                            showControllerSettings = true
                        }
                    },
                    onOpenSettings = { showControllerSettings = true }
                )
            }

            ThemeSelectorCard(
                selected = state.selectedTheme,
                onSelect = { runtime.selectTheme(it) }
            )

            HttpPreviewCard(
                state = state,
                onToggle = { runtime.togglePreviewServer() },
                onCopyUrl = { onCopyText("预览地址", state.httpPreviewUrl) },
                onOpenLocal = { onOpenUrl("http://127.0.0.1:${state.activeHttpPort}") }
            )

            QuickActionsCard(
                isDemoMode = state.isDemoMode,
                onDemoChanged = { enabled ->
                    if (!enabled) onRequestLocationPermissions()
                    runtime.setDemoMode(enabled)
                },
                onOpenBattery = { showBatterySettings = true },
                onOpenBle = { showBleSettings = true },
                onResetTrip = { runtime.resetTrip() }
            )

            LogsCard(
                logs = state.logs,
                expanded = showLogs,
                onToggleExpand = { showLogs = !showLogs },
                onExportFile = onShareLogsFile,
                onCopyAll = { onCopyText("完整诊断日志", runtime.exportDiagnosticText()) },
                onClear = { runtime.clearLogs() }
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Existing unrelated P2P group confirmation dialog (inspired by ninebot_pro)
    val conflict = state.p2pState.pendingGroupConflict
    if (conflict != null) {
        AlertDialog(
            onDismissRequest = { runtime.dismissP2pConflict() },
            title = { Text("检测到已有其他设备直连", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "当前手机正连接到「${conflict.existingOwnerName}」。\n\n" +
                        "是否断开旧连接并切换到九号仪表「${conflict.targetPeer.deviceName}」？"
                )
            },
            confirmButton = {
                Button(onClick = { runtime.connectP2pPeer(conflict.targetPeer, forceReplaceGroup = true) }) {
                    Text("切换连接仪表")
                }
            },
            dismissButton = {
                TextButton(onClick = { runtime.dismissP2pConflict() }) {
                    Text("保留现有连接")
                }
            }
        )
    }

    if (showP2pScanner) {
        P2pScannerSheet(
            p2pState = state.p2pState,
            onDismiss = {
                runtime.stopP2pDiscovery()
                showP2pScanner = false
            },
            onStartScan = {
                if (!NinebotP2pManager.hasPermissions(context)) {
                    onRequestP2pPermissions()
                } else {
                    runtime.startP2pDiscovery()
                }
            },
            onToggleShowAll = { runtime.setP2pShowAll(it) },
            onSelectPeer = { peer ->
                runtime.connectP2pPeer(peer)
                showP2pScanner = false
            }
        )
    }

    if (showSettings) {
        SettingsSheet(
            state = state,
            onDismiss = { showSettings = false },
            onOpenBleSettings = {
                showSettings = false
                showBleSettings = true
            },
            onOpenControllerSettings = {
                showSettings = false
                showControllerSettings = true
            },
            onOpenBatterySettings = {
                showSettings = false
                showBatterySettings = true
            },
            onOpenNavigationSettings = {
                showSettings = false
                onRequestLocationPermissions()
                runtime.clearNavigationMessages()
                showNavigationSheet = true
            },
            onManualTargetIpChange = { runtime.setManualTargetIp(it) },
            onDashboardModelChange = { runtime.setDashboardModel(it) },
            onTargetFpsChange = { runtime.setTargetFps(it) },
            onKeepAliveChange = { runtime.setKeepAliveEnabled(it) },
            onAntiPreemptChange = { runtime.setAntiPreemptKeepalive(it) },
            onAutoCastOnP2pChange = { runtime.setAutoConnectAndCastOnP2p(it) },
            onImuFusionChange = { runtime.setImuFusionEnabled(it) },
            onGpsLagChange = { runtime.setGpsLagCompensation(it) },
            onMaxScaleChange = { runtime.setMaxScaleKmh(it) },
            onPreferBleChange = { runtime.setPreferBleTelemetry(it) },
            onKeepoutGuidesChange = { runtime.setDrawKeepoutGuides(it) },
            onHttpPortChange = { runtime.setHttpPort(it) },
            onRestartHttp = { runtime.startPreviewServer() },
            onOpenBatteryOptimization = onOpenBatteryOptimization,
            onOpenBackgroundLocationSettings = {
                showSettings = false
                onRequestBackgroundLocation()
            },
            onCheckForUpdates = { runtime.checkForUpdates(manual = true) },
            onOpenReleasesPage = {
                onOpenUrl(AppUpdateChecker.sanitizedReleaseUrl(state.updateCheck.latestRelease?.releaseUrl))
            },
            onShowWelcomeNotice = {
                showSettings = false
                runtime.reopenWelcomeNotice()
            }
        )
    }

    if (state.showWelcomeNotice) {
        WelcomeNoticeDialog(
            onConfirm = { runtime.dismissWelcomeNotice() }
        )
    }

    if (showNavigationSheet) {
        NavigationSheet(
            state = state,
            onDismiss = { showNavigationSheet = false },
            onSaveAndValidateKey = { key, done -> runtime.saveAndValidateAmapKey(key, done) },
            onClearKey = { runtime.clearAmapKey() },
            onTravelModeChange = { runtime.setNavTravelMode(it) },
            onSimpleModeChange = { runtime.setNavSimpleModeEnabled(it) },
            onDarkMapBackdropChange = { runtime.setNavDarkMapBackdropEnabled(it) },
            onSearchSuggestions = { runtime.searchNavigationSuggestions(it) },
            onSearchPlaces = { runtime.searchNavigationPlaces(it) },
            onClearSearch = { clearResults -> runtime.cancelNavigationSearch(clearResults) },
            onStartNavigation = { poi, autoSwitch ->
                onRequestLocationPermissions()
                runtime.startNavigation(poi, autoSwitch)
            },
            onStopNavigation = { runtime.stopNavigation() },
            onClearRecentDestinations = { runtime.clearRecentNavDestinations() },
            onSwitchToNavTheme = { runtime.selectTheme(DashboardTheme.NAV_HUD) },
            onOpenAmapConsole = { onOpenUrl("https://console.amap.com/dev/key/app") }
        )
    }

    if (showBleSettings) {
        BleSettingsSheet(
            state = state,
            onDismiss = {
                runtime.stopBleScan()
                showBleSettings = false
            },
            onToggleBle = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleBleConnection()
                }
            },
            onPreferBleChange = { runtime.setPreferBleTelemetry(it) },
            onBleProjectionTriggerChange = { runtime.setBleProjectionTriggerEnabled(it) },
            onBleProjectionModeChange = { runtime.setBleProjectionMode(it) },
            onManualTftStart = { runtime.triggerTFTProjectionStartNow() },
            onManualTftStop = { runtime.triggerTFTProjectionStopNow() },
            onSaveCredentials = { runtime.saveBleCredentials(it) },
            onClearCredentials = { runtime.clearBleCredentials() },
            onUpdateProfile = { runtime.updateVehicleProfile(it) },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBleScan()
                }
            },
            onStopScan = { runtime.stopBleScan() }
        )
    }

    if (showControllerSettings) {
        ExternalControllerSettingsSheet(
            state = state,
            onDismiss = {
                runtime.stopExternalControllerScan()
                showControllerSettings = false
            },
            onUpdateConfig = { runtime.updateExternalControllerConfig(it) },
            onSelectDevice = { runtime.selectExternalControllerDevice(it) },
            onToggleConnection = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleExternalControllerConnection()
                }
            },
            onDisconnect = { runtime.disconnectExternalController() },
            onRequestReSyncParams = { runtime.requestReSyncControllerParams() },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startExternalControllerScan()
                }
            },
            onStopScan = { runtime.stopExternalControllerScan() }
        )
    }

    if (showBatterySettings) {
        BatterySettingsSheet(
            state = state,
            onDismiss = { showBatterySettings = false },
            onUpdateSettings = { cfg, reset ->
                if (cfg.xiaohaEnabled && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                }
                runtime.updateBatterySettings(cfg, reset)
            },
            onBindXiaoha = { runtime.bindXiaohaBattery(it) },
            onUnbindXiaoha = { runtime.unbindXiaohaBattery() },
            onTriggerXiaohaScanNow = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.triggerXiaohaScanNow()
                }
            },
            onStartScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBleScan()
                }
            },
            onStopScan = { runtime.stopBleScan() },
            onUpdateBmsConfig = { bmsCfg ->
                if (bmsCfg.enabled && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                }
                runtime.updateBmsConfig(bmsCfg)
            },
            onSelectBmsDevice = { runtime.selectBmsDevice(it) },
            onToggleBmsConnection = {
                if (!state.isBmsActive && !AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.toggleBmsConnection()
                }
            },
            onDisconnectBms = { runtime.disconnectBms() },
            onStartBmsScan = {
                if (!AndroidBleTransport.hasPermissions(context)) {
                    onRequestBlePermissions()
                } else {
                    runtime.startBmsScan()
                }
            },
            onStopBmsScan = { runtime.stopBmsScan() }
        )
    }
}

@Composable
private fun PreviewBezelCard(runtime: DashboardRuntime, state: DashboardUiState) {
    // Only this composable subscribes to the 15–30 FPS previewBitmap flow!
    val bmp by runtime.previewBitmap.collectAsState()
    val (badgeLabel, badgeColor) = when {
        state.isDemoMode -> "模拟骑行" to DashColors.Purple
        state.activeTelemetrySource == TelemetrySource.EXTERNAL_CONTROLLER && state.controllerState.isConnected ->
            state.externalControllerConfig.kind.shortBadge to DashColors.Cyan
        state.activeTelemetrySource == TelemetrySource.VEHICLE_BLE && state.bleState.isConnected -> "车辆蓝牙" to DashColors.Cyan
        else -> "手机定位" to DashColors.Green
    }

    DashCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("仪表实时预览", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = Color(0x1FFFFFFF), shape = RoundedCornerShape(99.dp)) {
                    Text(
                        state.dashboardModel.shortBadge,
                        color = Color.White.copy(alpha = 0.88f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Surface(color = badgeColor.copy(alpha = 0.24f), shape = RoundedCornerShape(99.dp)) {
                    Text(
                        badgeLabel,
                        color = badgeColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(848f / 480f)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.Black)
                .border(1.dp, DashColors.Cyan.copy(alpha = 0.32f), RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            val current = bmp
            if (current != null) {
                Image(
                    bitmap = current.asImageBitmap(),
                    contentDescription = "Ninebot 5-inch dashboard live preview",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CircularProgressIndicator(color = DashColors.Cyan, modifier = Modifier.size(28.dp))
            }
        }
    }
}

@Composable
private fun PrimaryControlCard(
    state: DashboardUiState,
    onSelectLinkMode: (LinkMode) -> Unit,
    onOpenP2pScanner: () -> Unit,
    onReconnectLastP2p: () -> Unit,
    onDisconnectP2p: () -> Unit,
    onTrustCurrentP2p: () -> Unit,
    onRetryPortRebind: () -> Unit,
    onSwitchSuggestedModel: (NinebotDashboardModel) -> Unit,
    onToggleStream: () -> Unit
) {
    val dotColor = when {
        !state.isStreamingToNinebot -> Color.Gray
        state.streamStats.unsupportedDashboardDetected -> DashColors.Red
        state.streamStats.portConflictDetected -> DashColors.Amber
        state.streamStats.isConnected -> DashColors.Green
        else -> DashColors.Amber
    }

    DashCard {
        // Dual-link mode switcher (Wi-Fi Direct P2P vs Manual Wi-Fi AP/IP)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            LinkMode.entries.forEach { mode ->
                val selected = state.linkMode == mode
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectLinkMode(mode) },
                    color = if (selected) DashColors.CyanMuted else Color(0x0DFFFFFF),
                    border = BorderStroke(1.dp, if (selected) DashColors.Cyan else DashColors.CardBorder),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            mode.displayName,
                            color = if (selected) DashColors.Cyan else Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            mode.shortTag,
                            color = DashColors.TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (state.linkMode == LinkMode.WIFI_DIRECT_P2P) {
            val p2p = state.p2pState
            val p2pDot = when {
                p2p.isVerifiedNinebotGo -> DashColors.Green
                p2p.isGroupFormed || p2p.isConnecting -> DashColors.Amber
                else -> Color.Gray
            }
            Surface(
                color = Color(0x0AFFFFFF),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DashColors.CardBorder)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.size(8.dp).clip(CircleShape).background(p2pDot))
                        Text(
                            p2p.statusText,
                            color = Color.White,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                            maxLines = 2
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onOpenP2pScanner,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.6f))
                        ) {
                            Icon(Icons.Default.Wifi, null, tint = DashColors.Cyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("扫描附近仪表", color = DashColors.Cyan, fontSize = 12.sp)
                        }
                        if (p2p.isGroupFormed) {
                            OutlinedButton(
                                onClick = onDisconnectP2p,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, DashColors.Red.copy(alpha = 0.6f))
                            ) {
                                Text("断开直连", color = DashColors.Red, fontSize = 12.sp)
                            }
                        } else if (p2p.savedDashboard != null) {
                            OutlinedButton(
                                onClick = onReconnectLastP2p,
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text("重连 ${p2p.savedDashboard.name}", fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                    if (p2p.isGroupFormed && !p2p.isGroupOwner && !p2p.isVerifiedNinebotGo) {
                        OutlinedButton(
                            onClick = onTrustCurrentP2p,
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            border = BorderStroke(1.dp, DashColors.Green.copy(alpha = 0.7f))
                        ) {
                            Text("确认当前连接为九号仪表并保存", color = DashColors.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        // Stream status header
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
            Column(modifier = Modifier.weight(1f)) {
                val targetLabel = if (state.linkMode == LinkMode.WIFI_DIRECT_P2P) {
                    state.p2pState.connectedDeviceName ?: "未连接仪表"
                } else {
                    state.manualTargetIp
                }
                Text(
                    if (state.isStreamingToNinebot) state.streamStats.statusText else "未推流 · $targetLabel",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                if (state.isStreamingToNinebot) {
                    val s = state.streamStats
                    val rttPart = if (s.currentRttMs > 0) String.format(Locale.US, " | 延迟 %.0fms", s.currentRttMs) else ""
                    val flowPart = if (s.congestionLevel > 0) " | 降档排空中" else ""
                    val healPart = if (s.socketRecoveryCount > 0) " | 自愈 ${s.socketRecoveryCount} 次" else ""
                    Text(
                        String.format(
                            Locale.US,
                            "%.1f FPS | %.0f kbps%s%s%s | 已发 %d 帧",
                            s.currentFps, s.currentKbps, rttPart, flowPart, healPart, s.framesSent
                        ),
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                } else {
                    Text(
                        if (state.hasValidBleCredentials && state.bleState !is NinebotBLEConnectionState.KeyInvalid) {
                            "已配置蓝牙凭证：点击下方「开始投屏」将自动同步连接车辆蓝牙"
                        } else {
                            "开启仪表投屏后请彻底关闭「九号出行」后台，避免投屏冲突"
                        },
                        color = DashColors.TextSecondary,
                        fontSize = 12.sp
                    )
                }
            }
        }

        if (state.isStreamingToNinebot && state.streamStats.unsupportedDashboardDetected) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = DashColors.Red.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, DashColors.Red.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Warning, null, tint = DashColors.Red, modifier = Modifier.size(18.dp))
                        Text(
                            state.streamStats.unsupportedDashboardMessage ?: "检测到仪表尺寸设置不匹配，请在设置页切换对应尺寸。",
                            color = DashColors.Red,
                            fontSize = 12.sp
                        )
                    }
                    val suggested = state.streamStats.suggestedDashboardModel
                    if (suggested != null) {
                        Button(
                            onClick = { onSwitchSuggestedModel(suggested) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(9.dp),
                            contentPadding = PaddingValues(vertical = 8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DashColors.Red,
                                contentColor = Color.White
                            )
                        ) {
                            Text("一键切换为${suggested.shortActionTitle}并重连", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }
                }
            }
        }

        if (state.isStreamingToNinebot && state.streamStats.portConflictDetected) {
            Spacer(Modifier.height(10.dp))
            Surface(
                color = DashColors.Amber.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.5f)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(Icons.Default.Warning, null, tint = DashColors.Amber, modifier = Modifier.size(18.dp))
                        Text(
                            "检测到「九号出行」仍在后台占用投屏通道，仪表极易黑屏、卡顿或过一会断联。\n" +
                                "① 推荐：划掉「九号出行」后台，再点下方按钮立即重连；\n" +
                                "② 若划掉会导致车机退出投屏：请先停止投屏 → 先启动 NinebotDash 占位 → 再开九号投屏切回，并在设置中开启「防官方投屏抢屏」。",
                            color = DashColors.Amber,
                            fontSize = 12.sp
                        )
                    }
                    Button(
                        onClick = onRetryPortRebind,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(9.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DashColors.Amber,
                            contentColor = Color.Black
                        )
                    ) {
                        Icon(Icons.Default.Refresh, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("立即重新接管投屏", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                    }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onToggleStream,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = when {
                    state.isStreamingToNinebot -> DashColors.Red
                    state.isAutoConnectingP2p -> DashColors.Amber
                    else -> DashColors.Cyan
                },
                contentColor = if (state.isStreamingToNinebot) Color.White else Color.Black
            )
        ) {
            if (state.isAutoConnectingP2p && !state.isStreamingToNinebot) {
                CircularProgressIndicator(
                    color = Color.Black,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "正在连接仪表…（点击取消）",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            } else {
                Icon(if (state.isStreamingToNinebot) Icons.Default.Stop else Icons.Default.PlayArrow, null)
                Spacer(Modifier.width(6.dp))
                Text(
                    if (state.isStreamingToNinebot) "停止仪表投屏" else "开始投屏到${state.dashboardModel.shortActionTitle}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
private fun NavigationHomeCard(
    state: DashboardUiState,
    onOpenNavigation: () -> Unit,
    onSwitchToNavTheme: () -> Unit,
    onStopNavigation: () -> Unit
) {
    val dotColor = when (state.navHudState.status) {
        NavigationStatus.NAVIGATING -> DashColors.Cyan
        NavigationStatus.REROUTING, NavigationStatus.PLANNING -> DashColors.Amber
        NavigationStatus.ARRIVED -> DashColors.Green
        NavigationStatus.ERROR -> DashColors.Red
        NavigationStatus.IDLE -> if (state.amapKeyConfigured) DashColors.Green else Color.Gray
    }
    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("高德骑行导航", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Surface(color = DashColors.CyanMuted, shape = RoundedCornerShape(99.dp)) {
                        Text(
                            state.navTravelMode.shortLabel,
                            color = DashColors.Cyan,
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
                Text(
                    if (state.isNavigationActive) {
                        "目的地：${state.navHudState.destinationName}"
                    } else if (state.amapKeyConfigured) {
                        "已就绪 · 点击搜索目的地开始骑行导航"
                    } else {
                        "未配置高德 Key · 点击填写您自己的 Key"
                    },
                    color = if (state.isNavigationActive) DashColors.Cyan else DashColors.TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Button(
                onClick = onOpenNavigation,
                colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = Color.Black),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    if (state.isNavigationActive) "换地点" else if (state.amapKeyConfigured) "设目的地" else "去配置",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }
        if (state.isNavigationActive) {
            Spacer(Modifier.height(8.dp))
            Text(
                state.navigationSummaryLine,
                color = Color.White.copy(alpha = 0.88f),
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace
            )
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                if (state.selectedTheme != DashboardTheme.NAV_HUD) {
                    OutlinedButton(onClick = onSwitchToNavTheme, modifier = Modifier.weight(1f)) {
                        Text("切到战机导航仪表", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
                OutlinedButton(onClick = onStopNavigation, modifier = Modifier.weight(1f)) {
                    Text("结束导航", color = DashColors.Red, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun BleTelemetryCard(
    state: DashboardUiState,
    onToggleBle: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val dotColor = when (state.bleState) {
        is NinebotBLEConnectionState.Connected -> DashColors.Green
        is NinebotBLEConnectionState.Connecting,
        is NinebotBLEConnectionState.Authenticating,
        is NinebotBLEConnectionState.Reconnecting -> DashColors.Amber
        is NinebotBLEConnectionState.KeyInvalid,
        is NinebotBLEConnectionState.Error -> DashColors.Red
        NinebotBLEConnectionState.Disconnected -> Color.Gray
    }

    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "九号蓝牙连接",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    state.bleState.statusText,
                    color = when (state.bleState) {
                        is NinebotBLEConnectionState.Connected -> DashColors.Green
                        is NinebotBLEConnectionState.KeyInvalid, is NinebotBLEConnectionState.Error -> DashColors.Red
                        else -> DashColors.TextSecondary
                    },
                    fontSize = 12.sp,
                    maxLines = 2
                )
            }
            Button(
                onClick = onToggleBle,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isBleActive) DashColors.Red else DashColors.Cyan,
                    contentColor = if (state.isBleActive) Color.White else Color.Black
                )
            ) {
                Text(if (state.isBleActive) "断开" else "连接", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "蓝牙设置", tint = Color(0xFF60A5FA))
            }
        }

        Spacer(Modifier.height(6.dp))
        when {
            state.bleState.isConnected -> {
                val d = state.bleTelemetry
                val spd = d.speedKmh?.let { String.format(Locale.US, "%.1f km/h", it) } ?: "--"
                val pwr = TelemetrySnapshot.formatPower(d.powerWatts)
                val batSummary = state.resolvedBattery.summaryText
                val rng = d.preferredRangeKm?.let { String.format(Locale.US, " | 续航 %.1f km", it) } ?: ""
                Text(
                    "车速 $spd | 功率 $pwr | $batSummary$rng",
                    color = DashColors.Cyan,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
                if (state.hasEverConnectedBle && state.bleProjectionTriggerEnabled) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "自动开屏：${state.tftProjectionState.statusText}",
                        color = if (state.tftProjectionState.isActiveOrStarting) DashColors.Green else DashColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }
            state.bmsConfig.enabled -> {
                Text(
                    if (state.resolvedBattery.sourceKind == BatterySourceKind.SMART_BMS)
                        "独立电量：${state.resolvedBattery.summaryText}"
                    else
                        "蓝牙 BMS：${state.bmsState.statusText}",
                    color = if (state.bmsState.isConnected) DashColors.Green else DashColors.Amber,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            state.batterySettings.xiaohaEnabled -> {
                Text(
                    if (state.resolvedBattery.sourceKind == BatterySourceKind.XIAOHA_BLE)
                        "独立电量：${state.resolvedBattery.summaryText}"
                    else
                        "已开启小哈锂电定时扫描（等待接收电量信号）",
                    color = DashColors.Green,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            state.bleCredentials == null -> {
                Text("未连车机蓝牙默认无电量；可导入离线凭证连车，或在「电量电压」接入蓝牙 BMS / 小哈锂电", color = DashColors.TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ExternalControllerCard(
    state: DashboardUiState,
    onToggleController: () -> Unit,
    onOpenSettings: () -> Unit
) {
    val cfg = state.externalControllerConfig
    val dotColor = when (state.controllerState) {
        is ExternalControllerConnectionState.Connected -> DashColors.Green
        is ExternalControllerConnectionState.Scanning,
        is ExternalControllerConnectionState.Connecting,
        is ExternalControllerConnectionState.Reconnecting -> DashColors.Amber
        is ExternalControllerConnectionState.Error -> DashColors.Red
        ExternalControllerConnectionState.Disconnected -> Color.Gray
    }

    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(dotColor))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "外接控制器 · ${cfg.kind.displayName}",
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    state.controllerState.statusText,
                    color = when (state.controllerState) {
                        is ExternalControllerConnectionState.Connected -> DashColors.Green
                        is ExternalControllerConnectionState.Error -> DashColors.Red
                        else -> DashColors.TextSecondary
                    },
                    fontSize = 12.sp,
                    maxLines = 2
                )
            }
            Button(
                onClick = onToggleController,
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                shape = RoundedCornerShape(10.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (state.isControllerActive) DashColors.Red else DashColors.Cyan,
                    contentColor = if (state.isControllerActive) Color.White else Color.Black
                )
            ) {
                Text(if (state.isControllerActive) "断开" else "连接", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(onClick = onOpenSettings) {
                Icon(Icons.Default.Settings, contentDescription = "外接控制器设置", tint = Color(0xFF60A5FA))
            }
        }

        Spacer(Modifier.height(6.dp))
        when {
            state.controllerState.isConnected -> {
                val t = state.controllerTelemetry
                val spd = t.speedKmh?.let { String.format(Locale.US, "%.1f km/h", it) } ?: "--"
                val pwr = TelemetrySnapshot.formatPower(t.powerWatts)
                val volt = t.packVoltageVolts?.let { String.format(Locale.US, "%.1fV", it) } ?: "--"
                Text(
                    "车速 $spd | 功率 $pwr | 电压 $volt",
                    color = DashColors.Cyan,
                    fontSize = 12.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
            !cfg.isDeviceConfigured -> {
                Text("尚未选择控制器，请点右侧齿轮扫描并选择设备", color = DashColors.TextSecondary, fontSize = 12.sp)
            }
            !cfg.lastAutoSyncedSummary.isNullOrEmpty() -> {
                Text("已同步参数：${cfg.lastAutoSyncedSummary}", color = DashColors.TextSecondary, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun ThemeSelectorCard(selected: DashboardTheme, onSelect: (DashboardTheme) -> Unit) {
    val themes = DashboardTheme.entries
    DashCard {
        Text("仪表 UI 主题", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            themes.chunked(2).forEach { row ->
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    row.forEach { theme ->
                        val isSel = theme == selected
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelect(theme) },
                            color = if (isSel) DashColors.CyanMuted else Color(0x0AFFFFFF),
                            border = BorderStroke(1.2.dp, if (isSel) DashColors.Cyan else DashColors.CardBorder),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    theme.displayName,
                                    color = if (isSel) DashColors.Cyan else Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 13.5.sp
                                )
                                Text(
                                    theme.shortTag,
                                    color = if (isSel) DashColors.Cyan.copy(alpha = 0.85f) else DashColors.TextSecondary,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                    if (row.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HttpPreviewCard(
    state: DashboardUiState,
    onToggle: () -> Unit,
    onCopyUrl: () -> Unit,
    onOpenLocal: () -> Unit
) {
    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Language, null, tint = DashColors.Cyan, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("网页实时预览与日志", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, modifier = Modifier.weight(1f))
            Switch(
                checked = state.isPreviewServerRunning,
                onCheckedChange = { onToggle() },
                colors = SwitchDefaults.colors(checkedThumbColor = Color.Black, checkedTrackColor = DashColors.Cyan)
            )
        }
        if (state.isPreviewServerRunning) {
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    state.httpPreviewUrl,
                    color = DashColors.Cyan,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.5.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(onClick = onCopyUrl, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("复制", fontSize = 12.sp)
                }
                OutlinedButton(onClick = onOpenLocal, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                    Text("本机打开", fontSize = 12.sp)
                }
            }
            Text(
                "浏览器打开可实时预览画面、切换主题、保存截图与下载完整日志。",
                color = DashColors.TextSecondary,
                fontSize = 11.5.sp
            )
        }
    }
}

@Composable
private fun QuickActionsCard(
    isDemoMode: Boolean,
    onDemoChanged: (Boolean) -> Unit,
    onOpenBattery: () -> Unit,
    onOpenBle: () -> Unit,
    onResetTrip: () -> Unit
) {
    DashCard {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.weight(1f)) {
                Text("模拟骑行模式（演示用）", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                Text("关闭后优先使用车辆蓝牙数据，未连蓝牙时自动改用手机测速", color = DashColors.TextSecondary, fontSize = 12.sp)
            }
            Switch(
                checked = isDemoMode,
                onCheckedChange = onDemoChanged,
                colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = DashColors.Purple)
            )
        }
        Spacer(Modifier.height(10.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onOpenBattery, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                Text("电量电压", color = DashColors.Green, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            OutlinedButton(onClick = onOpenBle, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                Icon(Icons.Default.Bluetooth, null, tint = DashColors.Cyan, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("蓝牙配置", color = DashColors.Cyan, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onResetTrip, modifier = Modifier.weight(1f), contentPadding = PaddingValues(vertical = 8.dp)) {
                Icon(Icons.Default.Refresh, null, tint = DashColors.Amber, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("清零", color = DashColors.Amber, fontSize = 12.sp)
            }
        }
    }
}

@Composable
private fun LogsCard(
    logs: List<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onExportFile: () -> Unit,
    onCopyAll: () -> Unit,
    onClear: () -> Unit
) {
    DashCard {
        Row(
            modifier = Modifier.fillMaxWidth().clickable { onToggleExpand() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "诊断日志与导出（${logs.size} 条）",
                color = Color.White,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
            Icon(if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore, null, tint = Color.White)
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = onExportFile,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = Color.Black),
                contentPadding = PaddingValues(vertical = 6.dp)
            ) {
                Icon(Icons.Default.Share, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("导出日志 (.txt)", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            OutlinedButton(onClick = onCopyAll, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                Icon(Icons.Default.ContentCopy, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text("复制", fontSize = 12.sp)
            }
            OutlinedButton(onClick = onClear, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)) {
                Icon(Icons.Default.Delete, null, tint = DashColors.Red, modifier = Modifier.size(15.dp))
            }
        }

        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .padding(top = 10.dp)
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0x99000000))
                    .verticalScroll(rememberScrollState())
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                val tail = if (logs.size > 120) logs.takeLast(120) else logs
                if (tail.isEmpty()) {
                    Text("暂无诊断日志", color = DashColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                } else {
                    tail.forEach { line ->
                        Text(line, color = Color(0xDDF1F5F9), fontSize = 11.sp, fontFamily = FontFamily.Monospace, lineHeight = 15.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun UpdateNotificationBanner(
    release: AppReleaseInfo,
    onOpenReleasePage: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = DashColors.Cyan.copy(alpha = 0.14f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = null,
                tint = DashColors.Cyan,
                modifier = Modifier.size(20.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "发现新版本 ${release.tagName}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )
                Text(
                    "当前 v${BuildConfig.VERSION_NAME} · 前往 GitHub 页面下载更新",
                    color = DashColors.TextSecondary,
                    fontSize = 11.5.sp
                )
            }
            Button(
                onClick = onOpenReleasePage,
                shape = RoundedCornerShape(9.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DashColors.Cyan,
                    contentColor = Color.Black
                )
            ) {
                Text("前往下载", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "关闭更新提示",
                    tint = DashColors.TextSecondary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

@Composable
private fun WelcomeNoticeDialog(
    onConfirm: () -> Unit
) {
    val steps = remember {
        listOf(
            Triple("1", "连接仪表 Wi-Fi", "手机先连接九号仪表 Wi-Fi（也可先建立 Wi-Fi Direct 直连）。"),
            Triple("2", "先打开 NinebotDash", "保持官方「九号出行」处于完全关闭状态，先打开本 App。"),
            Triple("3", "打开九号出行进投屏", "再打开「九号出行」进入仪表投屏，等待仪表屏幕出现画面。"),
            Triple("4", "划掉九号出行并投屏", "仪表出画后，立即在后台彻底划掉「九号出行」，切回本 App 点击「开始投屏」。")
        )
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            color = DashColors.CardSurface,
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, DashColors.Cyan.copy(alpha = 0.4f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        Icons.Default.VerifiedUser,
                        contentDescription = null,
                        tint = DashColors.Cyan,
                        modifier = Modifier.size(26.dp)
                    )
                    Column {
                        Text(
                            "欢迎使用 NinebotDash",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp
                        )
                        Text(
                            "开源免费 · 首次使用提示",
                            color = DashColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }

                Surface(
                    color = DashColors.Amber.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.48f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Default.Warning,
                                contentDescription = null,
                                tint = DashColors.Amber,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                "免费声明 · 谨防被骗",
                                color = DashColors.Amber,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            )
                        }
                        Text(
                            "本软件完全免费开源，不收取任何费用！如您通过付费购买或他人倒卖渠道获取，请提高警惕谨防被骗。",
                            color = Color.White.copy(alpha = 0.92f),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Text(
                    "推荐投屏步骤",
                    color = DashColors.Cyan,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp
                )

                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    steps.forEach { (num, title, detail) ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Box(
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(DashColors.Cyan),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    num,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    title,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    detail,
                                    color = DashColors.TextSecondary,
                                    fontSize = 12.sp,
                                    lineHeight = 17.sp
                                )
                            }
                        }
                    }
                }

                Text(
                    "提示：模拟骑行模式默认已关闭，如需在家预览仪表效果可在首页手动开启。",
                    color = DashColors.TextSecondary,
                    fontSize = 11.5.sp,
                    lineHeight = 16.sp
                )

                Button(
                    onClick = onConfirm,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DashColors.Cyan,
                        contentColor = Color.Black
                    )
                ) {
                    Text("我已知晓，开始使用", fontWeight = FontWeight.Bold, fontSize = 14.5.sp)
                }
            }
        }
    }
}

@Composable
internal fun DashCard(content: @Composable () -> Unit) {
    Surface(
        color = DashColors.CardSurface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DashColors.CardBorder)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            content()
        }
    }
}
