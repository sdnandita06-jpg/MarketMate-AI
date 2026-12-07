package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.local.CustomerInsightEntity
import com.example.data.local.GeneratedContentEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PromotionalOfferEntity
import com.example.data.local.UserEntity
import com.example.data.repository.AiAdvisorResult
import com.example.data.repository.AiCampaignPlanResult
import com.example.data.repository.AiContentResult
import com.example.data.repository.AiCustomerInsightResult
import com.example.data.repository.AiOffersResult
import com.example.data.repository.AiRepository
import com.example.data.repository.CampaignPlanRequest
import com.example.data.repository.ContentGenerationRequest
import com.example.data.repository.CustomerInsightRequest
import com.example.data.repository.MarketMateRepository
import com.example.data.repository.OfferGenerationRequest
import com.example.data.repository.RegistrationInput
import com.example.ui.state.UiState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MarketMateViewModel(
    private val repository: MarketMateRepository,
    private val aiRepository: AiRepository
) : ViewModel() {

    val isLiveGeminiEnabled: Boolean = aiRepository.isLiveGeminiEnabled

    val activeUserId: StateFlow<Long?> = repository.activeUserIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val defaultLanguage: StateFlow<String> = repository.defaultLanguageFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "English")

    val defaultPlatform: StateFlow<String> = repository.defaultPlatformFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Instagram")

    val currentUser: StateFlow<UserEntity?> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(null) else repository.observeUser(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val businessProfile: StateFlow<BusinessProfileEntity?> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(null) else repository.observeBusinessProfile(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val products: StateFlow<List<ProductEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeProducts(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val generatedContents: StateFlow<List<GeneratedContentEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeGeneratedContents(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val campaigns: StateFlow<List<CampaignEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeCampaigns(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerInsights: StateFlow<List<CustomerInsightEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeCustomerInsights(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val promotionalOffers: StateFlow<List<PromotionalOfferEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observePromotionalOffers(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val performanceRecords: StateFlow<List<CampaignPerformanceEntity>> = activeUserId.flatMapLatest { uid ->
        if (uid == null) flowOf(emptyList()) else repository.observeCampaignPerformance(uid)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _contentState = MutableStateFlow<UiState<AiContentResult>>(UiState.Idle)
    val contentState: StateFlow<UiState<AiContentResult>> = _contentState.asStateFlow()

    private val _campaignPlanState = MutableStateFlow<UiState<AiCampaignPlanResult>>(UiState.Idle)
    val campaignPlanState: StateFlow<UiState<AiCampaignPlanResult>> = _campaignPlanState.asStateFlow()

    private val _customerInsightState = MutableStateFlow<UiState<AiCustomerInsightResult>>(UiState.Idle)
    val customerInsightState: StateFlow<UiState<AiCustomerInsightResult>> = _customerInsightState.asStateFlow()

    private val _offersState = MutableStateFlow<UiState<AiOffersResult>>(UiState.Idle)
    val offersState: StateFlow<UiState<AiOffersResult>> = _offersState.asStateFlow()

    private val _advisorState = MutableStateFlow<UiState<AiAdvisorResult>>(UiState.Idle)
    val advisorState: StateFlow<UiState<AiAdvisorResult>> = _advisorState.asStateFlow()

    fun clearAuthError() {
        _authError.value = null
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun showMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun registerBusiness(input: RegistrationInput) {
        if (_authLoading.value) return
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = repository.registerBusinessAccount(input)
            _authLoading.value = false
            result.onFailure { err ->
                _authError.value = err.message ?: "Registration failed."
            }.onSuccess {
                _snackbarMessage.value = "Business registered! Welcome to MarketMate AI."
            }
        }
    }

    fun login(email: String, password: String) {
        if (_authLoading.value) return
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val result = repository.login(email, password)
            _authLoading.value = false
            result.onFailure { err ->
                _authError.value = err.message ?: "Login failed."
            }.onSuccess {
                _snackbarMessage.value = "Welcome back!"
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _contentState.value = UiState.Idle
            _campaignPlanState.value = UiState.Idle
            _customerInsightState.value = UiState.Idle
            _offersState.value = UiState.Idle
            _advisorState.value = UiState.Idle
        }
    }

    fun updateBusinessProfile(profile: BusinessProfileEntity) {
        viewModelScope.launch {
            repository.saveBusinessProfile(profile)
            _snackbarMessage.value = "Business profile saved."
        }
    }

    fun saveProduct(
        id: Long = 0L,
        name: String,
        description: String,
        category: String,
        price: Double,
        imageUri: String,
        targetAudience: String,
        specialFeatures: String,
        availableDiscount: String
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.saveProduct(
                ProductEntity(
                    id = id,
                    userId = uid,
                    name = name.trim(),
                    description = description.trim(),
                    category = category.trim(),
                    price = price,
                    imageUri = imageUri.trim(),
                    targetAudience = targetAudience.trim(),
                    specialFeatures = specialFeatures.trim(),
                    availableDiscount = availableDiscount.trim()
                )
            )
            _snackbarMessage.value = if (id == 0L) "Product added." else "Product updated."
        }
    }

    fun deleteProduct(productId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteProduct(productId, uid)
            _snackbarMessage.value = "Product deleted."
        }
    }

    fun generateContent(request: ContentGenerationRequest) {
        if (_contentState.value is UiState.Loading) return
        viewModelScope.launch {
            _contentState.value = UiState.Loading
            try {
                val result = aiRepository.generateMarketingContent(request)
                _contentState.value = UiState.Success(result)
            } catch (e: Exception) {
                _contentState.value = UiState.Error(e.message ?: "Failed to generate content.")
            }
        }
    }

    fun saveGeneratedContent(
        productId: Long?,
        productName: String,
        platform: String,
        language: String,
        tone: String,
        result: AiContentResult
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.saveGeneratedContent(
                GeneratedContentEntity(
                    userId = uid,
                    productId = productId,
                    productName = productName,
                    platform = platform,
                    language = language,
                    tone = tone,
                    caption = result.caption,
                    headline = result.headline,
                    productDescription = result.productDescription,
                    hashtags = result.hashtags,
                    callToAction = result.callToAction,
                    whatsappMessage = result.whatsappMessage,
                    isSamplePreview = result.isSamplePreview
                )
            )
            _snackbarMessage.value = "Generated content saved to library."
        }
    }

    fun deleteGeneratedContent(contentId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteGeneratedContent(contentId, uid)
            _snackbarMessage.value = "Saved content removed."
        }
    }

    fun generateCampaignPlan(request: CampaignPlanRequest) {
        if (_campaignPlanState.value is UiState.Loading) return
        viewModelScope.launch {
            _campaignPlanState.value = UiState.Loading
            try {
                val result = aiRepository.generateCampaignPlan(request)
                _campaignPlanState.value = UiState.Success(result)
            } catch (e: Exception) {
                _campaignPlanState.value = UiState.Error(e.message ?: "Failed to generate campaign plan.")
            }
        }
    }

    fun saveCampaign(
        id: Long = 0L,
        name: String,
        productName: String,
        objective: String,
        targetAudience: String,
        budget: Double,
        duration: String,
        platform: String,
        status: String,
        plan: AiCampaignPlanResult
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.saveCampaign(
                CampaignEntity(
                    id = id,
                    userId = uid,
                    name = name.trim(),
                    productName = productName.trim(),
                    objective = objective,
                    targetAudience = targetAudience.trim(),
                    budget = budget,
                    duration = duration.trim(),
                    platform = platform,
                    status = status,
                    strategy = plan.strategy,
                    recommendedPlatform = plan.recommendedPlatform,
                    suggestedContent = plan.suggestedContent,
                    recommendedOffers = plan.recommendedOffers,
                    budgetAllocation = plan.budgetAllocation,
                    expectedGoals = plan.expectedGoals,
                    isSamplePreview = plan.isSamplePreview
                )
            )
            _snackbarMessage.value = if (id == 0L) "Campaign saved." else "Campaign updated."
        }
    }

    fun updateExistingCampaign(campaign: CampaignEntity) {
        viewModelScope.launch {
            repository.saveCampaign(campaign)
            _snackbarMessage.value = "Campaign updated."
        }
    }

    fun deleteCampaign(campaignId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteCampaign(campaignId, uid)
            _snackbarMessage.value = "Campaign deleted."
        }
    }

    fun analyzeCustomers(request: CustomerInsightRequest) {
        if (_customerInsightState.value is UiState.Loading) return
        viewModelScope.launch {
            _customerInsightState.value = UiState.Loading
            try {
                val result = aiRepository.analyzeCustomerSegments(request)
                _customerInsightState.value = UiState.Success(result)
            } catch (e: Exception) {
                _customerInsightState.value = UiState.Error(e.message ?: "Failed to analyze customer segments.")
            }
        }
    }

    fun saveCustomerInsight(
        request: CustomerInsightRequest,
        result: AiCustomerInsightResult
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val top = result.segments.take(3)
            repository.saveCustomerInsight(
                CustomerInsightEntity(
                    userId = uid,
                    productOrService = request.productOrService,
                    location = request.location,
                    price = request.price,
                    businessCategory = request.businessCategory,
                    segmentsSummary = top.joinToString(", ") { "${it.segmentName} (${it.affinityScore}%)" },
                    topInterests = top.joinToString(" | ") { it.interests },
                    buyingPreferences = top.joinToString(" | ") { it.buyingPreferences },
                    suitablePlatforms = top.joinToString(", ") { it.suitablePlatforms },
                    promotionalStrategies = top.joinToString("\n") { "• ${it.segmentName}: ${it.promotionalStrategy}" },
                    isSamplePreview = result.isSamplePreview
                )
            )
            _snackbarMessage.value = "Customer insights saved."
        }
    }

    fun deleteCustomerInsight(insightId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteCustomerInsight(insightId, uid)
            _snackbarMessage.value = "Customer insight removed."
        }
    }

    fun generateOffers(request: OfferGenerationRequest) {
        if (_offersState.value is UiState.Loading) return
        viewModelScope.launch {
            _offersState.value = UiState.Loading
            try {
                val result = aiRepository.generatePromotionalOffers(request)
                _offersState.value = UiState.Success(result)
            } catch (e: Exception) {
                _offersState.value = UiState.Error(e.message ?: "Failed to generate offers.")
            }
        }
    }

    fun saveOffer(
        request: OfferGenerationRequest,
        suggestion: com.example.data.repository.AiOfferSuggestion
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            val cappedDiscount = suggestion.discountPercent.coerceAtMost(request.maxDiscountBudget)
            repository.savePromotionalOffer(
                PromotionalOfferEntity(
                    userId = uid,
                    productName = request.productName,
                    originalPrice = request.originalPrice,
                    businessCategory = request.businessCategory,
                    targetCustomers = request.targetCustomers,
                    maxDiscountBudget = request.maxDiscountBudget,
                    title = suggestion.title,
                    offerType = suggestion.offerType,
                    discountPercent = cappedDiscount,
                    description = suggestion.description,
                    promoCode = suggestion.promoCode,
                    isSamplePreview = true
                )
            )
            _snackbarMessage.value = "Offer '${suggestion.title}' saved."
        }
    }

    fun deleteOffer(offerId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deletePromotionalOffer(offerId, uid)
            _snackbarMessage.value = "Offer deleted."
        }
    }

    fun savePerformanceRecord(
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
    ) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.saveCampaignPerformance(
                CampaignPerformanceEntity(
                    userId = uid,
                    campaignId = campaignId,
                    campaignName = campaignName,
                    platform = platform,
                    reach = reach,
                    views = views,
                    likes = likes,
                    comments = comments,
                    shares = shares,
                    clicks = clicks,
                    conversions = conversions
                )
            )
            _snackbarMessage.value = "Performance metrics recorded."
        }
    }

    fun deletePerformanceRecord(recordId: Long) {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.deleteCampaignPerformance(recordId, uid)
            _snackbarMessage.value = "Performance entry deleted."
        }
    }

    fun generateAdvisorInsights() {
        if (_advisorState.value is UiState.Loading) return
        viewModelScope.launch {
            _advisorState.value = UiState.Loading
            try {
                val result = aiRepository.generateMarketingAdvice(
                    business = businessProfile.value,
                    products = products.value,
                    campaigns = campaigns.value,
                    performanceRecords = performanceRecords.value
                )
                _advisorState.value = UiState.Success(result)
            } catch (e: Exception) {
                _advisorState.value = UiState.Error(e.message ?: "Failed to analyze marketing performance.")
            }
        }
    }

    fun setDefaultLanguage(language: String) {
        viewModelScope.launch {
            repository.setDefaultLanguage(language)
            _snackbarMessage.value = "Default language set to $language."
        }
    }

    fun setDefaultPlatform(platform: String) {
        viewModelScope.launch {
            repository.setDefaultPlatform(platform)
            _snackbarMessage.value = "Default platform set to $platform."
        }
    }

    fun clearAllUserData() {
        val uid = activeUserId.value ?: return
        viewModelScope.launch {
            repository.clearAllBusinessData(uid)
            _snackbarMessage.value = "All business records cleared."
        }
    }

    companion object {
        fun calculateEngagementRate(likes: Int, comments: Int, shares: Int, reach: Int): Double {
            if (reach <= 0) return 0.0
            return ((likes + comments + shares).toDouble() / reach.toDouble()) * 100.0
        }

        fun provideFactory(
            repository: MarketMateRepository,
            aiRepository: AiRepository
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return MarketMateViewModel(repository, aiRepository) as T
            }
        }
    }
}
