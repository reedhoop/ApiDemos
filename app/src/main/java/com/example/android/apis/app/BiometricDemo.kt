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
import androidx.compose.material.icons.filled.Security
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
 * Demonstrates the Biometric API for fingerprint, face, and iris recognition.
 *
 * Key APIs demonstrated:
 * - [BiometricPrompt] for showing the authentication dialog
 * - [BiometricPrompt.PromptInfo] for configuring the prompt
 * - [BiometricManager] for checking biometric availability
 * - Authenticator types: BIOMETRIC_STRONG, BIOMETRIC_WEAK, DEVICE_CREDENTIAL
 */
class BiometricDemo : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            BiometricDemoScreen(onBack = { finish() })
        }
    }
}

/** Composable for the Biometric demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BiometricDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var authResult by remember { mutableStateOf("Not authenticated") }
    var canAuthenticateStatus by remember { mutableStateOf("Checking...") }

    // Check biometric availability
    val biometricManager = remember { BiometricManager.from(context) }
    val canAuthenticate = remember {
        when (biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_STRONG)) {
            BiometricManager.BIOMETRIC_SUCCESS -> {
                canAuthenticateStatus = "Biometric authentication available"
                true
            }
            BiometricManager.BIOMETRIC_ERROR_NO_HARDWARE -> {
                canAuthenticateStatus = "No biometric hardware available"
                false
            }
            BiometricManager.BIOMETRIC_ERROR_HW_UNAVAILABLE -> {
                canAuthenticateStatus = "Biometric hardware unavailable"
                false
            }
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                canAuthenticateStatus = "No biometrics enrolled. Please enroll in Settings."
                false
            }
            else -> {
                canAuthenticateStatus = "Biometric status unknown"
                false
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Biometric") },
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
                BiometricOverviewCard()
            }

            // Availability Card
            item {
                BiometricAvailabilityCard(status = canAuthenticateStatus, available = canAuthenticate)
            }

            // Authenticate Card
            item {
                AuthenticateCard(
                    enabled = canAuthenticate,
                    onAuthenticate = {
                        val activity = context as FragmentActivity
                        val executor = ContextCompat.getMainExecutor(activity)

                        val promptInfo = BiometricPrompt.PromptInfo.Builder()
                            .setTitle("Biometric Authentication")
                            .setSubtitle("Verify your identity to continue")
                            .setDescription("Use your fingerprint or face to authenticate")
                            .setNegativeButtonText("Cancel")
                            .setAllowedAuthenticators(BiometricManager.Authenticators.BIOMETRIC_STRONG)
                            .build()

                        val biometricPrompt = BiometricPrompt(
                            activity,
                            executor,
                            object : BiometricPrompt.AuthenticationCallback() {
                                override fun onAuthenticationSucceeded(
                                    result: BiometricPrompt.AuthenticationResult,
                                ) {
                                    authResult = "SUCCESS \u2014 Authentication succeeded!"
                                }

                                override fun onAuthenticationFailed() {
                                    authResult = "FAILED \u2014 Biometric not recognized"
                                }

                                override fun onAuthenticationError(
                                    errorCode: Int,
                                    errString: CharSequence,
                                ) {
                                    authResult = "ERROR ($errorCode) \u2014 $errString"
                                }
                            },
                        )

                        biometricPrompt.authenticate(promptInfo)
                    },
                )
            }

            // Result Card
            item {
                AuthResultCard(result = authResult)
            }

            // Authenticator Types Card
            item {
                AuthenticatorTypesCard()
            }

            // Code Reference Card
            item {
                BiometricCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun BiometricOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "What is Biometric API?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The Biometric API provides a system-managed authentication " +
                    "dialog that supports fingerprint, face, and iris recognition. " +
                    "It is part of AndroidX Biometric library and works back to API 23.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Authentication Flow:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Check availability with BiometricManager\n" +
                    "2. Create PromptInfo (title, subtitle, description)\n" +
                    "3. Create BiometricPrompt with AuthenticationCallback\n" +
                    "4. Call authenticate() to show the system dialog\n" +
                    "5. Handle callback: onSuccess, onFailed, onError",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun BiometricAvailabilityCard(status: String, available: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (available) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (available) Icons.Filled.CheckCircle else Icons.Filled.Security,
                contentDescription = null,
                tint = if (available) Color(0xFF2E7D32) else Color(0xFFC62828),
                modifier = Modifier.size(32.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Biometric Availability",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = status,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun AuthenticateCard(enabled: Boolean, onAuthenticate: () -> Unit) {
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
                    text = "Authenticate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tap the button to show the BiometricPrompt system dialog. " +
                    "The dialog will request fingerprint or face authentication.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onAuthenticate,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(if (enabled) "Authenticate with Biometric" else "Biometric Not Available")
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
private fun AuthenticatorTypesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Authenticator Types",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            AuthenticatorRow(
                "BIOMETRIC_STRONG",
                "Class 3 biometrics. Meets strong security requirements. " +
                    "Recommended for sensitive operations like payments.",
            )
            AuthenticatorRow(
                "BIOMETRIC_WEAK",
                "Class 2 biometrics. Convenience-only. Not suitable for " +
                    "sensitive operations.",
            )
            AuthenticatorRow(
                "DEVICE_CREDENTIAL",
                "PIN, pattern, or password. Fallback when no biometrics " +
                    "are available. Cannot be combined with BIOMETRIC_STRONG " +
                    "on API 28+.",
            )
        }
    }
}

@Composable
private fun AuthenticatorRow(name: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            fontFamily = FontFamily.Monospace,
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun BiometricCodeReferenceCard() {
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
                "// Check availability\n" +
                    "val biometricManager = BiometricManager.from(this)\n" +
                    "when (biometricManager.canAuthenticate(\n" +
                    "    Authenticators.BIOMETRIC_STRONG)) {\n" +
                    "    BIOMETRIC_SUCCESS -> /* available */\n" +
                    "    BIOMETRIC_ERROR_NO_HARDWARE -> /* no hardware */\n" +
                    "    BIOMETRIC_ERROR_NONE_ENROLLED -> /* not enrolled */\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create PromptInfo\n" +
                    "val promptInfo = PromptInfo.Builder()\n" +
                    "    .setTitle(\"Authenticate\")\n" +
                    "    .setSubtitle(\"Verify your identity\")\n" +
                    "    .setNegativeButtonText(\"Cancel\")\n" +
                    "    .setAllowedAuthenticators(\n" +
                    "        Authenticators.BIOMETRIC_STRONG)\n" +
                    "    .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create BiometricPrompt & authenticate\n" +
                    "val biometricPrompt = BiometricPrompt(\n" +
                    "    activity, executor,\n" +
                    "    object : AuthenticationCallback() {\n" +
                    "        override fun onAuthenticationSucceeded(\n" +
                    "            result: AuthenticationResult) {\n" +
                    "            // Handle success\n" +
                    "            val cryptoObj = result.cryptoObject\n" +
                    "        }\n" +
                    "        override fun onAuthenticationFailed() {\n" +
                    "            // Handle failed attempt\n" +
                    "        }\n" +
                    "        override fun onAuthenticationError(\n" +
                    "            errorCode: Int, errString: CharSequence) {\n" +
                    "            // Handle error\n" +
                    "        }\n" +
                    "    })\n" +
                    "biometricPrompt.authenticate(promptInfo)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Crypto-based authentication\n" +
                    "// Use for sensitive operations (payments, etc.)\n" +
                    "val cipher = Cipher.getInstance(\n" +
                    "    KeyProperties.KEY_ALGORITHM_AES + \"/\"\n" +
                    "    + KeyProperties.BLOCK_MODE_CBC + \"/\"\n" +
                    "    + KeyProperties.ENCRYPTION_PADDING_PKCS7)\n" +
                    "val cryptoObject = CryptoObject(cipher)\n" +
                    "biometricPrompt.authenticate(promptInfo, cryptoObject)",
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
