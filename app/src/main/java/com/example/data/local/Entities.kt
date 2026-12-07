package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerName: String,
    val email: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_profiles")
data class BusinessProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val businessName: String,
    val ownerName: String,
    val email: String,
    val category: String,
    val location: String,
    val contactNumber: String,
    val description: String,
    val targetCustomerGroup: String,
    val budget: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val description: String,
    val category: String,
    val price: Double,
    val imageUri: String = "",
    val targetAudience: String,
    val specialFeatures: String,
    val availableDiscount: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "generated_contents")
data class GeneratedContentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productId: Long? = null,
    val productName: String,
    val platform: String,
    val language: String,
    val tone: String,
    val caption: String,
    val headline: String,
    val productDescription: String,
    val hashtags: String,
    val callToAction: String,
    val whatsappMessage: String,
    val isSamplePreview: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val name: String,
    val productName: String,
    val objective: String,
    val targetAudience: String,
    val budget: Double,
    val duration: String,
    val platform: String,
    val status: String = "Active",
    val strategy: String,
    val recommendedPlatform: String,
    val suggestedContent: String,
    val recommendedOffers: String,
    val budgetAllocation: String,
    val expectedGoals: String,
    val isSamplePreview: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_insights")
data class CustomerInsightEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productOrService: String,
    val location: String,
    val price: Double,
    val businessCategory: String,
    val segmentsSummary: String,
    val topInterests: String,
    val buyingPreferences: String,
    val suitablePlatforms: String,
    val promotionalStrategies: String,
    val isSamplePreview: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "promotional_offers")
data class PromotionalOfferEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val productName: String,
    val originalPrice: Double,
    val businessCategory: String,
    val targetCustomers: String,
    val maxDiscountBudget: Double,
    val title: String,
    val offerType: String,
    val discountPercent: Double,
    val description: String,
    val promoCode: String,
    val isSamplePreview: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaign_performance")
data class CampaignPerformanceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val campaignId: Long,
    val campaignName: String,
    val platform: String,
    val reach: Int,
    val views: Int,
    val likes: Int,
    val comments: Int,
    val shares: Int,
    val clicks: Int,
    val conversions: Int,
    val recordedAt: Long = System.currentTimeMillis()
)
