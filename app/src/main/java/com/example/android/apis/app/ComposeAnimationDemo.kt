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
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColor
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.rememberTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.HourglassEmpty
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Demonstrates Compose Animation APIs - an "Animation Playground".
 *
 * Key APIs demonstrated:
 * - [AnimatedVisibility] for enter/exit animations
 * - [animateColorAsState], [animateDpAsState] for value-based animations
 * - [rememberTransition] for multi-state animations
 * - [rememberInfiniteTransition] for continuously running animations
 * - [AnimatedContent] for content change transitions
 * - [Crossfade] for cross-fade between layouts
 * - [spring], [tween], [keyframes] animation specs
 */
class ComposeAnimationDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            AnimationDemoScreen(onBack = { finish() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimationDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Compose Animation") },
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

            item { AnimationOverviewCard() }
            item { AnimatedVisibilitySection() }
            item { AnimateAsStateSection() }
            item { TransitionSection() }
            item { InfiniteTransitionSection() }
            item { AnimatedContentSection() }
            item { CrossFadeSection() }
            item { AnimationSpecsSection() }
            item { LoadingIndicatorSection() }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun AnimationOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Animation Playground",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Jetpack Compose provides a rich set of animation APIs that make it " +
                    "easy to create fluid, meaningful motion in your UI. This playground " +
                    "lets you interactively explore each animation type.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

// ── 1. AnimatedVisibility ──────────────────────────────────────────────

@Composable
private fun AnimatedVisibilitySection() {
    var visible by remember { mutableStateOf(true) }

    DemoSectionCard(title = "1. AnimatedVisibility") {
        Text(
            text = "Animate the appearance and disappearance of composables with " +
                "enter/exit transitions like fade, slide, and scale.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { visible = !visible }) {
            Text(if (visible) "Hide Card" else "Show Card")
        }
        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(500)) + slideInHorizontally { it },
            exit = fadeOut(tween(500)) + slideOutHorizontally { it },
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Text(
                    text = "I appear and disappear with fade + slide!",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "AnimatedVisibility(\n" +
                "    visible = visible,\n" +
                "    enter = fadeIn() + slideInHorizontally(),\n" +
                "    exit = fadeOut() + slideOutHorizontally()\n" +
                ") { /* content */ }",
        )
    }
}

// ── 2. animateXxxAsState ───────────────────────────────────────────────

@Composable
private fun AnimateAsStateSection() {
    var toggled by remember { mutableStateOf(false) }

    val color by animateColorAsState(
        targetValue = if (toggled) Color(0xFF6200EE) else Color(0xFF03DAC5),
        animationSpec = tween(600),
        label = "color",
    )
    val size by animateDpAsState(
        targetValue = if (toggled) 80.dp else 48.dp,
        animationSpec = spring(),
        label = "size",
    )
    val corner by animateDpAsState(
        targetValue = if (toggled) 0.dp else 24.dp,
        animationSpec = tween(600),
        label = "corner",
    )
    val elevation by animateDpAsState(
        targetValue = if (toggled) 12.dp else 2.dp,
        animationSpec = tween(600),
        label = "elevation",
    )

    DemoSectionCard(title = "2. animateXxxAsState") {
        Text(
            text = "Animate a single value toward a target. When the target changes, " +
                "the animation runs automatically.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(size)
                    .background(color, RoundedCornerShape(corner))
                    .animateContentSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = if (toggled) "ON" else "OFF",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column {
                Text("Size: ${size.value.toInt()}dp", style = MaterialTheme.typography.bodySmall)
                Text("Corner: ${corner.value.toInt()}dp", style = MaterialTheme.typography.bodySmall)
                Text("Elevation: ${elevation.value.toInt()}dp", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = { toggled = !toggled }) {
            Text("Toggle Animation")
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "val color by animateColorAsState(\n" +
                "    targetValue = if (toggled) Purple else Teal\n" +
                ")\n" +
                "val size by animateDpAsState(\n" +
                "    targetValue = if (toggled) 80.dp else 48.dp\n" +
                ")",
        )
    }
}

// ── 3. Transition (rememberTransition) ─────────────────────────────────

enum class LoadingState { Idle, Loading, Success, Error }

@Composable
private fun TransitionSection() {
    var state by remember { mutableStateOf(LoadingState.Idle) }
    val transitionState = remember { MutableTransitionState(LoadingState.Idle) }
    transitionState.targetState = state
    val transition = rememberTransition(transitionState, label = "loading")

    val bgColor by transition.animateColor(transitionSpec = { tween(500) }, label = "bg") {
        when (it) {
            LoadingState.Idle -> Color(0xFFB0BEC5)
            LoadingState.Loading -> Color(0xFFFFA726)
            LoadingState.Success -> Color(0xFF66BB6A)
            LoadingState.Error -> Color(0xFFEF5350)
        }
    }
    val iconRotation by transition.animateFloat(
        transitionSpec = { tween(500) }, label = "rotation",
    ) {
        when (it) {
            LoadingState.Idle -> 0f
            LoadingState.Loading -> 360f
            LoadingState.Success -> 0f
            LoadingState.Error -> 0f
        }
    }

    DemoSectionCard(title = "3. Transition (rememberTransition)") {
        Text(
            text = "Animate multiple properties simultaneously based on a state change. " +
                "Idle \u2192 Loading \u2192 Success / Error",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            LoadingState.entries.forEach { s ->
                OutlinedButton(
                    onClick = { state = s },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(s.name, fontSize = 10.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(bgColor, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = when (state) {
                        LoadingState.Idle -> Icons.Default.PlayArrow
                        LoadingState.Loading -> Icons.Default.HourglassEmpty
                        LoadingState.Success -> Icons.Default.CheckCircle
                        LoadingState.Error -> Icons.Default.Error
                    },
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(32.dp)
                        .rotate(iconRotation),
                )
            }
            Text(
                text = "State: ${state.name}",
                style = MaterialTheme.typography.titleMedium,
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "val transitionState = remember {\n" +
                "    MutableTransitionState(Idle)\n" +
                "}\n" +
                "transitionState.targetState = state\n" +
                "val transition = rememberTransition(\n" +
                "    transitionState, label = \"loading\"\n" +
                ")\n" +
                "val color by transition.animateColor {\n" +
                "    when (it) { Idle -> Gray; Loading -> Orange\n" +
                "             Success -> Green; Error -> Red }\n" +
                "}",
        )
    }
}

// ── 4. InfiniteTransition ──────────────────────────────────────────────

@Composable
private fun InfiniteTransitionSection() {
    val infiniteTransition = rememberInfiniteTransition(label = "infinite")

    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse",
    )
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000),
        ),
        label = "rotation",
    )
    val glowScale by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )

    DemoSectionCard(title = "4. InfiniteTransition") {
        Text(
            text = "Continuously running animations: pulsing dot, rotating spinner, " +
                "and breathing glow effect.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Pulsing dot
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .background(
                            MaterialTheme.colorScheme.primary.copy(alpha = pulseAlpha),
                            CircleShape,
                        ),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Pulse", style = MaterialTheme.typography.labelSmall)
            }

            // Rotating spinner
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .rotate(rotation)
                        .border(3.dp, MaterialTheme.colorScheme.tertiary, CutCornerShape(8.dp)),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Rotate", style = MaterialTheme.typography.labelSmall)
            }

            // Breathing glow
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size((32 * glowScale).dp)
                        .background(
                            MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f),
                            CircleShape,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(MaterialTheme.colorScheme.error, CircleShape),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Glow", style = MaterialTheme.typography.labelSmall)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "val infiniteTransition =\n" +
                "    rememberInfiniteTransition()\n" +
                "val alpha by infiniteTransition.animateFloat(\n" +
                "    initialValue = 0.3f, targetValue = 1f,\n" +
                "    animationSpec = infiniteRepeatable(\n" +
                "        animation = tween(800),\n" +
                "        repeatMode = RepeatMode.Reverse\n" +
                "    )\n" +
                ")",
        )
    }
}

// ── 5. AnimatedContent ─────────────────────────────────────────────────

@Composable
private fun AnimatedContentSection() {
    var count by remember { mutableIntStateOf(0) }

    DemoSectionCard(title = "5. AnimatedContent") {
        Text(
            text = "Animate between different content based on a target state. " +
                "Here a counter slides between numbers.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            FilledTonalButton(onClick = { count-- }) { Text("\u2212") }

            AnimatedContent(
                targetState = count,
                transitionSpec = {
                    if (targetState > initialState) {
                        slideInHorizontally { it } togetherWith slideOutHorizontally { -it }
                    } else {
                        slideInHorizontally { -it } togetherWith slideOutHorizontally { it }
                    }
                },
                label = "counter",
            ) { targetCount ->
                Text(
                    text = "$targetCount",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            FilledTonalButton(onClick = { count++ }) { Text("+") }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "AnimatedContent(\n" +
                "    targetState = count,\n" +
                "    transitionSpec = {\n" +
                "        slideInHorizontally() togetherWith\n" +
                "            slideOutHorizontally()\n" +
                "    }\n" +
                ") { targetCount ->\n" +
                "    Text(targetCount.toString())\n" +
                "}",
        )
    }
}

// ── 6. Crossfade ───────────────────────────────────────────────────────

@Composable
private fun CrossFadeSection() {
    var page by remember { mutableIntStateOf(0) }
    val pages = listOf("Page A", "Page B", "Page C")
    val pageColors = listOf(
        Color(0xFFE3F2FD),
        Color(0xFFF3E5F5),
        Color(0xFFFFF3E0),
    )

    DemoSectionCard(title = "6. Crossfade") {
        Text(
            text = "Cross-fade between different content panels with a smooth opacity transition.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pages.forEachIndexed { index, label ->
                OutlinedButton(
                    onClick = { page = index },
                    modifier = Modifier.weight(1f),
                ) {
                    Text(label, fontSize = 12.sp)
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        Crossfade(targetState = page, animationSpec = tween(600), label = "crossfade") { currentPage ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = pageColors[currentPage]),
            ) {
                Text(
                    text = "This is ${pages[currentPage]} content with cross-fade animation.",
                    modifier = Modifier.padding(24.dp),
                    style = MaterialTheme.typography.bodyLarge,
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "Crossfade(targetState = page) { page ->\n" +
                "    // Content for each page\n" +
                "    Text(page.toString())\n" +
                "}",
        )
    }
}

// ── 7. Animation Specs ─────────────────────────────────────────────────

@Composable
private fun AnimationSpecsSection() {
    var expanded by remember { mutableStateOf(false) }

    val springWidth by animateDpAsState(
        targetValue = if (expanded) 280.dp else 80.dp,
        animationSpec = spring(dampingRatio = 0.3f, stiffness = 300f),
        label = "spring",
    )
    val tweenWidth by animateDpAsState(
        targetValue = if (expanded) 280.dp else 80.dp,
        animationSpec = tween(durationMillis = 600),
        label = "tween",
    )
    val keyframesWidth by animateDpAsState(
        targetValue = if (expanded) 280.dp else 80.dp,
        animationSpec = keyframes {
            durationMillis = 600
            80.dp at 0
            200.dp at 200
            240.dp at 400
            280.dp at 600
        },
        label = "keyframes",
    )

    DemoSectionCard(title = "7. spring / tween / keyframes") {
        Text(
            text = "Compare different animation specs. Each bar uses a different " +
                "spec to animate from 80dp to 280dp.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(12.dp))

        Button(onClick = { expanded = !expanded }) {
            Text(if (expanded) "Collapse" else "Expand")
        }
        Spacer(modifier = Modifier.height(12.dp))

        // Spring
        Text("spring(dampingRatio=0.3)", style = MaterialTheme.typography.labelSmall)
        Box(
            modifier = Modifier
                .width(springWidth)
                .height(24.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Tween
        Text("tween(durationMillis=600)", style = MaterialTheme.typography.labelSmall)
        Box(
            modifier = Modifier
                .width(tweenWidth)
                .height(24.dp)
                .background(MaterialTheme.colorScheme.tertiary, RoundedCornerShape(4.dp)),
        )
        Spacer(modifier = Modifier.height(8.dp))

        // Keyframes
        Text("keyframes { 80 at 0; 200 at 200; 280 at 600 }", style = MaterialTheme.typography.labelSmall)
        Box(
            modifier = Modifier
                .width(keyframesWidth)
                .height(24.dp)
                .background(MaterialTheme.colorScheme.error, RoundedCornerShape(4.dp)),
        )

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "spring(dampingRatio = 0.3f, stiffness = 300f)\n" +
                "tween(durationMillis = 600)\n" +
                "keyframes {\n" +
                "    durationMillis = 600\n" +
                "    80.dp at 0; 200.dp at 200\n" +
                "    280.dp at 600\n" +
                "}",
        )
    }
}

// ── 8. Loading Indicator ───────────────────────────────────────────────

@Composable
private fun LoadingIndicatorSection() {
    val infiniteTransition = rememberInfiniteTransition(label = "loading")
    val progress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 2000
                0f at 0
                0.3f at 500
                0.6f at 1000
                0.8f at 1500
                1f at 2000
            },
            repeatMode = RepeatMode.Reverse,
        ),
        label = "progress",
    )
    val indicatorRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(1500),
        ),
        label = "indicatorRotation",
    )

    DemoSectionCard(title = "8. Loading Indicator (InfiniteTransition)") {
        Text(
            text = "A common pattern: rememberInfiniteTransition + animateFloat " +
                "for loading indicators and progress animations.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Progress bar
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .width(120.dp)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(fraction = progress)
                            .height(8.dp)
                            .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(4.dp)),
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                )
            }

            // Spinning indicator
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .rotate(indicatorRotation)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.surface, CircleShape),
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        CodeSnippet(
            "val infiniteTransition =\n" +
                "    rememberInfiniteTransition()\n" +
                "val progress by infiniteTransition.animateFloat(\n" +
                "    initialValue = 0f, targetValue = 1f,\n" +
                "    animationSpec = infiniteRepeatable(\n" +
                "        animation = keyframes { ... },\n" +
                "        repeatMode = RepeatMode.Reverse\n" +
                "    )\n" +
                ")",
        )
    }
}

// ── Shared UI helpers ──────────────────────────────────────────────────

@Composable
private fun DemoSectionCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            content()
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
