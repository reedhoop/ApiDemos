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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VideoSettings
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R

/**
 * Demonstrates the mediaProcessing foreground service type (Android 15, API 35+).
 *
 * This FGS type is for media transcoding, file format conversion, and
 * audio/video processing. It requires FOREGROUND_SERVICE_MEDIA_PROCESSING
 * permission and has a 6-hour time limit per 24-hour period.
 */
class MediaProcessingFgsDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MediaProcessingFgsDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaProcessingFgsDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_media_proc_fgs_title)) },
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
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item { MediaProcessingOverviewCard() }

            // Use Cases Card
            item { MediaProcessingUseCasesCard() }

            // Time Limit Card
            item { MediaProcessingTimeLimitCard() }

            // Manifest Declaration Card
            item { MediaProcessingManifestCard() }

            // Code Pattern Card
            item { MediaProcessingCodePatternCard() }

            // Comparison Card
            item { MediaProcessingComparisonCard() }

            // Best Practices Card
            item { MediaProcessingBestPracticesCard() }

            // Code Reference Card
            item {
                MediaProcessingCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun MediaProcessingOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.VideoSettings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_media_proc_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_media_proc_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = stringResource(R.string.app_media_proc_key_req),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0D47A1),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    MediaProcessingBullet("Declare android:foregroundServiceType=\"mediaProcessing\"") // Demo: manifest attribute
                    MediaProcessingBullet("Declare FOREGROUND_SERVICE_MEDIA_PROCESSING permission") // Demo: permission constant
                    MediaProcessingBullet("Pass FOREGROUND_SERVICE_TYPE_MEDIA_PROCESSING to startForeground()") // Demo: API constant
                    MediaProcessingBullet("System enforces a 6-hour time limit per 24-hour period") // Demo: API behavior description
                }
            }
        }
    }
}

@Composable
private fun MediaProcessingBullet(text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF0D47A1)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF1565C0),
        )
    }
}

@Composable
fun MediaProcessingUseCasesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media_proc_use_cases),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))
            UseCaseMediaEntry(stringResource(R.string.app_media_proc_uc_transcoding), stringResource(R.string.app_media_proc_uc_transcoding_desc))
            UseCaseMediaEntry(stringResource(R.string.app_media_proc_uc_conversion), stringResource(R.string.app_media_proc_uc_conversion_desc))
            UseCaseMediaEntry(stringResource(R.string.app_media_proc_uc_audio), stringResource(R.string.app_media_proc_uc_audio_desc))
            UseCaseMediaEntry(stringResource(R.string.app_media_proc_uc_video), stringResource(R.string.app_media_proc_uc_video_desc))
            UseCaseMediaEntry(stringResource(R.string.app_media_proc_uc_export), stringResource(R.string.app_media_proc_uc_export_desc))
        }
    }
}

@Composable
private fun UseCaseMediaEntry(title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.size(8.dp),
        ) {}
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF388E3C),
            )
        }
    }
}

@Composable
fun MediaProcessingTimeLimitCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_media_proc_time_limit_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_media_proc_time_limit_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFBF360C),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Visual time limit indicator
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color.White.copy(alpha = 0.7f),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "0h", // Demo: technical label
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE65100),
                        )
                        Text(
                            text = "6h limit", // Demo: technical label
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE65100),
                        )
                        Text(
                            text = "24h", // Demo: technical label
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFE65100),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFCC80)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.25f)
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(Color(0xFFE65100)),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.app_media_proc_time_limit_example),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFBF360C),
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFEBEE),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_media_proc_time_limit_warning),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFC62828),
                    )
                }
            }
        }
    }
}

@Composable
fun MediaProcessingManifestCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media_proc_manifest_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetMediaProcessing( // Demo: code snippet
                "<!-- Required permissions -->\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.FOREGROUND_SERVICE\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission\n" +
                    "    .FOREGROUND_SERVICE_MEDIA_PROCESSING\" />\n" +
                    "\n" +
                    "<!-- Service declaration -->\n" +
                    "<service\n" +
                    "  android:name=\".MediaProcessingService\"\n" +
                    "  android:foregroundServiceType=\n" +
                    "    \"mediaProcessing\"\n" +
                    "  android:exported=\"false\" />",
            )
        }
    }
}

@Composable
fun MediaProcessingCodePatternCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media_proc_starting_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetMediaProcessing( // Demo: code snippet
                "// Inside your Service subclass\n" +
                    "override fun onStartCommand(\n" +
                    "  intent: Intent?,\n" +
                    "  flags: Int,\n" +
                    "  startId: Int\n" +
                    "): Int {\n" +
                    "  val notification =\n" +
                    "    createNotification()\n" +
                    "\n" +
                    "  ServiceCompat.startForeground(\n" +
                    "    this,\n" +
                    "    NOTIFICATION_ID,\n" +
                    "    notification,\n" +
                    "    FOREGROUND_SERVICE_TYPE\n" +
                    "      .MEDIA_PROCESSING\n" +
                    "  )\n" +
                    "\n" +
                    "  // Start media processing work\n" +
                    "  processMedia()\n" +
                    "  return START_NOT_STICKY\n" +
                    "}",
            )
        }
    }
}

@Composable
fun MediaProcessingComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_media_proc_comparison_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            FgsComparisonRow("mediaPlayback", "Music/podcast playback", "No time limit", Color(0xFF4CAF50)) // Demo: FGS type name, use case desc, time limit used in logic
            FgsComparisonRow("location", "Navigation/tracking", "No time limit", Color(0xFF4CAF50)) // Demo: FGS type name, use case desc, time limit used in logic
            FgsComparisonRow("health", "Health data collection", "No time limit", Color(0xFFFF9800)) // Demo: FGS type name, use case desc, time limit used in logic
            FgsComparisonRow("mediaProcessing", "Media transcoding", "6h / 24h limit", Color(0xFF2196F3)) // Demo: FGS type name, use case desc, time limit used in logic
        }
    }
}

@Composable
private fun FgsComparisonRow(type: String, useCase: String, timeLimit: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Card(
            colors = CardDefaults.cardColors(
                containerColor = color.copy(alpha = 0.1f),
            ),
            shape = MaterialTheme.shapes.small,
        ) {
            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                Text(
                    text = type,
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                )
                Text(
                    text = useCase,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (timeLimit.contains("6h")) Color(0xFFE65100) else Color(0xFF2E7D32),
            ),
            shape = RoundedCornerShape(4.dp),
        ) {
            Text(
                text = timeLimit,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
fun MediaProcessingBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Work,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_best_practices),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_1))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_2))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_3))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_4))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_5))
            BestPracticeEntry(stringResource(R.string.app_media_proc_bp_6))
        }
    }
}

@Composable
private fun BestPracticeEntry(text: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFFE65100)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFBF360C),
        )
    }
}

@Composable
fun MediaProcessingCodeReferenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_media_proc_impl_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetMediaProcessing( // Demo: code snippet
                "class MediaProcessingService :\n" +
                    "  Service() {\n" +
                    "\n" +
                    "  override fun onCreate() {\n" +
                    "    super.onCreate()\n" +
                    "    createNotificationChannel()\n" +
                    "  }\n" +
                    "\n" +
                    "  override fun onStartCommand(\n" +
                    "    intent: Intent?,\n" +
                    "    flags: Int,\n" +
                    "    startId: Int\n" +
                    "  ): Int {\n" +
                    "    val notification =\n" +
                    "      Notification.Builder(\n" +
                    "        this, CHANNEL_ID\n" +
                    "      )\n" +
                    "        .setContentTitle(\"Processing media\")\n" +
                    "        .setSmallIcon(R.drawable.ic_notify)\n" +
                    "        .build()\n" +
                    "\n" +
                    "    ServiceCompat.startForeground(\n" +
                    "      this,\n" +
                    "      NOTIFICATION_ID,\n" +
                    "      notification,\n" +
                    "      FOREGROUND_SERVICE_TYPE\n" +
                    "        .MEDIA_PROCESSING\n" +
                    "    )\n" +
                    "\n" +
                    "    // Process media on background thread\n" +
                    "    processMediaAsync()\n" +
                    "    return START_NOT_STICKY\n" +
                    "  }\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetMediaProcessing(code: String) {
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
