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

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.AlarmOff
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.unit.dp
import com.example.android.apis.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Demonstrates the Android 12+ (API 31) SCHEDULE_EXACT_ALARM permission requirement.
 *
 * Key APIs demonstrated:
 * - [AlarmManager.canScheduleExactAlarms] for checking permission status (API 31+)
 * - [Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM] for requesting permission
 * - [AlarmManager.setExact] for scheduling exact alarms
 * - [AlarmManager.set] for scheduling inexact alarms
 * - [Settings.ACTION_APPLICATION_DETAILS_SETTINGS] as fallback for permission
 */
class ExactAlarmPermissionDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ExactAlarmPermissionDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Composable for the Exact Alarm Permission demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExactAlarmPermissionDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    var canScheduleExactAlarms by remember { mutableStateOf(checkExactAlarmPermission(alarmManager)) }
    var exactAlarmTime by remember { mutableLongStateOf(0L) }
    var inexactAlarmTime by remember { mutableLongStateOf(0L) }

    // Refresh permission state on resume
    LaunchedEffect(Unit) {
        canScheduleExactAlarms = checkExactAlarmPermission(alarmManager)
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_exact_alarm_title)) },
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
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Permission Status Card
            item {
                Spacer(modifier = Modifier.height(4.dp))
                ExactAlarmPermissionStatusCard(canSchedule = canScheduleExactAlarms)
            }

            // Permission Evolution Card
            item {
                PermissionEvolutionCard()
            }

            // Check & Request Permission Card
            item {
                CheckRequestPermissionCard(
                    canSchedule = canScheduleExactAlarms,
                    onCheckPermission = {
                        canScheduleExactAlarms = checkExactAlarmPermission(alarmManager)
                        val msg = if (canScheduleExactAlarms) {
                            context.getString(R.string.app_exact_alarm_can_schedule)
                        } else {
                            context.getString(R.string.app_exact_alarm_cannot_schedule)
                        }
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    },
                    onRequestPermission = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            try {
                                val intent = Intent(
                                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                                ).apply {
                                    data = android.net.Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                // Fallback to app details settings
                                val intent = Intent(
                                    Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                ).apply {
                                    data = android.net.Uri.parse("package:${context.packageName}")
                                }
                                context.startActivity(intent)
                            }
                        }
                    },
                )
            }

            // Schedule Alarms Cards (side by side)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    // Exact Alarm Card
                    ScheduleAlarmCard(
                        title = stringResource(R.string.app_exact_alarm_card_title),
                        icon = Icons.Filled.Alarm,
                        description = stringResource(R.string.app_exact_alarm_card_desc),
                        enabled = canScheduleExactAlarms || Build.VERSION.SDK_INT < Build.VERSION_CODES.S,
                        buttonLabel = stringResource(R.string.app_exact_alarm_schedule_button),
                        color = MaterialTheme.colorScheme.primary,
                        onSchedule = {
                            val triggerTime = System.currentTimeMillis() + 10_000
                            exactAlarmTime = triggerTime
                            scheduleExactAlarm(context, triggerTime)
                            Toast.makeText(
                                context,
                                context.getString(R.string.app_exact_alarm_scheduled_toast, formatTime(triggerTime)),
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        modifier = Modifier.weight(1f),
                    )

                    // Inexact Alarm Card
                    ScheduleAlarmCard(
                        title = stringResource(R.string.app_exact_alarm_inexact_card_title),
                        icon = Icons.Filled.Timer,
                        description = stringResource(R.string.app_exact_alarm_inexact_card_desc),
                        enabled = true,
                        buttonLabel = stringResource(R.string.app_exact_alarm_inexact_schedule_button),
                        color = Color(0xFF78909C),
                        onSchedule = {
                            val triggerTime = System.currentTimeMillis() + 10_000
                            inexactAlarmTime = triggerTime
                            scheduleInexactAlarm(context, triggerTime)
                            Toast.makeText(
                                context,
                                context.getString(R.string.app_exact_alarm_inexact_scheduled_toast, formatTime(triggerTime)),
                                Toast.LENGTH_SHORT,
                            ).show()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Alarm Timeline Card
            item {
                AlarmTimelineCard(
                    exactAlarmTime = exactAlarmTime,
                    inexactAlarmTime = inexactAlarmTime,
                )
            }

            // Best Practices Card
            item {
                BestPracticesCard()
            }

            // Code Reference Card
            item {
                ExactAlarmCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

/** Checks whether the app can schedule exact alarms. */
private fun checkExactAlarmPermission(alarmManager: AlarmManager): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
    } else {
        true
    }
}

/** Schedules an exact alarm using AlarmManager.setExact(). */
private fun scheduleExactAlarm(context: Context, triggerTime: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ExactAlarmReceiver::class.java).apply {
        action = ExactAlarmReceiver.ACTION_EXACT_ALARM
        putExtra(ExactAlarmReceiver.EXTRA_ALARM_TYPE, "exact")
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        ExactAlarmReceiver.REQUEST_CODE_EXACT,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent,
        )
    } else {
        alarmManager.setExact(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent,
        )
    }
}

/** Schedules an inexact alarm using AlarmManager.set(). */
private fun scheduleInexactAlarm(context: Context, triggerTime: Long) {
    val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    val intent = Intent(context, ExactAlarmReceiver::class.java).apply {
        action = ExactAlarmReceiver.ACTION_INEXACT_ALARM
        putExtra(ExactAlarmReceiver.EXTRA_ALARM_TYPE, "inexact")
    }
    val pendingIntent = PendingIntent.getBroadcast(
        context,
        ExactAlarmReceiver.REQUEST_CODE_INEXACT,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent,
        )
    } else {
        alarmManager.set(
            AlarmManager.RTC_WAKEUP,
            triggerTime,
            pendingIntent,
        )
    }
}

/** Formats a timestamp to a readable time string. */
private fun formatTime(timeMillis: Long): String {
    val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return sdf.format(Date(timeMillis))
}

/** Card showing the current exact alarm permission status. */
@Composable
fun ExactAlarmPermissionStatusCard(canSchedule: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (canSchedule) {
                Color(0xFFE8F5E9)
            } else {
                Color(0xFFFFEBEE)
            },
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            AnimatedVisibility(
                visible = true,
                enter = scaleIn(animationSpec = spring(stiffness = Spring.StiffnessMedium)),
            ) {
                Icon(
                    imageVector = if (canSchedule) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = if (canSchedule) Color(0xFF2E7D32) else Color(0xFFC62828),
                    modifier = Modifier.size(40.dp),
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = if (canSchedule) stringResource(R.string.app_exact_alarm_allowed) else stringResource(R.string.app_exact_alarm_denied),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (canSchedule) Color(0xFF2E7D32) else Color(0xFFC62828),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) {
                        stringResource(R.string.app_exact_alarm_pre31_desc)
                    } else if (canSchedule) {
                        stringResource(R.string.app_exact_alarm_granted_desc)
                    } else {
                        stringResource(R.string.app_exact_alarm_denied_desc)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Card showing the permission evolution across API levels. */
@Composable
fun PermissionEvolutionCard() {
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
                    text = stringResource(R.string.app_exact_alarm_evolution_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            ApiLevelRow(
                apiLevel = "API < 31",
                description = stringResource(R.string.app_exact_alarm_pre31_info),
                color = Color(0xFF4CAF50),
            )
            ApiLevelRow(
                apiLevel = "API 31-33",
                description = stringResource(R.string.app_exact_alarm_31_33_info),
                color = Color(0xFFFF9800),
            )
            ApiLevelRow(
                apiLevel = "API 34+",
                description = stringResource(R.string.app_exact_alarm_34_plus_info),
                color = Color(0xFFF44336),
                isLast = true,
            )
        }
    }
}

@Composable
private fun ApiLevelRow(apiLevel: String, description: String, color: Color, isLast: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(40.dp),
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                modifier = Modifier.size(10.dp),
            ) {}
            if (!isLast) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .width(2.dp)
                        .height(28.dp),
                ) {}
            }
        }
        Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 8.dp)) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
            ) {
                Text(
                    text = apiLevel,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/** Card with check and request permission buttons. */
@Composable
fun CheckRequestPermissionCard(
    canSchedule: Boolean,
    onCheckPermission: () -> Unit,
    onRequestPermission: () -> Unit,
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
                    text = stringResource(R.string.app_exact_alarm_check_request_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_exact_alarm_check_request_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onCheckPermission,
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.app_exact_alarm_check), maxLines = 1)
                }
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Button(
                        onClick = onRequestPermission,
                        enabled = !canSchedule,
                        modifier = Modifier.weight(1f),
                        colors = if (canSchedule) {
                            ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF4CAF50),
                            )
                        } else {
                            ButtonDefaults.buttonColors()
                        },
                    ) {
                        Icon(
                            imageVector = if (canSchedule) Icons.Filled.CheckCircle
                            else Icons.Filled.Alarm,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (canSchedule) stringResource(R.string.app_exact_alarm_granted_btn) else stringResource(R.string.app_exact_alarm_request),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}

/** Card for scheduling an alarm (exact or inexact). */
@Composable
fun ScheduleAlarmCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    enabled: Boolean,
    buttonLabel: String,
    color: Color,
    onSchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = color,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onSchedule,
                enabled = enabled,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = color),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(buttonLabel, style = MaterialTheme.typography.labelSmall)
            }
            if (!enabled) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.app_exact_alarm_permission_required),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFC62828),
                )
            }
        }
    }
}

/** Card showing the alarm timeline visualization. */
@Composable
fun AlarmTimelineCard(
    exactAlarmTime: Long,
    inexactAlarmTime: Long,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_exact_alarm_timeline_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_exact_alarm_timeline_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Now indicator
            val now = System.currentTimeMillis()
            TimelineAlarmEntry(
                label = stringResource(R.string.app_exact_alarm_now),
                time = formatTime(now),
                color = MaterialTheme.colorScheme.onSurface,
                icon = Icons.Filled.Schedule,
            )

            // Exact alarm
            if (exactAlarmTime > 0) {
                TimelineAlarmEntry(
                    label = stringResource(R.string.app_exact_alarm_card_title),
                    time = formatTime(exactAlarmTime),
                    color = MaterialTheme.colorScheme.primary,
                    icon = Icons.Filled.Alarm,
                    detail = stringResource(R.string.app_exact_alarm_fires_exact),
                )
            }

            // Inexact alarm
            if (inexactAlarmTime > 0) {
                TimelineAlarmEntry(
                    label = stringResource(R.string.app_exact_alarm_inexact_card_title),
                    time = "~${formatTime(inexactAlarmTime)}",
                    color = Color(0xFF78909C),
                    icon = Icons.Filled.Timer,
                    detail = stringResource(R.string.app_exact_alarm_fires_inexact),
                )
            }

            if (exactAlarmTime == 0L && inexactAlarmTime == 0L) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.AlarmOff,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                    text = stringResource(R.string.app_exact_alarm_no_alarms),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun TimelineAlarmEntry(
    label: String,
    time: String,
    color: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    detail: String? = null,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(20.dp),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            if (detail != null) {
                Text(
                    text = detail,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        ) {
            Text(
                text = time,
                style = MaterialTheme.typography.labelMedium,
                fontFamily = FontFamily.Monospace,
                color = color,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

/** Card showing best practices for using exact alarms. */
@Composable
fun BestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_best_practices),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            BestPracticeItem(
                title = stringResource(R.string.app_exact_alarm_bp_prefer_workmanager),
                description = stringResource(R.string.app_exact_alarm_bp_prefer_workmanager_desc),
            )
            BestPracticeItem(
                title = stringResource(R.string.app_exact_alarm_bp_time_sensitive),
                description = stringResource(R.string.app_exact_alarm_bp_time_sensitive_desc),
            )
            BestPracticeItem(
                title = stringResource(R.string.app_exact_alarm_bp_fallback),
                description = stringResource(R.string.app_exact_alarm_bp_fallback_desc),
            )
            BestPracticeItem(
                title = stringResource(R.string.app_exact_alarm_bp_use_exact),
                description = stringResource(R.string.app_exact_alarm_bp_use_exact_desc),
                isLast = true,
            )
        }
    }
}

@Composable
private fun BestPracticeItem(title: String, description: String, isLast: Boolean = false) {
    Column(modifier = Modifier.padding(bottom = if (isLast) 0.dp else 10.dp)) {
        Row {
            Text(
                text = "\u2022",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/** Card showing key API code snippets for exact alarms. */
@Composable
fun ExactAlarmCodeReferenceCard() {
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
                "// Check if exact alarms are allowed (API 31+)\n" +
                    "val alarmManager = getSystemService(Context.ALARM_SERVICE)\n" +
                    "    as AlarmManager\n" +
                    "if (alarmManager.canScheduleExactAlarms()) {\n" +
                    "    // Schedule exact alarm\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Schedule exact alarm\n" +
                    "alarmManager.setExactAndAllowWhileIdle(\n" +
                    "    AlarmManager.RTC_WAKEUP,\n" +
                    "    triggerTimeMillis,\n" +
                    "    pendingIntent\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Request exact alarm permission\n" +
                    "Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)\n" +
                    "    .setData(Uri.parse(\"package:\$packageName\"))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Manifest permissions\n" +
                    "<uses-permission android:name=\n" +
                    "    \"android.permission.SCHEDULE_EXACT_ALARM\"/>\n" +
                    "<uses-permission android:name=\n" +
                    "    \"android.permission.USE_EXACT_ALARM\"/>",
            )
        }
    }
}

/** Code snippet composable with dark background. */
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
