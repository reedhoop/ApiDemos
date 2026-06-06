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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Demonstrates MVVM architecture with StateFlow.
 *
 * Realistic scenario: A "Weather App" showing MVVM architecture with StateFlow.
 *
 * Key concepts demonstrated:
 * - Model-View-ViewModel (MVVM) pattern
 * - [StateFlow] for reactive state management
 * - [collectAsStateWithLifecycle] for lifecycle-aware state observation
 * - Sealed class for representing UI states (Loading, Success, Error)
 * - Data flow: Repository → ViewModel → StateFlow → Compose UI
 */
class MvvmStateFlowDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            MvvmStateFlowDemoScreen(onBack = { finish() })
        }
    }
}

// ── UI State (Sealed Class) ────────────────────────────────────────────

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Success(
        val city: String,
        val temperature: Int,
        val condition: String,
        val humidity: Int,
        val windSpeed: Int,
        val feelsLike: Int,
        val forecast: List<DayForecast>,
    ) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
}

data class DayForecast(
    val day: String,
    val high: Int,
    val low: Int,
    val condition: String,
)

// ── Model: Repository ──────────────────────────────────────────────────

class WeatherRepository {
    private val cities = mapOf(
        "San Francisco" to Pair(18, "Partly Cloudy"),
        "New York" to Pair(24, "Sunny"),
        "London" to Pair(14, "Rainy"),
        "Tokyo" to Pair(28, "Clear"),
        "Sydney" to Pair(22, "Windy"),
        "Paris" to Pair(20, "Overcast"),
        "Berlin" to Pair(16, "Cloudy"),
        "Dubai" to Pair(38, "Sunny"),
    )

    private val forecastTemplates = listOf("Sunny", "Cloudy", "Rainy", "Partly Cloudy", "Clear", "Windy")

    suspend fun getWeather(city: String): WeatherUiState {
        delay(800 + Random.nextLong(600)) // Simulate network delay
        val base = cities[city]
        return if (base != null) {
            val tempVariation = Random.nextInt(-3, 4)
            val temp = base.first + tempVariation
            WeatherUiState.Success(
                city = city,
                temperature = temp,
                condition = base.second,
                humidity = Random.nextInt(30, 90),
                windSpeed = Random.nextInt(5, 35),
                feelsLike = temp + Random.nextInt(-3, 4),
                forecast = listOf("Mon", "Tue", "Wed", "Thu", "Fri").map { day ->
                    DayForecast(
                        day = day,
                        high = temp + Random.nextInt(0, 5),
                        low = temp - Random.nextInt(3, 8),
                        condition = forecastTemplates.random(),
                    )
                },
            )
        } else {
            WeatherUiState.Error("City not found: $city")
        }
    }
}

// ── ViewModel ──────────────────────────────────────────────────────────

class WeatherViewModel : ViewModel() {
    private val repository = WeatherRepository()

    private val _uiState = MutableStateFlow<WeatherUiState>(WeatherUiState.Loading)
    val uiState: StateFlow<WeatherUiState> = _uiState.asStateFlow()

    private var currentCity = "San Francisco"

    init {
        loadWeather(currentCity)
    }

    fun loadWeather(city: String) {
        currentCity = city
        viewModelScope.launch {
            _uiState.value = WeatherUiState.Loading
            _uiState.value = repository.getWeather(city)
        }
    }

    fun refresh() {
        loadWeather(currentCity)
    }
}

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MvvmStateFlowDemoScreen(onBack: () -> Unit) {
    val viewModel = remember { WeatherViewModel() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("MVVM + StateFlow") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Filled.Refresh, contentDescription = "Refresh")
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Architecture explanation
            item {
                ArchitectureExplanationCard()
            }

            // City selector
            item {
                CitySelectorCard(
                    onCitySelected = { viewModel.loadWeather(it) },
                )
            }

            // Weather display based on state
            item {
                AnimatedContent(
                    targetState = uiState,
                    label = "weather_state",
                ) { state ->
                    when (state) {
                        is WeatherUiState.Loading -> LoadingCard()
                        is WeatherUiState.Success -> WeatherSuccessCard(state)
                        is WeatherUiState.Error -> ErrorCard(state.message) {
                            viewModel.refresh()
                        }
                    }
                }
            }

            // Data flow diagram
            item {
                MvvmDataFlowCard()
            }

            // Code reference
            item {
                MvvmCodeReferenceCard()
            }

            // Architecture comparison
            item {
                ArchitectureComparisonCard()
            }
        }
    }
}

// ── Architecture Explanation ───────────────────────────────────────────

@Composable
fun ArchitectureExplanationCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("MVVM Architecture", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))
            ArchitectureRow("Model", "Data layer: Repository, API, Database", Color(0xFF4CAF50))
            ArchitectureRow("ViewModel", "Business logic, state management with StateFlow", Color(0xFF2196F3))
            ArchitectureRow("View", "Compose UI that observes state via collectAsStateWithLifecycle", Color(0xFFFF9800))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "This demo simulates a Weather App using MVVM:\n" +
                "• Repository fetches weather data (simulated)\n" +
                "• ViewModel manages UI state via StateFlow\n" +
                "• Compose UI observes and reacts to state changes",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ArchitectureRow(label: String, description: String, color: Color) {
    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

// ── City Selector ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CitySelectorCard(onCitySelected: (String) -> Unit) {
    val cities = listOf("San Francisco", "New York", "London", "Tokyo", "Sydney", "Paris", "Berlin", "Dubai")
    var expanded by remember { mutableStateOf(false) }
    var selectedCity by remember { mutableStateOf("San Francisco") }

    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Select City", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
            ) {
                OutlinedTextField(
                    value = selectedCity,
                    onValueChange = {},
                    readOnly = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryNotEditable).fillMaxWidth(),
                )
                ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                    cities.forEach { city ->
                        DropdownMenuItem(
                            text = { Text(city) },
                            onClick = {
                                selectedCity = city
                                expanded = false
                                onCitySelected(city)
                            },
                        )
                    }
                }
            }
        }
    }
}

// ── Loading State ──────────────────────────────────────────────────────

@Composable
fun LoadingCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier.fillMaxWidth().padding(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(12.dp))
                Text("Loading weather data...", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// ── Success State ──────────────────────────────────────────────────────

@Composable
fun WeatherSuccessCard(state: WeatherUiState.Success) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationCity, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(state.city, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                WeatherMetric(Icons.Filled.Thermostat, "${state.temperature}°C", "Temperature")
                WeatherMetric(Icons.Filled.WaterDrop, "${state.humidity}%", "Humidity")
                WeatherMetric(Icons.Filled.Refresh, "${state.windSpeed} km/h", "Wind")
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
            ) {
                Text("Condition: ", style = MaterialTheme.typography.bodyLarge)
                Text(state.condition, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
                Text("  •  Feels like ${state.feelsLike}°C", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text("5-Day Forecast", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            state.forecast.forEach { day ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(day.day, modifier = Modifier.width(40.dp), style = MaterialTheme.typography.bodySmall)
                    Text(day.condition, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("${day.high}°/${day.low}°", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
fun WeatherMetric(icon: ImageVector, value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── Error State ────────────────────────────────────────────────────────

@Composable
fun ErrorCard(message: String, onRetry: () -> Unit) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(24.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(Icons.Filled.Error, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text("Error", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
            Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(12.dp))
            Button(onClick = onRetry) {
                Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry")
            }
        }
    }
}

// ── Data Flow Diagram ──────────────────────────────────────────────────

@Composable
fun MvvmDataFlowCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Data Flow in MVVM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))

            MvvmFlowStep("Repository", "Fetches data from API/DB", Color(0xFF4CAF50))
            MvvmFlowArrow()
            MvvmFlowStep("ViewModel", "Transforms data → StateFlow", Color(0xFF2196F3))
            MvvmFlowArrow()
            MvvmFlowStep("Compose UI", "Observes StateFlow → Renders", Color(0xFFFF9800))
            MvvmFlowArrow()
            MvvmFlowStep("User Action", "Calls ViewModel method", Color(0xFF9C27B0))
            MvvmFlowArrow()
            MvvmFlowStep("ViewModel", "Updates StateFlow", Color(0xFF2196F3))

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "The UI never directly modifies data. It always goes through the ViewModel,\n" +
                "ensuring unidirectional data flow and testability.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun MvvmFlowStep(label: String, description: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.15f)),
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun MvvmFlowArrow() {
    Text("  ↓", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
}

// ── Code Reference ─────────────────────────────────────────────────────

@Composable
fun MvvmCodeReferenceCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("MVVM Pattern Code", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            CodeBlock(
                title = "ViewModel",
                code = """class WeatherViewModel : ViewModel() {
    private val _uiState =
        MutableStateFlow<UiState>(UiState.Loading)
    val uiState: StateFlow<UiState> =
        _uiState.asStateFlow()

    fun loadWeather(city: String) {
        viewModelScope.launch {
            _uiState.value = UiState.Loading
            _uiState.value = repo.getWeather(city)
        }
    }
}""",
            )

            Spacer(modifier = Modifier.height(8.dp))

            CodeBlock(
                title = "Compose UI",
                code = """@Composable
fun WeatherScreen(viewModel: WeatherViewModel) {
    val uiState by viewModel.uiState
        .collectAsStateWithLifecycle()

    when (uiState) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Success -> WeatherDisplay(
            data = (uiState as UiState.Success).data
        )
        is UiState.Error -> ErrorScreen(
            message = (uiState as UiState.Error).message
        )
    }
}""",
            )

            Spacer(modifier = Modifier.height(8.dp))

            CodeBlock(
                title = "Sealed Class State",
                code = """sealed interface UiState {
    data object Loading : UiState
    data class Success(
        val city: String,
        val temperature: Int,
        val condition: String
    ) : UiState
    data class Error(
        val message: String
    ) : UiState
}""",
            )
        }
    }
}

@Composable
fun CodeBlock(title: String, code: String) {
    Column {
        Text(title, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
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

// ── Architecture Comparison ────────────────────────────────────────────

@Composable
fun ArchitectureComparisonCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("MVC vs MVP vs MVVM", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(8.dp))

            ComparisonRow2("MVC", "Controller handles input, updates Model, View renders", "Tightly coupled, hard to test", Color(0xFFF44336))
            ComparisonRow2("MVP", "Presenter mediates between View interface and Model", "View interface boilerplate", Color(0xFFFF9800))
            ComparisonRow2("MVVM", "ViewModel exposes state, View observes reactively", "Best testability, Compose-friendly", Color(0xFF4CAF50))

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "MVVM is the recommended pattern for Jetpack Compose:\n" +
                "• ViewModel survives configuration changes\n" +
                "• StateFlow provides reactive state updates\n" +
                "• Compose naturally observes state changes\n" +
                "• Easy to unit test ViewModel in isolation",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun ComparisonRow2(name: String, description: String, tradeoff: String, color: Color) {
    Card(
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.08f)),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.2f)),
                ) {
                    Text(
                        name,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = color,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(description, style = MaterialTheme.typography.bodySmall)
            Text("Trade-off: $tradeoff", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
        }
    }
}
