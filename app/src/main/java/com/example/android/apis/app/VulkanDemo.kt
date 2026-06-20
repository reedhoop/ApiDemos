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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import com.example.android.apis.R
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Demonstrates Vulkan Graphics API concepts.
 *
 * This is an INFORMATIONAL demo since actual Vulkan rendering requires native C/C++ code with JNI.
 *
 * Key concepts explained:
 * - Vulkan API overview and comparison with OpenGL ES
 * - Vulkan rendering pipeline stages
 * - Code complexity comparison (triangle example)
 * - Best practices for choosing between Vulkan and OpenGL ES
 */
class VulkanDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            VulkanDemoScreen(onBack = { finish() })
        }
    }
}

// ── Pipeline Stages ────────────────────────────────────────────────────

data class PipelineStage(
    val name: String,
    val description: String,
    val color: Color,
)

val vulkanPipelineStages = listOf(
    PipelineStage("1. VkInstance", "Create Vulkan instance (connection to Vulkan library)", Color(0xFF6750A4)),
    PipelineStage("2. Physical Device", "Select GPU with required capabilities", Color(0xFF7E57C2)),
    PipelineStage("3. Logical Device", "Create device + queues for command submission", Color(0xFF5C6BC0)),
    PipelineStage("4. Swapchain", "Configure image buffers for presentation", Color(0xFF42A5F5)),
    PipelineStage("5. Render Pass", "Define attachments, subpasses, dependencies", Color(0xFF26A69A)),
    PipelineStage("6. Pipeline", "Configure shaders, vertex input, rasterization, blending", Color(0xFF66BB6A)),
    PipelineStage("7. Command Buffer", "Record drawing commands", Color(0xFFFFCA28)),
    PipelineStage("8. Sync & Present", "Fences, semaphores, submit & present", Color(0xFFFF7043)),
)

// ── Main Screen ────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VulkanDemoScreen(onBack: () -> Unit) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_vulkan_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.app_back_cd))
                    }
                },
                scrollBehavior = scrollBehavior,
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(selected = selectedTab == 0, onClick = { selectedTab = 0 }, text = { Text(stringResource(R.string.app_vulkan_tab_overview)) })
                Tab(selected = selectedTab == 1, onClick = { selectedTab = 1 }, text = { Text(stringResource(R.string.app_vulkan_tab_pipeline)) })
                Tab(selected = selectedTab == 2, onClick = { selectedTab = 2 }, text = { Text(stringResource(R.string.app_vulkan_tab_comparison)) })
            }

            when (selectedTab) {
                0 -> VulkanOverviewTab()
                1 -> VulkanPipelineTab()
                2 -> VulkanComparisonTab()
            }
        }
    }
}

// ── Overview Tab ───────────────────────────────────────────────────────

@Composable
fun VulkanOverviewTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_vulkan_what_is), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_vulkan_what_is_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_key_characteristics), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    CharacteristicRow(stringResource(R.string.app_vulkan_char_low_level), stringResource(R.string.app_vulkan_char_low_level_desc))
                    CharacteristicRow(stringResource(R.string.app_vulkan_char_multithreaded), stringResource(R.string.app_vulkan_char_multithreaded_desc))
                    CharacteristicRow(stringResource(R.string.app_vulkan_char_predictable), stringResource(R.string.app_vulkan_char_predictable_desc))
                    CharacteristicRow(stringResource(R.string.app_vulkan_char_cross_platform), stringResource(R.string.app_vulkan_char_cross_platform_desc))
                    CharacteristicRow(stringResource(R.string.app_vulkan_char_available), stringResource(R.string.app_vulkan_char_available_desc))
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_glance_comparison), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    GlanceComparisonRow("Control", "Implicit (driver manages)", "Explicit (you manage)") // Demo: technical comparison
                    GlanceComparisonRow("State", "Global state machine", "Stateless — pipeline objects") // Demo: technical comparison
                    GlanceComparisonRow("Threading", "Single-threaded", "Multi-threaded command recording") // Demo: technical comparison
                    GlanceComparisonRow("Error Checking", "Always on (runtime)", "Validation layers (debug only)") // Demo: technical comparison
                    GlanceComparisonRow("Code for Triangle", "~50 lines", "~700 lines") // Demo: technical comparison
                    GlanceComparisonRow("Driver Overhead", "Higher (hidden work)", "Lower (explicit control)") // Demo: technical comparison
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_when_to_use), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    UseCaseRow(stringResource(R.string.app_vulkan_use_complex_3d), true)
                    UseCaseRow(stringResource(R.string.app_vulkan_use_multithreaded), true)
                    UseCaseRow(stringResource(R.string.app_vulkan_use_predictable), true)
                    UseCaseRow(stringResource(R.string.app_vulkan_use_simple_2d), false)
                    UseCaseRow(stringResource(R.string.app_vulkan_use_prototypes), false)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.app_vulkan_engine_advice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun CharacteristicRow(label: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Card(
            shape = RoundedCornerShape(4.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Text(
                label,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun GlanceComparisonRow(aspect: String, opengl: String, vulkan: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp).fillMaxWidth()) {
        Text(aspect, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Text(opengl, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(vulkan, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
fun UseCaseRow(description: String, recommended: Boolean) {
    Row(modifier = Modifier.padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            if (recommended) Icons.Filled.CheckCircle else Icons.Filled.Close,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
            tint = if (recommended) Color(0xFF4CAF50) else Color(0xFF9E9E9E),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(description, style = MaterialTheme.typography.bodySmall)
    }
}

// ── Pipeline Tab ───────────────────────────────────────────────────────

@Composable
fun VulkanPipelineTab() {
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_vulkan_pipeline_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_vulkan_pipeline_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        items(vulkanPipelineStages.size) { index ->
            val stage = vulkanPipelineStages[index]
            PipelineStageCard(stage, isLast = index == vulkanPipelineStages.lastIndex)
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_frame_loop), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Card(
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
                    ) {
                        Text(
                            """// Every frame:
1. Acquire next swapchain image
2. Reset & record command buffer
3. Begin render pass
4. Bind pipeline & descriptors
5. Draw calls (vkCmdDraw)
6. End render pass
7. Submit queue (with sync)
8. Present swapchain image""",
                            modifier = Modifier.padding(12.dp),
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            color = Color(0xFFD4D4D4),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PipelineStageCard(stage: PipelineStage, isLast: Boolean) {
    Column {
        Card(
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = stage.color.copy(alpha = 0.1f)),
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(stage.color),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        stage.name.substringBefore(".").trim(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(stage.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(stage.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
        if (!isLast) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(start = 36.dp),
                contentAlignment = Alignment.TopStart,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(16.dp)
                        .background(stage.color.copy(alpha = 0.5f)),
                )
            }
        }
    }
}

// ── Comparison Tab ─────────────────────────────────────────────────────

@Composable
fun VulkanComparisonTab() {
    var selectedApi by remember { mutableIntStateOf(0) } // 0 = OpenGL ES, 1 = Vulkan

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(stringResource(R.string.app_vulkan_complexity_title), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(
                stringResource(R.string.app_vulkan_complexity_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedApi == 0,
                    onClick = { selectedApi = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                ) {
                    Text(stringResource(R.string.app_vulkan_opengl_es))
                }
                SegmentedButton(
                    selected = selectedApi == 1,
                    onClick = { selectedApi = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                ) {
                    Text(stringResource(R.string.app_vulkan_vulkan))
                }
            }
        }

        item {
            AnimatedContent(targetState = selectedApi, label = "api_comparison") { api ->
                when (api) {
                    0 -> OpenGLESCodeCard()
                    1 -> VulkanCodeCard()
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_lines_of_code), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))

                    // Visual bar comparison
                    CodeBarRow("OpenGL ES", 50, 700, Color(0xFF4CAF50)) // Demo: technical comparison
                    Spacer(modifier = Modifier.height(8.dp))
                    CodeBarRow("Vulkan", 700, 700, Color(0xFFF44336)) // Demo: technical comparison

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        stringResource(R.string.app_vulkan_code_overhead),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_detailed_comparison), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    DetailComparisonRow("Shader Compilation", "Runtime compile", "Pre-compiled SPIR-V") // Demo: technical comparison
                    DetailComparisonRow("Memory Management", "Driver-managed", "Explicit allocation") // Demo: technical comparison
                    DetailComparisonRow("Synchronization", "Implicit (driver)", "Explicit (fences, semaphores)") // Demo: technical comparison
                    DetailComparisonRow("Command Recording", "Immediate mode", "Deferred (command buffers)") // Demo: technical comparison
                    DetailComparisonRow("Error Detection", "Always active", "Validation layers (opt-in)") // Demo: technical comparison
                    DetailComparisonRow("Debugging", "glGetError()", "Debug utils + validation layers") // Demo: technical comparison
                    DetailComparisonRow("Compute Shaders", "Separate API", "Integrated in Vulkan") // Demo: technical comparison
                }
            }
        }

        item {
            Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(stringResource(R.string.app_vulkan_best_practices), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(stringResource(R.string.app_vulkan_bp_use_vulkan))
                    Text(stringResource(R.string.app_vulkan_bp_use_opengl))
                    Text(stringResource(R.string.app_vulkan_bp_use_engines))
                    Text(stringResource(R.string.app_vulkan_bp_validation))
                    Text(stringResource(R.string.app_vulkan_bp_profile))
                    Text(stringResource(R.string.app_vulkan_bp_check))
                }
            }
        }
    }
}

@Composable
fun OpenGLESCodeCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.2f)),
                ) {
                    Text(
                        "OpenGL ES — ~50 lines for a triangle",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFF4CAF50),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            ) {
                Text(
                    """// Setup (simplified)
val vertexShader = glCreateShader(GL_VERTEX_SHADER)
glShaderSource(vertexShader, vertexCode)
glCompileShader(vertexShader)

val program = glCreateProgram()
glAttachShader(program, vertexShader)
glAttachShader(program, fragmentShader)
glLinkProgram(program)

// Draw
glUseProgram(program)
glVertexAttribPointer(0, 3, GL_FLOAT, false, 0, vertexBuffer)
glEnableVertexAttribArray(0)
glDrawArrays(GL_TRIANGLES, 0, 3)""",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = Color(0xFFD4D4D4),
                )
            }
        }
    }
}

@Composable
fun VulkanCodeCard() {
    Card(shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Card(
                    shape = RoundedCornerShape(4.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF44336).copy(alpha = 0.2f)),
                ) {
                    Text(
                        "Vulkan — ~700 lines for a triangle",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFF44336),
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                shape = RoundedCornerShape(8.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E1E)),
            ) {
                Text(
                    """// 1. Create Instance
val createInfo = VkInstanceCreateInfo(...)
vkCreateInstance(createInfo, null, &instance)

// 2. Select Physical Device
vkEnumeratePhysicalDevices(instance, &count, devices)

// 3. Create Logical Device + Queues
val queueCreateInfo = VkDeviceQueueCreateInfo(...)
val deviceCreateInfo = VkDeviceCreateInfo(...)
vkCreateDevice(physicalDevice, deviceCreateInfo, null, &device)

// 4. Create Swapchain
val swapchainCreateInfo = VkSwapchainCreateInfoKHR(
    surface = surface,
    minImageCount = 2,
    imageFormat = format,
    imageExtent = extent,
    ...
)
vkCreateSwapchainKHR(device, swapchainCreateInfo, null, &swapchain)

// 5. Create Render Pass
val attachmentDesc = VkAttachmentDescription(...)
val subpassDesc = VkSubpassDescription(...)
val renderPassCreateInfo = VkRenderPassCreateInfo(...)
vkCreateRenderPass(device, renderPassCreateInfo, null, &renderPass)

// 6. Create Pipeline (shaders, vertex input,
//    input assembly, rasterizer, multisampling,
//    color blend, pipeline layout...)
val pipelineCreateInfo = VkGraphicsPipelineCreateInfo(
    stageCount = 2,
    pStages = shaderStages,  // vertex + fragment
    pVertexInputState = &vertexInput,
    pInputAssemblyState = &inputAssembly,
    pViewportState = &viewportState,
    pRasterizationState = &rasterizer,
    pMultisampleState = &multisampling,
    pColorBlendState = &colorBlending,
    layout = pipelineLayout,
    renderPass = renderPass,
    ...
)
vkCreateGraphicsPipelines(device, VK_NULL_HANDLE,
    1, &pipelineCreateInfo, null, &pipeline)

// 7. Record Command Buffer
vkBeginCommandBuffer(cmdBuffer, &beginInfo)
vkCmdBeginRenderPass(cmdBuffer, &renderPassInfo, VK_SUBPASS_CONTENTS_INLINE)
vkCmdBindPipeline(cmdBuffer, VK_PIPELINE_BIND_POINT_GRAPHICS, pipeline)
vkCmdDraw(cmdBuffer, 3, 1, 0, 0)
vkCmdEndRenderPass(cmdBuffer)
vkEndCommandBuffer(cmdBuffer)

// 8. Submit & Present (with synchronization)
vkQueueSubmit(graphicsQueue, 1, &submitInfo, fence)
vkQueuePresentKHR(presentQueue, &presentInfo)""",
                    modifier = Modifier.padding(12.dp),
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    color = Color(0xFFD4D4D4),
                )
            }
        }
    }
}

@Composable
fun CodeBarRow(label: String, lines: Int, maxLines: Int, color: Color) {
    Column {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            Text(stringResource(R.string.app_vulkan_lines_label, lines), style = MaterialTheme.typography.bodySmall, color = color, fontWeight = FontWeight.SemiBold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFFE0E0E0)),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(lines.toFloat() / maxLines)
                    .height(24.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(color, color.copy(alpha = 0.7f))
                        )
                    ),
            )
        }
    }
}

@Composable
fun DetailComparisonRow(aspect: String, opengl: String, vulkan: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(aspect, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
        Text(opengl, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(vulkan, modifier = Modifier.weight(1f), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
    }
}
