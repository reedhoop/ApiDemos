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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Info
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

/**
 * Demonstrates the new SDK Minor Version mechanism in Android 16.
 *
 * Android 16 introduces two API releases per year: a major release (Q2)
 * and a minor release (Q4). New APIs include Build.SDK_INT_FULL,
 * Build.VERSION_CODES_FULL, and Build.getMinorSdkVersion().
 */
class SdkMinorVersionDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            SdkMinorVersionDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SdkMinorVersionDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_sdk_minor_title)) },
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
            item { SdkMinorOverviewCard() }

            // Device Info Card
            item { DeviceSdkInfoCard() }

            // Release Cadence Timeline Card
            item { ReleaseCadenceCard() }

            // Code Comparison Card
            item { SdkCheckComparisonCard() }

            // When to Use Card
            item { WhenToUseCard() }

            // Code Reference Card
            item {
                SdkMinorCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun SdkMinorOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_sdk_minor_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_sdk_minor_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Column(modifier = Modifier.padding(8.dp)) {
                    Text(
                        text = stringResource(R.string.app_sdk_minor_new_apis),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SdkApiEntry("Build.SDK_INT_FULL", stringResource(R.string.app_sdk_minor_api_full_sdk)) // Demo: API name
                    SdkApiEntry("Build.VERSION_CODES_FULL", stringResource(R.string.app_sdk_minor_api_version_codes)) // Demo: API name
                    SdkApiEntry("Build.getMinorSdkVersion()", stringResource(R.string.app_sdk_minor_api_get_minor)) // Demo: API name
                }
            }
        }
    }
}

@Composable
private fun SdkApiEntry(api: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF2E7D32)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = api,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF2E7D32),
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF388E3C),
            )
        }
    }
}

@Composable
fun DeviceSdkInfoCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color(0xFF0D47A1),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_sdk_minor_device_info),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D47A1),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            SdkInfoRow(
                label = "Build.VERSION.SDK_INT",
                value = Build.VERSION.SDK_INT.toString(),
            )
            SdkInfoRow(
                label = "Build.VERSION.RELEASE",
                value = Build.VERSION.RELEASE,
            )
            SdkInfoRow(
                label = "Build.VERSION.SDK_INT_FULL",
                value = try {
                    @Suppress("NEW_API")
                    Build.VERSION::class.java
                        .getField("SDK_INT_FULL")
                        .getInt(null)
                        .toString()
                } catch (_: NoSuchFieldException) {
                    stringResource(R.string.app_sdk_minor_na_requires_api36)
                },
            )
            SdkInfoRow(
                label = "Build.getMinorSdkVersion()",
                value = try {
                    @Suppress("NEW_API")
                    Build::class.java
                        .getMethod("getMinorSdkVersion")
                        .invoke(null)
                        ?.toString() ?: "N/A"
                } catch (_: NoSuchMethodException) {
                    stringResource(R.string.app_sdk_minor_na_requires_api36)
                },
            )
            SdkInfoRow(
                label = "Build.VERSION.CODENAME",
                value = Build.VERSION.CODENAME,
            )
        }
    }
}

@Composable
private fun SdkInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFF0D47A1),
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Card(
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFFBBDEFB),
            ),
            shape = MaterialTheme.shapes.small,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
fun ReleaseCadenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_sdk_minor_release_cadence),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Timeline showing the new cadence
            ReleaseEntry(stringResource(R.string.app_sdk_minor_q2_major), stringResource(R.string.app_sdk_minor_q2_major_version), stringResource(R.string.app_sdk_minor_q2_major_desc), Color(0xFFE65100))
            ReleaseEntry(stringResource(R.string.app_sdk_minor_q4_minor), stringResource(R.string.app_sdk_minor_q4_minor_version), stringResource(R.string.app_sdk_minor_q4_minor_desc), Color(0xFF2E7D32))
            ReleaseEntry(stringResource(R.string.app_sdk_minor_next_q2), stringResource(R.string.app_sdk_minor_next_q2_version), stringResource(R.string.app_sdk_minor_next_q2_desc), Color(0xFF1565C0))

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_sdk_minor_cadence_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFBF360C),
            )
        }
    }
}

@Composable
private fun ReleaseEntry(quarter: String, version: String, description: String, color: Color) {
    Row(modifier = Modifier.padding(vertical = 4.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = color),
            shape = RoundedCornerShape(4.dp),
        ) {
            Text(
                text = quarter,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = version,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun SdkCheckComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Code,
                    contentDescription = null,
                    tint = Color(0xFF4A148C),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_sdk_minor_comparison_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Old way
            Text(
                text = stringResource(R.string.app_sdk_minor_old_check),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Only checks major version\n" +
                        "if (Build.VERSION.SDK_INT >= 36) {\n" +
                        "  // Use Android 16 API\n" +
                        "  // But can't distinguish minor version\n" +
                        "}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // New way
            Text(
                text = stringResource(R.string.app_sdk_minor_new_check),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Checks full version including minor\n" +
                        "if (Build.VERSION.SDK_INT_FULL >=\n" +
                        "    VERSION_CODES_FULL.VANILLA_ICE_CREAM_2)\n" +
                        "{\n" +
                        "  // Use API from minor release\n" +
                        "}\n" +
                        "\n" +
                        "// Or check minor version directly\n" +
                        "if (Build.getMinorSdkVersion() >= 2) {\n" +
                        "  // Use Q4 minor release API\n" +
                        "}",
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
fun WhenToUseCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_sdk_minor_when_to_use),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))

            WhenToUseEntry(
                check = "SDK_INT", // Demo: API name
                useFor = stringResource(R.string.app_sdk_minor_use_major),
                example = stringResource(R.string.app_sdk_minor_use_major_example),
            )
            Spacer(modifier = Modifier.height(6.dp))
            WhenToUseEntry(
                check = "SDK_INT_FULL", // Demo: API name
                useFor = stringResource(R.string.app_sdk_minor_use_minor),
                example = stringResource(R.string.app_sdk_minor_use_minor_example),
            )
            Spacer(modifier = Modifier.height(6.dp))
            WhenToUseEntry(
                check = "getMinorSdkVersion()", // Demo: API name
                useFor = stringResource(R.string.app_sdk_minor_use_specific),
                example = stringResource(R.string.app_sdk_minor_use_specific_example),
            )
        }
    }
}

@Composable
private fun WhenToUseEntry(check: String, useFor: String, example: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = check,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Text(
                text = stringResource(R.string.app_sdk_minor_use_for, useFor),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = stringResource(R.string.app_sdk_minor_example, example),
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF388E3C),
            )
        }
    }
}

@Composable
fun SdkMinorCodeReferenceCard() {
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
            CodeSnippetSdk(
                "// Check for major version (Android 16)\n" +
                    "if (Build.VERSION.SDK_INT >=\n" +
                    "    Build.VERSION_CODES.VANILLA_ICE_CREAM) {\n" +
                    "  // Use Android 16 major release APIs\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetSdk(
                "// Check for full version including minor\n" +
                    "if (Build.VERSION.SDK_INT_FULL >=\n" +
                    "    Build.VERSION_CODES_FULL\n" +
                    "      .VANILLA_ICE_CREAM_2) {\n" +
                    "  // Use Q4 minor release APIs\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetSdk(
                "// Get the minor SDK version\n" +
                    "val minorVersion =\n" +
                    "  Build.getMinorSdkVersion()\n" +
                    "\n" +
                    "when (minorVersion) {\n" +
                    "  0 -> // Major release only\n" +
                    "  1 -> // First minor update\n" +
                    "  2 -> // Second minor update\n" +
                    "  else -> // Newer minor version\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetSdk(code: String) {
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
