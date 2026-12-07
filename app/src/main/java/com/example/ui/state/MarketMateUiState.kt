package com.example.ui.state

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.ui.graphics.vector.ImageVector

enum class AppDestination(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    Dashboard("dashboard", "Dashboard", Icons.Outlined.Dashboard),
    BusinessProfile("business_profile", "Business Profile", Icons.Outlined.Storefront),
    Products("products", "Products & Services", Icons.Outlined.Inventory2),
    ContentGenerator("content_generator", "AI Content Generator", Icons.Outlined.AutoAwesome),
    CampaignPlanner("campaign_planner", "Campaign Planner", Icons.Outlined.Campaign),
    CustomerInsights("customer_insights", "Customer Insights", Icons.Outlined.Groups),
    OffersDiscounts("offers_discounts", "Offers & Discounts", Icons.Outlined.LocalOffer),
    Analytics("analytics", "Marketing Analytics", Icons.Outlined.Analytics),
    Advisor("advisor", "AI Marketing Advisor", Icons.Outlined.Psychology),
    Settings("settings", "Settings", Icons.Outlined.Settings),
    Logout("logout", "Logout", Icons.AutoMirrored.Outlined.Logout)
}

object MarketingConstants {
    val businessCategories = listOf(
        "Grocery Store",
        "Clothing Store",
        "Restaurant",
        "Cafe",
        "Bakery",
        "Beauty and Cosmetics",
        "Electronics",
        "Handicrafts",
        "Home-Based Business",
        "Other"
    )

    val socialPlatforms = listOf(
        "Instagram",
        "Facebook",
        "WhatsApp",
        "LinkedIn"
    )

    val contentTones = listOf(
        "Professional",
        "Friendly",
        "Attractive",
        "Funny",
        "Promotional",
        "Emotional"
    )

    val contentLanguages = listOf(
        "English",
        "Kannada",
        "Hindi",
        "Telugu",
        "Tamil",
        "Marathi"
    )

    val campaignObjectives = listOf(
        "Increase Sales",
        "Increase Brand Awareness",
        "Attract New Customers",
        "Promote a New Product",
        "Increase Customer Engagement"
    )

    val campaignStatuses = listOf(
        "Active",
        "Planned",
        "Completed"
    )
}

sealed interface UiState<out T> {
    data object Idle : UiState<Nothing>
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
