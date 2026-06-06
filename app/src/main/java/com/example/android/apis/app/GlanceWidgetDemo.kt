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
                title = { Text("Glance Widget") },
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
                    text = "What is Glance?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Glance is a Jetpack library that lets you build Android app widgets " +
                    "using a Kotlin DSL similar to Jetpack Compose. It provides a " +
                    "declarative API that translates your composable-like code into " +
                    "RemoteViews at runtime.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u2022 Write widgets with Compose-like syntax\n" +
                    "\u2022 Automatic translation to RemoteViews\n" +
                    "\u2022 Material 3 theming support via glance-material3\n" +
                    "\u2022 First-class action and state management",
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
                text = "Glance vs RemoteViews",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ComparisonRow("API Style", "Imperative XML", "Declarative Kotlin DSL")
            ComparisonRow("Type Safety", "No (string references)", "Yes (typed composables)")
            ComparisonRow("State Mgmt", "Manual (PendingIntent)", "Built-in (StateDefinition)")
            ComparisonRow("Preview", "No easy preview", "Android Studio preview")
            ComparisonRow("Compose Reuse", "Not possible", "Similar mental model")
            ComparisonRow("Material 3", "Manual styling", "glance-material3 support")
            ComparisonRow("Min SDK", "API 1", "API 21+")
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
        "Text" to "Display text content",
        "Button" to "Clickable button with action",
        "Image" to "Display images from resources",
        "LazyColumn" to "Scrollable vertical list",
        "CheckBox" to "Toggle with checked state",
        "Switch" to "Toggle switch control",
        "Spacer" to "Add space between elements",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Key Glance Composables",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Glance provides a focused set of composables that map " +
                    "directly to RemoteViews capabilities:",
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
                text = "GlanceAppService Lifecycle",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "GlanceAppService is the entry point for Glance widgets. " +
                    "The system calls provideGlance() when the widget needs to update.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Lifecycle flow
            val steps = listOf(
                "1. System triggers update",
                "2. provideGlance() called",
                "3. Read state (StateDefinition)",
                "4. Build GlanceComposable tree",
                "5. Translate to RemoteViews",
                "6. System renders widget",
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
                    text = "Widget Preview: Task Counter",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "This is a Compose-rendered preview of what a Glance " +
                    "Task Counter widget would look like on the home screen.",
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
                                text = "Task Counter",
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
                text = "Action Handling",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Glance actions let widgets respond to user interactions. " +
                    "They replace PendingIntent-based approaches with type-safe callbacks.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            val actionTypes = listOf(
                "actionStartActivity" to "Launch an Activity from the widget",
                "actionStartService" to "Start a foreground/background service",
                "actionRunCallback" to "Execute an ActionCallback directly",
                "actionToggle" to "Toggle a boolean state parameter",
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
                text = "State Management",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Glance provides built-in state management. " +
                    "PreferencesGlanceStateDefinition stores key-value pairs that " +
                    "survive widget updates and app restarts.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // State flow diagram
            val flowSteps = listOf(
                "ActionCallback modifies state",
                "State stored via PreferencesGlanceStateDefinition",
                "updateAll() triggers widget refresh",
                "provideGlance() reads currentState()",
                "Widget recomposes with new state",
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
                text = "Manifest & XML Registration",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Glance widgets require three registrations:",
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
