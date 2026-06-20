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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

/**
 * Demonstrates the Android 14+ (API 34) partial photo access feature.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED] (API 34+)
 * - Detecting partial vs full photo access
 * - Re-select flow for users to modify their photo selection
 * - Relationship between READ_MEDIA_IMAGES and READ_MEDIA_VISUAL_USER_SELECTED
 */
class PartialPhotoAccessDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PartialPhotoAccessDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Access level for photo permissions. */
enum class PhotoAccessLevel {
    FULL_ACCESS, PARTIAL_ACCESS, NO_ACCESS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartialPhotoAccessDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var accessLevel by remember { mutableStateOf(detectAccessLevel(context)) }
    var imagesGranted by remember { mutableStateOf(checkPermission(context, Manifest.permission.READ_MEDIA_IMAGES)) }
    var visualSelectedGranted by remember {
        mutableStateOf(checkPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED))
    }

    fun refreshStates() {
        accessLevel = detectAccessLevel(context)
        imagesGranted = checkPermission(context, Manifest.permission.READ_MEDIA_IMAGES)
        visualSelectedGranted = checkPermission(context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
    }

    LaunchedEffect(Unit) { refreshStates() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { refreshStates() }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_partial_photo_title)) },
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
            item {
                OverviewCardPartial()
            }

            // Current Access Level Card
            item {
                AccessLevelCard(accessLevel)
            }

            // Permission Status Card
            item {
                PermissionStatusCardPartial(
                    imagesGranted = imagesGranted,
                    visualSelectedGranted = visualSelectedGranted,
                )
            }

            // Request Permission Card
            item {
                RequestPermissionCardPartial(
                    accessLevel = accessLevel,
                    onRequestFull = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_MEDIA_IMAGES,
                                    Manifest.permission.READ_MEDIA_VIDEO,
                                )
                            )
                        }
                    },
                    onRequestPartial = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            permissionLauncher.launch(
                                arrayOf(Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED)
                            )
                        }
                    },
                    onReSelect = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                            permissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.READ_MEDIA_IMAGES,
                                    Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED,
                                )
                            )
                        }
                    },
                )
            }

            // Re-select Flow Card
            item {
                ReSelectFlowCard()
            }

            // Detecting Access Card
            item {
                DetectingAccessCard()
            }

            // Code Reference Card
            item {
                CodeReferenceCardPartial()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardPartial() {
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
                    text = stringResource(R.string.app_partial_photo_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_partial_photo_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AccessLevelCard(accessLevel: PhotoAccessLevel) {
    val (icon, text, color, bgColor) = when (accessLevel) {
        PhotoAccessLevel.FULL_ACCESS -> tuple4(
            Icons.Filled.CheckCircle,
            stringResource(R.string.app_partial_photo_full_access),
            Color(0xFF2E7D32),
            Color(0xFFE8F5E9),
        )
        PhotoAccessLevel.PARTIAL_ACCESS -> tuple4(
            Icons.Filled.Collections,
            stringResource(R.string.app_partial_photo_partial_access),
            Color(0xFFE65100),
            Color(0xFFFFF3E0),
        )
        PhotoAccessLevel.NO_ACCESS -> tuple4(
            Icons.Filled.Info,
            stringResource(R.string.app_partial_photo_no_access),
            Color(0xFFC62828),
            Color(0xFFFFEBEE),
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_partial_photo_current_level),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = color,
                    )
                    Text(
                        text = when (accessLevel) {
                            PhotoAccessLevel.FULL_ACCESS ->
                                stringResource(R.string.app_partial_photo_full_access_desc)
                            PhotoAccessLevel.PARTIAL_ACCESS ->
                                stringResource(R.string.app_partial_photo_partial_access_desc)
                            PhotoAccessLevel.NO_ACCESS ->
                                stringResource(R.string.app_partial_photo_no_access_desc)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = color.copy(alpha = 0.8f),
                    )
                }
            }
        }
    }
}

@Composable
fun PermissionStatusCardPartial(
    imagesGranted: Boolean,
    visualSelectedGranted: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_partial_photo_perm_status),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            PermissionRowPartial(
                name = "READ_MEDIA_IMAGES", // Demo: permission constant
                description = stringResource(R.string.app_partial_photo_images_desc),
                granted = imagesGranted,
            )
            Spacer(modifier = Modifier.height(8.dp))
            PermissionRowPartial(
                name = "READ_MEDIA_VISUAL_USER_SELECTED", // Demo: permission constant
                description = stringResource(R.string.app_partial_photo_visual_desc),
                granted = visualSelectedGranted,
            )
        }
    }
}

@Composable
fun PermissionRowPartial(name: String, description: String, granted: Boolean) {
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
                text = if (granted) stringResource(R.string.app_granted) else stringResource(R.string.app_denied),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (granted) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
        }
    }
}

@Composable
fun RequestPermissionCardPartial(
    accessLevel: PhotoAccessLevel,
    onRequestFull: () -> Unit,
    onRequestPartial: () -> Unit,
    onReSelect: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_partial_photo_request_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_partial_photo_request_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onRequestFull,
                modifier = Modifier.fillMaxWidth(),
                enabled = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    accessLevel != PhotoAccessLevel.FULL_ACCESS,
            ) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.app_partial_photo_request_full))
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                FilledTonalButton(
                    onClick = onRequestPartial,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = accessLevel == PhotoAccessLevel.NO_ACCESS,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Collections,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_partial_photo_request_partial))
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = onReSelect,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = accessLevel == PhotoAccessLevel.PARTIAL_ACCESS,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_partial_photo_reselect))
                }
            }
        }
    }
}

@Composable
fun ReSelectFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Refresh,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_partial_photo_reselect_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D47A1),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_partial_photo_reselect_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_partial_photo_reselect_best_practice),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
        }
    }
}

@Composable
fun DetectingAccessCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color(0xFF7B1FA2),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_partial_photo_detecting_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_partial_photo_detecting_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
fun CodeReferenceCardPartial() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_code_reference),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippetPartial(
                "// AndroidManifest.xml\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_IMAGES\" />\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.READ_MEDIA_VISUAL_USER_SELECTED\" />",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetPartial(
                "// Detect partial vs full access\n" +
                    "fun getPhotoAccessLevel(ctx: Context):\n" +
                    "    PhotoAccessLevel {\n" +
                    "  val images = ContextCompat.checkSelfPermission(\n" +
                    "    ctx, READ_MEDIA_IMAGES)\n" +
                    "  val selected = ContextCompat.checkSelfPermission(\n" +
                    "    ctx, READ_MEDIA_VISUAL_USER_SELECTED)\n" +
                    "  return when {\n" +
                    "    images == GRANTED -> FULL_ACCESS\n" +
                    "    selected == GRANTED -> PARTIAL_ACCESS\n" +
                    "    else -> NO_ACCESS\n" +
                    "  }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetPartial(
                "// Re-select flow — re-request to let\n" +
                    "// user modify their photo selection\n" +
                    "if (accessLevel == PARTIAL_ACCESS) {\n" +
                    "  // Show explanation UI first\n" +
                    "  requestPermissions(arrayOf(\n" +
                    "    READ_MEDIA_IMAGES,\n" +
                    "    READ_MEDIA_VISUAL_USER_SELECTED\n" +
                    "  ), REQUEST_CODE)\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetPartial(code: String) {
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

/** Detect the current photo access level. */
private fun detectAccessLevel(context: Context): PhotoAccessLevel {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        val imagesGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
        val visualSelectedGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_MEDIA_VISUAL_USER_SELECTED
        ) == PackageManager.PERMISSION_GRANTED
        return when {
            imagesGranted -> PhotoAccessLevel.FULL_ACCESS
            visualSelectedGranted -> PhotoAccessLevel.PARTIAL_ACCESS
            else -> PhotoAccessLevel.NO_ACCESS
        }
    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val imagesGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_MEDIA_IMAGES
        ) == PackageManager.PERMISSION_GRANTED
        return if (imagesGranted) PhotoAccessLevel.FULL_ACCESS else PhotoAccessLevel.NO_ACCESS
    } else {
        val storageGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.READ_EXTERNAL_STORAGE
        ) == PackageManager.PERMISSION_GRANTED
        return if (storageGranted) PhotoAccessLevel.FULL_ACCESS else PhotoAccessLevel.NO_ACCESS
    }
}

/** Check if a permission is granted. */
private fun checkPermission(context: Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

/** Helper to create a 4-element tuple since Kotlin doesn't have Tuple4. */
private data class Tuple4<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

private fun <A, B, C, D> tuple4(a: A, b: B, c: C, d: D) = Tuple4(a, b, c, d)
