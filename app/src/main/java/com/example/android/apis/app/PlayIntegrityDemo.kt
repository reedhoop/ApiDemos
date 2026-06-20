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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R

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
                title = { Text(stringResource(R.string.app_pi_title)) },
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
                    text = stringResource(R.string.app_pi_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_pi_overview_desc),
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
                        text = stringResource(R.string.app_pi_deprecated_warning),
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
                text = stringResource(R.string.app_pi_verifies_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            VerifyRow(
                stringResource(R.string.app_pi_verifies_app),
                stringResource(R.string.app_pi_verifies_app_desc),
                Color(0xFF1565C0),
            )
            VerifyRow(
                stringResource(R.string.app_pi_verifies_device),
                stringResource(R.string.app_pi_verifies_device_desc),
                Color(0xFF2E7D32),
            )
            VerifyRow(
                stringResource(R.string.app_pi_verifies_account),
                stringResource(R.string.app_pi_verifies_account_desc),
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
                text = stringResource(R.string.app_pi_types_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Basic
            IntegrityTypeRow(
                stringResource(R.string.app_pi_type_basic),
                stringResource(R.string.app_pi_type_basic_desc),
                Color(0xFF4CAF50),
            )

            // Classic
            IntegrityTypeRow(
                stringResource(R.string.app_pi_type_classic),
                stringResource(R.string.app_pi_type_classic_desc),
                Color(0xFF2196F3),
            )

            // Standard
            IntegrityTypeRow(
                stringResource(R.string.app_pi_type_standard),
                stringResource(R.string.app_pi_type_standard_desc),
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
                text = stringResource(R.string.app_pi_levels_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_pi_levels_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            DeviceLevelRow(
                "MEETS_DEVICE", // Demo: technical identifier
                stringResource(R.string.app_pi_level_device_desc),
            )
            DeviceLevelRow(
                "MEETS_BASIC", // Demo: technical identifier
                stringResource(R.string.app_pi_level_basic_desc),
            )
            DeviceLevelRow(
                "MEETS_STRONG", // Demo: technical identifier
                stringResource(R.string.app_pi_level_strong_desc),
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
                text = stringResource(R.string.app_pi_flow_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_pi_flow_steps),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                // Demo: code snippet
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
                    text = stringResource(R.string.app_pi_setup_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_pi_setup_desc),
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
                text = stringResource(R.string.app_code_reference),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Demo: code snippet
            CodeSnippet(
                "// Create IntegrityTokenRequest\n" +
                    "val tokenRequest = IntegrityTokenRequest\n" +
                    "    .builder()\n" +
                    "    .setNonce(\"<nonce-from-server>\")\n" +
                    "    .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Demo: code snippet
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
            // Demo: code snippet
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
