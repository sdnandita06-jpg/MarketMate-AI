package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddChart
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.GeneratedContentEntity
import com.example.ui.components.BarChartPoint
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.KpiSummaryCard
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.SimpleBarChartCard
import com.example.ui.components.SimpleLineTrendCard
import com.example.ui.components.StatusBreakdownCard
import com.example.ui.state.MarketingConstants
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.InfoContainer
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.viewmodel.MarketMateViewModel

@Composable
fun AnalyticsScreen(
    campaigns: List<CampaignEntity>,
    contents: List<GeneratedContentEntity>,
    performanceRecords: List<CampaignPerformanceEntity>,
    onRecordPerformance: (
        campaignId: Long,
        campaignName: String,
        platform: String,
        reach: Int,
        views: Int,
        likes: Int,
        comments: Int,
        shares: Int,
        clicks: Int,
        conversions: Int
    ) -> Unit,
    onDeletePerformance: (Long) -> Unit
) {
    val activeCount = campaigns.count { it.status == "Active" }
    val completedCount = campaigns.count { it.status == "Completed" }
    val plannedCount = campaigns.count { it.status == "Planned" }

    val totalReach = performanceRecords.sumOf { it.reach }
    val totalLikes = performanceRecords.sumOf { it.likes }
    val totalComments = performanceRecords.sumOf { it.comments }
    val totalShares = performanceRecords.sumOf { it.shares }
    val totalConversions = performanceRecords.sumOf { it.conversions }
    val overallEngagementRate = MarketMateViewModel.calculateEngagementRate(
        likes = totalLikes,
        comments = totalComments,
        shares = totalShares,
        reach = totalReach
    )

    // Manual entry form state
    val campaignChoices = if (campaigns.isEmpty()) listOf("General Promotion") else campaigns.map { it.name }
    var selectedCampaignName by remember(campaigns) { mutableStateOf(campaignChoices.first()) }
    var platform by remember { mutableStateOf(MarketingConstants.socialPlatforms.first()) }
    var reachText by remember { mutableStateOf("") }
    var viewsText by remember { mutableStateOf("") }
    var likesText by remember { mutableStateOf("") }
    var commentsText by remember { mutableStateOf("") }
    var sharesText by remember { mutableStateOf("") }
    var clicksText by remember { mutableStateOf("") }
    var conversionsText by remember { mutableStateOf("") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var recordToDelete by remember { mutableStateOf<CampaignPerformanceEntity?>(null) }

    val platformPoints = MarketingConstants.socialPlatforms.map { plat ->
        val reachForPlatform = performanceRecords.filter { it.platform == plat }.sumOf { it.reach }
        BarChartPoint(
            label = plat,
            value = reachForPlatform.toFloat(),
            color = when (plat) {
                "Instagram" -> EmeraldPrimary
                "Facebook" -> InfoBlue
                "WhatsApp" -> SuccessGreen
                else -> NavySecondary
            }
        )
    }

    val orderedRecords = performanceRecords.reversed()
    val trendValues = orderedRecords.map { rec ->
        MarketMateViewModel.calculateEngagementRate(rec.likes, rec.comments, rec.shares, rec.reach).toFloat()
    }
    val trendLabels = orderedRecords.map { it.campaignName.take(8) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Transparency Notice (No fake direct social platform integration)
        Surface(
            color = InfoContainer,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, InfoBlue.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = InfoBlue)
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        "Data Attribution Notice",
                        style = MaterialTheme.typography.labelLarge,
                        color = NavySecondary
                    )
                    Text(
                        "MarketMate AI does not connect directly to Instagram, Facebook, or WhatsApp analytics APIs. All metrics below come from your Manually Entered Results and Calculated Statistics: ((Likes + Comments + Shares) / Reach) × 100.",
                        style = MaterialTheme.typography.bodySmall,
                        color = NavySecondary.copy(alpha = 0.85f)
                    )
                }
            }
        }

        // KPI Summary Grid
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiSummaryCard(
                title = "Total Campaigns",
                value = campaigns.size.toString(),
                subtitle = "$activeCount active • $completedCount done",
                icon = Icons.Outlined.Campaign,
                modifier = Modifier.weight(1f)
            )
            KpiSummaryCard(
                title = "Content Generated",
                value = contents.size.toString(),
                subtitle = "Saved AI posts",
                icon = Icons.Outlined.AutoAwesome,
                accentColor = NavySecondary,
                modifier = Modifier.weight(1f)
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            KpiSummaryCard(
                title = "Calculated Engagement",
                value = String.format("%.2f%%", overallEngagementRate),
                subtitle = if (totalReach == 0) "Safely handled 0 reach" else "From $totalReach reach",
                icon = Icons.Outlined.TrendingUp,
                accentColor = SuccessGreen,
                modifier = Modifier.weight(1f)
            )
            KpiSummaryCard(
                title = "Conversions Logged",
                value = totalConversions.toString(),
                subtitle = "Manually entered sales",
                icon = Icons.Outlined.CheckCircle,
                accentColor = InfoBlue,
                modifier = Modifier.weight(1f)
            )
        }

        // Charts
        StatusBreakdownCard(
            activeCount = activeCount,
            plannedCount = plannedCount,
            completedCount = completedCount
        )

        SimpleBarChartCard(
            title = "Platform-wise Reach (Manually Entered)",
            subtitle = "Total reach logged per marketing channel",
            points = platformPoints
        )

        SimpleLineTrendCard(
            title = "Engagement Rate Trend (Calculated %)",
            subtitle = "Engagement rate across logged campaign entries",
            values = trendValues,
            labels = trendLabels
        )

        // Manual Performance Entry Form
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.AddChart, contentDescription = null, tint = EmeraldPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Log Campaign Performance (Manual Entry)", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                }

                if (validationError != null) {
                    Surface(color = ErrorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(validationError.orEmpty(), color = Color(0xFF7F1D1D), modifier = Modifier.padding(12.dp))
                    }
                }

                MarketMateDropdown(
                    label = "Campaign",
                    options = campaignChoices,
                    selectedOption = selectedCampaignName,
                    onOptionSelected = { selectedCampaignName = it }
                )

                MarketMateDropdown(
                    label = "Platform",
                    options = MarketingConstants.socialPlatforms,
                    selectedOption = platform,
                    onOptionSelected = { platform = it }
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = reachText,
                        onValueChange = { reachText = it; validationError = null },
                        label = { Text("Reach *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_reach_input")
                    )
                    OutlinedTextField(
                        value = viewsText,
                        onValueChange = { viewsText = it; validationError = null },
                        label = { Text("Views *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_views_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = likesText,
                        onValueChange = { likesText = it; validationError = null },
                        label = { Text("Likes *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_likes_input")
                    )
                    OutlinedTextField(
                        value = commentsText,
                        onValueChange = { commentsText = it; validationError = null },
                        label = { Text("Comments *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_comments_input")
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = sharesText,
                        onValueChange = { sharesText = it; validationError = null },
                        label = { Text("Shares *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_shares_input")
                    )
                    OutlinedTextField(
                        value = clicksText,
                        onValueChange = { clicksText = it; validationError = null },
                        label = { Text("Clicks") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f).testTag("perf_clicks_input")
                    )
                }
                OutlinedTextField(
                    value = conversionsText,
                    onValueChange = { conversionsText = it; validationError = null },
                    label = { Text("Sales / Conversions") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth().testTag("perf_conversions_input")
                )

                Button(
                    onClick = {
                        val reach = reachText.toIntOrNull()
                        val views = viewsText.toIntOrNull() ?: 0
                        val likes = likesText.toIntOrNull() ?: 0
                        val comments = commentsText.toIntOrNull() ?: 0
                        val shares = sharesText.toIntOrNull() ?: 0
                        val clicks = clicksText.toIntOrNull() ?: 0
                        val conversions = conversionsText.toIntOrNull() ?: 0
                        if (reach == null || reach < 0 || views < 0 || likes < 0 || comments < 0 || shares < 0 || clicks < 0 || conversions < 0) {
                            validationError = "Please enter valid non-negative numbers (Reach is required)."
                        } else {
                            validationError = null
                            val campId = campaigns.firstOrNull { it.name == selectedCampaignName }?.id ?: 0L
                            onRecordPerformance(
                                campId,
                                selectedCampaignName,
                                platform,
                                reach,
                                views,
                                likes,
                                comments,
                                shares,
                                clicks,
                                conversions
                            )
                            reachText = ""; viewsText = ""; likesText = ""; commentsText = ""
                            sharesText = ""; clicksText = ""; conversionsText = ""
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_performance_button")
                ) {
                    Icon(Icons.Outlined.Analytics, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save Performance Record")
                }
            }
        }

        // Recorded Entries List
        Text("Recorded Performance History (${performanceRecords.size})", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
        performanceRecords.forEach { rec ->
            val rate = MarketMateViewModel.calculateEngagementRate(rec.likes, rec.comments, rec.shares, rec.reach)
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Text("${rec.campaignName} • ${rec.platform}", style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                        Text(
                            "Reach: ${rec.reach} • Views: ${rec.views} • Likes: ${rec.likes} • Comments: ${rec.comments} • Shares: ${rec.shares}",
                            style = MaterialTheme.typography.bodySmall,
                            color = SlateMuted
                        )
                        Text(
                            "Clicks: ${rec.clicks} • Sales: ${rec.conversions} • Engagement: ${String.format("%.2f%%", rate)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = EmeraldPrimary
                        )
                    }
                    IconButton(onClick = { recordToDelete = rec }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Delete record", tint = ErrorRed)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    recordToDelete?.let { rec ->
        ConfirmActionDialog(
            title = "Delete Performance Entry?",
            message = "Delete logged metrics for \"${rec.campaignName}\"?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeletePerformance(rec.id)
                recordToDelete = null
            },
            onDismiss = { recordToDelete = null }
        )
    }
}
