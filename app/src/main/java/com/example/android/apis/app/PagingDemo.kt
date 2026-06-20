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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudDownload
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.android.apis.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Demonstrates Paging 3 - the Jetpack library for loading paged data.
 *
 * This demo uses a simulated data source to demonstrate Paging 3 patterns.
 * In production, PagingSource would load from network or database.
 *
 * Key APIs demonstrated:
 * - PagingSource for defining data loading
 * - Pager for creating Flow<PagingData>
 * - collectAsLazyPagingItems for Compose integration
 * - Load state handling (Loading, NotLoading, Error)
 * - Pull-to-refresh pattern
 */
class PagingDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PagingDemoScreen(onBack = { finish() })
        }
    }
}

// ── Simulated Product Data ─────────────────────────────────────────────

data class Product(
    val id: Int,
    val name: String,
    val category: String,
    val price: Double,
    val rating: Float,
    val inStock: Boolean,
)

private val categories = listOf("Electronics", "Clothing", "Home & Garden", "Books", "Sports", "Toys")
private val productNames = listOf(
    "Wireless Headphones", "Smart Watch", "USB-C Cable", "Bluetooth Speaker",
    "Laptop Stand", "Mechanical Keyboard", "Webcam HD", "Monitor Light Bar",
    "Desk Organizer", "Phone Case", "Power Bank", "Mouse Pad XL",
    "HDMI Adapter", "Screen Protector", "Stylus Pen", "USB Hub",
    "Cable Management Kit", "LED Strip Lights", "Smart Plug", "Air Purifier",
    "Standing Desk Mat", "Ergonomic Chair", "Whiteboard", "Desk Lamp",
    "Portable Charger", "Wireless Mouse", "Drawing Tablet", "Microphone",
    "Ring Light", "Camera Tripod", "External SSD", "Memory Card",
    "Network Switch", "Router", "Ethernet Cable", "Surge Protector",
    "UPS Battery", "Tool Kit", "Screwdriver Set", "Thermal Paste",
)

private fun generateProduct(id: Int): Product {
    val name = productNames[id % productNames.size]
    val category = categories[id % categories.size]
    return Product(
        id = id,
        name = "$name ${if (id > productNames.size) "#${id}" else ""}".trim(),
        category = category,
        price = (9.99 + (id * 7.31) % 200.0),
        rating = (3.0f + (id * 0.17f) % 2.0f).coerceIn(1f, 5f),
        inStock = id % 3 != 0,
    )
}

// ── Simulated Paging State ─────────────────────────────────────────────

enum class LoadState { LOADING, NOT_LOADING, ERROR }

data class PagingUiState(
    val items: List<Product> = emptyList(),
    val loadState: LoadState = LoadState.NOT_LOADING,
    val appendState: LoadState = LoadState.NOT_LOADING,
    val currentPage: Int = 0,
    val totalLoaded: Int = 0,
    val hasMore: Boolean = true,
    val errorMessage: String? = null,
)

// ── Composable UI ──────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PagingDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    var state by remember { mutableStateOf(PagingUiState()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var simulateError by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    suspend fun loadPage(page: Int) {
        state = state.copy(appendState = LoadState.LOADING, errorMessage = null)
        delay(800) // Simulate network delay
        if (simulateError && page == 3) {
            state = state.copy(appendState = LoadState.ERROR, errorMessage = "Network error: Failed to load page $page")
            return
        }
        val newItems = ((page * 20) until ((page + 1) * 20)).map { generateProduct(it) }
        state = state.copy(
            items = state.items + newItems,
            appendState = LoadState.NOT_LOADING,
            currentPage = page,
            totalLoaded = state.totalLoaded + 20,
            hasMore = page < 9, // 10 pages total
        )
    }

    suspend fun refresh() {
        isRefreshing = true
        state = state.copy(loadState = LoadState.LOADING, errorMessage = null)
        delay(600)
        val newItems = (0 until 20).map { generateProduct(it) }
        state = state.copy(
            items = newItems,
            loadState = LoadState.NOT_LOADING,
            appendState = LoadState.NOT_LOADING,
            currentPage = 0,
            totalLoaded = 20,
            hasMore = true,
        )
        isRefreshing = false
    }

    // Initial load
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (state.items.isEmpty()) {
            state = state.copy(loadState = LoadState.LOADING)
            loadPage(0)
            state = state.copy(loadState = LoadState.NOT_LOADING)
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_paging_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.app_back_cd),
                        )
                    }
                },
                actions = {
                    AssistChip(
                        onClick = { },
                        label = { Text(stringResource(R.string.app_paging_items_count, state.totalLoaded)) },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Inventory,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                },
                scrollBehavior = scrollBehavior,
            )
        },
    ) { innerPadding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing,
            onRefresh = {
                coroutineScope.launch {
                    refresh()
                }
            },
            modifier = Modifier.padding(innerPadding),
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item { Spacer(modifier = Modifier.height(4.dp)) }

                // Overview Card
                item { PagingOverviewCard() }

                // Architecture Card
                item { PagingArchitectureCard() }

                // Controls
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        ),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = stringResource(R.string.app_paging_demo_controls),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        simulateError = !simulateError
                                    },
                                ) {
                                    Icon(
                                        if (simulateError) Icons.Filled.Error else Icons.Filled.CloudDownload,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (simulateError) stringResource(R.string.app_paging_error_mode_on) else stringResource(R.string.app_paging_error_mode_off))
                                }
                                FilledTonalButton(
                                    onClick = {
                                        if (state.hasMore && state.appendState != LoadState.LOADING) {
                                            coroutineScope.launch {
                                                loadPage(state.currentPage + 1)
                                            }
                                        }
                                    },
                                    enabled = state.hasMore && state.appendState != LoadState.LOADING,
                                ) {
                                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(stringResource(R.string.app_paging_load_more))
                                }
                            }
                        }
                    }
                }

                // Load State Indicator
                if (state.loadState == LoadState.LOADING) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = stringResource(R.string.app_paging_loading),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Product Items
                items(state.items.size) { index ->
                    val product = state.items[index]
                    ProductItemCard(product = product)
                }

                // Append loading indicator
                if (state.appendState == LoadState.LOADING) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = stringResource(R.string.app_paging_loading_more),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }

                // Error state
                if (state.appendState == LoadState.ERROR) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                            ),
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = state.errorMessage ?: stringResource(R.string.app_paging_error_loading),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = {
                                        if (state.appendState == LoadState.ERROR) {
                                            coroutineScope.launch {
                                                loadPage(state.currentPage + 1)
                                            }
                                        }
                                    },
                                ) {
                                    Text(stringResource(R.string.app_mvvm_retry))
                                }
                            }
                        }
                    }
                }

                // End of list indicator
                if (!state.hasMore && state.items.isNotEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = stringResource(R.string.app_paging_all_loaded),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Code Reference
                item { PagingCodeReferenceCard() }

                item { Spacer(modifier = Modifier.height(16.dp)) }
            }
        }
    }
}

// ── Sub-Composables ────────────────────────────────────────────────────

@Composable
private fun PagingOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_paging_overview_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_paging_overview_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                InfoBadge(stringResource(R.string.app_paging_badge_reactive))
                InfoBadge(stringResource(R.string.app_paging_badge_kotlin))
                InfoBadge(stringResource(R.string.app_paging_badge_compose))
                InfoBadge(stringResource(R.string.app_paging_badge_caching))
            }
        }
    }
}

@Composable
private fun InfoBadge(label: String) {
    androidx.compose.material3.Badge(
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
private fun PagingArchitectureCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_paging_architecture_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(modifier = Modifier.height(12.dp))
            val layers = listOf(
                "PagingSource" to stringResource(R.string.app_paging_layer_paging_source_desc),
                "RemoteMediator" to stringResource(R.string.app_paging_layer_remote_mediator_desc),
                "Pager" to stringResource(R.string.app_paging_layer_pager_desc),
                "PagingData" to stringResource(R.string.app_paging_layer_paging_data_desc),
                "LazyPagingItems" to stringResource(R.string.app_paging_layer_lazy_paging_items_desc),
            )
            layers.forEachIndexed { index, (name, desc) ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                shape = MaterialTheme.shapes.small,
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
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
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
                if (index < layers.size - 1) {
                    Box(
                        modifier = Modifier
                            .padding(start = 12.dp)
                            .width(2.dp)
                            .height(8.dp)
                            .background(MaterialTheme.colorScheme.outlineVariant),
                    )
                }
            }
        }
    }
}

@Composable
private fun ProductItemCard(product: Product) {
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
            // Product icon
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        MaterialTheme.colorScheme.primaryContainer,
                        shape = MaterialTheme.shapes.medium,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.ShoppingCart,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(24.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))

            // Product info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = product.category,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "★ ${String.format("%.1f", product.rating)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFA000),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (product.inStock) stringResource(R.string.app_paging_in_stock) else stringResource(R.string.app_paging_out_of_stock),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (product.inStock) Color(0xFF4CAF50) else Color(0xFFF44336),
                    )
                }
            }

            // Price
            Text(
                text = "$${String.format("%.2f", product.price)}",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PagingCodeReferenceCard() {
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
                "// Define a PagingSource\n" +
                    "class ProductPagingSource : PagingSource<Int, Product>() {\n" +
                    "  override suspend fun load(\n" +
                    "    params: LoadParams<Int>\n" +
                    "  ): LoadResult<Int, Product> {\n" +
                    "    val page = params.key ?: 1\n" +
                    "    return try {\n" +
                    "      val items = api.getProducts(page, params.loadSize)\n" +
                    "      LoadResult.Page(\n" +
                    "        data = items,\n" +
                    "        prevKey = if (page == 1) null else page - 1,\n" +
                    "        nextKey = if (items.isEmpty()) null else page + 1\n" +
                    "      )\n" +
                    "    } catch (e: Exception) {\n" +
                    "      LoadResult.Error(e)\n" +
                    "    }\n" +
                    "  }\n" +
                    "  override fun getRefreshKey(state: PagingState<Int, Product>) =\n" +
                    "    state.anchorPosition?.let { state.closestPageToPosition(it)?.prevKey?.plus(1) }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Create Pager in ViewModel\n" +
                    "val pagingItems: Flow<PagingData<Product>> = Pager(\n" +
                    "  config = PagingConfig(pageSize = 20, enablePlaceholders = false),\n" +
                    "  pagingSourceFactory = { ProductPagingSource() }\n" +
                    ").flow.cachedIn(viewModelScope)",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Collect in Compose\n" +
                    "val lazyPagingItems = viewModel.pagingItems\n" +
                    "  .collectAsLazyPagingItems()\n" +
                    "\n" +
                    "LazyColumn {\n" +
                    "  items(lazyPagingItems.itemCount) { index ->\n" +
                    "    val item = lazyPagingItems[index]\n" +
                    "    item?.let { ProductItem(product = it) }\n" +
                    "  }\n" +
                    "  // Handle load states\n" +
                    "  lazyPagingItems.apply {\n" +
                    "    when {\n" +
                    "      loadState.refresh is LoadState.Loading -> { /* show loading */ }\n" +
                    "      loadState.append is LoadState.Error -> { /* show retry */ }\n" +
                    "    }\n" +
                    "  }\n" +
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
