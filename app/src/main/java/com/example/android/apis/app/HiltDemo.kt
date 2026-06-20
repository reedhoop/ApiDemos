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
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.automirrored.filled.CompareArrows
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Upgrade
import androidx.compose.material3.Badge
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
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R

/**
 * Demonstrates Hilt - Google's recommended dependency injection framework.
 *
 * This is an INFORMATIONAL demo since adding Hilt requires modifying the
 * Application class and adding the Hilt Gradle plugin, which would affect
 * the entire app. The demo shows code patterns and explains the setup.
 *
 * Key concepts demonstrated:
 * - @HiltAndroidApp and @AndroidEntryPoint
 * - @Module and @InstallIn
 * - @Inject constructor and @Provides
 * - Scope annotations (@Singleton, @ActivityScoped, etc.)
 * - Hilt component hierarchy
 * - Migration from manual DI to Hilt
 */
class HiltDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            HiltDemoScreen(onBack = { finish() })
        }
    }
}

// ── Data Models for Visualization ──────────────────────────────────────

data class HiltAnnotation(
    val name: String,
    val description: String,
    val icon: ImageVector,
    val code: String,
)

data class HiltComponent(
    val name: String,
    val scope: String,
    val lifetime: String,
    val color: Color,
)

private val annotations = listOf(
    HiltAnnotation(
        name = "@HiltAndroidApp",
        description = "Annotates the Application class. Triggers Hilt's code generation and creates the application-level component.",
        icon = Icons.Filled.Extension,
        code = "@HiltAndroidApp\n" +
            "class MyApplication : Application() {\n" +
            "  // Hilt generates the base component here\n" +
            "}",
    ),
    HiltAnnotation(
        name = "@AndroidEntryPoint",
        description = "Marks an Activity, Fragment, View, Service, or BroadcastReceiver for member injection.",
        icon = Icons.Filled.Key,
        code = "@AndroidEntryPoint\n" +
            "class MainActivity : ComponentActivity() {\n" +
            "  @Inject lateinit var analytics: AnalyticsService\n" +
            "  // Hilt injects dependencies after onCreate()\n" +
            "}",
    ),
    HiltAnnotation(
        name = "@Inject constructor",
        description = "Tells Hilt how to create instances of a class. Used on the constructor.",
        icon = Icons.Filled.Info,
        code = "class AnalyticsService @Inject constructor(\n" +
            "  private val logger: Logger\n" +
            ") {\n" +
            "  fun log(event: String) = logger.log(event)\n" +
            "}",
    ),
    HiltAnnotation(
        name = "@Module & @InstallIn",
        description = "A module tells Hilt how to provide instances that can't be constructor-injected (interfaces, external classes).",
        icon = Icons.Filled.Layers,
        code = "@Module\n" +
            "@InstallIn(SingletonComponent::class)\n" +
            "object DatabaseModule {\n" +
            "  @Provides\n" +
            "  fun provideDatabase(\n" +
            "    @ApplicationContext context: Context\n" +
            "  ): AppDatabase = Room.databaseBuilder(\n" +
            "    context, AppDatabase::class.java, \"app.db\"\n" +
            "  ).build()\n" +
            "}",
    ),
    HiltAnnotation(
        name = "@Provides",
        description = "Inside a @Module, tells Hilt how to provide a specific type. Used for complex or third-party objects.",
        icon = Icons.Filled.AccountTree,
        code = "@Provides\n" +
            "@Singleton\n" +
            "fun provideRetrofit(\n" +
            "  okHttpClient: OkHttpClient\n" +
            "): Retrofit = Retrofit.Builder()\n" +
            "  .client(okHttpClient)\n" +
            "  .baseUrl(\"https://api.example.com/\")\n" +
            "  .build()",
    ),
    HiltAnnotation(
        name = "@Binds",
        description = "Inside a @Module, maps an interface to its implementation. More efficient than @Provides for interfaces.",
        icon = Icons.AutoMirrored.Filled.CompareArrows,
        code = "@Module\n" +
            "@InstallIn(SingletonComponent::class)\n" +
            "abstract class RepositoryModule {\n" +
            "  @Binds\n" +
            "  abstract fun bindRepository(\n" +
            "    impl: RepositoryImpl\n" +
            "  ): Repository\n" +
            "}",
    ),
)

private val componentHierarchy = listOf(
    HiltComponent("SingletonComponent", "@Singleton", "Application lifetime", Color(0xFF1565C0)),
    HiltComponent("ActivityRetainedComponent", "@ActivityRetainedScoped", "Across config changes", Color(0xFF2E7D32)),
    HiltComponent("ViewModelComponent", "@ViewModelScoped", "ViewModel lifetime", Color(0xFF6A1B9A)),
    HiltComponent("ActivityComponent", "@ActivityScoped", "Activity lifetime", Color(0xFFEF6C00)),
    HiltComponent("ViewComponent", "@ViewScoped", "View lifetime", Color(0xFFC62828)),
    HiltComponent("FragmentComponent", "@FragmentScoped", "Fragment lifetime", Color(0xFF00838F)),
)

// ── Composable UI ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiltDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_hilt_title)) },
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
            item { HiltOverviewCard() }

            // Info Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                    ),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            Icons.Filled.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.app_hilt_info_banner),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                }
            }

            // Tab Selector
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(stringResource(R.string.app_hilt_tab_annotations), stringResource(R.string.app_hilt_tab_components), stringResource(R.string.app_hilt_tab_migration)).forEachIndexed { index, label ->
                        FilledTonalButton(
                            onClick = { selectedTab = index },
                            colors = if (selectedTab == index) {
                                androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                )
                            } else {
                                androidx.compose.material3.ButtonDefaults.filledTonalButtonColors()
                            },
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            when (selectedTab) {
                0 -> {
                    // Annotations Tab
                    items(annotations.size) { index ->
                        AnnotationCard(annotation = annotations[index])
                    }
                }
                1 -> {
                    // Components Tab
                    item { ComponentHierarchyCard() }
                    items(componentHierarchy.size) { index ->
                        ComponentCard(component = componentHierarchy[index])
                    }
                }
                2 -> {
                    // Migration Tab
                    item { MigrationCard() }
                }
            }

            // Code Reference
            item { HiltCodeReferenceCard() }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

// ── Sub-Composables ────────────────────────────────────────────────────

@Composable
private fun HiltOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_hilt_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_hilt_overview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(stringResource(R.string.app_hilt_badge_dagger))
                InfoBadge(stringResource(R.string.app_hilt_badge_android))
                InfoBadge(stringResource(R.string.app_hilt_badge_compile))
                InfoBadge(stringResource(R.string.app_hilt_badge_viewmodel))
            }
        }
    }
}

@Composable
private fun InfoBadge(label: String) {
    Badge(
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun AnnotationCard(annotation: HiltAnnotation) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(
                            MaterialTheme.colorScheme.primaryContainer,
                            shape = MaterialTheme.shapes.small,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        annotation.icon,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = annotation.name,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                TextButton(onClick = { expanded = !expanded }) {
                    Text(if (expanded) stringResource(R.string.app_hilt_hide_code) else stringResource(R.string.app_hilt_show_code))
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = annotation.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically(),
            ) {
                Column {
                    Spacer(modifier = Modifier.height(8.dp))
                    CodeSnippet(annotation.code)
                }
            }
        }
    }
}

@Composable
private fun ComponentHierarchyCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_hilt_component_hierarchy_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_hilt_component_hierarchy_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ComponentCard(component: HiltComponent) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Color indicator circle
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(component.color),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = component.name.first().toString(),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = component.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = component.scope,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = component.color,
                )
                Text(
                    text = component.lifetime,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MigrationCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_hilt_migration_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Step-by-step migration
            val steps = listOf(
                stringResource(R.string.app_hilt_migration_step_1_title) to stringResource(R.string.app_hilt_migration_step_1_desc),
                stringResource(R.string.app_hilt_migration_step_2_title) to stringResource(R.string.app_hilt_migration_step_2_desc),
                stringResource(R.string.app_hilt_migration_step_3_title) to stringResource(R.string.app_hilt_migration_step_3_desc),
                stringResource(R.string.app_hilt_migration_step_4_title) to stringResource(R.string.app_hilt_migration_step_4_desc),
                stringResource(R.string.app_hilt_migration_step_5_title) to stringResource(R.string.app_hilt_migration_step_5_desc),
                stringResource(R.string.app_hilt_migration_step_6_title) to stringResource(R.string.app_hilt_migration_step_6_desc),
            )
            steps.forEachIndexed { index, (title, desc) ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${index + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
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
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (index < steps.size - 1) {
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Comparison
            Text(
                text = stringResource(R.string.app_hilt_before_vs_after),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// BEFORE: Manual DI\n" +
                    "class MyActivity : Activity() {\n" +
                    "  val repo = Repository(\n" +
                    "    DatabaseFactory.create(context),\n" +
                    "    ApiClientFactory.create()\n" +
                    "  )\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// AFTER: Hilt DI\n" +
                    "@AndroidEntryPoint\n" +
                    "class MyActivity : Activity() {\n" +
                    "  @Inject lateinit var repo: Repository\n" +
                    "  // Hilt provides all dependencies automatically\n" +
                    "}",
            )
        }
    }
}

@Composable
private fun HiltCodeReferenceCard() {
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
                "// build.gradle (project level)\n" +
                    "classpath 'com.google.dagger:hilt-android-gradle-plugin:2.51.1'\n" +
                    "\n" +
                    "// build.gradle (app level)\n" +
                    "plugins {\n" +
                    "  id 'com.google.dagger.hilt.android'\n" +
                    "  id 'kotlin-kapt'\n" +
                    "}\n" +
                    "dependencies {\n" +
                    "  implementation 'com.google.dagger:hilt-android:2.51.1'\n" +
                    "  kapt 'com.google.dagger:hilt-compiler:2.51.1'\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Application class\n" +
                    "@HiltAndroidApp\n" +
                    "class MyApp : Application()\n" +
                    "\n" +
                    "// AndroidManifest.xml\n" +
                    "<application android:name=\".MyApp\" ...>",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Module providing dependencies\n" +
                    "@Module\n" +
                    "@InstallIn(SingletonComponent::class)\n" +
                    "object AppModule {\n" +
                    "  @Provides @Singleton\n" +
                    "  fun provideOkHttpClient(): OkHttpClient =\n" +
                    "    OkHttpClient.Builder()\n" +
                    "      .addInterceptor(LoggingInterceptor())\n" +
                    "      .build()\n" +
                    "\n" +
                    "  @Provides @Singleton\n" +
                    "  fun provideRetrofit(client: OkHttpClient): Retrofit =\n" +
                    "    Retrofit.Builder()\n" +
                    "      .client(client)\n" +
                    "      .baseUrl(BASE_URL)\n" +
                    "      .addConverterFactory(GsonConverterFactory.create())\n" +
                    "      .build()\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// ViewModel with Hilt\n" +
                    "@HiltViewModel\n" +
                    "class MyViewModel @Inject constructor(\n" +
                    "  private val repository: Repository\n" +
                    ") : ViewModel() {\n" +
                    "  val data = repository.getData()\n" +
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
