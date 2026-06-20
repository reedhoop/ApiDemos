/*
 * Copyright 2025 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.example.android.apis.app

import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.usb.UsbConstants
import android.hardware.usb.UsbDevice
import android.hardware.usb.UsbManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.Usb
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import com.example.android.apis.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Demonstrates USB Host and Accessory APIs.
 *
 * Realistic scenario: A "USB Device Manager" app that detects and communicates with USB devices.
 *
 * Key APIs demonstrated:
 * - [UsbManager.getDeviceList] for enumerating connected USB devices
 * - [UsbDevice] interface and endpoint enumeration
 * - BroadcastReceiver for USB device attached/detached events
 * - Permission request flow with [UsbManager.requestPermission]
 * - USB Host vs USB Accessory mode comparison
 */
class UsbHostDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            UsbHostDemoScreen(onBack = { finish() })
        }
    }
}

// ── Data Models ────────────────────────────────────────────────────────

data class UsbDeviceInfo(
    val deviceName: String,
    val vendorId: Int,
    val productId: Int,
    val interfaceCount: Int,
    val interfaces: List<UsbInterfaceInfo>,
    val deviceClass: Int,
    val deviceSubclass: Int,
)

data class UsbInterfaceInfo(
    val id: Int,
    val name: String?,
    val interfaceClass: Int,
    val endpointCount: Int,
    val endpoints: List<UsbEndpointInfo>,
)

data class UsbEndpointInfo(
    val address: Int,
    val direction: String,
    val type: String,
    val maxPacketSize: Int,
)

data class UsbEvent(
    val type: String, // "ATTACHED" or "DETACHED"
    val deviceName: String,
    val timestamp: Long,
)

// ── USB Helpers ────────────────────────────────────────────────────────

fun getUsbClassName(cls: Int): String = when (cls) {
    UsbConstants.USB_CLASS_AUDIO -> "Audio"
    UsbConstants.USB_CLASS_CDC_DATA -> "CDC Data"
    UsbConstants.USB_CLASS_COMM -> "Communication"
    UsbConstants.USB_CLASS_HID -> "HID (Human Interface)"
    UsbConstants.USB_CLASS_PHYSICA -> "Physical"
    UsbConstants.USB_CLASS_PRINTER -> "Printer"
    UsbConstants.USB_CLASS_STILL_IMAGE -> "Still Image"
    UsbConstants.USB_CLASS_MASS_STORAGE -> "Mass Storage"
    UsbConstants.USB_CLASS_HUB -> "Hub"
    UsbConstants.USB_CLASS_WIRELESS_CONTROLLER -> "Wireless Controller"
    0 -> "Per-interface defined"
    else -> "Class #$cls"
}

fun getEndpointDirection(address: Int): String =
    if (address and 0x80 != 0) "IN (Device→Host)" else "OUT (Host→Device)"

fun getEndpointType(type: Int): String = when (type) {
    0 -> "Control"
    1 -> "Isochronous"
    2 -> "Bulk"
    3 -> "Interrupt"
    else -> "Unknown"
}

fun UsbDevice.toDeviceInfo(): UsbDeviceInfo {
    val interfaces = (0 until interfaceCount).map { i ->
        val iface = getInterface(i)
        UsbInterfaceInfo(
            id = iface.id,
            name = iface.name,
            interfaceClass = iface.interfaceClass,
            endpointCount = iface.endpointCount,
            endpoints = (0 until iface.endpointCount).map { j ->
                val ep = iface.getEndpoint(j)
                UsbEndpointInfo(
                    address = ep.address,
                    direction = getEndpointDirection(ep.address),
                    type = getEndpointType(ep.type),
                    maxPacketSize = ep.maxPacketSize,
                )
            },
        )
    }
    return UsbDeviceInfo(
        deviceName = deviceName,
        vendorId = vendorId,
        productId = productId,
        interfaceCount = interfaceCount,
        interfaces = interfaces,
        deviceClass = deviceClass,
        deviceSubclass = deviceSubclass,
    )
}

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsbHostDemoScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_usb_host_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(stringResource(R.string.app_usb_tab_devices)) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(stringResource(R.string.app_usb_tab_monitor)) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(stringResource(R.string.app_usb_tab_reference)) })
            }

            when (selectedTab) {
                0 -> UsbDevicesTab()
                1 -> UsbMonitorTab()
                2 -> UsbReferenceTab()
            }
        }
    }
}

// ── Devices Tab ────────────────────────────────────────────────────────

@Composable
fun UsbDevicesTab() {
    val context = LocalContext.current
    val usbManager = remember { context.getSystemService(Context.USB_SERVICE) as UsbManager }

    val devices = remember {
        usbManager.deviceList.values.map { it.toDeviceInfo() }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_usb_connected_devices), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_usb_device_count, devices.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        if (devices.isEmpty()) {
            item {
                Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(24.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(Icons.Filled.Usb, contentDescription = null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(stringResource(R.string.app_usb_no_devices), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(stringResource(R.string.app_usb_connect_device_hint), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        items(devices) { device ->
            UsbDeviceCard(device, context)
        }
    }
}

@Composable
fun UsbDeviceCard(device: UsbDeviceInfo, context: Context) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Usb, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.deviceName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(getUsbClassName(device.deviceClass), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(onClick = { expanded = !expanded }) {
                    Text(if (expanded) stringResource(R.string.app_usb_hide) else stringResource(R.string.app_usb_details))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                UsbDetail(stringResource(R.string.app_usb_vendor_id), "0x${device.vendorId.toString(16).uppercase()}")
                UsbDetail(stringResource(R.string.app_usb_product_id), "0x${device.productId.toString(16).uppercase()}")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                UsbDetail(stringResource(R.string.app_usb_interfaces), "${device.interfaceCount}")
                UsbDetail(stringResource(R.string.app_usb_class), getUsbClassName(device.deviceClass))
            }

            if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                device.interfaces.forEach { iface ->
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                stringResource(R.string.app_usb_interface_label, iface.id) + iface.name?.let { " — $it" }.orEmpty(),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                stringResource(R.string.app_usb_interface_class_endpoints, getUsbClassName(iface.interfaceClass), iface.endpointCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            iface.endpoints.forEach { ep ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        "${ep.direction}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = FontFamily.Monospace,
                                    )
                                    Text(
                                        "${ep.type} • ${ep.maxPacketSize}B",
                                        style = MaterialTheme.typography.bodySmall,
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
}

@Composable
fun RowScope.UsbDetail(label: String, value: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
    }
}

// ── Monitor Tab ────────────────────────────────────────────────────────

@Composable
fun UsbMonitorTab() {
    val context = LocalContext.current
    val events = remember { mutableStateListOf<UsbEvent>() }

    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                when (intent.action) {
                    UsbManager.ACTION_USB_DEVICE_ATTACHED -> {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        if (device != null) {
                            events.add(0, UsbEvent("ATTACHED", device.deviceName, System.currentTimeMillis()))
                        }
                    }
                    UsbManager.ACTION_USB_DEVICE_DETACHED -> {
                        val device = intent.getParcelableExtra<UsbDevice>(UsbManager.EXTRA_DEVICE)
                        if (device != null) {
                            events.add(0, UsbEvent("DETACHED", device.deviceName, System.currentTimeMillis()))
                        }
                    }
                }
            }
        }

        val filter = IntentFilter().apply {
            addAction(UsbManager.ACTION_USB_DEVICE_ATTACHED)
            addAction(UsbManager.ACTION_USB_DEVICE_DETACHED)
        }
        context.registerReceiver(receiver, filter)

        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_usb_monitor_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_usb_monitor_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Cable, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.app_usb_listening), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (events.isEmpty()) {
                        Text(
                            stringResource(R.string.app_usb_no_events),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        events.take(20).forEach { event ->
                            val isAttached = event.type == "ATTACHED"
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Card(
                                    shape = RoundedCornerShape(4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isAttached) Color(0xFF4CAF50).copy(alpha = 0.15f)
                                        else Color(0xFFF44336).copy(alpha = 0.15f)
                                    ),
                                ) {
                                    Text(
                                        event.type,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isAttached) Color(0xFF4CAF50) else Color(0xFFF44336),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(event.deviceName, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_permission_flow), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.app_usb_permission_desc),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    ) {
                        Text(
                            """// 1. Create a PendingIntent for the result
val permissionIntent = PendingIntent.getBroadcast(
    context, 0,
    Intent(ACTION_USB_PERMISSION),
    PendingIntent.FLAG_IMMUTABLE
)

// 2. Request permission
usbManager.requestPermission(
    device, permissionIntent
)

// 3. Handle result in BroadcastReceiver
when (intent.action) {
    ACTION_USB_PERMISSION -> {
        val granted = intent.getBooleanExtra(
            UsbManager.EXTRA_PERMISSION_GRANTED,
            false
        )
        if (granted) {
            // Open connection
            val connection =
                usbManager.openDevice(device)
        }
    }
}""",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = Color(0xFFD4D4D4),
                        )
                    }
                }
            }
        }
    }
}

// ── Reference Tab ──────────────────────────────────────────────────────

@Composable
fun UsbReferenceTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_usb_host_vs_accessory), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_host_mode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFF2196F3))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.app_usb_host_mode_desc),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.app_usb_key_apis), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("• UsbManager.getDeviceList() — enumerate devices", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbDevice — represents a connected device", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbInterface — functional grouping of endpoints", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbEndpoint — communication channel", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbDeviceConnection — data transfer", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_accessory_mode), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = Color(0xFFFF9800))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.app_usb_accessory_mode_desc),
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.app_usb_key_apis), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Text("• UsbManager.getAccessoryList() — enumerate accessories", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbAccessory — represents an accessory", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                    Text("• UsbManager.openAccessory() — establish connection", style = MaterialTheme.typography.bodySmall) // Demo: API reference
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_data_transfer_patterns), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))

                    TransferTypeCard(stringResource(R.string.app_usb_bulk_transfer), stringResource(R.string.app_usb_bulk_transfer_desc), "bulkTransfer()") // Demo: API method
                    Spacer(modifier = Modifier.height(4.dp))
                    TransferTypeCard(stringResource(R.string.app_usb_control_transfer), stringResource(R.string.app_usb_control_transfer_desc), "controlTransfer()") // Demo: API method
                    Spacer(modifier = Modifier.height(4.dp))
                    TransferTypeCard(stringResource(R.string.app_usb_interrupt_transfer), stringResource(R.string.app_usb_interrupt_transfer_desc), "bulkTransfer() with interrupt endpoint") // Demo: API method
                    Spacer(modifier = Modifier.height(4.dp))
                    TransferTypeCard(stringResource(R.string.app_usb_isochronous_transfer), stringResource(R.string.app_usb_isochronous_transfer_desc), "Not directly supported in Android API") // Demo: API note
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_complete_code), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    ) {
                        Text(
                            """// Enumerate devices
val usbManager = getSystemService(
    Context.USB_SERVICE
) as UsbManager
val deviceList = usbManager.deviceList

// Find target device
val device = deviceList.values.find {
    it.vendorId == MY_VENDOR_ID &&
    it.productId == MY_PRODUCT_ID
}

// Request permission
val pendingIntent = PendingIntent.getBroadcast(
    context, 0,
    Intent(ACTION_USB_PERMISSION),
    PendingIntent.FLAG_IMMUTABLE
)
usbManager.requestPermission(device, pendingIntent)

// Open connection
val connection = usbManager.openDevice(device)

// Claim interface
val intf = device.getInterface(0)
connection.claimInterface(intf, true)

// Find endpoints
val endpointIn = intf.getEndpoint(0) // IN
val endpointOut = intf.getEndpoint(1) // OUT

// Bulk transfer (send)
val bytesSent = connection.bulkTransfer(
    endpointOut, sendData,
    sendData.size, TIMEOUT_MS
)

// Bulk transfer (receive)
val receivedData = ByteArray(64)
val bytesReceived = connection.bulkTransfer(
    endpointIn, receivedData,
    receivedData.size, TIMEOUT_MS
)

// Release when done
connection.releaseInterface(intf)
connection.close()""",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = Color(0xFFD4D4D4),
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_usb_manifest_req), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    ) {
                        Text(
                            """<!-- Declare USB host support -->
<uses-feature
    android:name="android.hardware.usb.host"
    android:required="false" />

<!-- USB device attached intent filter -->
<activity android:name=".UsbHostDemo">
    <intent-filter>
        <action android:name=
          "android.hardware.usb.action.USB_DEVICE_ATTACHED" />
    </intent-filter>
    <meta-data
        android:name=
          "android.hardware.usb.action.USB_DEVICE_ATTACHED"
        android:resource="@xml/device_filter" />
</activity>""",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = Color(0xFFD4D4D4),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TransferTypeCard(name: String, description: String, api: String) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(stringResource(R.string.app_usb_transfer_api, api), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.primary)
        }
    }
}
