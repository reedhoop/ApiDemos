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

import com.example.android.apis.R
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddShoppingCart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

/**
 * Demonstrates Jetpack Navigation Component (Nav2) for Compose.
 *
 * Realistic scenario: A "Shopping App" with multi-screen navigation.
 *
 * Key APIs demonstrated:
 * - [NavHost] and [composable] DSL for building navigation graph
 * - [NavHostController] for programmatic navigation
 * - [navArgument] and [NavType] for passing data between destinations
 * - Bottom navigation with [NavigationBar] integrated with NavController
 * - Animated transitions between screens
 *
 * Also compares Nav2 vs Nav3 patterns (this project already has a Nav3 demo).
 */
class ComposeNavigationDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            ComposeNavigationDemoScreen(onBack = { finish() })
        }
    }
}

// ── Data Models ─────────────────────────────────────────────────────────

data class ShopItem(
    val id: Int,
    val name: String,
    val price: Double,
    val rating: Float,
    val description: String,
    val color: Color,
)

val sampleShopItems = listOf(
    ShopItem(1, "Wireless Headphones", 79.99, 4.5f, "Premium noise-cancelling headphones with 30h battery life.", Color(0xFF6750A4)),
    ShopItem(2, "Smart Watch", 199.99, 4.2f, "Fitness tracking, heart rate monitor, GPS, and notifications.", Color(0xFF006B5E)),
    ShopItem(3, "Bluetooth Speaker", 49.99, 4.7f, "Portable waterproof speaker with rich bass.", Color(0xFFB3261E)),
    ShopItem(4, "USB-C Hub", 34.99, 4.0f, "7-in-1 hub with HDMI, USB 3.0, SD card reader.", Color(0xFF4A6741)),
    ShopItem(5, "Mechanical Keyboard", 129.99, 4.8f, "Cherry MX switches, RGB backlight, aluminum frame.", Color(0xFF7C5800)),
    ShopItem(6, "Wireless Mouse", 39.99, 4.3f, "Ergonomic design, 16000 DPI, silent clicks.", Color(0xFF4758A9)),
)

// ── Navigation Routes ──────────────────────────────────────────────────

object Routes {
    const val HOME = "home"
    const val ITEM_DETAIL = "item/{itemId}"
    const val CART = "cart"
    const val CHECKOUT = "checkout"
    const val COMPARISON = "comparison"

    fun itemDetail(itemId: Int) = "item/$itemId"
}

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeNavigationDemoScreen(onBack: () -> Unit) {
    val navController = rememberNavController()
    val cartItems = remember { mutableStateListOf<ShopItem>() }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(Routes.HOME, Routes.CART)

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        when {
                            currentRoute == Routes.HOME -> stringResource(R.string.app_compose_nav_shop)
                            currentRoute == Routes.CART -> stringResource(R.string.app_compose_nav_cart)
                            currentRoute == Routes.CHECKOUT -> stringResource(R.string.app_compose_nav_checkout)
                            currentRoute == Routes.COMPARISON -> stringResource(R.string.app_compose_nav_nav2_vs_3)
                            currentRoute?.startsWith("item") == true -> stringResource(R.string.app_compose_nav_item_detail)
                            else -> stringResource(R.string.app_compose_nav_navigation_demo)
                        }
                    )
                },
                navigationIcon = {
                    if (currentRoute != Routes.HOME) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                        }
                    } else {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                        }
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                        label = { Text(stringResource(R.string.app_compose_nav_home)) },
                        selected = currentRoute == Routes.HOME,
                        onClick = {
                            if (currentRoute != Routes.HOME) {
                                navController.navigate(Routes.HOME) {
                                    popUpTo(Routes.HOME) { inclusive = true }
                                }
                            }
                        },
                    )
                    NavigationBarItem(
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (cartItems.isNotEmpty()) {
                                        Badge { Text("${cartItems.size}") }
                                    }
                                }
                            ) {
                                Icon(Icons.Filled.ShoppingCart, contentDescription = null)
                            }
                        },
                        label = { Text(stringResource(R.string.app_compose_nav_cart)) },
                        selected = currentRoute == Routes.CART,
                        onClick = {
                            if (currentRoute != Routes.CART) {
                                navController.navigate(Routes.CART)
                            }
                        },
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Filled.Info, contentDescription = null) },
                        label = { Text("Nav2 vs 3") },
                        selected = false,
                        onClick = { navController.navigate(Routes.COMPARISON) },
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(
                route = Routes.HOME,
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
            ) {
                NavHomeScreen(
                    items = sampleShopItems,
                    onItemClick = { item ->
                        navController.navigate(Routes.itemDetail(item.id))
                    },
                    onAddToCart = { item ->
                        cartItems.add(item)
                    },
                )
            }

            composable(
                route = Routes.ITEM_DETAIL,
                arguments = listOf(
                    navArgument("itemId") { type = NavType.IntType }
                ),
                enterTransition = {
                    slideIntoContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
                exitTransition = {
                    slideOutOfContainer(
                        AnimatedContentTransitionScope.SlideDirection.Start,
                        animationSpec = tween(300)
                    )
                },
            ) { backStackEntry ->
                val itemId = backStackEntry.arguments?.getInt("itemId") ?: return@composable
                val item = sampleShopItems.find { it.id == itemId }
                if (item != null) {
                    ItemDetailScreen(
                        item = item,
                        onAddToCart = { cartItems.add(item) },
                        onBuyNow = {
                            cartItems.clear()
                            cartItems.add(item)
                            navController.navigate(Routes.CHECKOUT)
                        },
                    )
                }
            }

            composable(Routes.CART) {
                NavCartScreen(
                    cartItems = cartItems.toList(),
                    onRemoveItem = { item -> cartItems.remove(item) },
                    onCheckout = { navController.navigate(Routes.CHECKOUT) },
                )
            }

            composable(Routes.CHECKOUT) {
                NavCheckoutScreen(
                    cartItems = cartItems.toList(),
                    onOrderPlaced = {
                        cartItems.clear()
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.HOME) { inclusive = true }
                        }
                    },
                )
            }

            composable(Routes.COMPARISON) {
                NavComparisonScreen()
            }
        }
    }
}

// ── Home Screen ────────────────────────────────────────────────────────

@Composable
fun NavHomeScreen(
    items: List<ShopItem>,
    onItemClick: (ShopItem) -> Unit,
    onAddToCart: (ShopItem) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                "Welcome to ShopNav!",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "This demo shows Jetpack Navigation (Nav2) for Compose.\n" +
                "Tap an item to navigate with arguments, or add items to cart.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        items(items) { item ->
            ShopItemCard(
                item = item,
                onClick = { onItemClick(item) },
                onAddToCart = { onAddToCart(item) },
            )
        }
    }
}

@Composable
fun ShopItemCard(
    item: ShopItem,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .drawBehind { drawRect(item.color) },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.Filled.Star,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("$${item.price}", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    repeat(5) { i ->
                        Text(
                            if (i < item.rating.toInt()) "★" else "☆",
                            color = Color(0xFFFFA000),
                            fontSize = 14.sp,
                        )
                    }
                }
                Text(
                    item.description,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onAddToCart) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = stringResource(R.string.app_compose_nav_add_to_cart), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

// ── Item Detail Screen ─────────────────────────────────────────────────

@Composable
fun ItemDetailScreen(
    item: ShopItem,
    onAddToCart: () -> Unit,
    onBuyNow: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp))
                .drawBehind { drawRect(item.color) },
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.Star, contentDescription = null, tint = Color.White, modifier = Modifier.size(64.dp))
                Text("Item #${item.id}", color = Color.White, style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(item.name, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("$${item.price}", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            repeat(5) { i ->
                Text(
                    if (i < item.rating.toInt()) "★" else "☆",
                    color = Color(0xFFFFA000),
                    fontSize = 20.sp,
                )
            }
            Text(" ${item.rating}", style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(12.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Text(
                item.description,
                modifier = Modifier.padding(16.dp),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Navigation Info", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "You navigated here using:\n" +
                    "navController.navigate(\"item/${item.id}\")\n\n" +
                    "The itemId was passed as a NavArgument\n" +
                    "and retrieved via backStackEntry.arguments",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onAddToCart,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(stringResource(R.string.app_compose_nav_add_to_cart))
            }
            Button(
                onClick = onBuyNow,
                modifier = Modifier.weight(1f),
            ) {
                Text(stringResource(R.string.app_compose_nav_buy_now))
            }
        }
    }
}

// ── Cart Screen ────────────────────────────────────────────────────────

@Composable
fun NavCartScreen(
    cartItems: List<ShopItem>,
    onRemoveItem: (ShopItem) -> Unit,
    onCheckout: () -> Unit,
) {
    if (cartItems.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Filled.ShoppingCart, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(12.dp))
                Text(stringResource(R.string.app_compose_nav_cart_empty), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                Text(stringResource(R.string.app_compose_nav_add_from_home), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    } else {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(cartItems) { item ->
                    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                                Text("$${item.price}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            OutlinedButton(onClick = { onRemoveItem(item) }) {
                                Text(stringResource(R.string.app_compose_nav_remove))
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.app_compose_nav_total), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(
                        "$${cartItems.sumOf { it.price }}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(stringResource(R.string.app_compose_nav_proceed_checkout))
            }
        }
    }
}

// ── Checkout Screen ────────────────────────────────────────────────────

@Composable
fun NavCheckoutScreen(
    cartItems: List<ShopItem>,
    onOrderPlaced: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(modifier = Modifier.height(32.dp))
        Text(stringResource(R.string.app_compose_nav_order_summary), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(16.dp))
        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                cartItems.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(item.name, modifier = Modifier.weight(1f))
                        Text("$${item.price}", color = MaterialTheme.colorScheme.primary)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(stringResource(R.string.app_compose_nav_total), fontWeight = FontWeight.Bold)
                    Text(
                        "$${cartItems.sumOf { it.price }}",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Navigation Flow", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Home \u2192 Item Detail \u2192 Cart \u2192 Checkout\n\n" +
                    "Each transition used:\n" +
                    "\u2022 navController.navigate(route)\n" +
                    "\u2022 navController.popBackStack()\n" +
                    "\u2022 Animated slide transitions",
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onOrderPlaced,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(stringResource(R.string.app_compose_nav_place_order))
        }
    }
}

// ── Nav2 vs Nav3 Comparison Screen ─────────────────────────────────────

@Composable
fun NavComparisonScreen() {
    var selectedTab by remember { mutableIntStateOf(0) }

    Column(modifier = Modifier.fillMaxSize()) {
        TabRow(selectedTabIndex = selectedTab) {
            Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text("Comparison") })
            Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text("Nav2 Code") })
            Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text("Nav3 Code") })
        }

        when (selectedTab) {
            0 -> NavComparisonContent()
            1 -> Nav2CodeReference()
            2 -> Nav3CodeReference()
        }
    }
}

@Composable
fun NavComparisonContent() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Nav2 vs Nav3 Comparison", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "This project already has a Nav3 demo (Nav3DemoActivity). " +
                "Here's how Nav2 and Nav3 compare:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item { NavCompRow("Navigation Graph", "NavHost + composable() DSL", "NavDisplay + entryProvider") }
        item { NavCompRow("Route Definition", "String routes (\"item/{id}\")", "Type-safe NavKey objects") }
        item { NavCompRow("Controller", "NavHostController", "No controller \u2014 backStack state") }
        item { NavCompRow("Arguments", "navArgument + NavType", "NavKey data class fields") }
        item { NavCompRow("Deep Links", "navDeepLink { uriPattern }", "Not yet in Nav3 alpha") }
        item { NavCompRow("Back Stack", "Implicit, managed by NavController", "Explicit, rememberNavBackStack()") }
        item { NavCompRow("Animations", "AnimatedNavHost / enterTransition", "Standard Compose animations") }
        item { NavCompRow("Bottom Nav", "NavController + NavigationBar", "Custom state management") }
        item { NavCompRow("Type Safety", "String-based, error-prone", "Compile-time safe with NavKey") }
        item { NavCompRow("Stability", "Stable, production-ready", "Alpha, evolving API") }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("When to Use Which?", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("\u2022 Use Nav2 for production apps \u2014 stable, well-documented, deep links support")
                    Text("\u2022 Try Nav3 for new projects \u2014 type-safe, simpler mental model, Compose-first")
                    Text("\u2022 Nav3 is the future direction of Jetpack Navigation")
                }
            }
        }
    }
}

@Composable
fun NavCompRow(label: String, nav2: String, nav3: String) {
    Card(shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(label, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nav2", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(nav2, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Nav3", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                    Text(nav3, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
fun Nav2CodeReference() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Nav2 Pattern (This Demo)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item {
            NavCodeCard(
                title = "1. Define Routes",
                code = """object Routes {
    const val HOME = "home"
    const val ITEM_DETAIL = "item/{itemId}"
    const val CART = "cart"

    fun itemDetail(id: Int) = "item/${'$'}id"
}""",
            )
        }
        item {
            NavCodeCard(
                title = "2. Build NavHost",
                code = """val navController = rememberNavController()

NavHost(
    navController = navController,
    startDestination = Routes.HOME
) {
    composable(Routes.HOME) {
        HomeScreen(onItemClick = { id ->
            navController.navigate(Routes.itemDetail(id))
        })
    }
    composable(
        route = Routes.ITEM_DETAIL,
        arguments = listOf(
            navArgument("itemId") { type = NavType.IntType }
        )
    ) { backStackEntry ->
        val id = backStackEntry.arguments?.getInt("itemId")
        ItemDetailScreen(itemId = id)
    }
}""",
            )
        }
        item {
            NavCodeCard(
                title = "3. Navigate & Pop",
                code = """// Navigate forward
navController.navigate(Routes.itemDetail(42))

// Go back
navController.popBackStack()

// Navigate and clear back stack
navController.navigate(Routes.HOME) {
    popUpTo(Routes.HOME) { inclusive = true }
}""",
            )
        }
        item {
            NavCodeCard(
                title = "4. Bottom Navigation",
                code = """val navBackStackEntry by navController
    .currentBackStackEntryAsState()
val currentRoute = navBackStackEntry?.destination?.route

NavigationBar {
    NavigationBarItem(
        selected = currentRoute == Routes.HOME,
        onClick = { navController.navigate(Routes.HOME) },
        icon = { Icon(Icons.Home, null) },
        label = { Text("Home") }
    )
}""",
            )
        }
    }
}

@Composable
fun Nav3CodeReference() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text("Nav3 Pattern (Nav3DemoActivity)", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        }
        item {
            NavCodeCard(
                title = "1. Define NavKey (Type-safe routes)",
                code = """// Nav3 uses data objects as routes
// instead of string-based routes

@Serializable
data object HomeRoute : NavKey

@Serializable
data class CategoryRoute(
    val path: String
) : NavKey""",
            )
        }
        item {
            NavCodeCard(
                title = "2. Build NavDisplay",
                code = """val navigationState = rememberNavigationState(
    startRoute = HomeRoute
)

NavDisplay(
    backStack = navigationState.backStack,
    onBack = { navigationState.goBack() },
    entryProvider = { key ->
        when (key) {
            is HomeRoute -> NavEntry(key) {
                HomeScreen(onNavigate = { route ->
                    navigationState.navigate(route)
                })
            }
            is CategoryRoute -> NavEntry(key) {
                CategoryScreen(path = key.path)
            }
            else -> error("Unknown route: " + key)
        }
    }
)""",
            )
        }
        item {
            NavCodeCard(
                title = "3. Navigate & Go Back",
                code = """// Navigate forward
navigationState.navigate(CategoryRoute("Graphics"))

// Go back
navigationState.goBack()

// No NavController \u2014 state is managed
// directly through the backStack""",
            )
        }
        item {
            NavCodeCard(
                title = "4. Key Differences",
                code = """// Nav2: String-based routing
navController.navigate("item/42")
val id = backStackEntry.arguments?.getInt("id")

// Nav3: Type-safe routing
navigationState.navigate(ItemRoute(itemId = 42))
// itemId is accessed directly from NavKey""",
            )
        }
    }
}

@Composable
fun NavCodeCard(title: String, code: String) {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(4.dp))
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            ) {
                Text(
                    code,
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontFamily = FontFamily.Monospace,
                    ),
                    color = Color(0xFFD4D4D4),
                )
            }
        }
    }
}
