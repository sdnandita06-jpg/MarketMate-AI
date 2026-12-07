package com.example.data.repository

import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.ProductEntity
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Sample AI implementation used when Firebase AI Logic is not enabled.
 * Dynamically incorporates the user's real product, business, campaign, and performance inputs
 * and clearly marks all responses as sample previews.
 */
class SampleAiRepository : AiRepository {
    override val isLiveGeminiEnabled: Boolean = false

    override suspend fun generateMarketingContent(request: ContentGenerationRequest): AiContentResult {
        delay(650L)
        val prod = request.productName.trim().ifEmpty { "Featured Product" }
        val desc = request.productDescription.trim().ifEmpty { "Crafted with care for everyday quality." }
        val audience = request.targetAudience.trim().ifEmpty { "Local shoppers" }
        val biz = request.businessName.trim().ifEmpty { "our store" }
        val loc = request.location.trim().ifEmpty { "your neighborhood" }

        val greetingPrefix = when (request.language) {
            "Kannada" -> "[Sample • ಕನ್ನಡ] ನಮಸ್ಕಾರ! "
            "Hindi" -> "[Sample • हिन्दी] नमस्ते! "
            "Telugu" -> "[Sample • తెలుగు] నమస్కారం! "
            "Tamil" -> "[Sample • தமிழ்] வணக்கம்! "
            "Marathi" -> "[Sample • मराठी] नमस्कार! "
            else -> "[Sample] "
        }

        val toneOpener = when (request.tone) {
            "Professional" -> "Elevate your everyday standard with $prod from $biz."
            "Friendly" -> "Hey $audience! Have you checked out our $prod at $biz yet?"
            "Attractive" -> "Turn heads with $prod — exclusively curated at $biz in $loc."
            "Funny" -> "Warning: $prod from $biz may cause instant happiness and zero regrets!"
            "Promotional" -> "Limited-time spotlight on $prod at $biz — grab yours before it's gone!"
            "Emotional" -> "Made with heart in $loc for $audience who appreciate genuine quality."
            else -> "Discover $prod at $biz today."
        }

        val variantTag = if (request.variantIndex > 0) " (Variation #${request.variantIndex + 1})" else ""

        val platformTip = when (request.platform) {
            "Instagram" -> "Swipe to see $prod up close and share with someone in $loc who'd love it!"
            "Facebook" -> "Drop a comment or visit $biz in $loc to experience $prod in person."
            "WhatsApp" -> "Reply to this message to reserve $prod directly from $biz."
            "LinkedIn" -> "At $biz, we designed $prod to deliver dependable value for $audience."
            else -> "Visit $biz today!"
        }

        val headline = when (request.variantIndex % 3) {
            0 -> "${greetingPrefix}$prod: Built for $audience$variantTag"
            1 -> "${greetingPrefix}Why $loc Loves $prod at $biz$variantTag"
            else -> "${greetingPrefix}Upgrade Today with $prod$variantTag"
        }

        val caption = buildString {
            append(greetingPrefix)
            append(toneOpener)
            append("\n\n")
            append(desc)
            append("\n\n")
            append(platformTip)
        }

        val refinedDescription = "${greetingPrefix}$prod by $biz ($loc) — $desc Tailored specifically for $audience."

        val cleanTag = prod.replace(Regex("[^A-Za-z0-9]"), "")
        val cleanBiz = biz.replace(Regex("[^A-Za-z0-9]"), "")
        val cleanLoc = loc.replace(Regex("[^A-Za-z0-9]"), "")
        val hashtags = listOfNotNull(
            "#${cleanTag.ifEmpty { "FeaturedProduct" }}",
            "#${cleanBiz.ifEmpty { "LocalBusiness" }}",
            "#${cleanLoc.ifEmpty { "ShopLocal" }}",
            "#SmallBusinessGrowth",
            "#${request.platform}Marketing"
        ).distinct().joinToString(" ")

        val cta = when (request.platform) {
            "WhatsApp" -> "Tap reply with \"$prod\" to place your order or ask for today's availability!"
            "LinkedIn" -> "Connect with $biz to learn how $prod supports $audience."
            else -> "Visit $biz in $loc or message us now to claim $prod!"
        }

        val whatsappMessage = buildString {
            append("$greetingPrefix*${prod}* at *${biz}* ✨\n")
            append("$desc\n")
            append("Ideal for: $audience\n")
            append("📍 Location: $loc\n")
            append("Reply YES to reserve yours today!")
        }

        return AiContentResult(
            caption = caption,
            headline = headline,
            productDescription = refinedDescription,
            hashtags = hashtags,
            callToAction = cta,
            whatsappMessage = whatsappMessage,
            isSamplePreview = true
        )
    }

    override suspend fun generateCampaignPlan(request: CampaignPlanRequest): AiCampaignPlanResult {
        delay(700L)
        val budget = max(0.0, request.budget)
        val contentShare = (budget * 0.45).roundToInt()
        val adsShare = (budget * 0.35).roundToInt()
        val offerShare = max(0, budget.roundToInt() - contentShare - adsShare)

        val strategy = "[Sample Estimate] Launch a ${request.duration} ${request.objective.lowercase()} campaign " +
            "for ${request.productName} targeting ${request.targetAudience} around ${request.location}. " +
            "Combine short visual posts on ${request.preferredPlatform} with direct WhatsApp follow-ups for local inquiries."

        val suggestedContent = "• Week 1: Product story & behind-the-scenes showcase of ${request.productName}\n" +
            "• Mid-Campaign: Customer benefit highlight + limited-window incentive\n" +
            "• Final 48 Hours: Urgency reminder with clear store/contact CTA"

        val recommendedOffers = when (request.objective) {
            "Increase Sales" -> "Bundle discount on ${request.productName} or 10% repeat-buyer voucher."
            "Attract New Customers" -> "First-visit welcome perk for ${request.targetAudience} mentioning '${request.campaignName}'."
            "Promote a New Product" -> "Launch-week early-bird tasting/trial or complimentary add-on."
            else -> "Share-and-save referral reward for local customers in ${request.location}."
        }

        val budgetAllocation = if (budget > 0) {
            "Total Budget: ₹${budget.roundToInt()} • Creative & Reels: ₹$contentShare (45%) • " +
                "Local Boosted Posts: ₹$adsShare (35%) • Promo/Sampling Reserve: ₹$offerShare (20%)"
        } else {
            "Organic Zero-Budget Plan: 100% focus on organic ${request.preferredPlatform} posts, WhatsApp Broadcasts, and local community groups."
        }

        val expectedGoals = "[AI Estimate — Not guaranteed] Target 1,200–2,500 local impressions, " +
            "3.5%–5.5% engagement rate, and 15–35 direct inquiries for ${request.productName} over ${request.duration}."

        return AiCampaignPlanResult(
            strategy = strategy,
            recommendedPlatform = "${request.preferredPlatform} (Primary) + WhatsApp Status/Broadcast (Follow-up)",
            targetAudience = "${request.targetAudience} within ${request.location} interested in ${request.businessCategory}",
            suggestedContent = suggestedContent,
            recommendedOffers = recommendedOffers,
            duration = request.duration,
            budgetAllocation = budgetAllocation,
            expectedGoals = expectedGoals,
            isSamplePreview = true
        )
    }

    override suspend fun analyzeCustomerSegments(request: CustomerInsightRequest): AiCustomerInsightResult {
        delay(650L)
        val price = request.price
        val isPremium = price >= 1500.0
        val isBudget = price <= 400.0

        val segments = listOf(
            CustomerSegmentCard(
                segmentName = "Local Customers",
                affinityScore = 92,
                interests = "Neighborhood convenience, trusted quality in ${request.location}, personalized service",
                buyingPreferences = "Walk-in discovery, WhatsApp ordering, word-of-mouth referrals",
                suitablePlatforms = "WhatsApp, Instagram, Google Maps",
                promotionalStrategy = "Local geo-tagged stories and quick WhatsApp catalog updates for ${request.productOrService}."
            ),
            CustomerSegmentCard(
                segmentName = "Working Professionals",
                affinityScore = if (isBudget) 72 else 86,
                interests = "Time-saving value, reliable ${request.businessCategory.lowercase()} options, weekend treats",
                buyingPreferences = "Evening/weekend browsing, UPI/digital checkout, combo convenience",
                suitablePlatforms = "Instagram, LinkedIn, WhatsApp",
                promotionalStrategy = "Highlight convenience and quality of ${request.productOrService} during evening scroll hours."
            ),
            CustomerSegmentCard(
                segmentName = "Young Adults",
                affinityScore = 84,
                interests = "Trending styles, aesthetic presentation, shareable offers",
                buyingPreferences = "Short-form video reviews, peer recommendations, flash drops",
                suitablePlatforms = "Instagram, Facebook",
                promotionalStrategy = "Use crisp product reels and visual storytelling showcasing ${request.productOrService}."
            ),
            CustomerSegmentCard(
                segmentName = "Families",
                affinityScore = 79,
                interests = "Value packs, safety/quality assurance, festive & weekend occasions",
                buyingPreferences = "Bundle pricing, trusted local reviews, repeat loyalty perks",
                suitablePlatforms = "Facebook, WhatsApp",
                promotionalStrategy = "Offer family bundles or weekend value packs around ${request.location}."
            ),
            CustomerSegmentCard(
                segmentName = "Students",
                affinityScore = if (isPremium) 45 else 81,
                interests = "Pocket-friendly pricing, group hangouts, campus trends",
                buyingPreferences = "Discount codes, referral rewards, mobile-first discovery",
                suitablePlatforms = "Instagram, WhatsApp",
                promotionalStrategy = "Introduce student ID perks or shareable buddy deals."
            ),
            CustomerSegmentCard(
                segmentName = "Budget-Conscious Customers",
                affinityScore = if (isPremium) 42 else 88,
                interests = "Clear price-to-value ratio, seasonal sales, transparent pricing",
                buyingPreferences = "Comparing deals before visiting, combo savings",
                suitablePlatforms = "WhatsApp, Facebook",
                promotionalStrategy = "Lead with exact savings and value durability of ${request.productOrService}."
            ),
            CustomerSegmentCard(
                segmentName = "Premium Buyers",
                affinityScore = if (isPremium) 89 else 54,
                interests = "Craftsmanship, exclusivity, curated gifting in ${request.businessCategory}",
                buyingPreferences = "High-touch service, gift packaging, quality storytelling",
                suitablePlatforms = "Instagram, LinkedIn",
                promotionalStrategy = "Showcase signature materials, limited batches, and premium finish."
            )
        ).sortedByDescending { it.affinityScore }

        return AiCustomerInsightResult(
            segments = segments,
            summary = "[Sample AI Suggestion — Not verified customer data] For ${request.productOrService} (₹${price.roundToInt()}) " +
                "in ${request.location}, ${segments.first().segmentName} and ${segments[1].segmentName} show the strongest estimated fit.",
            isSamplePreview = true
        )
    }

    override suspend fun generatePromotionalOffers(request: OfferGenerationRequest): AiOffersResult {
        delay(600L)
        val cap = request.maxDiscountBudget.coerceIn(1.0, 90.0)
        val tier1 = min(cap, max(5.0, (cap * 0.5).roundToInt().toDouble())).coerceAtMost(cap)
        val tier2 = min(cap, max(5.0, (cap * 0.75).roundToInt().toDouble())).coerceAtMost(cap)
        val tierMax = cap
        val tierLoyalty = min(cap, max(5.0, (cap * 0.6).roundToInt().toDouble())).coerceAtMost(cap)

        val prod = request.productName.trim().ifEmpty { "Signature Item" }
        val cleanCode = prod.uppercase().replace(Regex("[^A-Z0-9]"), "").take(5).ifEmpty { "DEAL" }

        val offers = listOf(
            AiOfferSuggestion(
                title = "Flash Weekend Spotlight",
                offerType = "Limited-Time Promotion",
                discountPercent = tierMax,
                description = "[Sample] Offer ${tierMax.roundToInt()}% off on $prod (originally ₹${request.originalPrice.roundToInt()}) for 48 hours to drive urgent inquiries from ${request.targetCustomers}. Strictly within your ${cap.roundToInt()}% cap.",
                promoCode = "${cleanCode}${tierMax.roundToInt()}"
            ),
            AiOfferSuggestion(
                title = "Value Combo Bundle",
                offerType = "Combo Offer",
                discountPercent = tier1,
                description = "[Sample] Pair $prod with a complementary ${request.businessCategory.lowercase()} add-on at ${tier1.roundToInt()}% effective savings to boost average order value.",
                promoCode = "COMBO${tier1.roundToInt()}"
            ),
            AiOfferSuggestion(
                title = "Festival & Celebration Special",
                offerType = "Festival Offer",
                discountPercent = tier2,
                description = "[Sample] Celebrate local festivities with ${tier2.roundToInt()}% off on $prod for ${request.targetCustomers}, ideal for WhatsApp & Instagram stories.",
                promoCode = "FEST${tier2.roundToInt()}"
            ),
            AiOfferSuggestion(
                title = "Repeat Customer Loyalty Perk",
                offerType = "Customer Loyalty Offer",
                discountPercent = tierLoyalty,
                description = "[Sample] Reward returning customers with ${tierLoyalty.roundToInt()}% off their next purchase of $prod when they refer a friend.",
                promoCode = "LOYAL${tierLoyalty.roundToInt()}"
            ),
            AiOfferSuggestion(
                title = "First-Time Visitor Welcome Discount",
                offerType = "Discount Suggestion",
                discountPercent = tier1,
                description = "[Sample] Welcome new ${request.targetCustomers} with an instant ${tier1.roundToInt()}% introductory price drop on $prod.",
                promoCode = "WELCOME${tier1.roundToInt()}"
            )
        )

        return AiOffersResult(offers = offers, isSamplePreview = true)
    }

    override suspend fun generateMarketingAdvice(
        business: BusinessProfileEntity?,
        products: List<ProductEntity>,
        campaigns: List<CampaignEntity>,
        performanceRecords: List<CampaignPerformanceEntity>
    ): AiAdvisorResult {
        delay(700L)
        if (campaigns.isEmpty() || performanceRecords.isEmpty()) {
            val missing = buildString {
                append("Insufficient campaign data to generate reliable recommendations yet. ")
                if (campaigns.isEmpty()) append("Please create at least one marketing campaign first. ")
                if (performanceRecords.isEmpty()) append("Please record actual campaign performance metrics (reach, likes, comments, shares, conversions) in Marketing Analytics so MarketMate AI can analyze real results.")
            }
            return AiAdvisorResult(
                hasSufficientData = false,
                missingDataPrompt = missing,
                isSamplePreview = true
            )
        }

        val totalReach = performanceRecords.sumOf { it.reach }
        val totalEngagements = performanceRecords.sumOf { it.likes + it.comments + it.shares }
        val totalConversions = performanceRecords.sumOf { it.conversions }
        val avgEngagement = if (totalReach > 0) (totalEngagements.toDouble() / totalReach) * 100.0 else 0.0

        val bestRecord = performanceRecords.maxByOrNull {
            if (it.reach > 0) (it.likes + it.comments + it.shares).toDouble() / it.reach else 0.0
        }
        val lowestRecord = performanceRecords.minByOrNull {
            if (it.reach > 0) (it.likes + it.comments + it.shares).toDouble() / it.reach else 0.0
        }

        val bizName = business?.businessName ?: "your business"
        val topProduct = products.firstOrNull()?.name ?: campaigns.first().productName

        val whatWorked = listOfNotNull(
            bestRecord?.let {
                "[Sample] '${it.campaignName}' on ${it.platform} achieved your strongest engagement (${it.likes + it.comments + it.shares} interactions from ${it.reach} reach)."
            },
            if (totalConversions > 0) "[Sample] Recorded $totalConversions total conversions across ${performanceRecords.size} tracked entries." else null
        )

        val needsImprovement = listOfNotNull(
            if (avgEngagement < 3.0) "[Sample] Average engagement rate is ${String.format("%.1f", avgEngagement)}% — try stronger opening hooks and clearer calls-to-action." else "[Sample] Engagement rate (${String.format("%.1f", avgEngagement)}%) is healthy; focus on converting clicks into sales.",
            lowestRecord?.takeIf { it.id != bestRecord?.id }?.let {
                "[Sample] '${it.campaignName}' on ${it.platform} had lower interaction relative to reach (${it.reach}). Test a fresh creative angle or offer."
            }
        )

        val strategies = listOf(
            "Pair ${bestRecord?.platform ?: "Instagram"} posts with direct WhatsApp follow-ups for faster conversion.",
            "Highlight $topProduct with before/after or behind-the-scenes stories for $bizName.",
            "Bundle top-performing items with a capped limited-time incentive in Offers & Discounts."
        )

        val postingTimes = listOf(
            "General recommendation (Instagram / Facebook): Weekdays 12:30 PM–2:00 PM & 7:00 PM–9:00 PM",
            "General recommendation (WhatsApp Status/Broadcast): Morning 9:30 AM–11:00 AM & Evening 6:00 PM–7:30 PM",
            "General recommendation (Weekends): Saturday 10:30 AM–1:00 PM for local shopping plans"
        )

        val betterAudience = "[Sample] Focus on ${business?.targetCustomerGroup ?: "Local Customers"} near ${business?.location ?: "your area"} who engage most on ${bestRecord?.platform ?: "Instagram"}."

        val contentIdeas = listOf(
            "30-second vertical showcase of $topProduct answering the #1 customer question.",
            "Customer testimonial or neighborhood spotlight post building local trust.",
            "Quick WhatsApp poll asking customers which combo/flavor/style they want next."
        )

        val futureCampaigns = listOf(
            "Launch a 7-day '${topProduct} Community Spotlight' campaign on ${bestRecord?.platform ?: "Instagram"}.",
            "Run a weekend VIP repeat-customer offer for past buyers."
        )

        return AiAdvisorResult(
            hasSufficientData = true,
            whatWorkedWell = whatWorked,
            needsImprovement = needsImprovement,
            betterStrategies = strategies,
            postingTimes = postingTimes,
            betterTargetAudience = betterAudience,
            contentIdeas = contentIdeas,
            futureCampaigns = futureCampaigns,
            isSamplePreview = true
        )
    }
}
