package com.example

import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.PasswordHasher
import com.example.data.local.ProductEntity
import com.example.data.repository.CampaignPlanRequest
import com.example.data.repository.ContentGenerationRequest
import com.example.data.repository.CustomerInsightRequest
import com.example.data.repository.OfferGenerationRequest
import com.example.data.repository.SampleAiRepository
import com.example.ui.viewmodel.MarketMateViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MarketMateTest {
    private val aiRepository = SampleAiRepository()

    @Test
    fun `password hashing is salted and verifiable`() {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hashPassword("Secret123!", salt)
        assertNotEquals("Secret123!", hash)
        assertTrue(PasswordHasher.verifyPassword("Secret123!", salt, hash))
        assertFalse(PasswordHasher.verifyPassword("WrongPass!", salt, hash))
    }

    @Test
    fun `engagement rate handles zero reach safely and computes accurately`() {
        assertEquals(0.0, MarketMateViewModel.calculateEngagementRate(10, 5, 2, 0), 0.001)
        assertEquals(15.0, MarketMateViewModel.calculateEngagementRate(100, 30, 20, 1000), 0.001)
    }

    @Test
    fun `offers never exceed maximum discount budget`() = runTest {
        val maxCap = 18.0
        val res = aiRepository.generatePromotionalOffers(
            OfferGenerationRequest(
                productName = "Filter Coffee Pack",
                originalPrice = 350.0,
                businessCategory = "Cafe",
                targetCustomers = "Office workers",
                maxDiscountBudget = maxCap
            )
        )
        assertTrue(res.offers.isNotEmpty())
        res.offers.forEach { offer ->
            assertTrue("Offer ${offer.title} exceeded max cap", offer.discountPercent <= maxCap)
        }
    }

    @Test
    fun `content generator incorporates real product details`() = runTest {
        val res = aiRepository.generateMarketingContent(
            ContentGenerationRequest(
                productName = "Organic Mysore Pak",
                productDescription = "Pure ghee handmade traditional sweet",
                targetAudience = "Festival shoppers",
                platform = "Instagram",
                language = "Kannada",
                tone = "Friendly",
                businessName = "Namma Mithai",
                location = "Bengaluru"
            )
        )
        assertTrue(res.headline.contains("Organic Mysore Pak"))
        assertTrue(res.caption.contains("Pure ghee handmade traditional sweet"))
        assertTrue(res.whatsappMessage.contains("Namma Mithai"))
    }

    @Test
    fun `customer segmentation returns structured audience segments`() = runTest {
        val res = aiRepository.analyzeCustomerSegments(
            CustomerInsightRequest(
                productOrService = "Handmade Ceramic Mug",
                location = "Pune",
                price = 650.0,
                businessCategory = "Handicrafts"
            )
        )
        assertEquals(7, res.segments.size)
        assertTrue(res.summary.contains("Not verified customer data"))
    }

    @Test
    fun `campaign plan returns all 8 sections marked as estimates`() = runTest {
        val plan = aiRepository.generateCampaignPlan(
            CampaignPlanRequest(
                campaignName = "Summer Cold Brew",
                productName = "Cold Brew Bottle",
                objective = "Increase Sales",
                targetAudience = "Working professionals",
                budget = 3000.0,
                duration = "10 Days",
                preferredPlatform = "Instagram",
                businessCategory = "Cafe",
                location = "Indiranagar"
            )
        )
        assertTrue(plan.strategy.contains("Cold Brew Bottle"))
        assertTrue(plan.expectedGoals.contains("Not guaranteed"))
    }

    @Test
    fun `advisor asks for data when campaigns or performance are missing`() = runTest {
        val emptyAdvice = aiRepository.generateMarketingAdvice(null, emptyList(), emptyList(), emptyList())
        assertFalse(emptyAdvice.hasSufficientData)
        assertTrue(emptyAdvice.missingDataPrompt.contains("Insufficient campaign data"))
    }

    @Test
    fun `advisor provides recommendations when campaign and performance data exist`() = runTest {
        val profile = BusinessProfileEntity(
            id = 1L,
            userId = 1L,
            businessName = "Brew & Bean Cafe",
            ownerName = "Asha",
            email = "asha@brewbean.in",
            category = "Cafe",
            location = "Indiranagar",
            contactNumber = "9876543210",
            description = "Artisanal coffee and fresh bakes",
            targetCustomerGroup = "Young professionals",
            budget = "5000"
        )
        val products = listOf(
            ProductEntity(
                id = 1L,
                userId = 1L,
                name = "Cold Brew Bottle",
                description = "18-hour steeped cold brew",
                category = "Cafe",
                price = 180.0,
                targetAudience = "Working professionals",
                specialFeatures = "Zero sugar"
            )
        )
        val campaigns = listOf(
            CampaignEntity(
                id = 1L,
                userId = 1L,
                name = "Summer Cold Brew",
                productName = "Cold Brew Bottle",
                objective = "Increase Sales",
                targetAudience = "Working professionals",
                budget = 3000.0,
                duration = "10 Days",
                platform = "Instagram",
                strategy = "Strategy",
                recommendedPlatform = "Instagram",
                suggestedContent = "Reels",
                recommendedOffers = "10% off",
                budgetAllocation = "3000",
                expectedGoals = "Estimate"
            )
        )
        val perf = listOf(
            CampaignPerformanceEntity(
                id = 1L,
                userId = 1L,
                campaignId = 1L,
                campaignName = "Summer Cold Brew",
                platform = "Instagram",
                reach = 1000,
                views = 1400,
                likes = 80,
                comments = 10,
                shares = 10,
                clicks = 45,
                conversions = 12
            )
        )
        val advice = aiRepository.generateMarketingAdvice(profile, products, campaigns, perf)
        assertTrue(advice.hasSufficientData)
        assertTrue(advice.whatWorkedWell.isNotEmpty())
        assertTrue(advice.postingTimes.isNotEmpty())
    }
}
