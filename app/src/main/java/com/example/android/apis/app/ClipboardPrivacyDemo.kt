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

import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.android.apis.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Demonstrates Clipboard Privacy changes on Android 12+.
 *
 * Realistic scenario: A "Coupon Code" app that reads coupon codes from clipboard.
 *
 * Key APIs demonstrated:
 * - [ClipboardManager] for reading clipboard data
 * - Clipboard privacy Toast notifications on Android 12+
 * - Clipboard access restrictions on Android 13+
 */
class ClipboardPrivacyDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ClipboardPrivacyDemoScreen(onBack = { finish() })
        }
    }
}

/** Represents a clipboard read attempt in the timeline. */
private data class ClipboardReadEntry(
    val timestamp: Long,
    val content: String,
    val methodResId: Int,
    val isProgrammatic: Boolean = false,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClipboardPrivacyDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var couponField by remember { mutableStateOf("") }
    var clipboardContent by remember { mutableStateOf("") }
    var readHistory by remember { mutableStateOf(listOf<ClipboardReadEntry>()) }

    val clipboardManager = remember {
        context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    }

    val sdkInt = Build.VERSION.SDK_INT

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_clipboard_privacy_title)) },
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
            item {
                ClipboardOverviewCard(sdkInt = sdkInt)
            }

            // Privacy Status Card
            item {
                ClipboardPrivacyStatusCard(sdkInt = sdkInt)
            }

            // Paste Coupon Code Card
            item {
                PasteCouponCard(
                    couponField = couponField,
                    onCouponChange = { couponField = it },
                    onPasteClick = {
                        val clip = clipboardManager.primaryClip
                        if (clip != null && clip.itemCount > 0) {
                            val text = clip.getItemAt(0)?.text?.toString()
                                ?: context.getString(R.string.app_clipboard_privacy_empty_value)
                            couponField = text
                            readHistory = readHistory + ClipboardReadEntry(
                                timestamp = System.currentTimeMillis(),
                                content = text,
                                methodResId = R.string.app_clipboard_privacy_method_user,
                            )
                        } else {
                            Toast.makeText(context, context.getString(R.string.app_clipboard_privacy_empty_toast), Toast.LENGTH_SHORT).show()
                        }
                    },
                )
            }

            // Programmatic Read Card
            item {
                ProgrammaticReadCard(
                    onReadClick = {
                        val clip = clipboardManager.primaryClip
                        val content = if (clip != null && clip.itemCount > 0) {
                            clip.getItemAt(0)?.text?.toString()
                                ?: context.getString(R.string.app_clipboard_privacy_empty_value)
                        } else {
                            context.getString(R.string.app_clipboard_privacy_no_data)
                        }
                        clipboardContent = content
                        readHistory = readHistory + ClipboardReadEntry(
                            timestamp = System.currentTimeMillis(),
                            content = content,
                            methodResId = R.string.app_clipboard_privacy_method_programmatic,
                            isProgrammatic = true,
                        )
                    },
                    clipboardContent = clipboardContent,
                )
            }

            // Mock Toast Card
            item {
                MockToastCard(sdkInt = sdkInt)
            }

            // Read History Card
            item {
                ReadHistoryCard(history = readHistory)
            }

            // Best Practices Card
            item {
                ClipboardBestPracticesCard()
            }

            // Code Reference Card
            item {
                ClipboardCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ClipboardOverviewCard(sdkInt: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ContentPaste,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_changes_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_clipboard_privacy_changes_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (sdkInt >= 33) Color(0xFFFFF3E0)
                    else if (sdkInt >= 31) Color(0xFFE8F5E9)
                    else MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = if (sdkInt >= 33) Color(0xFFE65100) else Color(0xFF2E7D32),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = when {
                            sdkInt >= 33 -> stringResource(R.string.app_clipboard_privacy_android13_restricted)
                            sdkInt >= 31 -> stringResource(R.string.app_clipboard_privacy_android12_toast)
                            else -> stringResource(R.string.app_clipboard_privacy_pre12_no_notification)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@Composable
private fun ClipboardPrivacyStatusCard(sdkInt: Int) {
    val features = listOf(
        Triple("Android 10", "Background clipboard read blocked", sdkInt >= 29),
        Triple("Android 12", "Toast shown on cross-app clipboard read", sdkInt >= 31),
        Triple("Android 13", "Clipboard access restricted to foreground apps", sdkInt >= 33),
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_clipboard_privacy_status_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            features.forEach { (version, feature, active) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (active) Icons.Filled.Lock else Icons.Filled.Visibility,
                        contentDescription = null,
                        tint = if (active) Color(0xFF2E7D32) else Color(0xFF9E9E9E),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "$version: $feature",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (active) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = if (active) stringResource(R.string.app_active) else stringResource(R.string.app_not_available),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (active) Color(0xFF2E7D32) else Color(0xFF9E9E9E),
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun PasteCouponCard(
    couponField: String,
    onCouponChange: (String) -> Unit,
    onPasteClick: () -> Unit,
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
                    imageVector = Icons.Filled.ContentPaste,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_paste_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_clipboard_privacy_paste_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = couponField,
                onValueChange = onCouponChange,
                label = { Text(stringResource(R.string.app_clipboard_privacy_coupon_label)) },
                placeholder = { Text(stringResource(R.string.app_clipboard_privacy_coupon_placeholder)) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onPasteClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.ContentPaste,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.app_clipboard_privacy_paste_button))
            }
        }
    }
}

@Composable
private fun ProgrammaticReadCard(
    onReadClick: () -> Unit,
    clipboardContent: String,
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
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_programmatic_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_clipboard_privacy_programmatic_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onReadClick,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.app_clipboard_privacy_read_button))
            }
            if (clipboardContent.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFFFEBEE),
                    ),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = stringResource(R.string.app_clipboard_privacy_content_label),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFC62828),
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = clipboardContent,
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                            color = Color(0xFFC62828),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MockToastCard(sdkInt: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_clipboard_privacy_toast_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_clipboard_privacy_toast_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Mock system Toast
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF323232),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.ContentPaste,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.app_clipboard_privacy_toast_message),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (sdkInt < 31) {
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_toast_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE65100),
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun ReadHistoryCard(history: List<ClipboardReadEntry>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_history_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            if (history.isEmpty()) {
                Text(
                    text = stringResource(R.string.app_clipboard_privacy_history_empty),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                val reversedHistory = history.reversed()
                reversedHistory.forEach { entry ->
                    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
                    val timeStr = sdf.format(Date(entry.timestamp))
                    HistoryEntryCard(entry = entry, timeStr = timeStr)
                }
            }
        }
    }
}

@Composable
private fun HistoryEntryCard(entry: ClipboardReadEntry, timeStr: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (entry.isProgrammatic)
                Color(0xFFFFEBEE) else Color(0xFFE8F5E9),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(entry.methodResId),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = if (entry.isProgrammatic)
                        Color(0xFFC62828) else Color(0xFF2E7D32),
                )
                Text(
                    text = entry.content.take(50),
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    maxLines = 1,
                )
            }
            Text(
                text = timeStr,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ClipboardBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_best_practices),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BestPracticeRow(
                stringResource(R.string.app_do),
                stringResource(R.string.app_clipboard_privacy_bp_user_init),
                true,
            )
            BestPracticeRow(
                stringResource(R.string.app_dont),
                stringResource(R.string.app_clipboard_privacy_bp_no_programmatic),
                false,
            )
            BestPracticeRow(
                stringResource(R.string.app_do),
                stringResource(R.string.app_clipboard_privacy_bp_explicit),
                true,
            )
            BestPracticeRow(
                stringResource(R.string.app_dont),
                stringResource(R.string.app_clipboard_privacy_bp_no_monitor),
                false,
            )
            BestPracticeRow(
                stringResource(R.string.app_do),
                stringResource(R.string.app_clipboard_privacy_bp_graceful),
                true,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE3F2FD),
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.app_clipboard_privacy_comparison_title),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1565C0),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.app_clipboard_privacy_comparison_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFF1565C0),
                    )
                }
            }
        }
    }
}

@Composable
private fun BestPracticeRow(label: String, text: String, isDo: Boolean) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = "$label:",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Bold,
            color = if (isDo) Color(0xFF2E7D32) else Color(0xFFC62828),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun ClipboardCodeReferenceCard() {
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
            CodeSnippet(
                "// Get ClipboardManager\n" +
                    "val clipboardManager = getSystemService(\n" +
                    "    CLIPBOARD_SERVICE) as ClipboardManager\n",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Read clipboard content\n" +
                    "val clip = clipboardManager.primaryClip\n" +
                    "if (clip != null && clip.itemCount > 0) {\n" +
                    "    val text = clip.getItemAt(0)?.text\n" +
                    "    // On Android 12+, system shows a Toast\n" +
                    "    // when reading from another app\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Set clipboard content\n" +
                    "val clip = ClipData.newPlainText(\n" +
                    "    \"label\", \"content\")\n" +
                    "clipboardManager.setPrimaryClip(clip)\n" +
                    "// On Android 13+, this is also notified\n" +
                    "// to other apps only when they focus",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Listen for clipboard changes (restricted)\n" +
                    "// On Android 13+, OnPrimaryClipChangedListener\n" +
                    "// only receives callbacks when the app is in\n" +
                    "// the foreground\n" +
                    "clipboardManager.addPrimaryClipChangedListener {\n" +
                    "    // Handle clipboard change\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Migration: Use paste action instead\n" +
                    "// In Compose, use TextField with paste support\n" +
                    "// In Views, use EditText with\n" +
                    "//   android:inputType=\"text\"\n" +
                    "// The system handles paste via IME\n" +
                    "// without triggering privacy Toast",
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
