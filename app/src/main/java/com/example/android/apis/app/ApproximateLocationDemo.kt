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
import com.example.android.apis.R
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GpsFixed
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material.icons.filled.WbSunny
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

/**
 * Demonstrates the Android 12+ (API 31) approximate location feature.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.ACCESS_FINE_LOCATION] - Precise GPS location (~10m accuracy)
 * - [Manifest.permission.ACCESS_COARSE_LOCATION] - Approximate location (~3km accuracy)
 * - User choice between precise and approximate on Android 12+
 * - Upgrade from coarse to precise location
 */
class ApproximateLocationDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ApproximateLocationDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Composable for the approximate location demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApproximateLocationDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var fineLocationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }
    var coarseLocationGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.ACCESS_COARSE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    LaunchedEffect(Unit) {
        fineLocationGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        coarseLocationGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    val fineLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions(),
    ) { results ->
        fineLocationGranted = results[Manifest.permission.ACCESS_FINE_LOCATION] == true
        coarseLocationGranted = results[Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    val coarseLocationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        coarseLocationGranted = granted
        // Re-check fine location too
        fineLocationGranted = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_approx_loc_title)) },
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
                LocationOverviewCard()
            }

            // Permission Status Card
            item {
                LocationPermissionStatusCard(
                    fineGranted = fineLocationGranted,
                    coarseGranted = coarseLocationGranted,
                )
            }

            // Visual Comparison Card
            item {
                LocationVisualCard(
                    fineGranted = fineLocationGranted,
                    coarseGranted = coarseLocationGranted,
                )
            }

            // Request Permissions Card
            item {
                LocationRequestCard(
                    fineGranted = fineLocationGranted,
                    coarseGranted = coarseLocationGranted,
                    onRequestFine = {
                        fineLocationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    },
                    onRequestCoarse = {
                        coarseLocationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                    },
                )
            }

            // User Choice Explanation Card
            item {
                UserChoiceCard()
            }

            // Upgrade to Precise Card
            item {
                UpgradeToPreciseCard(
                    coarseGranted = coarseLocationGranted,
                    fineGranted = fineLocationGranted,
                    onUpgrade = {
                        fineLocationLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                            )
                        )
                    },
                )
            }

            // Best Practices Card
            item {
                LocationBestPracticesCard()
            }

            // Code Reference Card
            item {
                LocationCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Card explaining the location permission overview. */
@Composable
fun LocationOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MyLocation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_approx_loc_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_approx_loc_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Two permission comparison
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Fine location
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE3F2FD),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GpsFixed,
                            contentDescription = null,
                            tint = Color(0xFF1565C0),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ACCESS_FINE_LOCATION", // Demo: permission constant
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF0D47A1),
                        )
                        Text(
                            text = "~10m accuracy", // Demo: technical label
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF1565C0),
                        )
                    }
                }
                // Coarse location
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFF8E1),
                    ),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LocationOn,
                            contentDescription = null,
                            tint = Color(0xFFF57F17),
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "ACCESS_COARSE_LOCATION", // Demo: permission constant
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF5D4037),
                        )
                        Text(
                            text = "~3km accuracy", // Demo: technical label
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFF57F17),
                        )
                    }
                }
            }
        }
    }
}

/** Card showing current permission status with colored chips. */
@Composable
fun LocationPermissionStatusCard(
    fineGranted: Boolean,
    coarseGranted: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_approx_loc_status_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Fine location status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    tint = if (fineGranted) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ACCESS_FINE_LOCATION",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                LocationStatusChip(granted = fineGranted)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Coarse location status
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = if (coarseGranted) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ACCESS_COARSE_LOCATION",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.weight(1f),
                )
                LocationStatusChip(granted = coarseGranted)
            }
        }
    }
}

/** Colored status chip for location permission. */
@Composable
fun LocationStatusChip(granted: Boolean) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (granted) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Text(
            text = if (granted) stringResource(R.string.app_approx_loc_granted) else stringResource(R.string.app_approx_loc_denied),
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = if (granted) Color(0xFF2E7D32) else Color(0xFFC62828),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}

/** Card with visual circles showing precise vs approximate accuracy. */
@Composable
fun LocationVisualCard(
    fineGranted: Boolean,
    coarseGranted: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_approx_loc_accuracy_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Precise location circle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Precise circle (small)
                            drawCircle(
                                color = if (fineGranted) Color(0xFF42A5F5) else Color(0xFFBDBDBD),
                                radius = size.minDimension * 0.15f,
                                center = Offset(size.width / 2, size.height / 2),
                            )
                            // Accuracy ring
                            drawCircle(
                                color = if (fineGranted) Color(0xFF42A5F5).copy(alpha = 0.3f)
                                else Color(0xFFBDBDBD).copy(alpha = 0.2f),
                                radius = size.minDimension * 0.25f,
                                center = Offset(size.width / 2, size.height / 2),
                                style = Stroke(width = 4f),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_approx_loc_precise),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (fineGranted) Color(0xFF1565C0) else Color(0xFF757575),
                    )
                    Text(
                        text = "~10m radius", // Demo: technical label
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                // Approximate location circle
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(
                        modifier = Modifier.size(120.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            // Approximate circle (large)
                            drawCircle(
                                color = if (coarseGranted) Color(0xFFFFA726).copy(alpha = 0.2f)
                                else Color(0xFFBDBDBD).copy(alpha = 0.1f),
                                radius = size.minDimension * 0.45f,
                                center = Offset(size.width / 2, size.height / 2),
                            )
                            // Accuracy ring
                            drawCircle(
                                color = if (coarseGranted) Color(0xFFFFA726)
                                else Color(0xFFBDBDBD),
                                radius = size.minDimension * 0.45f,
                                center = Offset(size.width / 2, size.height / 2),
                                style = Stroke(width = 3f),
                            )
                            // Center dot
                            drawCircle(
                                color = if (coarseGranted) Color(0xFFFFA726)
                                else Color(0xFFBDBDBD),
                                radius = size.minDimension * 0.05f,
                                center = Offset(size.width / 2, size.height / 2),
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.app_approx_loc_approximate),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (coarseGranted) Color(0xFFE65100) else Color(0xFF757575),
                    )
                    Text(
                        text = "~3km radius", // Demo: technical label
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

/** Card with permission request buttons. */
@Composable
fun LocationRequestCard(
    fineGranted: Boolean,
    coarseGranted: Boolean,
    onRequestFine: () -> Unit,
    onRequestCoarse: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_approx_loc_request_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_approx_loc_request_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Request Fine Location
            Button(
                onClick = onRequestFine,
                modifier = Modifier.fillMaxWidth(),
                enabled = !fineGranted,
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (fineGranted) stringResource(R.string.app_approx_loc_fine_granted) else stringResource(R.string.app_approx_loc_request_fine))
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Request Coarse Location
            FilledTonalButton(
                onClick = onRequestCoarse,
                modifier = Modifier.fillMaxWidth(),
                enabled = !coarseGranted,
            ) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (coarseGranted) stringResource(R.string.app_approx_loc_coarse_granted) else stringResource(R.string.app_approx_loc_request_coarse))
            }
        }
    }
}

/** Card explaining the Android 12+ permission dialog choices. */
@Composable
fun UserChoiceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_approx_loc_dialog_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_approx_loc_dialog_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Dialog option 1
            DialogOptionRow(
                icon = Icons.Filled.GpsFixed,
                label = stringResource(R.string.app_approx_loc_dialog_opt1_label),
                description = stringResource(R.string.app_approx_loc_dialog_opt1_desc),
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Dialog option 2
            DialogOptionRow(
                icon = Icons.Filled.LocationOn,
                label = stringResource(R.string.app_approx_loc_dialog_opt2_label),
                description = stringResource(R.string.app_approx_loc_dialog_opt2_desc),
                color = Color(0xFFF57F17),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Dialog option 3
            DialogOptionRow(
                icon = Icons.Filled.LocationOn,
                label = stringResource(R.string.app_approx_loc_dialog_opt3_label),
                description = stringResource(R.string.app_approx_loc_dialog_opt3_desc),
                color = Color(0xFFC62828),
            )
        }
    }
}

/** Row showing a dialog option with icon and description. */
@Composable
private fun DialogOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    description: String,
    color: Color,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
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
}

/** Card explaining how to upgrade from coarse to precise location. */
@Composable
fun UpgradeToPreciseCard(
    coarseGranted: Boolean,
    fineGranted: Boolean,
    onUpgrade: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_approx_loc_upgrade_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF6A1B9A),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_approx_loc_upgrade_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(8.dp))

            AnimatedVisibility(
                visible = coarseGranted && !fineGranted,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE1BEE7),
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.GpsFixed,
                            contentDescription = null,
                            tint = Color(0xFF6A1B9A),
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.app_approx_loc_upgrade_note),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF4A148C),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onUpgrade,
                modifier = Modifier.fillMaxWidth(),
                enabled = coarseGranted && !fineGranted,
            ) {
                Icon(
                    imageVector = Icons.Filled.GpsFixed,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    when {
                        fineGranted -> stringResource(R.string.app_approx_loc_upgrade_already)
                        coarseGranted -> stringResource(R.string.app_approx_loc_upgrade_btn)
                        else -> stringResource(R.string.app_approx_loc_grant_coarse_first)
                    }
                )
            }
        }
    }
}

/** Card showing best practices for when to use each permission. */
@Composable
fun LocationBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_best_practices),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_approx_loc_bp_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Weather app
            BestPracticeRow(
                icon = Icons.Filled.WbSunny,
                appType = stringResource(R.string.app_approx_loc_bp_weather),
                recommendation = stringResource(R.string.app_approx_loc_bp_weather_rec),
                color = Color(0xFFFFA726),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Navigation app
            BestPracticeRow(
                icon = Icons.Filled.Navigation,
                appType = stringResource(R.string.app_approx_loc_bp_nav),
                recommendation = stringResource(R.string.app_approx_loc_bp_nav_rec),
                color = Color(0xFF42A5F5),
            )
            Spacer(modifier = Modifier.height(6.dp))

            // Local search
            BestPracticeRow(
                icon = Icons.Filled.LocationOn,
                appType = stringResource(R.string.app_approx_loc_bp_search),
                recommendation = stringResource(R.string.app_approx_loc_bp_search_rec),
                color = Color(0xFF66BB6A),
            )
        }
    }
}

/** Row showing a best practice recommendation. */
@Composable
private fun BestPracticeRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    appType: String,
    recommendation: String,
    color: Color,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appType,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = recommendation,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Card showing code reference for location permissions. */
@Composable
fun LocationCodeReferenceCard() {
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

            // Manifest
            Text(
                text = "AndroidManifest.xml:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            LocationCodeSnippet(
                "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .ACCESS_FINE_LOCATION\" />\n" +
                    "<uses-permission\n" +
                    "  android:name=\"android.permission\n" +
                    "  .ACCESS_COARSE_LOCATION\" />",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Runtime request
            Text(
                text = "Request Fine Location (includes coarse):",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            LocationCodeSnippet(
                "// Request both — user can choose\n" +
                    "// precise or approximate\n" +
                    "requestPermissions(arrayOf(\n" +
                    "  Manifest.permission\n" +
                    "    .ACCESS_FINE_LOCATION,\n" +
                    "  Manifest.permission\n" +
                    "    .ACCESS_COARSE_LOCATION\n" +
                    "))",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Coarse only
            Text(
                text = "Request Coarse Location only:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            LocationCodeSnippet(
                "// Request approximate only\n" +
                    "requestPermissions(arrayOf(\n" +
                    "  Manifest.permission\n" +
                    "    .ACCESS_COARSE_LOCATION\n" +
                    "))",
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Check which is granted
            Text(
                text = "Check granted accuracy:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            LocationCodeSnippet(
                "val fine = checkSelfPermission(\n" +
                    "  Manifest.permission\n" +
                    "  .ACCESS_FINE_LOCATION)\n" +
                    "val coarse = checkSelfPermission(\n" +
                    "  Manifest.permission\n" +
                    "  .ACCESS_COARSE_LOCATION)\n" +
                    "val isPrecise = fine == GRANTED\n" +
                    "val isApprox = coarse == GRANTED\n" +
                    "  && fine != GRANTED",
            )
        }
    }
}

@Composable
private fun LocationCodeSnippet(code: String) {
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
