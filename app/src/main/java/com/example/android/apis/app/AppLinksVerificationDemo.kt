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

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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

/**
 * Demonstrates App Links Verification changes on Android 12+.
 *
 * Realistic scenario: A "Food Delivery" app that handles deep links.
 *
 * Key APIs demonstrated:
 * - android:autoVerify="true" enforcement on Android 12+
 * - PackageManager intent verification status APIs
 * - Digital Asset Links (assetlinks.json) format
 */
class AppLinksVerificationDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AppLinksVerificationDemoScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppLinksVerificationDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var verificationStatus by remember { mutableStateOf("Tap 'Check Status' to verify") }

    val sdkInt = Build.VERSION.SDK_INT

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Food Delivery") },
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
                AppLinksOverviewCard(sdkInt = sdkInt)
            }

            // Android 12+ Changes Card
            item {
                AppLinksChangesCard(sdkInt = sdkInt)
            }

            // Verification Status Card
            item {
                VerificationStatusCard(
                    status = verificationStatus,
                    onCheckStatus = {
                        verificationStatus = if (sdkInt >= 31) {
                            "On Android 12+, autoVerify is enforced.\n" +
                                "Use 'adb shell pm verify-app-links' to test.\n" +
                                "Use 'adb shell pm get-app-link-verification' to check."
                        } else {
                            "Pre-Android 12: Unverified links show a disambiguation dialog."
                        }
                    },
                )
            }

            // App Links Settings Card
            item {
                AppLinksSettingsCard(
                    onOpenSettings = {
                        try {
                            val intent = if (sdkInt >= Build.VERSION_CODES.S) {
                                Intent("android.settings.APP_LINK_SETTINGS")
                            } else {
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = android.net.Uri.parse("package:${context.packageName}")
                                }
                            }
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            // Fallback to app details settings
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = android.net.Uri.parse("package:${context.packageName}")
                            }
                            context.startActivity(intent)
                        }
                    },
                )
            }

            // assetlinks.json Card
            item {
                AssetLinksJsonCard()
            }

            // Intent Filter Card
            item {
                IntentFilterCard()
            }

            // ADB Commands Card
            item {
                AdbCommandsCard()
            }

            // Best Practices Card
            item {
                AppLinksBestPracticesCard()
            }

            // Code Reference Card
            item {
                AppLinksCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AppLinksOverviewCard(sdkInt: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Link,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "App Links Verification",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android App Links allow your app to be the default handler for " +
                    "specific web URLs. On Android 12+, the verification of these links " +
                    "is strictly enforced — unverified links are NOT routed to your app " +
                    "at all, instead of showing a disambiguation dialog.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = if (sdkInt >= 31) Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
                    ),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Before Android 12",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Unverified links show disambiguation dialog",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(
                        containerColor = if (sdkInt >= 31) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                    ),
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "Android 12+",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = "Unverified links are NOT routed to app",
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AppLinksChangesCard(sdkInt: Int) {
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
                    tint = if (sdkInt >= 31) Color(0xFFE65100) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Android 12+ Enforcement Changes",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            val changes = listOf(
                "android:autoVerify=\"true\" is now strictly enforced" to true,
                "Previously: Unverified links showed a disambiguation dialog" to false,
                "Now: Unverified links are NOT routed to the app at all" to true,
                "The app must have a valid assetlinks.json on the web server" to true,
                "Verification happens at install time, not on first launch" to true,
                "Users can still manually enable links in Settings" to false,
            )
            changes.forEach { (change, isNew) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = if (isNew) Icons.Filled.Verified else Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = if (isNew) Color(0xFFE65100) else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = change,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun VerificationStatusCard(
    status: String,
    onCheckStatus: () -> Unit,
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
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Link Verification Status",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = status,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCheckStatus,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Verified,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Check Verification Status")
            }
        }
    }
}

@Composable
private fun AppLinksSettingsCard(onOpenSettings: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "App Links Settings",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Users can manage which apps handle which links in the system " +
                    "Settings. On Android 12+, this is accessible via " +
                    "Settings.ACTION_APP_LINK_SETTINGS.",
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
                Text("Open App Links Settings")
            }
        }
    }
}

@Composable
private fun AssetLinksJsonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "assetlinks.json Format",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The Digital Asset Links file must be hosted at:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),
                ),
            ) {
                Text(
                    text = "https://yourdomain.com/.well-known/assetlinks.json",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF1565C0),
                    modifier = Modifier.padding(8.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Example content:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            CodeSnippet(
                "[{\n" +
                    "  \"relation\": [\n" +
                    "    \"delegate_permission/common.\" +\n" +
                    "    \"handle_all_urls\"\n" +
                    "  ],\n" +
                    "  \"target\": {\n" +
                    "    \"namespace\": \"android_app\",\n" +
                    "    \"package_name\": \"com.example.app\",\n" +
                    "    \"sha256_cert_fingerprints\": [\n" +
                    "      \"14:6D:E9:83:C5:...\"\n" +
                    "    ]\n" +
                    "  }\n" +
                    "}]",
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Filled.Error,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Key fields: package_name must match your app's applicationId. " +
                        "sha256_cert_fingerprints must match your signing certificate. " +
                        "Get it with: keytool -list -v -keystore my-release-key.jks",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun IntentFilterCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Intent Filter Declaration",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "In your AndroidManifest.xml, declare the intent filter with " +
                    "android:autoVerify=\"true\":",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "<activity android:name=\".DeepLinkActivity\"\n" +
                    "    android:exported=\"true\">\n" +
                    "  <intent-filter\n" +
                    "      android:autoVerify=\"true\">\n" +
                    "    <action android:name=\n" +
                    "        \"android.intent.action.VIEW\" />\n" +
                    "    <category android:name=\n" +
                    "        \"android.intent.category.DEFAULT\" />\n" +
                    "    <category android:name=\n" +
                    "        \"android.intent.category.BROWSABLE\" />\n" +
                    "    <data android:scheme=\"https\"\n" +
                    "        android:host=\"www.example.com\"\n" +
                    "        android:pathPrefix=\"/food\" />\n" +
                    "  </intent-filter>\n" +
                    "</activity>",
            )
        }
    }
}

@Composable
private fun AdbCommandsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "ADB Verification Commands",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "# Verify app links for a package\n" +
                    "adb shell pm verify-app-links \\\n" +
                    "  --package com.example.android.apis",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "# Get verification status\n" +
                    "adb shell pm get-app-link-verification \\\n" +
                    "  --package com.example.android.apis",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "# Get all domains for a package\n" +
                    "adb shell pm get-app-link-verification \\\n" +
                    "  com.example.android.apis",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "# Reset app link preferences\n" +
                    "adb shell pm set-app-link-verification \\\n" +
                    "  --package com.example.android.apis \\\n" +
                    "  --state none",
            )
        }
    }
}

@Composable
private fun AppLinksBestPracticesCard() {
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
                "Always test verification",
                "Use 'adb shell pm verify-app-links' after installing your app to trigger verification.",
            )
            BestPracticeRow(
                "Check verification status",
                "Use 'adb shell pm get-app-link-verification' to confirm domains are verified.",
            )
            BestPracticeRow(
                "Host assetlinks.json correctly",
                "Must be at https://domain/.well-known/assetlinks.json with proper Content-Type.",
            )
            BestPracticeRow(
                "Handle unverified state",
                "If verification fails, your app won't receive links. Provide a fallback web experience.",
            )
            BestPracticeRow(
                "Support multiple signatures",
                "Include sha256_cert_fingerprints for both debug and release signing keys.",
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
private fun AppLinksCodeReferenceCard() {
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
                "// Manifest: Intent filter with autoVerify\n" +
                    "<intent-filter android:autoVerify=\"true\">\n" +
                    "  <action android:name=\n" +
                    "      \"android.intent.action.VIEW\" />\n" +
                    "  <category android:name=\n" +
                    "      \"android.intent.category.DEFAULT\" />\n" +
                    "  <category android:name=\n" +
                    "      \"android.intent.category.BROWSABLE\" />\n" +
                    "  <data android:scheme=\"https\"\n" +
                    "      android:host=\"www.example.com\" />\n" +
                    "</intent-filter>",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Handle incoming deep link\n" +
                    "override fun onCreate(savedInstanceState: Bundle?) {\n" +
                    "    super.onCreate(savedInstanceState)\n" +
                    "    val appLinkData = intent.data\n" +
                    "    appLinkData?.let { uri ->\n" +
                    "        when (uri.path) {\n" +
                    "            \"/food/menu\" -> showMenu()\n" +
                    "            \"/food/order\" -> showOrder()\n" +
                    "        }\n" +
                    "    }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Verify link handling (Android 12+)\n" +
                    "val packageManager = context.packageManager\n" +
                    "// Check if your domain is verified\n" +
                    "// Use adb commands for testing:\n" +
                    "// adb shell pm verify-app-links\n" +
                    "//   --package com.example.app\n" +
                    "// adb shell pm get-app-link-verification\n" +
                    "//   com.example.app",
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
