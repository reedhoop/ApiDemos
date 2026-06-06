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

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Devices
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Demonstrates the Android 14+ (API 34) Foreground Service Types requirement.
 *
 * Key concepts:
 * - Android 14 requires declaring a specific foreground service type in both
 *   the manifest AND when starting the service
 * - Each type requires a corresponding specific permission
 * - New types were added in API 34 (health, specialUse) and API 35 (mediaProcessing)
 */
class ForegroundServiceTypeDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ForegroundServiceTypeDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class representing a foreground service type entry. */
data class FgsTypeEntry(
    val typeName: String,
    val permission: String,
    val useCase: String,
    val icon: ImageVector,
    val apiLevel: Int,
    val color: Color,
)

/** Composable for the Foreground Service Type demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForegroundServiceTypeDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val fgsTypes = listOf(
        FgsTypeEntry(
            typeName = "mediaPlayback",
            permission = "FOREGROUND_SERVICE_MEDIA_PLAYBACK",
            useCase = "Music/podcast playback",
            icon = Icons.Filled.MusicNote,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "location",
            permission = "FOREGROUND_SERVICE_LOCATION",
            useCase = "Navigation/fitness tracking",
            icon = Icons.Filled.LocationOn,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "connectedDevice",
            permission = "FOREGROUND_SERVICE_CONNECTED_DEVICE",
            useCase = "BLE/wearable communication",
            icon = Icons.Filled.Devices,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "camera",
            permission = "FOREGROUND_SERVICE_CAMERA",
            useCase = "Camera preview/capture",
            icon = Icons.Filled.CameraAlt,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "microphone",
            permission = "FOREGROUND_SERVICE_MICROPHONE",
            useCase = "Audio recording/voice input",
            icon = Icons.Filled.Mic,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "phoneCall",
            permission = "FOREGROUND_SERVICE_PHONE_CALL",
            useCase = "Ongoing phone calls",
            icon = Icons.Filled.Phone,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "health",
            permission = "FOREGROUND_SERVICE_HEALTH",
            useCase = "Health data collection",
            icon = Icons.Filled.Favorite,
            apiLevel = 34,
            color = Color(0xFFFF9800),
        ),
        FgsTypeEntry(
            typeName = "specialUse",
            permission = "FOREGROUND_SERVICE_SPECIAL_USE",
            useCase = "Special cases requiring justification",
            icon = Icons.Filled.Star,
            apiLevel = 34,
            color = Color(0xFFFF9800),
        ),
        FgsTypeEntry(
            typeName = "mediaProcessing",
            permission = "FOREGROUND_SERVICE_MEDIA_PROCESSING",
            useCase = "Media transcoding/processing",
            icon = Icons.Filled.VideoSettings,
            apiLevel = 35,
            color = Color(0xFF2196F3),
        ),
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Foreground Service Types") },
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
                FgsOverviewCard()
            }

            // Color Legend
            item {
                ColorLegendCard()
            }

            // FGS Types Grid
            item {
                Text(
                    text = "Available FGS Types",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // Display types in pairs (2-column grid)
            val pairedTypes = fgsTypes.chunked(2)
            for (pair in pairedTypes) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        pair.forEach { entry ->
                            FgsTypeCard(
                                entry = entry,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // Manifest Declaration Pattern
            item {
                ManifestDeclarationCard()
            }

            // Start Service Code Pattern
            item {
                StartServiceCodeCard()
            }

            // Behavior Changes Timeline
            item {
                TimelineCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Card explaining the FGS types overview. */
@Composable
fun FgsOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Foreground Service Types (Android 14+)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Starting in Android 14 (API 34), all foreground services must declare " +
                    "a specific type in both the manifest and when starting the service. " +
                    "Each type requires a corresponding permission. If the type doesn't match " +
                    "the declared manifest type, the system throws an exception.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key Requirements:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            BulletPoint("Declare android:foregroundServiceType in the <service> manifest element")
            BulletPoint("Declare the corresponding FOREGROUND_SERVICE_* permission")
            BulletPoint("Pass the type when calling startForeground()")
            BulletPoint("Type must match between manifest declaration and runtime call")
        }
    }
}

/** Color legend card explaining the type color coding. */
@Composable
fun ColorLegendCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
        ) {
            LegendItem(color = Color(0xFF4CAF50), label = "Standard (API 29+)")
            LegendItem(color = Color(0xFFFF9800), label = "New in API 34")
            LegendItem(color = Color(0xFF2196F3), label = "New in API 35")
        }
    }
}

@Composable
private fun LegendItem(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Card(
            colors = CardDefaults.cardColors(containerColor = color),
            modifier = Modifier.size(12.dp),
        ) {}
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Card showing a single FGS type entry. */
@Composable
fun FgsTypeCard(entry: FgsTypeEntry, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = entry.color.copy(alpha = 0.08f),
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = entry.color,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = entry.typeName,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = entry.color,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = entry.permission,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = entry.useCase,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = entry.color.copy(alpha = 0.15f),
                ),
            ) {
                Text(
                    text = "API ${entry.apiLevel}+",
                    style = MaterialTheme.typography.labelSmall,
                    color = entry.color,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** Card showing the manifest declaration pattern. */
@Composable
fun ManifestDeclarationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Manifest Declaration",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "<service android:name=\".MyService\"\n" +
                    "    android:foregroundServiceType=\"location\"\n" +
                    "    android:exported=\"false\">\n" +
                    "</service>\n" +
                    "\n" +
                    "<uses-permission android:name=\n" +
                    "    \"android.permission.FOREGROUND_SERVICE\" />\n" +
                    "<uses-permission android:name=\n" +
                    "    \"android.permission.FOREGROUND_SERVICE_LOCATION\" />",
            )
        }
    }
}

/** Card showing the start service code pattern. */
@Composable
fun StartServiceCodeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Start Service Code",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Inside your Service subclass\n" +
                    "ServiceCompat.startForeground(\n" +
                    "    id,\n" +
                    "    notification,\n" +
                    "    FOREGROUND_SERVICE_TYPE_LOCATION\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "The foregroundServiceType parameter must match the type " +
                    "declared in the manifest. Mismatch causes SecurityException on API 34+.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Card showing the behavior changes timeline. */
@Composable
fun TimelineCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "FGS Requirements Evolution",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))

            FgsTimelineEntry(
                apiLevel = "API 26",
                title = "Notification Channel Required",
                description = "Foreground services must display a notification with a channel.",
                color = Color(0xFF9E9E9E),
            )
            FgsTimelineEntry(
                apiLevel = "API 28",
                title = "5-Second startForeground() Deadline",
                description = "Must call startForeground() within 5 seconds of service creation, " +
                    "or ANR is thrown.",
                color = Color(0xFF78909C),
            )
            FgsTimelineEntry(
                apiLevel = "API 31",
                title = "Background Launch Restrictions",
                description = "Apps cannot start FGS from background except in specific cases. " +
                    "Throws ForegroundServiceStartNotAllowedException.",
                color = Color(0xFF5C6BC0),
            )
            FgsTimelineEntry(
                apiLevel = "API 34",
                title = "FGS Type & Permission Required",
                description = "Must declare a specific type in manifest + startForeground(). " +
                    "Each type requires a corresponding FOREGROUND_SERVICE_* permission. " +
                    "New types: health, specialUse.",
                color = Color(0xFFFF9800),
            )
            FgsTimelineEntry(
                apiLevel = "API 35",
                title = "mediaProcessing Type Added",
                description = "New foreground service type for media transcoding operations. " +
                    "Has a 6-hour time limit.",
                color = Color(0xFF2196F3),
                isLast = true,
            )
        }
    }
}

/** Single timeline entry for FGS evolution. */
@Composable
fun FgsTimelineEntry(
    apiLevel: String,
    title: String,
    description: String,
    color: Color,
    isLast: Boolean = false,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline line + dot
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                modifier = Modifier.size(12.dp),
            ) {}
            if (!isLast) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .width(2.dp)
                        .height(48.dp),
                ) {}
            }
        }
        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 8.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
                ) {
                    Text(
                        text = apiLevel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Bullet point composable. */
@Composable
private fun BulletPoint(text: String) {
    Row(modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)) {
        Text(
            text = "\u2022",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Code snippet composable with dark background. */
@Composable
private fun CodeSnippet(code: String) {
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
