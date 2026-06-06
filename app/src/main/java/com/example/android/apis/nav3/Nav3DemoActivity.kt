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

package com.example.android.apis.nav3

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.dropUnlessResumed
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.ui.NavDisplay
import java.text.Collator

/**
 * A Compose-based launcher for ApiDemos that uses Navigation 3.
 *
 * Uses a reorganized category structure for better discoverability:
 * - App/Activity, App/Fragment, App/Service, etc. are promoted to top-level
 * - Graphics/OpenGL ES is separated from 2D Canvas demos
 * - Views/Layouts, Views/Controls, Views/Lists are separated
 * - Small categories (NFC, Hardware, Security, Input Method) are merged into System
 */
class Nav3DemoActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val demoItems = queryDemoItems()

        setContent {
            val context = LocalContext.current
            val navigationState = rememberNavigationState(startRoute = HomeRoute)
            val navigator = remember { Navigator(navigationState) }

            val launchDemo: (String) -> Unit = { className ->
                val intent = Intent().apply {
                    setClassName(context, className)
                    addCategory(Intent.CATEGORY_SAMPLE_CODE)
                }
                context.startActivity(intent)
            }

            NavDisplay(
                backStack = navigationState.backStack,
                onBack = { navigator.goBack() },
                entryProvider = { key ->
                    when (key) {
                        is HomeRoute -> NavEntry(key) {
                            CategoryScreen(
                                title = "API Demos",
                                items = demoItems,
                                prefix = "",
                                onNavigate = { navigator.navigate(it) },
                                onLaunchDemo = launchDemo,
                                canGoBack = false,
                                onBack = {},
                            )
                        }

                        is CategoryRoute -> NavEntry(key) {
                            CategoryScreen(
                                title = key.path.substringAfterLast('/'),
                                items = demoItems,
                                prefix = key.path,
                                onNavigate = { navigator.navigate(it) },
                                onLaunchDemo = launchDemo,
                                canGoBack = true,
                                onBack = { navigator.goBack() },
                            )
                        }

                        else -> error("Unknown route: $key")
                    }
                }
            )
        }
    }

    private fun queryDemoItems(): List<DemoItem> {
        val mainIntent = Intent(Intent.ACTION_MAIN, null)
        mainIntent.addCategory(Intent.CATEGORY_SAMPLE_CODE)

        val pm = packageManager
        val list = pm.queryIntentActivities(mainIntent, 0) ?: return emptyList()

        val items = mutableListOf<DemoItem>()

        for (info in list) {
            val rawLabel = info.loadLabel(pm)?.toString() ?: info.activityInfo.name
            val className = info.activityInfo.name
            val remapped = remapLabel(rawLabel)
            items.add(DemoItem(label = remapped, className = className))
        }

        items.sortWith(compareBy(Collator.getInstance()) { it.label })
        return items
    }
}

data class DemoItem(
    val label: String,
    val className: String,
)

/**
 * Remap original ApiDemos labels to a reorganized category structure.
 *
 * Key changes:
 * - App/Activity/... -> Activity/...
 * - App/Fragment/... -> Fragment/...
 * - App/Service/... -> Service/...
 * - App/Loader/... -> Loader/...
 * - App/Notification/... -> Notification/...
 * - App/Alarm/... -> Alarm/...
 * - App/Menu/... -> Menu/...
 * - App/Search/... -> Search/...
 * - App/Action Bar/... -> Action Bar/...
 * - App/Print/... -> Print/...
 * - App/Alert Dialogs -> Dialog/Alert
 * - App/Device Admin -> System/Device Admin
 * - App/Launcher Shortcuts -> System/Launcher Shortcuts
 * - App/Voice Recognition, Text-To-Speech -> System/Voice & Speech
 * - App/Instrumentation/... -> System/Instrumentation
 * - App/Predictive Back, Per-App Locale, Credential Manager, etc. -> System/Modern APIs
 * - App/Progress Notification -> Notification/Progress
 * - Graphics/OpenGL ES/... -> OpenGL ES/...
 * - Graphics/Drawable/... -> Graphics/Drawable
 * - Hardware/... -> System/Hardware
 * - NFC/... -> System/NFC
 * - Security/... -> System/Security
 * - Navigation/... -> Navigation
 * - Views/... -> Views (keep as-is, already well-structured)
 * - Input Method/... -> System/Input Method
 * - Views/Input Method/... -> System/Input Method
 * - Views/Text/... -> Text/...
 * - Text/... -> Text/...
 */
fun remapLabel(label: String): String {
    // Strip HTML tags from labels (e.g. <b>, <i>)
    val clean = label.replace(Regex("<[^>]+>"), "")

    // --- App/Activity -> Activity ---
    if (clean.startsWith("App/Activity/")) return clean.removePrefix("App/")

    // --- App/Fragment -> Fragment ---
    if (clean.startsWith("App/Fragment/")) return clean.removePrefix("App/")

    // --- App/Service -> Service ---
    if (clean.startsWith("App/Service/")) return clean.removePrefix("App/")

    // --- App/Loader -> Loader ---
    if (clean.startsWith("App/Loader/")) return clean.removePrefix("App/")

    // --- App/Notification -> Notification ---
    if (clean.startsWith("App/Notification/")) return clean.removePrefix("App/")

    // --- App/Alarm -> Alarm ---
    if (clean.startsWith("App/Alarm/")) return clean.removePrefix("App/")

    // --- App/Menu -> Menu ---
    if (clean.startsWith("App/Menu/")) return clean.removePrefix("App/")

    // --- App/Search -> Search ---
    if (clean.startsWith("App/Search/")) return clean.removePrefix("App/")

    // --- App/Action Bar -> Action Bar ---
    if (clean.startsWith("App/Action Bar/")) return clean.removePrefix("App/")

    // --- App/Print -> Print ---
    if (clean.startsWith("App/Print/")) return clean.removePrefix("App/")

    // --- App/Job -> Background/Job ---
    if (clean.startsWith("App/Job/")) return clean.removePrefix("App/Job/").let { "Background/Job/$it" }

    // --- App/Instrumentation -> System/Instrumentation ---
    if (clean.startsWith("App/Instrumentation/")) return clean.removePrefix("App/").let { "System/$it" }

    // --- App/Alert Dialogs -> Dialog/Alert ---
    if (clean == "App/Alert Dialogs") return "Dialog/Alert"

    // --- App/Device Admin -> System/Device Admin ---
    if (clean.startsWith("App/Device Admin")) return "System/Device Admin"

    // --- App/Launcher Shortcuts -> System/Launcher Shortcuts ---
    if (clean == "App/Launcher Shortcuts") return "System/Launcher Shortcuts"

    // --- App/Voice Recognition -> System/Voice & Speech/Voice Recognition ---
    if (clean == "App/Voice Recognition") return "System/Voice & Speech/Voice Recognition"

    // --- App/Text-To-Speech -> System/Voice & Speech/Text-To-Speech ---
    if (clean == "App/Text-To-Speech") return "System/Voice & Speech/Text-To-Speech"

    // --- App/Predictive Back -> System/Modern APIs/Predictive Back ---
    if (clean == "App/Predictive Back") return "System/Modern APIs/Predictive Back"

    // --- App/Per-App Locale -> System/Modern APIs/Per-App Locale ---
    if (clean == "App/Per-App Locale") return "System/Modern APIs/Per-App Locale"

    // --- App/Per-App Locale Advanced -> System/Modern APIs/Per-App Locale Advanced ---
    if (clean == "App/Per-App Locale Advanced") return "System/Modern APIs/Per-App Locale Advanced"

    // --- App/Credential Manager -> System/Modern APIs/Credential Manager ---
    if (clean == "App/Credential Manager") return "System/Modern APIs/Credential Manager"

    // --- App/Screenshot Detection -> System/Modern APIs/Screenshot Detection ---
    if (clean == "App/Screenshot Detection") return "System/Modern APIs/Screenshot Detection"

    // --- App/Screen Recording Detection -> System/Modern APIs/Screen Recording Detection ---
    if (clean == "App/Screen Recording Detection") return "System/Modern APIs/Screen Recording Detection"

    // --- App/Application Start Info -> System/Modern APIs/Application Start Info ---
    if (clean == "App/Application Start Info") return "System/Modern APIs/Application Start Info"

    // --- App/Progress Notification -> Notification/Progress ---
    if (clean == "App/Progress Notification") return "Notification/Progress"

    // --- App/Splash Screen -> Modern APIs/Splash Screen ---
    if (clean.startsWith("App/Splash Screen")) return "Modern APIs/" + clean.removePrefix("App/")

    // --- App/Notification Permission -> Permission/Notification ---
    if (clean == "App/Notification Permission") return "Permission/Notification"

    // --- App/Media Permission -> Permission/Media ---
    if (clean == "App/Media Permission") return "Permission/Media"

    // --- App/Partial Photo Access -> Permission/Partial Photo Access ---
    if (clean == "App/Partial Photo Access") return "Permission/Partial Photo Access"

    // --- App/Bluetooth Permission -> Permission/Bluetooth ---
    if (clean == "App/Bluetooth Permission") return "Permission/Bluetooth"

    // --- App/Nearby Wi-Fi Devices -> Permission/Nearby Wi-Fi Devices ---
    if (clean == "App/Nearby Wi-Fi Devices") return "Permission/Nearby Wi-Fi Devices"

    // --- App/Approximate Location -> Permission/Location ---
    if (clean == "App/Approximate Location") return "Permission/Location"

    // --- App/Exact Alarm Permission -> Permission/Exact Alarm ---
    if (clean == "App/Exact Alarm Permission") return "Permission/Exact Alarm"

    // --- App/Photo Picker -> Media/Photo Picker ---
    if (clean == "App/Photo Picker") return "Media/Photo Picker"

    // --- App/Embedded Photo Picker -> Media/Embedded Photo Picker ---
    if (clean == "App/Embedded Photo Picker") return "Media/Embedded Photo Picker"

    // --- App/Edge-to-Edge -> Modern APIs/Edge-to-Edge ---
    if (clean == "App/Edge-to-Edge") return "Modern APIs/Edge-to-Edge"

    // --- App/Foreground Service Types -> Service/Foreground Service Types ---
    if (clean == "App/Foreground Service Types") return "Service/Foreground Service Types"

    // --- App/Media Processing FGS -> Service/Media Processing FGS ---
    if (clean == "App/Media Processing FGS") return "Service/Media Processing FGS"

    // --- App/Predictive Back Advanced -> Modern APIs/Predictive Back Advanced ---
    if (clean == "App/Predictive Back Advanced") return "Modern APIs/Predictive Back Advanced"

    // --- App/Full Screen Intent -> Notification/Full Screen Intent ---
    if (clean == "App/Full Screen Intent") return "Notification/Full Screen Intent"

    // --- App/Health Connect -> Health/Health Connect ---
    if (clean == "App/Health Connect") return "Health/Health Connect"

    // --- App/Health Connect FHIR -> Health/Health Connect FHIR ---
    if (clean == "App/Health Connect FHIR") return "Health/Health Connect FHIR"

    // --- App/Live Updates -> Notification/Live Updates ---
    if (clean == "App/Live Updates") return "Notification/Live Updates"

    // --- App/SDK Minor Version -> Modern APIs/SDK Minor Version ---
    if (clean == "App/SDK Minor Version") return "Modern APIs/SDK Minor Version"

    // --- App/Privacy Sandbox -> Modern APIs/Privacy Sandbox ---
    if (clean == "App/Privacy Sandbox") return "Modern APIs/Privacy Sandbox"

    // --- App/App Archiving -> Modern APIs/App Archiving ---
    if (clean == "App/App Archiving") return "Modern APIs/App Archiving"

    // --- App/WorkManager -> Background/WorkManager ---
    if (clean == "App/WorkManager") return "Background/WorkManager"

    // --- App/DataStore -> Storage/DataStore ---
    if (clean == "App/DataStore") return "Storage/DataStore"

    // --- App/CameraX -> Media/CameraX ---
    if (clean == "App/CameraX") return "Media/CameraX"

    // --- App/Biometric -> Security/Biometric ---
    if (clean == "App/Biometric") return "Security/Biometric"

    // --- App/Window Manager Foldable -> Modern APIs/Window Manager Foldable ---
    if (clean == "App/Window Manager Foldable") return "Modern APIs/Window Manager Foldable"

    // --- App/Dynamic Shortcuts -> Modern APIs/Dynamic Shortcuts ---
    if (clean == "App/Dynamic Shortcuts") return "Modern APIs/Dynamic Shortcuts"

    // --- App/Notification Channels -> Notification/Channels ---
    if (clean == "App/Notification Channels") return "Notification/Channels"

    // --- App/Bubble Notification -> Notification/Bubble ---
    if (clean == "App/Bubble Notification") return "Notification/Bubble"

    // --- App/Play Integrity -> Security/Play Integrity ---
    if (clean == "App/Play Integrity") return "Security/Play Integrity"

    // --- App/Baseline Profiles -> Modern APIs/Baseline Profiles ---
    if (clean == "App/Baseline Profiles") return "Modern APIs/Baseline Profiles"

    // --- App/Clipboard Privacy -> Privacy/Clipboard ---
    if (clean == "App/Clipboard Privacy") return "Privacy/Clipboard"

    // --- App/App Links Verification -> Modern APIs/App Links Verification ---
    if (clean == "App/App Links Verification") return "Modern APIs/App Links Verification"

    // --- App/Device Lock -> Security/Device Lock ---
    if (clean == "App/Device Lock") return "Security/Device Lock"

    // --- App/Share Target -> Media/Share Target ---
    if (clean == "App/Share Target") return "Media/Share Target"

    // --- App/PDF Renderer -> Media/PDF Renderer ---
    if (clean == "App/PDF Renderer") return "Media/PDF Renderer"

    // --- App/AGSL Shader -> Graphics/AGSL Shader ---
    if (clean == "App/AGSL Shader") return "Graphics/AGSL Shader"

    // --- App/Room Database -> Storage/Room Database ---
    if (clean == "App/Room Database") return "Storage/Room Database"

    // --- App/Paging 3 -> Modern APIs/Paging 3 ---
    if (clean == "App/Paging 3") return "Modern APIs/Paging 3"

    // --- App/Hilt DI -> Modern APIs/Hilt DI ---
    if (clean == "App/Hilt DI") return "Modern APIs/Hilt DI"

    // --- App/Media3 -> Media/Media3 ---
    if (clean == "App/Media3") return "Media/Media3"

    // --- App/Dynamic Color -> Modern APIs/Dynamic Color ---
    if (clean == "App/Dynamic Color") return "Modern APIs/Dynamic Color"

    // --- App/Compose Animation -> Modern APIs/Compose Animation ---
    if (clean == "App/Compose Animation") return "Modern APIs/Compose Animation"

    // --- App/Glance Widget -> Modern APIs/Glance Widget ---
    if (clean == "App/Glance Widget") return "Modern APIs/Glance Widget"

    // --- App/Kotlin Flow -> Modern APIs/Kotlin Flow ---
    if (clean == "App/Kotlin Flow") return "Modern APIs/Kotlin Flow"

    // --- App/Compose Navigation -> Modern APIs/Compose Navigation ---
    if (clean == "App/Compose Navigation") return "Modern APIs/Compose Navigation"

    // --- App/MVVM StateFlow -> Modern APIs/MVVM StateFlow ---
    if (clean == "App/MVVM StateFlow") return "Modern APIs/MVVM StateFlow"

    // --- App/KMP -> Modern APIs/KMP ---
    if (clean == "App/KMP") return "Modern APIs/KMP"

    // --- App/Vulkan -> Graphics/Vulkan ---
    if (clean == "App/Vulkan") return "Graphics/Vulkan"

    // --- App/Sensor Discovery -> Hardware/Sensor Discovery ---
    if (clean == "App/Sensor Discovery") return "Hardware/Sensor Discovery"

    // --- App/USB Host -> Hardware/USB Host ---
    if (clean == "App/USB Host") return "Hardware/USB Host"

    // --- App/Quick Settings Tile -> System/Quick Settings Tile ---
    if (clean == "App/Quick Settings Tile") return "System/Quick Settings Tile"

    // --- Graphics/OpenGL ES -> OpenGL ES ---
    if (clean.startsWith("Graphics/OpenGL ES/")) return clean.removePrefix("Graphics/")

    // --- Graphics/Drawable -> Graphics/Drawable (keep as-is, already good) ---

    // --- Hardware -> System/Hardware ---
    if (clean.startsWith("Hardware/")) return "System/Hardware/" + clean.removePrefix("Hardware/")

    // --- NFC -> System/NFC ---
    if (clean.startsWith("NFC/")) return "System/NFC/" + clean.removePrefix("NFC/")

    // --- Security -> System/Security ---
    if (clean.startsWith("Security/")) return "System/Security/" + clean.removePrefix("Security/")

    // --- Input Method -> System/Input Method ---
    if (clean.startsWith("Input Method/")) return "System/Input Method/" + clean.removePrefix("Input Method/")

    // --- Views/Input Method -> System/Input Method ---
    if (clean.startsWith("Views/Input Method/")) return "System/Input Method/" + clean.removePrefix("Views/Input Method/")

    // --- Views/Text -> Text ---
    if (clean.startsWith("Views/Text/")) return clean.removePrefix("Views/")

    // --- Text -> Text (keep as-is) ---

    // --- Navigation -> Navigation (keep as-is) ---

    // --- Catch-all: remaining App/* items without sub-category go to System ---
    if (clean.startsWith("App/") && !clean.substring(4).contains("/")) {
        return "System/" + clean.removePrefix("App/")
    }

    return clean
}

fun parseCategory(items: List<DemoItem>, prefix: String): Pair<List<String>, List<DemoItem>> {
    val categories = mutableSetOf<String>()
    val demos = mutableListOf<DemoItem>()

    val prefixWithSlash = if (prefix.isEmpty()) "" else "$prefix/"

    for (item in items) {
        if (prefixWithSlash.isNotEmpty() && !item.label.startsWith(prefixWithSlash)) continue

        val suffix = if (prefixWithSlash.isEmpty()) item.label
        else item.label.substring(prefixWithSlash.length)

        val parts = suffix.split("/")
        if (parts.size == 1) {
            demos.add(item)
        } else {
            categories.add(parts[0])
        }
    }

    val sortedCategories = categories.sortedWith(Collator.getInstance())
    demos.sortWith(compareBy(Collator.getInstance()) { it.label })
    return Pair(sortedCategories, demos)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryScreen(
    title: String,
    items: List<DemoItem>,
    prefix: String,
    onNavigate: (NavKey) -> Unit,
    onLaunchDemo: (String) -> Unit,
    canGoBack: Boolean,
    onBack: () -> Unit,
) {
    val (categories, demos) = remember(prefix, items) {
        parseCategory(items, prefix)
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    if (canGoBack) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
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
        ) {
            items(categories) { category ->
                val fullPath = if (prefix.isEmpty()) category else "$prefix/$category"
                CategoryRow(
                    name = category,
                    onClick = dropUnlessResumed {
                        onNavigate(CategoryRoute(path = fullPath))
                    }
                )
            }

            items(demos) { demo ->
                val shortLabel = if (prefix.isEmpty()) demo.label
                else demo.label.substringAfter("$prefix/")
                DemoRow(
                    label = shortLabel,
                    onClick = dropUnlessResumed {
                        onLaunchDemo(demo.className)
                    }
                )
            }
        }
    }
}

@Composable
fun CategoryRow(
    name: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun DemoRow(
    label: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Filled.PlayArrow,
            contentDescription = null,
            modifier = Modifier.size(20.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
    }
}
