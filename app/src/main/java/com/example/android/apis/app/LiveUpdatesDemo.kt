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
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
 * Demonstrates the Android 16 Live Updates notification style.
 *
 * Live Updates is a new notification style in Android 16 that enables
 * real-time progress tracking in notifications, similar to iOS Live Activity.
 * Use cases include food delivery, ride-hailing, and sports scores.
 *
 * This is an informational/demo since Live Updates API may require
 * specific system support on Android 16+.
 */
class LiveUpdatesDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            LiveUpdatesDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Delivery step data class. */
data class DeliveryStep(
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LiveUpdatesDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val deliverySteps = listOf(
            DeliveryStep(stringResource(R.string.app_lu_step_order_placed), Icons.Filled.Restaurant, stringResource(R.string.app_lu_step_order_placed_desc)),
            DeliveryStep(stringResource(R.string.app_lu_step_preparing), Icons.Filled.Timer, stringResource(R.string.app_lu_step_preparing_desc)),
            DeliveryStep(stringResource(R.string.app_lu_step_on_the_way), Icons.Filled.DeliveryDining, stringResource(R.string.app_lu_step_on_the_way_desc)),
            DeliveryStep(stringResource(R.string.app_lu_step_delivered), Icons.Filled.CheckCircle, stringResource(R.string.app_lu_step_delivered_desc)),
        )

    var currentStep by remember { mutableIntStateOf(-1) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_live_updates_title)) },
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
            item { LiveUpdatesOverviewCard() }

            // Comparison Card
            item { LiveUpdatesComparisonCard() }

            // Interactive Demo Card
            item {
                DeliverySimulationCard(
                    steps = deliverySteps,
                    currentStep = currentStep,
                    onStepChange = { currentStep = it },
                )
            }

            // Notification Style Card
            item { LiveUpdatesNotificationStyleCard() }

            // API Pattern Card
            item { LiveUpdatesApiPatternCard() }

            // Code Reference Card
            item {
                LiveUpdatesCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun LiveUpdatesOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_lu_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_lu_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF8E1),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(R.string.app_lu_overview_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun LiveUpdatesComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_lu_comparison_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ComparisonRow("Progress", "Static text only", "Real-time progress bar")
            ComparisonRow("Updates", "Replace notification", "In-place update")
            ComparisonRow("Visibility", "May be dismissed", "Pinned to top")
            ComparisonRow("Interaction", "Tap to open app", "Inline actions")
            ComparisonRow("Use Cases", "Simple alerts", "Delivery, rides, sports")
        }
    }
}

@Composable
private fun ComparisonRow(label: String, traditional: String, liveUpdate: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0D47A1),
            modifier = Modifier.width(80.dp),
        )
        Text(
            text = traditional,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF5D4037),
            modifier = Modifier.weight(1f),
        )
        Text(
            text = liveUpdate,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFF2E7D32),
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
fun DeliverySimulationCard(
    steps: List<DeliveryStep>,
    currentStep: Int,
    onStepChange: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_lu_delivery_sim_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFE65100),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_lu_delivery_sim_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFBF360C),
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Progress indicator
            if (currentStep >= 0) {
                LinearProgressIndicator(
                    progress = { (currentStep + 1).toFloat() / steps.size },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(4.dp)),
                    color = Color(0xFFE65100),
                    trackColor = Color(0xFFFFCC80),
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Step indicators
            steps.forEachIndexed { index, step ->
                val isActive = index <= currentStep && currentStep >= 0
                val isCurrent = index == currentStep
                val animatedColor by animateColorAsState(
                    targetValue = if (isActive) Color(0xFFE65100) else Color(0xFFBDBDBD),
                    animationSpec = tween(300),
                    label = "stepColor",
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(animatedColor),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = step.icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = step.label,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal,
                            color = if (isActive) Color(0xFFBF360C) else Color(0xFF9E9E9E),
                        )
                        if (isCurrent) {
                            Text(
                                text = step.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFE65100),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Control buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = {
                        if (currentStep < steps.size - 1) {
                            onStepChange(currentStep + 1)
                        }
                    },
                    enabled = currentStep < steps.size - 1,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFE65100),
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.app_lu_next_step))
                }
                Button(
                    onClick = { onStepChange(-1) },
                    enabled = currentStep >= 0,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF757575),
                    ),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(stringResource(R.string.app_lu_reset))
                }
            }
        }
    }
}

@Composable
fun LiveUpdatesNotificationStyleCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_lu_notif_style_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_lu_notif_style_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(6.dp))
            BulletPointLive(stringResource(R.string.app_lu_notif_bullet_1))
            BulletPointLive(stringResource(R.string.app_lu_notif_bullet_2))
            BulletPointLive(stringResource(R.string.app_lu_notif_bullet_3))
            BulletPointLive(stringResource(R.string.app_lu_notif_bullet_4))
            BulletPointLive(stringResource(R.string.app_lu_notif_bullet_5))
        }
    }
}

@Composable
private fun BulletPointLive(text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF2E7D32)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF2E7D32),
        )
    }
}

@Composable
fun LiveUpdatesApiPatternCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_lu_use_cases_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))
            UseCaseEntry(stringResource(R.string.app_lu_uc_food_delivery), stringResource(R.string.app_lu_uc_food_delivery_desc))
            UseCaseEntry(stringResource(R.string.app_lu_uc_ride_hailing), stringResource(R.string.app_lu_uc_ride_hailing_desc))
            UseCaseEntry(stringResource(R.string.app_lu_uc_sports), stringResource(R.string.app_lu_uc_sports_desc))
            UseCaseEntry(stringResource(R.string.app_lu_uc_transit), stringResource(R.string.app_lu_uc_transit_desc))
            UseCaseEntry(stringResource(R.string.app_lu_uc_workout), stringResource(R.string.app_lu_uc_workout_desc))
        }
    }
}

@Composable
private fun UseCaseEntry(title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Icon(
            imageVector = Icons.Filled.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF7B1FA2),
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
fun LiveUpdatesCodeReferenceCard() {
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
            CodeSnippetLive(
                "// Create a Live Update notification\n" +
                    "val notification = Notification\n" +
                    "  .Builder(context, CHANNEL_ID)\n" +
                    "  .setContentTitle(\"Food Delivery\")\n" +
                    "  .setContentText(\"On the way - ETA 10 min\")\n" +
                    "  .setSmallIcon(R.drawable.ic_delivery)\n" +
                    "  .setStyle(\n" +
                    "    Notification.LiveUpdateStyle()\n" +
                    "      .setProgress(currentStep, totalSteps)\n" +
                    "  )\n" +
                    "  .setOngoing(true)\n" +
                    "  .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetLive(
                "// Update the live notification in-place\n" +
                    "notificationManager.notify(\n" +
                    "  NOTIFICATION_ID,\n" +
                    "  notification.newBuilder()\n" +
                    "    .setContentText(\"Arriving soon!\")\n" +
                    "    .setStyle(\n" +
                    "      Notification.LiveUpdateStyle()\n" +
                    "        .setProgress(nextStep, totalSteps)\n" +
                    "    )\n" +
                    "    .build()\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetLive(
                "// End the live update\n" +
                    "notificationManager.notify(\n" +
                    "  NOTIFICATION_ID,\n" +
                    "  notification.newBuilder()\n" +
                    "    .setOngoing(false)\n" +
                    "    .setContentText(\"Delivered!\")\n" +
                    "    .build()\n" +
                    ")",
            )
        }
    }
}

@Composable
private fun CodeSnippetLive(code: String) {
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
