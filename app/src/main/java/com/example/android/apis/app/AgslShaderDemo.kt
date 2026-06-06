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

import android.graphics.RenderEffect
import android.graphics.RuntimeShader
import android.os.Build
import android.os.Bundle
import android.widget.ImageView
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.RequiresApi
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shader
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView

/**
 * Demonstrates AGSL (Android Graphics Shading Language) on Android 13+.
 *
 * Realistic scenario: A "Photo Filter" app that applies custom shaders to images.
 *
 * Key APIs demonstrated:
 * - [RuntimeShader] for creating AGSL shaders
 * - [RenderEffect.createRuntimeShaderEffect] for applying shaders to views
 * - AGSL shader syntax and built-in functions
 */
class AgslShaderDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AgslShaderDemoScreen(onBack = { finish() })
        }
    }
}

/** Shader effect definitions. */
private data class ShaderEffect(
    val name: String,
    val description: String,
    val agslCode: String,
    val uniformName: String,
)

private val SHADER_EFFECTS = listOf(
    ShaderEffect(
        name = "Grayscale",
        description = "Converts the image to grayscale by averaging color channels.",
        agslCode = """
            uniform shader inputImage;
            uniform float intensity;
            half4 main(float2 fragCoord) {
                half4 color = inputImage.eval(fragCoord);
                float gray = dot(color.rgb, half3(0.299, 0.587, 0.114));
                return half4(mix(color.rgb, half3(gray), intensity), color.a);
            }
        """.trimIndent(),
        uniformName = "intensity",
    ),
    ShaderEffect(
        name = "Sepia",
        description = "Applies a warm vintage photo effect with brownish tones.",
        agslCode = """
            uniform shader inputImage;
            uniform float intensity;
            half4 main(float2 fragCoord) {
                half4 color = inputImage.eval(fragCoord);
                float3 sepia;
                sepia.r = dot(color.rgb, half3(0.393, 0.769, 0.189));
                sepia.g = dot(color.rgb, half3(0.349, 0.686, 0.168));
                sepia.b = dot(color.rgb, half3(0.272, 0.534, 0.131));
                return half4(mix(color.rgb, half3(sepia), intensity), color.a);
            }
        """.trimIndent(),
        uniformName = "intensity",
    ),
    ShaderEffect(
        name = "Vignette",
        description = "Darkens the edges of the image for a dramatic effect.",
        agslCode = """
            uniform shader inputImage;
            uniform float intensity;
            uniform float2 resolution;
            half4 main(float2 fragCoord) {
                half4 color = inputImage.eval(fragCoord);
                float2 center = resolution * 0.5;
                float dist = distance(fragCoord, center) / distance(center, float2(0.0, 0.0));
                float vignette = 1.0 - smoothstep(0.3, 1.2, dist * intensity);
                return half4(color.rgb * vignette, color.a);
            }
        """.trimIndent(),
        uniformName = "intensity",
    ),
    ShaderEffect(
        name = "Ripple",
        description = "Creates a water ripple distortion effect.",
        agslCode = """
            uniform shader inputImage;
            uniform float intensity;
            uniform float2 resolution;
            half4 main(float2 fragCoord) {
                float2 center = resolution * 0.5;
                float dist = distance(fragCoord, center);
                float ripple = sin(dist * 0.05 - intensity * 10.0) * 5.0 * intensity;
                float2 dir = normalize(fragCoord - center);
                float2 offset = fragCoord + dir * ripple;
                return inputImage.eval(offset);
            }
        """.trimIndent(),
        uniformName = "intensity",
    ),
    ShaderEffect(
        name = "Gradient Overlay",
        description = "Overlays a colorful gradient on top of the image.",
        agslCode = """
            uniform shader inputImage;
            uniform float intensity;
            uniform float2 resolution;
            half4 main(float2 fragCoord) {
                half4 color = inputImage.eval(fragCoord);
                float2 uv = fragCoord / resolution;
                half3 gradient = half3(
                    sin(uv.x * 3.14159) * 0.5 + 0.5,
                    sin(uv.y * 3.14159 + 1.0) * 0.5 + 0.5,
                    sin((uv.x + uv.y) * 3.14159 + 2.0) * 0.5 + 0.5
                );
                return half4(mix(color.rgb, gradient, intensity * 0.5), color.a);
            }
        """.trimIndent(),
        uniformName = "intensity",
    ),
)

/** Creates a sample image bitmap for the shader demo. */
private fun createSampleImageBitmap(): android.graphics.Bitmap {
    val width = 400
    val height = 300
    val bitmap = android.graphics.Bitmap.createBitmap(width, height, android.graphics.Bitmap.Config.ARGB_8888)

    // Create a colorful gradient image
    for (y in 0 until height) {
        for (x in 0 until width) {
            val r = (x.toFloat() / width * 255).toInt()
            val g = (y.toFloat() / height * 255).toInt()
            val b = ((1f - x.toFloat() / width) * 255 * (1f - y.toFloat() / height)).toInt()
            bitmap.setPixel(x, y, android.graphics.Color.rgb(r, g, b))
        }
    }

    return bitmap
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgslShaderDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val sdkInt = Build.VERSION.SDK_INT

    var selectedEffectIndex by remember { mutableIntStateOf(0) }
    var intensity by remember { mutableFloatStateOf(0.5f) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Photo Filter") },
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

            // Overview Card
            item {
                AgslOverviewCard(sdkInt = sdkInt)
            }

            if (sdkInt >= 33) {
                // Shader Preview Card
                item {
                    ShaderPreviewCard(
                        effectIndex = selectedEffectIndex,
                        intensity = intensity,
                    )
                }

                // Effect Selection Card
                item {
                    EffectSelectionCard(
                        selectedIndex = selectedEffectIndex,
                        onEffectSelected = { selectedEffectIndex = it },
                    )
                }

                // Intensity Slider Card
                item {
                    IntensitySliderCard(
                        intensity = intensity,
                        onIntensityChange = { intensity = it },
                    )
                }

                // AGSL Code Card
                item {
                    AgslCodeCard(effect = SHADER_EFFECTS[selectedEffectIndex])
                }
            } else {
                // API level not supported card
                item {
                    ApiLevelNotSupportedCard()
                }
            }

            // Best Practices Card
            item {
                AgslBestPracticesCard()
            }

            // Code Reference Card
            item {
                AgslCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun AgslOverviewCard(sdkInt: Int) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.AutoFixHigh,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "AGSL Shader",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AGSL (Android Graphics Shading Language) is new in Android 13 " +
                    "(API 33+). It is similar to GLSL but runs on the CPU as a " +
                    "RenderScript replacement. It is used with RenderEffect and " +
                    "RuntimeShader to create custom visual effects.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (sdkInt >= 33) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = if (sdkInt >= 33) Icons.Filled.CheckCircle else Icons.Filled.Info,
                        contentDescription = null,
                        tint = if (sdkInt >= 33) Color(0xFF2E7D32) else Color(0xFFC62828),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (sdkInt >= 33) "AGSL is supported on this device (API $sdkInt)"
                        else "AGSL requires Android 13 (API 33+). Current API: $sdkInt",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}

@RequiresApi(Build.VERSION_CODES.TIRAMISU)
@Composable
private fun ShaderPreviewCard(
    effectIndex: Int,
    intensity: Float,
) {
    val effect = SHADER_EFFECTS[effectIndex]
    val sampleBitmap = remember { createSampleImageBitmap() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Shader Preview: ${effect.name}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Use AndroidView with ImageView to apply RenderEffect
            AndroidView(
                factory = { ctx ->
                    ImageView(ctx).apply {
                        setImageBitmap(sampleBitmap)
                        scaleType = ImageView.ScaleType.FIT_CENTER
                    }
                },
                update = { imageView ->
                    try {
                        val shader = RuntimeShader(effect.agslCode)
                        shader.setFloatUniform(effect.uniformName, intensity)
                        if (effect.agslCode.contains("resolution")) {
                            shader.setFloatUniform(
                                "resolution",
                                sampleBitmap.width.toFloat(),
                                sampleBitmap.height.toFloat(),
                            )
                        }
                        val renderEffect = RenderEffect.createRuntimeShaderEffect(
                            shader, "inputImage",
                        )
                        imageView.setRenderEffect(renderEffect)
                    } catch (e: Exception) {
                        imageView.setRenderEffect(null)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(8.dp)),
            )
        }
    }
}

@Composable
private fun EffectSelectionCard(
    selectedIndex: Int,
    onEffectSelected: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Select Effect",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            SHADER_EFFECTS.forEachIndexed { index, effect ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (index == selectedIndex)
                            MaterialTheme.colorScheme.primaryContainer
                        else MaterialTheme.colorScheme.surfaceContainerHigh,
                    ),
                    onClick = { onEffectSelected(index) },
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (index == selectedIndex) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Column {
                            Text(
                                text = effect.name,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                            )
                            Text(
                                text = effect.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun IntensitySliderCard(
    intensity: Float,
    onIntensityChange: (Float) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Effect Intensity: ${(intensity * 100).toInt()}%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = intensity,
                onValueChange = onIntensityChange,
                valueRange = 0f..1f,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("0%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("100%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun AgslCodeCard(effect: ShaderEffect) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AGSL Shader Code: ${effect.name}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(effect.agslCode)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AGSL Syntax Notes:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• uniform shader inputImage — the input image\n" +
                    "• uniform float intensity — the effect intensity\n" +
                    "• half4 main(float2 fragCoord) — entry point\n" +
                    "• inputImage.eval(fragCoord) — sample the image\n" +
                    "• mix(), smoothstep(), sin() — built-in functions",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ApiLevelNotSupportedCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFEBEE),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = null,
                    tint = Color(0xFFC62828),
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "AGSL Requires Android 13+",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFC62828),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "AGSL (Android Graphics Shading Language) requires " +
                    "Android 13 (API 33) or higher. Your device is running " +
                    "API ${Build.VERSION.SDK_INT}.\n\n" +
                    "On older devices, you can use:\n" +
                    "• RenderScript (deprecated but still works)\n" +
                    "• ColorMatrix for simple color adjustments\n" +
                    "• OpenGL ES shaders via GLSurfaceView",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFFC62828),
            )
        }
    }
}

@Composable
private fun AgslBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Best Practices",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BestPracticeRow(
                "Check API level before using AGSL",
                "Always verify Build.VERSION.SDK_INT >= 33 before using RuntimeShader.",
            )
            BestPracticeRow(
                "Provide fallback for older devices",
                "Use ColorMatrix or RenderScript as fallback for pre-Android 13 devices.",
            )
            BestPracticeRow(
                "Keep shaders simple for performance",
                "Complex shaders can be slow. Avoid heavy computations in the main function.",
            )
            BestPracticeRow(
                "Use half precision types",
                "Use half4, half3 instead of float4, float3 for better GPU performance.",
            )
            BestPracticeRow(
                "Test on real devices",
                "Shader performance varies across devices. Always test on target hardware.",
            )
        }
    }
}

@Composable
private fun BestPracticeRow(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 24.dp),
        )
    }
}

@Composable
private fun AgslCodeReferenceCard() {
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
            CodeSnippet(
                "// Create a RuntimeShader (API 33+)\n" +
                    "val shader = RuntimeShader(\"\"\"\n" +
                    "  uniform shader inputImage;\n" +
                    "  uniform float intensity;\n" +
                    "  half4 main(float2 fragCoord) {\n" +
                    "    half4 color = inputImage.eval(\n" +
                    "        fragCoord);\n" +
                    "    float gray = dot(color.rgb,\n" +
                    "        half3(0.299, 0.587, 0.114));\n" +
                    "    return half4(\n" +
                    "        mix(color.rgb, half3(gray),\n" +
                    "            intensity),\n" +
                    "        color.a);\n" +
                    "  }\n" +
                    "\"\"\".trimIndent())",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Set uniform values\n" +
                    "shader.setFloatUniform(\n" +
                    "    \"intensity\", 0.8f)\n" +
                    "shader.setFloatUniform(\n" +
                    "    \"resolution\", width, height)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Apply to a View (API 31+)\n" +
                    "val renderEffect =\n" +
                    "    RenderEffect\n" +
                    "        .createRuntimeShaderEffect(\n" +
                    "            shader, \"inputImage\")\n" +
                    "imageView.setRenderEffect(\n" +
                    "    renderEffect)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Migration: RenderScript → AGSL\n" +
                    "// RenderScript (deprecated):\n" +
                    "//   ScriptC_grayscale rs = new\n" +
                    "//     ScriptC_grayscale(mRS);\n" +
                    "//   rs.set_intensity(0.8f);\n" +
                    "//   rs.forEach_root(input, output);\n" +
                    "\n" +
                    "// AGSL (recommended on API 33+):\n" +
                    "//   Use RuntimeShader + RenderEffect\n" +
                    "//   Simpler API, no native code needed\n" +
                    "//   Runs on the GPU via Skia",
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
