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
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.MedicalInformation
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.VerifiedUser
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Demonstrates the Health Connect FHIR Records feature in Android 16.
 *
 * FHIR (Fast Healthcare Interoperability Resources) format medical records
 * can be read/written by apps with user consent. Supported record types
 * include lab results, medications, allergies, conditions, and procedures.
 *
 * This is informational since FHIR API is in early access program.
 */
class HealthConnectFhirDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            HealthConnectFhirDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class for a FHIR record type. */
data class FhirRecordType(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val fhirResource: String,
    val description: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HealthConnectFhirDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val recordTypes = listOf(
        FhirRecordType(
            name = "Lab Results",
            icon = Icons.Filled.Biotech,
            color = Color(0xFF2E7D32),
            fhirResource = "Observation",
            description = "Blood tests, urine tests, imaging results, and other laboratory findings",
        ),
        FhirRecordType(
            name = "Medications",
            icon = Icons.Filled.Medication,
            color = Color(0xFF1565C0),
            fhirResource = "MedicationStatement",
            description = "Current and past medications, dosages, and prescribing information",
        ),
        FhirRecordType(
            name = "Allergies",
            icon = Icons.Filled.HealthAndSafety,
            color = Color(0xFFC62828),
            fhirResource = "AllergyIntolerance",
            description = "Allergies and intolerances with severity and reaction details",
        ),
        FhirRecordType(
            name = "Conditions",
            icon = Icons.Filled.MedicalInformation,
            color = Color(0xFF6A1B9A),
            fhirResource = "Condition",
            description = "Diagnoses, problems, and health conditions with clinical status",
        ),
        FhirRecordType(
            name = "Procedures",
            icon = Icons.Filled.Science,
            color = Color(0xFFE65100),
            fhirResource = "Procedure",
            description = "Medical procedures, surgeries, and interventions performed",
        ),
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Health Connect FHIR") },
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
            item { FhirOverviewCard() }

            // Consent Model Card
            item { FhirConsentModelCard() }

            // Data Flow Card
            item { FhirDataFlowCard() }

            // Record Types
            items(
                count = recordTypes.size,
                key = { index -> recordTypes[index].name }
            ) { index ->
                FhirRecordTypeCard(recordTypes[index])
            }

            // Comparison Card
            item { FhirComparisonCard() }

            // Code Reference Card
            item {
                FhirCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun FhirOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.MedicalInformation,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Health Connect FHIR Records (Android 16)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android 16 introduces FHIR (Fast Healthcare Interoperability " +
                    "Resources) medical records support in Health Connect. Apps can " +
                    "read and write medical records in the standardized FHIR format " +
                    "with explicit user consent.",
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
                    text = "Note: This is an informational demo. FHIR API is currently " +
                        "in early access program and requires specific enrollment.",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun FhirConsentModelCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = null,
                    tint = Color(0xFF4A148C),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Consent Model",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Users explicitly grant access to specific medical record types. " +
                    "This granular consent model ensures users have full control:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            ConsentStep("1", "App requests access to specific FHIR resource types")
            ConsentStep("2", "System shows detailed consent screen with data descriptions")
            ConsentStep("3", "User reviews and grants/denies each record type individually")
            ConsentStep("4", "App can only access the granted record types")
            ConsentStep("5", "User can revoke access at any time from Health Connect settings")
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
fun FhirDataFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Data Flow with Consent",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))

            FhirFlowStep("Health App", "Requests medical record access", Color(0xFF1565C0))
            FhirFlowArrow()
            FhirFlowStep("Health Connect", "Validates consent & permissions", Color(0xFF2E7D32))
            FhirFlowArrow()
            FhirFlowStep("FHIR Records", "Returns authorized data only", Color(0xFF6A1B9A))

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "All data access is logged and auditable. Apps must declare " +
                    "specific medical record permissions in their manifest and " +
                    "receive explicit user consent at runtime.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
        }
    }
}

@Composable
private fun FhirFlowStep(label: String, description: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = color,
            )
        }
    }
}

@Composable
private fun FhirFlowArrow() {
    Box(
        modifier = Modifier
            .padding(start = 20.dp, top = 2.dp, bottom = 2.dp)
            .size(width = 2.dp, height = 12.dp)
            .background(Color(0xFF1565C0)),
    )
}

@Composable
fun FhirRecordTypeCard(recordType: FhirRecordType) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = recordType.color.copy(alpha = 0.06f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = recordType.icon,
                    contentDescription = null,
                    tint = recordType.color,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = recordType.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = recordType.color,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = recordType.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = recordType.color.copy(alpha = 0.1f),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = "FHIR Resource: ${recordType.fhirResource}",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = recordType.color,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
        }
    }
}

@Composable
fun FhirComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF3E0),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Compare,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Fitness Data vs Medical Records",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFE65100),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // Fitness data
            ComparisonSection(
                title = "Fitness Data (API 34+)",
                color = Color(0xFF2E7D32),
                items = listOf(
                    "Steps, heart rate, exercise sessions",
                    "User-entered or device-collected",
                    "Health Connect fitness permissions",
                    "Read/write by fitness apps",
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Medical records
            ComparisonSection(
                title = "Medical Records (API 36+)",
                color = Color(0xFF6A1B9A),
                items = listOf(
                    "Lab results, medications, allergies",
                    "Clinician-authored medical data",
                    "FHIR-specific medical permissions",
                    "Read/write by health apps with consent",
                ),
            )
        }
    }
}

@Composable
private fun ComparisonSection(title: String, color: Color, items: List<String>) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.08f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Spacer(modifier = Modifier.height(4.dp))
            items.forEach { item ->
                Row(modifier = Modifier.padding(vertical = 1.dp)) {
                    Box(
                        modifier = Modifier
                            .padding(top = 5.dp, start = 4.dp)
                            .size(5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(color),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = item,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun FhirCodeReferenceCard() {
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
            CodeSnippetFhir(
                "// Request FHIR medical record permissions\n" +
                    "val requestPermissions =\n" +
                    "  PermissionController\n" +
                    "    .createRequestPermissionResultContract()\n" +
                    "\n" +
                    "launcher.launch(setOf(\n" +
                    "  HealthPermission\n" +
                    "    .getReadPermission(\n" +
                    "      FhirObservationRecord::class),\n" +
                    "  HealthPermission\n" +
                    "    .getReadPermission(\n" +
                    "      FhirMedicationRecord::class)\n" +
                    "))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetFhir(
                "// Read FHIR medical records\n" +
                    "val response = healthConnectClient\n" +
                    "  .readRecords(\n" +
                    "    ReadRecordsRequest(\n" +
                    "      recordType =\n" +
                    "        FhirObservationRecord::class,\n" +
                    "      timeRangeFilter =\n" +
                    "        TimeRangeFilter.between(\n" +
                    "          start, end)\n" +
                    "    )\n" +
                    "  )\n" +
                    "// Each record contains FHIR JSON data\n" +
                    "response.records.forEach { record ->\n" +
                    "  val fhirJson = record.fhirData\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetFhir(
                "// Write a FHIR medical record\n" +
                    "val record = FhirObservationRecord(\n" +
                    "  fhirData = fhirJsonString,\n" +
                    "  metadata = MedicalRecordMetadata(\n" +
                    "    dataSource = dataSource\n" +
                    "  )\n" +
                    ")\n" +
                    "healthConnectClient\n" +
                    "  .insertRecords(listOf(record))",
            )
        }
    }
}

@Composable
private fun CodeSnippetFhir(code: String) {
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
