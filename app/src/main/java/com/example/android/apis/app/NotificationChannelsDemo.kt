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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.android.apis.R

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
    val nameResId: Int,
    val importance: Int,
    val descriptionResId: Int,
)

private val channelDefs = listOf(
    ChannelDef("channel_min", R.string.app_notification_channel_min_name, NotificationManager.IMPORTANCE_MIN,
        R.string.app_notification_channel_min_desc),
    ChannelDef("channel_low", R.string.app_notification_channel_low_name, NotificationManager.IMPORTANCE_LOW,
        R.string.app_notification_channel_low_desc),
    ChannelDef("channel_default", R.string.app_notification_channel_default_name, NotificationManager.IMPORTANCE_DEFAULT,
        R.string.app_notification_channel_default_desc),
    ChannelDef("channel_high", R.string.app_notification_channel_high_name, NotificationManager.IMPORTANCE_HIGH,
        R.string.app_notification_channel_high_desc),
    ChannelDef("channel_max", R.string.app_notification_channel_max_name, NotificationManager.IMPORTANCE_MAX,
        R.string.app_notification_channel_max_desc),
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
                title = { Text(stringResource(R.string.app_notification_channels_title)) },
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
                        statusMessage = context.getString(R.string.app_notification_channels_all_created)
                        Toast.makeText(context, context.getString(R.string.app_notification_channels_created_toast), Toast.LENGTH_SHORT).show()
                    },
                    onCreateGroup = {
                        createChannelGroup(context)
                        statusMessage = context.getString(R.string.app_notification_channels_group_created)
                        Toast.makeText(context, context.getString(R.string.app_notification_channels_group_created_toast), Toast.LENGTH_SHORT).show()
                    },
                )
            }

            // Send Notifications Card
            item {
                SendNotificationsCard(
                    onSendNotification = { channelDef ->
                        sendNotificationOnChannel(context, channelDef)
                        statusMessage = context.getString(R.string.app_notification_channels_sent_on, context.getString(channelDef.nameResId))
                    },
                )
            }

            // Delete Channels Card
            item {
                DeleteChannelsCard(
                    onDeleteChannels = {
                        deleteAllChannels(context)
                        statusMessage = context.getString(R.string.app_notification_channels_all_deleted)
                        Toast.makeText(context, context.getString(R.string.app_notification_channels_deleted_toast), Toast.LENGTH_SHORT).show()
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
                    text = stringResource(R.string.app_notification_channels_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_notification_channels_overview_desc),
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
                text = stringResource(R.string.app_notification_channels_importance_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ImportanceRow("MIN (0)", stringResource(R.string.app_notification_channels_min_desc), Color(0xFF9E9E9E))
            ImportanceRow("LOW (1)", stringResource(R.string.app_notification_channels_low_desc), Color(0xFF4CAF50))
            ImportanceRow("DEFAULT (3)", stringResource(R.string.app_notification_channels_default_desc), Color(0xFF2196F3))
            ImportanceRow("HIGH (4)", stringResource(R.string.app_notification_channels_high_desc), Color(0xFFFF9800))
            ImportanceRow("MAX (5)", stringResource(R.string.app_notification_channels_max_desc), Color(0xFFF44336))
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
                text = stringResource(R.string.app_notification_channels_create_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_notification_channels_create_desc),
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
                Text(stringResource(R.string.app_notification_channels_create_all))
            }
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = onCreateGroup,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.app_notification_channels_create_group))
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
                text = stringResource(R.string.app_notification_channels_send_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_notification_channels_send_desc),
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
                    Text(stringResource(R.string.app_notification_channels_send_on, stringResource(channelDef.nameResId)))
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
                text = stringResource(R.string.app_notification_channels_delete_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_notification_channels_delete_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onDeleteChannels,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.app_notification_channels_delete_all))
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
                text = stringResource(R.string.app_notification_channels_customization_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_notification_channels_customization_desc),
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
                text = stringResource(R.string.app_code_reference),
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
        val channel = NotificationChannel(def.id, context.getString(def.nameResId), def.importance).apply {
            description = context.getString(def.descriptionResId)
        }
        manager.createNotificationChannel(channel)
    }
}

/** Creates a channel group. */
private fun createChannelGroup(context: Context) {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
    val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    val group = NotificationChannelGroup("demo_group", context.getString(R.string.app_notification_channel_group_name))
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
        .setContentTitle(context.getString(R.string.app_notification_channel_title_prefix, context.getString(channelDef.nameResId)))
        .setContentText(context.getString(channelDef.descriptionResId))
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
