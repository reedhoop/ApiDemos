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

import android.app.NotificationChannel
import android.app.NotificationChannelGroup
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.Bundle
import android.widget.Toast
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
import androidx.compose.material.icons.filled.Notifications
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Demonstrates Notification Channels - required since API 26
 * for posting any notification.
 *
 * Key APIs demonstrated:
 * - [NotificationChannel] for creating channels
 * - [NotificationChannelGroup] for grouping channels
 * - [NotificationManager] for managing channels
 * - 5 Importance levels: MIN, LOW, DEFAULT, HIGH, MAX
 * - Creating, deleting, and sending notifications on channels
 */
class NotificationChannelsDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            NotificationChannelsDemoScreen(onBack = { finish() })
        }
    }
}

/** Channel definitions. */
data class ChannelDef(
    val id: String,
    val name: String,
    val importance: Int,
    val description: String,
)

private val channelDefs = listOf(
    ChannelDef("channel_min", "Min Priority", NotificationManager.IMPORTANCE_MIN,
        "Shows in shade, no alert. Lowest importance."),
    ChannelDef("channel_low", "Low Priority", NotificationManager.IMPORTANCE_LOW,
        "Shows in shade, no sound. Like silent notifications."),
    ChannelDef("channel_default", "Default Priority", NotificationManager.IMPORTANCE_DEFAULT,
        "Shows everywhere, makes sound. Standard notifications."),
    ChannelDef("channel_high", "High Priority", NotificationManager.IMPORTANCE_HIGH,
        "Shows everywhere, makes sound, peeks. Urgent notifications."),
    ChannelDef("channel_max", "Max Priority", NotificationManager.IMPORTANCE_MAX,
        "Shows everywhere, makes sound, peeks, full screen. Critical alerts."),
)

/** Composable for the Notification Channels demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationChannelsDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var statusMessage by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Notification Channels") },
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
        },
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
            item { ChannelsOverviewCard() }

            // Importance Levels Card
            item { ImportanceLevelsCard() }

            // Create Channels Card
            item {
                CreateChannelsCard(
                    onCreateChannels = {
                        createChannels(context)
                        statusMessage = "All channels created!"
                        Toast.makeText(context, "Channels created!", Toast.LENGTH_SHORT).show()
                    },
                    onCreateGroup = {
                        createChannelGroup(context)
                        statusMessage = "Channel group created!"
                        Toast.makeText(context, "Group created!", Toast.LENGTH_SHORT).show()
                    },
                )
            }

            // Send Notifications Card
            item {
                SendNotificationsCard(
                    onSendNotification = { channelDef ->
                        sendNotificationOnChannel(context, channelDef)
                        statusMessage = "Sent on: ${channelDef.name}"
                    },
                )
            }

            // Delete Channels Card
            item {
                DeleteChannelsCard(
                    onDeleteChannels = {
                        deleteAllChannels(context)
                        statusMessage = "All channels deleted!"
                        Toast.makeText(context, "Channels deleted!", Toast.LENGTH_SHORT).show()
                    },
                )
            }

            // Status Card
            item {
                if (statusMessage.isNotEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                    ) {
                        Text(
                            text = statusMessage,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // User Customization Card
            item { UserCustomizationCard() }

            // Code Reference Card
            item {
                ChannelsCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ChannelsOverviewCard() {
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
                    text = "Notification Channels",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Since Android 8.0 (API 26), every notification MUST have a " +
                    "channel. Channels let users customize notification behavior " +
                    "(sound, vibration, importance) per category in system settings. " +
                    "Once created, only the user can modify channel settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ImportanceLevelsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "5 Importance Levels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ImportanceRow("MIN (0)", "Shows in shade only, no alert", Color(0xFF9E9E9E))
            ImportanceRow("LOW (1)", "Shows in shade, no sound", Color(0xFF4CAF50))
            ImportanceRow("DEFAULT (3)", "Shows everywhere, makes sound", Color(0xFF2196F3))
            ImportanceRow("HIGH (4)", "Shows everywhere, sound, peek notification", Color(0xFFFF9800))
            ImportanceRow("MAX (5)", "Full-screen intent, critical alerts only", Color(0xFFF44336))
        }
    }
}

@Composable
private fun ImportanceRow(level: String, desc: String, color: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = color),
            modifier = Modifier.size(8.dp),
        ) {}
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = level,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(0.4f),
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(0.6f),
        )
    }
}

@Composable
private fun CreateChannelsCard(
    onCreateChannels: () -> Unit,
    onCreateGroup: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Create Channels & Groups",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create all 5 importance-level channels and a channel group. " +
                    "Channels are safe to create multiple times (idempotent).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCreateChannels,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create All Channels")
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onCreateGroup,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Create Channel Group")
            }
        }
    }
}

@Composable
private fun SendNotificationsCard(
    onSendNotification: (ChannelDef) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Send Test Notifications",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Send a notification on each channel to see how " +
                    "different importance levels behave:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            channelDefs.forEach { channelDef ->
                FilledTonalButton(
                    onClick = { onSendNotification(channelDef) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                ) {
                    Text("Send on: ${channelDef.name}")
                }
            }
        }
    }
}

@Composable
private fun DeleteChannelsCard(onDeleteChannels: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Delete Channels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Deleting a channel removes it from the settings. " +
                    "If you recreate it with the same ID, it will retain its " +
                    "previous user settings (Android remembers deleted channels).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onDeleteChannels,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Delete All Demo Channels")
            }
        }
    }
}

@Composable
private fun UserCustomizationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "User Customization",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Users can customize each channel in system settings:\n" +
                    "\u2022 Importance level\n" +
                    "\u2022 Sound\n" +
                    "\u2022 Vibration\n" +
                    "\u2022 Show on lock screen\n" +
                    "\u2022 Override Do Not Disturb\n" +
                    "\u2022 Badge (app icon dot)\n\n" +
                    "Apps cannot change these settings after creation. " +
                    "Only the user controls channel behavior.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChannelsCodeReferenceCard() {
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
            CodeSnippet(
                "// Create a notification channel\n" +
                    "val channel = NotificationChannel(\n" +
                    "    channelId,   // unique ID\n" +
                    "    \"Channel Name\", // user-visible name\n" +
                    "    NotificationManager.IMPORTANCE_DEFAULT\n" +
                    ").apply {\n" +
                    "    description = \"Channel description\"\n" +
                    "    enableVibration(true)\n" +
                    "    setShowBadge(true)\n" +
                    "}\n" +
                    "notificationManager.createNotificationChannel(channel)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create a channel group\n" +
                    "val group = NotificationChannelGroup(\n" +
                    "    groupId, \"Group Name\"\n" +
                    ")\n" +
                    "notificationManager\n" +
                    "    .createNotificationChannelGroup(group)\n" +
                    "channel.group = groupId",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Send notification on channel\n" +
                    "val notification = NotificationCompat\n" +
                    "    .Builder(context, channelId)\n" +
                    "    .setSmallIcon(R.drawable.ic_notification)\n" +
                    "    .setContentTitle(\"Title\")\n" +
                    "    .setContentText(\"Message\")\n" +
                    "    .setPriority(NotificationCompat\n" +
                    "        .PRIORITY_DEFAULT) // for < API 26\n" +
                    "    .build()\n" +
                    "NotificationManagerCompat.from(context)\n" +
                    "    .notify(notificationId, notification)",
            )
        }
    }
}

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

/** Creates all demo notification channels. */
private fun createChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    channelDefs.forEach { def ->
        val channel = NotificationChannel(def.id, def.name, def.importance).apply {
            description = def.description
        }
        manager.createNotificationChannel(channel)
    }
}

/** Creates a channel group. */
private fun createChannelGroup(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val group = NotificationChannelGroup("demo_group", "Demo Notifications")
    manager.createNotificationChannelGroup(group)
    // Assign channels to group
    channelDefs.forEach { def ->
        manager.getNotificationChannel(def.id)?.let { channel ->
            channel.group = "demo_group"
            manager.createNotificationChannel(channel)
        }
    }
}

/** Sends a notification on the specified channel. */
private fun sendNotificationOnChannel(context: Context, channelDef: ChannelDef) {
    // Ensure channel exists
    createChannels(context)

    val notificationId = (System.currentTimeMillis() % 10000).toInt()
    val notification = NotificationCompat.Builder(context, channelDef.id)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Channel: ${channelDef.name}")
        .setContentText(channelDef.description)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
}

/** Deletes all demo channels. */
private fun deleteAllChannels(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    channelDefs.forEach { def ->
        manager.deleteNotificationChannel(def.id)
    }
    manager.deleteNotificationChannelGroup("demo_group")
}
