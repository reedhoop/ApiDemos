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
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R
import java.util.UUID

/**
 * Demonstrates Room Database - the Jetpack persistence library.
 *
 * This demo uses an in-memory simulation (MutableStateFlow) to demonstrate
 * Room patterns without requiring kapt/ksp annotation processing setup.
 * All code patterns shown are production-ready Room code.
 *
 * Key APIs demonstrated:
 * - Entity, DAO, Database, Repository architecture
 * - CRUD operations (Create, Read, Update, Delete)
 * - Flow-based reactive data observation
 * - Priority-based filtering
 * - Migration concepts
 */
class RoomDatabaseDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            RoomDatabaseDemoScreen(onBack = { finish() })
        }
    }
}

// ── Simulated Room Components (In-Memory) ──────────────────────────────

/** Priority levels for tasks. */
enum class TaskPriority { LOW, MEDIUM, HIGH }

/** Simulated Room Entity - represents a task in the database. */
data class TaskEntity(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
)

/**
 * Simulated Repository - mirrors the Room Repository pattern.
 * In production, this would delegate to a DAO.
 */
class TaskRepository {
    private val _tasks = MutableStateFlow<List<TaskEntity>>(emptyList())
    val tasks: StateFlow<List<TaskEntity>> = _tasks.asStateFlow()

    private val _tasksByPriority = MutableStateFlow<Map<TaskPriority, List<TaskEntity>>>(emptyMap())

    fun insert(task: TaskEntity) {
        _tasks.value = _tasks.value + task
        updatePriorityMap()
    }

    fun update(task: TaskEntity) {
        _tasks.value = _tasks.value.map { if (it.id == task.id) task else it }
        updatePriorityMap()
    }

    fun delete(taskId: String) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
        updatePriorityMap()
    }

    fun getByPriority(priority: TaskPriority): List<TaskEntity> {
        return _tasks.value.filter { it.priority == priority }
    }

    private fun updatePriorityMap() {
        _tasksByPriority.value = TaskPriority.entries.associateWith { prio ->
            _tasks.value.filter { it.priority == prio }
        }
    }
}

// ── Composable UI ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RoomDatabaseDemoScreen(onBack: () -> Unit) {
    val repository = remember { TaskRepository() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val tasks by remember { repository.tasks }.collectAsState(initial = emptyList())
    var selectedPriority by remember { mutableStateOf<TaskPriority?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val filteredTasks = remember(tasks, selectedPriority) {
        selectedPriority?.let { prio -> tasks.filter { it.priority == prio } } ?: tasks
    }

    val stats = remember(tasks) {
        val total = tasks.size
        val completed = tasks.count { it.isCompleted }
        val byPriority = TaskPriority.entries.associateWith { prio ->
            tasks.count { it.priority == prio }
        }
        TaskStats(total, completed, byPriority)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_room_db_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.app_back_cd),
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.app_room_db_add_task))
                }
            },
            scrollBehavior = scrollBehavior,
        )
    },
    floatingActionButton = {
        if (!showAddDialog) {
            androidx.compose.material3.FloatingActionButton(
                onClick = { showAddDialog = true },
            ) {
                Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.app_room_db_add_task))
                }
            }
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
            item { RoomOverviewCard() }

            // Architecture Card
            item { RoomArchitectureCard() }

            // Statistics Card
            item {
                TaskStatsCard(stats = stats)
            }

            // Filter Chips
            item {
                Column {
                    Text(
                        text = stringResource(R.string.app_room_db_filter_by_priority),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = selectedPriority == null,
                            onClick = { selectedPriority = null },
                            label = { Text(stringResource(R.string.app_room_db_all_count, stats.total)) },
                        )
                        TaskPriority.entries.forEach { prio ->
                            FilterChip(
                                selected = selectedPriority == prio,
                                onClick = { selectedPriority = prio },
                                label = {
                                    Text("${prio.name} (${stats.byPriority[prio] ?: 0})") // Demo: priority enum name
                                },
                            )
                        }
                    }
                }
            }

            // Task List
            if (filteredTasks.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        ),
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Storage,
                                contentDescription = null,
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.outline,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = if (tasks.isEmpty()) stringResource(R.string.app_room_db_no_tasks) else stringResource(R.string.app_room_db_no_tasks_match),
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            FilledTonalButton(onClick = { showAddDialog = true }) {
                                Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(stringResource(R.string.app_room_db_add_task))
                            }
                        }
                    }
                }
            } else {
                items(filteredTasks, key = { it.id }) { task ->
                    TaskItemCard(
                        task = task,
                        onToggleComplete = {
                            repository.update(task.copy(isCompleted = !task.isCompleted))
                        },
                        onDelete = { repository.delete(task.id) },
                    )
                }
            }

            // Migration Explanation
            item { RoomMigrationCard() }

            // Code Reference
            item { RoomCodeReferenceCard() }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }

    // Add Task Dialog
    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { title, description, priority ->
                repository.insert(
                    TaskEntity(
                        title = title,
                        description = description,
                        priority = priority,
                    )
                )
                showAddDialog = false
            },
        )
    }
}

// ── Data Classes ───────────────────────────────────────────────────────

data class TaskStats(
    val total: Int,
    val completed: Int,
    val byPriority: Map<TaskPriority, Int>,
)

// ── Sub-Composables ────────────────────────────────────────────────────

@Composable
private fun RoomOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_room_db_persistence_library),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_room_db_persistence_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(stringResource(R.string.app_room_db_type_safe_sql))
                InfoBadge(stringResource(R.string.app_room_db_compile_time_checks))
                InfoBadge(stringResource(R.string.app_room_db_flow_support))
                InfoBadge(stringResource(R.string.app_room_db_migration))
            }
        }
    }
}

@Composable
private fun InfoBadge(label: String) {
    Badge(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun RoomArchitectureCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_room_db_architecture),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            // Architecture flow
            val layers = listOf(
                stringResource(R.string.app_room_db_layer_entity) to stringResource(R.string.app_room_db_layer_entity_desc),
                stringResource(R.string.app_room_db_layer_dao) to stringResource(R.string.app_room_db_layer_dao_desc),
                stringResource(R.string.app_room_db_layer_database) to stringResource(R.string.app_room_db_layer_database_desc),
                stringResource(R.string.app_room_db_layer_repository) to stringResource(R.string.app_room_db_layer_repository_desc),
                stringResource(R.string.app_room_db_layer_viewmodel) to stringResource(R.string.app_room_db_layer_viewmodel_desc),
                stringResource(R.string.app_room_db_layer_ui) to stringResource(R.string.app_room_db_layer_ui_desc),
            )
            layers.forEachIndexed { index, (name, desc) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (index < layers.size - 1) {
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .width(2.dp)
                            .height(8.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
        }
    }
}

@Composable
private fun TaskStatsCard(stats: TaskStats) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_room_db_task_statistics),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                StatItem(stringResource(R.string.app_room_db_stat_total), stats.total, MaterialTheme.colorScheme.primary)
                StatItem(stringResource(R.string.app_room_db_stat_done), stats.completed, MaterialTheme.colorScheme.tertiary)
                StatItem(stringResource(R.string.app_room_db_stat_pending), stats.total - stats.completed, MaterialTheme.colorScheme.error)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                PriorityStat(TaskPriority.LOW, stats.byPriority[TaskPriority.LOW] ?: 0)
                PriorityStat(TaskPriority.MEDIUM, stats.byPriority[TaskPriority.MEDIUM] ?: 0)
                PriorityStat(TaskPriority.HIGH, stats.byPriority[TaskPriority.HIGH] ?: 0)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = color,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PriorityStat(priority: TaskPriority, count: Int) {
    val color = when (priority) {
        TaskPriority.LOW -> Color(0xFF4CAF50)
        TaskPriority.MEDIUM -> Color(0xFFFF9800)
        TaskPriority.HIGH -> Color(0xFFF44336)
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, shape = MaterialTheme.shapes.extraSmall),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = "${priority.name}: $count", // Demo: priority enum name
            style = MaterialTheme.typography.labelMedium,
        )
    }
}

@Composable
private fun TaskItemCard(
    task: TaskEntity,
    onToggleComplete: () -> Unit,
    onDelete: () -> Unit,
) {
    val priorityColor = when (task.priority) {
        TaskPriority.LOW -> Color(0xFF4CAF50)
        TaskPriority.MEDIUM -> Color(0xFFFF9800)
        TaskPriority.HIGH -> Color(0xFFF44336)
    }
    val bgColor by animateColorAsState(
        targetValue = if (task.isCompleted) {
            MaterialTheme.colorScheme.surfaceContainerLow
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        },
        label = "task_bg",
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = bgColor),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Priority indicator
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(48.dp)
                    .background(priorityColor, shape = MaterialTheme.shapes.extraSmall),
            )
            Spacer(modifier = Modifier.width(12.dp))

            // Complete toggle
            IconButton(onClick = onToggleComplete, modifier = Modifier.size(32.dp)) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                    contentDescription = if (task.isCompleted) stringResource(R.string.app_room_db_completed) else stringResource(R.string.app_room_db_incomplete),
                    tint = if (task.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            // Task content
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None,
                    color = if (task.isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (task.description.isNotBlank()) {
                    Text(
                        text = task.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            // Priority badge
            Badge(
                containerColor = priorityColor.copy(alpha = 0.15f),
                contentColor = priorityColor,
            ) {
                Text(
                    text = task.priority.name, // Demo: priority enum name
                    modifier = Modifier.padding(horizontal = 6.dp),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            Spacer(modifier = Modifier.width(4.dp))

            // Delete button
            IconButton(onClick = onDelete, modifier = Modifier.size(28.dp)) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.app_room_db_delete),
                    tint = MaterialTheme.colorScheme.error.copy(alpha = 0.7f),
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddTaskDialog(
    onDismiss: () -> Unit,
    onAdd: (title: String, description: String, priority: TaskPriority) -> Unit,
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var priority by remember { mutableStateOf(TaskPriority.MEDIUM) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.app_room_db_add_new_task)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(stringResource(R.string.app_room_db_title_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(stringResource(R.string.app_room_db_description_label)) },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(
                    text = stringResource(R.string.app_room_db_priority),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TaskPriority.entries.forEach { prio ->
                        FilterChip(
                            selected = priority == prio,
                            onClick = { priority = prio },
                            label = { Text(prio.name) }, // Demo: priority enum name
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isNotBlank()) onAdd(title, description, priority) },
                enabled = title.isNotBlank(),
            ) {
                Text(stringResource(R.string.app_room_db_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(android.R.string.cancel))
            }
        },
    )
}

@Composable
private fun RoomMigrationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_room_db_migration_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_room_db_migration_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Add a column via migration\n" +
                    "val MIGRATION_1_2 = object : Migration(1, 2) {\n" +
                    "  override fun migrate(db: SupportSQLiteDatabase) {\n" +
                    "    db.execSQL(\n" +
                    "      \"ALTER TABLE tasks ADD COLUMN version INTEGER NOT NULL DEFAULT 1\"\n" +
                    "    )\n" +
                    "  }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Add migration to database builder\n" +
                    ".addMigrations(MIGRATION_1_2)\n" +
                    "// Or use fallback for destructive migration\n" +
                    ".fallbackToDestructiveMigration()",
            )
        }
    }
}

@Composable
private fun RoomCodeReferenceCard() {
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
                "// @Entity - defines a table\n" +
                    "@Entity(tableName = \"tasks\")\n" +
                    "data class Task(\n" +
                    "  @PrimaryKey val id: String = UUID.randomUUID().toString(),\n" +
                    "  @ColumnInfo(name = \"title\") val title: String,\n" +
                    "  @ColumnInfo(name = \"description\") val desc: String = \"\",\n" +
                    "  @ColumnInfo(name = \"priority\") val priority: String = \"MEDIUM\",\n" +
                    "  @ColumnInfo(name = \"is_completed\") val isCompleted: Boolean = false,\n" +
                    "  @ColumnInfo(name = \"created_at\") val createdAt: Long = System.currentTimeMillis()\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// @Dao - Data Access Object\n" +
                    "@Dao\n" +
                    "interface TaskDao {\n" +
                    "  @Insert(onConflict = OnConflictStrategy.REPLACE)\n" +
                    "  suspend fun insert(task: Task)\n" +
                    "\n" +
                    "  @Update\n" +
                    "  suspend fun update(task: Task)\n" +
                    "\n" +
                    "  @Delete\n" +
                    "  suspend fun delete(task: Task)\n" +
                    "\n" +
                    "  @Query(\"SELECT * FROM tasks ORDER BY created_at DESC\")\n" +
                    "  fun getAll(): Flow<List<Task>>\n" +
                    "\n" +
                    "  @Query(\"SELECT * FROM tasks WHERE priority = :prio\")\n" +
                    "  fun getByPriority(prio: String): Flow<List<Task>>\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// @Database - Room database holder\n" +
                    "@Database(\n" +
                    "  entities = [Task::class],\n" +
                    "  version = 1,\n" +
                    "  exportSchema = true\n" +
                    ")\n" +
                    "abstract class AppDatabase : RoomDatabase() {\n" +
                    "  abstract fun taskDao(): TaskDao\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Repository pattern\n" +
                    "class TaskRepository(private val dao: TaskDao) {\n" +
                    "  val allTasks: Flow<List<Task>> = dao.getAll()\n" +
                    "  suspend fun insert(task: Task) = dao.insert(task)\n" +
                    "  suspend fun update(task: Task) = dao.update(task)\n" +
                    "  suspend fun delete(task: Task) = dao.delete(task)\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Database singleton\n" +
                    "val Context.database: AppDatabase by lazy {\n" +
                    "  Room.databaseBuilder(\n" +
                    "    applicationContext,\n" +
                    "    AppDatabase::class.java, \"app_database\"\n" +
                    "  ).build()\n" +
                    "}",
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
