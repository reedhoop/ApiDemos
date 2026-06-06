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
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeliveryDining
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/**
 * Demonstrates the Android 13+ (API 33) POST_NOTIFICATIONS runtime permission
 * using a realistic "Food Delivery Order Tracking" scenario.
 *
 * Key APIs demonstrated:
 * - [ActivityResultContracts.RequestPermission] for requesting POST_NOTIFICATIONS
 * - [PackageManager.PERMISSION_GRANTED] / [Context.checkSelfPermission] for status checks
 * - [Activity.shouldShowRequestPermissionRationale] for detecting denial state
 * - [NotificationCompat] with [NotificationChannel] for sending notifications
 * - [Settings.ACTION_APP_NOTIFICATION_SETTINGS] for redirecting to system settings
 */
class NotificationPermissionDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            NotificationPermissionDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Composable for the notification permission demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationPermissionDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val permission = android.Manifest.permission.POST_NOTIFICATIONS
    var permissionGranted by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
        )
    }
    var showRationale by remember { mutableStateOf(false) }
    var permanentlyDenied by remember { mutableStateOf(false) }

    // Refresh permission state on resume
    LaunchedEffect(Unit) {
        permissionGranted = ContextCompat.checkSelfPermission(context, permission) ==
            PackageManager.PERMISSION_GRANTED
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        permissionGranted = granted
        if (!granted) {
            // Check if we should show rationale — if false and not granted,
            // the user checked "Don't ask again"
            showRationale = (context as ComponentActivity)
                .shouldShowRequestPermissionRationale(permission)
            permanentlyDenied = !showRationale
        } else {
            showRationale = false
            permanentlyDenied = false
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Notification Permission") },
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
            // Permission Status Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                PermissionStatusCard(granted = permissionGranted)
            }

            // Request Permission Card
            item {
                RequestPermissionCard(
                    granted = permissionGranted,
                    showRationale = showRationale,
                    permanentlyDenied = permanentlyDenied,
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(permission)
                        } else {
                            permissionGranted = true
                        }
                    },
                )
            }

            // Send Test Notification Card
            item {
                SendNotificationCard(
                    enabled = permissionGranted,
                    onSend = {
                        sendTestNotification(context)
                        Toast.makeText(context, "Notification sent!", Toast.LENGTH_SHORT).show()
                    },
                )
            }

            // Notification Channel Info Card
            item {
                ChannelInfoCard()
            }

            // Permission Settings Redirect Card
            item {
                SettingsRedirectCard(
                    onOpenSettings = {
                        val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                            putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        }
                        context.startActivity(intent)
                    },
                )
            }

            // Code Reference Card
            item {
                CodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Card showing the current permission status with a visual indicator. */
@Composable
fun PermissionStatusCard(granted: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (granted) {
                Color(0xFFE8F5E9) // Light green
            } else {
                Color(0xFFFFEBEE) // Light red
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
            ) {
                Icon(
                    imageVector = if (granted) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (granted) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(40.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = if (granted) "Permission Granted" else "Permission Denied",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (granted) Color(0xFF2E7D32) else Color(0xFFC62828),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (granted) {
                        "POST_NOTIFICATIONS permission is granted. You can send notifications."
                    } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        "POST_NOTIFICATIONS permission is required on Android 13+ to show notifications."
                    } else {
                        "On Android 12 and below, no runtime permission is needed."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Card with the request permission button and rationale info. */
@Composable
fun RequestPermissionCard(
    granted: Boolean,
    showRationale: Boolean,
    permanentlyDenied: Boolean,
    onRequestPermission: () -> Unit,
) {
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
                    text = "Request Permission",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "On Android 13 (API 33) and above, apps must request the " +
                    "POST_NOTIFICATIONS runtime permission before posting notifications. " +
                    "On earlier versions, notifications work without a runtime permission.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                Button(
                    onClick = onRequestPermission,
                    enabled = !granted,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(if (granted) "Permission Already Granted" else "Request POST_NOTIFICATIONS")
                }
            } else {
                FilledTonalButton(
                    onClick = {},
                    enabled = false,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Not required below Android 13")
                }
            }

            // Should Show Rationale
            AnimatedVisibility(
                visible = showRationale,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFF8E1),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFF57F17),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "shouldShowRequestPermissionRationale() = true\n" +
                                    "The user previously denied the permission. " +
                                    "Explain why notifications are needed before asking again.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF5D4037),
                            )
                        }
                    }
                }
            }

            // Permanently Denied
            AnimatedVisibility(
                visible = permanentlyDenied,
                enter = fadeIn(),
                exit = fadeOut(),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFFFEBEE),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Warning,
                                contentDescription = null,
                                tint = Color(0xFFC62828),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Permission permanently denied. The user selected " +
                                    "\"Don't ask again\". You must direct them to Settings " +
                                    "to re-enable notifications.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFB71C1C),
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Card for sending a test notification (food delivery scenario). */
@Composable
fun SendNotificationCard(enabled: Boolean, onSend: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.DeliveryDining,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Send Test Notification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Simulate a food delivery notification. This will post a " +
                    "notification to the \"order_updates\" channel with a realistic " +
                    "order tracking message.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Notification preview
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.DeliveryDining,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Order Update",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Your pizza is on the way! \uD83C\uDF55 Estimated delivery: 15 min",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSend,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Notifications,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (enabled) "Send Notification" else "Grant Permission First")
            }
        }
    }
}

/** Card showing notification channel information. */
@Composable
fun ChannelInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Notification Channel",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ChannelInfoRow("Channel ID", "order_updates")
            ChannelInfoRow("Importance", "DEFAULT (shows everywhere, makes sound)")
            ChannelInfoRow("Required Since", "Android 8.0 (API 26)")
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Notification channels are required on API 26+. They let users " +
                    "customize notification behavior per channel in system settings.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ChannelInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = "$label: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Card with a button to open app notification settings. */
@Composable
fun SettingsRedirectCard(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Notification Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Open the system notification settings for this app. " +
                    "Use this when the user has permanently denied the permission " +
                    "and you need to direct them to re-enable notifications manually.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedButton(
                onClick = onOpenSettings,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Open App Notification Settings")
            }
        }
    }
}

/** Card showing key API code snippets. */
@Composable
fun CodeReferenceCard() {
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
                "// Check permission\n" +
                    "if (ContextCompat.checkSelfPermission(this,\n" +
                    "    Manifest.permission.POST_NOTIFICATIONS)\n" +
                    "    == PackageManager.PERMISSION_GRANTED)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Request permission (Compose)\n" +
                    "val launcher = rememberLauncherForActivityResult(\n" +
                    "    ActivityResultContracts.RequestPermission()\n" +
                    ") { granted -> /* handle result */ }",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Check rationale\n" +
                    "shouldShowRequestPermissionRationale(\n" +
                    "    Manifest.permission.POST_NOTIFICATIONS)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Open notification settings\n" +
                    "Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)\n" +
                    "    .putExtra(EXTRA_APP_PACKAGE, packageName)",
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

/** Creates the notification channel and sends a test notification. */
private fun sendTestNotification(context: Context) {
    val channelId = "order_updates"
    val notificationId = 2001

    val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE)
        as NotificationManager

    // Create channel (required on API 26+, safe to call multiple times)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
        val channel = NotificationChannel(
            channelId,
            "Order Updates",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "Notifications for food delivery order updates"
        }
        notificationManager.createNotificationChannel(channel)
    }

    // Build and send notification
    val notification = NotificationCompat.Builder(context, channelId)
        .setSmallIcon(android.R.drawable.ic_dialog_info)
        .setContentTitle("Order Update")
        .setContentText("Your pizza is on the way! \uD83C\uDF55 Estimated delivery: 15 min")
        .setPriority(NotificationCompat.PRIORITY_DEFAULT)
        .setAutoCancel(true)
        .build()

    NotificationManagerCompat.from(context).notify(notificationId, notification)
}
