package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MarketMateDao {
    // Users
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE id = :userId LIMIT 1")
    fun observeUserById(userId: Long): Flow<UserEntity?>

    // Business Profile
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBusinessProfile(profile: BusinessProfileEntity): Long

    @Query("SELECT * FROM business_profiles WHERE userId = :userId LIMIT 1")
    fun observeBusinessProfile(userId: Long): Flow<BusinessProfileEntity?>

    @Query("SELECT * FROM business_profiles WHERE userId = :userId LIMIT 1")
    suspend fun getBusinessProfileOnce(userId: Long): BusinessProfileEntity?

    // Products
    @Query("SELECT * FROM products WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeProducts(userId: Long): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId AND userId = :userId")
    suspend fun deleteProduct(productId: Long, userId: Long)

    // Generated Content
    @Query("SELECT * FROM generated_contents WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeGeneratedContents(userId: Long): Flow<List<GeneratedContentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGeneratedContent(content: GeneratedContentEntity): Long

    @Query("DELETE FROM generated_contents WHERE id = :contentId AND userId = :userId")
    suspend fun deleteGeneratedContent(contentId: Long, userId: Long)

    // Campaigns
    @Query("SELECT * FROM campaigns WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCampaigns(userId: Long): Flow<List<CampaignEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaign(campaign: CampaignEntity): Long

    @Update
    suspend fun updateCampaign(campaign: CampaignEntity)

    @Query("DELETE FROM campaigns WHERE id = :campaignId AND userId = :userId")
    suspend fun deleteCampaign(campaignId: Long, userId: Long)

    // Customer Insights
    @Query("SELECT * FROM customer_insights WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeCustomerInsights(userId: Long): Flow<List<CustomerInsightEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomerInsight(insight: CustomerInsightEntity): Long

    @Query("DELETE FROM customer_insights WHERE id = :insightId AND userId = :userId")
    suspend fun deleteCustomerInsight(insightId: Long, userId: Long)

    // Promotional Offers
    @Query("SELECT * FROM promotional_offers WHERE userId = :userId ORDER BY createdAt DESC")
    fun observePromotionalOffers(userId: Long): Flow<List<PromotionalOfferEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPromotionalOffer(offer: PromotionalOfferEntity): Long

    @Query("DELETE FROM promotional_offers WHERE id = :offerId AND userId = :userId")
    suspend fun deletePromotionalOffer(offerId: Long, userId: Long)

    // Campaign Performance
    @Query("SELECT * FROM campaign_performance WHERE userId = :userId ORDER BY recordedAt DESC")
    fun observeCampaignPerformance(userId: Long): Flow<List<CampaignPerformanceEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaignPerformance(record: CampaignPerformanceEntity): Long

    @Query("DELETE FROM campaign_performance WHERE id = :recordId AND userId = :userId")
    suspend fun deleteCampaignPerformance(recordId: Long, userId: Long)

    @Query("DELETE FROM products WHERE userId = :userId")
    suspend fun clearProducts(userId: Long)

    @Query("DELETE FROM generated_contents WHERE userId = :userId")
    suspend fun clearGeneratedContents(userId: Long)

    @Query("DELETE FROM campaigns WHERE userId = :userId")
    suspend fun clearCampaigns(userId: Long)

    @Query("DELETE FROM customer_insights WHERE userId = :userId")
    suspend fun clearCustomerInsights(userId: Long)

    @Query("DELETE FROM promotional_offers WHERE userId = :userId")
    suspend fun clearPromotionalOffers(userId: Long)

    @Query("DELETE FROM campaign_performance WHERE userId = :userId")
    suspend fun clearCampaignPerformance(userId: Long)
}
