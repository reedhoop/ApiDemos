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
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.filled.Swipe
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Advanced demo of the Android 14+ (API 34) Predictive Back feature.
 *
 * Key APIs demonstrated:
 * - OnBackInvokedCallback with progress animation
 * - onBackStarted, onBackProgressed, onBackCancelled, onBackInvoked
 * - Custom back animation using Compose (shrinking card effect)
 * - Manifest attribute: android:enableOnBackInvokedCallback="true"
 */
class PredictiveBackAdvancedDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PredictiveBackAdvancedDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PredictiveBackAdvancedDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    // Simulated back progress state
    var backProgress by remember { mutableFloatStateOf(0f) }
    var isBackInProgress by remember { mutableStateOf(false) }
    var lastCallback by remember { mutableStateOf("None") }

    // Animation for the shrinking card
    val scaleAnimatable = remember { Animatable(1f) }
    val offsetAnimatable = remember { Animatable(0f) }

    LaunchedEffect(backProgress) {
        if (isBackInProgress) {
            scaleAnimatable.snapTo(1f - backProgress * 0.3f)
            offsetAnimatable.snapTo(backProgress * 200f)
        }
    }

    LaunchedEffect(isBackInProgress) {
        if (!isBackInProgress) {
            scaleAnimatable.animateTo(1f, animationSpec = tween(300))
            offsetAnimatable.animateTo(0f, animationSpec = tween(300))
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Predictive Back Advanced") },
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
            item {
                OverviewCardPredictive()
            }

            // Interactive Demo Card
            item {
                InteractiveDemoCard(
                    backProgress = backProgress,
                    isBackInProgress = isBackInProgress,
                    scaleValue = scaleAnimatable.value,
                    offsetValue = offsetAnimatable.value,
                    onSimulateStart = {
                        isBackInProgress = true
                        lastCallback = "onBackStarted"
                        backProgress = 0f
                    },
                    onSimulateProgress = { progress ->
                        backProgress = progress
                        lastCallback = "onBackProgressed (${"%.0f".format(progress * 100)}%)"
                    },
                    onSimulateCancel = {
                        isBackInProgress = false
                        backProgress = 0f
                        lastCallback = "onBackCancelled"
                    },
                    onSimulateInvoke = {
                        isBackInProgress = false
                        backProgress = 0f
                        lastCallback = "onBackInvoked"
                    },
                )
            }

            // Callback Status Card
            item {
                CallbackStatusCard(
                    lastCallback = lastCallback,
                    backProgress = backProgress,
                    isBackInProgress = isBackInProgress,
                )
            }

            // Callback Methods Card
            item {
                CallbackMethodsCard()
            }

            // Manifest Config Card
            item {
                ManifestConfigCard()
            }

            // Code Reference Card
            item {
                CodeReferenceCardPredictive()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardPredictive() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Swipe,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Predictive Back (API 34+)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android 14 introduces predictive back gestures with progress " +
                    "callbacks. As the user swipes back, your app receives progressive " +
                    "updates allowing you to animate the UI in sync with the gesture. " +
                    "This creates a smooth, predictable back experience that shows users " +
                    "where they'll go before they commit.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun InteractiveDemoCard(
    backProgress: Float,
    isBackInProgress: Boolean,
    scaleValue: Float,
    offsetValue: Float,
    onSimulateStart: () -> Unit,
    onSimulateProgress: (Float) -> Unit,
    onSimulateCancel: () -> Unit,
    onSimulateInvoke: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Interactive Demo: Shrinking Card Effect",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Simulate the predictive back gesture. The card shrinks and " +
                    "slides as the back progress increases, just like a real " +
                    "predictive back animation.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(16.dp))

            // The animated card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                contentAlignment = Alignment.Center,
            ) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scaleValue
                            scaleY = scaleValue
                            translationX = offsetValue
                            alpha = 1f - backProgress * 0.5f
                            shape = RoundedCornerShape(16.dp)
                            clip = true
                        },
                    colors = CardDefaults.cardColors(
                        containerColor = if (isBackInProgress) {
                            MaterialTheme.colorScheme.tertiaryContainer
                        } else {
                            MaterialTheme.colorScheme.secondaryContainer
                        },
                    ),
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Filled.TouchApp,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(40.dp),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isBackInProgress) {
                                    "Back Progress: ${"%.0f".format(backProgress * 100)}%"
                                } else {
                                    "Tap buttons below to simulate"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                }
            }

            // Progress indicator
            if (isBackInProgress) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { backProgress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Simulation controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onSimulateStart,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Start", fontSize = 12.sp)
                }
                FilledTonalButton(
                    onClick = { onSimulateProgress(0.33f) },
                    modifier = Modifier.weight(1f),
                    enabled = isBackInProgress,
                ) {
                    Text("33%", fontSize = 12.sp)
                }
                FilledTonalButton(
                    onClick = { onSimulateProgress(0.66f) },
                    modifier = Modifier.weight(1f),
                    enabled = isBackInProgress,
                ) {
                    Text("66%", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onSimulateCancel,
                    modifier = Modifier.weight(1f),
                    enabled = isBackInProgress,
                ) {
                    Text("Cancel", fontSize = 12.sp)
                }
                Button(
                    onClick = onSimulateInvoke,
                    modifier = Modifier.weight(1f),
                    enabled = isBackInProgress,
                ) {
                    Text("Invoke", fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
fun CallbackStatusCard(
    lastCallback: String,
    backProgress: Float,
    isBackInProgress: Boolean,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isBackInProgress) Color(0xFFFFF8E1) else MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Callback Status",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text(
                        text = "Last Callback:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = lastCallback,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "Progress:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "${"%.0f".format(backProgress * 100)}%",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                    )
                }
            }
        }
    }
}

@Composable
fun CallbackMethodsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "OnBackInvokedCallback Methods",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))

            CallbackMethodEntry(
                name = "onBackStarted()",
                description = "Called when the back gesture begins. Start your animation setup here.",
                color = Color(0xFF42A5F5),
            )
            Spacer(modifier = Modifier.height(6.dp))
            CallbackMethodEntry(
                name = "onBackProgressed(backProgress)",
                description = "Called as the gesture progresses. backProgress is 0.0–1.0. Update your animation frame by frame.",
                color = Color(0xFF66BB6A),
            )
            Spacer(modifier = Modifier.height(6.dp))
            CallbackMethodEntry(
                name = "onBackCancelled()",
                description = "Called when the user releases without completing the gesture. Reverse your animation smoothly.",
                color = Color(0xFFFFA726),
            )
            Spacer(modifier = Modifier.height(6.dp))
            CallbackMethodEntry(
                name = "onBackInvoked()",
                description = "Called when the back gesture completes. Execute the actual back navigation.",
                color = Color(0xFFEF5350),
            )
        }
    }
}

@Composable
private fun CallbackMethodEntry(name: String, description: String, color: Color) {
    Row {
        Box(
            modifier = Modifier
                .padding(top = 2.dp)
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF0D47A1),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
        }
    }
}

@Composable
fun ManifestConfigCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Manifest Configuration",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "To enable predictive back callbacks in your app, add the " +
                    "following attribute to the <application> tag in your manifest:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "<application\n" +
                        "  android:enableOnBackInvokedCallback\n" +
                        "  =\"true\"\n" +
                        "  ...>",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "This opt-in flag enables the system to dispatch predictive back " +
                    "callbacks. Without it, only onBackInvoked() is called (no progress). " +
                    "On Android 14+, this is the recommended approach for all apps.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
fun CodeReferenceCardPredictive() {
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
            CodeSnippetPredictive(
                "// Register predictive back callback\n" +
                    "val callback = object : OnBackInvokedCallback {\n" +
                    "  override fun onBackStarted() {\n" +
                    "    // Animation setup\n" +
                    "  }\n" +
                    "  override fun onBackProgressed(\n" +
                    "    backProgress: BackEvent\n" +
                    "  ) {\n" +
                    "    val progress = backProgress.progress\n" +
                    "    // Update animation (0.0 to 1.0)\n" +
                    "  }\n" +
                    "  override fun onBackCancelled() {\n" +
                    "    // Reverse animation smoothly\n" +
                    "  }\n" +
                    "  override fun onBackInvoked() {\n" +
                    "    // Execute back navigation\n" +
                    "  }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetPredictive(
                "// Register the callback (API 34+)\n" +
                    "if (Build.VERSION.SDK_INT >= 34) {\n" +
                    "  onBackInvokedDispatcher.registerCallback(\n" +
                    "    OnBackInvokedDispatcher.PRIORITY_DEFAULT,\n" +
                    "    callback\n" +
                    "  )\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun CodeSnippetPredictive(code: String) {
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
