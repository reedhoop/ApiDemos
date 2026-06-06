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

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

/**
 * NavKey for the home/category list screen.
 */
@Serializable
data object HomeRoute : NavKey

/**
 * NavKey for browsing a specific category path (e.g. "Graphics", "App/Activity").
 */
@Serializable
data class CategoryRoute(val path: String) : NavKey
