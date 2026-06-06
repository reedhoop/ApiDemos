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
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material.icons.filled.WifiFind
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Demonstrates the Android 13+ (API 33) NEARBY_WIFI_DEVICES permission.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.NEARBY_WIFI_DEVICES] (API 33+)
 * - The "neverForLocation" flag
 * - Migration from ACCESS_FINE_LOCATION to NEARBY_WIFI_DEVICES
 * - Use cases: Wi-Fi discovery, local network, Wi-Fi Direct
 */
class NearbyWifiDevicesDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            NearbyWifiDevicesDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NearbyWifiDevicesDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var nearbyWifiGranted by remember {
        mutableStateOf(checkWifiPermission(context))
    }
    var fineLocationGranted by remember {
        mutableStateOf(checkPermissionSimple(context, Manifest.permission.ACCESS_FINE_LOCATION))
    }

    fun refreshStates() {
        nearbyWifiGranted = checkWifiPermission(context)
        fineLocationGranted = checkPermissionSimple(context, Manifest.permission.ACCESS_FINE_LOCATION)
    }

    LaunchedEffect(Unit) { refreshStates() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { refreshStates() }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Nearby Wi-Fi Devices") },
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
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item {
                OverviewCardWifi()
            }

            // Permission Status Card
            item {
                PermissionStatusCardWifi(
                    nearbyWifiGranted = nearbyWifiGranted,
                    fineLocationGranted = fineLocationGranted,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.NEARBY_WIFI_DEVICES)
                        }
                    },
                )
            }

            // NeverForLocation Card
            item {
                NeverForLocationCardWifi()
            }

            // Use Cases Card
            item {
                UseCasesCardWifi()
            }

            // Migration Card
            item {
                MigrationCardWifi()
            }

            // Code Reference Card
            item {
                CodeReferenceCardWifi()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardWifi() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Wifi,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Nearby Wi-Fi Devices (API 33+)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Starting with Android 13, the NEARBY_WIFI_DEVICES permission " +
                    "replaces the need for ACCESS_FINE_LOCATION for Wi-Fi related " +
                    "operations. This separates Wi-Fi device discovery from location " +
                    "tracking, giving users more clarity about what an app is doing.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun PermissionStatusCardWifi(
    nearbyWifiGranted: Boolean,
    fineLocationGranted: Boolean,
    onRequestPermission: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Permission Status",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // NEARBY_WIFI_DEVICES
            PermissionRowWifi(
                name = "NEARBY_WIFI_DEVICES",
                description = "Access to nearby Wi-Fi devices (API 33+)",
                granted = nearbyWifiGranted,
                isApi33Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // ACCESS_FINE_LOCATION
            PermissionRowWifi(
                name = "ACCESS_FINE_LOCATION",
                description = "Legacy: required for Wi-Fi ops before API 33",
                granted = fineLocationGranted,
                isApi33Plus = true, // Always applicable, but different role now
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(
                    onClick = onRequestPermission,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !nearbyWifiGranted,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Wifi,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (nearbyWifiGranted) "Permission Granted" else "Request NEARBY_WIFI_DEVICES")
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF8E1),
                    ),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = "Not applicable on this device (requires API 33+). " +
                            "Use ACCESS_FINE_LOCATION for Wi-Fi operations.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF5D4037),
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionRowWifi(
    name: String,
    description: String,
    granted: Boolean,
    isApi33Plus: Boolean,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(CircleShape)
                .background(if (granted) Color(0xFF4CAF50) else Color(0xFFBDBDBD)),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (granted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
            ),
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = if (granted) "Granted" else "Denied",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (granted) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
fun NeverForLocationCardWifi() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "neverForLocation Flag",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D47A1),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Similar to BLUETOOTH_SCAN, NEARBY_WIFI_DEVICES supports " +
                    "the neverForLocation attribute in the manifest:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "<uses-permission\n" +
                        "  android:name=\n" +
                        "  \"android.permission.NEARBY_WIFI_DEVICES\"\n" +
                        "  android:usesPermissionFlags=\n" +
                        "  \"neverForLocation\" />",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "When you declare neverForLocation, you assert that your app " +
                    "never derives physical location from Wi-Fi scan results. This " +
                    "means your app won't need ACCESS_FINE_LOCATION for Wi-Fi " +
                    "operations, even on devices that could use Wi-Fi for location.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF8E1),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = "Important: If you declare neverForLocation but later " +
                        "derive location from Wi-Fi data, your app may be rejected " +
                        "from the Play Store.",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun UseCasesCardWifi() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Use Cases",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))

            UseCaseEntry(
                icon = Icons.Filled.WifiFind,
                title = "Wi-Fi Discovery",
                description = "Scan for nearby Wi-Fi networks and access points",
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            UseCaseEntry(
                icon = Icons.Filled.Wifi,
                title = "Local Network Communication",
                description = "Connect to and communicate with devices on the local network",
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            UseCaseEntry(
                icon = Icons.Filled.Wifi,
                title = "Wi-Fi Direct (P2P)",
                description = "Discover and connect to nearby devices via Wi-Fi Direct",
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            UseCaseEntry(
                icon = Icons.Filled.Info,
                title = "Wi-Fi Aware (NAN)",
                description = "Neighborhood Aware Networking for device discovery and communication",
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            UseCaseEntry(
                icon = Icons.Filled.Wifi,
                title = "Suggested Wi-Fi Networks",
                description = "Suggest Wi-Fi networks for the user to connect to",
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
private fun UseCaseEntry(
    icon: ImageVector,
    title: String,
    description: String,
    color: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MigrationCardWifi() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Migration Pattern",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF5D4037),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Migrate from ACCESS_FINE_LOCATION to NEARBY_WIFI_DEVICES:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF795548),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Before
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "Before (API < 33):",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFFC62828),
                    )
                    Text(
                        text = "<uses-permission android:name=\n" +
                            "  \"android.permission.ACCESS_FINE_LOCATION\" />",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFFC62828),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Arrow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = "\u2193",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFF795548),
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // After
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "After (API 33+):",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32),
                    )
                    Text(
                        text = "<uses-permission android:name=\n" +
                            "  \"android.permission.NEARBY_WIFI_DEVICES\"\n" +
                            "  android:usesPermissionFlags=\n" +
                            "  \"neverForLocation\" />\n" +
                            "<uses-permission android:name=\n" +
                            "  \"android.permission.ACCESS_FINE_LOCATION\"\n" +
                            "  android:maxSdkVersion=\"32\" />",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF2E7D32),
                    )
                }
            }
        }
    }
}

@Composable
fun CodeReferenceCardWifi() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Code Reference",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetWifi(
                "// AndroidManifest.xml\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.NEARBY_WIFI_DEVICES\"\n" +
                    "  android:usesPermissionFlags=\n" +
                    "  \"neverForLocation\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.ACCESS_FINE_LOCATION\"\n" +
                    "  android:maxSdkVersion=\"32\" />",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetWifi(
                "// Runtime permission check\n" +
                    "val permission = if (Build.VERSION.SDK_INT\n" +
                    "    >= Build.VERSION_CODES.TIRAMISU)\n" +
                    "  Manifest.permission.NEARBY_WIFI_DEVICES\n" +
                    "else\n" +
                    "  Manifest.permission.ACCESS_FINE_LOCATION\n" +
                    "\n" +
                    "when {\n" +
                    "  ContextCompat.checkSelfPermission(\n" +
                    "    context, permission) == GRANTED -> {\n" +
                    "    // Wi-Fi operations allowed\n" +
                    "  }\n" +
                    "  shouldShowRequestPermissionRationale(\n" +
                    "    permission) -> {\n" +
                    "    // Explain why needed\n" +
                    "  }\n" +
                    "  else -> {\n" +
                    "    requestPermissionLauncher\n" +
                    "      .launch(permission)\n" +
                    "  }\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetWifi(code: String) {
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

/** Check NEARBY_WIFI_DEVICES permission. */
private fun checkWifiPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.NEARBY_WIFI_DEVICES
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        // Below API 33, FINE_LOCATION is used for Wi-Fi operations
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}

/** Simple permission check. */
private fun checkPermissionSimple(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}
