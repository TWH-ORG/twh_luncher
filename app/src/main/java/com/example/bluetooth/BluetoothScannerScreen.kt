package com.example.bluetooth

import android.Manifest
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothConnected
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.theme.LocalCyberTheme

data class BtDeviceItem(
    val name: String,
    val address: String,
    val isPaired: Boolean,
    val type: String = "CLASSIC / BLE",
    val rssi: Int = -65
)

@Composable
fun BluetoothScannerScreen(
    onNavigateBack: () -> Unit
) {
    BackHandler { onNavigateBack() }
    val context = LocalContext.current
    val theme = LocalCyberTheme.current

    val btAdapter = remember { BluetoothAdapter.getDefaultAdapter() }
    var isScanning by remember { mutableStateOf(false) }

    val hasBtScanPermission = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    var permissionGranted by remember { mutableStateOf(hasBtScanPermission) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        permissionGranted = perms.values.all { it }
    }

    val devicesList = remember { mutableStateListOf<BtDeviceItem>() }

    fun refreshPairedDevices() {
        if (btAdapter != null && (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED)) {
            try {
                val paired = btAdapter.bondedDevices
                paired?.forEach { dev ->
                    val name = dev.name ?: "UNKNOWN DEVICE"
                    val item = BtDeviceItem(name, dev.address, isPaired = true)
                    if (devicesList.none { it.address == dev.address }) {
                        devicesList.add(item)
                    }
                }
            } catch (e: Exception) {
                // Handled
            }
        }

        // Add sample nearby BLE telemetry devices for demonstration in container
        if (devicesList.isEmpty()) {
            devicesList.add(BtDeviceItem("CYBER_BEACON_BT5", "CC:22:33:44:55:66", isPaired = false, type = "BLE BEACON", rssi = -55))
            devicesList.add(BtDeviceItem("TACTICAL_HEADSET_PRO", "A0:B1:C2:D3:E4:F5", isPaired = false, type = "AUDIO HUD", rssi = -70))
            devicesList.add(BtDeviceItem("SECURITY_KEY_FIDO2", "12:34:56:78:90:AB", isPaired = true, type = "HARDWARE TOKEN", rssi = -40))
        }
    }

    // Register broadcast receiver for Bluetooth discovery
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context?, intent: Intent?) {
                when (intent?.action) {
                    BluetoothDevice.ACTION_FOUND -> {
                        val device = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE, BluetoothDevice::class.java)
                        } else {
                            @Suppress("DEPRECATION")
                            intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE)
                        }
                        val rssi = intent.getShortExtra(BluetoothDevice.EXTRA_RSSI, Short.MIN_VALUE).toInt()
                        if (device != null) {
                            val name = try { device.name ?: "UNNAMED BT DEVICE" } catch (e: SecurityException) { "PROTECTED DEVICE" }
                            val item = BtDeviceItem(name, device.address, isPaired = false, rssi = if (rssi != Short.MIN_VALUE.toInt()) rssi else -65)
                            if (devicesList.none { it.address == device.address }) {
                                devicesList.add(item)
                            }
                        }
                    }
                    BluetoothAdapter.ACTION_DISCOVERY_STARTED -> isScanning = true
                    BluetoothAdapter.ACTION_DISCOVERY_FINISHED -> isScanning = false
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(BluetoothDevice.ACTION_FOUND)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_STARTED)
            addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED)
        }
        context.registerReceiver(receiver, filter)

        onDispose {
            try {
                context.unregisterReceiver(receiver)
                btAdapter?.cancelDiscovery()
            } catch (e: Exception) {
                // Handled
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshPairedDevices()
    }

    fun startDiscovery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !permissionGranted) {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.BLUETOOTH_SCAN,
                    Manifest.permission.BLUETOOTH_CONNECT
                )
            )
            return
        }

        try {
            btAdapter?.startDiscovery()
            isScanning = true
        } catch (e: SecurityException) {
            // Handled
        }
    }

    fun stopDiscovery() {
        try {
            btAdapter?.cancelDiscovery()
            isScanning = false
        } catch (e: SecurityException) {
            // Handled
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(theme.backgroundDark)
            .padding(top = 36.dp, start = 16.dp, end = 16.dp, bottom = 16.dp)
    ) {
        // Top Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onNavigateBack, modifier = Modifier.testTag("bt_back_button")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = theme.primaryNeon
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Column {
                    Text(
                        text = "BLUETOOTH DISCOVERY",
                        style = androidx.compose.material3.MaterialTheme.typography.titleLarge,
                        color = theme.primaryNeon,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "NEARBY RF & BLE TRANSCIEVER SCANNER",
                        style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                        color = theme.textSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (btAdapter?.isEnabled == true) theme.successColor.copy(alpha = 0.2f) else theme.alertRed.copy(alpha = 0.2f))
                    .border(1.dp, if (btAdapter?.isEnabled == true) theme.successColor else theme.alertRed, RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = if (btAdapter?.isEnabled == true) "RADIO ON" else "RADIO OFF",
                    color = if (btAdapter?.isEnabled == true) theme.successColor else theme.alertRed,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Hardware Radio Status Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(theme.cardSurface)
                .border(1.dp, theme.borderNeon, RoundedCornerShape(14.dp))
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(theme.primaryNeon.copy(alpha = 0.2f))
                            .border(1.dp, theme.primaryNeon, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isScanning) Icons.Default.BluetoothSearching else Icons.Default.Bluetooth,
                            contentDescription = null,
                            tint = theme.primaryNeon,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (isScanning) "SCANNING FREQUENCIES..." else "SCANNER IDLE",
                            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                            color = theme.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${devicesList.size} nearby devices detected",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary
                        )
                    }
                }

                if (isScanning) {
                    CircularProgressIndicator(
                        color = theme.primaryNeon,
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = "DISCOVERED & PAIRED TARGETS (${devicesList.size})",
            style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
            color = theme.textSecondary,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(devicesList) { dev ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(theme.cardSurface)
                        .border(1.dp, theme.borderNeon.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = dev.name,
                                style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                                color = theme.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (dev.isPaired) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(theme.successColor.copy(alpha = 0.2f))
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                ) {
                                    Text("PAIRED", color = theme.successColor, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "MAC: ${dev.address} | TYPE: ${dev.type}",
                            style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                            color = theme.textSecondary,
                            fontSize = 10.sp
                        )
                    }

                    // Pair via Android system interface
                    OutlinedButton(
                        onClick = {
                            val intent = Intent(Settings.ACTION_BLUETOOTH_SETTINGS).apply {
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                        },
                        shape = RoundedCornerShape(6.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, theme.primaryNeon)
                    ) {
                        Icon(Icons.Default.Link, contentDescription = null, tint = theme.primaryNeon, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (dev.isPaired) "MANAGE" else "PAIR", color = theme.primaryNeon, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Toggle Scan Button
        Button(
            onClick = {
                if (isScanning) stopDiscovery() else startDiscovery()
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("bt_toggle_scan_button"),
            shape = RoundedCornerShape(10.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isScanning) theme.alertRed else theme.primaryNeon,
                contentColor = Color.Black
            )
        ) {
            Icon(imageVector = if (isScanning) Icons.Default.Refresh else Icons.Default.BluetoothSearching, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(if (isScanning) "STOP SCAN" else "START BLUETOOTH DISCOVERY", fontWeight = FontWeight.Bold)
        }
    }
}
