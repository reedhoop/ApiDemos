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

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.BluetoothSearching
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothAudio
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Demonstrates the Android 12+ (API 31) new Bluetooth permission model.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.BLUETOOTH_SCAN] - Discover nearby Bluetooth devices
 * - [Manifest.permission.BLUETOOTH_CONNECT] - Connect to paired devices
 * - [Manifest.permission.BLUETOOTH_ADVERTISE] - Make device discoverable
 * - Migration from ACCESS_FINE_LOCATION to new Bluetooth permissions
 * - neverForLocation flag for BLUETOOTH_SCAN
 */
class BluetoothPermissionDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            BluetoothPermissionDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class for a Bluetooth permission item. */
data class BluetoothPermissionItem(
    val name: String,
    val permission: String,
    val icon: ImageVector,
    val description: String,
    val useCase: String,
)

/** Status of a permission. */
enum class BtPermissionStatus {
    GRANTED, DENIED, NOT_APPLICABLE
}

/** Composable for the Bluetooth permission demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BluetoothPermissionDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val bluetoothPermissions = remember {
        listOf(
            BluetoothPermissionItem(
                name = "BLUETOOTH_SCAN",
                permission = Manifest.permission.BLUETOOTH_SCAN,
                icon = Icons.AutoMirrored.Filled.BluetoothSearching,
                description = "Discover nearby Bluetooth devices",
                useCase = "Find BLE devices, beacons, scan for peripherals",
            ),
            BluetoothPermissionItem(
                name = "BLUETOOTH_CONNECT",
                permission = Manifest.permission.BLUETOOTH_CONNECT,
                icon = Icons.Filled.BluetoothAudio,
                description = "Connect to paired Bluetooth devices",
                useCase = "Communicate with paired devices, transfer data",
            ),
            BluetoothPermissionItem(
                name = "BLUETOOTH_ADVERTISE",
                permission = Manifest.permission.BLUETOOTH_ADVERTISE,
                icon = Icons.Filled.Bluetooth,
                description = "Make device discoverable to others",
                useCase = "Beacon advertising, make device findable",
            ),
        )
    }

    var permissionStates by remember {
        mutableStateOf(getBtPermissionStates(context, bluetoothPermissions))
    }

    LaunchedEffect(Unit) {
        permissionStates = getBtPermissionStates(context, bluetoothPermissions)
    }

    val singlePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        permissionStates = getBtPermissionStates(context, bluetoothPermissions)
    }

    val multiPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        permissionStates = getBtPermissionStates(context, bluetoothPermissions)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Bluetooth Permission") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Overview Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                BtOverviewCard()
            }

            // Three Permission Cards
            items(bluetoothPermissions.size) { index ->
                val item = bluetoothPermissions[index]
                val status = permissionStates[item.permission] ?: BtPermissionStatus.NOT_APPLICABLE
                BtPermissionCard(
                    item = item,
                    status = status,
                    isApplicable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
                    onRequest = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            singlePermissionLauncher.launch(item.permission)
                        }
                    },
                )
            }

            // Request All Card
            item {
                BtRequestAllCard(
                    onRequestAll = {
                        val permissionsToRequest = bluetoothPermissions
                            .filter { Build.VERSION.SDK_INT >= Build.VERSION_CODES.S }
                            .map { it.permission }
                            .toTypedArray()
                        if (permissionsToRequest.isNotEmpty()) {
                            multiPermissionLauncher.launch(permissionsToRequest)
                        }
                    },
                )
            }

            // neverForLocation Flag Card
            item {
                NeverForLocationCard()
            }

            // Migration Code Card
            item {
                BtMigrationCodeCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Card explaining the Bluetooth permission migration overview. */
@Composable
fun BtOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Bluetooth,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Bluetooth Permission Model",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Starting with Android 12 (API 31), the Bluetooth permission model " +
                    "has been redesigned. Apps no longer need location permission to scan " +
                    "for Bluetooth devices. Three new runtime permissions replace the old " +
                    "model: BLUETOOTH_SCAN, BLUETOOTH_CONNECT, and BLUETOOTH_ADVERTISE.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Old vs New comparison
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "Old (API < 31)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC62828),
                        )
                        Text(
                            text = "ACCESS_FINE_LOCATION required for Bluetooth scanning",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFB71C1C),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Bluetooth,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "New (API 31+)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32),
                        )
                        Text(
                            text = "BLUETOOTH_SCAN, BLUETOOTH_CONNECT, BLUETOOTH_ADVERTISE " +
                                "- No location permission needed!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1B5E20),
                        )
                    }
                }
            }
        }
    }
}

/** Card for a single Bluetooth permission with status and request button. */
@Composable
fun BtPermissionCard(
    item: BluetoothPermissionItem,
    status: BtPermissionStatus,
    isApplicable: Boolean,
    onRequest: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (!isApplicable) {
                MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = if (isApplicable) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
                    modifier = Modifier.size(28.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                BtStatusChip(status = status)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Permission string
            Text(
                text = "Permission: ${item.permission}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))

            // Use case
            Text(
                text = "Use case: ${item.useCase}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AnimatedVisibility(
                visible = isApplicable,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(12.dp))
                    FilledTonalButton(
                        onClick = onRequest,
                        modifier = Modifier.fillMaxWidth(),
                        enabled = status != BtPermissionStatus.GRANTED,
                    ) {
                        Text(
                            when (status) {
                                BtPermissionStatus.GRANTED -> "Granted"
                                BtPermissionStatus.DENIED -> "Request Again"
                                BtPermissionStatus.NOT_APPLICABLE -> "Request Permission"
                            }
                        )
                    }
                }
            }

            if (!isApplicable) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Not applicable on this device (requires API 31+)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Colored status chip for Bluetooth permission state. */
@Composable
fun BtStatusChip(status: BtPermissionStatus) {
    val (text, bgColor, textColor) = when (status) {
        BtPermissionStatus.GRANTED -> Triple("Granted", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        BtPermissionStatus.DENIED -> Triple("Denied", Color(0xFFFFEBEE), Color(0xFFC62828))
        BtPermissionStatus.NOT_APPLICABLE -> Triple(
            "N/A", Color(0xFFF5F5F5), Color(0xFF757575)
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** Card with button to request all Bluetooth permissions at once. */
@Composable
fun BtRequestAllCard(onRequestAll: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Request All Bluetooth Permissions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Request BLUETOOTH_SCAN, BLUETOOTH_CONNECT, and " +
                    "BLUETOOTH_ADVERTISE together using " +
                    "ActivityResultContracts.RequestMultiplePermissions().",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRequestAll,
                modifier = Modifier.fillMaxWidth(),
                enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S,
            ) {
                Text(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S)
                        "Request All Bluetooth Permissions"
                    else
                        "Not required below Android 12"
                )
            }
        }
    }
}

/** Card explaining the important neverForLocation flag. */
@Composable
fun NeverForLocationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color(0xFFF57F17),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "neverForLocation Flag",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF5D4037),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "If your app does not derive physical location from Bluetooth " +
                    "scan results, you should add the neverForLocation flag to your " +
                    "BLUETOOTH_SCAN permission declaration. This tells the system that " +
                    "your app doesn't need location data from Bluetooth scans.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF795548),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Highlighted important note
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFECB3),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = Color(0xFFE65100),
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Important: Adding neverForLocation allows users to grant " +
                            "BLUETOOTH_SCAN without also granting location permission. " +
                            "Without this flag, the system may still require location " +
                            "permission for Bluetooth scanning.",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFE65100),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            BtCodeSnippet(
                "<!-- AndroidManifest.xml -->\n" +
                    "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .BLUETOOTH_SCAN\"\n" +
                    "  android:usesPermissionFlags=\n" +
                    "    \"neverForLocation\" />",
            )
        }
    }
}

/** Card showing before/after migration code. */
@Composable
fun BtMigrationCodeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Migration Code",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Before
            Text(
                text = "Before (API < 31):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFC62828),
            )
            Spacer(modifier = Modifier.height(4.dp))
            BtCodeSnippet(
                "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .ACCESS_FINE_LOCATION\"/>",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // After
            Text(
                text = "After (API 31+):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(4.dp))
            BtCodeSnippet(
                "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .BLUETOOTH_SCAN\"\n" +
                    "  android:usesPermissionFlags=\n" +
                    "    \"neverForLocation\"/>\n" +
                    "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .BLUETOOTH_CONNECT\"/>",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Runtime code
            Text(
                text = "Runtime Permission Check:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(4.dp))
            BtCodeSnippet(
                "val permissions = if (Build.VERSION\n" +
                    "    .SDK_INT >= Build.VERSION_CODES.S) {\n" +
                    "  arrayOf(\n" +
                    "    Manifest.permission.BLUETOOTH_SCAN,\n" +
                    "    Manifest.permission.BLUETOOTH_CONNECT)\n" +
                    "} else {\n" +
                    "  arrayOf(\n" +
                    "    Manifest.permission\n" +
                    "    .ACCESS_FINE_LOCATION)\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun BtCodeSnippet(code: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF263238),
        ),
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFFECEFF1),
            modifier = Modifier.padding(10.dp),
        )
    }
}

/** Gets the current permission states for all Bluetooth permissions. */
private fun getBtPermissionStates(
    context: Context,
    permissions: List<BluetoothPermissionItem>,
): Map<String, BtPermissionStatus> {
    val states = mutableMapOf<String, BtPermissionStatus>()
    for (item in permissions) {
        states[item.permission] = getBtPermissionStatus(context, item.permission)
    }
    return states
}

/** Gets the status of a single Bluetooth permission. */
private fun getBtPermissionStatus(
    context: Context,
    permission: String,
): BtPermissionStatus {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
        return BtPermissionStatus.NOT_APPLICABLE
    }
    return if (ContextCompat.checkSelfPermission(context, permission) ==
        PackageManager.PERMISSION_GRANTED
    ) {
        BtPermissionStatus.GRANTED
    } else {
        BtPermissionStatus.DENIED
    }
}
