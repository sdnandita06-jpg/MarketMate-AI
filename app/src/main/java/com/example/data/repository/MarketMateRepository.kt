package com.example.data.repository

import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.CustomerInsightEntity
import com.example.data.local.GeneratedContentEntity
import com.example.data.local.MarketMateDao
import com.example.data.local.PasswordHasher
import com.example.data.local.ProductEntity
import com.example.data.local.PromotionalOfferEntity
import com.example.data.local.SessionManager
import com.example.data.local.UserEntity
import kotlinx.coroutines.flow.Flow

data class RegistrationInput(
    val businessName: String,
    val ownerName: String,
    val email: String,
    val password: String,
    val category: String,
    val location: String,
    val contactNumber: String,
    val description: String,
    val targetCustomerGroup: String,
    val budget: String
)

class MarketMateRepository(
    private val dao: MarketMateDao,
    private val sessionManager: SessionManager
) {
    val activeUserIdFlow: Flow<Long?> = sessionManager.activeUserIdFlow
    val defaultLanguageFlow: Flow<String> = sessionManager.defaultLanguageFlow
    val defaultPlatformFlow: Flow<String> = sessionManager.defaultPlatformFlow

    suspend fun registerBusinessAccount(input: RegistrationInput): Result<Long> {
        return try {
            val normalizedEmail = input.email.trim().lowercase()
            val existing = dao.getUserByEmail(normalizedEmail)
            if (existing != null) {
                return Result.failure(IllegalStateException("An account with this email already exists. Please log in."))
            }
            val salt = PasswordHasher.generateSalt()
            val hash = PasswordHasher.hashPassword(input.password, salt)
            val userId = dao.insertUser(
                UserEntity(
                    ownerName = input.ownerName.trim(),
                    email = normalizedEmail,
                    passwordHash = hash,
                    salt = salt
                )
            )
            dao.upsertBusinessProfile(
                BusinessProfileEntity(
                    userId = userId,
                    businessName = input.businessName.trim(),
                    ownerName = input.ownerName.trim(),
                    email = normalizedEmail,
                    category = input.category.trim(),
                    location = input.location.trim(),
                    contactNumber = input.contactNumber.trim(),
                    description = input.description.trim(),
                    targetCustomerGroup = input.targetCustomerGroup.trim(),
                    budget = input.budget.trim()
                )
            )
            sessionManager.setActiveUserId(userId)
            Result.success(userId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(email: String, password: String): Result<Long> {
        return try {
            val normalizedEmail = email.trim().lowercase()
            val user = dao.getUserByEmail(normalizedEmail)
                ?: return Result.failure(IllegalArgumentException("No account found for $normalizedEmail."))
            val valid = PasswordHasher.verifyPassword(password, user.salt, user.passwordHash)
            if (!valid) {
                return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
            }
            sessionManager.setActiveUserId(user.id)
            Result.success(user.id)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun logout() {
        sessionManager.clearSession()
    }

    suspend fun setDefaultLanguage(language: String) = sessionManager.setDefaultLanguage(language)
    suspend fun setDefaultPlatform(platform: String) = sessionManager.setDefaultPlatform(platform)

    fun observeUser(userId: Long): Flow<UserEntity?> = dao.observeUserById(userId)
    fun observeBusinessProfile(userId: Long): Flow<BusinessProfileEntity?> = dao.observeBusinessProfile(userId)
    fun observeProducts(userId: Long): Flow<List<ProductEntity>> = dao.observeProducts(userId)
    fun observeGeneratedContents(userId: Long): Flow<List<GeneratedContentEntity>> = dao.observeGeneratedContents(userId)
    fun observeCampaigns(userId: Long): Flow<List<CampaignEntity>> = dao.observeCampaigns(userId)
    fun observeCustomerInsights(userId: Long): Flow<List<CustomerInsightEntity>> = dao.observeCustomerInsights(userId)
    fun observePromotionalOffers(userId: Long): Flow<List<PromotionalOfferEntity>> = dao.observePromotionalOffers(userId)
    fun observeCampaignPerformance(userId: Long): Flow<List<CampaignPerformanceEntity>> = dao.observeCampaignPerformance(userId)

    suspend fun saveBusinessProfile(profile: BusinessProfileEntity) {
        dao.upsertBusinessProfile(profile.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun saveProduct(product: ProductEntity) {
        if (product.id == 0L) {
            dao.insertProduct(product)
        } else {
            dao.updateProduct(product)
        }
    }

    suspend fun deleteProduct(productId: Long, userId: Long) = dao.deleteProduct(productId, userId)

    suspend fun saveGeneratedContent(content: GeneratedContentEntity): Long = dao.insertGeneratedContent(content)
    suspend fun deleteGeneratedContent(contentId: Long, userId: Long) = dao.deleteGeneratedContent(contentId, userId)

    suspend fun saveCampaign(campaign: CampaignEntity): Long {
        return if (campaign.id == 0L) {
            dao.insertCampaign(campaign)
        } else {
            dao.updateCampaign(campaign)
            campaign.id
        }
    }

    suspend fun deleteCampaign(campaignId: Long, userId: Long) = dao.deleteCampaign(campaignId, userId)

    suspend fun saveCustomerInsight(insight: CustomerInsightEntity): Long = dao.insertCustomerInsight(insight)
    suspend fun deleteCustomerInsight(insightId: Long, userId: Long) = dao.deleteCustomerInsight(insightId, userId)

    suspend fun savePromotionalOffer(offer: PromotionalOfferEntity): Long = dao.insertPromotionalOffer(offer)
    suspend fun deletePromotionalOffer(offerId: Long, userId: Long) = dao.deletePromotionalOffer(offerId, userId)

    suspend fun saveCampaignPerformance(record: CampaignPerformanceEntity): Long = dao.insertCampaignPerformance(record)
    suspend fun deleteCampaignPerformance(recordId: Long, userId: Long) = dao.deleteCampaignPerformance(recordId, userId)

    suspend fun clearAllBusinessData(userId: Long) {
        dao.clearProducts(userId)
        dao.clearGeneratedContents(userId)
        dao.clearCampaigns(userId)
        dao.clearCustomerInsights(userId)
        dao.clearPromotionalOffers(userId)
        dao.clearCampaignPerformance(userId)
    }
}
