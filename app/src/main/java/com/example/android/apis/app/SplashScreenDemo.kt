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

import android.content.Intent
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Launch
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/**
 * Main demo activity for the Android 12+ SplashScreen API.
 *
 * Displays a list of sub-demos that showcase different splash screen
 * configurations, including default, animated, keep-on, and branding variants.
 *
 * Each sub-demo is a separate Activity with its own splash screen theme,
 * allowing users to observe the different splash screen behaviors directly.
 *
 * Key APIs demonstrated:
 * - [androidx.core.splashscreen.SplashScreen.installSplashScreen]
 * - Theme.SplashScreen with windowSplashScreen* attributes
 * - SplashScreen.setKeepOnScreenCondition for conditional dismissal
 * - windowSplashScreenBrandingImage for branding content
 */
class SplashScreenDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            SplashScreenDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class representing a sub-demo item. */
data class SplashSubDemo(
    val title: String,
    val description: String,
    val activityClass: Class<*>,
    val icon: ImageVector,
)

/** Composable for the main splash screen demo screen. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplashScreenDemoScreen(
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val subDemos = listOf(
        SplashSubDemo(
            title = "Default Splash Screen",
            description = "Shows the default splash screen behavior with a custom icon and " +
                "background color. The splash dismisses automatically when the activity " +
                "is ready. This is the simplest way to add a splash screen on Android 12+ " +
                "with backward compatibility via the core-splashscreen library.",
            activityClass = SplashScreenDefaultActivity::class.java,
            icon = Icons.Filled.PlayArrow,
        ),
        SplashSubDemo(
            title = "Animated + Keep-On Splash",
            description = "Demonstrates an animated splash screen with an " +
                "AnimatedVectorDrawable icon, combined with the keep-on-screen condition. " +
                "The splash stays visible while simulated data loading completes, then " +
                "dismisses smoothly. Uses installSplashScreen() and " +
                "setKeepOnScreenCondition().",
            activityClass = SplashScreenAnimatedActivity::class.java,
            icon = Icons.AutoMirrored.Filled.Launch,
        ),
        SplashSubDemo(
            title = "Branding Splash Screen",
            description = "Shows a splash screen with a branding image displayed " +
                "below the centered icon. Uses the windowSplashScreenBrandingImage " +
                "theme attribute to display additional branding content at the bottom " +
                "of the splash screen.",
            activityClass = SplashScreenBrandingActivity::class.java,
            icon = Icons.Filled.PlayArrow,
        ),
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Splash Screen API") },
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
            item {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Explore the Android 12+ SplashScreen API with backward " +
                        "compatibility via the core-splashscreen library. Tap a demo " +
                        "to see different splash screen configurations in action.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
            }

            items(subDemos) { demo ->
                SubDemoCard(
                    demo = demo,
                    onLaunch = {
                        context.startActivity(Intent(context, demo.activityClass))
                    },
                )
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                ApiReferenceCard()
            }
        }
    }
}

/** Card composable for a single sub-demo item. */
@Composable
fun SubDemoCard(
    demo: SplashSubDemo,
    onLaunch: () -> Unit,
) {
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
                    imageVector = demo.icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = demo.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = demo.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                Button(onClick = onLaunch) {
                    Text("Launch Demo")
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Launch,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

/** Card showing API reference information. */
@Composable
fun ApiReferenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Text(
                text = "API Reference",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "• SplashScreen.installSplashScreen() — Install before super.onCreate()",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• setKeepOnScreenCondition { } — Keep splash visible while loading",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• Theme.SplashScreen — Base theme for core-splashscreen compat",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• windowSplashScreenAnimatedIcon — Icon or AVD for the splash",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• windowSplashScreenBrandingImage — Branding content below icon",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• postSplashScreenTheme — Theme applied after splash dismisses",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
