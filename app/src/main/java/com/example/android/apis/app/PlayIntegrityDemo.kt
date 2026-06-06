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
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Demonstrates the Play Integrity API - the replacement for
 * SafetyNet Attestation for verifying app and device integrity.
 *
 * This is an informational demo since Play Integrity requires
 * Play Console setup and a cloud project.
 *
 * Key concepts demonstrated:
 * - 3 types of integrity checks: Basic, Classic, Standard
 * - App integrity verification
 * - Device integrity levels
 * - Request and response flow
 */
class PlayIntegrityDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PlayIntegrityDemoScreen(onBack = { finish() })
        }
    }
}

/** Composable for the Play Integrity demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayIntegrityDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Play Integrity") },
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
            item { PlayIntegrityOverviewCard() }

            // What It Verifies Card
            item { WhatItVerifiesCard() }

            // Integrity Types Card
            item { IntegrityTypesCard() }

            // Device Integrity Levels Card
            item { DeviceIntegrityLevelsCard() }

            // Request Flow Card
            item { RequestFlowCard() }

            // Note Card
            item { PlayIntegrityNoteCard() }

            // Code Reference Card
            item {
                PlayIntegrityCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PlayIntegrityOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "What is Play Integrity API?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The Play Integrity API replaces the deprecated SafetyNet " +
                    "Attestation API. It helps verify that your app is running on " +
                    "a genuine Android device with an unmodified, Google Play-protected " +
                    "environment. It is the recommended way to protect your app from " +
                    "tampering and unauthorized access.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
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
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = Color(0xFFC62828),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "SafetyNet Attestation is deprecated. " +
                            "Migrate to Play Integrity API.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFB71C1C),
                    )
                }
            }
        }
    }
}

@Composable
private fun WhatItVerifiesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "What Play Integrity Verifies",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            VerifyRow(
                "App Integrity",
                "Is the app installed from Google Play? Has it been modified?",
                Color(0xFF1565C0),
            )
            VerifyRow(
                "Device Integrity",
                "Is the device running a genuine Android OS? Is it Play Protect certified?",
                Color(0xFF2E7D32),
            )
            VerifyRow(
                "Account Licensing",
                "Does the user have a valid license for the app on Google Play?",
                Color(0xFF6A1B9A),
            )
        }
    }
}

@Composable
private fun VerifyRow(name: String, desc: String, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun IntegrityTypesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "3 Types of Integrity Checks",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Basic
            IntegrityTypeRow(
                "Basic",
                "Free, low latency. Verifies app and device integrity. " +
                    "Recommended for most use cases. Returns a signed token " +
                    "that your server verifies.",
                Color(0xFF4CAF50),
            )

            // Classic
            IntegrityTypeRow(
                "Classic",
                "Comprehensive check. Includes app, device, and account " +
                    "licensing verification. More detailed but higher latency. " +
                    "Equivalent to the original Play Integrity API.",
                Color(0xFF2196F3),
            )

            // Standard
            IntegrityTypeRow(
                "Standard",
                "New recommended type. Combines the best of Basic and Classic. " +
                    "Lower latency than Classic with similar coverage. " +
                    "Uses cloud-based verdict decryption.",
                Color(0xFF9C27B0),
            )
        }
    }
}

@Composable
private fun IntegrityTypeRow(name: String, desc: String, color: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                modifier = Modifier.size(8.dp),
            ) {}
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
        }
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 16.dp),
        )
    }
}

@Composable
private fun DeviceIntegrityLevelsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Device Integrity Levels",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The response includes device recognition verdicts:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            DeviceLevelRow(
                "MEETS_DEVICE",
                "Device is Android-certified and passes system integrity checks. " +
                    "This is the strongest level of device integrity.",
            )
            DeviceLevelRow(
                "MEETS_BASIC",
                "Device has basic integrity but may not be Android-certified. " +
                    "The device passes basic checks but may be uncertified.",
            )
            DeviceLevelRow(
                "MEETS_STRONG",
                "Device has strong integrity with hardware-backed guarantees. " +
                    "Indicates the device has a hardware-backed keystore.",
            )
        }
    }
}

@Composable
private fun DeviceLevelRow(level: String, desc: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = level,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.Monospace,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun RequestFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Request Flow",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "1. App requests an integrity token from Play Integrity API\n" +
                    "2. Google Play Services generates a signed token\n" +
                    "3. App sends the token to its backend server\n" +
                    "4. Server decrypts and verifies the token with Google Play\n" +
                    "5. Server checks the integrity verdicts\n" +
                    "6. Server decides whether to trust the request",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "App \u2192 Play Integrity API \u2192 Signed Token\n" +
                        "  \u2192 Backend Server \u2192 Google Play (verify)\n" +
                        "  \u2192 Integrity Verdict \u2192 Trust Decision",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}

@Composable
private fun PlayIntegrityNoteCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Security,
                    contentDescription = null,
                    tint = Color(0xFFF57F17),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Setup Required",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Play Integrity API requires:\n" +
                    "\u2022 Google Play Console project setup\n" +
                    "\u2022 Cloud project linked to your app\n" +
                    "\u2022 Server-side token verification\n" +
                    "\u2022 App published on Google Play (or internal testing)\n\n" +
                    "This demo shows the API pattern but cannot make actual " +
                    "integrity requests without proper setup.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5D4037),
            )
        }
    }
}

@Composable
private fun PlayIntegrityCodeReferenceCard() {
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
                "// Create IntegrityTokenRequest\n" +
                    "val tokenRequest = IntegrityTokenRequest\n" +
                    "    .builder()\n" +
                    "    .setNonce(\"<nonce-from-server>\")\n" +
                    "    .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Request integrity token\n" +
                    "val integrityManager =\n" +
                    "    IntegrityManagerFactory.create(context)\n" +
                    "integrityManager\n" +
                    "    .requestIntegrityToken(tokenRequest)\n" +
                    "    .addOnSuccessListener { response ->\n" +
                    "        val token = response.token()\n" +
                    "        // Send token to your server\n" +
                    "    }\n" +
                    "    .addOnFailureListener { e ->\n" +
                    "        // Handle error\n" +
                    "    }",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Server-side: Decode verdict\n" +
                    "// POST to Google Play Integrity API:\n" +
                    "// https://playintegrity.googleapis.com\n" +
                    "//   /v1/{packageName}:decodeIntegrityToken\n" +
                    "//\n" +
                    "// Response fields:\n" +
                    "// appRecognitionVerdict:\n" +
                    "//   PLAY_RECOGNIZED, UNRECOGNIZED_VERSION\n" +
                    "// deviceRecognitionVerdict:\n" +
                    "//   MEETS_DEVICE, MEETS_BASIC,\n" +
                    "//   MEETS_STRONG",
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
