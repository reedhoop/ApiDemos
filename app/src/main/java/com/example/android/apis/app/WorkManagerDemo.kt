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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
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
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R
import androidx.compose.ui.unit.dp
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters

/**
 * Demonstrates WorkManager - the recommended solution for deferrable,
 * guaranteed background work in Android.
 *
 * Key APIs demonstrated:
 * - [WorkManager] for scheduling background work
 * - [OneTimeWorkRequest] for one-off tasks
 * - [PeriodicWorkRequestBuilder] for recurring tasks
 * - [Constraints] for work requirements (network, charging, etc.)
 * - [WorkInfo.State] for observing work status
 */
class WorkManagerDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            WorkManagerDemoScreen(onBack = { finish() })
        }
    }
}

/** A simple Worker that simulates image compression. */
class CompressWorker(
    context: android.content.Context,
    params: WorkerParameters,
) : Worker(context, params) {

    override fun doWork(): Result {
        // Simulate compression work
        Thread.sleep(2000)
        val inputPath = inputData.getString("image_path") ?: "unknown"
        val outputPath = "$inputPath.compressed"
        val outputData = Data.Builder()
            .putString("output_path", outputPath)
            .build()
        return Result.success(outputData)
    }
}

/** Composable for the WorkManager demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkManagerDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var workStatus by remember { mutableStateOf("Idle") }
    var workId by remember { mutableStateOf<java.util.UUID?>(null) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_wm_demo_title)) },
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
                WmOverviewCard()
            }

            // Comparison Card
            item {
                WmComparisonCard()
            }

            // OneTime Work Card
            item {
                OneTimeWorkCard(
                    workStatus = workStatus,
                    onEnqueue = {
                        val request = OneTimeWorkRequestBuilder<CompressWorker>()
                            .setInputData(
                                Data.Builder()
                                    .putString("image_path", "/photos/img_001.jpg")
                                    .build(),
                            )
                            .build()
                        workId = request.id
                        workStatus = "ENQUEUED"
                        WorkManager.getInstance(context).enqueue(request)

                        // Observe work status
                        WorkManager.getInstance(context)
                            .getWorkInfoByIdLiveData(request.id)
                            .observeForever { info ->
                                if (info != null) {
                                    workStatus = when (info.state) {
                                        WorkInfo.State.ENQUEUED -> "ENQUEUED"
                                        WorkInfo.State.RUNNING -> "RUNNING"
                                        WorkInfo.State.SUCCEEDED -> "SUCCEEDED"
                                        WorkInfo.State.FAILED -> "FAILED"
                                        WorkInfo.State.CANCELLED -> "CANCELLED"
                                        WorkInfo.State.BLOCKED -> "BLOCKED"
                                    }
                                }
                            }
                    },
                )
            }

            // Work Status Card
            item {
                WorkStatusCard(status = workStatus)
            }

            // Constraints Card
            item {
                ConstraintsCard()
            }

            // When To Use Card
            item {
                WmWhenToUseCard()
            }

            // Code Reference Card
            item {
                WorkManagerCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun WmOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_wm_what_is),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_wm_what_is_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_wm_key_characteristics),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.app_wm_char_deferrable) + "\n" +
                    stringResource(R.string.app_wm_char_guaranteed) + "\n" +
                    stringResource(R.string.app_wm_char_compatible) + "\n" +
                    stringResource(R.string.app_wm_char_lifecycle) + "\n" +
                    stringResource(R.string.app_wm_char_constraint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun WmComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_wm_vs_alternatives),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            WmComparisonRow("JobScheduler", "API 21+", "Deprecated for most use cases") // Demo: technical identifier
            WmComparisonRow("AlarmManager", "All", "Only for exact alarms, not guaranteed") // Demo: technical identifier
            WmComparisonRow("Firebase JobDispatcher", "With Play Services", "Deprecated, use WorkManager") // Demo: technical identifier
            WmComparisonRow("WorkManager", "API 14+", "Recommended for deferrable background work") // Demo: technical identifier
        }
    }
}

@Composable
private fun WmComparisonRow(name: String, api: String, note: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = api,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(0.6f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = note,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1.4f),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun OneTimeWorkCard(workStatus: String, onEnqueue: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Compress,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_wm_onetime_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_wm_onetime_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onEnqueue,
                enabled = workStatus == "Idle" || workStatus == "SUCCEEDED" ||
                    workStatus == "FAILED" || workStatus == "CANCELLED",
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    imageVector = Icons.Filled.Compress,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(stringResource(R.string.app_wm_compress_image))
            }
        }
    }
}

@Composable
private fun WorkStatusCard(status: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (status) {
                "SUCCEEDED" -> Color(0xFFE8F5E9)
                "FAILED", "CANCELLED" -> Color(0xFFFFEBEE)
                "RUNNING" -> Color(0xFFE3F2FD)
                "ENQUEUED", "BLOCKED" -> Color(0xFFFFF8E1)
                else -> MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (status == "SUCCEEDED") {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(32.dp),
                )
            } else if (status == "RUNNING") {
                Icon(
                    imageVector = Icons.Filled.Replay,
                    contentDescription = null,
                    tint = Color(0xFF1565C0),
                    modifier = Modifier.size(32.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = stringResource(R.string.app_wm_work_status, status),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = when (status) {
                        "ENQUEUED" -> stringResource(R.string.app_wm_status_enqueued) // Demo: WorkInfo.State
                        "RUNNING" -> stringResource(R.string.app_wm_status_running) // Demo: WorkInfo.State
                        "SUCCEEDED" -> stringResource(R.string.app_wm_status_succeeded) // Demo: WorkInfo.State
                        "FAILED" -> stringResource(R.string.app_wm_status_failed) // Demo: WorkInfo.State
                        "CANCELLED" -> stringResource(R.string.app_wm_status_cancelled) // Demo: WorkInfo.State
                        "BLOCKED" -> stringResource(R.string.app_wm_status_blocked) // Demo: WorkInfo.State
                        else -> stringResource(R.string.app_wm_status_idle)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun ConstraintsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_wm_constraints),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_wm_constraints_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ConstraintRow("Network", "CONNECTED, METERED, UNMETERED, NOT_REQUIRED") // Demo: constraint names
            ConstraintRow("Battery", "NOT_LOW \u2014 device not in low battery") // Demo: constraint name
            ConstraintRow("Storage", "NOT_LOW \u2014 storage not low") // Demo: constraint name
            ConstraintRow("Charging", "REQUIRES_CHARGING \u2014 device is charging") // Demo: constraint name
        }
    }
}

@Composable
private fun ConstraintRow(name: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
    ) {
        Text(
            text = "$name: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = desc,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WmWhenToUseCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_wm_when_to_use),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            WmWhenToUseRow(
                "WorkManager", // Demo: class name
                stringResource(R.string.app_wm_use_workmanager_desc),
            )
            WmWhenToUseRow(
                "Foreground Service", // Demo: class name
                stringResource(R.string.app_wm_use_foreground_desc),
            )
            WmWhenToUseRow(
                "AlarmManager", // Demo: class name
                stringResource(R.string.app_wm_use_alarm_desc),
            )
        }
    }
}

@Composable
private fun WmWhenToUseRow(tool: String, use: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Text(
            text = "$tool: ",
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = use,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun WorkManagerCodeReferenceCard() {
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
                "// OneTimeWorkRequest\n" +
                    "val request = OneTimeWorkRequestBuilder<CompressWorker>()\n" +
                    "    .setInputData(Data.Builder()\n" +
                    "        .putString(\"image_path\", path).build())\n" +
                    "    .setConstraints(Constraints.Builder()\n" +
                    "        .setRequiredNetworkType(NetworkType.CONNECTED)\n" +
                    "        .setRequiresCharging(true).build())\n" +
                    "    .setBackoffCriteria(\n" +
                    "        BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)\n" +
                    "    .build()\n" +
                    "WorkManager.getInstance(context).enqueue(request)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// PeriodicWorkRequest (min interval: 15 min)\n" +
                    "val periodic = PeriodicWorkRequestBuilder<\n" +
                    "    SyncWorker>(15, TimeUnit.MINUTES)\n" +
                    "    .build()\n" +
                    "WorkManager.getInstance(context)\n" +
                    "    .enqueueUniquePeriodicWork(\n" +
                    "        \"sync_work\",\n" +
                    "        ExistingPeriodicWorkPolicy.KEEP,\n" +
                    "        periodic)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Chained Work\n" +
                    "WorkManager.getInstance(context)\n" +
                    "    .beginWith(filterWork)\n" +
                    "    .then(compressWork)\n" +
                    "    .then(uploadWork)\n" +
                    "    .enqueue()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Observe work status\n" +
                    "WorkManager.getInstance(context)\n" +
                    "    .getWorkInfoByIdLiveData(request.id)\n" +
                    "    .observe(this) { workInfo ->\n" +
                    "        when (workInfo?.state) {\n" +
                    "            SUCCEEDED -> /* handle success */\n" +
                    "            FAILED -> /* handle failure */\n" +
                    "            else -> /* other states */\n" +
                    "        }\n" +
                    "    }",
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
