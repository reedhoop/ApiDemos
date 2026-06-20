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
import androidx.compose.material.icons.filled.Camera
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Videocam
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

/**
 * Demonstrates CameraX - the Jetpack camera library that replaces
 * Camera1 and Camera2 APIs.
 *
 * This is an informational demo since actual camera preview requires
 * a PreviewView (SurfaceView/TextureView) which is complex in a
 * demo activity. The code patterns and setup are shown.
 *
 * Key concepts demonstrated:
 * - ProcessCameraProvider for camera lifecycle management
 * - Camera Selector (front/back camera)
 * - 3 Use Cases: Preview, ImageCapture, VideoCapture
 * - Lifecycle binding pattern
 * - Permission request flow
 */
class CameraXDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            CameraXDemoScreen(onBack = { finish() })
        }
    }
}

/** Composable for the CameraX demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CameraXDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_camerax_title)) },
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
                CameraXOverviewCard()
            }

            // Benefits Card
            item {
                CameraXBenefitsCard()
            }

            // Use Cases Card
            item {
                CameraXUseCasesCard()
            }

            // Permission Flow Card
            item {
                PermissionFlowCard()
            }

            // Lifecycle Binding Card
            item {
                LifecycleBindingCard()
            }

            // Code Reference Card
            item {
                CameraXCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun CameraXOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Camera,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_camerax_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_camerax_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Camera1 \u2192 Simple but limited, deprecated\n" + // Demo: API comparison
                    "Camera2 \u2192 Powerful but complex API\n" + // Demo: API comparison
                    "CameraX \u2192 Best of both: simple + powerful", // Demo: API comparison
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CameraXBenefitsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_camerax_benefits_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BenefitRow(stringResource(R.string.app_camerax_benefit_compat), stringResource(R.string.app_camerax_benefit_compat_desc))
            BenefitRow(stringResource(R.string.app_camerax_benefit_ease), stringResource(R.string.app_camerax_benefit_ease_desc))
            BenefitRow(stringResource(R.string.app_camerax_benefit_lifecycle), stringResource(R.string.app_camerax_benefit_lifecycle_desc))
            BenefitRow(stringResource(R.string.app_camerax_benefit_rotation), stringResource(R.string.app_camerax_benefit_rotation_desc))
            BenefitRow(stringResource(R.string.app_camerax_benefit_interop), stringResource(R.string.app_camerax_benefit_interop_desc))
        }
    }
}

@Composable
private fun BenefitRow(name: String, desc: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = "\u2022 ",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = " \u2014 $desc",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CameraXUseCasesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_camerax_use_cases_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Preview
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CameraAlt,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_camerax_preview),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.app_camerax_preview_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // ImageCapture
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Camera,
                    contentDescription = null,
                    tint = Color(0xFFE65100),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_camerax_image_capture),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.app_camerax_image_capture_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // VideoCapture
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Videocam,
                    contentDescription = null,
                    tint = Color(0xFF6A1B9A),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_camerax_video_capture),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = stringResource(R.string.app_camerax_video_capture_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PermissionFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_camerax_perm_flow_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_camerax_perm_flow_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "1. Check if permission is already granted\n" + // Demo: code flow
                    "2. If not, check shouldShowRequestPermissionRationale()\n" + // Demo: code flow
                    "3. Request permission using ActivityResultContracts\n" + // Demo: code flow
                    "4. Handle the result (granted/denied)\n" + // Demo: code flow
                    "5. If denied, show explanation and direct to Settings", // Demo: code flow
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
                    text = "val launcher = rememberLauncherForActivityResult(\n" +
                        "    ActivityResultContracts.RequestPermission()\n" +
                        ") { granted ->\n" +
                        "    if (granted) startCamera()\n" +
                        "    else showPermissionDenied()\n" +
                        "}",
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
private fun LifecycleBindingCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_camerax_lifecycle_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_camerax_lifecycle_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u2022 CameraSelector \u2014 choose front or back camera\n" + // Demo: API reference
                    "\u2022 bindToLifecycle() \u2014 automatically start/stop with lifecycle\n" + // Demo: API reference
                    "\u2022 unbindAll() \u2014 stop all camera use cases\n" + // Demo: API reference
                    "\u2022 Use cases are combined: preview + capture simultaneously", // Demo: API reference
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun CameraXCodeReferenceCard() {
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
                "// Get ProcessCameraProvider\n" +
                    "val cameraProviderFuture =\n" +
                    "    ProcessCameraProvider.getInstance(context)\n" +
                    "cameraProviderFuture.addListener({\n" +
                    "    val cameraProvider = cameraProviderFuture.get()\n" +
                    "    bindUseCases(cameraProvider)\n" +
                    "}, ContextCompat.getMainExecutor(context))",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Bind use cases to lifecycle\n" +
                    "val preview = Preview.Builder().build()\n" +
                    "    .also { it.setSurfaceProvider(\n" +
                    "        previewView.surfaceProvider) }\n" +
                    "val imageCapture = ImageCapture.Builder()\n" +
                    "    .setFlashMode(ImageCapture.FLASH_MODE_AUTO)\n" +
                    "    .build()\n" +
                    "val cameraSelector = CameraSelector.DEFAULT_BACK_CAMERA\n" +
                    "cameraProvider.bindToLifecycle(\n" +
                    "    lifecycleOwner, cameraSelector,\n" +
                    "    preview, imageCapture)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Take photo\n" +
                    "val outputOptions = ImageCapture.OutputFileOptions\n" +
                    "    .Builder(photoFile).build()\n" +
                    "imageCapture.takePicture(outputOptions,\n" +
                    "    ContextCompat.getMainExecutor(context),\n" +
                    "    object : ImageCapture.OnImageSavedCallback {\n" +
                    "        override fun onImageSaved(output:\n" +
                    "            ImageCapture.OutputFileResults) {\n" +
                    "            // Photo saved successfully\n" +
                    "        }\n" +
                    "        override fun onError(exc: ImageCaptureException) {\n" +
                    "            // Handle error\n" +
                    "        }\n" +
                    "    })",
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
