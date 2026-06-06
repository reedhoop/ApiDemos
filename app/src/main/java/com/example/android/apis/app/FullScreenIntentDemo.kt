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
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.draw.clip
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
 * Demonstrates the Android 14+ (API 34) Full Screen Intent permission changes.
 *
 * Key APIs demonstrated:
 * - [Manifest.permission.USE_FULL_SCREEN_INTENT] (API 34+)
 * - Checking if the permission is granted
 * - Proper usage for eligible apps (phone calls, alarms)
 * - Notification builder with fullScreenIntent
 * - Consequences of improper use
 */
class FullScreenIntentDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            FullScreenIntentDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

private const val CHANNEL_ID = "full_screen_intent_demo"
private const val NOTIFICATION_ID = 1001

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenIntentDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var permissionGranted by remember {
        mutableStateOf(checkFullScreenIntentPermission(context))
    }
    var notificationSent by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Full Screen Intent") },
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
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item {
                OverviewCardFullScreen()
            }

            // Permission Status Card
            item {
                PermissionStatusCardFSI(
                    granted = permissionGranted,
                    onRefresh = {
                        permissionGranted = checkFullScreenIntentPermission(context)
                    },
                )
            }

            // Eligible Use Cases Card
            item {
                EligibleUseCasesCard()
            }

            // Demo Card
            item {
                DemoCardFSI(
                    permissionGranted = permissionGranted,
                    onSendNotification = {
                        sendFullScreenNotification(context)
                        notificationSent = true
                    },
                    notificationSent = notificationSent,
                )
            }

            // Warning Card
            item {
                WarningCardFSI()
            }

            // Code Reference Card
            item {
                CodeReferenceCardFSI()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardFullScreen() {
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
                    text = "Full Screen Intent (API 34+)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Starting with Android 14, the USE_FULL_SCREEN_INTENT permission " +
                    "is no longer automatically granted to all apps. Only apps with a " +
                    "qualifying role (phone calls, alarms) receive this permission by " +
                    "default. Other apps must explicitly request it and may be denied.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun PermissionStatusCardFSI(
    granted: Boolean,
    onRefresh: () -> Unit,
) {
    val (bgColor, textColor, statusText) = if (granted) {
        Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Granted")
    } else {
        Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "Denied")
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "USE_FULL_SCREEN_INTENT Permission",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(if (granted) Color(0xFF4CAF50) else Color(0xFFEF5350)),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = statusText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = textColor,
                )
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (granted) {
                        "This app has permission to show full-screen intents. " +
                            "On Android 14+, this is only auto-granted to apps with " +
                            "the CALL_REDIRECTION or DIALER role."
                    } else {
                        "This app does not have the USE_FULL_SCREEN_INTENT permission. " +
                            "Only phone, alarm, and similar critical apps are eligible."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.8f),
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "On Android 13 and below, this permission is automatically " +
                        "granted to all apps that declare it in the manifest.",
                    style = MaterialTheme.typography.bodySmall,
                    color = textColor.copy(alpha = 0.8f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) {
                Text("Refresh Permission Status")
            }
        }
    }
}

@Composable
fun EligibleUseCasesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Eligible Use Cases",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "On Android 14+, USE_FULL_SCREEN_INTENT is only appropriate for:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(6.dp))

            EligibleItem("Phone Calls", "Incoming call notifications that must be answered immediately")
            EligibleItem("Alarms", "Active alarm notifications that require user interaction")
            EligibleItem("Emergency Alerts", "Critical safety notifications that need immediate attention")

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Apps that automatically qualify (auto-granted):",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFBBDEFB)),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = "\u2022 Apps with CALL_REDIRECTION role\n" +
                            "\u2022 Apps with DIALER role (default phone app)\n" +
                            "\u2022 Apps installed before Android 14 (grandfathered)",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF0D47A1),
                    )
                }
            }
        }
    }
}

@Composable
private fun EligibleItem(title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(CircleShape)
                .background(Color(0xFF1565C0)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF1565C0),
            )
        }
    }
}

@Composable
fun DemoCardFSI(
    permissionGranted: Boolean,
    onSendNotification: () -> Unit,
    notificationSent: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Demo: Full-Screen Notification",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Send a full-screen notification simulating an incoming call. " +
                    "This demonstrates the fullScreenIntent pattern used by phone apps.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Simulated call notification preview
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF1B5E20),
                ),
                shape = RoundedCornerShape(12.dp),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Call,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(40.dp),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Incoming Call",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                    )
                    Text(
                        text = "+1 (555) 012-3456",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onSendNotification,
                modifier = Modifier.fillMaxWidth(),
                enabled = permissionGranted,
            ) {
                Icon(
                    imageVector = Icons.Filled.Call,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (notificationSent) "Send Again" else "Send Full-Screen Notification")
            }
            if (!permissionGranted) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Permission not granted. On a real device, only eligible apps " +
                        "(phone, alarm) would receive this permission.",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

@Composable
fun WarningCardFSI() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFEBEE),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Warning,
                    contentDescription = null,
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Important Warning",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFB71C1C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Improper use of USE_FULL_SCREEN_INTENT can result in:",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFC62828),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "\u2022 Google Play Store rejection — apps that don't qualify " +
                    "will be rejected during review\n" +
                    "\u2022 Permission revoked by the system — users can revoke this " +
                    "permission in settings\n" +
                    "\u2022 Poor user experience — full-screen interruptions for " +
                    "non-critical notifications frustrate users\n" +
                    "\u2022 On Android 14+, non-eligible apps can still declare the " +
                    "permission but it will be DENIED by default",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC62828),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Alternative: Use heads-up notifications (IMPORTANCE_HIGH) " +
                    "for non-critical alerts that need attention but don't require " +
                    "taking over the entire screen.",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFB71C1C),
            )
        }
    }
}

@Composable
fun CodeReferenceCardFSI() {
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
            CodeSnippetFSI(
                "// AndroidManifest.xml\n" +
                    "<uses-permission android:name=\n" +
                    "  \"android.permission.USE_FULL_SCREEN_INTENT\" />",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetFSI(
                "// Check permission (API 34+)\n" +
                    "val granted = if (Build.VERSION.SDK_INT >= 34)\n" +
                    "  ContextCompat.checkSelfPermission(context,\n" +
                    "    USE_FULL_SCREEN_INTENT) == GRANTED\n" +
                    "else true // Auto-granted below API 34",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetFSI(
                "// Build full-screen notification\n" +
                    "val fullScreenIntent =\n" +
                    "  Intent(context, CallActivity::class.java)\n" +
                    "val fullScreenPendingIntent =\n" +
                    "  PendingIntent.getActivity(context, 0,\n" +
                    "    fullScreenIntent,\n" +
                    "    FLAG_IMMUTABLE)\n" +
                    "\n" +
                    "val notification = NotificationCompat\n" +
                    "  .Builder(context, CHANNEL_ID)\n" +
                    "  .setSmallIcon(R.drawable.ic_call)\n" +
                    "  .setContentTitle(\"Incoming Call\")\n" +
                    "  .setContentText(\"+1 (555) 012-3456\")\n" +
                    "  .setPriority(PRIORITY_HIGH)\n" +
                    "  .setCategory(CATEGORY_CALL)\n" +
                    "  .setFullScreenIntent(\n" +
                    "    fullScreenPendingIntent, true)\n" +
                    "  .build()",
            )
        }
    }
}

@Composable
private fun CodeSnippetFSI(code: String) {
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

/** Check if USE_FULL_SCREEN_INTENT permission is granted. */
private fun checkFullScreenIntentPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
        ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.USE_FULL_SCREEN_INTENT
        ) == PackageManager.PERMISSION_GRANTED
    } else {
        // Below API 34, the permission is auto-granted if declared in manifest
        true
    }
}

/** Send a full-screen notification simulating an incoming call. */
private fun sendFullScreenNotification(context: Context) {
    val notificationManager = NotificationManagerCompat.from(context)

    // Create notification channel (required on Android 8+)
    if (notificationManager.getNotificationChannel(CHANNEL_ID) == null) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Full Screen Intent Demo",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "Demo channel for full-screen intent notifications"
        }
        notificationManager.createNotificationChannel(channel)
    }

    // Create full-screen pending intent
    val fullScreenIntent = Intent(context, FullScreenIntentDemo::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
    }
    val fullScreenPendingIntent = PendingIntent.getActivity(
        context,
        0,
        fullScreenIntent,
        PendingIntent.FLAG_IMMUTABLE,
    )

    // Build the notification
    val notification = NotificationCompat.Builder(context, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_menu_call)
        .setContentTitle("Incoming Call")
        .setContentText("+1 (555) 012-3456")
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_CALL)
        .setFullScreenIntent(fullScreenPendingIntent, true)
        .setAutoCancel(true)
        .build()

    notificationManager.notify(NOTIFICATION_ID, notification)
}
