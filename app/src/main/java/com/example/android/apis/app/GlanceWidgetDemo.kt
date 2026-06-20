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
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddTask
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Widgets
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

/**
 * Demonstrates Glance - Jetpack Compose style widget development.
 *
 * This is an INFORMATIONAL demo showing how to build Glance widgets,
 * including code patterns, visual previews, and lifecycle explanations.
 *
 * Key concepts demonstrated:
 * - Glance vs RemoteViews comparison
 * - Key Glance composables
 * - GlanceAppService lifecycle
 * - Action handling and state management
 * - Manifest registration
 */
class GlanceWidgetDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            GlanceWidgetDemoScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlanceWidgetDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_glance_title)) },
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

            item { GlanceOverviewCard() }
            item { GlanceVsRemoteViewsCard() }
            item { GlanceComposablesCard() }
            item { GlanceLifecycleCard() }
            item { TaskCounterWidgetPreviewCard() }
            item { GlanceActionCodeCard() }
            item { GlanceStateManagementCard() }
            item { GlanceManifestCard() }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun GlanceOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Widgets,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_glance_what_is),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_overview_bullets),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun GlanceVsRemoteViewsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_vs_remote_views),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ComparisonRow(stringResource(R.string.app_glance_comp_api_style), stringResource(R.string.app_glance_comp_imperative), stringResource(R.string.app_glance_comp_declarative))
            ComparisonRow(stringResource(R.string.app_glance_comp_type_safety), stringResource(R.string.app_glance_comp_no_string_refs), stringResource(R.string.app_glance_comp_typed))
            ComparisonRow(stringResource(R.string.app_glance_comp_state_mgmt), stringResource(R.string.app_glance_comp_manual), stringResource(R.string.app_glance_comp_builtin))
            ComparisonRow(stringResource(R.string.app_glance_comp_preview), stringResource(R.string.app_glance_comp_no_preview), stringResource(R.string.app_glance_comp_as_preview))
            ComparisonRow(stringResource(R.string.app_glance_comp_compose_reuse), stringResource(R.string.app_glance_comp_not_possible), stringResource(R.string.app_glance_comp_similar_model))
            ComparisonRow(stringResource(R.string.app_glance_comp_material3), stringResource(R.string.app_glance_comp_manual_styling), stringResource(R.string.app_glance_comp_glance_m3))
            ComparisonRow(stringResource(R.string.app_glance_comp_min_sdk), "API 1", "API 21+") // Demo: technical identifiers
        }
    }
}

@Composable
private fun ComparisonRow(feature: String, remoteViews: String, glance: String) {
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
        Text(
            text = "  RemoteViews: $remoteViews",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFC62828),
        )
        Text(
            text = "  Glance: $glance",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF2E7D32),
        )
    }
}

@Composable
private fun GlanceComposablesCard() {
    val composables = listOf(
        "Text" to stringResource(R.string.app_glance_comp_text_desc),
        "Button" to stringResource(R.string.app_glance_comp_button_desc),
        "Image" to stringResource(R.string.app_glance_comp_image_desc),
        "LazyColumn" to stringResource(R.string.app_glance_comp_lazy_column_desc),
        "CheckBox" to stringResource(R.string.app_glance_comp_checkbox_desc),
        "Switch" to stringResource(R.string.app_glance_comp_switch_desc),
        "Spacer" to stringResource(R.string.app_glance_comp_spacer_desc),
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_composables_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_composables_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            composables.forEach { (name, desc) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "\u2014 $desc",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Glance composable example\n" +
                    "GlanceComposable {\n" +
                    "    Text(\"Hello Widget!\")\n" +
                    "    Button(\n" +
                    "        action = StartActivity<MainActivity>(),\n" +
                    "        text = \"Open App\"\n" +
                    "    )\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun GlanceLifecycleCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_lifecycle_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_lifecycle_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Lifecycle flow
            val steps = listOf(
                stringResource(R.string.app_glance_lifecycle_step1),
                stringResource(R.string.app_glance_lifecycle_step2),
                stringResource(R.string.app_glance_lifecycle_step3),
                stringResource(R.string.app_glance_lifecycle_step4),
                stringResource(R.string.app_glance_lifecycle_step5),
                stringResource(R.string.app_glance_lifecycle_step6),
            )
            steps.forEach { step ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 2.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(step, style = MaterialTheme.typography.bodySmall)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "class TaskWidget : GlanceAppService() {\n" +
                    "    override suspend fun provideGlance(\n" +
                    "        id: GlanceId\n" +
                    "    ) {\n" +
                    "        provideContent {\n" +
                    "            // Your widget UI here\n" +
                    "            TaskWidgetContent()\n" +
                    "        }\n" +
                    "    }\n" +
                    "}",
            )
        }
    }
}

// ── Interactive Widget Preview ──────────────────────────────────────────

data class TaskItem(val title: String, val completed: Boolean)

@Composable
private fun TaskCounterWidgetPreviewCard() {
    var tasks by remember {
        mutableStateOf(
            listOf(
                TaskItem("Review PR #42", false),
                TaskItem("Update documentation", true),
                TaskItem("Fix login bug", false),
                TaskItem("Deploy v2.1", false),
            ),
        )
    }
    val completedCount = tasks.count { it.completed }
    val totalCount = tasks.size

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_glance_widget_preview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_widget_preview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Simulated widget frame
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp))
                    .padding(16.dp),
            ) {
                Column {
                    // Widget header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AddTask,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.app_glance_task_counter),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                        }
                        Text(
                            text = "$completedCount/$totalCount",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Progress bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f)
                                .height(6.dp)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(3.dp)),
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Task list
                    tasks.forEachIndexed { index, task ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 2.dp),
                        ) {
                            Checkbox(
                                checked = task.completed,
                                onCheckedChange = { checked ->
                                    tasks = tasks.toMutableList().apply {
                                        this[index] = task.copy(completed = checked)
                                    }
                                },
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (task.completed) {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Glance widget composable\n" +
                    "@GlanceComposable\n" +
                    "fun TaskWidgetContent() {\n" +
                    "    val tasks = currentState<TaskState>()\n" +
                    "    Column {\n" +
                    "        Text(\"Task Counter\")\n" +
                    "        Text(\"\${tasks.completed}/\${tasks.total}\")\n" +
                    "        tasks.items.forEach { task ->\n" +
                    "            CheckBox(checked = task.done,\n" +
                    "                onCheckedChange =\n" +
                    "                    actionToggleTask(task.id))\n" +
                    "            Text(task.title)\n" +
                    "        }\n" +
                    "    }\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun GlanceActionCodeCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_action_handling_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_action_handling_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val actionTypes = listOf(
                "actionStartActivity" to stringResource(R.string.app_glance_action_start_activity_desc),
                "actionStartService" to stringResource(R.string.app_glance_action_start_service_desc),
                "actionRunCallback" to stringResource(R.string.app_glance_action_run_callback_desc),
                "actionToggle" to stringResource(R.string.app_glance_action_toggle_desc),
            )
            actionTypes.forEach { (name, desc) ->
                Row(
                    modifier = Modifier.padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(MaterialTheme.colorScheme.tertiary, CircleShape),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = " \u2014 $desc",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Define an action callback\n" +
                    "class ToggleTaskCallback : ActionCallback {\n" +
                    "    override suspend fun onAction(\n" +
                    "        context: Context,\n" +
                    "        glanceId: GlanceId,\n" +
                    "        parameters: ActionParameters\n" +
                    "    ) {\n" +
                    "        val taskId = parameters[keyTaskId]\n" +
                    "        // Update state in DataStore\n" +
                    "        updateAppWidgetState(context, taskId)\n" +
                    "        // Trigger widget refresh\n" +
                    "        updateAll(context)\n" +
                    "    }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Use action in composable\n" +
                    "CheckBox(\n" +
                    "    checked = task.completed,\n" +
                    "    onCheckedChange = actionRunCallback<\n" +
                    "        ToggleTaskCallback\n" +
                    "    >(\n" +
                    "        actionParametersOf(keyTaskId to task.id)\n" +
                    "    )\n" +
                    ")",
            )
        }
    }
}

@Composable
private fun GlanceStateManagementCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_state_management_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_state_management_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // State flow diagram
            val flowSteps = listOf(
                stringResource(R.string.app_glance_state_step1),
                stringResource(R.string.app_glance_state_step2),
                stringResource(R.string.app_glance_state_step3),
                stringResource(R.string.app_glance_state_step4),
                stringResource(R.string.app_glance_state_step5),
            )
            flowSteps.forEachIndexed { index, step ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(step, style = MaterialTheme.typography.bodySmall)
                }
                if (index < flowSteps.lastIndex) {
                    Box(
                        modifier = Modifier
                            .padding(start = 11.dp)
                            .width(2.dp)
                            .height(12.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Read state in widget\n" +
                    "@GlanceComposable\n" +
                    "fun WidgetContent() {\n" +
                    "    val prefs = currentState<Preferences>()\n" +
                    "    val count = prefs[intKey(\"task_count\")] ?: 0\n" +
                    "    Text(\"Tasks: \$count\")\n" +
                    "}\n\n" +
                "// Update state in ActionCallback\n" +
                    "override suspend fun onAction(...) {\n" +
                    "    updateAppWidgetState(context,\n" +
                    "        PreferencesGlanceStateDefinition,\n" +
                    "        glanceId\n" +
                    "    ) { prefs ->\n" +
                    "        prefs.toMutablePreferences()\n" +
                    "            .apply { this[intKey(\"count\")] = newValue }\n" +
                    "    }\n" +
                    "    updateAll(context)\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun GlanceManifestCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_glance_manifest_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_glance_manifest_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            CodeSnippet(
                "<!-- 1. AndroidManifest.xml -->\n" +
                    "<service\n" +
                    "    android:name=\".TaskWidget\"\n" +
                    "    android:exported=\"true\">\n" +
                    "    <intent-filter>\n" +
                    "        <action\n" +
                    "            android:name=\n" +
                    "            \"android.appwidget.action.APPWIDGET_UPDATE\" />\n" +
                    "    </intent-filter>\n" +
                    "    <meta-data\n" +
                    "        android:name=\"android.appwidget.provider\"\n" +
                    "        android:resource=\"@xml/task_widget_info\" />\n" +
                    "</service>",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "<!-- 2. res/xml/task_widget_info.xml -->\n" +
                    "<appwidget-provider\n" +
                    "    xmlns:android=\"...\"\n" +
                    "    android:minWidth=\"180dp\"\n" +
                    "    android:minHeight=\"110dp\"\n" +
                    "    android:targetCellWidth=\"3\"\n" +
                    "    android:targetCellHeight=\"2\"\n" +
                    "    android:updatePeriodMillis=\"1800000\"\n" +
                    "    android:initialLayout=\n" +
                    "        \"@layout/task_widget_loading\"\n" +
                    "    android:description=\"@string/widget_desc\" />",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "<!-- 3. res/layout/task_widget_loading.xml -->\n" +
                    "<!-- Shown while Glance loads -->\n" +
                    "<FrameLayout ...>\n" +
                    "    <TextView\n" +
                    "        android:text=\"Loading...\" />\n" +
                    "</FrameLayout>",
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
