package com.zyfzsi.ninebotdash.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zyfzsi.ninebotdash.core.stream.NinebotDashboardModel
import com.zyfzsi.ninebotdash.service.DashboardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    state: DashboardUiState,
    onDismiss: () -> Unit,
    onOpenBleSettings: () -> Unit,
    onOpenControllerSettings: () -> Unit,
    onOpenBatterySettings: () -> Unit,
    onOpenNavigationSettings: () -> Unit,
    onManualTargetIpChange: (String) -> Unit,
    onDashboardModelChange: (NinebotDashboardModel) -> Unit,
    onTargetFpsChange: (Int) -> Unit,
    onKeepAliveChange: (Boolean) -> Unit,
    onAntiPreemptChange: (Boolean) -> Unit,
    onAutoCastOnP2pChange: (Boolean) -> Unit,
    onImuFusionChange: (Boolean) -> Unit,
    onGpsLagChange: (Double) -> Unit,
    onMaxScaleChange: (Double) -> Unit,
    onPreferBleChange: (Boolean) -> Unit,
    onKeepoutGuidesChange: (Boolean) -> Unit,
    onHttpPortChange: (Int) -> Unit,
    onRestartHttp: () -> Unit,
    onOpenBatteryOptimization: () -> Unit,
    onOpenBackgroundLocationSettings: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onOpenReleasesPage: () -> Unit,
    onShowWelcomeNotice: () -> Unit
) {
    var ipDraft by remember(state.manualTargetIp) { mutableStateOf(state.manualTargetIp) }
    var portDraft by remember(state.httpPort) { mutableStateOf(state.httpPort.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DashColors.BgObsidian
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("系统与投屏设置", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)

            // Amap cycling navigation shortcut
            DashCard {
                Text("高德骑行导航", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.amapKeyConfigured) {
                        "已配置 Key · ${state.navTravelMode.displayName}"
                    } else {
                        "尚未配置高德地图 Key"
                    },
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenNavigationSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("打开高德 Key / 目的地与路线设置", color = DashColors.Cyan)
                }
            }

            // Battery source & voltage simulation shortcut
            DashCard {
                Text("电量源与电压模拟", color = DashColors.Green, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(state.resolvedBattery.summaryText, color = DashColors.TextSecondary, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenBatterySettings, modifier = Modifier.fillMaxWidth()) {
                    Text("打开小哈锂电扫描 / 无计量电压模拟配置", color = DashColors.Green)
                }
            }

            // BLE shortcut
            DashCard {
                Text("九号蓝牙连接", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("优先使用车辆蓝牙数据", color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                    Switch(checked = state.preferBleTelemetry, onCheckedChange = onPreferBleChange)
                }
                OutlinedButton(onClick = onOpenBleSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("打开车辆 SN / 离线凭证与车型配置", color = DashColors.Cyan)
                }
            }

            // External Motor Controller shortcut (independent from Ninebot BLE)
            DashCard {
                Text("外接控制器", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(4.dp))
                Text(
                    if (state.externalControllerConfig.enabled) {
                        "${state.externalControllerConfig.kind.displayName} · ${state.controllerState.statusText}"
                    } else {
                        "未启用（支持与九号蓝牙同时连接）"
                    },
                    color = DashColors.TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenControllerSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("打开远驱等第三方控制器配置", color = DashColors.Cyan)
                }
            }

            // Streaming & Keep-Alive
            DashCard {
                Text("九号仪表连接与保活", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Text("仪表尺寸", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                ChipRow(
                    options = listOf(
                        NinebotDashboardModel.FIVE_INCH to "5 寸★",
                        NinebotDashboardModel.FOUR_THREE_INCH to "4.3 寸",
                        NinebotDashboardModel.SEVEN_INCH to "7 寸"
                    ),
                    selected = state.dashboardModel,
                    onSelect = onDashboardModelChange
                )
                Spacer(Modifier.height(4.dp))
                Text(state.dashboardModel.specSummary, color = DashColors.TextSecondary, fontSize = 11.5.sp)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = ipDraft,
                    onValueChange = {
                        ipDraft = it
                        onManualTargetIpChange(it)
                    },
                    label = { Text("热点模式仪表地址（默认 ${state.dashboardModel.defaultIp}）") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    when (state.dashboardModel) {
                        NinebotDashboardModel.FOUR_THREE_INCH -> "画面帧率（4.3 寸最高自动限制为 10 FPS）"
                        NinebotDashboardModel.SEVEN_INCH -> "画面帧率（7 寸最高自动限制为 25 FPS）"
                        NinebotDashboardModel.FIVE_INCH -> "画面帧率（推荐 15 FPS 低延迟）"
                    },
                    color = Color.White,
                    fontSize = 13.sp
                )
                Spacer(Modifier.height(6.dp))
                ChipRow(
                    options = listOf(12 to "12", 15 to "15★", 20 to "20", 25 to "25", 30 to "30"),
                    selected = state.targetFps,
                    onSelect = onTargetFpsChange
                )
                if (state.targetFps > 15) {
                    Spacer(Modifier.height(6.dp))
                    Surface(
                        color = DashColors.Amber.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, DashColors.Amber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            "⚠ 当前高于 15 FPS，会明显增加仪表画面与车速显示延迟，建议切回 15 FPS。",
                            color = DashColors.Amber,
                            fontSize = 11.5.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("锁屏后台保活", color = Color.White, fontSize = 13.5.sp)
                        Text("息屏装兜骑行时保持仪表画面不断连", color = DashColors.TextSecondary, fontSize = 11.5.sp)
                    }
                    Switch(checked = state.keepAliveEnabled, onCheckedChange = onKeepAliveChange)
                }
                if (state.hasEverConnectedBle) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("自动连接车辆并投屏", color = Color.White, fontSize = 13.5.sp)
                            Text(
                                if (state.hasValidBleCredentials) {
                                    "打开应用后自动连接车辆蓝牙与仪表并开启投屏（手动断开或停止后本次不再重复触发）"
                                } else {
                                    "需先在蓝牙设置页导入有效离线蓝牙凭证；开启后打开应用将自动连车并投屏"
                                },
                                color = DashColors.TextSecondary,
                                fontSize = 11.5.sp
                            )
                        }
                        Switch(checked = state.autoConnectAndCastOnP2p, onCheckedChange = onAutoCastOnP2pChange)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("防官方投屏抢屏", color = Color.White, fontSize = 13.5.sp)
                        Text("停车时保持画面持续刷新，避免后台「九号出行」抢回画面", color = DashColors.TextSecondary, fontSize = 11.5.sp)
                    }
                    Switch(checked = state.antiPreemptKeepalive, onCheckedChange = onAntiPreemptChange)
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenBatteryOptimization, modifier = Modifier.fillMaxWidth()) {
                    Text("前往系统设置关闭电池优化（防杀后台）", color = Color.White, fontSize = 12.5.sp)
                }
                Spacer(Modifier.height(8.dp))
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("定位权限：始终允许", color = Color.White, fontSize = 13.sp)
                    Text(
                        "锁屏 / 息屏后台投屏时需要后台定位读取 GPS 车速；Android 11 及以上必须在系统权限页手动选择「始终允许」，否则锁屏后测速会中断。",
                        color = DashColors.TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(onClick = onOpenBackgroundLocationSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("前往设置开启后台定位（始终允许）", color = Color.White, fontSize = 12.5.sp)
                }
            }

            // Gauge & IMU
            DashCard {
                Text("表盘与测速响应", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Text("车速灵敏度优化（推荐）", color = Color.White, fontSize = 13.5.sp, modifier = Modifier.weight(1f))
                    Switch(checked = state.imuFusionEnabled, onCheckedChange = onImuFusionChange)
                }
                if (state.imuFusionEnabled) {
                    Spacer(Modifier.height(6.dp))
                    Text("加速跟手度", color = DashColors.TextSecondary, fontSize = 12.sp)
                    Spacer(Modifier.height(4.dp))
                    ChipRow(
                        options = listOf(0.8 to "轻度 0.8s", 1.4 to "标准 1.4s", 2.0 to "激进 2.0s"),
                        selected = state.gpsLagCompensationSec,
                        onSelect = onGpsLagChange
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("速度表满刻度 (km/h)", color = Color.White, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                ChipRow(
                    options = listOf(60.0 to "60", 80.0 to "80", 100.0 to "100", 120.0 to "120"),
                    selected = state.maxScaleKmh,
                    onSelect = onMaxScaleChange
                )
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("显示仪表遮挡区参考框", color = Color.White, fontSize = 13.5.sp)
                        Text("用于核对顶部和右上角原生状态栏避让区域", color = DashColors.TextSecondary, fontSize = 11.5.sp)
                    }
                    Switch(checked = state.drawKeepoutGuides, onCheckedChange = onKeepoutGuidesChange)
                }
            }

            // HTTP & About
            DashCard {
                Text("网页预览与关于", color = DashColors.Cyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    OutlinedTextField(
                        value = portDraft,
                        onValueChange = { portDraft = it.filter { ch -> ch.isDigit() } },
                        label = { Text("服务端口") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            portDraft.toIntOrNull()?.let { onHttpPortChange(it) }
                            onRestartHttp()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = DashColors.Cyan, contentColor = Color.Black)
                    ) {
                        Text("应用重启", fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text("版本：NinebotDash Android ${state.appVersionLabel}", color = DashColors.TextSecondary, fontSize = 12.5.sp)
                Text("更新状态：${state.updateCheck.statusText}", color = if (state.updateCheck.isUpdateAvailable) DashColors.Cyan else DashColors.TextSecondary, fontSize = 12.5.sp)
                Text("本机地址：${state.localIp}", color = DashColors.TextSecondary, fontSize = 12.5.sp, fontFamily = FontFamily.Monospace)
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCheckForUpdates,
                        enabled = !state.updateCheck.isChecking,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (state.updateCheck.isChecking) "正在检测…" else "检查更新",
                            color = DashColors.Cyan,
                            fontSize = 12.5.sp
                        )
                    }
                    OutlinedButton(
                        onClick = onOpenReleasesPage,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            if (state.updateCheck.isUpdateAvailable) "前往 GitHub 下载" else "GitHub 发布页",
                            color = Color.White,
                            fontSize = 12.5.sp
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                OutlinedButton(
                    onClick = onShowWelcomeNotice,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("查看免费声明与使用步骤", color = Color.White, fontSize = 12.5.sp)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
internal fun <T> ChipRow(
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit
) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        options.forEach { (value, label) ->
            val isSel = value == selected
            Surface(
                modifier = Modifier.weight(1f),
                onClick = { onSelect(value) },
                color = if (isSel) DashColors.CyanMuted else Color(0x0AFFFFFF),
                border = BorderStroke(1.dp, if (isSel) DashColors.Cyan else DashColors.CardBorder),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    label,
                    color = if (isSel) DashColors.Cyan else Color.White,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 4.dp),
                    maxLines = 1
                )
            }
        }
    }
}
