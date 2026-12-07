package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.GeneratedContentEntity
import com.example.data.local.ProductEntity
import com.example.ui.components.EmptyStateIllustrationCard
import com.example.ui.components.KpiSummaryCard
import com.example.ui.components.SimpleBarChartCard
import com.example.ui.components.BarChartPoint
import com.example.ui.state.AppDestination
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.InfoBlue
import com.example.ui.theme.MintAccent
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningOrange
import com.example.ui.viewmodel.MarketMateViewModel

@Composable
fun DashboardScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    campaigns: List<CampaignEntity>,
    contents: List<GeneratedContentEntity>,
    performanceRecords: List<CampaignPerformanceEntity>,
    onNavigate: (AppDestination) -> Unit
) {
    val totalReach = performanceRecords.sumOf { it.reach }
    val totalLikes = performanceRecords.sumOf { it.likes }
    val totalComments = performanceRecords.sumOf { it.comments }
    val totalShares = performanceRecords.sumOf { it.shares }
    val engagementRate = MarketMateViewModel.calculateEngagementRate(
        likes = totalLikes,
        comments = totalComments,
        shares = totalShares,
        reach = totalReach
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item { Spacer(modifier = Modifier.height(4.dp)) }

        // Hero Welcome Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(listOf(EmeraldDark, EmeraldPrimary, NavySecondary))
                    )
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        color = MintAccent.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(99.dp)
                    ) {
                        Text(
                            text = business?.let { "${it.businessName} • ${it.category}" } ?: "MarketMate Workspace",
                            style = MaterialTheme.typography.labelMedium,
                            color = MintAccent,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                    Text(
                        text = "Welcome to MarketMate AI! Let's grow your business.",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = business?.location?.takeIf { it.isNotBlank() }?.let {
                            "Serving ${business.targetCustomerGroup} in $it"
                        } ?: "Add your products and launch your first marketing campaign.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.86f)
                    )
                }
            }
        }

        // 4 Summary Cards (Connected strictly to real app data)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiSummaryCard(
                        title = "Total Products",
                        value = products.size.toString(),
                        subtitle = if (products.isEmpty()) "Add your first item" else "Catalog ready for AI",
                        icon = Icons.Outlined.Inventory2,
                        accentColor = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    KpiSummaryCard(
                        title = "Campaigns Created",
                        value = campaigns.size.toString(),
                        subtitle = "${campaigns.count { it.status == "Active" }} active right now",
                        icon = Icons.Outlined.Campaign,
                        accentColor = NavySecondary,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    KpiSummaryCard(
                        title = "Customers Reached",
                        value = totalReach.toString(),
                        subtitle = if (performanceRecords.isEmpty()) "No logs recorded yet" else "Across ${performanceRecords.size} logs",
                        icon = Icons.Outlined.Groups,
                        accentColor = InfoBlue,
                        modifier = Modifier.weight(1f)
                    )
                    KpiSummaryCard(
                        title = "Estimated Engagement",
                        value = String.format("%.1f%%", engagementRate),
                        subtitle = if (totalReach == 0) "Log reach to calculate" else "Calculated from metrics",
                        icon = Icons.Outlined.TrendingUp,
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Action Buttons
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Quick Actions", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Generate AI Content",
                        icon = Icons.Outlined.AutoAwesome,
                        containerColor = MintAccent,
                        contentColor = EmeraldDark,
                        onClick = { onNavigate(AppDestination.ContentGenerator) },
                        modifier = Modifier.weight(1f).testTag("qa_generate_content")
                    )
                    QuickActionTile(
                        label = "Create Campaign",
                        icon = Icons.Outlined.Campaign,
                        containerColor = NavySecondary,
                        contentColor = Color.White,
                        onClick = { onNavigate(AppDestination.CampaignPlanner) },
                        modifier = Modifier.weight(1f).testTag("qa_create_campaign")
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickActionTile(
                        label = "Find Target Customers",
                        icon = Icons.Outlined.Groups,
                        containerColor = Color.White,
                        contentColor = NavySecondary,
                        onClick = { onNavigate(AppDestination.CustomerInsights) },
                        modifier = Modifier.weight(1f).testTag("qa_find_customers")
                    )
                    QuickActionTile(
                        label = "View Analytics",
                        icon = Icons.Outlined.Analytics,
                        containerColor = Color.White,
                        contentColor = EmeraldPrimary,
                        onClick = { onNavigate(AppDestination.Analytics) },
                        modifier = Modifier.weight(1f).testTag("qa_view_analytics")
                    )
                }
            }
        }

        // Business Growth Overview (real activity counts)
        item {
            SimpleBarChartCard(
                title = "Business Growth Overview",
                subtitle = "Live count of your saved marketing assets & recorded conversions",
                points = listOf(
                    BarChartPoint("Products", products.size.toFloat(), EmeraldPrimary),
                    BarChartPoint("Content", contents.size.toFloat(), Color(0xFF0EA5E9)),
                    BarChartPoint("Campaigns", campaigns.size.toFloat(), NavySecondary),
                    BarChartPoint("Sales", performanceRecords.sumOf { it.conversions }.toFloat(), SuccessGreen)
                )
            )
        }

        // Marketing Recommendations (grounded in real state)
        item {
            val recommendations = buildList {
                if (products.isEmpty()) add("Add at least 1 product or service so AI generators can tailor posts and offers to your catalog.")
                if (contents.isEmpty()) add("Generate your first social post in AI Content Generator to start promoting consistently.")
                if (campaigns.isEmpty()) add("Plan a structured 7-day or 14-day promotion in Campaign Planner.")
                if (campaigns.isNotEmpty() && performanceRecords.isEmpty()) add("Record campaign views, reach, and interactions in Marketing Analytics to unlock AI Advisor insights.")
                if (isEmpty()) add("Your marketing pipeline is active! Review AI Marketing Advisor for optimization ideas based on your latest performance logs.")
            }
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Lightbulb, contentDescription = null, tint = WarningOrange)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Next Best Steps", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                    }
                    recommendations.forEach { rec ->
                        Text("• $rec", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                    }
                }
            }
        }

        // Recent Campaigns
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recent Campaigns", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                TextButton(onClick = { onNavigate(AppDestination.CampaignPlanner) }) {
                    Text("View All")
                }
            }
            if (campaigns.isEmpty()) {
                EmptyStateIllustrationCard(
                    title = "No campaigns created yet",
                    description = "Use the Campaign Planner to build a tailored strategy and budget breakdown.",
                    actionLabel = "Create First Campaign",
                    onActionClick = { onNavigate(AppDestination.CampaignPlanner) }
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    campaigns.take(3).forEach { campaign ->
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(campaign.name, style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                                    Text(
                                        "${campaign.productName} • ${campaign.platform} • ${campaign.duration}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = SlateMuted
                                    )
                                }
                                Surface(
                                    color = MintAccent,
                                    shape = RoundedCornerShape(99.dp)
                                ) {
                                    Text(
                                        text = campaign.status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Recently Generated Content
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Recently Generated Content", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                TextButton(onClick = { onNavigate(AppDestination.ContentGenerator) }) {
                    Text("Open Studio")
                }
            }
            if (contents.isEmpty()) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "No saved posts yet. Generate captions, hashtags, and WhatsApp promos in AI Content Generator.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    contents.take(3).forEach { item ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            border = BorderStroke(1.dp, SlateBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "${item.productName} • ${item.platform} (${item.language})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = item.headline,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = NavySecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.caption,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(20.dp)) }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = if (containerColor == Color.White) BorderStroke(1.dp, SlateBorder) else null
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = label, tint = contentColor, modifier = Modifier.size(22.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = contentColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
