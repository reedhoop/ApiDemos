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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.automirrored.filled.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * Demonstrates Kotlin Flow, StateFlow, SharedFlow, and Channel APIs.
 *
 * Realistic scenario: A "Stock Monitor" app showing real-time data streams.
 *
 * Key APIs demonstrated:
 * - [Flow] builder and collection
 * - [StateFlow] for state holding
 * - [SharedFlow] for event broadcasting
 * - [Channel] for point-to-point communication
 * - Flow operators: map, filter, debounce, distinctUntilChanged, combine
 */
@OptIn(kotlinx.coroutines.FlowPreview::class)
class KotlinFlowDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val stockMonitor = StockMonitor()

        setContent {
            KotlinFlowDemoScreen(
                onBack = { finish() },
                stockMonitor = stockMonitor,
            )
        }
    }
}

// ── Data Models ─────────────────────────────────────────────────────────

data class StockPrice(
    val symbol: String,
    val price: Double,
    val previousPrice: Double,
    val change: Double,
) {
    val isUp: Boolean get() = change >= 0
    val changePercent: Double get() = if (previousPrice > 0) change / previousPrice * 100 else 0.0
}

data class ChatMessage(val sender: String, val text: String, val timestamp: Long)

// ── Stock Monitor (simulated) ──────────────────────────────────────────

class StockMonitor {
    private val stocks = mapOf(
        "AAPL" to 189.50,
        "GOOGL" to 141.80,
        "MSFT" to 378.90,
    )

    private val _stockPrices = MutableStateFlow(
        stocks.map { (symbol, price) ->
            StockPrice(symbol, price, price, 0.0)
        }
    )
    val stockPrices: StateFlow<List<StockPrice>> = _stockPrices.asStateFlow()

    private val _chatMessages = MutableSharedFlow<ChatMessage>()
    val chatMessages: SharedFlow<ChatMessage> = _chatMessages.asSharedFlow()

    private var updateJob: Job? = null

    fun startUpdates(scope: CoroutineScope) {
        updateJob?.cancel()
        updateJob = scope.launch(Dispatchers.Default) {
            while (true) {
                delay(Random.nextLong(1000, 2000))
                val current = _stockPrices.value
                _stockPrices.value = current.map { stock ->
                    val changePercent = Random.nextDouble(-0.03, 0.03)
                    val newPrice = stock.price * (1 + changePercent)
                    val change = newPrice - stock.price
                    stock.copy(
                        previousPrice = stock.price,
                        price = ((newPrice * 100).toInt() / 100.0),
                        change = ((change * 100).toInt() / 100.0),
                    )
                }
            }
        }
    }

    fun stopUpdates() {
        updateJob?.cancel()
        updateJob = null
    }

    suspend fun sendChatMessage(sender: String, text: String) {
        _chatMessages.emit(ChatMessage(sender, text, System.currentTimeMillis()))
    }

    fun portfolioTotal(): Flow<Double> = _stockPrices.map { prices ->
        ((prices.sumOf { it.price } * 100).toInt() / 100.0)
    }
}

// ── Main Screen ─────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KotlinFlowDemoScreen(
    onBack: () -> Unit,
    stockMonitor: StockMonitor,
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Kotlin Flow") },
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

            item { FlowOverviewCard() }
            item { FlowVsLiveDataCard() }
            item { FlowBasicsCard() }
            item { StockMonitorCard(stockMonitor) }
            item { StateFlowCard(stockMonitor) }
            item { SharedFlowCard(stockMonitor) }
            item { ChannelCard() }
            item { FlowOperatorsCard(stockMonitor) }
            item { ColdVsHotCard() }
            item { FlowCodeReferenceCard() }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

// ── 1. Overview ─────────────────────────────────────────────────────────

@Composable
private fun FlowOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ShowChart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "Kotlin Flow",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Flow is a cold stream that emits values sequentially. " +
                    "It is built on top of Kotlin coroutines and provides a " +
                    "reactive way to handle asynchronous data streams.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "\u2022 Cold stream \u2014 lazy, starts on collection\n" +
                    "\u2022 Sequential \u2014 values emitted one at a time\n" +
                    "\u2022 Coroutine-based \u2014 structured concurrency\n" +
                    "\u2022 Rich operators \u2014 map, filter, combine, etc.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun FlowVsLiveDataCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Flow vs LiveData vs RxJava",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            ComparisonRow("Type", "Cold stream", "Hot, lifecycle-aware", "Hot, backpressure-aware")
            ComparisonRow("Coroutines", "First-class", "Limited", "Separate (RxJava)")
            ComparisonRow("Operators", "Rich (map, filter...)", "Limited (map, switchMap)", "Very rich")
            ComparisonRow("Lifecycle", "Manual (repeatOnLifecycle)", "Auto lifecycle-aware", "Manual dispose")
            ComparisonRow("Backpressure", "Suspending (natural)", "None", "Explicit strategies")
            ComparisonRow("Learning", "Easy (Kotlin native)", "Easy (Android native)", "Steep (Java)")
        }
    }
}

@Composable
private fun ComparisonRow(feature: String, flow: String, livedata: String, rxjava: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
    ) {
        Text(
            text = feature,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = FontWeight.SemiBold,
        )
        Text(
            text = "  Flow: $flow",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF2E7D32),
        )
        Text(
            text = "  LiveData: $livedata",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF1565C0),
        )
        Text(
            text = "  RxJava: $rxjava",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF6A1B9A),
        )
    }
}

// ── 2. Flow Basics ──────────────────────────────────────────────────────

@Composable
private fun FlowBasicsCard() {
    var collectedValues by remember { mutableStateOf(listOf<Int>()) }
    var isCollecting by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "1. Flow Basics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Create a simple flow with the flow{} builder and collect " +
                    "its values. Flow is cold \u2014 it only runs when collected.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    if (!isCollecting) {
                        isCollecting = true
                        collectedValues = emptyList()
                        scope.launch {
                            val simpleFlow = flow {
                                for (i in 1..5) {
                                    delay(500)
                                    emit(i)
                                }
                            }
                            simpleFlow.collect { value ->
                                collectedValues = collectedValues + value
                            }
                            isCollecting = false
                        }
                    }
                },
                enabled = !isCollecting,
            ) {
                Text(if (isCollecting) "Collecting..." else "Collect Flow")
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (collectedValues.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    collectedValues.forEach { value ->
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "$value",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "val simpleFlow = flow {\n" +
                    "    for (i in 1..5) {\n" +
                    "        delay(500) // simulate work\n" +
                    "        emit(i)\n" +
                    "    }\n" +
                    "}\n\n" +
                    "// Collect the flow\n" +
                    "simpleFlow.collect { value ->\n" +
                    "    println(value) // 1, 2, 3, 4, 5\n" +
                    "}",
            )
        }
    }
}

// ── 3. Stock Monitor (StateFlow) ────────────────────────────────────────

@Composable
private fun StockMonitorCard(stockMonitor: StockMonitor) {
    val scope = rememberCoroutineScope()
    var isRunning by remember { mutableStateOf(false) }
    val stockPrices by stockMonitor.stockPrices.collectAsState()
    val portfolioTotal by stockMonitor.portfolioTotal().collectAsState(initial = 0.0)

    // Auto-start/stop
    DisposableEffect(isRunning) {
        if (isRunning) {
            stockMonitor.startUpdates(scope)
        } else {
            stockMonitor.stopUpdates()
        }
        onDispose { stockMonitor.stopUpdates() }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Stock Monitor (StateFlow)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                FilledTonalButton(
                    onClick = { isRunning = !isRunning },
                ) {
                    Text(if (isRunning) "Stop" else "Start")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "StateFlow holds a single up-to-date value. All collectors " +
                    "receive the current value and subsequent updates.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Portfolio total
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                ),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Portfolio Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "$${String.format("%.2f", portfolioTotal)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Stock list
            stockPrices.forEach { stock ->
                StockPriceRow(stock)
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "class StockMonitor {\n" +
                    "    private val _prices = MutableStateFlow(\n" +
                    "        initialPrices\n" +
                    "    )\n" +
                    "    val prices: StateFlow<List<StockPrice>> =\n" +
                    "        _prices.asStateFlow()\n" +
                    "}\n\n" +
                    "// In Compose:\n" +
                    "val prices by monitor.prices\n" +
                    "    .collectAsState()",
            )
        }
    }
}

@Composable
private fun StockPriceRow(stock: StockPrice) {
    val changeColor = if (stock.isUp) Color(0xFF2E7D32) else Color(0xFFC62828)
    val arrowIcon = if (stock.isUp) Icons.Default.ArrowDropUp else Icons.Default.ArrowDropDown

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Symbol
            Text(
                text = stock.symbol,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            )
            // Price
            Text(
                text = "$${String.format("%.2f", stock.price)}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            // Change
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = arrowIcon,
                    contentDescription = null,
                    tint = changeColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "${if (stock.isUp) "+" else ""}${String.format("%.2f", stock.change)} " +
                        "(${String.format("%.2f", stock.changePercent)}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = changeColor,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}

// ── 3. StateFlow ────────────────────────────────────────────────────────

@Composable
private fun StateFlowCard(stockMonitor: StockMonitor) {
    val stockPrices by stockMonitor.stockPrices.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "3. StateFlow",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "StateFlow is a hot flow that always has a value. New collectors " +
                    "receive the current value immediately, then subsequent updates. " +
                    "It is ideal for state management in ViewModels.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Show current state
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Current StateFlow value:",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    stockPrices.forEach { stock ->
                        Text(
                            text = "${stock.symbol}: \$${String.format("%.2f", stock.price)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "class MyViewModel : ViewModel() {\n" +
                    "    private val _state =\n" +
                    "        MutableStateFlow(MyState())\n" +
                    "    val state: StateFlow<MyState> =\n" +
                    "        _state.asStateFlow()\n" +
                    "}\n\n" +
                    "// In Compose:\n" +
                    "val state by viewModel.state\n" +
                    "    .collectAsState()",
            )
        }
    }
}

// ── 4. SharedFlow ───────────────────────────────────────────────────────

@Composable
private fun SharedFlowCard(stockMonitor: StockMonitor) {
    val scope = rememberCoroutineScope()
    val messages = remember { mutableListOf<ChatMessage>() }
    var messageText by remember { mutableStateOf("") }
    var collectorCount by remember { mutableIntStateOf(0) }

    // Collect shared flow messages
    LaunchedEffect(Unit) {
        stockMonitor.chatMessages.collect { message ->
            messages.add(message)
            if (messages.size > 20) messages.removeAt(0)
            collectorCount++
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "4. SharedFlow \u2014 Broadcast Events",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "SharedFlow is a hot stream that broadcasts values to ALL " +
                    "collectors. Like a chat room where everyone sees the same messages.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Chat area
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(8.dp),
                    verticalArrangement = Arrangement.Bottom,
                ) {
                    if (messages.isEmpty()) {
                        Text(
                            text = "No messages yet. Send one below!",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        messages.takeLast(4).forEach { msg ->
                            Text(
                                text = "${msg.sender}: ${msg.text}",
                                style = MaterialTheme.typography.bodySmall,
                                modifier = Modifier.padding(vertical = 1.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    placeholder = { Text("Message...") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                )
                Button(
                    onClick = {
                        if (messageText.isNotBlank()) {
                            val text = messageText
                            messageText = ""
                            scope.launch {
                                stockMonitor.sendChatMessage("User", text)
                            }
                        }
                    },
                ) {
                    Text("Send")
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Messages received: $collectorCount",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "private val _messages =\n" +
                    "    MutableSharedFlow<ChatMessage>()\n" +
                    "val messages: SharedFlow<ChatMessage> =\n" +
                    "    _messages.asSharedFlow()\n\n" +
                    "// Emit (suspend)\n" +
                    "_messages.emit(ChatMessage(...))\n\n" +
                    "// Collect\n" +
                    "messages.collect { msg -> ... }",
            )
        }
    }
}

// ── 5. Channel ──────────────────────────────────────────────────────────

@Composable
private fun ChannelCard() {
    var producedCount by remember { mutableIntStateOf(0) }
    var consumedCount by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val channel = remember { kotlinx.coroutines.channels.Channel<Int>() }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "5. Channel \u2014 Point-to-Point",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Channel provides point-to-point communication. Each element " +
                    "is delivered to ONE consumer only (producer-consumer pattern).",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                // Producer
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Producer",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$producedCount",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(onClick = {
                        scope.launch {
                            producedCount++
                            channel.send(producedCount)
                        }
                    }) {
                        Text("Send", fontSize = 12.sp)
                    }
                }

                // Arrow
                Text(
                    text = "\u2192",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(top = 16.dp),
                )

                // Consumer
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "Consumer",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.tertiaryContainer, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "$consumedCount",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(onClick = {
                        scope.launch {
                            val received = channel.tryReceive().getOrNull()
                            if (received != null) consumedCount++
                        }
                    }) {
                        Text("Receive", fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "val channel = Channel<Int>()\n\n" +
                    "// Producer\n" +
                    "channel.send(value)\n\n" +
                    "// Consumer\n" +
                    "val received = channel.receive()\n\n" +
                    "// Or iterate\n" +
                    "for (item in channel) { ... }",
            )
        }
    }
}

// ── 6. Flow Operators ───────────────────────────────────────────────────

@OptIn(kotlinx.coroutines.FlowPreview::class)
@Composable
private fun FlowOperatorsCard(stockMonitor: StockMonitor) {
    var searchQuery by remember { mutableStateOf("") }
    var debounceResult by remember { mutableStateOf("") }
    var minPrice by remember { mutableStateOf(0.0) }
    val scope = rememberCoroutineScope()

    // Debounce demo
    LaunchedEffect(Unit) {
        flow { emit(searchQuery) }
            .debounce(300)
            .distinctUntilChanged()
            .filter { it.isNotBlank() }
            .collect { debounceResult = "Debounced: \"$it\"" }
    }

    // Re-collect with debounce using snapshotFlow pattern
    LaunchedEffect(searchQuery) {
        delay(350)
        if (searchQuery.isNotBlank()) {
            debounceResult = "Debounced: \"$searchQuery\""
        }
    }

    val stockPrices by stockMonitor.stockPrices.collectAsState()
    val filteredStocks = stockPrices.filter { it.price >= minPrice }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "6. Flow Operators",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Flow operators transform streams: map, filter, debounce, " +
                    "distinctUntilChanged, combine, and more.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Debounce demo
            Text(
                text = "Debounce Search:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Type to search...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
            )
            if (debounceResult.isNotEmpty()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = debounceResult,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Filter by price
            Text(
                text = "Filter by Min Price: \$${String.format("%.0f", minPrice)}",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Slider(
                value = minPrice.toFloat(),
                onValueChange = { minPrice = it.toDouble() },
                valueRange = 0f..400f,
                modifier = Modifier.fillMaxWidth(),
            )

            Text(
                text = "Stocks above \$${String.format("%.0f", minPrice)}: " +
                    filteredStocks.joinToString { it.symbol },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "flow\n" +
                    "    .debounce(300)        // Wait 300ms\n" +
                    "    .distinctUntilChanged() // Skip duplicates\n" +
                    "    .filter { it.isNotBlank() }\n" +
                    "    .map { it.lowercase() }\n" +
                    "    .collect { result -> ... }\n\n" +
                    "// Combine multiple flows\n" +
                    "val combined = flowA.combine(flowB) { a, b ->\n" +
                    "    \"\$a + \$b\"\n" +
                    "}",
            )
        }
    }
}

// ── 7. Cold vs Hot ──────────────────────────────────────────────────────

@Composable
private fun ColdVsHotCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "7. Cold vs Hot Streams",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // Cold: Flow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFE3F2FD),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Cold: Flow",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1565C0),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\u2022 Starts on collection\n" +
                                    "\u2022 Each collector gets own stream\n" +
                                    "\u2022 Lazy evaluation\n" +
                                    "\u2022 No sharing by default",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }

                // Hot: StateFlow/SharedFlow
                Column(modifier = Modifier.weight(1f)) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFF3E5F5),
                        ),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Hot: StateFlow/SharedFlow",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF6A1B9A),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "\u2022 Always active\n" +
                                    "\u2022 All collectors share same stream\n" +
                                    "\u2022 Eager evaluation\n" +
                                    "\u2022 State is shared",
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Visual diagram
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                ),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = "Cold Flow:  Collector A \u2192 [1,2,3]  (own stream)",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Text(
                        text = "            Collector B \u2192 [1,2,3]  (own stream)",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Hot Flow:   Source \u2192 [1,2,3] \u2192 Collector A",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF6A1B9A),
                    )
                    Text(
                        text = "                              \u2192 Collector B",
                        style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF6A1B9A),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            CodeSnippet(
                "// Cold: flow {} \u2014 new stream per collector\n" +
                    "val coldFlow = flow {\n" +
                    "    emit(1); emit(2); emit(3)\n" +
                    "}\n\n" +
                    "// Hot: StateFlow \u2014 shared state\n" +
                    "val stateFlow = MutableStateFlow(0)\n" +
                    "// Hot: SharedFlow \u2014 shared events\n" +
                    "val sharedFlow = MutableSharedFlow<String>()",
            )
        }
    }
}

// ── Code Reference ──────────────────────────────────────────────────────

@Composable
private fun FlowCodeReferenceCard() {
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
            CodeSnippet(
                "// Flow builder\n" +
                    "val myFlow = flow {\n" +
                    "    emit(value)\n" +
                    "}\n\n" +
                    "// StateFlow (state holder)\n" +
                    "class MyViewModel : ViewModel() {\n" +
                    "    private val _uiState =\n" +
                    "        MutableStateFlow(MyState())\n" +
                    "    val uiState: StateFlow<MyState> =\n" +
                    "        _uiState.asStateFlow()\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// SharedFlow (event bus)\n" +
                    "private val _events =\n" +
                    "    MutableSharedFlow<Event>()\n" +
                    "val events = _events.asSharedFlow()\n\n" +
                    "// Channel (point-to-point)\n" +
                    "val channel = Channel<Result>()\n" +
                    "channel.send(result)\n" +
                    "val received = channel.receive()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Common operators\n" +
                    "flow.map { transform(it) }\n" +
                    "    .filter { predicate(it) }\n" +
                    "    .debounce(300)\n" +
                    "    .distinctUntilChanged()\n" +
                    "    .combine(otherFlow) { a, b ->\n" +
                    "        merge(a, b)\n" +
                    "    }\n" +
                    "    .collect { result ->\n" +
                    "        updateUI(result)\n" +
                    "    }",
            )
        }
    }
}

// ── Shared UI helpers ──────────────────────────────────────────────────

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

private fun mutableIntStateOf(initial: Int) = mutableStateOf(initial)
