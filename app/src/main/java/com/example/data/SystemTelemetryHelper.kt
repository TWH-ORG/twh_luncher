package com.example.data

import android.app.ActivityManager
import android.bluetooth.BluetoothAdapter
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.net.Inet4Address
import java.net.NetworkInterface
import java.text.DecimalFormat

data class BatteryTelemetry(
    val level: Int = 100,
    val isCharging: Boolean = false,
    val temperatureCelsius: Float = 28f,
    val voltageMv: Int = 4000,
    val health: String = "GOOD",
    val chargingSource: String = "BATTERY"
)

data class MemoryTelemetry(
    val totalGb: Float = 8.0f,
    val availableGb: Float = 4.0f,
    val usedGb: Float = 4.0f,
    val usagePercent: Int = 50
)

data class StorageTelemetry(
    val totalGb: Float = 128.0f,
    val availableGb: Float = 64.0f,
    val usedGb: Float = 64.0f,
    val usagePercent: Int = 50
)

data class NetworkTelemetry(
    val isConnected: Boolean = true,
    val type: String = "WI-FI",
    val ssid: String = "CYBER_NET_SECURE",
    val linkSpeedMbps: Int = 300,
    val ipAddress: String = "192.168.1.100"
)

data class SecurityTelemetry(
    val deviceModel: String = "${Build.MANUFACTURER} ${Build.MODEL}",
    val androidVersion: String = "Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})",
    val securityPatch: String = Build.VERSION.SECURITY_PATCH ?: "2026-10-01",
    val kernelInfo: String = System.getProperty("os.version") ?: "Linux 5.15",
    val selinuxMode: String = "ENFORCING",
    val cpuCores: Int = Runtime.getRuntime().availableProcessors(),
    val cpuAbi: String = Build.SUPPORTED_ABIS.firstOrNull() ?: "arm64-v8a"
)

class SystemTelemetryHelper(private val context: Context) {

    private val _batteryState = MutableStateFlow(BatteryTelemetry())
    val batteryState: StateFlow<BatteryTelemetry> = _batteryState

    private val _isTorchOn = MutableStateFlow(false)
    val isTorchOn: StateFlow<Boolean> = _isTorchOn

    private val batteryReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context?, intent: Intent?) {
            if (intent?.action == Intent.ACTION_BATTERY_CHANGED) {
                val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
                val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
                val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
                val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                        status == BatteryManager.BATTERY_STATUS_FULL
                val plugged = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, -1)
                val temp = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10.0f
                val voltage = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0)
                val healthCode = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, BatteryManager.BATTERY_HEALTH_GOOD)

                val pct = if (level >= 0 && scale > 0) (level * 100) / scale else 100
                val healthStr = when (healthCode) {
                    BatteryManager.BATTERY_HEALTH_OVERHEAT -> "OVERHEAT"
                    BatteryManager.BATTERY_HEALTH_DEAD -> "DEAD"
                    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> "OVER VOLTAGE"
                    BatteryManager.BATTERY_HEALTH_COLD -> "COLD"
                    else -> "GOOD"
                }

                val sourceStr = when (plugged) {
                    BatteryManager.BATTERY_PLUGGED_AC -> "AC CHARGER"
                    BatteryManager.BATTERY_PLUGGED_USB -> "USB PORT"
                    BatteryManager.BATTERY_PLUGGED_WIRELESS -> "WIRELESS QI"
                    else -> "BATTERY DISCHARGING"
                }

                _batteryState.value = BatteryTelemetry(
                    level = pct,
                    isCharging = isCharging,
                    temperatureCelsius = temp,
                    voltageMv = voltage,
                    health = healthStr,
                    chargingSource = sourceStr
                )
            }
        }
    }

    init {
        val filter = IntentFilter(Intent.ACTION_BATTERY_CHANGED)
        context.registerReceiver(batteryReceiver, filter)
    }

    fun unregister() {
        try {
            context.unregisterReceiver(batteryReceiver)
        } catch (e: Exception) {
            // Ignored
        }
    }

    fun getMemoryTelemetry(): MemoryTelemetry {
        val actManager = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        if (actManager != null) {
            actManager.getMemoryInfo(memInfo)
            val total = memInfo.totalMem / (1024f * 1024f * 1024f)
            val avail = memInfo.availMem / (1024f * 1024f * 1024f)
            val used = total - avail
            val pct = ((used / total) * 100).toInt().coerceIn(0, 100)
            return MemoryTelemetry(
                totalGb = round(total),
                availableGb = round(avail),
                usedGb = round(used),
                usagePercent = pct
            )
        }
        return MemoryTelemetry()
    }

    fun getStorageTelemetry(): StorageTelemetry {
        return try {
            val stat = StatFs(Environment.getDataDirectory().path)
            val blockSize = stat.blockSizeLong
            val totalBlocks = stat.blockCountLong
            val availBlocks = stat.availableBlocksLong

            val total = (totalBlocks * blockSize) / (1024f * 1024f * 1024f)
            val avail = (availBlocks * blockSize) / (1024f * 1024f * 1024f)
            val used = total - avail
            val pct = if (total > 0) ((used / total) * 100).toInt().coerceIn(0, 100) else 50
            StorageTelemetry(
                totalGb = round(total),
                availableGb = round(avail),
                usedGb = round(used),
                usagePercent = pct
            )
        } catch (e: Exception) {
            StorageTelemetry()
        }
    }

    fun getNetworkTelemetry(): NetworkTelemetry {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

        val activeNetwork = cm?.activeNetwork
        val caps = cm?.getNetworkCapabilities(activeNetwork)
        val isConnected = caps != null && (
                caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) ||
                caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
        )

        val type = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "WI-FI"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "CELLULAR 5G/LTE"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true -> "ETHERNET"
            else -> "DISCONNECTED"
        }

        var ssid = "OFFLINE"
        var linkSpeed = 0
        if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true && wm != null) {
            try {
                val wifiInfo = wm.connectionInfo
                val rawSsid = wifiInfo.ssid?.replace("\"", "") ?: "UNKNOWN"
                ssid = if (rawSsid != "<unknown ssid>") rawSsid else "PROTECTED_AP"
                linkSpeed = wifiInfo.linkSpeed
            } catch (e: Exception) {
                ssid = "SECURE_WIFI"
            }
        } else if (caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true) {
            ssid = "CELLULAR_DATA"
            linkSpeed = 150
        }

        val ip = getLocalIpAddress()

        return NetworkTelemetry(
            isConnected = isConnected,
            type = type,
            ssid = ssid,
            linkSpeedMbps = if (linkSpeed > 0) linkSpeed else 100,
            ipAddress = ip
        )
    }

    private fun getLocalIpAddress(): String {
        try {
            val interfaces = NetworkInterface.getNetworkInterfaces()
            while (interfaces.hasMoreElements()) {
                val iface = interfaces.nextElement()
                val addresses = iface.inetAddresses
                while (addresses.hasMoreElements()) {
                    val addr = addresses.nextElement()
                    if (!addr.isLoopbackAddress && addr is Inet4Address) {
                        return addr.hostAddress ?: "127.0.0.1"
                    }
                }
            }
        } catch (e: Exception) {
            // Fallback
        }
        return "127.0.0.1"
    }

    fun isBluetoothEnabled(): Boolean {
        return try {
            val adapter = BluetoothAdapter.getDefaultAdapter()
            adapter?.isEnabled == true
        } catch (e: Exception) {
            false
        }
    }

    fun toggleFlashlight(): Boolean {
        val camManager = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        if (camManager != null) {
            try {
                val cameraId = camManager.cameraIdList.firstOrNull { id ->
                    val characteristics = camManager.getCameraCharacteristics(id)
                    characteristics.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
                }
                if (cameraId != null) {
                    val nextState = !_isTorchOn.value
                    camManager.setTorchMode(cameraId, nextState)
                    _isTorchOn.value = nextState
                    return nextState
                }
            } catch (e: Exception) {
                // Flashlight unavailable
            }
        }
        return false
    }

    fun getSecurityTelemetry(): SecurityTelemetry {
        return SecurityTelemetry()
    }

    private fun round(value: Float): Float {
        val df = DecimalFormat("#.#")
        return try {
            df.format(value).toFloat()
        } catch (e: Exception) {
            value
        }
    }
}
