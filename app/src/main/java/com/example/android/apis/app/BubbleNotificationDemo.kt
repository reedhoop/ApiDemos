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

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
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
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material3.Button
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
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat

/**
 * Demonstrates Bubble Notifications - floating notifications that
 * appear on top of other apps, like chat heads.
 *
 * Key concepts demonstrated:
 * - BubbleMetadata creation pattern
 * - Requirements for bubble Activity (resizeable, embedded)
 * - Notification with BubbleMetadata
 * - Permission requirements (developer option on API 29-30)
 *
 * Note: Bubbles require specific device settings and a target Activity
 * that supports being displayed as a bubble.
 */
class BubbleNotificationDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            BubbleNotificationDemoScreen(onBack = { finish() })
        }
    }
}

/** Composable for the Bubble Notification demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BubbleNotificationDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Bubble Notification") },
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
            item { BubbleOverviewCard() }

            // Requirements Card
            item { BubbleRequirementsCard() }

            // Permission Card
            item { BubblePermissionCard() }

            // How It Works Card
            item { BubbleHowItWorksCard() }

            // Send Bubble Card
            item {
                SendBubbleCard(
                    onSendBubble = {
                        sendBubbleNotification(context)
                        Toast.makeText(
                            context,
                            "Bubble notification sent! Check notification shade.",
                            Toast.LENGTH_LONG,
                        ).show()
                    },
                )
            }

            // Code Reference Card
            item {
                BubbleCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun BubbleOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "What are Bubble Notifications?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Bubbles are a special type of notification that float on top " +
                    "of other apps, similar to chat heads in messaging apps. They were " +
                    "introduced in Android 10 (API 29) and expanded in Android 12 (API 31).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key characteristics:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\u2022 Float on top of other app content\n" +
                    "\u2022 Expand to show an Activity when tapped\n" +
                    "\u2022 Collapse to a small icon when dismissed\n" +
                    "\u2022 Ideal for ongoing conversations or tasks\n" +
                    "\u2022 Users can choose which apps show bubbles",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BubbleRequirementsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Requirements for Bubbles",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "To create a bubble notification, you need:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            RequirementRow("1", "A Notification with a valid NotificationChannel")
            RequirementRow("2", "BubbleMetadata with a PendingIntent targeting an Activity")
            RequirementRow("3", "The target Activity must be resizeable (android:resizeableActivity=\"true\")")
            RequirementRow("4", "The Activity must support embedding (not launchExclusive)")
            RequirementRow("5", "A small icon for the collapsed bubble state")
        }
    }
}

@Composable
private fun RequirementRow(num: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = "$num. ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BubblePermissionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Permission Requirements",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "API 29-30 (Android 10-11):",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Bubbles are a developer option. Users must enable " +
                    "\"Show bubbles\" in Developer Settings. Only the app's own " +
                    "notifications can be bubbled during development.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "API 31+ (Android 12+):",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "Bubbles are enabled by default. Users can control which " +
                    "apps can show bubbles in notification settings. Apps using " +
                    "the conversation notification style are automatically eligible.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BubbleHowItWorksCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "How Bubbles Work",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "1. Create a NotificationChannel (required since API 26)\n" +
                    "2. Create a PendingIntent targeting your bubble Activity\n" +
                    "3. Create BubbleMetadata with the PendingIntent and icon\n" +
                    "4. Set BubbleMetadata on your Notification\n" +
                    "5. Post the notification via NotificationManager\n" +
                    "6. The system shows the bubble on screen\n" +
                    "7. User taps to expand, or dismisses to collapse",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SendBubbleCard(onSendBubble: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Send Bubble Notification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Send a test bubble notification. The bubble will appear " +
                    "in the notification shade. On supported devices with bubbles " +
                    "enabled, it will float on screen as a chat head.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSendBubble,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.ChatBubble,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Send Bubble Notification")
            }
        }
    }
}

@Composable
private fun BubbleCodeReferenceCard() {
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
                "// Create the bubble intent\n" +
                    "val target = Intent(context,\n" +
                    "    BubbleActivity::class.java)\n" +
                    "val bubbleIntent = PendingIntent.getActivity(\n" +
                    "    context, 0, target,\n" +
                    "    PendingIntent.FLAG_UPDATE_CURRENT\n" +
                    "        or PendingIntent.FLAG_IMMUTABLE)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create BubbleMetadata\n" +
                    "val bubbleData = Notification\n" +
                    "    .BubbleMetadata.Builder(\n" +
                    "        bubbleIntent,\n" +
                    "        Icon.createWithResource(\n" +
                    "            context, R.drawable.ic_bubble))\n" +
                    "    .setDesiredHeight(600) // dp\n" +
                    "    .setAutoExpandBubble(true)\n" +
                    "    .setSuppressNotification(true)\n" +
                    "    .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create notification with bubble\n" +
                    "val notification = NotificationCompat\n" +
                    "    .Builder(context, channelId)\n" +
                    "    .setSmallIcon(R.drawable.ic_notification)\n" +
                    "    .setContentTitle(\"New Message\")\n" +
                    "    .setContentText(\"Tap to open chat\")\n" +
                    "    .setBubbleMetadata(bubbleData)\n" +
                    "    .setCategory(Notification.CATEGORY_MESSAGE)\n" +
                    "    .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// AndroidManifest.xml requirements\n" +
                    "<activity\n" +
                    "    android:name=\".BubbleActivity\"\n" +
                    "    android:resizeableActivity=\"true\"\n" +
                    "    android:allowEmbedded=\"true\" />",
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

/** Sends a bubble notification. */
private fun sendBubbleNotification(context: Context) {
    val channelId = "bubble_channel"
    val notificationId = 9001

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
        as NotificationManager

    // Create channel
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Bubble Notifications",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Channel for bubble notification demos"
        }
        notificationManager.createNotificationChannel(channel)
    }

    // Create notification with bubble metadata (API 29+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val bubbleIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, BubbleNotificationDemo::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val bubbleData = Notification.BubbleMetadata.Builder(
            bubbleIntent,
            android.graphics.drawable.Icon.createWithResource(
                context,
                android.R.drawable.ic_dialog_info,
            ),
        )
            .setDesiredHeight(600)
            .build()

        val notification = Notification.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Bubble Chat")
            .setContentText("You have a new message!")
            .setBubbleMetadata(bubbleData)
            .setCategory(Notification.CATEGORY_MESSAGE)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    } else {
        Toast.makeText(context, "Bubbles require Android 10+", Toast.LENGTH_SHORT).show()
    }
}
