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

import android.os.Build
import android.os.Bundle
import com.example.android.apis.R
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.ToggleOff
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.core.view.WindowInsetsCompat

/**
 * Demo activity for Edge-to-Edge enforcement on Android 15+.
 *
 * Demonstrates how Edge-to-Edge works across different API levels,
 * how to visualize WindowInsets, and how to properly handle insets
 * in Compose layouts.
 *
 * Key APIs demonstrated:
 * - enableEdgeToEdge() — opt-in for E2E on API 30-34
 * - WindowInsets handling in Compose
 * - Status bar, navigation bar, IME, and display cutout insets
 * - Android 15+ (API 35) E2E enforcement for targetSdk 35+
 */
class EdgeToEdgeDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            EdgeToEdgeDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/**
 * Main composable for the Edge-to-Edge demo screen.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EdgeToEdgeDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var e2eEnabled by remember { mutableStateOf(true) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_edge_to_edge_title)) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Section 1: Edge-to-Edge Status
            E2EStatusCard(e2eEnabled = e2eEnabled)

            Spacer(modifier = Modifier.height(16.dp))

            // Section 2: Interactive Toggle
            E2EToggleCard(
                e2eEnabled = e2eEnabled,
                onToggle = { e2eEnabled = it },
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Section 3: WindowInsets Visualization
            WindowInsetsVisualizationCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Section 4: Before/After Comparison
            BeforeAfterCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Section 5: API Level Behavior Table
            ApiLevelBehaviorCard()

            Spacer(modifier = Modifier.height(16.dp))

            // Section 6: Common Patterns Code Reference
            CommonPatternsCard()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Card showing current E2E status and SDK level.
 */
@Composable
fun E2EStatusCard(e2eEnabled: Boolean) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Fullscreen,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_e2e_status_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            StatusRow(stringResource(R.string.app_e2e_sdk_level), "${Build.VERSION.SDK_INT} (API ${Build.VERSION.SDK_INT})")
            StatusRow(
                stringResource(R.string.app_e2e_enabled),
                if (e2eEnabled) stringResource(R.string.app_e2e_yes) else stringResource(R.string.app_e2e_no),
                valueColor = if (e2eEnabled) Color(0xFF2E7D32) else Color(0xFFC62828),
            )
            StatusRow(
                stringResource(R.string.app_e2e_enforcement),
                if (Build.VERSION.SDK_INT >= 35) stringResource(R.string.app_e2e_enforced) else stringResource(R.string.app_e2e_opt_in),
                valueColor = if (Build.VERSION.SDK_INT >= 35) Color(0xFF2E7D32) else Color(0xFFF57F17),
            )
            StatusRow(
                stringResource(R.string.app_e2e_target_sdk),
                "36",
            )
        }
    }
}

@Composable
private fun StatusRow(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = valueColor,
        )
    }
}

/**
 * Card with interactive E2E toggle (only meaningful for API < 35).
 */
@Composable
fun E2EToggleCard(
    e2eEnabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = if (e2eEnabled) Icons.Default.ToggleOn else Icons.Default.ToggleOff,
                contentDescription = null,
                tint = if (e2eEnabled) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(28.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.app_e2e_enable),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (Build.VERSION.SDK_INT >= 35)
                        "Always enforced on API 35+"
                    else
                        "Toggle to see the difference",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Switch(
                checked = e2eEnabled,
                onCheckedChange = onToggle,
                enabled = Build.VERSION.SDK_INT < 35,
            )
        }
    }
}

/**
 * Card visualizing WindowInsets with color-coded overlays.
 */
@Composable
fun WindowInsetsVisualizationCard() {
    val view = LocalView.current
    val density = LocalDensity.current

    // Get current window insets
    val insets = remember {
        val rootWindowInsets = view.rootWindowInsets
        rootWindowInsets
    }

    // Read insets values
    val statusBarTop = remember {
        val insetsCompat = insets?.let { WindowInsetsCompat.toWindowInsetsCompat(it) }
        insetsCompat?.getInsets(WindowInsetsCompat.Type.statusBars())?.top ?: 0
    }
    val navBarBottom = remember {
        val insetsCompat = insets?.let { WindowInsetsCompat.toWindowInsetsCompat(it) }
        insetsCompat?.getInsets(WindowInsetsCompat.Type.navigationBars())?.bottom ?: 0
    }
    val imeBottom = remember {
        val insetsCompat = insets?.let { WindowInsetsCompat.toWindowInsetsCompat(it) }
        insetsCompat?.getInsets(WindowInsetsCompat.Type.ime())?.bottom ?: 0
    }
    val cutoutTop = remember {
        val insetsCompat = insets?.let { WindowInsetsCompat.toWindowInsetsCompat(it) }
        insetsCompat?.getInsets(WindowInsetsCompat.Type.displayCutout())?.top ?: 0
    }

    val statusBarDp = with(density) { statusBarTop.toDp() }
    val navBarDp = with(density) { navBarBottom.toDp() }
    val imeDp = with(density) { imeBottom.toDp() }
    val cutoutDp = with(density) { cutoutTop.toDp() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Visibility,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_e2e_insets_visualization),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Phone mockup with inset overlays
            PhoneMockupWithInsets(
                statusBarHeight = statusBarDp,
                navBarHeight = navBarDp,
                imeHeight = imeDp,
                cutoutHeight = cutoutDp,
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Legend
            InsetLegendRow(Color(0x80F44336), stringResource(R.string.app_e2e_status_bar), "${statusBarDp.value.toInt()}dp")
            InsetLegendRow(Color(0x802196F3), stringResource(R.string.app_e2e_nav_bar), "${navBarDp.value.toInt()}dp")
            InsetLegendRow(Color(0x809C27B0), stringResource(R.string.app_e2e_ime_keyboard), "${imeDp.value.toInt()}dp")
            InsetLegendRow(Color(0x80FF9800), stringResource(R.string.app_e2e_display_cutout), "${cutoutDp.value.toInt()}dp")
        }
    }
}

@Composable
private fun PhoneMockupWithInsets(
    statusBarHeight: androidx.compose.ui.unit.Dp,
    navBarHeight: androidx.compose.ui.unit.Dp,
    imeHeight: androidx.compose.ui.unit.Dp,
    cutoutHeight: androidx.compose.ui.unit.Dp,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(240.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 2.dp,
                color = MaterialTheme.colorScheme.outline,
                shape = RoundedCornerShape(16.dp),
            ),
        contentAlignment = Alignment.TopCenter,
    ) {
        // Content area
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.surfaceContainer),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // Status bar inset (red)
            if (statusBarHeight > 0.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(statusBarHeight.coerceAtMost(40.dp))
                        .background(Color(0x80F44336)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.app_e2e_status_bar),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Display cutout inset (orange)
            if (cutoutHeight > 0.dp && cutoutHeight > statusBarHeight) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((cutoutHeight - statusBarHeight).coerceAtMost(20.dp))
                        .background(Color(0x80FF9800)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.app_e2e_cutout),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Content area
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        imageVector = Icons.Default.Smartphone,
                        contentDescription = null,
                        modifier = Modifier.size(32.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.app_e2e_app_content),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // IME inset (purple)
            if (imeHeight > navBarHeight) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((imeHeight - navBarHeight).coerceAtMost(40.dp))
                        .background(Color(0x809C27B0)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "IME", // Demo: abbreviated label
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            // Navigation bar inset (blue)
            if (navBarHeight > 0.dp) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(navBarHeight.coerceAtMost(40.dp))
                        .background(Color(0x802196F3)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "Nav Bar",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }
}

@Composable
private fun InsetLegendRow(color: Color, label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(12.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Card showing before/after E2E comparison.
 */
@Composable
fun BeforeAfterCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Before / After Comparison",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Before card
                BeforeAfterMiniCard(
                    title = stringResource(R.string.app_e2e_before),
                    description = "Content doesn't extend behind system bars. Fixed padding used.",
                    isE2E = false,
                    modifier = Modifier.weight(1f),
                )
                // After card
                BeforeAfterMiniCard(
                    title = stringResource(R.string.app_e2e_after),
                    description = "Content draws behind bars with WindowInsets padding.",
                    isE2E = true,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun BeforeAfterMiniCard(
    title: String,
    description: String,
    isE2E: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (isE2E) Color(0xFF2E7D32) else Color(0xFFC62828),
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Mini phone mockup
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = RoundedCornerShape(8.dp),
                    ),
            ) {
                if (isE2E) {
                    // After: content extends behind bars
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceContainer),
                    )
                    // Status bar area (content behind it)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(16.dp)
                            .background(Color(0x40F44336)),
                    )
                    // Nav bar area (content behind it)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .align(Alignment.BottomCenter)
                            .background(Color(0x402196F3)),
                    )
                    // Content with proper insets padding
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 16.dp, bottom = 14.dp)
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "Content\n+ insets padding",
                            style = MaterialTheme.typography.labelSmall,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                } else {
                    // Before: content doesn't extend behind bars
                    Column(
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        // Status bar (solid, blocking)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(16.dp)
                                .background(Color(0x80F44336)),
                        )
                        // Content area
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainer)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "Content\nfixed bounds",
                                style = MaterialTheme.typography.labelSmall,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        // Nav bar (solid, blocking)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .background(Color(0x802196F3)),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Card showing API level behavior table.
 */
@Composable
fun ApiLevelBehaviorCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_e2e_api_behavior_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            // Table header
            ApiLevelRow(
                apiLevel = "API Level",
                behavior = "Behavior",
                isHeader = true,
            )
            HorizontalDivider()

            ApiLevelRow(
                apiLevel = "< 30",
                behavior = "Edge-to-edge not supported",
            )
            HorizontalDivider()
            ApiLevelRow(
                apiLevel = "30-34",
                behavior = "Opt-in via enableEdgeToEdge()",
                highlight = true,
            )
            HorizontalDivider()
            ApiLevelRow(
                apiLevel = "35+",
                behavior = "Enforced by default (targetSdk 35+)",
                highlight = true,
            )
        }
    }
}

@Composable
private fun ApiLevelRow(
    apiLevel: String,
    behavior: String,
    isHeader: Boolean = false,
    highlight: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
    ) {
        Text(
            text = apiLevel,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.width(72.dp),
        )
        Text(
            text = behavior,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) MaterialTheme.colorScheme.primary
                else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Card showing common patterns code examples.
 */
@Composable
fun CommonPatternsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_e2e_common_patterns),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            PatternSnippet(
                title = "1. Enable E2E in Activity",
                code = "override fun onCreate(savedInstanceState: Bundle?) {\n" +
                    "  enableEdgeToEdge()\n" +
                    "  super.onCreate(savedInstanceState)\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(8.dp))

            PatternSnippet(
                title = "2. Scaffold with Insets",
                code = "Scaffold { innerPadding ->\n" +
                    "  LazyColumn(\n" +
                    "    contentPadding = innerPadding\n" +
                    "  ) { /* items */ }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(8.dp))

            PatternSnippet(
                title = "3. Navigation Bar Insets",
                code = "BottomNavigation(\n" +
                    "  modifier = Modifier\n" +
                    "    .windowInsetsPadding(\n" +
                    "      WindowInsets.navigationBars\n" +
                    "    )\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(8.dp))

            PatternSnippet(
                title = "4. IME Animation",
                code = "TextField(\n" +
                    "  modifier = Modifier\n" +
                    "    .windowInsetsPadding(\n" +
                    "      WindowInsets.ime\n" +
                    "    )\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(8.dp))

            InfoNoteCard(
                text = "On API 35+, apps targeting SDK 35 have E2E enforced " +
                    "automatically. Use WindowInsets padding to ensure content " +
                    "isn't obscured by system bars.",
            )
        }
    }
}

@Composable
private fun PatternSnippet(title: String, code: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = code,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(6.dp),
            )
            .padding(10.dp),
    )
}

@Composable
private fun InfoNoteCard(text: String) {
    Row(
        modifier = Modifier.padding(start = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
