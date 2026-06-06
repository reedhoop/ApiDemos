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
import androidx.compose.material.icons.filled.Archive
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Storage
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

/**
 * Demonstrates the App Archiving feature in Android 15+.
 *
 * The system can archive rarely used apps to save space. Archived apps
 * remain on device but the APK is removed while data is preserved.
 * The app icon remains with a cloud download indicator.
 */
class AppArchivingDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AppArchivingDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppArchivingDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("App Archiving") },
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
            item { AppArchivingOverviewCard() }

            // Archive/Restore Flow Card
            item { ArchiveRestoreFlowCard() }

            // Detection Card
            item { ArchiveDetectionCard() }

            // Visual Difference Card
            item { ArchiveVisualCard() }

            // Best Practices Card
            item { ArchiveBestPracticesCard() }

            // Code Reference Card
            item {
                ArchiveCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun AppArchivingOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Archive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "App Archiving (Android 15+)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android 15+ allows the system to archive rarely used apps to " +
                    "save storage space. When an app is archived, its APK is removed " +
                    "but the app's data is preserved. The app icon remains visible " +
                    "with a cloud download indicator, and users can restore the app " +
                    "by tapping the icon.",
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
                        text = "Key Facts:",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    ArchiveFact("APK is removed, but app data and cache are preserved")
                    ArchiveFact("App icon remains with cloud download indicator")
                    ArchiveFact("Users can restore by tapping the archived app icon")
                    ArchiveFact("App is re-downloaded from the Play Store on restore")
                    ArchiveFact("All user data is preserved after restoration")
                }
            }
        }
    }
}

@Composable
private fun ArchiveFact(text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF2E7D32)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF2E7D32),
        )
    }
}

@Composable
fun ArchiveRestoreFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Archive / Restore Flow",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(10.dp))

            ArchiveFlowStep(
                step = "1",
                title = "App is rarely used",
                description = "System detects the app hasn't been used for an extended period",
                color = Color(0xFF78909C),
            )
            ArchiveFlowStep(
                step = "2",
                title = "System archives the app",
                description = "APK is removed, data preserved. Icon shows cloud indicator",
                color = Color(0xFF1565C0),
            )
            ArchiveFlowStep(
                step = "3",
                title = "User taps archived icon",
                description = "System downloads the APK from Play Store and restores the app",
                color = Color(0xFF2E7D32),
            )
            ArchiveFlowStep(
                step = "4",
                title = "App is restored",
                description = "Full app with all user data is available again",
                color = Color(0xFF2E7D32),
                isLast = true,
            )
        }
    }
}

@Composable
private fun ArchiveFlowStep(
    step: String,
    title: String,
    description: String,
    color: Color,
    isLast: Boolean = false,
) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(color),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = step,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            if (!isLast) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(32.dp)
                        .background(color.copy(alpha = 0.3f)),
                )
            }
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 8.dp, bottom = if (isLast) 0.dp else 8.dp),
        ) {
            Text(
                text = title,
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
fun ArchiveDetectionCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PhoneAndroid,
                    contentDescription = null,
                    tint = Color(0xFF4A148C),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Detecting Archived State",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Your app can detect if it has been restored from an archived " +
                    "state using PackageInfo.isArchived. This allows you to handle " +
                    "restoration gracefully:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Check if app was archived\n" +
                        "val packageInfo = packageManager\n" +
                        "  .getPackageInfo(\n" +
                        "    packageName, 0\n" +
                        "  )\n" +
                        "\n" +
                        "if (Build.VERSION.SDK_INT >= 35) {\n" +
                        "  if (packageInfo.isArchived) {\n" +
                        "    // App was archived and restored\n" +
                        "    // Re-initialize if needed\n" +
                        "  }\n" +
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
fun ArchiveVisualCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Storage,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Storage Impact",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Before archiving
            StorageComparison(
                label = "Before Archiving",
                apkSize = "~50 MB",
                dataSize = "~10 MB",
                totalSize = "~60 MB",
                color = Color(0xFF78909C),
            )

            Spacer(modifier = Modifier.height(8.dp))

            // After archiving
            StorageComparison(
                label = "After Archiving",
                apkSize = "0 MB (removed)",
                dataSize = "~10 MB (preserved)",
                totalSize = "~10 MB",
                color = Color(0xFF2E7D32),
            )

            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFE8F5E9),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.CloudDownload,
                        contentDescription = null,
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Archiving can save up to ~80% of app storage space",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF2E7D32),
                    )
                }
            }
        }
    }
}

@Composable
private fun StorageComparison(
    label: String,
    apkSize: String,
    dataSize: String,
    totalSize: String,
    color: Color,
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Spacer(modifier = Modifier.height(4.dp))
            StorageRow("APK:", apkSize)
            StorageRow("Data:", dataSize)
            StorageRow("Total:", totalSize)
        }
    }
}

@Composable
private fun StorageRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ArchiveBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Restore,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Best Practices",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            ArchiveBestPractice("Handle restoration gracefully - check isArchived on startup")
            ArchiveBestPractice("Preserve user data in local storage or backup service")
            ArchiveBestPractice("Re-initialize any runtime state after restoration")
            ArchiveBestPractice("Don't assume the app has been running continuously")
            ArchiveBestPractice("Test your app's behavior after archive/restore cycle")
            ArchiveBestPractice("Consider using Auto Backup for key user data")
        }
    }
}

@Composable
private fun ArchiveBestPractice(text: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF2E7D32)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF2E7D32),
        )
    }
}

@Composable
fun ArchiveCodeReferenceCard() {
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
            CodeSnippetArchive(
                "// Check if app was archived and restored\n" +
                    "fun wasAppArchived(context: Context): Boolean {\n" +
                    "  if (Build.VERSION.SDK_INT >= 35) {\n" +
                    "    val info = context.packageManager\n" +
                    "      .getPackageInfo(\n" +
                    "        context.packageName, 0\n" +
                    "      )\n" +
                    "    return info.isArchived\n" +
                    "  }\n" +
                    "  return false\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetArchive(
                "// Handle archive/restore in Application\n" +
                    "class MyApplication : Application() {\n" +
                    "  override fun onCreate() {\n" +
                    "    super.onCreate()\n" +
                    "    if (wasAppArchived(this)) {\n" +
                    "      // Re-initialize state\n" +
                    "      // Restore from backup\n" +
                    "      // Refresh cached data\n" +
                    "    }\n" +
                    "  }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetArchive(
                "// Request archiving (for testing)\n" +
                    "val packageManager = context.packageManager\n" +
                    "if (Build.VERSION.SDK_INT >= 35) {\n" +
                    "  // Use PackageInstaller to request\n" +
                    "  // archiving for testing purposes\n" +
                    "  packageManager.packageInstaller\n" +
                    "    .archivePackage(packageName)\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetArchive(code: String) {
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
