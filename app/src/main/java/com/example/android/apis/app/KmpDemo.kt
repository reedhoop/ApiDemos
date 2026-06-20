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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R

/**
 * Demonstrates Kotlin Multiplatform (KMP) patterns.
 *
 * This is an INFORMATIONAL demo since actual KMP requires a multi-module project setup.
 *
 * Key concepts explained:
 * - KMP project structure (shared/commonMain, platform-specific modules)
 * - expect/actual mechanism for platform-specific implementations
 * - Shared business logic across Android, iOS, Desktop, Web
 * - Compose Multiplatform for shared UI
 */
class KmpDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            KmpDemoScreen(onBack = { finish() })
        }
    }
}

// ── Simulated Shared Module ────────────────────────────────────────────

// This simulates what would be in commonMain
interface Platform {
    val name: String
    val version: String
}

class AndroidPlatform : Platform {
    override val name = "Android"
    override val version = "API ${Build.VERSION.SDK_INT} (Android ${Build.VERSION.RELEASE})"
}

class SimulatedIOSPlatform : Platform {
    override val name = "iOS"
    override val version = "iOS 18.0 (simulated)"
}

class SimulatedDesktopPlatform : Platform {
    override val name = "Desktop (JVM)"
    override val version = "JVM ${System.getProperty("java.version")} (simulated)"
}

class SimulatedWasmPlatform : Platform {
    override val name = "Web (Wasm)"
    override val version = "Browser Wasm (simulated)"
}

// Simulated shared business logic
class GreetingService(private val platform: Platform) {
    fun greet(): String = "Hello from KMP! Running on ${platform.name}"
    fun getPlatformInfo(): String = "${platform.name} — ${platform.version}"
}

class CalculatorService {
    fun add(a: Double, b: Double): Double = a + b
    fun multiply(a: Double, b: Double): Double = a * b
    fun factorial(n: Int): Long = if (n <= 1) 1 else n * factorial(n - 1)
}

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KmpDemoScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_kmp_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(stringResource(R.string.app_kmp_tab_overview)) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(stringResource(R.string.app_kmp_tab_platform)) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(stringResource(R.string.app_kmp_tab_code)) })
            }

            when (selectedTab) {
                0 -> KmpOverviewTab()
                1 -> PlatformDemoTab()
                2 -> CodePatternsTab()
            }
        }
    }
}

// ── Overview Tab ───────────────────────────────────────────────────────

@Composable
fun KmpOverviewTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_kmp_what_is), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_kmp_what_is_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_project_structure), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ProjectStructureTree()
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_key_concepts), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ConceptRow("expect/actual", stringResource(R.string.app_kmp_concept_expect_actual_desc)) // Demo: technical term
                    ConceptRow("commonMain", stringResource(R.string.app_kmp_concept_common_main_desc)) // Demo: technical term
                    ConceptRow("platformMain", stringResource(R.string.app_kmp_concept_platform_main_desc)) // Demo: technical term
                    ConceptRow("Compose Multiplatform", stringResource(R.string.app_kmp_concept_compose_desc)) // Demo: technical term
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_what_can_share), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    ShareRow("Networking (Ktor)", true)
                    ShareRow("Database (SQLDelight)", true)
                    ShareRow("Business Logic", true)
                    ShareRow("Serialization", true)
                    ShareRow("Coroutines & Flow", true)
                    ShareRow("UI (Compose Multiplatform)", true)
                    ShareRow("Platform APIs (Camera, etc.)", false)
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_current_platform), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    val platform = AndroidPlatform()
                    val greeting = GreetingService(platform)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.PhoneAndroid, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(greeting.getPlatformInfo(), style = MaterialTheme.typography.bodyLarge)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        stringResource(R.string.app_kmp_current_platform_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun ProjectStructureTree() {
    val lines = listOf(
        "my-kmp-project/" to 0,
        "├── shared/" to 0,
        "│   ├── commonMain/" to 1,
        "│   │   └── kotlin/  ← Shared code" to 2,
        "│   ├── androidMain/" to 1,
        "│   │   └── kotlin/  ← Android actual" to 2,
        "│   ├── iosMain/" to 1,
        "│   │   └── kotlin/  ← iOS actual" to 2,
        "│   └── desktopMain/" to 1,
        "│       └── kotlin/  ← Desktop actual" to 2,
        "├── androidApp/" to 0,
        "│   └── Android-specific UI" to 1,
        "├── iosApp/" to 0,
        "│   └── iOS SwiftUI/AppKit UI" to 1,
        "└── desktopApp/" to 0,
        "    └── Desktop Compose UI" to 1,
    )
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            lines.forEach { (line, _) ->
                Text(
                    line,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = Color(0xFFD4D4D4),
                )
            }
        }
    }
}

@Composable
fun ConceptRow(name: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Text(
                name,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun ShareRow(name: String, canShare: Boolean) {
    Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Filled.CheckCircle,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (canShare) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(name, style = MaterialTheme.typography.bodySmall)
        Spacer(modifier = Modifier.weight(1f))
        Text(
            if (canShare) stringResource(R.string.app_kmp_shared) else stringResource(R.string.app_kmp_platform_specific),
            style = MaterialTheme.typography.labelSmall,
            color = if (canShare) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
        )
    }
}

// ── Platform Demo Tab ──────────────────────────────────────────────────

@Composable
fun PlatformDemoTab() {
    val platforms = listOf(
        AndroidPlatform(),
        SimulatedIOSPlatform(),
        SimulatedDesktopPlatform(),
        SimulatedWasmPlatform(),
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_kmp_simulated_output), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_kmp_simulated_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(platforms.size) { index ->
            val platform = platforms[index]
            val greeting = GreetingService(platform)
            val isReal = platform is AndroidPlatform

            Card(
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isReal) {
                        MaterialTheme.colorScheme.primaryContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    }
                ),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(platform.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(8.dp))
                        if (isReal) {
                            Card(
                                shape = RoundedCornerShape(4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.2f)),
                            ) {
                                Text(
                                    stringResource(R.string.app_kmp_running), // Demo: status badge
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        } else {
                            Card(
                                shape = RoundedCornerShape(4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFF9800).copy(alpha = 0.2f)),
                            ) {
                                Text(
                                    stringResource(R.string.app_kmp_simulated), // Demo: status badge
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFF9800),
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Version: ${platform.version}", style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Greeting: ${greeting.greet()}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_shared_logic), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    val calc = CalculatorService()
                    Text("CalculatorService (shared code):", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    Text("  3 + 5 = ${calc.add(3.0, 5.0)}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    Text("  4 × 7 = ${calc.multiply(4.0, 7.0)}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    Text("  6! = ${calc.factorial(6)}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.app_kmp_calc_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

// ── Code Patterns Tab ──────────────────────────────────────────────────

@Composable
fun CodePatternsTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_kmp_code_patterns), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }

        item {
            KmpCodeCard(
                title = "1. expect/actual Declaration",
                description = "Declare in commonMain, implement per platform",
                code = """// commonMain/kotlin/Platform.kt
expect fun getPlatform(): Platform

// androidMain/kotlin/Platform.kt
actual fun getPlatform(): Platform = AndroidPlatform()

// iosMain/kotlin/Platform.kt
actual fun getPlatform(): Platform = IOSPlatform()""",
            )
        }

        item {
            KmpCodeCard(
                title = "2. Shared Network Layer (Ktor)",
                description = "HTTP client shared across platforms",
                code = """// commonMain
class ApiClient {
    private val client = HttpClient()

    suspend fun fetchUsers(): List<User> =
        client.get("https://api.example.com/users")
            .body()
}""",
            )
        }

        item {
            KmpCodeCard(
                title = "3. Shared Database (SQLDelight)",
                description = "Type-safe SQL with platform-specific drivers",
                code = """// commonMain
class DatabaseHelper(driver: SqlDriver) {
    private val database = AppDatabase(driver)

    fun getUsers(): List<User> =
        database.appQueries.selectAllUsers()
            .executeAsList()
}

// androidMain — Android SQLite driver
// iosMain — Native SQLite driver""",
            )
        }

        item {
            KmpCodeCard(
                title = "4. Shared ViewModel",
                description = "Business logic in shared module",
                code = """// commonMain
class SharedViewModel : ViewModel() {
    private val _state = MutableStateFlow<State>(Idle)
    val state: StateFlow<State> = _state.asStateFlow()

    fun loadData() {
        viewModelScope.launch {
            _state.value = Loading
            _state.value = Success(repository.fetch())
        }
    }
}""",
            )
        }

        item {
            KmpCodeCard(
                title = "5. Compose Multiplatform UI",
                description = "Same Compose code for Android, iOS, Desktop",
                code = """// commonMain — Shared Composable
@Composable
fun UserListScreen(viewModel: SharedViewModel) {
    val state by viewModel.state.collectAsState()

    LazyColumn {
        items(state.users) { user ->
            UserRow(user)
        }
    }
}

// Used identically on all platforms!""",
            )
        }

        item {
            KmpCodeCard(
                title = "6. build.gradle.kts (shared module)",
                description = "Multiplatform plugin configuration",
                code = """kotlin {
    androidTarget()
    iosX64(); iosArm64(); iosSimulatorArm64()
    jvm("desktop")

    sourceSets {
        val commonMain by getting {
            dependencies {
                implementation("io.ktor:ktor-client-core:...")
                implementation("app.cash.sqldelight:runtime:...")
            }
        }
        val androidMain by getting { ... }
        val iosMain by creating { ... }
    }
}""",
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_kmp_getting_started), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.app_kmp_getting_started_steps),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
fun KmpCodeCard(title: String, description: String, code: String) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            ) {
                Text(
                    code,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = Color(0xFFD4D4D4),
                )
            }
        }
    }
}
