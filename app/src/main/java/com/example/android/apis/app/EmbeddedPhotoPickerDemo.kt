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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ViewInAr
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
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R

/**
 * Demonstrates the Android 16 Embedded Photo Picker.
 *
 * Unlike the full-screen Photo Picker, the embedded version can be placed
 * directly in the app's view hierarchy using android.widget.photopicker
 * package (API 36+).
 *
 * This is primarily informational since the embedded API requires API 36+ device.
 */
class EmbeddedPhotoPickerDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            EmbeddedPhotoPickerDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmbeddedPhotoPickerDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_embedded_picker_title)) },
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
            item { EmbeddedPickerOverviewCard() }

            // Comparison Card
            item { PickerComparisonCard() }

            // API Classes Card
            item { ApiClassesCard() }

            // Benefits Card
            item { EmbeddedPickerBenefitsCard() }

            // Code Reference Card
            item {
                EmbeddedPickerCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun EmbeddedPickerOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AddPhotoAlternate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_embedded_picker_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_embedded_picker_overview_desc),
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
                    text = stringResource(R.string.app_embedded_picker_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun PickerComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Compare,
                    contentDescription = null,
                    tint = Color(0xFF0D47A1),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_embedded_picker_comparison_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0D47A1),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Full-screen picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFBBDEFB),
                    ),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(R.string.app_embedded_picker_full_screen),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0D47A1),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            ComparisonItem(stringResource(R.string.app_embedded_picker_fs_opens_separate))
            ComparisonItem(stringResource(R.string.app_embedded_picker_fs_system_ui))
            ComparisonItem(stringResource(R.string.app_embedded_picker_fs_leaves_context))
            ComparisonItem("Uses ActivityResultContracts.PickVisualMedia") // Demo: API identifier

            Spacer(modifier = Modifier.height(10.dp))

            // Embedded picker
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = Color(0xFFC8E6C9),
                    ),
                    shape = MaterialTheme.shapes.small,
                ) {
                    Text(
                        text = stringResource(R.string.app_embedded_picker_embedded),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            ComparisonItem(stringResource(R.string.app_embedded_picker_em_in_hierarchy))
            ComparisonItem(stringResource(R.string.app_embedded_picker_em_customizable))
            ComparisonItem(stringResource(R.string.app_embedded_picker_em_no_switching))
            ComparisonItem("Uses PhotoPickerView and PhotoPickerSession") // Demo: API identifier
        }
    }
}

@Composable
private fun ComparisonItem(text: String) {
    Row(modifier = Modifier.padding(start = 8.dp, top = 2.dp, bottom = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(5.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF1565C0)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun ApiClassesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ViewInAr,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_embedded_picker_api_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF2E7D32),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))

            // PhotoPickerView
            ApiClassEntry(
                name = "PhotoPickerView", // Demo: API class name
                pkg = "android.widget.photopicker", // Demo: package identifier
                description = stringResource(R.string.app_embedded_picker_ppv_desc),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // PhotoPickerSession
            ApiClassEntry(
                name = "PhotoPickerSession", // Demo: API class name
                pkg = "android.widget.photopicker", // Demo: package identifier
                description = stringResource(R.string.app_embedded_picker_pps_desc),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Layout integration
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "<!-- Add to your layout XML -->\n" +
                        "<android.widget.photopicker\n" +
                        "  .PhotoPickerView\n" +
                        "  android:id=\"@+id/photo_picker\"\n" +
                        "  android:layout_width=\"match_parent\"\n" +
                        "  android:layout_height=\"300dp\" />",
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
private fun ApiClassEntry(name: String, pkg: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color.White.copy(alpha = 0.7f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Text(
                text = pkg,
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF66BB6A),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun EmbeddedPickerBenefitsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.PhotoLibrary,
                    contentDescription = null,
                    tint = Color(0xFF4A148C),
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_embedded_picker_benefits_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF4A148C),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            BenefitEntry(stringResource(R.string.app_embedded_picker_benefit_integration), stringResource(R.string.app_embedded_picker_benefit_integration_desc))
            BenefitEntry(stringResource(R.string.app_embedded_picker_benefit_no_switching), stringResource(R.string.app_embedded_picker_benefit_no_switching_desc))
            BenefitEntry(stringResource(R.string.app_embedded_picker_benefit_customizable), stringResource(R.string.app_embedded_picker_benefit_customizable_desc))
            BenefitEntry(stringResource(R.string.app_embedded_picker_benefit_privacy), stringResource(R.string.app_embedded_picker_benefit_privacy_desc))
            BenefitEntry(stringResource(R.string.app_embedded_picker_benefit_consistent), stringResource(R.string.app_embedded_picker_benefit_consistent_desc))
        }
    }
}

@Composable
private fun BenefitEntry(title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF7B1FA2)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.size(8.dp).padding(0.dp),
        ) {}
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
fun EmbeddedPickerCodeReferenceCard() {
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
            CodeSnippetEmbedded(
                "// Create an embedded photo picker session\n" +
                    "val session = PhotoPickerSession\n" +
                    "  .Builder(context)\n" +
                    "  .setMaxItems(5)\n" +
                    "  .setMimeTypes(\"image/*\")\n" +
                    "  .build()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetEmbedded(
                "// Set up the PhotoPickerView\n" +
                    "val pickerView = findViewById\n" +
                    "  <PhotoPickerView>(R.id.photo_picker)\n" +
                    "pickerView.setSession(session)\n" +
                    "\n" +
                    "// Listen for selection changes\n" +
                    "pickerView.setOnSelectionChangedListener {\n" +
                    "  selections -> // Handle selected items\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetEmbedded(
                "// Compare with full-screen picker\n" +
                    "val launcher = registerForActivityResult(\n" +
                    "  ActivityResultContracts\n" +
                    "    .PickVisualMedia()\n" +
                    ") { uri ->\n" +
                    "  uri?.let { /* Handle result */ }\n" +
                    "}\n" +
                    "launcher.launch(PickVisualMediaRequest(\n" +
                    "  ImageOnly\n" +
                    "))",
            )
        }
    }
}

@Composable
private fun CodeSnippetEmbedded(code: String) {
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
