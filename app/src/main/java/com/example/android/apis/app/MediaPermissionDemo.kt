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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Album
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Demonstrates the Android 13+ (API 33) granular media permissions
 * using a realistic "Photo Gallery" app scenario.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.READ_MEDIA_IMAGES] (API 33+)
 * - [Manifest.permission.READ_MEDIA_VIDEO] (API 33+)
 * - [Manifest.permission.READ_MEDIA_AUDIO] (API 33+)
 * - [Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED] (API 34+, partial access)
 * - [Manifest.permission.READ_EXTERNAL_STORAGE] (legacy, API < 33)
 * - Migration pattern from READ_EXTERNAL_STORAGE to granular permissions
 */
class MediaPermissionDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MediaPermissionDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class for a media permission item. */
data class MediaPermissionItem(
    val name: String,
    val permission: String,
    val icon: ImageVector,
    val minApi: Int,
    val description: String,
)

/** Status of a permission. */
enum class PermissionStatus {
    GRANTED, DENIED, NOT_REQUESTED
}

/** Composable for the media permission demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MediaPermissionDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Define media permissions
    val mediaPermissions = remember {
        listOf(
            MediaPermissionItem(
                name = "READ_MEDIA_IMAGES",
                permission = Manifest.permission.READ_MEDIA_IMAGES,
                icon = Icons.Filled.Image,
                minApi = Build.VERSION_CODES.TIRAMISU,
                description = "Access photos and images on the device",
            ),
            MediaPermissionItem(
                name = "READ_MEDIA_VIDEO",
                permission = Manifest.permission.READ_MEDIA_VIDEO,
                icon = Icons.Filled.Videocam,
                minApi = Build.VERSION_CODES.TIRAMISU,
                description = "Access videos on the device",
            ),
            MediaPermissionItem(
                name = "READ_MEDIA_AUDIO",
                permission = Manifest.permission.READ_MEDIA_AUDIO,
                icon = Icons.Filled.Album,
                minApi = Build.VERSION_CODES.TIRAMISU,
                description = "Access audio files and music on the device",
            ),
        )
    }

    val legacyPermission = remember {
        MediaPermissionItem(
            name = "READ_EXTERNAL_STORAGE",
            permission = Manifest.permission.READ_EXTERNAL_STORAGE,
            icon = Icons.Filled.PhotoLibrary,
            minApi = 0,
            description = "Legacy: access all media files (replaced on API 33+)",
        )
    }

    val partialAccessPermission = remember {
        MediaPermissionItem(
            name = "READ_MEDIA_VISUAL_USER_SELECTED",
            permission = Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
            icon = Icons.Filled.Info,
            minApi = Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
            description = "Partial photo access — user selects specific photos (API 34+)",
        )
    }

    // Track permission states
    var permissionStates by remember {
        mutableStateOf(getPermissionStates(context, mediaPermissions, legacyPermission))
    }

    // Refresh on resume
    LaunchedEffect(Unit) {
        permissionStates = getPermissionStates(context, mediaPermissions, legacyPermission)
    }

    // Individual permission launchers
    val singlePermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) {
        permissionStates = getPermissionStates(context, mediaPermissions, legacyPermission)
    }

    // Multiple permissions launcher
    val multiPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) {
        permissionStates = getPermissionStates(context, mediaPermissions, legacyPermission)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Media Permission") },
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
                OverviewCard()
            }

            // Granular Permissions (API 33+)
            item {
                Text(
                    text = "Granular Media Permissions (API 33+)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }

            // Individual permission cards
            items(mediaPermissions.size) { index ->
                val item = mediaPermissions[index]
                val status = permissionStates[item.permission] ?: PermissionStatus.NOT_REQUESTED
                MediaPermissionCard(
                    item = item,
                    status = status,
                    isApplicable = Build.VERSION.SDK_INT >= item.minApi,
                    onRequest = {
                        if (Build.VERSION.SDK_INT >= item.minApi) {
                            singlePermissionLauncher.launch(item.permission)
                        }
                    },
                )
            }

            // Request All Card
            item {
                RequestAllCard(
                    onRequestAll = {
                        val permissionsToRequest = mediaPermissions
                            .filter { Build.VERSION.SDK_INT >= it.minApi }
                            .map { it.permission }
                            .toTypedArray()
                        if (permissionsToRequest.isNotEmpty()) {
                            multiPermissionLauncher.launch(permissionsToRequest)
                        }
                    },
                )
            }

            // Legacy Permission Card
            item {
                LegacyPermissionCard(
                    item = legacyPermission,
                    status = permissionStates[legacyPermission.permission]
                        ?: PermissionStatus.NOT_REQUESTED,
                    isApplicable = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU,
                    onRequest = {
                        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
                            singlePermissionLauncher.launch(legacyPermission.permission)
                        }
                    },
                )
            }

            // Partial Access Card (API 34+)
            item {
                PartialAccessCard(
                    item = partialAccessPermission,
                    isApplicable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
                    onRequest = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            singlePermissionLauncher.launch(partialAccessPermission.permission)
                        }
                    },
                )
            }

            // API Level Timeline
            item {
                ApiTimelineCard()
            }

            // Code Reference Card
            item {
                MigrationCodeCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Card explaining the permission migration overview. */
@Composable
fun OverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Media Permission Migration",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Starting with Android 13 (API 33), the broad " +
                    "READ_EXTERNAL_STORAGE permission is replaced by granular " +
                    "media permissions: READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, " +
                    "and READ_MEDIA_AUDIO. This gives users more control over " +
                    "which types of media your app can access.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Card for a single media permission with status and request button. */
@Composable
fun MediaPermissionCard(
    item: MediaPermissionItem,
    status: PermissionStatus,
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
                    modifier = Modifier.size(24.dp),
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
                StatusChip(status = status)
            }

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
                        enabled = status != PermissionStatus.GRANTED,
                    ) {
                        Text(
                            when (status) {
                                PermissionStatus.GRANTED -> "Granted"
                                PermissionStatus.DENIED -> "Request Again"
                                PermissionStatus.NOT_REQUESTED -> "Request Permission"
                            }
                        )
                    }
                }
            }

            if (!isApplicable) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Not applicable on this device (requires API ${item.minApi}+)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Colored status chip for permission state. */
@Composable
fun StatusChip(status: PermissionStatus) {
    val (text, bgColor, textColor) = when (status) {
        PermissionStatus.GRANTED -> Triple("Granted", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        PermissionStatus.DENIED -> Triple("Denied", Color(0xFFFFEBEE), Color(0xFFC62828))
        PermissionStatus.NOT_REQUESTED -> Triple(
            "Not Requested", Color(0xFFF5F5F5), Color(0xFF757575)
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

/** Card with button to request all media permissions at once. */
@Composable
fun RequestAllCard(onRequestAll: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Request All Media Permissions",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Request READ_MEDIA_IMAGES, READ_MEDIA_VIDEO, and " +
                    "READ_MEDIA_AUDIO together using " +
                    "ActivityResultContracts.RequestMultiplePermissions().",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onRequestAll,
                modifier = Modifier.fillMaxWidth(),
                enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU,
            ) {
                Text(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
                        "Request All Media Permissions"
                    else
                        "Not required below Android 13"
                )
            }
        }
    }
}

/** Card for the legacy READ_EXTERNAL_STORAGE permission. */
@Composable
fun LegacyPermissionCard(
    item: MediaPermissionItem,
    status: PermissionStatus,
    isApplicable: Boolean,
    onRequest: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color(0xFFF57F17),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF5D4037),
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF795548),
                    )
                }
                if (isApplicable) {
                    StatusChip(status = status)
                } else {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFECB3)),
                        shape = MaterialTheme.shapes.small,
                    ) {
                        Text(
                            text = "Deprecated on API 33+",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFE65100),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "On Android 12 and below, use READ_EXTERNAL_STORAGE to access " +
                    "all media files. On Android 13+, this permission is ignored — use " +
                    "the granular permissions instead. In your manifest, declare it with " +
                    "android:maxSdkVersion=\"32\" to limit it to older devices.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF795548),
            )
            if (isApplicable) {
                Spacer(modifier = Modifier.height(12.dp))
                FilledTonalButton(
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = status != PermissionStatus.GRANTED,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = Color(0xFFFFD54F),
                        contentColor = Color(0xFF5D4037),
                    ),
                ) {
                    Text(
                        when (status) {
                            PermissionStatus.GRANTED -> "Granted"
                            PermissionStatus.DENIED -> "Request Again"
                            PermissionStatus.NOT_REQUESTED -> "Request Permission"
                        }
                    )
                }
            }
        }
    }
}

/** Card explaining READ_MEDIA_VISUAL_USER_SELECTED for partial photo access. */
@Composable
fun PartialAccessCard(
    item: MediaPermissionItem,
    isApplicable: Boolean,
    onRequest: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF0D47A1),
                    )
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1565C0),
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "On Android 14 (API 34)+, users can grant partial access to " +
                    "photos and videos. When the user selects \"Select photos and videos\" " +
                    "in the permission dialog, READ_MEDIA_VISUAL_USER_SELECTED is granted " +
                    "instead of READ_MEDIA_IMAGES/VIDEO. Your app should handle this " +
                    "gracefully by checking both permissions.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (isApplicable) {
                OutlinedButton(
                    onClick = onRequest,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Request Partial Access Permission")
                }
            } else {
                Text(
                    text = "Requires API 34+ (Android 14+)",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF1565C0),
                )
            }
        }
    }
}

/** Visual timeline showing permission evolution across API levels. */
@Composable
fun ApiTimelineCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Permission Evolution Timeline",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // API < 33
            TimelineEntry(
                apiLevel = "< 33",
                label = "Android 12 and below",
                description = "READ_EXTERNAL_STORAGE grants access to all media files",
                color = Color(0xFFFFA726),
                isCurrent = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU,
            )

            // API 33
            TimelineEntry(
                apiLevel = "33",
                label = "Android 13",
                description = "Granular permissions: IMAGES, VIDEO, AUDIO replace the broad permission",
                color = Color(0xFF42A5F5),
                isCurrent = Build.VERSION.SDK_INT == Build.VERSION_CODES.TIRAMISU,
            )

            // API 34+
            TimelineEntry(
                apiLevel = "34+",
                label = "Android 14+",
                description = "VISUAL_USER_SELECTED allows partial photo access (user selects specific photos)",
                color = Color(0xFF66BB6A),
                isCurrent = Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE,
            )
        }
    }
}

@Composable
private fun TimelineEntry(
    apiLevel: String,
    label: String,
    description: String,
    color: Color,
    isCurrent: Boolean,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        // Timeline dot and line
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(if (isCurrent) color else color.copy(alpha = 0.4f)),
                contentAlignment = Alignment.Center,
            ) {
                if (isCurrent) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(Color.White),
                    )
                }
            }
            Box(
                modifier = Modifier
                    .width(2.dp)
                    .height(36.dp)
                    .background(color.copy(alpha = 0.3f)),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
                    shape = MaterialTheme.shapes.extraSmall,
                ) {
                    Text(
                        text = "API $apiLevel",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = color,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                    )
                }
                if (isCurrent) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        ),
                        shape = MaterialTheme.shapes.extraSmall,
                    ) {
                        Text(
                            text = "Current",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Card showing the migration code pattern. */
@Composable
fun MigrationCodeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Migration Code Pattern",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetMedia(
                "// AndroidManifest.xml\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_IMAGES\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_VIDEO\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_AUDIO\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_EXTERNAL_STORAGE\"\n" +
                    "  android:maxSdkVersion=\"32\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_VISUAL_USER_SELECTED\" />",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetMedia(
                "// Runtime permission check\n" +
                    "val permissions = if (Build.VERSION.SDK_INT\n" +
                    "    >= Build.VERSION_CODES.TIRAMISU) {\n" +
                    "    arrayOf(\n" +
                    "      Manifest.permission.READ_MEDIA_IMAGES,\n" +
                    "      Manifest.permission.READ_MEDIA_VIDEO,\n" +
                    "      Manifest.permission.READ_MEDIA_AUDIO)\n" +
                    "} else {\n" +
                    "    arrayOf(\n" +
                    "      Manifest.permission.READ_EXTERNAL_STORAGE)\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetMedia(
                "// Handle partial access (API 34+)\n" +
                    "if (Build.VERSION.SDK_INT\n" +
                    "    >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {\n" +
                    "  // Check READ_MEDIA_VISUAL_USER_SELECTED\n" +
                    "  // for partial photo access\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetMedia(code: String) {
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

/** Gets the current permission states for all media permissions. */
private fun getPermissionStates(
    context: Context,
    mediaPermissions: List<MediaPermissionItem>,
    legacyPermission: MediaPermissionItem,
): Map<String, PermissionStatus> {
    val states = mutableMapOf<String, PermissionStatus>()

    for (item in mediaPermissions) {
        states[item.permission] = getPermissionStatus(context, item.permission, item.minApi)
    }

    states[legacyPermission.permission] = getPermissionStatus(
        context, legacyPermission.permission, 0,
    )

    return states
}

/** Gets the status of a single permission. */
private fun getPermissionStatus(
    context: Context,
    permission: String,
    minApi: Int,
): PermissionStatus {
    // Permission not applicable on this API level
    if (Build.VERSION.SDK_INT < minApi) {
        return PermissionStatus.NOT_REQUESTED
    }

    return if (ContextCompat.checkSelfPermission(context, permission) ==
        PackageManager.PERMISSION_GRANTED
    ) {
        PermissionStatus.GRANTED
    } else {
        PermissionStatus.DENIED
    }
}
