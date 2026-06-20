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

import com.example.android.apis.R
import android.content.Context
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
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.res.stringResource
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Demonstrates DataStore - the modern replacement for SharedPreferences.
 *
 * Key APIs demonstrated:
 * - [preferencesDataStore] for creating a Preferences DataStore
 * - [DataStore.edit] for writing preferences
 * - [DataStore.data] for reading preferences as a Flow
 * - [booleanPreferencesKey] and [stringPreferencesKey] for type-safe keys
 */
class DataStoreDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            DataStoreDemoScreen(onBack = { finish() })
        }
    }
}

/** Top-level DataStore instance (singleton via delegate). */
val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "demo_settings")

/** Preference keys. */
object DemoKeys {
    val DARK_MODE = booleanPreferencesKey("dark_mode")
    val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
    val AUTO_SYNC = booleanPreferencesKey("auto_sync")
    val USERNAME = stringPreferencesKey("username")
}

/** Composable for the DataStore demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataStoreDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Read preferences as Compose state
    val darkMode by context.dataStore.data
        .map { it[DemoKeys.DARK_MODE] ?: false }
        .collectAsState(initial = false)
    val notifications by context.dataStore.data
        .map { it[DemoKeys.NOTIFICATIONS] ?: true }
        .collectAsState(initial = true)
    val autoSync by context.dataStore.data
        .map { it[DemoKeys.AUTO_SYNC] ?: false }
        .collectAsState(initial = false)
    val username by context.dataStore.data
        .map { it[DemoKeys.USERNAME] ?: "" }
        .collectAsState(initial = "")

    var usernameInput by remember { mutableStateOf(username) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_datastore_title)) },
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
                DataStoreOverviewCard()
            }

            // SharedPreferences vs DataStore Card
            item {
                DsComparisonCard()
            }

            // Interactive Settings Card
            item {
                SettingsCard(
                    darkMode = darkMode,
                    notifications = notifications,
                    autoSync = autoSync,
                    username = username,
                    usernameInput = usernameInput,
                    onDarkModeChange = { newValue ->
                        CoroutineScope(Dispatchers.IO).launch {
                            context.dataStore.edit { it[DemoKeys.DARK_MODE] = newValue }
                        }
                    },
                    onNotificationsChange = { newValue ->
                        CoroutineScope(Dispatchers.IO).launch {
                            context.dataStore.edit { it[DemoKeys.NOTIFICATIONS] = newValue }
                        }
                    },
                    onAutoSyncChange = { newValue ->
                        CoroutineScope(Dispatchers.IO).launch {
                            context.dataStore.edit { it[DemoKeys.AUTO_SYNC] = newValue }
                        }
                    },
                    onUsernameChange = { newInput ->
                        usernameInput = newInput
                        CoroutineScope(Dispatchers.IO).launch {
                            context.dataStore.edit { it[DemoKeys.USERNAME] = newInput }
                        }
                    },
                )
            }

            // Data Flow Card
            item {
                DsDataFlowCard()
            }

            // Code Reference Card
            item {
                DataStoreCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DataStoreOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Storage,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_datastore_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_datastore_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u2022 ${stringResource(R.string.app_datastore_overview_prefs)}\n" +
                    "\u2022 ${stringResource(R.string.app_datastore_overview_proto)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DsComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_datastore_comparison_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_async), stringResource(R.string.app_datastore_comparison_async_sp), stringResource(R.string.app_datastore_comparison_async_ds))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_type_safety), stringResource(R.string.app_datastore_comparison_type_safety_sp), stringResource(R.string.app_datastore_comparison_type_safety_ds))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_error), stringResource(R.string.app_datastore_comparison_error_sp), stringResource(R.string.app_datastore_comparison_error_ds))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_consistency), stringResource(R.string.app_datastore_comparison_consistency_sp), stringResource(R.string.app_datastore_comparison_consistency_ds))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_coroutines), stringResource(R.string.app_datastore_comparison_coroutines_sp), stringResource(R.string.app_datastore_comparison_coroutines_ds))
            DsComparisonRow(stringResource(R.string.app_datastore_comparison_migration), stringResource(R.string.app_datastore_comparison_migration_sp), stringResource(R.string.app_datastore_comparison_migration_ds))
        }
    }
}

@Composable
private fun DsComparisonRow(feature: String, sharedPrefs: String, datastore: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "  ${stringResource(R.string.app_datastore_shared_prefs_prefix)} $sharedPrefs",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC62828),
                modifier = Modifier.weight(1f),
            )
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "  ${stringResource(R.string.app_datastore_ds_prefix)} $datastore",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32),
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun SettingsCard(
    darkMode: Boolean,
    notifications: Boolean,
    autoSync: Boolean,
    username: String,
    usernameInput: String,
    onDarkModeChange: (Boolean) -> Unit,
    onNotificationsChange: (Boolean) -> Unit,
    onAutoSyncChange: (Boolean) -> Unit,
    onUsernameChange: (String) -> Unit,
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
                    imageVector = Icons.Filled.Settings,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_datastore_settings_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_datastore_settings_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Dark Mode Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.app_datastore_dark_mode), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = darkMode, onCheckedChange = onDarkModeChange)
            }

            // Notifications Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(stringResource(R.string.app_datastore_notifications), style = MaterialTheme.typography.bodyMedium)
                Switch(checked = notifications, onCheckedChange = onNotificationsChange)
            }

            // Auto Sync Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = if (autoSync) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_datastore_auto_sync), style = MaterialTheme.typography.bodyMedium)
                }
                Switch(checked = autoSync, onCheckedChange = onAutoSyncChange)
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Username TextField
            TextField(
                value = usernameInput,
                onValueChange = onUsernameChange,
                label = { Text(stringResource(R.string.app_datastore_username)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Current values display
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = stringResource(R.string.app_datastore_current_values),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "darkMode=$darkMode, notifications=$notifications, " +
                            "autoSync=$autoSync, username=\"$username\"",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DsDataFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_datastore_flow_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_datastore_flow_desc),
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
                    text = "context.dataStore.data\n" +
                        "    .map { prefs -> prefs[BOOLEAN_KEY] ?: false }\n" +
                        "    .collectAsState(initial = false)",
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
private fun DataStoreCodeReferenceCard() {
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
                "// Define DataStore (top-level singleton)\n" +
                    "val Context.dataStore by preferencesDataStore(\n" +
                    "    name = \"settings\"\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Define keys\n" +
                    "val DARK_MODE = booleanPreferencesKey(\"dark_mode\")\n" +
                    "val USERNAME = stringPreferencesKey(\"username\")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Write value (suspend function)\n" +
                    "context.dataStore.edit { settings ->\n" +
                    "    settings[DARK_MODE] = true\n" +
                    "    settings[USERNAME] = \"Alice\"\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Read value as Flow\n" +
                    "val darkMode: Flow<Boolean> = context.dataStore.data\n" +
                    "    .map { prefs -> prefs[DARK_MODE] ?: false }",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Proto DataStore (typed objects)\n" +
                    "val Context.protoDataStore by dataStore(\n" +
                    "    fileName = \"settings.pb\",\n" +
                    "    serializer = SettingsSerializer\n" +
                    ")\n" +
                    "// SettingsSerializer implements\n" +
                    "// Serializer<Settings> with protobuf",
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
