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

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Memory
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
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
import com.example.android.apis.R

/**
 * Demonstrates Sensor Dynamic Discovery on Android.
 *
 * Realistic scenario: A "Device Sensors" app that discovers and monitors available sensors.
 *
 * Key APIs demonstrated:
 * - [SensorManager.getSensorList] for enumerating all sensors
 * - [SensorManager.registerListener] for real-time sensor data
 * - [SensorManager.DynamicSensorCallback] for hot-plugged sensor detection
 * - Sensor types: Motion, Position, Environment, Body
 */
class SensorDynamicDiscoveryDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            SensorDynamicDiscoveryDemoScreen(onBack = { finish() })
        }
    }
}

// ── Data Models ────────────────────────────────────────────────────────

data class SensorInfo(
    val name: String,
    val vendor: String,
    val version: Int,
    val type: Int,
    val typeName: String,
    val category: String,
    val range: Float,
    val resolution: Float,
    val power: Float,
    val minDelay: Int,
)

data class SensorReading(
    val values: FloatArray,
    val timestamp: Long,
) {
    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = System.identityHashCode(this)
}

// ── Sensor Helpers ─────────────────────────────────────────────────────

fun getSensorCategory(type: Int): String = when (type) {
    Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE, Sensor.TYPE_GYROSCOPE_UNCALIBRATED,
    Sensor.TYPE_LINEAR_ACCELERATION, Sensor.TYPE_ROTATION_VECTOR, Sensor.TYPE_GAME_ROTATION_VECTOR,
    Sensor.TYPE_GRAVITY, Sensor.TYPE_SIGNIFICANT_MOTION, Sensor.TYPE_STEP_DETECTOR,
    Sensor.TYPE_STEP_COUNTER, Sensor.TYPE_POSE_6DOF,
    -> "Motion"

    Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED,
    Sensor.TYPE_PROXIMITY, Sensor.TYPE_ORIENTATION,
    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR,
    -> "Position"

    Sensor.TYPE_AMBIENT_TEMPERATURE, Sensor.TYPE_RELATIVE_HUMIDITY,
    Sensor.TYPE_PRESSURE, Sensor.TYPE_LIGHT, Sensor.TYPE_TEMPERATURE,
    -> "Environment"

    Sensor.TYPE_HEART_RATE, Sensor.TYPE_HEART_BEAT,
    Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT,
    -> "Body"

    else -> "Other"
}

fun getSensorTypeName(type: Int): String = when (type) {
    Sensor.TYPE_ACCELEROMETER -> "Accelerometer"
    Sensor.TYPE_GYROSCOPE -> "Gyroscope"
    Sensor.TYPE_MAGNETIC_FIELD -> "Magnetic Field"
    Sensor.TYPE_LIGHT -> "Light"
    Sensor.TYPE_PRESSURE -> "Pressure"
    Sensor.TYPE_PROXIMITY -> "Proximity"
    Sensor.TYPE_GRAVITY -> "Gravity"
    Sensor.TYPE_LINEAR_ACCELERATION -> "Linear Acceleration"
    Sensor.TYPE_ROTATION_VECTOR -> "Rotation Vector"
    Sensor.TYPE_RELATIVE_HUMIDITY -> "Relative Humidity"
    Sensor.TYPE_AMBIENT_TEMPERATURE -> "Ambient Temperature"
    Sensor.TYPE_STEP_COUNTER -> "Step Counter"
    Sensor.TYPE_STEP_DETECTOR -> "Step Detector"
    Sensor.TYPE_GAME_ROTATION_VECTOR -> "Game Rotation Vector"
    Sensor.TYPE_GYROSCOPE_UNCALIBRATED -> "Gyroscope (Uncalibrated)"
    Sensor.TYPE_MAGNETIC_FIELD_UNCALIBRATED -> "Magnetic Field (Uncalibrated)"
    Sensor.TYPE_HEART_RATE -> "Heart Rate"
    Sensor.TYPE_SIGNIFICANT_MOTION -> "Significant Motion"
    Sensor.TYPE_POSE_6DOF -> "Pose 6DOF"
    Sensor.TYPE_HEART_BEAT -> "Heart Beat"
    Sensor.TYPE_LOW_LATENCY_OFFBODY_DETECT -> "Off-Body Detect"
    Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR -> "Geomagnetic Rotation Vector"
    else -> "Type #$type"
}

fun categoryColor(category: String): Color = when (category) {
    "Motion" -> Color(0xFF2196F3)
    "Position" -> Color(0xFF4CAF50)
    "Environment" -> Color(0xFFFF9800)
    "Body" -> Color(0xFFF44336)
    "Dynamic" -> Color(0xFF9C27B0)
    else -> Color(0xFF607D8B)
}

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SensorDynamicDiscoveryDemoScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_sensor_discovery_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(stringResource(R.string.app_sensor_tab_sensors)) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(stringResource(R.string.app_sensor_tab_live_data)) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(stringResource(R.string.app_sensor_tab_dynamic)) })
            }

            when (selectedTab) {
                0 -> SensorListTab()
                1 -> LiveDataTab()
                2 -> DynamicSensorTab()
            }
        }
    }
}

// ── Sensor List Tab ────────────────────────────────────────────────────

@Composable
fun SensorListTab() {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensors = remember {
        sensorManager.getSensorList(Sensor.TYPE_ALL).map { sensor ->
            SensorInfo(
                name = sensor.name,
                vendor = sensor.vendor,
                version = sensor.version,
                type = sensor.type,
                typeName = getSensorTypeName(sensor.type),
                category = getSensorCategory(sensor.type),
                range = sensor.maximumRange,
                resolution = sensor.resolution,
                power = sensor.power,
                minDelay = sensor.minDelay,
            )
        }
    }

    val categories = remember { sensors.groupBy { it.category }.toSortedMap() }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        item {
            Text(stringResource(R.string.app_sensor_available_sensors), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_sensor_sensors_found, sensors.size),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        categories.forEach { (category, categorySensors) ->
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Card(
                        shape = RoundedCornerShape(4.dp),
                        colors = CardDefaults.cardColors(containerColor = categoryColor(category).copy(alpha = 0.15f)),
                    ) {
                        Text(
                            category,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.titleSmall,
                            color = categoryColor(category),
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("(${categorySensors.size})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            items(categorySensors) { sensor ->
                SensorCard(sensor)
            }
        }
    }
}

@Composable
fun SensorCard(sensor: SensorInfo) {
    Card(
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Sensors,
                    contentDescription = null,
                    tint = categoryColor(sensor.category),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(sensor.typeName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(sensor.name, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SensorDetail(stringResource(R.string.app_sensor_vendor), sensor.vendor)
                SensorDetail(stringResource(R.string.app_sensor_version), "${sensor.version}")
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SensorDetail(stringResource(R.string.app_sensor_range), "%.2f".format(sensor.range))
                SensorDetail(stringResource(R.string.app_sensor_resolution), "%.6f".format(sensor.resolution))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                SensorDetail(stringResource(R.string.app_sensor_power), "%.1f mA".format(sensor.power))
                SensorDetail(stringResource(R.string.app_sensor_min_delay), "${sensor.minDelay} μs")
            }
        }
    }
}

@Composable
fun RowScope.SensorDetail(label: String, value: String) {
    Column(modifier = Modifier.weight(1f)) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodySmall)
    }
}

// ── Live Data Tab ──────────────────────────────────────────────────────

@Composable
fun LiveDataTab() {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val sensors = remember {
        sensorManager.getSensorList(Sensor.TYPE_ALL).filter {
            it.type in listOf(
                Sensor.TYPE_ACCELEROMETER, Sensor.TYPE_GYROSCOPE,
                Sensor.TYPE_MAGNETIC_FIELD, Sensor.TYPE_LIGHT,
                Sensor.TYPE_PRESSURE, Sensor.TYPE_PROXIMITY,
                Sensor.TYPE_STEP_COUNTER, Sensor.TYPE_GRAVITY,
            )
        }
    }

    var selectedSensorIndex by remember { mutableIntStateOf(0) }
    val sensorValues = remember { mutableStateListOf<Float>() }
    val sensorTimestamp = remember { mutableStateOf(0L) }
    var updateCount by remember { mutableIntStateOf(0) }

    val selectedSensor = sensors.getOrNull(selectedSensorIndex)

    DisposableEffect(selectedSensor) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                sensorValues.clear()
                sensorValues.addAll(event.values.toList())
                sensorTimestamp.value = event.timestamp
                updateCount++
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        selectedSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }

        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_sensor_realtime_data), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_sensor_realtime_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_sensor_select_sensor), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(modifier = Modifier.height(200.dp)) {
                        items(sensors.size) { index ->
                            val sensor = sensors[index]
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                shape = RoundedCornerShape(8.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (index == selectedSensorIndex) {
                                        MaterialTheme.colorScheme.primaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Filled.Memory,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (index == selectedSensorIndex) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        },
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        getSensorTypeName(sensor.type),
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = if (index == selectedSensorIndex) FontWeight.SemiBold else FontWeight.Normal,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        if (selectedSensor != null) {
            item {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Speed, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                getSensorTypeName(selectedSensor.type),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        if (sensorValues.isEmpty()) {
                            Text(stringResource(R.string.app_sensor_waiting_data), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
                        } else {
                            val axisLabels = listOf("X", "Y", "Z", "W", "5th", "6th")
                            sensorValues.forEachIndexed { index, value ->
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Text(
                                        axisLabels.getOrElse(index) { "${index + 1}th" },
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                    Text(
                                        "%.4f".format(value),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontFamily = FontFamily.Monospace,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                stringResource(R.string.app_sensor_updates, updateCount),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            )
                            Text(
                                stringResource(R.string.app_sensor_range_value, selectedSensor.maximumRange),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f),
                            )
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_sensor_types_reference), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_ACCELEROMETER", stringResource(R.string.app_sensor_type_accel_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_GYROSCOPE", stringResource(R.string.app_sensor_type_gyro_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_MAGNETIC_FIELD", stringResource(R.string.app_sensor_type_mag_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_LIGHT", stringResource(R.string.app_sensor_type_light_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_PRESSURE", stringResource(R.string.app_sensor_type_pressure_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_PROXIMITY", stringResource(R.string.app_sensor_type_proximity_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_STEP_COUNTER", stringResource(R.string.app_sensor_type_step_desc)) } // Demo: sensor constant
                    Row(modifier = Modifier.fillMaxWidth()) { SensorTypeRef("TYPE_GRAVITY", stringResource(R.string.app_sensor_type_gravity_desc)) } // Demo: sensor constant
                }
            }
        }
    }
}

@Composable
fun RowScope.SensorTypeRef(name: String, description: String) {
    Text(name, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
}

// ── Dynamic Sensor Tab ─────────────────────────────────────────────────

@Composable
fun DynamicSensorTab() {
    val context = LocalContext.current
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as SensorManager }
    val eventLog = remember { mutableStateListOf<String>() }

    DisposableEffect(Unit) {
        val callback = object : SensorManager.DynamicSensorCallback() {
            override fun onDynamicSensorConnected(sensor: Sensor) {
                eventLog.add(0, "[CONNECTED] ${sensor.name} (${getSensorTypeName(sensor.type)})")
            }
            override fun onDynamicSensorDisconnected(sensor: Sensor) {
                eventLog.add(0, "[DISCONNECTED] ${sensor.name} (${getSensorTypeName(sensor.type)})")
            }
        }
        sensorManager.registerDynamicSensorCallback(callback)

        onDispose {
            sensorManager.unregisterDynamicSensorCallback(callback)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_sensor_dynamic_discovery), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_sensor_dynamic_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_sensor_how_it_works), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.app_sensor_step1))
                    Text(stringResource(R.string.app_sensor_step2))
                    Text(stringResource(R.string.app_sensor_step3))
                    Text(stringResource(R.string.app_sensor_step4))
                    Text(stringResource(R.string.app_sensor_step5))
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_sensor_event_log), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Explore, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(stringResource(R.string.app_sensor_monitoring_changes), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    if (eventLog.isEmpty()) {
                        Text(
                            stringResource(R.string.app_sensor_no_events_desc),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        eventLog.take(20).forEach { event ->
                            val isConnected = event.startsWith("[CONNECTED]")
                            Row(modifier = Modifier.padding(vertical = 2.dp)) {
                                Card(
                                    shape = RoundedCornerShape(4.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isConnected) Color(0xFF4CAF50).copy(alpha = 0.15f)
                                        else Color(0xFFF44336).copy(alpha = 0.15f)
                                    ),
                                ) {
                                    Text(
                                        if (isConnected) stringResource(R.string.app_sensor_connected) else stringResource(R.string.app_sensor_disconnected),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isConnected) Color(0xFF4CAF50) else Color(0xFFF44336),
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(event.substringAfter("] "), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_code_reference), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    ) {
                        Text(
                            """val sensorManager = getSystemService(
    Context.SENSOR_SERVICE
) as SensorManager

// Register for dynamic sensor events
sensorManager.registerDynamicSensorCallback(
    object : SensorManager.DynamicSensorCallback() {
        override fun onDynamicSensorConnected(
            sensor: Sensor
        ) {
            // New sensor available!
            // sensorManager.registerListener(...)
        }

        override fun onDynamicSensorDisconnected(
            sensor: Sensor
        ) {
            // Sensor removed
        }
    }
)

// Get only dynamic sensors
val dynamicSensors =
    sensorManager.getDynamicSensorList(
        Sensor.TYPE_ALL
    )""",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = Color(0xFFD4D4D4),
                        )
                    }
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_sensor_common_dynamic), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    DynamicSensorRef(stringResource(R.string.app_sensor_usb_sensors), stringResource(R.string.app_sensor_usb_sensors_desc))
                    DynamicSensorRef(stringResource(R.string.app_sensor_wearable_sensors), stringResource(R.string.app_sensor_wearable_sensors_desc))
                    DynamicSensorRef(stringResource(R.string.app_sensor_ble_sensors), stringResource(R.string.app_sensor_ble_sensors_desc))
                    DynamicSensorRef(stringResource(R.string.app_sensor_dock_sensors), stringResource(R.string.app_sensor_dock_sensors_desc))
                }
            }
        }
    }
}

@Composable
fun DynamicSensorRef(name: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        ) {
            Text(
                name,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}
