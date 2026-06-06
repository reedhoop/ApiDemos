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
import android.content.pm.ShortcutInfo
import android.content.pm.ShortcutManager
import android.graphics.drawable.Icon as AndroidIcon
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Shortcut
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Shortcut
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
 * Demonstrates Dynamic Shortcuts - runtime shortcuts that can be
 * created, updated, and removed by the app.
 *
 * Key APIs demonstrated:
 * - [ShortcutManager] for managing dynamic shortcuts
 * - [ShortcutInfo.Builder] for creating shortcut info
 * - Dynamic, Static, and Pinned shortcut types
 * - Shortcut limits and ranking
 */
class DynamicShortcutsDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            DynamicShortcutsDemoScreen(onBack = { finish() })
        }
    }
}

/** Composable for the Dynamic Shortcuts demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicShortcutsDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var shortcutCount by remember { mutableIntStateOf(0) }
    var statusMessage by remember { mutableStateOf("No shortcuts created yet") }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Dynamic Shortcuts") },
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
            item { ShortcutsOverviewCard() }

            // Shortcut Types Card
            item { ShortcutTypesCard() }

            // Interactive Card
            item {
                InteractiveShortcutsCard(
                    shortcutCount = shortcutCount,
                    statusMessage = statusMessage,
                    onCreateShortcut = {
                        val shortcutManager = context.getSystemService(ShortcutManager::class.java)
                        if (shortcutManager != null) {
                            val maxDynamic = shortcutManager.maxShortcutCountPerActivity
                            if (shortcutCount >= maxDynamic) {
                                statusMessage = "Max dynamic shortcuts reached ($maxDynamic)"
                                return@InteractiveShortcutsCard
                            }
                            val id = "shortcut_${System.currentTimeMillis()}"
                            val shortcut = ShortcutInfo.Builder(context, id)
                                .setShortLabel("Action ${shortcutCount + 1}")
                                .setLongLabel("Dynamic Shortcut Action ${shortcutCount + 1}")
                                .setIcon(
                                    AndroidIcon.createWithResource(
                                        context,
                                        android.R.drawable.ic_menu_compass,
                                    ),
                                )
                                .setIntent(
                                    Intent(Intent.ACTION_VIEW).setPackage(context.packageName),
                                )
                                .build()
                            shortcutManager.addDynamicShortcuts(listOf(shortcut))
                            shortcutCount = shortcutManager.dynamicShortcuts.size
                            statusMessage = "Created shortcut: ${shortcut.shortLabel}"
                        } else {
                            statusMessage = "ShortcutManager not available"
                        }
                    },
                    onRemoveShortcuts = {
                        val shortcutManager = context.getSystemService(ShortcutManager::class.java)
                        if (shortcutManager != null) {
                            shortcutManager.removeAllDynamicShortcuts()
                            shortcutCount = 0
                            statusMessage = "All dynamic shortcuts removed"
                        }
                    },
                    onReportUsage = {
                        val shortcutManager = context.getSystemService(ShortcutManager::class.java)
                        if (shortcutManager != null && shortcutManager.dynamicShortcuts.isNotEmpty()) {
                            val shortcut = shortcutManager.dynamicShortcuts.first()
                            shortcutManager.reportShortcutUsed(shortcut.id)
                            statusMessage = "Reported usage for: ${shortcut.shortLabel}"
                        } else {
                            statusMessage = "No shortcuts to report usage for"
                        }
                    },
                )
            }

            // Limits Card
            item { ShortcutLimitsCard() }

            // Code Reference Card
            item {
                ShortcutsCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun ShortcutsOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Shortcut,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "What are App Shortcuts?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "App Shortcuts let users quickly access specific actions in " +
                    "your app from the launcher. They appear when users long-press " +
                    "your app icon. The ShortcutManager API allows you to create " +
                    "and manage dynamic shortcuts at runtime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShortcutTypesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "3 Types of Shortcuts",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Static
            ShortcutTypeRow(
                "Static",
                "Defined in XML (shortcuts.xml). Published at install time. " +
                    "Cannot be changed without an app update.",
                Color(0xFF1565C0),
            )

            // Dynamic
            ShortcutTypeRow(
                "Dynamic",
                "Created at runtime via ShortcutManager. Can be added, " +
                    "updated, or removed dynamically. Max 5 per activity.",
                Color(0xFF2E7D32),
            )

            // Pinned
            ShortcutTypeRow(
                "Pinned",
                "Created by user action (e.g., dragging to home screen). " +
                    "Cannot be removed by the app (only disabled). " +
                    "No limit on count.",
                Color(0xFF6A1B9A),
            )
        }
    }
}

@Composable
private fun ShortcutTypeRow(name: String, desc: String, color: Color) {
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
private fun InteractiveShortcutsCard(
    shortcutCount: Int,
    statusMessage: String,
    onCreateShortcut: () -> Unit,
    onRemoveShortcuts: () -> Unit,
    onReportUsage: () -> Unit,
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
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Interactive Demo",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create, remove, and report usage for dynamic shortcuts. " +
                    "Long-press the app icon to see them in the launcher.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Current dynamic shortcuts: $shortcutCount",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onCreateShortcut,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Create Dynamic Shortcut")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onReportUsage,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.PushPin,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Report", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onRemoveShortcuts,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = Color(0xFFC62828),
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Remove All", maxLines = 1)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Status message
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Text(
                    text = statusMessage,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(12.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ShortcutLimitsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Shortcut Limits & Best Practices",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u2022 Max 5 dynamic shortcuts per activity\n" +
                    "\u2022 Max 5 static shortcuts per activity\n" +
                    "\u2022 No limit on pinned shortcuts\n" +
                    "\u2022 Call reportShortcutUsed() for ranking\n" +
                    "\u2022 Shortcuts are backed up and restored automatically\n" +
                    "\u2022 Use short labels (max 10 chars) and long labels (max 25 chars)\n" +
                    "\u2022 Provide icons for each shortcut (adaptive icons recommended)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ShortcutsCodeReferenceCard() {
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
                "// Create a dynamic shortcut\n" +
                    "val shortcut = ShortcutInfo.Builder(context, id)\n" +
                    "    .setShortLabel(\"Compose\")\n" +
                    "    .setLongLabel(\"Compose new email\")\n" +
                    "    .setIcon(Icon.createWithResource(\n" +
                    "        context, R.drawable.ic_compose))\n" +
                    "    .setIntent(Intent(Intent.ACTION_VIEW,\n" +
                    "        Uri.parse(\"mailto:\")))\n" +
                    "    .build()\n" +
                    "shortcutManager.addDynamicShortcuts(\n" +
                    "    listOf(shortcut))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Update a dynamic shortcut\n" +
                    "val updated = ShortcutInfo.Builder(context, id)\n" +
                    "    .setShortLabel(\"New Label\")\n" +
                    "    .build()\n" +
                    "shortcutManager.updateShortcuts(\n" +
                    "    listOf(updated))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Remove all dynamic shortcuts\n" +
                    "shortcutManager.removeAllDynamicShortcuts()\n" +
                    "\n" +
                    "// Report shortcut usage (for ranking)\n" +
                    "shortcutManager.reportShortcutUsed(shortcutId)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Static shortcuts (res/xml/shortcuts.xml)\n" +
                    "<shortcuts>\n" +
                    "  <shortcut\n" +
                    "    android:shortcutId=\"compose\"\n" +
                    "    android:shortcutShortLabel=\"@string/compose\"\n" +
                    "    android:shortcutLongLabel=\"@string/compose_long\"\n" +
                    "    android:icon=\"@drawable/ic_compose\">\n" +
                    "    <intent\n" +
                    "      android:action=\"android.intent.action.VIEW\"\n" +
                    "      android:data=\"mailto:\" />\n" +
                    "  </shortcut>\n" +
                    "</shortcuts>",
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
