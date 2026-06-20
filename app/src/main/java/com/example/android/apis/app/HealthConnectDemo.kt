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
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.WaterDrop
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

/**
 * Demonstrates the Android 14+ Health Connect platform.
 *
 * This is an informational demo since Health Connect SDK requires a separate
 * dependency. It shows the available data types, permission model, and API patterns.
 *
 * Key concepts demonstrated:
 * - Health Connect data types and categories
 * - Permission model for health data
 * - Checking Health Connect availability
 * - Requesting permissions
 * - User consent flow
 */
class HealthConnectDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            HealthConnectDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data type entry for Health Connect. */
data class HealthDataType(
    val name: String,
    val description: String,
    val readPermission: String,
    val writePermission: String,
)

/** Category for Health Connect data types. */
data class HealthCategory(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val bgColor: Color,
    val dataTypes: List<HealthDataType>,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthConnectDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current

    val categories = remember {
        listOf(
            HealthCategory(
                name = context.getString(R.string.app_health_category_activity),
                icon = Icons.Filled.FitnessCenter,
                color = Color(0xFF2E7D32),
                bgColor = Color(0xFFE8F5E9),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_steps),
                        context.getString(R.string.app_health_type_steps_desc),
                        "android.permission.health.READ_STEPS",
                        "android.permission.health.WRITE_STEPS",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_exercise),
                        context.getString(R.string.app_health_type_exercise_desc),
                        "android.permission.health.READ_EXERCISE",
                        "android.permission.health.WRITE_EXERCISE",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_calories),
                        context.getString(R.string.app_health_type_calories_desc),
                        "android.permission.health.READ_ACTIVE_CALORIES_BURNED",
                        "android.permission.health.WRITE_ACTIVE_CALORIES_BURNED",
                    ),
                ),
            ),
            HealthCategory(
                name = context.getString(R.string.app_health_category_body),
                icon = Icons.Filled.Speed,
                color = Color(0xFF1565C0),
                bgColor = Color(0xFFE3F2FD),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_weight),
                        context.getString(R.string.app_health_type_weight_desc),
                        "android.permission.health.READ_WEIGHT",
                        "android.permission.health.WRITE_WEIGHT",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_height),
                        context.getString(R.string.app_health_type_height_desc),
                        "android.permission.health.READ_HEIGHT",
                        "android.permission.health.WRITE_HEIGHT",
                    ),
                ),
            ),
            HealthCategory(
                name = context.getString(R.string.app_health_category_vitals),
                icon = Icons.Filled.Favorite,
                color = Color(0xFFC62828),
                bgColor = Color(0xFFFFEBEE),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_heart_rate),
                        context.getString(R.string.app_health_type_heart_rate_desc),
                        "android.permission.health.READ_HEART_RATE",
                        "android.permission.health.WRITE_HEART_RATE",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_blood_glucose),
                        context.getString(R.string.app_health_type_blood_glucose_desc),
                        "android.permission.health.READ_BLOOD_GLUCOSE",
                        "android.permission.health.WRITE_BLOOD_GLUCOSE",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_blood_pressure),
                        context.getString(R.string.app_health_type_blood_pressure_desc),
                        "android.permission.health.READ_BLOOD_PRESSURE",
                        "android.permission.health.WRITE_BLOOD_PRESSURE",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_oxygen_saturation),
                        context.getString(R.string.app_health_type_oxygen_saturation_desc),
                        "android.permission.health.READ_OXYGEN_SATURATION",
                        "android.permission.health.WRITE_OXYGEN_SATURATION",
                    ),
                ),
            ),
            HealthCategory(
                name = context.getString(R.string.app_health_category_sleep),
                icon = Icons.Filled.Nightlight,
                color = Color(0xFF4A148C),
                bgColor = Color(0xFFF3E5F5),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_sleep),
                        context.getString(R.string.app_health_type_sleep_desc),
                        "android.permission.health.READ_SLEEP",
                        "android.permission.health.WRITE_SLEEP",
                    ),
                ),
            ),
            HealthCategory(
                name = context.getString(R.string.app_health_category_nutrition),
                icon = Icons.Filled.Restaurant,
                color = Color(0xFFE65100),
                bgColor = Color(0xFFFFF3E0),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_nutrition),
                        context.getString(R.string.app_health_type_nutrition_desc),
                        "android.permission.health.READ_NUTRITION",
                        "android.permission.health.WRITE_NUTRITION",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_hydration),
                        context.getString(R.string.app_health_type_hydration_desc),
                        "android.permission.health.READ_HYDRATION",
                        "android.permission.health.WRITE_HYDRATION",
                    ),
                ),
            ),
            HealthCategory(
                name = context.getString(R.string.app_health_category_cycle),
                icon = Icons.Filled.WaterDrop,
                color = Color(0xFFAD1457),
                bgColor = Color(0xFFFCE4EC),
                dataTypes = listOf(
                    HealthDataType(
                        context.getString(R.string.app_health_type_menstruation),
                        context.getString(R.string.app_health_type_menstruation_desc),
                        "android.permission.health.READ_MENSTRUATION",
                        "android.permission.health.WRITE_MENSTRUATION",
                    ),
                    HealthDataType(
                        context.getString(R.string.app_health_type_cervical_mucus),
                        context.getString(R.string.app_health_type_cervical_mucus_desc),
                        "android.permission.health.READ_CERVICAL_MUCUS",
                        "android.permission.health.WRITE_CERVICAL_MUCUS",
                    ),
                ),
            ),
        )
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_health_connect_title)) },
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
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item {
                OverviewCardHealth()
            }

            // Availability Card
            item {
                AvailabilityCardHealth()
            }

            // Permission Model Card
            item {
                PermissionModelCard()
            }

            // Data Type Categories
            items(
                count = categories.size,
                key = { index -> categories[index].name }
            ) { index ->
                CategoryCard(categories[index])
            }

            // Consent Flow Card
            item {
                ConsentFlowCard()
            }

            // Code Reference Card
            item {
                CodeReferenceCardHealth()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardHealth() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Favorite,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_health_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_health_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF8E1),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(R.string.app_health_overview_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun AvailabilityCardHealth() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_health_availability_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_health_availability_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Check Health Connect availability\n" +
                        "val availability =\n" +
                        "  HealthConnectClient\n" +
                        "    .getSdkStatus(context)\n" +
                        "\n" +
                        "when (availability) {\n" +
                        "  SDK_AVAILABLE -> // Ready to use\n" +
                        "  SDK_UNAVAILABLE -> // Not installed\n" +
                        "  SDK_UNAVAILABLE_PROVIDER_UPDATE_REQUIRED\n" +
                        "    -> // Needs update\n" +
                        "}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.app_health_availability_below_api34),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF2E7D32),
            )
        }
    }
}

@Composable
fun PermissionModelCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_health_permission_model_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_health_permission_model_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(6.dp))
            PermissionPoint(stringResource(R.string.app_health_perm_point1))
            PermissionPoint(stringResource(R.string.app_health_perm_point2))
            PermissionPoint(stringResource(R.string.app_health_perm_point3))
            PermissionPoint(stringResource(R.string.app_health_perm_point4))
            PermissionPoint(stringResource(R.string.app_health_perm_point5))
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// AndroidManifest.xml\n" +
                        "<uses-permission android:name=\n" +
                        "  \"android.permission.health.READ_STEPS\"/>\n" +
                        "<uses-permission android:name=\n" +
                        "  \"android.permission.health.WRITE_STEPS\"/>\n" +
                        "<uses-permission android:name=\n" +
                        "  \"android.permission.health.READ_HEART_RATE\"/>",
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
private fun PermissionPoint(text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF1565C0)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF1565C0),
        )
    }
}

@Composable
fun CategoryCard(category: HealthCategory) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = category.bgColor,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = category.icon,
                    contentDescription = null,
                    tint = category.color,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = category.color,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            category.dataTypes.forEach { dataType ->
                DataTypeEntry(dataType, category.color)
                if (dataType != category.dataTypes.last()) {
                    Spacer(modifier = Modifier.height(6.dp))
                }
            }
        }
    }
}

@Composable
private fun DataTypeEntry(dataType: HealthDataType, categoryColor: Color) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = dataType.name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = categoryColor,
            )
            Text(
                text = dataType.description,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stringResource(R.string.app_health_read_label, dataType.readPermission.substringAfterLast(".")),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF2E7D32),
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
            )
            Text(
                text = stringResource(R.string.app_health_write_label, dataType.writePermission.substringAfterLast(".")),
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF1565C0),
                fontSize = MaterialTheme.typography.labelSmall.fontSize,
            )
        }
    }
}

@Composable
fun ConsentFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_health_consent_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_health_consent_desc),
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            ConsentStep("1", stringResource(R.string.app_health_consent_step1))
            ConsentStep("2", stringResource(R.string.app_health_consent_step2))
            ConsentStep("3", stringResource(R.string.app_health_consent_step3))
            ConsentStep("4", stringResource(R.string.app_health_consent_step4))
            ConsentStep("5", stringResource(R.string.app_health_consent_step5))
        }
    }
}

@Composable
private fun ConsentStep(number: String, text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF7B1FA2)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = number,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF7B1FA2),
        )
    }
}

@Composable
fun CodeReferenceCardHealth() {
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
            CodeSnippetHealth(
                "// Get Health Connect client\n" +
                    "val healthConnectClient =\n" +
                    "  HealthConnectClient\n" +
                    "    .getOrCreate(context)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetHealth(
                "// Request permissions\n" +
                    "val requestPermissions =\n" +
                    "  PermissionController\n" +
                    "    .createRequestPermissionResultContract()\n" +
                    "\n" +
                    "val launcher =\n" +
                    "  registerForActivityResult(\n" +
                    "    requestPermissions) { granted ->\n" +
                    "      // Handle granted permissions\n" +
                    "  }\n" +
                    "\n" +
                    "launcher.launch(setOf(\n" +
                    "  HealthPermission\n" +
                    "    .getReadPermission(StepsRecord::class),\n" +
                    "  HealthPermission\n" +
                    "    .getWritePermission(StepsRecord::class)\n" +
                    "))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetHealth(
                "// Read steps data\n" +
                    "val response = healthConnectClient\n" +
                    "  .readRecords(\n" +
                    "    ReadRecordsRequest(\n" +
                    "      recordType = StepsRecord::class,\n" +
                    "      timeRangeFilter =\n" +
                    "        TimeRangeFilter.between(\n" +
                    "          start, end)\n" +
                    "    )\n" +
                    "  )\n" +
                    "val steps = response.records",
            )
        }
    }
}

@Composable
private fun CodeSnippetHealth(code: String) {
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
