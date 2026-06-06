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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import kotlinx.coroutines.delay

/**
 * Demonstrates an animated splash screen with a keep-on-screen condition.
 *
 * This activity combines two splash screen features:
 * 1. **Animated icon**: Uses an AnimatedVectorDrawable (AVD) as the splash icon,
 *    which plays an eye-blink animation on the Android robot.
 * 2. **Keep-on condition**: Uses [SplashScreen.setKeepOnScreenCondition] to keep
 *    the splash screen visible while simulated data loading completes.
 *
 * The splash screen remains visible until the "data" has finished loading,
 * providing a smooth transition from splash to content. This pattern is useful
 * when your app needs to load critical data before showing the UI.
 *
 * Key implementation details:
 * - [installSplashScreen] is called before `super.onCreate()`
 * - The keep-on condition checks a `isReady` flag
 * - A coroutine simulates data loading with a 3-second delay
 * - Progress is tracked and displayed after the splash dismisses
 */
class SplashScreenAnimatedActivity : ComponentActivity() {

    // Flag to control the keep-on-screen condition
    @Volatile
    private var isReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install the splash screen before super.onCreate()
        val splashScreen = installSplashScreen()

        // Keep the splash screen visible until data is ready
        splashScreen.setKeepOnScreenCondition { !isReady }

        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            var loadingProgress by remember { mutableFloatStateOf(0f) }
            var dataLoaded by remember { mutableStateOf(false) }

            // Simulate data loading
            LaunchedEffect(Unit) {
                repeat(30) { step ->
                    delay(100)
                    loadingProgress = (step + 1) / 30f
                }
                dataLoaded = true
                // Mark as ready to dismiss the splash screen
                isReady = true
            }

            AnimatedSplashContent(
                onBack = { finish() },
                loadingProgress = loadingProgress,
                dataLoaded = dataLoaded,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimatedSplashContent(
    onBack: () -> Unit,
    loadingProgress: Float,
    dataLoaded: Boolean,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Animated + Keep-On") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // Status indicator
            AnimatedVisibility(
                visible = true,
                enter = fadeIn() + slideInVertically(),
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    if (dataLoaded) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Data Loaded Successfully!",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    } else {
                        CircularProgressIndicator(
                            modifier = Modifier.size(64.dp),
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Loading Data...",
                            style = MaterialTheme.typography.headlineMedium,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Progress bar
            LinearProgressIndicator(
                progress = { loadingProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${(loadingProgress * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Info cards
            InfoCard(
                icon = Icons.Filled.Animation,
                title = "Animated Icon",
                description = "The splash screen used an AnimatedVectorDrawable " +
                    "that plays an eye-blink animation on the Android robot icon.",
            )
            Spacer(modifier = Modifier.height(12.dp))
            InfoCard(
                icon = Icons.Filled.Timer,
                title = "Keep-On Condition",
                description = "The splash screen stayed visible while data was " +
                    "loading using setKeepOnScreenCondition { !isReady }. " +
                    "This ensures the user doesn't see an empty or loading UI.",
            )
            Spacer(modifier = Modifier.height(12.dp))
            InfoCard(
                icon = Icons.Filled.CloudDownload,
                title = "Simulated Loading",
                description = "A 3-second simulated data load was performed. " +
                    "In a real app, this could be a network request, database " +
                    "query, or other initialization task.",
            )
        }
    }
}

/** Reusable info card composable. */
@Composable
fun InfoCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
