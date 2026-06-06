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

import android.app.KeyguardManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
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
import androidx.compose.runtime.DisposableEffect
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
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity

/**
 * Demonstrates Device Lock / KeyguardManager API and BiometricPrompt.
 *
 * Realistic scenario: A "Secure Notes" app that requires device authentication
 * before showing sensitive content.
 *
 * Key APIs demonstrated:
 * - [KeyguardManager.isDeviceSecure] - checks if device has PIN/pattern/password
 * - [KeyguardManager.isKeyguardLocked] - checks if device is currently locked
 * - [BiometricPrompt] for modern authentication (recommended over KeyguardManager)
 * - BroadcastReceiver for keyguard state monitoring
 */
class DeviceLockDemo : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            DeviceLockDemoScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeviceLockDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = context as FragmentActivity
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val keyguardManager = remember { context.getSystemService(Context.KEYGUARD_SERVICE) as KeyguardManager }
    val biometricManager = remember { BiometricManager.from(context) }

    var isDeviceSecure by remember { mutableStateOf(keyguardManager.isDeviceSecure) }
    var isKeyguardLocked by remember { mutableStateOf(keyguardManager.isKeyguardLocked) }
    var isAuthenticated by remember { mutableStateOf(false) }
    var authResult by remember { mutableStateOf("Not authenticated") }

    // Monitor keyguard state changes
    DisposableEffect(Unit) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context, intent: Intent) {
                when (intent.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        isKeyguardLocked = true
                        isAuthenticated = false
                        authResult = "Device locked — authentication cleared"
                    }
                    Intent.ACTION_SCREEN_ON -> {
                        isKeyguardLocked = keyguardManager.isKeyguardLocked
                    }
                    Intent.ACTION_USER_PRESENT -> {
                        isKeyguardLocked = false
                        authResult = "User unlocked device"
                    }
                }
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(context, receiver, filter, ContextCompat.RECEIVER_EXPORTED)
        onDispose {
            context.unregisterReceiver(receiver)
        }
    }

    val canAuthenticateBiometric = remember {
        biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS ||
            biometricManager.canAuthenticate(BiometricManager.Authenticators.DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Secure Notes") },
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
            item {
                DeviceLockOverviewCard()
            }

            // Device Security Status Card
            item {
                DeviceSecurityStatusCard(
                    isDeviceSecure = isDeviceSecure,
                    isKeyguardLocked = isKeyguardLocked,
                )
            }

            // Secret Note Card (requires authentication)
            item {
                SecretNoteCard(
                    isAuthenticated = isAuthenticated,
                    onAuthenticate = {
                        if (!isDeviceSecure) {
                            authResult = "Device has no lock set up. Set a PIN in Settings first."
                            Toast.makeText(
                                context,
                                "Please set up a device lock in Settings",
                                Toast.LENGTH_LONG,
                            ).show()
                            return@SecretNoteCard
                        }

                        val executor = ContextCompat.getMainExecutor(activity)
                        val promptInfo = BiometricPrompt.PromptInfo.Builder()
                            .setTitle("View Secret Note")
                            .setSubtitle("Authenticate to reveal your secure note")
                            .setDescription("Use your fingerprint, face, or device PIN")
                            .setAllowedAuthenticators(
                                BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                    BiometricManager.Authenticators.DEVICE_CREDENTIAL,
                            )
                            .build()

                        val biometricPrompt = BiometricPrompt(
                            activity,
                            executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(
                                    result: BiometricPrompt.AuthenticationResult,
                                ) {
                                    isAuthenticated = true
                                    authResult = "SUCCESS — Authentication succeeded!"
                                }

                                override fun onAuthenticationFailed() {
                                    authResult = "FAILED — Not recognized"
                                }

                                override fun onAuthenticationError(
                                    errorCode: Int,
                                    errString: CharSequence,
                                ) {
                                    authResult = "ERROR ($errorCode) — $errString"
                                }
                            },
                        )

                        biometricPrompt.authenticate(promptInfo)
                    },
                )
            }

            // Auth Result Card
            item {
                AuthResultCard(result = authResult)
            }

            // KeyguardManager vs BiometricPrompt Card
            item {
                ApiComparisonCard()
            }

            // Android 14+ Changes Card
            item {
                Android14ChangesCard()
            }

            // Best Practices Card
            item {
                DeviceLockBestPracticesCard()
            }

            // Code Reference Card
            item {
                DeviceLockCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DeviceLockOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Device Lock & Authentication",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Protect sensitive content by requiring device authentication " +
                    "before displaying it. KeyguardManager checks the device lock state, " +
                    "while BiometricPrompt provides the modern authentication dialog.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key APIs:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• KeyguardManager.isDeviceSecure() — has PIN/pattern/password\n" +
                    "• KeyguardManager.isKeyguardLocked() — is currently locked\n" +
                    "• BiometricPrompt — modern authentication (recommended)\n" +
                    "• BroadcastReceiver — monitor lock/unlock state",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DeviceSecurityStatusCard(
    isDeviceSecure: Boolean,
    isKeyguardLocked: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Device Security Status",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))
            // isDeviceSecure
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isDeviceSecure) Icons.Filled.CheckCircle else Icons.Filled.Security,
                    contentDescription = null,
                    tint = if (isDeviceSecure) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "isDeviceSecure()",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (isDeviceSecure) "Device has a lock (PIN/pattern/password)"
                        else "No device lock set up",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = isDeviceSecure.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isDeviceSecure) Color(0xFF2E7D32) else Color(0xFFC62828),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            // isKeyguardLocked
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = if (isKeyguardLocked) Icons.Filled.Lock else Icons.Filled.LockOpen,
                    contentDescription = null,
                    tint = if (isKeyguardLocked) Color(0xFFE65100) else Color(0xFF2E7D32),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "isKeyguardLocked()",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = if (isKeyguardLocked) "Device is currently locked"
                        else "Device is currently unlocked",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Text(
                    text = isKeyguardLocked.toString(),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isKeyguardLocked) Color(0xFFE65100) else Color(0xFF2E7D32),
                )
            }
        }
    }
}

@Composable
private fun SecretNoteCard(
    isAuthenticated: Boolean,
    onAuthenticate: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isAuthenticated) Color(0xFFE8F5E9)
            else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isAuthenticated) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                    contentDescription = null,
                    tint = if (isAuthenticated) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Secret Note",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (isAuthenticated) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFC8E6C9),
                    ),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Meeting Notes — Project Alpha",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF1B5E20),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "The launch date is set for Q3 2026. " +
                                "Budget approved: $2.5M. Key stakeholders: " +
                                "Sarah, Mike, and the board. Keep this confidential!",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E7D32),
                        )
                    }
                }
            } else {
                Text(
                    text = "This note is protected. Authenticate to reveal the content.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAuthenticate,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (isAuthenticated) "Re-authenticate" else "View Secret Note")
            }
        }
    }
}

@Composable
private fun AuthResultCard(result: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when {
                result.startsWith("SUCCESS") -> Color(0xFFE8F5E9)
                result.startsWith("FAILED") || result.startsWith("ERROR") -> Color(0xFFFFEBEE)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Authentication Result",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = result,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = when {
                    result.startsWith("SUCCESS") -> Color(0xFF2E7D32)
                    result.startsWith("FAILED") || result.startsWith("ERROR") -> Color(0xFFC62828)
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
    }
}

@Composable
private fun ApiComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "KeyguardManager vs BiometricPrompt",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // KeyguardManager column
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE),
                    ),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "KeyguardManager",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC62828),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Check lock state only\n" +
                                "• createConfirmDeviceCredentialIntent() is deprecated\n" +
                                "• No biometric support\n" +
                                "• Use for state checking only",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFFC62828),
                        )
                    }
                }
                // BiometricPrompt column
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFE8F5E9),
                    ),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "BiometricPrompt",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF2E7D32),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "• Modern auth dialog\n" +
                                "• Fingerprint, face, PIN\n" +
                                "• CryptoObject support\n" +
                                "• Recommended approach",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF2E7D32),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Android14ChangesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Android 14+ Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• Foreground service restrictions affect keyguard-related operations\n" +
                    "• Apps must declare foreground service types for certain operations\n" +
                    "• Best practice: Use BiometricPrompt for authentication instead of " +
                    "KeyguardManager\n" +
                    "• KeyguardManager is still useful for checking lock state\n" +
                    "• requestDismissKeyguard() requires the SHOW_WHEN_LOCKED permission " +
                    "on Android 14+",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DeviceLockBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Best Practices",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BestPracticeRow(
                "Check isDeviceSecure() first",
                "Before requesting authentication, verify the device has a lock set up.",
            )
            BestPracticeRow(
                "Use BiometricPrompt for authentication",
                "It supports fingerprint, face, and device credential (PIN/pattern/password).",
            )
            BestPracticeRow(
                "Use KeyguardManager for state checking",
                "isDeviceSecure() and isKeyguardLocked() are still the right APIs for checking state.",
            )
            BestPracticeRow(
                "Clear sensitive data on lock",
                "Monitor ACTION_SCREEN_OFF to clear authenticated state when device is locked.",
            )
            BestPracticeRow(
                "Don't use deprecated APIs",
                "Avoid createConfirmDeviceCredentialIntent() — use BiometricPrompt instead.",
            )
        }
    }
}

@Composable
private fun BestPracticeRow(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 24.dp),
        )
    }
}

@Composable
private fun DeviceLockCodeReferenceCard() {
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
                "// KeyguardManager — check device lock state\n" +
                    "val keyguardManager = getSystemService(\n" +
                    "    KEYGUARD_SERVICE) as KeyguardManager\n" +
                    "val isSecure = keyguardManager.isDeviceSecure\n" +
                    "val isLocked = keyguardManager.isKeyguardLocked",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// BiometricPrompt — modern authentication\n" +
                    "val executor = ContextCompat.getMainExecutor(this)\n" +
                    "val promptInfo = BiometricPrompt.PromptInfo.Builder()\n" +
                    "    .setTitle(\"View Secret Note\")\n" +
                    "    .setSubtitle(\"Authenticate to continue\")\n" +
                    "    .setAllowedAuthenticators(\n" +
                    "        Authenticators.BIOMETRIC_STRONG or\n" +
                    "        Authenticators.DEVICE_CREDENTIAL)\n" +
                    "    .build()\n" +
                    "val biometricPrompt = BiometricPrompt(\n" +
                    "    this, executor,\n" +
                    "    object : AuthenticationCallback() {\n" +
                    "        override fun onAuthenticationSucceeded(\n" +
                    "            result: AuthenticationResult) {\n" +
                    "            // Show protected content\n" +
                    "        }\n" +
                    "    })\n" +
                    "biometricPrompt.authenticate(promptInfo)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Monitor keyguard state changes\n" +
                    "val receiver = object : BroadcastReceiver() {\n" +
                    "    override fun onReceive(\n" +
                    "        context: Context, intent: Intent) {\n" +
                    "        when (intent.action) {\n" +
                    "            ACTION_SCREEN_OFF -> /* locked */\n" +
                    "            ACTION_USER_PRESENT -> /* unlocked */\n" +
                    "        }\n" +
                    "    }\n" +
                    "}\n" +
                    "registerReceiver(receiver, IntentFilter().apply {\n" +
                    "    addAction(ACTION_SCREEN_OFF)\n" +
                    "    addAction(ACTION_USER_PRESENT)\n" +
                    "})",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Migration: Deprecated API → Modern API\n" +
                    "// OLD (deprecated):\n" +
                    "// val intent = keyguardManager\n" +
                    "//     .createConfirmDeviceCredentialIntent(\n" +
                    "//         \"title\", \"description\"))\n" +
                    "// startActivityForResult(intent, REQUEST_CODE)\n" +
                    "\n" +
                    "// NEW (recommended):\n" +
                    "// Use BiometricPrompt with\n" +
                    "// DEVICE_CREDENTIAL authenticator\n" +
                    "// It handles PIN/pattern/password\n" +
                    "// as well as biometrics",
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
