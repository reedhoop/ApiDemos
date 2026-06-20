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

import android.content.ComponentName
import android.graphics.drawable.Icon
import android.os.Build
import android.os.Bundle
import android.service.quicksettings.TileService
import com.example.android.apis.R
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Lightbulb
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

/**
 * Demonstrates Quick Settings Tiles - custom tiles that appear in the
 * Android status bar pull-down panel.
 *
 * Quick Settings Tiles are available since API 24 (Android 7.0 Nougat).
 * They allow apps to provide quick toggles or actions that users can
 * access by pulling down the status bar and swiping to the quick settings panel.
 *
 * Key APIs demonstrated:
 * - [TileService] for creating custom quick settings tiles
 * - Tile states: STATE_ACTIVE, STATE_INACTIVE, STATE_UNAVAILABLE
 * - Tile lifecycle: onTileAdded, onTileRemoved, onStartListening, onStopListening, onClick
 * - Communication between TileService and Activity via shared singleton
 *
 * Android 12+ enhancements:
 * - Apps can request to add tiles directly via StatusBarManager
 * - requestListeningState() to update tile when not visible
 */
class QuickSettingsTileDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            QuickSettingsTileDemoScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuickSettingsTileDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_qs_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                    }
                },
                scrollBehavior = scrollBehavior
            )
        },
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { Spacer(Modifier.height(4.dp)) }

            item { QsOverviewSection() }
            item { QsHowItWorksSection() }
            item { QsTileStatesSection() }
            item { QsInteractiveDemoSection() }
            item { QsLifecycleSection() }
            item { QsCodeReferenceSection() }
            item { QsEventLogSection() }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QsOverviewSection() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(Modifier.width(12.dp))
                Text(
                    stringResource(R.string.app_qs_overview_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.app_qs_overview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.app_qs_overview_scenario),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
private fun QsHowItWorksSection() {
    QsSectionCard(title = stringResource(R.string.app_qs_how_title), icon = Icons.Default.Notifications) {
        val steps = listOf(
            stringResource(R.string.app_qs_how_step1),
            stringResource(R.string.app_qs_how_step2),
            stringResource(R.string.app_qs_how_step3),
            stringResource(R.string.app_qs_how_step4),
            stringResource(R.string.app_qs_how_step5)
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            steps.forEach { step ->
                Text(
                    step,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Card(
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    stringResource(R.string.app_qs_how_enhancement_title),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    stringResource(R.string.app_qs_how_enhancement_desc),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

@Composable
private fun QsTileStatesSection() {
    QsSectionCard(title = stringResource(R.string.app_qs_states_title), icon = Icons.Default.CheckCircle) {
        Text(
            stringResource(R.string.app_qs_states_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        QsTileStateRow(
            color = Color(0xFF4CAF50),
            label = "STATE_ACTIVE", // Demo: technical identifier
            description = stringResource(R.string.app_qs_state_active_desc),
            icon = Icons.Default.Lightbulb,
            iconTint = Color(0xFFFFC107)
        )
        Spacer(Modifier.height(8.dp))

        QsTileStateRow(
            color = MaterialTheme.colorScheme.outline,
            label = "STATE_INACTIVE", // Demo: technical identifier
            description = stringResource(R.string.app_qs_state_inactive_desc),
            icon = Icons.Outlined.Lightbulb,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))

        QsTileStateRow(
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f),
            label = "STATE_UNAVAILABLE", // Demo: technical identifier
            description = stringResource(R.string.app_qs_state_unavailable_desc),
            icon = Icons.Outlined.Lightbulb,
            iconTint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        )
    }
}

@Composable
private fun QsTileStateRow(
    color: Color,
    label: String,
    description: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(color.copy(alpha = 0.15f))
                .border(1.dp, color, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(Modifier.width(12.dp))
        Column {
            Text(
                label,
                style = MaterialTheme.typography.labelLarge,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold
            )
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun QsInteractiveDemoSection() {
    val context = LocalContext.current
    var isTileActive by remember { mutableStateOf(TileEventLogger.isTileActive) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            isTileActive = TileEventLogger.isTileActive
        }
    }

    QsSectionCard(title = stringResource(R.string.app_qs_interactive_title), icon = Icons.Default.Lightbulb) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val infiniteTransition = rememberInfiniteTransition(label = "glow")
            val glowAlpha by infiniteTransition.animateFloat(
                initialValue = 0.4f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(
                    animation = tween(1000, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "glowAlpha"
            )

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(
                        if (isTileActive) Color(0xFFFFC107).copy(alpha = glowAlpha * 0.3f)
                        else MaterialTheme.colorScheme.surfaceVariant
                    )
                    .border(
                        width = 2.dp,
                        color = if (isTileActive) Color(0xFFFFC107) else MaterialTheme.colorScheme.outline,
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    if (isTileActive) Icons.Default.Lightbulb else Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = if (isTileActive) Color(0xFFFFC107) else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            if (isTileActive) stringResource(R.string.app_qs_light_on) else stringResource(R.string.app_qs_light_off),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = if (isTileActive) Color(0xFF4CAF50) else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(16.dp))

        Button(
            onClick = {
                TileEventLogger.isTileActive = !TileEventLogger.isTileActive
                isTileActive = TileEventLogger.isTileActive
                TileEventLogger.log(
                    "Activity toggled tile: ${if (isTileActive) "OFF → ON" else "ON → OFF"}"
                )
                DemoTileService.requestListening(context)
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isTileActive) Color(0xFFFFC107) else MaterialTheme.colorScheme.primary
            )
        ) {
            Icon(
                if (isTileActive) Icons.Outlined.Lightbulb else Icons.Default.Lightbulb,
                contentDescription = null
            )
            Spacer(Modifier.width(8.dp))
            Text(if (isTileActive) stringResource(R.string.app_qs_turn_off) else stringResource(R.string.app_qs_turn_on))
        }

        Spacer(Modifier.height(8.dp))

        FilledTonalButton(
            onClick = {
                DemoTileService.requestListening(context)
                TileEventLogger.log("Activity requested listening state update")
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(stringResource(R.string.app_qs_request_update))
        }

        Spacer(Modifier.height(8.dp))

        if (Build.VERSION.SDK_INT >= 33) {
            OutlinedButton(
                onClick = {
                    requestAddTileApi33(context)
                    TileEventLogger.log("Activity requested to add tile to Quick Settings")
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.app_qs_request_add))
            }
        }

        Spacer(Modifier.height(8.dp))

        Text(
            stringResource(R.string.app_qs_tip),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun QsLifecycleSection() {
    QsSectionCard(title = stringResource(R.string.app_qs_lifecycle_title), icon = Icons.Default.Settings) {
        Text(
            stringResource(R.string.app_qs_lifecycle_desc),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))

        val lifecycleEvents = listOf(
            QsLifecycleEvent("onTileAdded()", stringResource(R.string.app_qs_lifecycle_added_desc), Color(0xFF4CAF50)),
            QsLifecycleEvent("onTileRemoved()", stringResource(R.string.app_qs_lifecycle_removed_desc), Color(0xFFF44336)),
            QsLifecycleEvent("onStartListening()", stringResource(R.string.app_qs_lifecycle_start_desc), Color(0xFF2196F3)),
            QsLifecycleEvent("onStopListening()", stringResource(R.string.app_qs_lifecycle_stop_desc), Color(0xFFFF9800)),
            QsLifecycleEvent("onClick()", stringResource(R.string.app_qs_lifecycle_click_desc), Color(0xFF9C27B0)),
            QsLifecycleEvent("onDestroy()", stringResource(R.string.app_qs_lifecycle_destroy_desc), Color(0xFF795548))
        )

        lifecycleEvents.forEach { event ->
            Row(
                modifier = Modifier.padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(event.color)
                )
                Spacer(Modifier.width(8.dp))
                Column {
                    Text(
                        event.method,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        event.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QsCodeReferenceSection() {
    QsSectionCard(title = stringResource(R.string.app_code_reference), icon = Icons.Default.Settings) {
        // Demo: code snippet
        QsCodeBlock(
            title = stringResource(R.string.app_qs_code_tile_service),
            code = """class DemoTileService : TileService() {
    override fun onStartListening() {
        super.onStartListening()
        // Update tile when it becomes visible
        qsTile?.state = if (isActive) Tile.STATE_ACTIVE
                         else Tile.STATE_INACTIVE
        qsTile?.updateTile()
    }

    override fun onClick() {
        super.onClick()
        // Toggle state on tap
        val isActive = qsTile?.state == Tile.STATE_ACTIVE
        qsTile?.state = if (isActive) Tile.STATE_INACTIVE
                         else Tile.STATE_ACTIVE
        qsTile?.updateTile()
    }
}"""
        )

        Spacer(Modifier.height(12.dp))

        QsCodeBlock(
            title = stringResource(R.string.app_qs_code_manifest),
            code = """<service
    android:name=".app.DemoTileService"
    android:label="Smart Light"
    android:icon="@drawable/ic_qs_demo_tile"
    android:exported="true"
    android:permission="android.permission
        .BIND_QUICK_SETTINGS_TILE">
    <intent-filter>
        <action android:name="android.service
            .quicksettings.action.QS_TILE" />
    </intent-filter>
</service>"""
        )

        Spacer(Modifier.height(12.dp))

        QsCodeBlock(
            title = stringResource(R.string.app_qs_code_state_mgmt),
            code = """// Access the current tile
val tile = qsTile

// Set state (ACTIVE, INACTIVE, UNAVAILABLE)
tile.state = Tile.STATE_ACTIVE

// Update label and icon
tile.label = "Smart Light On"
tile.icon = Icon.createWithResource(
    this, R.drawable.ic_qs_demo_tile
)

// Apply changes
tile.updateTile()"""
        )
    }
}

@Composable
private fun QsEventLogSection() {
    var events by remember { mutableStateOf(TileEventLogger.events) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(500)
            events = TileEventLogger.events
        }
    }

    QsSectionCard(title = stringResource(R.string.app_qs_event_log_title), icon = Icons.Default.Notifications) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                stringResource(R.string.app_qs_event_count, events.size),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = {
                    TileEventLogger.clear()
                    events = emptyList()
                }
            ) {
                Text(stringResource(R.string.app_qs_clear_log))
            }
        }

        Spacer(Modifier.height(8.dp))

        if (events.isEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        stringResource(R.string.app_qs_no_events),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.app_qs_no_events_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                events.take(15).forEach { event ->
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            event.timestamp,
                            style = MaterialTheme.typography.labelSmall,
                            fontFamily = FontFamily.Monospace,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.width(80.dp)
                        )
                        Text(
                            event.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (events.size > 15) {
                    Text(
                        stringResource(R.string.app_qs_more_events, events.size - 15),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun QsSectionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))
            content()
        }
    }
}

@Composable
private fun QsCodeBlock(title: String, code: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
    Spacer(Modifier.height(4.dp))
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF1E1E1E)
        ),
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            code,
            modifier = Modifier.padding(12.dp),
            style = MaterialTheme.typography.bodySmall.copy(
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp
            ),
            color = Color(0xFFD4D4D4)
        )
    }
}

private data class QsLifecycleEvent(
    val method: String,
    val description: String,
    val color: Color
)

/**
 * Request to add the tile to Quick Settings on API 33+.
 */
private fun requestAddTileApi33(context: android.content.Context) {
    if (Build.VERSION.SDK_INT >= 33) {
        try {
            val statusBarManager = context.getSystemService(android.app.StatusBarManager::class.java)
            val componentName = ComponentName(context, DemoTileService::class.java)
            statusBarManager.requestAddTileService(
                componentName,
                context.getString(R.string.app_qs_smart_light), // Demo: tile label
                Icon.createWithResource(context, R.drawable.ic_qs_demo_tile),
                context.mainExecutor,
                { }
            )
        } catch (e: Exception) {
            TileEventLogger.log("requestAddTileService failed: ${e.message}")
        }
    }
}
