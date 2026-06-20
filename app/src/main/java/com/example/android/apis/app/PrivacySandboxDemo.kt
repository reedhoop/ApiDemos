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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.GppGood
import androidx.compose.material.icons.filled.Interests
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.android.apis.R

/**
 * Demonstrates the Privacy Sandbox / SDK Runtime on Android 16.
 *
 * Privacy Sandbox is Android's advertising privacy framework that includes
 * Topics API, Attribution Reporting API, Protected Audiences API, and
 * SDK Runtime for running SDKs in an isolated environment.
 *
 * This is informational since full implementation requires ad tech partner setup.
 */
class PrivacySandboxDemo : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        setContent {
            PrivacySandboxDemoScreen(
                onBack = { finish() },
            )
        }
    }
}

/** Data class for a Privacy Sandbox API. */
data class SandboxApi(
    val name: String,
    val icon: ImageVector,
    val color: Color,
    val bgColor: Color,
    val description: String,
    val benefit: String,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySandboxDemoScreen(onBack: () -> Unit) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    val apis = listOf(
        SandboxApi(
            name = stringResource(R.string.app_ps_api_topics),
            icon = Icons.Filled.Interests,
            color = Color(0xFF2E7D32),
            bgColor = Color(0xFFE8F5E9),
            description = stringResource(R.string.app_ps_api_topics_desc),
            benefit = stringResource(R.string.app_ps_api_topics_benefit),
        ),
        SandboxApi(
            name = stringResource(R.string.app_ps_api_attribution),
            icon = Icons.Filled.Visibility,
            color = Color(0xFF1565C0),
            bgColor = Color(0xFFE3F2FD),
            description = stringResource(R.string.app_ps_api_attribution_desc),
            benefit = stringResource(R.string.app_ps_api_attribution_benefit),
        ),
        SandboxApi(
            name = stringResource(R.string.app_ps_api_protected_audiences),
            icon = Icons.Filled.GppGood,
            color = Color(0xFF6A1B9A),
            bgColor = Color(0xFFF3E5F5),
            description = stringResource(R.string.app_ps_api_protected_audiences_desc),
            benefit = stringResource(R.string.app_ps_api_protected_audiences_benefit),
        ),
        SandboxApi(
            name = stringResource(R.string.app_ps_api_sdk_runtime),
            icon = Icons.Filled.Storage,
            color = Color(0xFFE65100),
            bgColor = Color(0xFFFFF3E0),
            description = stringResource(R.string.app_ps_api_sdk_runtime_desc),
            benefit = stringResource(R.string.app_ps_api_sdk_runtime_benefit),
        ),
    )

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_ps_title)) },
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item { Spacer(modifier = Modifier.height(4.dp)) }

            // Overview Card
            item { PrivacySandboxOverviewCard() }

            // Data Flow Card
            item { DataFlowCard() }

            // API Cards
            items(
                count = apis.size,
                key = { index -> apis[index].name }
            ) { index ->
                SandboxApiCard(apis[index])
            }

            // User Benefits Card
            item { UserBenefitsCard() }

            // Code Reference Card
            item {
                PrivacySandboxCodeReferenceCard()
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun PrivacySandboxOverviewCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Shield,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_ps_overview_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_ps_overview_desc),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFFFF8E1),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Text(
                    text = stringResource(R.string.app_ps_overview_note),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF5D4037),
                    modifier = Modifier.padding(8.dp),
                )
            }
        }
    }
}

@Composable
fun DataFlowCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE3F2FD),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_ps_data_flow_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(10.dp))

            // Flow visualization
            FlowStep(stringResource(R.string.app_ps_flow_app), stringResource(R.string.app_ps_flow_app_desc), Color(0xFF1565C0))
            FlowArrow()
            FlowStep(stringResource(R.string.app_ps_flow_sdk_runtime), stringResource(R.string.app_ps_flow_sdk_runtime_desc), Color(0xFF2E7D32))
            FlowArrow()
            FlowStep(stringResource(R.string.app_ps_flow_privacy_apis), stringResource(R.string.app_ps_flow_privacy_apis_desc), Color(0xFF6A1B9A))
            FlowArrow()
            FlowStep(stringResource(R.string.app_ps_flow_ad_tech), stringResource(R.string.app_ps_flow_ad_tech_desc), Color(0xFFE65100))

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.app_ps_protections_title),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF0D47A1),
            )
            Spacer(modifier = Modifier.height(4.dp))
            PrivacyProtectionPoint(stringResource(R.string.app_ps_protection_sdk))
            PrivacyProtectionPoint(stringResource(R.string.app_ps_protection_topics))
            PrivacyProtectionPoint(stringResource(R.string.app_ps_protection_attribution))
            PrivacyProtectionPoint(stringResource(R.string.app_ps_protection_bidding))
        }
    }
}

@Composable
private fun FlowStep(label: String, description: String, color: Color) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = color.copy(alpha = 0.1f),
        ),
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = color),
                shape = RoundedCornerShape(4.dp),
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = color,
            )
        }
    }
}

@Composable
private fun FlowArrow() {
    Box(
        modifier = Modifier
            .padding(start = 20.dp, top = 2.dp, bottom = 2.dp)
            .size(width = 2.dp, height = 12.dp)
            .background(Color(0xFF1565C0)),
    )
}

@Composable
private fun PrivacyProtectionPoint(text: String) {
    Row(modifier = Modifier.padding(vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp, start = 4.dp)
                .size(6.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0xFF0D47A1)),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF1565C0),
        )
    }
}

@Composable
fun SandboxApiCard(api: SandboxApi) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = api.bgColor,
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = api.icon,
                    contentDescription = null,
                    tint = api.color,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = api.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = api.color,
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = api.description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = api.color.copy(alpha = 0.1f),
                ),
                shape = MaterialTheme.shapes.small,
            ) {
                Row(
                    modifier = Modifier.padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Shield,
                        contentDescription = null,
                        tint = api.color,
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = api.benefit,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = api.color,
                    )
                }
            }
        }
    }
}

@Composable
fun UserBenefitsCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFE8F5E9),
        ),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(R.string.app_ps_benefits_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Spacer(modifier = Modifier.height(8.dp))
            UserBenefitEntry(stringResource(R.string.app_ps_benefit_tracking_title), stringResource(R.string.app_ps_benefit_tracking_desc))
            UserBenefitEntry(stringResource(R.string.app_ps_benefit_transparent_title), stringResource(R.string.app_ps_benefit_transparent_desc))
            UserBenefitEntry(stringResource(R.string.app_ps_benefit_reduced_title), stringResource(R.string.app_ps_benefit_reduced_desc))
            UserBenefitEntry(stringResource(R.string.app_ps_benefit_ondevice_title), stringResource(R.string.app_ps_benefit_ondevice_desc))
            UserBenefitEntry(stringResource(R.string.app_ps_benefit_controls_title), stringResource(R.string.app_ps_benefit_controls_desc))
        }
    }
}

@Composable
private fun UserBenefitEntry(title: String, description: String) {
    Row(modifier = Modifier.padding(vertical = 3.dp)) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF2E7D32)),
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.size(8.dp),
        ) {}
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2E7D32),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF388E3C),
            )
        }
    }
}

@Composable
fun PrivacySandboxCodeReferenceCard() {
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
            // Demo: code snippet
            CodeSnippetPrivacy(
                "// Check Privacy Sandbox availability\n" +
                    "val sandboxAvailable =\n" +
                    "  PrivacySandboxManager\n" +
                    "    .isPrivacySandboxAvailable()",
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Demo: code snippet
            CodeSnippetPrivacy(
                "// Topics API - Get user topics\n" +
                    "val topicsClient = Topics.getClient(\n" +
                    "  context\n" +
                    ")\n" +
                    "val topics = topicsClient.getTopics()\n" +
                    "\n" +
                    "// Use topics for ad targeting\n" +
                    "topics.addOnSuccessListener { result ->\n" +
                    "  result.topics.forEach { topic ->\n" +
                    "    // topic.taxonomy, topic.version\n" +
                    "  }\n" +
                    "}",
            )
            Spacer(modifier = Modifier.height(6.dp))
            // Demo: code snippet
            CodeSnippetPrivacy(
                "// SDK Runtime integration\n" +
                    "// In AndroidManifest.xml:\n" +
                    "<property\n" +
                    "  android:name=\n" +
                    "    \"android.sdksandbox.PROPERTY_SDK_SANDBOX\"\n" +
                    "  android:value=\"true\" />\n" +
                    "\n" +
                    "// Load SDK in isolated runtime\n" +
                    "val sandboxedSdk =\n" +
                    "  sandboxManager.loadSdk(\n" +
                    "    sdkName, params\n" +
                    "  )",
            )
        }
    }
}

@Composable
private fun CodeSnippetPrivacy(code: String) {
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
