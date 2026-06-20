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
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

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
            useCase = stringResource(R.string.app_fgs_use_case_media_playback),
            icon = Icons.Filled.MusicNote,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "location",
            permission = "FOREGROUND_SERVICE_LOCATION",
            useCase = stringResource(R.string.app_fgs_use_case_location),
            icon = Icons.Filled.LocationOn,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "connectedDevice",
            permission = "FOREGROUND_SERVICE_CONNECTED_DEVICE",
            useCase = stringResource(R.string.app_fgs_use_case_connected_device),
            icon = Icons.Filled.Devices,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "camera",
            permission = "FOREGROUND_SERVICE_CAMERA",
            useCase = stringResource(R.string.app_fgs_use_case_camera),
            icon = Icons.Filled.CameraAlt,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "microphone",
            permission = "FOREGROUND_SERVICE_MICROPHONE",
            useCase = stringResource(R.string.app_fgs_use_case_microphone),
            icon = Icons.Filled.Mic,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "phoneCall",
            permission = "FOREGROUND_SERVICE_PHONE_CALL",
            useCase = stringResource(R.string.app_fgs_use_case_phone_call),
            icon = Icons.Filled.Phone,
            apiLevel = 29,
            color = Color(0xFF4CAF50),
        ),
        FgsTypeEntry(
            typeName = "health",
            permission = "FOREGROUND_SERVICE_HEALTH",
            useCase = stringResource(R.string.app_fgs_use_case_health),
            icon = Icons.Filled.Favorite,
            apiLevel = 34,
            color = Color(0xFFFF9800),
        ),
        FgsTypeEntry(
            typeName = "specialUse",
            permission = "FOREGROUND_SERVICE_SPECIAL_USE",
            useCase = stringResource(R.string.app_fgs_use_case_special_use),
            icon = Icons.Filled.Star,
            apiLevel = 34,
            color = Color(0xFFFF9800),
        ),
        FgsTypeEntry(
            typeName = "mediaProcessing",
            permission = "FOREGROUND_SERVICE_MEDIA_PROCESSING",
            useCase = stringResource(R.string.app_fgs_use_case_media_processing),
            icon = Icons.Filled.VideoSettings,
            apiLevel = 35,
            color = Color(0xFF2196F3),
        ),
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_foreground_service_types)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.app_back_cd),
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
                    text = stringResource(R.string.app_fgs_available_types),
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
                text = stringResource(R.string.app_fgs_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_fgs_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_fgs_key_requirements),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            BulletPoint(stringResource(R.string.app_fgs_req_manifest))
            BulletPoint(stringResource(R.string.app_fgs_req_permission))
            BulletPoint(stringResource(R.string.app_fgs_req_start))
            BulletPoint(stringResource(R.string.app_fgs_req_match))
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
            LegendItem(color = Color(0xFF4CAF50), label = stringResource(R.string.app_fgs_legend_standard))
            LegendItem(color = Color(0xFFFF9800), label = stringResource(R.string.app_fgs_legend_api34))
            LegendItem(color = Color(0xFF2196F3), label = stringResource(R.string.app_fgs_legend_api35))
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
                text = stringResource(R.string.app_fgs_manifest_title),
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
                text = stringResource(R.string.app_fgs_start_service_title),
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
                text = stringResource(R.string.app_fgs_mismatch_desc),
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
                text = stringResource(R.string.app_fgs_evolution_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))

            FgsTimelineEntry(
                apiLevel = "API 26", // Demo: technical identifier
                title = stringResource(R.string.app_fgs_timeline_api26_title),
                description = stringResource(R.string.app_fgs_timeline_api26_desc),
                color = Color(0xFF9E9E9E),
            )
            FgsTimelineEntry(
                apiLevel = "API 28", // Demo: technical identifier
                title = stringResource(R.string.app_fgs_timeline_api28_title),
                description = stringResource(R.string.app_fgs_timeline_api28_desc),
                color = Color(0xFF78909C),
            )
            FgsTimelineEntry(
                apiLevel = "API 31", // Demo: technical identifier
                title = stringResource(R.string.app_fgs_timeline_api31_title),
                description = stringResource(R.string.app_fgs_timeline_api31_desc),
                color = Color(0xFF5C6BC0),
            )
            FgsTimelineEntry(
                apiLevel = "API 34", // Demo: technical identifier
                title = stringResource(R.string.app_fgs_timeline_api34_title),
                description = stringResource(R.string.app_fgs_timeline_api34_desc),
                color = Color(0xFFFF9800),
            )
            FgsTimelineEntry(
                apiLevel = "API 35", // Demo: technical identifier
                title = stringResource(R.string.app_fgs_timeline_api35_title),
                description = stringResource(R.string.app_fgs_timeline_api35_desc),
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
