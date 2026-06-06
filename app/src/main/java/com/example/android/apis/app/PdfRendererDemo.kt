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
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import java.io.FileOutputStream

/**
 * Demonstrates the PdfRenderer API (available since API 21).
 *
 * Realistic scenario: A "Document Viewer" app that renders PDF files.
 *
 * Key APIs demonstrated:
 * - [PdfRenderer] for rendering PDF pages to Bitmap
 * - [PdfDocument] for creating sample PDF files
 * - Page navigation and zoom support
 */
class PdfRendererDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PdfRendererDemoScreen(onBack = { finish() })
        }
    }
}

/** Creates a sample PDF with multiple pages for demo purposes. */
private fun createSamplePdf(context: android.content.Context): File {
    val file = File(context.cacheDir, "sample.pdf")
    if (file.exists()) return file

    val document = PdfDocument()
    val pageWidth = 595
    val pageHeight = 842

    // Page 1: Title page
    val pageInfo1 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
    val page1 = document.startPage(pageInfo1)
    val canvas1 = page1.canvas

    val titlePaint = Paint().apply {
        color = Color.parseColor("#1A237E")
        textSize = 36f
        isAntiAlias = true
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
    }
    val bodyPaint = Paint().apply {
        color = Color.DKGRAY
        textSize = 16f
        isAntiAlias = true
        typeface = android.graphics.Typeface.SERIF
    }
    val accentPaint = Paint().apply {
        color = Color.parseColor("#1565C0")
        textSize = 20f
        isAntiAlias = true
        typeface = android.graphics.Typeface.create(android.graphics.Typeface.SERIF, android.graphics.Typeface.BOLD)
    }

    canvas1.drawText("Android API Reference", 80f, 200f, titlePaint)
    canvas1.drawText("PdfRenderer Guide", 80f, 250f, accentPaint)
    canvas1.drawText("A comprehensive guide to rendering PDF documents", 80f, 310f, bodyPaint)
    canvas1.drawText("on Android devices using the PdfRenderer API.", 80f, 335f, bodyPaint)
    canvas1.drawText("Version 2.0 — 2026 Edition", 80f, 400f, bodyPaint)

    // Draw decorative line
    val linePaint = Paint().apply {
        color = Color.parseColor("#1565C0")
        strokeWidth = 3f
    }
    canvas1.drawLine(80f, 270f, 515f, 270f, linePaint)

    document.finishPage(page1)

    // Page 2: Overview
    val pageInfo2 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 2).create()
    val page2 = document.startPage(pageInfo2)
    val canvas2 = page2.canvas

    canvas2.drawText("1. Overview", 60f, 80f, accentPaint)
    canvas2.drawLine(60f, 90f, 535f, 90f, linePaint)
    canvas2.drawText("PdfRenderer is a class that enables you to render PDF", 60f, 130f, bodyPaint)
    canvas2.drawText("documents into Bitmap objects. It has been available", 60f, 155f, bodyPaint)
    canvas2.drawText("since API 21 (Android 5.0 Lollipop).", 60f, 180f, bodyPaint)
    canvas2.drawText("Key features:", 60f, 230f, bodyPaint)
    canvas2.drawText("• Render individual pages to Bitmap", 80f, 265f, bodyPaint)
    canvas2.drawText("• Page navigation (previous/next)", 80f, 295f, bodyPaint)
    canvas2.drawText("• Support for page count query", 80f, 325f, bodyPaint)
    canvas2.drawText("• Read-only access (no editing)", 80f, 355f, bodyPaint)
    canvas2.drawText("• Works with any standard PDF file", 80f, 385f, bodyPaint)

    document.finishPage(page2)

    // Page 3: API Usage
    val pageInfo3 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 3).create()
    val page3 = document.startPage(pageInfo3)
    val canvas3 = page3.canvas

    canvas3.drawText("2. API Usage", 60f, 80f, accentPaint)
    canvas3.drawLine(60f, 90f, 535f, 90f, linePaint)
    canvas3.drawText("Step 1: Open a ParcelFileDescriptor", 60f, 130f, bodyPaint)
    canvas3.drawText("Step 2: Create PdfRenderer(pfd)", 60f, 160f, bodyPaint)
    canvas3.drawText("Step 3: Open page: renderer.openPage(index)", 60f, 190f, bodyPaint)
    canvas3.drawText("Step 4: Render: page.render(bitmap, ...)", 60f, 220f, bodyPaint)
    canvas3.drawText("Step 5: Close page and renderer when done", 60f, 250f, bodyPaint)

    val codePaint = Paint().apply {
        color = Color.parseColor("#263238")
        textSize = 12f
        isAntiAlias = true
        typeface = android.graphics.Typeface.MONOSPACE
    }
    val codeBgPaint = Paint().apply {
        color = Color.parseColor("#ECEFF1")
        style = Paint.Style.FILL
    }
    canvas3.drawRect(60f, 290f, 535f, 440f, codeBgPaint)
    canvas3.drawText("val pfd = ParcelFileDescriptor.open(", 70f, 315f, codePaint)
    canvas3.drawText("    file, ParcelFileDescriptor.MODE_READ_ONLY)", 70f, 335f, codePaint)
    canvas3.drawText("val renderer = PdfRenderer(pfd)", 70f, 365f, codePaint)
    canvas3.drawText("val page = renderer.openPage(0)", 70f, 395f, codePaint)
    canvas3.drawText("page.render(bitmap, null, null,", 70f, 425f, codePaint)

    document.finishPage(page3)

    // Page 4: Best Practices
    val pageInfo4 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 4).create()
    val page4 = document.startPage(pageInfo4)
    val canvas4 = page4.canvas

    canvas4.drawText("3. Best Practices", 60f, 80f, accentPaint)
    canvas4.drawLine(60f, 90f, 535f, 90f, linePaint)
    canvas4.drawText("• Use async rendering for large PDFs", 60f, 130f, bodyPaint)
    canvas4.drawText("• Recycle bitmaps when not needed", 60f, 165f, bodyPaint)
    canvas4.drawText("• Handle orientation changes properly", 60f, 200f, bodyPaint)
    canvas4.drawText("• Close PdfRenderer when done", 60f, 235f, bodyPaint)
    canvas4.drawText("• Cache rendered pages for performance", 60f, 270f, bodyPaint)
    canvas4.drawText("• Consider using RENDER_MODE_FOR_DISPLAY", 60f, 305f, bodyPaint)
    canvas4.drawText("  for screen display vs RENDER_MODE_FOR_PRINT", 60f, 335f, bodyPaint)
    canvas4.drawText("  for print output", 60f, 365f, bodyPaint)

    document.finishPage(page4)

    // Page 5: Summary
    val pageInfo5 = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 5).create()
    val page5 = document.startPage(pageInfo5)
    val canvas5 = page5.canvas

    canvas5.drawText("4. Summary", 60f, 80f, accentPaint)
    canvas5.drawLine(60f, 90f, 535f, 90f, linePaint)
    canvas5.drawText("PdfRenderer provides a simple, efficient way to", 60f, 130f, bodyPaint)
    canvas5.drawText("display PDF content in your Android application.", 60f, 155f, bodyPaint)
    canvas5.drawText("Combined with PdfDocument for creation, you can", 60f, 190f, bodyPaint)
    canvas5.drawText("build complete document workflows.", 60f, 215f, bodyPaint)
    canvas5.drawText("This document was generated using PdfDocument", 60f, 270f, bodyPaint)
    canvas5.drawText("and rendered using PdfRenderer.", 60f, 295f, bodyPaint)

    document.finishPage(page5)

    // Write to file
    document.writeTo(FileOutputStream(file))
    document.close()

    return file
}

/** Renders a specific page of a PDF to a Bitmap. */
private fun renderPage(
    file: File,
    pageIndex: Int,
    width: Int,
    height: Int,
): Bitmap? {
    return try {
        val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        val renderer = PdfRenderer(pfd)

        if (pageIndex < 0 || pageIndex >= renderer.pageCount) {
            renderer.close()
            pfd.close()
            return null
        }

        val page = renderer.openPage(pageIndex)

        // Calculate scaling to fit the desired width while maintaining aspect ratio
        val pdfWidth = page.width.toFloat()
        val pdfHeight = page.height.toFloat()
        val scale = width.toFloat() / pdfWidth
        val bitmapWidth = (pdfWidth * scale).toInt()
        val bitmapHeight = (pdfHeight * scale).toInt()

        val bitmap = Bitmap.createBitmap(bitmapWidth, bitmapHeight, Bitmap.Config.ARGB_8888)
        bitmap.eraseColor(android.graphics.Color.WHITE)

        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

        page.close()
        renderer.close()
        pfd.close()

        bitmap
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PdfRendererDemoScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    var currentPage by remember { mutableIntStateOf(0) }
    var totalPages by remember { mutableIntStateOf(0) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var pageBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var thumbnails by remember { mutableStateOf<List<Bitmap?>>(emptyList()) }

    // Create sample PDF and render
    val pdfFile = remember { createSamplePdf(context) }

    // Get page count
    DisposableEffect(Unit) {
        try {
            val pfd = ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY)
            val renderer = PdfRenderer(pfd)
            totalPages = renderer.pageCount
            renderer.close()
            pfd.close()
        } catch (e: Exception) {
            totalPages = 0
        }
        onDispose { }
    }

    // Render current page
    DisposableEffect(currentPage, zoomScale) {
        val displayWidth = (400 * zoomScale).toInt()
        pageBitmap = renderPage(pdfFile, currentPage, displayWidth, (displayWidth * 1.414).toInt())
        onDispose {
            pageBitmap?.recycle()
        }
    }

    // Render thumbnails
    DisposableEffect(totalPages) {
        thumbnails = (0 until totalPages).map { index ->
            renderPage(pdfFile, index, 80, 113)
        }
        onDispose {
            thumbnails.forEach { it?.recycle() }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text("Document Viewer") },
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

            // Overview Card
            item {
                PdfOverviewCard()
            }

            // Page Viewer Card
            item {
                PageViewerCard(
                    pageBitmap = pageBitmap,
                    currentPage = currentPage,
                    totalPages = totalPages,
                    onPrevious = { if (currentPage > 0) currentPage-- },
                    onNext = { if (currentPage < totalPages - 1) currentPage++ },
                )
            }

            // Zoom Control Card
            item {
                ZoomControlCard(
                    zoomScale = zoomScale,
                    onZoomChange = { zoomScale = it },
                )
            }

            // Thumbnail Strip Card
            item {
                ThumbnailStripCard(
                    thumbnails = thumbnails,
                    currentPage = currentPage,
                    onPageSelect = { currentPage = it },
                )
            }

            // Best Practices Card
            item {
                PdfBestPracticesCard()
            }

            // Code Reference Card
            item {
                PdfCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun PdfOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = "PdfRenderer API",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "PdfRenderer (available since API 21) renders PDF pages to Bitmap " +
                    "objects. It supports page navigation and zoom. The sample PDF below " +
                    "was created using PdfDocument API and is rendered using PdfRenderer.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Key APIs:",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "• PdfRenderer(pfd) — create renderer from ParcelFileDescriptor\n" +
                    "• renderer.pageCount — total number of pages\n" +
                    "• renderer.openPage(index) — open a specific page\n" +
                    "• page.render(bitmap, ...) — render page to Bitmap\n" +
                    "• PdfDocument — create PDF files programmatically",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun PageViewerCard(
    pageBitmap: Bitmap?,
    currentPage: Int,
    totalPages: Int,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "Page ${currentPage + 1} of $totalPages",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))

            // PDF page display
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(androidx.compose.ui.graphics.Color(0xFFF5F5F5)),
                contentAlignment = Alignment.Center,
            ) {
                if (pageBitmap != null && !pageBitmap.isRecycled) {
                    Image(
                        painter = BitmapPainter(pageBitmap.asImageBitmap()),
                        contentDescription = "PDF Page ${currentPage + 1}",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(
                        text = "Rendering page...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Navigation buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onPrevious,
                    enabled = currentPage > 0,
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateBefore,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Previous")
                }
                Spacer(modifier = Modifier.width(16.dp))
                Text(
                    text = "${currentPage + 1} / $totalPages",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                )
                Spacer(modifier = Modifier.width(16.dp))
                OutlinedButton(
                    onClick = onNext,
                    enabled = currentPage < totalPages - 1,
                ) {
                    Text("Next")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.NavigateNext,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ZoomControlCard(
    zoomScale: Float,
    onZoomChange: (Float) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Zoom: ${(zoomScale * 100).toInt()}%",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Slider(
                value = zoomScale,
                onValueChange = onZoomChange,
                valueRange = 0.5f..3f,
                steps = 5,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("50%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("300%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ThumbnailStripCard(
    thumbnails: List<Bitmap?>,
    currentPage: Int,
    onPageSelect: (Int) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Page Thumbnails",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(thumbnails.size) { index ->
                    val thumbnail = thumbnails[index]
                    val isSelected = index == currentPage
                    Card(
                        modifier = Modifier.size(width = 70.dp, height = 100.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer
                            else androidx.compose.ui.graphics.Color(0xFFF5F5F5),
                        ),
                        onClick = { onPageSelect(index) },
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (thumbnail != null && !thumbnail.isRecycled) {
                                Image(
                                    painter = BitmapPainter(thumbnail.asImageBitmap()),
                                    contentDescription = "Page ${index + 1}",
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(4.dp),
                                    contentScale = ContentScale.Fit,
                                )
                            } else {
                                Text(
                                    text = "${index + 1}",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PdfBestPracticesCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Best Practices",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(modifier = Modifier.height(8.dp))
            BestPracticeRow(
                "Use async rendering for large PDFs",
                "Render pages on a background thread to avoid blocking the UI.",
            )
            BestPracticeRow(
                "Recycle bitmaps when not needed",
                "Call bitmap.recycle() for pages that are no longer visible to free memory.",
            )
            BestPracticeRow(
                "Handle orientation changes",
                "Re-render pages when the configuration changes to match the new dimensions.",
            )
            BestPracticeRow(
                "Close PdfRenderer properly",
                "Always close the renderer and ParcelFileDescriptor when done.",
            )
            BestPracticeRow(
                "Cache rendered pages",
                "Cache recently rendered bitmaps to improve navigation performance.",
            )
        }
    }
}

@Composable
private fun BestPracticeRow(title: String, description: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Filled.CheckCircle,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Text(
            text = description,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 24.dp),
        )
    }
}

@Composable
private fun PdfCodeReferenceCard() {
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
                "// Create a sample PDF with PdfDocument\n" +
                    "val document = PdfDocument()\n" +
                    "val pageInfo = PdfDocument.PageInfo.Builder(\n" +
                    "    595, 842, 1).create()\n" +
                    "val page = document.startPage(pageInfo)\n" +
                    "val canvas = page.canvas\n" +
                    "// Draw content on canvas\n" +
                    "canvas.drawText(\"Hello PDF\", 100f, 100f, paint)\n" +
                    "document.finishPage(page)\n" +
                    "// Save to file\n" +
                    "val file = File(cacheDir, \"sample.pdf\")\n" +
                    "document.writeTo(FileOutputStream(file))\n" +
                    "document.close()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Render PDF with PdfRenderer\n" +
                    "val pfd = ParcelFileDescriptor.open(\n" +
                    "    file, MODE_READ_ONLY)\n" +
                    "val renderer = PdfRenderer(pfd)\n" +
                    "val pageCount = renderer.pageCount\n" +
                    "\n" +
                    "// Open and render a page\n" +
                    "val page = renderer.openPage(pageIndex)\n" +
                    "val bitmap = Bitmap.createBitmap(\n" +
                    "    width, height, Config.ARGB_8888)\n" +
                    "page.render(bitmap, null, null,\n" +
                    "    PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)\n" +
                    "\n" +
                    "// Clean up\n" +
                    "page.close()\n" +
                    "renderer.close()\n" +
                    "pfd.close()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            CodeSnippet(
                "// Render modes\n" +
                    "// RENDER_MODE_FOR_DISPLAY:\n" +
                    "//   Optimized for screen display\n" +
                    "//   Uses anti-aliasing and subpixel rendering\n" +
                    "\n" +
                    "// RENDER_MODE_FOR_PRINT:\n" +
                    "//   Higher quality for print output\n" +
                    "//   No anti-aliasing artifacts",
            )
        }
    }
}

@Composable
private fun CodeSnippet(code: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = androidx.compose.ui.graphics.Color(0xFF263238),
        ),
    ) {
        Text(
            text = code,
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            color = androidx.compose.ui.graphics.Color(0xFFECEFF1),
            modifier = Modifier.padding(10.dp),
        )
    }
}
