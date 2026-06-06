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

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation3.runtime.NavBackStack
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.rememberDecoratedNavEntries
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator

/**
 * Create a navigation state that persists config changes and process death.
 * Uses a single back stack since ApiDemos is a simple hierarchical browser.
 */
@Composable
fun rememberNavigationState(
    startRoute: NavKey
): NavigationState {
    val backStack = rememberNavBackStack(startRoute)

    return remember {
        NavigationState(
            startRoute = startRoute,
            backStack = backStack
        )
    }
}

/**
 * State holder for navigation state.
 * Uses a single back stack (no top-level tabs) since ApiDemos is a simple
 * hierarchical browser.
 */
class NavigationState(
    val startRoute: NavKey,
    val backStack: NavBackStack<NavKey>
) {
    /**
     * Convert the navigation state into decorated NavEntries for NavDisplay.
     */
    @Composable
    fun toEntries(
        entryProvider: (NavKey) -> NavEntry<NavKey>
    ): List<NavEntry<NavKey>> {
        val decorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator<NavKey>(),
        )
        return rememberDecoratedNavEntries(
            backStack = backStack,
            entryDecorators = decorators,
            entryProvider = entryProvider
        )
    }
}
