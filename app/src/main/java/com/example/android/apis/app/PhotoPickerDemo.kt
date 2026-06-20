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

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compare
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.android.apis.R

/**
 * Demo activity for the Android 13+ Photo Picker API.
 *
 * Demonstrates a realistic "Profile Photo Picker" scenario using
 * [ActivityResultContracts.PickVisualMedia] and
 * [ActivityResultContracts.PickMultipleVisualMedia] contracts.
 *
 * Key APIs demonstrated:
 * - PickVisualMedia — single photo/video selection
 * - PickMultipleVisualMedia — multiple photo/video selection
 * - PickVisualMediaRequest with MIME type filtering
 * - Photo Picker vs storage permission comparison
 */
class PhotoPickerDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PhotoPickerDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** MIME type filter options for the Photo Picker. */
enum class MediaFilter(val labelResId: Int, val descriptionResId: Int) {
    ImageAndVideo(R.string.app_photo_picker_filter_all, R.string.app_photo_picker_filter_all_desc),
    ImageOnly(R.string.app_photo_picker_filter_images, R.string.app_photo_picker_filter_images_desc),
    VideoOnly(R.string.app_photo_picker_filter_videos, R.string.app_photo_picker_filter_videos_desc),
    GifOnly(R.string.app_photo_picker_filter_gifs, R.string.app_photo_picker_filter_gifs_desc),
}

/** Data class for a selected media item. */
data class SelectedMediaItem(
    val uri: Uri,
    val bitmap: Bitmap? = null,
)

/**
 * Main composable for the Photo Picker demo screen.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PhotoPickerDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var profilePhoto by remember { mutableStateOf<SelectedMediaItem?>(null) }
    var selectedMedia by remember { mutableStateOf<List<SelectedMediaItem>>(emptyList()) }
    var selectedFilter by remember { mutableStateOf(MediaFilter.ImageAndVideo) }

    // Single photo picker launcher
    val singlePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            uri?.let {
                val bitmap = loadThumbnail(context, it)
                profilePhoto = SelectedMediaItem(it, bitmap)
                Toast.makeText(context, context.getString(R.string.app_photo_picker_photo_selected_toast), Toast.LENGTH_SHORT).show()
            }
        }
    )

    // Multiple photo picker launcher
    val multiplePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(),
        onResult = { uris ->
            if (uris.isNotEmpty()) {
                val items = uris.map { uri ->
                    SelectedMediaItem(uri, loadThumbnail(context, uri))
                }
                selectedMedia = items
                Toast.makeText(context, context.getString(R.string.app_photo_picker_items_selected_toast, uris.size), Toast.LENGTH_SHORT).show()
            }
        }
    )

    Scaffold(
        modifier = Modifier,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_photo_picker_title)) },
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            // Section 1: Profile Avatar
            ProfileAvatarSection(
                profilePhoto = profilePhoto,
                onPickPhoto = {
                    launchSinglePicker(singlePickerLauncher, selectedFilter)
                },
                onRemovePhoto = { profilePhoto = null },
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Section 2: MIME Type Filter
            Text(
                text = stringResource(R.string.app_photo_picker_mime_filter),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                MediaFilter.entries.forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(stringResource(filter.labelResId)) },
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Section 3: Pick Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Button(
                    onClick = {
                        launchSinglePicker(singlePickerLauncher, selectedFilter)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_photo_picker_pick_single))
                }
                Button(
                    onClick = {
                        launchMultiplePicker(multiplePickerLauncher, selectedFilter)
                    },
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(stringResource(R.string.app_photo_picker_pick_multiple))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Section 4: Selected Media Preview
            if (selectedMedia.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.app_photo_picker_selected_media, selectedMedia.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.height(8.dp))
                SelectedMediaGrid(
                    items = selectedMedia,
                    onRemove = { item ->
                        selectedMedia = selectedMedia.filter { it.uri != item.uri }
                    },
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Section 5: Photo Picker vs Storage Permission
            ComparisonCard()
            Spacer(modifier = Modifier.height(16.dp))

            // Section 6: Code Reference
            PhotoPickerCodeReferenceCard()
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Profile avatar section with camera icon overlay.
 */
@Composable
fun ProfileAvatarSection(
    profilePhoto: SelectedMediaItem?,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = stringResource(R.string.app_photo_picker_profile_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(
                        width = 2.dp,
                        color = MaterialTheme.colorScheme.outlineVariant,
                        shape = CircleShape,
                    )
                    .clickable(onClick = onPickPhoto),
                contentAlignment = Alignment.Center,
            ) {
                if (profilePhoto?.bitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = profilePhoto.bitmap.asImageBitmap(),
                        contentDescription = stringResource(R.string.app_photo_picker_profile_photo_cd),
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                }

                // Camera icon overlay at bottom-right
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = stringResource(R.string.app_photo_picker_change_photo_cd),
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.onPrimary,
                    )
                }
            }

            if (profilePhoto != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = profilePhoto.uri.lastPathSegment ?: profilePhoto.uri.toString(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.app_photo_picker_remove),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.clickable(onClick = onRemovePhoto),
                )
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.app_photo_picker_tap_select),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Grid showing selected media items.
 */
@Composable
fun SelectedMediaGrid(
    items: List<SelectedMediaItem>,
    onRemove: (SelectedMediaItem) -> Unit,
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        modifier = Modifier
            .fillMaxWidth()
            .height((items.size.coerceAtMost(6) * 120).dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(items) { item ->
            MediaItemCard(
                item = item,
                onRemove = { onRemove(item) },
            )
        }
    }
}

/**
 * Card for a single selected media item.
 */
@Composable
fun MediaItemCard(
    item: SelectedMediaItem,
    onRemove: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer,
        ),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (item.bitmap != null) {
                    androidx.compose.foundation.Image(
                        bitmap = item.bitmap.asImageBitmap(),
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp)),
                        contentScale = ContentScale.Crop,
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                modifier = Modifier.size(32.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.uri.lastPathSegment ?: "Media",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            // Remove button
            IconButton(
                onClick = onRemove,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(28.dp),
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = stringResource(R.string.app_photo_picker_remove_cd),
                    modifier = Modifier.size(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

/**
 * Info card comparing Photo Picker vs storage permissions.
 */
@Composable
fun ComparisonCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Compare,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_photo_picker_comparison_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            ComparisonRow(
                title = stringResource(R.string.app_photo_picker_pp_title),
                items = listOf(
                    stringResource(R.string.app_photo_picker_pp_no_permission),
                    stringResource(R.string.app_photo_picker_pp_system_ui),
                    stringResource(R.string.app_photo_picker_pp_user_selects),
                    stringResource(R.string.app_photo_picker_pp_available),
                    stringResource(R.string.app_photo_picker_pp_best_for),
                ),
            )

            Spacer(modifier = Modifier.height(12.dp))

            ComparisonRow(
                title = stringResource(R.string.app_photo_picker_rm_title),
                items = listOf(
                    stringResource(R.string.app_photo_picker_rm_runtime_perm),
                    stringResource(R.string.app_photo_picker_rm_full_access),
                    stringResource(R.string.app_photo_picker_rm_api33),
                    stringResource(R.string.app_photo_picker_rm_api34),
                    stringResource(R.string.app_photo_picker_rm_best_for),
                ),
            )
        }
    }
}

@Composable
private fun ComparisonRow(title: String, items: List<String>) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
    )
    Spacer(modifier = Modifier.height(4.dp))
    items.forEach { item ->
        Row(modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)) {
            Text(
                text = "\u2022",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = item,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

/**
 * Code reference card showing key API snippets.
 */
@Composable
fun PhotoPickerCodeReferenceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Default.Code,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.app_code_reference),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.height(12.dp))

            CodeSnippet(
                title = "Single Photo",
                code = "val launcher = rememberLauncherForActivityResult(\n" +
                    "  PickVisualMedia()\n" +
                    ") { uri -> /* handle */ }",
            )
            Spacer(modifier = Modifier.height(8.dp))

            CodeSnippet(
                title = "Multiple Photos",
                code = "val launcher = rememberLauncherForActivityResult(\n" +
                    "  PickMultipleVisualMedia()\n" +
                    ") { uris -> /* handle */ }",
            )
            Spacer(modifier = Modifier.height(8.dp))

            CodeSnippet(
                title = "With MIME Filter",
                code = "launcher.launch(\n" +
                    "  PickVisualMediaRequest(\n" +
                    "    ActivityResultContracts\n" +
                    "      .PickVisualMedia.ImageAndVideo\n" +
                    "  )\n" +
                    ")",
            )
            Spacer(modifier = Modifier.height(8.dp))

            InfoNote(
                text = if (Build.VERSION.SDK_INT >= 33) {
                    stringResource(R.string.app_photo_picker_native_available)
                } else {
                    stringResource(R.string.app_photo_picker_backported)
                },
            )
        }
    }
}

@Composable
private fun CodeSnippet(title: String, code: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Medium,
    )
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = code,
        style = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                MaterialTheme.colorScheme.surfaceContainer,
                RoundedCornerShape(6.dp),
            )
            .padding(10.dp),
    )
}

@Composable
private fun InfoNote(text: String) {
    Row(
        modifier = Modifier.padding(start = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            imageVector = Icons.Default.Info,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = MaterialTheme.colorScheme.primary,
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/**
 * Load a thumbnail bitmap from a content URI.
 */
private fun loadThumbnail(context: android.content.Context, uri: Uri): Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { inputStream ->
            // Decode with sampling for memory efficiency
            val options = BitmapFactory.Options().apply {
                inJustDecodeBounds = true
            }
            BitmapFactory.decodeStream(inputStream, null, options)

            val targetSize = 512
            val sampleSize = calculateSampleSize(options.outWidth, options.outHeight, targetSize)

            context.contentResolver.openInputStream(uri)?.use { actualStream ->
                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                }
                val bitmap = BitmapFactory.decodeStream(actualStream, null, decodeOptions)
                bitmap?.let { scaleIfNeeded(it, targetSize) }
            }
        }
    } catch (e: Exception) {
        null
    }
}

private fun calculateSampleSize(width: Int, height: Int, targetSize: Int): Int {
    var sampleSize = 1
    if (width > targetSize || height > targetSize) {
        val halfWidth = width / 2
        val halfHeight = height / 2
        while (halfWidth / sampleSize >= targetSize && halfHeight / sampleSize >= targetSize) {
            sampleSize *= 2
        }
    }
    return sampleSize
}

private fun scaleIfNeeded(bitmap: Bitmap, maxSize: Int): Bitmap {
    val width = bitmap.width
    val height = bitmap.height
    if (width <= maxSize && height <= maxSize) return bitmap

    val ratio = minOf(maxSize.toFloat() / width, maxSize.toFloat() / height)
    val newWidth = (width * ratio).toInt()
    val newHeight = (height * ratio).toInt()
    return Bitmap.createScaledBitmap(bitmap, newWidth, newHeight, true)
}

private fun launchSinglePicker(
    launcher: androidx.activity.result.ActivityResultLauncher<PickVisualMediaRequest>,
    filter: MediaFilter,
) {
    val mediaType = when (filter) {
        MediaFilter.ImageAndVideo -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
        MediaFilter.ImageOnly -> ActivityResultContracts.PickVisualMedia.ImageOnly
        MediaFilter.VideoOnly -> ActivityResultContracts.PickVisualMedia.VideoOnly
        MediaFilter.GifOnly -> ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif")
    }
    launcher.launch(PickVisualMediaRequest(mediaType))
}

private fun launchMultiplePicker(
    launcher: androidx.activity.result.ActivityResultLauncher<PickVisualMediaRequest>,
    filter: MediaFilter,
) {
    val mediaType = when (filter) {
        MediaFilter.ImageAndVideo -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
        MediaFilter.ImageOnly -> ActivityResultContracts.PickVisualMedia.ImageOnly
        MediaFilter.VideoOnly -> ActivityResultContracts.PickVisualMedia.VideoOnly
        MediaFilter.GifOnly -> ActivityResultContracts.PickVisualMedia.SingleMimeType("image/gif")
    }
    launcher.launch(PickVisualMediaRequest(mediaType))
}
