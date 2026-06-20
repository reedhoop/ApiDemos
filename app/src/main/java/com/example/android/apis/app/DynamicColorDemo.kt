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
import android.os.Build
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource

/**
 * Demonstrates Dynamic Color / Material You - the theming system
 * introduced in Android 12 (API 31).
 *
 * Key concepts demonstrated:
 * - Dynamic color extraction from wallpaper
 * - 5 tonal palettes: Primary, Secondary, Tertiary, Neutral, NeutralVariant
 * - 13 tonal steps per palette (0-100)
 * - Color role mapping to Material 3 components
 * - Fallback for API < 31
 * - Best practices for dynamic color
 */
class DynamicColorDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            DynamicColorDemoScreen(onBack = { finish() })
        }
    }
}

// ── Color Palette Data ─────────────────────────────────────────────────

data class PaletteInfo(
    val name: String,
    val colorRoles: List<Pair<String, Color>>,
    val tonalSteps: List<Color>,
)

// ── Composable UI ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DynamicColorDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    val context = LocalContext.current
    val isDynamicColorAvailable = Build.VERSION.SDK_INT >= 31

    var useDynamicTheme by remember { mutableStateOf(isDynamicColorAvailable) }

    // Get the current color scheme colors for display
    val palettes = buildPalettes()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_dynamic_color_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.app_back_cd),
                        )
                    }
                },
                actions = {
                    if (isDynamicColorAvailable) {
                        Badge(
                            containerColor = colorScheme.primary,
                            contentColor = colorScheme.onPrimary,
                        ) {
                            Text(
                                text = "API ${Build.VERSION.SDK_INT}",
                                modifier = Modifier.padding(horizontal = 8.dp),
                                style = MaterialTheme.typography.labelSmall,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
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
            item { DynamicColorOverviewCard(isAvailable = isDynamicColorAvailable) }

            // Dynamic Color Toggle
            item {
                DynamicColorToggleCard(
                    isAvailable = isDynamicColorAvailable,
                    useDynamicTheme = useDynamicTheme,
                    onToggle = { useDynamicTheme = it },
                )
            }

            // Color Palettes
            items(palettes.size) { index ->
                ColorPaletteCard(palette = palettes[index])
            }

            // Sample UI with Material 3 components
            item { SampleComponentsCard() }

            // Best Practices
            item { DynamicColorBestPracticesCard() }

            // Code Reference
            item { DynamicColorCodeReferenceCard(isAvailable = isDynamicColorAvailable) }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ── Helper Functions ───────────────────────────────────────────────────

@Composable
private fun buildPalettes(): List<PaletteInfo> {
    return listOf(
        PaletteInfo(
            name = "Primary",
            colorRoles = listOf(
                "primary" to colorScheme.primary,
                "onPrimary" to colorScheme.onPrimary,
                "primaryContainer" to colorScheme.primaryContainer,
                "onPrimaryContainer" to colorScheme.onPrimaryContainer,
            ),
            tonalSteps = generateTonalSteps(colorScheme.primary),
        ),
        PaletteInfo(
            name = "Secondary",
            colorRoles = listOf(
                "secondary" to colorScheme.secondary,
                "onSecondary" to colorScheme.onSecondary,
                "secondaryContainer" to colorScheme.secondaryContainer,
                "onSecondaryContainer" to colorScheme.onSecondaryContainer,
            ),
            tonalSteps = generateTonalSteps(colorScheme.secondary),
        ),
        PaletteInfo(
            name = "Tertiary",
            colorRoles = listOf(
                "tertiary" to colorScheme.tertiary,
                "onTertiary" to colorScheme.onTertiary,
                "tertiaryContainer" to colorScheme.tertiaryContainer,
                "onTertiaryContainer" to colorScheme.onTertiaryContainer,
            ),
            tonalSteps = generateTonalSteps(colorScheme.tertiary),
        ),
        PaletteInfo(
            name = "Neutral",
            colorRoles = listOf(
                "surface" to colorScheme.surface,
                "onSurface" to colorScheme.onSurface,
                "surfaceVariant" to colorScheme.surfaceVariant,
                "outline" to colorScheme.outline,
            ),
            tonalSteps = generateTonalSteps(colorScheme.surface),
        ),
        PaletteInfo(
            name = "NeutralVariant",
            colorRoles = listOf(
                "outlineVariant" to colorScheme.outlineVariant,
                "surfaceContainer" to colorScheme.surfaceContainer,
                "surfaceContainerHigh" to colorScheme.surfaceContainerHigh,
                "inverseSurface" to colorScheme.inverseSurface,
            ),
            tonalSteps = generateTonalSteps(colorScheme.outlineVariant),
        ),
    )
}

private fun generateTonalSteps(baseColor: Color): List<Color> {
    // Generate 13 tonal steps by varying the lightness of the base color
    // This is a simplified approximation - real Material You uses HCT color space
    val steps = mutableListOf<Color>()
    for (i in 0..12) {
        val lightness = i / 12f
        steps.add(
            Color(
                red = baseColor.red * (1 - lightness * 0.5f) + lightness * 0.5f,
                green = baseColor.green * (1 - lightness * 0.5f) + lightness * 0.5f,
                blue = baseColor.blue * (1 - lightness * 0.5f) + lightness * 0.5f,
                alpha = 1f,
            )
        )
    }
    return steps
}

// ── Sub-Composables ────────────────────────────────────────────────────

@Composable
private fun DynamicColorOverviewCard(isAvailable: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Palette,
                    contentDescription = null,
                    tint = colorScheme.primary,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_dynamic_color_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_dynamic_color_overview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(if (isAvailable) stringResource(R.string.app_dynamic_color_available) else stringResource(R.string.app_dynamic_color_not_available))
                InfoBadge(stringResource(R.string.app_dynamic_color_5_palettes))
                InfoBadge(stringResource(R.string.app_dynamic_color_13_tonal_steps))
                InfoBadge(stringResource(R.string.app_dynamic_color_wallpaper_derived))
            }
        }
    }
}

@Composable
private fun InfoBadge(label: String) {
    Badge(
        containerColor = colorScheme.primaryContainer,
        contentColor = colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun DynamicColorToggleCard(
    isAvailable: Boolean,
    useDynamicTheme: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_dynamic_color_status_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "API Level: ${Build.VERSION.SDK_INT}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                    )
                    Text(
                        text = if (isAvailable) {
                            stringResource(R.string.app_dynamic_color_supported)
                        } else {
                            stringResource(R.string.app_dynamic_color_requires_api31)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isAvailable) Color(0xFF4CAF50) else Color(0xFFFF9800),
                    )
                }
                if (isAvailable) {
                    Switch(
                        checked = useDynamicTheme,
                        onCheckedChange = onToggle,
                    )
                }
            }

            if (!isAvailable) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = colorScheme.tertiaryContainer,
                    ),
                ) {
                    Text(
                        text = stringResource(R.string.app_dynamic_color_fallback_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ColorPaletteCard(palette: PaletteInfo) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "${palette.name} ${stringResource(R.string.app_dynamic_color_palette_suffix)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Tonal steps
            Text(
                text = stringResource(R.string.app_dynamic_color_tonal_steps),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                palette.tonalSteps.forEach { color ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(32.dp)
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(color),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Color roles
            Text(
                text = stringResource(R.string.app_dynamic_color_color_roles),
                style = MaterialTheme.typography.labelSmall,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            palette.colorRoles.forEach { (roleName, color) ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(MaterialTheme.shapes.small)
                            .background(color),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Show check if the color is light enough
                        val luminance = 0.299 * color.red + 0.587 * color.green + 0.114 * color.blue
                        if (luminance > 0.5f) {
                            Icon(
                                Icons.Filled.Check,
                                contentDescription = null,
                                tint = Color.Black.copy(alpha = 0.5f),
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = roleName,
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "#${String.format("%06X", (0xFFFFFF and color.hashCode()))}",
                        style = MaterialTheme.typography.labelSmall,
                        fontFamily = FontFamily.Monospace,
                        color = colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun SampleComponentsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_dynamic_color_m3_components),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Buttons
            Text(
                text = stringResource(R.string.app_dynamic_color_buttons),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(onClick = { }) { Text(stringResource(R.string.app_dynamic_color_filled)) }
                FilledTonalButton(onClick = { }) { Text(stringResource(R.string.app_dynamic_color_tonal)) }
                OutlinedButton(onClick = { }) { Text(stringResource(R.string.app_dynamic_color_outlined)) }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Color swatches
            Text(
                text = stringResource(R.string.app_dynamic_color_surface_colors),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                listOf(
                    "surface" to colorScheme.surface,
                    "surfaceContainer" to colorScheme.surfaceContainer,
                    "surfaceContainerHigh" to colorScheme.surfaceContainerHigh,
                    "surfaceContainerHighest" to colorScheme.surfaceContainerHighest,
                ).forEach { (name, color) ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp)
                                .clip(MaterialTheme.shapes.small)
                                .background(color),
                        )
                        Text(
                            text = name.replace("surface", "S"),
                            style = MaterialTheme.typography.labelSmall,
                            color = colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Text styles
            Text(
                text = stringResource(R.string.app_dynamic_color_text_styles),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Column {
                Text(
                    text = "Display Small - Primary",
                    style = MaterialTheme.typography.displaySmall,
                    color = colorScheme.primary,
                )
                Text(
                    text = "Body Large - On Surface",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colorScheme.onSurface,
                )
                Text(
                    text = "Label Small - On Surface Variant",
                    style = MaterialTheme.typography.labelSmall,
                    color = colorScheme.onSurfaceVariant,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Interactive elements
            Text(
                text = stringResource(R.string.app_dynamic_color_interactive),
                style = MaterialTheme.typography.labelMedium,
                color = colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Switch(checked = true, onCheckedChange = { })
                Switch(checked = false, onCheckedChange = { })
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = "Dynamic Color",
                onValueChange = { },
                label = { Text(stringResource(R.string.app_dynamic_color_text_field)) },
                modifier = Modifier.fillMaxWidth(),
                readOnly = true,
            )
        }
    }
}

@Composable
private fun DynamicColorBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Best Practices",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            val practices = listOf(
                stringResource(R.string.app_dynamic_color_bp_always_fallback) to stringResource(R.string.app_dynamic_color_bp_always_fallback_desc),
                stringResource(R.string.app_dynamic_color_bp_test_wallpapers) to stringResource(R.string.app_dynamic_color_bp_test_wallpapers_desc),
                stringResource(R.string.app_dynamic_color_bp_contrast) to stringResource(R.string.app_dynamic_color_bp_contrast_desc),
                stringResource(R.string.app_dynamic_color_bp_semantic_roles) to stringResource(R.string.app_dynamic_color_bp_semantic_roles_desc),
                stringResource(R.string.app_dynamic_color_bp_both_themes) to stringResource(R.string.app_dynamic_color_bp_both_themes_desc),
                stringResource(R.string.app_dynamic_color_bp_no_fight) to stringResource(R.string.app_dynamic_color_bp_no_fight_desc),
            )

            practices.forEach { (title, desc) ->
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(colorScheme.primary)
                            .align(Alignment.Top)
                            .padding(top = 6.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                        )
                        Text(
                            text = desc,
                            style = MaterialTheme.typography.bodySmall,
                            color = colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun DynamicColorCodeReferenceCard(isAvailable: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_code_reference),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Dynamic Color in Compose\n" +
                    "@Composable\n" +
                    "fun MyAppTheme(\n" +
                    "  dynamicColor: Boolean = true,\n" +
                    "  content: @Composable () -> Unit\n" +
                    ") {\n" +
                    "  val colorScheme = when {\n" +
                    "    dynamicColor && Build.VERSION.SDK_INT >= 31 -> {\n" +
                    "      val context = LocalContext.current\n" +
                    "      if (isSystemInDarkTheme())\n" +
                    "        dynamicDarkColorScheme(context)\n" +
                    "      else\n" +
                    "        dynamicLightColorScheme(context)\n" +
                    "    }\n" +
                    "    isSystemInDarkTheme() -> DarkColorScheme\n" +
                    "    else -> LightColorScheme\n" +
                    "  }\n" +
                    "  MaterialTheme(\n" +
                    "    colorScheme = colorScheme,\n" +
                    "    content = content\n" +
                    "  )\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Required dependency\n" +
                    "implementation 'androidx.compose.material3:material3'\n" +
                    "// DynamicColorScheme uses:\n" +
                    "// import androidx.compose.material3.dynamicDarkColorScheme\n" +
                    "// import androidx.compose.material3.dynamicLightColorScheme",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Color extraction from wallpaper\n" +
                    "// System extracts seed colors from wallpaper\n" +
                    "// → Generates 5 tonal palettes (HCT color space)\n" +
                    "// → Each palette has 13 tonal steps (tone 0-100)\n" +
                    "// → Maps to Material 3 color roles\n" +
                    "//\n" +
                    "// Palettes:\n" +
                    "//   Primary → primary, onPrimary, primaryContainer, onPrimaryContainer\n" +
                    "//   Secondary → secondary, onSecondary, secondaryContainer, onSecondaryContainer\n" +
                    "//   Tertiary → tertiary, onTertiary, tertiaryContainer, onTertiaryContainer\n" +
                    "//   Neutral → surface, onSurface, surfaceVariant, outline\n" +
                    "//   NeutralVariant → outlineVariant, surfaceContainer, inverseSurface",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Using semantic color roles (recommended)\n" +
                    "// ✅ Good - uses semantic color roles\n" +
                    "Box(color = MaterialTheme.colorScheme.primaryContainer) {\n" +
                    "  Text(color = MaterialTheme.colorScheme.onPrimaryContainer)\n" +
                    "}\n" +
                    "\n" +
                    "// ❌ Bad - hardcoded colors\n" +
                    "Box(color = Color(0xFF6750A4)) {\n" +
                    "  Text(color = Color.White)\n" +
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
