package com.example.data.repository

import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.ProductEntity

data class ContentGenerationRequest(
    val productName: String,
    val productDescription: String,
    val targetAudience: String,
    val platform: String,
    val language: String,
    val tone: String,
    val businessName: String,
    val location: String,
    val variantIndex: Int = 0
)

data class AiContentResult(
    val caption: String,
    val headline: String,
    val productDescription: String,
    val hashtags: String,
    val callToAction: String,
    val whatsappMessage: String,
    val isSamplePreview: Boolean = true
)

data class CampaignPlanRequest(
    val campaignName: String,
    val productName: String,
    val objective: String,
    val targetAudience: String,
    val budget: Double,
    val duration: String,
    val preferredPlatform: String,
    val businessCategory: String,
    val location: String
)

data class AiCampaignPlanResult(
    val strategy: String,
    val recommendedPlatform: String,
    val targetAudience: String,
    val suggestedContent: String,
    val recommendedOffers: String,
    val duration: String,
    val budgetAllocation: String,
    val expectedGoals: String,
    val isSamplePreview: Boolean = true
)

data class CustomerInsightRequest(
    val productOrService: String,
    val location: String,
    val price: Double,
    val businessCategory: String
)

data class CustomerSegmentCard(
    val segmentName: String,
    val affinityScore: Int,
    val interests: String,
    val buyingPreferences: String,
    val suitablePlatforms: String,
    val promotionalStrategy: String
)

data class AiCustomerInsightResult(
    val segments: List<CustomerSegmentCard>,
    val summary: String,
    val isSamplePreview: Boolean = true
)

data class OfferGenerationRequest(
    val productName: String,
    val originalPrice: Double,
    val businessCategory: String,
    val targetCustomers: String,
    val maxDiscountBudget: Double
)

data class AiOfferSuggestion(
    val title: String,
    val offerType: String,
    val discountPercent: Double,
    val description: String,
    val promoCode: String
)

data class AiOffersResult(
    val offers: List<AiOfferSuggestion>,
    val isSamplePreview: Boolean = true
)

data class AiAdvisorResult(
    val hasSufficientData: Boolean,
    val missingDataPrompt: String = "",
    val whatWorkedWell: List<String> = emptyList(),
    val needsImprovement: List<String> = emptyList(),
    val betterStrategies: List<String> = emptyList(),
    val postingTimes: List<String> = emptyList(),
    val betterTargetAudience: String = "",
    val contentIdeas: List<String> = emptyList(),
    val futureCampaigns: List<String> = emptyList(),
    val isSamplePreview: Boolean = true
)

interface AiRepository {
    val isLiveGeminiEnabled: Boolean

    suspend fun generateMarketingContent(request: ContentGenerationRequest): AiContentResult
    suspend fun generateCampaignPlan(request: CampaignPlanRequest): AiCampaignPlanResult
    suspend fun analyzeCustomerSegments(request: CustomerInsightRequest): AiCustomerInsightResult
    suspend fun generatePromotionalOffers(request: OfferGenerationRequest): AiOffersResult
    suspend fun generateMarketingAdvice(
        business: BusinessProfileEntity?,
        products: List<ProductEntity>,
        campaigns: List<CampaignEntity>,
        performanceRecords: List<CampaignPerformanceEntity>
    ): AiAdvisorResult
}
