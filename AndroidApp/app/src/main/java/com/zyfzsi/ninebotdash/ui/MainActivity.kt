package com.zyfzsi.ninebotdash.ui

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.view.WindowManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.zyfzsi.ninebotdash.ble.AndroidBleTransport
import com.zyfzsi.ninebotdash.service.DashboardRuntime
import com.zyfzsi.ninebotdash.stream.NinebotP2pManager

class MainActivity : ComponentActivity() {

    private lateinit var runtime: DashboardRuntime

    /** 前台定位刚授予时，标记需要在回调里继续申请后台定位 */
    private var pendingBackgroundLocation = false
    private var lastBackgroundLocationState: Boolean? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        runtime.onPermissionsUpdated()
        val denied = results.filterValues { !it }.keys
        if (denied.isNotEmpty()) {
            runtime.appendLog("部分权限未授予：${denied.joinToString()}", "SYS")
        }
        if (pendingBackgroundLocation) {
            pendingBackgroundLocation = false
            if (hasForegroundLocation()) requestBackgroundLocationPermission()
        }
    }

    private val backgroundLocationLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        runtime.onPermissionsUpdated()
        if (granted) {
            runtime.appendLog("已获得后台定位权限（始终允许），锁屏后测速可持续", "GPS")
        } else {
            runtime.appendLog("未获得「始终允许」定位权限，锁屏后测速可能中断", "GPS")
            Toast.makeText(
                this,
                "锁屏测速需要「始终允许」定位权限，可稍后在设置页开启",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        runtime = DashboardRuntime.get(this)

        setContent {
            NinebotDashTheme {
                val state by runtime.uiState.collectAsState()
                LaunchedEffect(state.isStreamingToNinebot) {
                    if (state.isStreamingToNinebot) {
                        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    } else {
                        window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
                    }
                }

                MainScreen(
                    runtime = runtime,
                    onRequestP2pPermissions = { requestP2pPermissions() },
                    onRequestBlePermissions = { requestBlePermissions() },
                    onRequestLocationPermissions = { requestLocationAndNotificationPermissions() },
                    onRequestBackgroundLocation = { requestBackgroundLocationPermission() },
                    onCopyText = { label, text -> copyToClipboard(label, text) },
                    onOpenUrl = { url -> openUrl(url) },
                    onShareLogsFile = { shareDiagnosticLogFile() },
                    onOpenBatteryOptimization = { openBatterySettings() }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (!::runtime.isInitialized) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) return
        if (!hasForegroundLocation()) return
        val granted = hasBackgroundLocation()
        if (lastBackgroundLocationState == granted) return
        lastBackgroundLocationState = granted
        runtime.appendLog(
            if (granted) {
                "定位权限：始终允许，锁屏后测速可持续"
            } else {
                "定位权限：仅使用中，锁屏后测速可能中断（建议在设置页改为「始终允许」）"
            },
            "GPS"
        )
    }

    override fun onStart() {
        super.onStart()
        runtime.setAppForeground(true)
    }

    override fun onStop() {
        super.onStop()
        runtime.setAppForeground(false)
    }

    private fun requestP2pPermissions() {
        val perms = buildList {
            addAll(NinebotP2pManager.requiredPermissions())
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.distinct().toTypedArray()
        permissionLauncher.launch(perms)
    }

    private fun requestBlePermissions() {
        permissionLauncher.launch(AndroidBleTransport.requiredPermissions())
    }

    private fun requestLocationAndNotificationPermissions() {
        if (hasForegroundLocation()) {
            // 前台定位已授予：直接补齐后台定位（「始终允许」）
            requestBackgroundLocationPermission()
            return
        }
        val perms = buildList {
            add(Manifest.permission.ACCESS_FINE_LOCATION)
            add(Manifest.permission.ACCESS_COARSE_LOCATION)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                add(Manifest.permission.POST_NOTIFICATIONS)
            }
        }.toTypedArray()
        pendingBackgroundLocation = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !hasBackgroundLocation()
        permissionLauncher.launch(perms)
    }

    private fun hasForegroundLocation(): Boolean =
        ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    private fun hasBackgroundLocation(): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.Q ||
            ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /**
     * 申请后台定位（对应系统里的「始终允许」）。
     *
     * - Android 10（API 29）：权限弹窗本身就含「始终允许」，直接申请即可；
     * - Android 11+（API 30+）：系统弹窗不再提供该选项，必须在前台定位已授予后
     *   单独申请，并引导用户到应用权限页手动选择「始终允许」。
     *   注意：后台定位不能与前台定位放进同一次 requestPermissions，否则系统会直接忽略整批请求。
     */
    private fun requestBackgroundLocationPermission() {
        if (hasBackgroundLocation()) {
            runtime.appendLog("后台定位权限已就绪（始终允许）", "GPS")
            return
        }
        if (!hasForegroundLocation()) {
            requestLocationAndNotificationPermissions()
            return
        }
        if (Build.VERSION.SDK_INT == Build.VERSION_CODES.Q) {
            backgroundLocationLauncher.launch(Manifest.permission.ACCESS_BACKGROUND_LOCATION)
        } else {
            Toast.makeText(
                this,
                "锁屏测速需要把位置权限改为「始终允许」，即将打开应用权限设置页",
                Toast.LENGTH_LONG
            ).show()
            window.decorView.postDelayed({
                if (!isFinishing && !isDestroyed) openBackgroundLocationSettings()
            }, 600L)
        }
    }

    private fun openBackgroundLocationSettings() {
        val detail = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { startActivity(detail) }.onFailure {
            Toast.makeText(
                this,
                "无法打开系统设置，请手动进入「设置 → 应用 → 权限 → 位置信息」选择「始终允许」",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun copyToClipboard(label: String, text: String) {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        cm.setPrimaryClip(ClipData.newPlainText(label, text))
        Toast.makeText(this, "已复制$label", Toast.LENGTH_SHORT).show()
    }

    private fun openUrl(url: String) {
        runCatching {
            startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
        }.onFailure {
            Toast.makeText(this, "无法打开浏览器：$url", Toast.LENGTH_SHORT).show()
        }
    }

    private fun shareDiagnosticLogFile() {
        val file = runtime.exportDiagnosticFile() ?: run {
            Toast.makeText(this, "生成日志文件失败", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "NinebotDash Android 诊断日志")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, "导出 NinebotDash 诊断日志 (.txt)"))
    }

    private fun openBatterySettings() {
        val intent = Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)
        runCatching { startActivity(intent) }.onFailure {
            runCatching {
                startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                })
            }
        }
    }
}
