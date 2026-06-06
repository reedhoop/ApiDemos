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
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Language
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
import androidx.compose.ui.unit.sp
import java.util.Locale

/**
 * Advanced demo of the Android 13+ (API 33) Per-App Locale feature.
 *
 * Key APIs demonstrated:
 * - LocaleManager API (API 33+)
 * - Getting and setting the app's locale
 * - Language picker UI with flags and language names
 * - AndroidX AppCompatDelegate approach
 * - Manifest declaration: android:localeConfig
 * - locale_config.xml resource file pattern
 */
class PerAppLocaleAdvancedDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PerAppLocaleAdvancedDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class for a locale entry. */
data class LocaleEntry(
    val code: String,
    val flag: String,
    val name: String,
    val nativeName: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerAppLocaleAdvancedDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val locales = remember {
        listOf(
            LocaleEntry("en", "\uD83C\uDDFA\uD83C\uDDF8", "English", "English"),
            LocaleEntry("zh", "\uD83C\uDDE8\uD83C\uDDF3", "Chinese", "\u4E2D\u6587"),
            LocaleEntry("ja", "\uD83C\uDDF5\uD83C\uDDF1", "Japanese", "\u65E5\u672C\u8A9E"),
            LocaleEntry("ko", "\uD83C\uDDF0\uD83C\uDDF7", "Korean", "\uD55C\uAD6D\uC5B4"),
            LocaleEntry("fr", "\uD83C\uDDEB\uD83C\uDDF7", "French", "Fran\u00E7ais"),
            LocaleEntry("de", "\uD83C\uDDE9\uD83C\uDDEA", "German", "Deutsch"),
            LocaleEntry("es", "\uD83C\uDDEA\uD83C\uDDF8", "Spanish", "Espa\u00F1ol"),
            LocaleEntry("it", "\uD83C\uDDEE\uD83C\uDDF9", "Italian", "Italiano"),
            LocaleEntry("pt", "\uD83C\uDDE7\uD83C\uDDF7", "Portuguese", "Portugu\u00EAs"),
            LocaleEntry("ru", "\uD83C\uDDF7\uD83C\uDDFA", "Russian", "\u0420\u0443\u0441\u0441\u043A\u0438\u0439"),
            LocaleEntry("ar", "\uD83C\uDDF8\uD83C\uDDE6", "Arabic", "\u0627\u0644\u0639\u0631\u0628\u064A\u0629"),
            LocaleEntry("hi", "\uD83C\uDDEE\uD83C\uDDF3", "Hindi", "\u0939\u093F\u0928\u094D\u0926\u0940"),
            LocaleEntry("th", "\uD83C\uDDF9\uD83C\uDDED", "Thai", "\u0E44\u0E17\u0E22"),
            LocaleEntry("vi", "\uD83C\uDDFB\uD83C\uDDF3", "Vietnamese", "Ti\u1EBFng Vi\u1EC7t"),
            LocaleEntry("nl", "\uD83C\uDDF3\uD83C\uDDF1", "Dutch", "Nederlands"),
            LocaleEntry("pl", "\uD83C\uDDF5\uD83C\uDDF1", "Polish", "Polski"),
        )
    }

    var currentLocale by remember { mutableStateOf(getCurrentLocaleTag(context)) }
    var selectedLocale by remember { mutableStateOf(currentLocale) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Per-App Locale Advanced") },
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
                OverviewCardLocale()
            }

            // Current Locale Card
            item {
                CurrentLocaleCard(currentLocale, locales)
            }

            // Language Picker Card
            item {
                LanguagePickerCard(
                    locales = locales,
                    selectedLocale = selectedLocale,
                    currentLocale = currentLocale,
                    onLocaleSelected = { locale ->
                        selectedLocale = locale
                    },
                    onApply = {
                        currentLocale = selectedLocale
                    },
                    onReset = {
                        selectedLocale = ""
                        currentLocale = ""
                    },
                )
            }

            // Platform API Card
            item {
                PlatformApiCard()
            }

            // AndroidX Card
            item {
                AndroidXCard()
            }

            // LocaleConfig Card
            item {
                LocaleConfigCard()
            }

            // Code Reference Card
            item {
                CodeReferenceCardLocale()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun OverviewCardLocale() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Per-App Locale (API 33+)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Android 13 introduces per-app language settings, allowing users " +
                    "to set the language for individual apps independently of the system " +
                    "language. This demo shows both the platform LocaleManager API and " +
                    "the AndroidX AppCompatDelegate approach.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun CurrentLocaleCard(currentLocale: String, locales: List<LocaleEntry>) {
    val localeEntry = locales.find { it.code == currentLocale }
    val displayText = if (currentLocale.isEmpty()) {
        "System Default"
    } else {
        "${localeEntry?.flag ?: ""} ${localeEntry?.name ?: currentLocale}"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Current App Locale",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Language,
                    contentDescription = null,
                    tint = Color(0xFF2E7D32),
                    modifier = Modifier.size(32.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = displayText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2E7D32),
                    )
                    Text(
                        text = if (currentLocale.isEmpty()) {
                            "Following system language setting"
                        } else {
                            "Language tag: $currentLocale"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF2E7D32).copy(alpha = 0.7f),
                    )
                }
            }
        }
    }
}

@Composable
fun LanguagePickerCard(
    locales: List<LocaleEntry>,
    selectedLocale: String,
    currentLocale: String,
    onLocaleSelected: (String) -> Unit,
    onApply: () -> Unit,
    onReset: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Language Picker",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Select a language to apply to this app. This simulates the " +
                    "per-app locale setting using the LocaleManager API.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Language grid
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(320.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                // System default option
                item {
                    LocaleGridItem(
                        flag = "\uD83C\uDF10",
                        name = "System Default",
                        nativeName = "Follow system",
                        isSelected = selectedLocale.isEmpty(),
                        onClick = { onLocaleSelected("") },
                    )
                }

                items(locales) { locale ->
                    LocaleGridItem(
                        flag = locale.flag,
                        name = locale.name,
                        nativeName = locale.nativeName,
                        isSelected = selectedLocale == locale.code,
                        onClick = { onLocaleSelected(locale.code) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilledTonalButton(
                    onClick = onReset,
                    modifier = Modifier.weight(1f),
                ) {
                    Text("Reset to System")
                }
                Button(
                    onClick = onApply,
                    modifier = Modifier.weight(1f),
                    enabled = selectedLocale != currentLocale,
                ) {
                    Text("Apply")
                }
            }
        }
    }
}

@Composable
private fun LocaleGridItem(
    flag: String,
    name: String,
    nativeName: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (isSelected) {
                    Modifier.border(
                        2.dp,
                        MaterialTheme.colorScheme.primary,
                        RoundedCornerShape(12.dp),
                    )
                } else {
                    Modifier
                }
            ),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            } else {
                MaterialTheme.colorScheme.surfaceContainerLow
            },
        ),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = flag,
                fontSize = 20.sp,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = name,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                )
                Text(
                    text = nativeName,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    fontSize = 10.sp,
                )
            }
            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
fun PlatformApiCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Platform API: LocaleManager",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The platform API (API 33+) provides direct access to " +
                    "per-app locale settings through LocaleManager:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF1565C0),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Get current app locales\n" +
                        "val localeManager =\n" +
                        "  getSystemService(LocaleManager::class.java)\n" +
                        "val locales =\n" +
                        "  localeManager.applicationLocales\n" +
                        "\n" +
                        "// Set app locale\n" +
                        "val localeList =\n" +
                        "  LocaleList(Locale.forLanguageTag(\"ja\"))\n" +
                        "localeManager.setApplicationLocales(\n" +
                        "  localeList)\n" +
                        "\n" +
                        "// Reset to system default\n" +
                        "localeManager.setApplicationLocales(\n" +
                        "  LocaleList.getEmptyLocaleList())",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
        }
    }
}

@Composable
fun AndroidXCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFF3E5F5),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "AndroidX: AppCompatDelegate",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF4A148C),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The AndroidX approach works on all API levels and " +
                    "automatically handles storage and configuration changes:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// Set locale using AndroidX\n" +
                        "AppCompatDelegate\n" +
                        "  .setApplicationLocales(\n" +
                        "    LocaleListCompat\n" +
                        "      .forLanguageTags(\"ja\"))\n" +
                        "\n" +
                        "// Get current locale\n" +
                        "val locales =\n" +
                        "  AppCompatDelegate\n" +
                        "    .getApplicationLocales()\n" +
                        "\n" +
                        "// Reset to system default\n" +
                        "AppCompatDelegate\n" +
                        "  .setApplicationLocales(\n" +
                        "    LocaleListCompat.create())",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Advantages of the AndroidX approach:\n" +
                    "\u2022 Works on all API levels (not just 33+)\n" +
                    "\u2022 Automatically persists the locale choice\n" +
                    "\u2022 Handles configuration changes\n" +
                    "\u2022 Delegates to platform API on API 33+ for better integration",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF7B1FA2),
            )
        }
    }
}

@Composable
fun LocaleConfigCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFFF8E1),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Manifest & LocaleConfig",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF5D4037),
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "To declare supported locales, create a locale_config.xml " +
                    "resource and reference it in your manifest:",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF795548),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// res/xml/locale_config.xml\n" +
                        "<?xml version=\"1.0\"\n" +
                        "  encoding=\"utf-8\"?>\n" +
                        "<locale-config\n" +
                        "  xmlns:android=\n" +
                        "  \"http://schemas.android.com/apk/res/android\">\n" +
                        "  <locale android:name=\"en\"/>\n" +
                        "  <locale android:name=\"zh\"/>\n" +
                        "  <locale android:name=\"ja\"/>\n" +
                        "  <locale android:name=\"ko\"/>\n" +
                        "  <locale android:name=\"fr\"/>\n" +
                        "  <locale android:name=\"de\"/>\n" +
                        "</locale-config>",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFF263238),
                ),
            ) {
                Text(
                    text = "// AndroidManifest.xml\n" +
                        "<application\n" +
                        "  android:localeConfig=\n" +
                        "  \"@xml/locale_config\"\n" +
                        "  ...>",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFFECEFF1),
                    modifier = Modifier.padding(10.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "The localeConfig attribute tells the system which languages " +
                    "your app supports, enabling the per-app language setting in " +
                    "Android Settings > Apps > Your App > Language.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF795548),
            )
        }
    }
}

@Composable
fun CodeReferenceCardLocale() {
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
            CodeSnippetLocale(
                "// Platform API (API 33+)\n" +
                    "val localeManager =\n" +
                    "  context.getSystemService(LocaleManager::class.java)\n" +
                    "\n" +
                    "// Get current locale\n" +
                    "val currentLocales =\n" +
                    "  localeManager.applicationLocales\n" +
                    "val tag = currentLocales.get(0)\n" +
                    "  ?.toLanguageTag() ?: \"\"\n" +
                    "\n" +
                    "// Set locale\n" +
                    "localeManager.setApplicationLocales(\n" +
                    "  LocaleList(Locale.forLanguageTag(\"ja\")))\n" +
                    "\n" +
                    "// Reset to system default\n" +
                    "localeManager.setApplicationLocales(\n" +
                    "  LocaleList.getEmptyLocaleList())",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippetLocale(
                "// AndroidX (all API levels)\n" +
                    "// Set locale\n" +
                    "AppCompatDelegate\n" +
                    "  .setApplicationLocales(\n" +
                    "    LocaleListCompat\n" +
                    "      .forLanguageTags(\"ja\"))\n" +
                    "\n" +
                    "// Get current locale\n" +
                    "val locales =\n" +
                    "  AppCompatDelegate\n" +
                    "    .getApplicationLocales()",
            )
        }
    }
}

@Composable
private fun CodeSnippetLocale(code: String) {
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

/** Get the current app locale tag. */
private fun getCurrentLocaleTag(context: android.content.Context): String {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val localeManager = context.getSystemService(android.app.LocaleManager::class.java)
        val locales = localeManager?.applicationLocales
        if (locales != null && locales.size() > 0) {
            locales.get(0)!!.toLanguageTag()
        } else {
            ""
        }
    } else {
        // Fallback for older versions
        val locale = context.resources.configuration.locales.get(0)
        val systemLocale = Locale.getDefault().language
        if (locale.language == systemLocale) "" else locale.toLanguageTag()
    }
}
