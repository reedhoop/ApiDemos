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
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.automirrored.filled.ShortText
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
 * Demonstrates the Share Target API / Direct Share on Android 13+.
 *
 * Realistic scenario: A "Photo Editor" app that receives shared images
 * from other apps.
 *
 * Key APIs demonstrated:
 * - Share target XML resource format
 * - ShortcutManager for publishing share shortcuts
 * - Handling ACTION_SEND and ACTION_SEND_MULTIPLE intents
 * - Receiving shared content (text and images)
 */
class ShareTargetDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val sharedText = intent?.getStringExtra(Intent.EXTRA_TEXT)
        val sharedSubject = intent?.getStringExtra(Intent.EXTRA_SUBJECT)
        val sharedStream: android.net.Uri? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            intent?.getParcelableExtra(Intent.EXTRA_STREAM, android.net.Uri::class.java)
        } else {
            @Suppress("DEPRECATION")
            intent?.getParcelableExtra(Intent.EXTRA_STREAM)
        }
        val intentType = intent?.type

        setContent {
            ShareTargetDemoScreen(
                onBack = { finish() },
                sharedText = sharedText,
                sharedSubject = sharedSubject,
                sharedStream = sharedStream,
                intentType = intentType,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareTargetDemoScreen(
    onBack: () -> Unit,
    sharedText: String?,
    sharedSubject: String?,
    sharedStream: android.net.Uri?,
    intentType: String?,
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var hasReceivedShare by remember { mutableStateOf(sharedText != null || sharedStream != null) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Photo Editor") },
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
                ShareTargetOverviewCard()
            }

            // Received Content Card
            item {
                ReceivedContentCard(
                    sharedText = sharedText,
                    sharedSubject = sharedSubject,
                    sharedStream = sharedStream,
                    intentType = intentType,
                    hasReceivedShare = hasReceivedShare,
                )
            }

            // Simulate Share Card
            item {
                SimulateShareCard(
                    onSimulateText = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Hello from Photo Editor!")
                            putExtra(Intent.EXTRA_SUBJECT, "Shared Text")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share text via"))
                    },
                    onSimulateImage = {
                        val shareIntent = Intent(Intent.ACTION_SEND).apply {
                            type = "image/*"
                            putExtra(Intent.EXTRA_TEXT, "Check out this photo!")
                        }
                        context.startActivity(Intent.createChooser(shareIntent, "Share image via"))
                    },
                )
            }

            // Share Target XML Card
            item {
                ShareTargetXmlCard()
            }

            // Shortcuts XML Card
            item {
                ShortcutsXmlCard()
            }

            // Handling Intent Card
            item {
                HandlingIntentCard()
            }

            // Best Practices Card
            item {
                ShareTargetBestPracticesCard()
            }

            // Code Reference Card
            item {
                ShareTargetCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ShareTargetOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Share,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Share Target API",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "On Android 13+, apps can publish share targets that appear " +
                    "directly in the system share sheet. This replaces the deprecated " +
                    "ChooserTargetService with ShortcutManager-based share targets.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Share Target Flow:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "1. Define share-target in shortcuts.xml\n" +
                    "2. Publish dynamic shortcuts via ShortcutManager\n" +
                    "3. System shows your app in the share sheet\n" +
                    "4. User selects your app → receive ACTION_SEND intent\n" +
                    "5. Process the shared content",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ReceivedContentCard(
    sharedText: String?,
    sharedSubject: String?,
    sharedStream: android.net.Uri?,
    intentType: String?,
    hasReceivedShare: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (hasReceivedShare) Color(0xFFE8F5E9)
            else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (hasReceivedShare) Icons.Filled.CheckCircle else Icons.Filled.Share,
                    contentDescription = null,
                    tint = if (hasReceivedShare) Color(0xFF2E7D32) else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Received Shared Content",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (hasReceivedShare) {
                // Show intent type
                if (intentType != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = if (intentType.startsWith("image")) Icons.Filled.Image
                            else Icons.AutoMirrored.Filled.ShortText,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "MIME Type: $intentType",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                // Show subject
                if (sharedSubject != null) {
                    Text(
                        text = "Subject: $sharedSubject",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                // Show text
                if (sharedText != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFC8E6C9),
                        ),
                    ) {
                        Text(
                            text = sharedText,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(8.dp),
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }
                // Show stream URI
                if (sharedStream != null) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFC8E6C9),
                        ),
                    ) {
                        Row(
                            modifier = Modifier.padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Image,
                                contentDescription = null,
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Image URI: $sharedStream",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = FontFamily.Monospace,
                                color = Color(0xFF2E7D32),
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "No shared content received yet. Try sharing text or an image " +
                        "from another app to this one, or use the simulate buttons below.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun SimulateShareCard(
    onSimulateText: () -> Unit,
    onSimulateImage: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Simulate Sharing",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Test the share sheet by sending content from this app. " +
                    "You can also share content FROM another app TO this app.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onSimulateText,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ShortText,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Text", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onSimulateImage,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Share Image", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ShareTargetXmlCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Share Target XML Resource",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Define your share target in res/xml/shortcuts.xml. This tells " +
                    "the system your app can receive specific content types:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "<shortcuts xmlns:android=\n" +
                    "  \"http://schemas.android.com/apk/res/android\">\n" +
                    "  <share-target\n" +
                    "    android:targetClass=\n" +
                    "      \".app.ShareTargetDemo\">\n" +
                    "    <data android:mimeType=\n" +
                    "      \"text/plain\" />\n" +
                    "    <data android:mimeType=\n" +
                    "      \"image/*\" />\n" +
                    "    <category\n" +
                    "      android:name=\n" +
                    "      \"com.example.android.apis\" +\n" +
                    "      \".SHARE_TARGET\" />\n" +
                    "  </share-target>\n" +
                    "</shortcuts>",
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key elements:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• targetClass: Activity that handles the shared content\n" +
                    "• data/mimeType: Content types your app accepts\n" +
                    "• category: Must match the shortcut's category",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShortcutsXmlCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Publishing Dynamic Shortcuts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Publish shortcuts dynamically via ShortcutManager to appear " +
                    "in the share sheet:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "val shortcutManager =\n" +
                    "  getSystemService(ShortcutManager::class.java)\n" +
                    "val shortcut = ShortcutInfo.Builder(\n" +
                    "    context, \"edit_photo_1\")\n" +
                    "  .setShortLabel(\"Edit Photo\")\n" +
                    "  .setLongLabel(\"Edit photo in Photo Editor\")\n" +
                    "  .setIcon(Icon.createWithResource(\n" +
                    "    context, R.drawable.ic_edit))\n" +
                    "  .setIntent(Intent(\n" +
                    "    Intent.ACTION_SEND,\n" +
                    "    null, context,\n" +
                    "    ShareTargetDemo::class.java))\n" +
                    "  .setCategories(setOf(\n" +
                    "    \"com.example.android.apis\" +\n" +
                    "    \".SHARE_TARGET\"))\n" +
                    "  .build()\n" +
                    "shortcutManager.addDynamicShortcuts(\n" +
                    "  listOf(shortcut))",
            )
        }
    }
}

@Composable
private fun HandlingIntentCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Handling Shared Content",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Handle ACTION_SEND and ACTION_SEND_MULTIPLE in your Activity:",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// In Activity.onCreate()\n" +
                    "when (intent?.action) {\n" +
                    "  Intent.ACTION_SEND -> {\n" +
                    "    if (intent.type == \"text/plain\") {\n" +
                    "      val text = intent.getStringExtra(\n" +
                    "        Intent.EXTRA_TEXT)\n" +
                    "      // Handle shared text\n" +
                    "    } else if (intent.type?.startsWith(\n" +
                    "        \"image/\") == true) {\n" +
                    "      val uri = intent.getParcelableExtra(\n" +
                    "        Uri::class.java,\n" +
                    "        Intent.EXTRA_STREAM)\n" +
                    "      // Handle shared image\n" +
                    "    }\n" +
                    "  }\n" +
                    "  Intent.ACTION_SEND_MULTIPLE -> {\n" +
                    "    val uris = intent.getParcelableArrayListExtra(\n" +
                    "      Uri::class.java,\n" +
                    "      Intent.EXTRA_STREAM)\n" +
                    "    // Handle multiple shared items\n" +
                    "  }\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun ShareTargetBestPracticesCard() {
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
                "Publish share shortcuts dynamically",
                "Use ShortcutManager to add/update shortcuts for share targets. " +
                    "This makes your app appear in the share sheet.",
            )
            BestPracticeRow(
                "Report usage with reportShortcutUsed()",
                "Call ShortcutManager.reportShortcutUsed() when a share target is used. " +
                    "This improves ranking in the share sheet.",
            )
            BestPracticeRow(
                "Handle both text and image shares",
                "Support multiple MIME types to be useful in more sharing contexts.",
            )
            BestPracticeRow(
                "Use ChooserTargetService → ShortcutManager migration",
                "ChooserTargetService is deprecated. Migrate to ShortcutManager-based " +
                    "share targets for Android 13+ compatibility.",
            )
            BestPracticeRow(
                "Keep shortcuts up to date",
                "Update or remove shortcuts when share targets change. " +
                    "Stale shortcuts confuse users.",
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
private fun ShareTargetCodeReferenceCard() {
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
                "// Manifest: Register as share target\n" +
                    "<activity android:name=\".app.ShareTargetDemo\"\n" +
                    "    android:exported=\"true\">\n" +
                    "  <intent-filter>\n" +
                    "    <action android:name=\n" +
                    "        \"android.intent.action.SEND\" />\n" +
                    "    <category android:name=\n" +
                    "        \"android.intent.category.DEFAULT\" />\n" +
                    "    <data android:mimeType=\"text/plain\" />\n" +
                    "  </intent-filter>\n" +
                    "  <intent-filter>\n" +
                    "    <action android:name=\n" +
                    "        \"android.intent.action.SEND\" />\n" +
                    "    <category android:name=\n" +
                    "        \"android.intent.category.DEFAULT\" />\n" +
                    "    <data android:mimeType=\"image/*\" />\n" +
                    "  </intent-filter>\n" +
                    "  <meta-data android:name=\n" +
                    "      \"android.app.shortcuts\"\n" +
                    "    android:resource=\"@xml/shortcuts\" />\n" +
                    "</activity>",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Publish share shortcut\n" +
                    "val shortcut = ShortcutInfo.Builder(\n" +
                    "    context, \"share_edit_photo\")\n" +
                    "  .setShortLabel(\"Edit Photo\")\n" +
                    "  .setIcon(Icon.createWithResource(\n" +
                    "    context, R.drawable.ic_edit))\n" +
                    "  .setIntent(Intent(\n" +
                    "    Intent.ACTION_SEND, null,\n" +
                    "    context, ShareTargetDemo::class.java))\n" +
                    "  .setCategories(setOf(\n" +
                    "    \"com.example.SHARE_TARGET\"))\n" +
                    "  .build()\n" +
                    "shortcutManager.addDynamicShortcuts(\n" +
                    "  listOf(shortcut))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Report shortcut usage for ranking\n" +
                    "shortcutManager.reportShortcutUsed(\n" +
                    "    \"share_edit_photo\")",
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
