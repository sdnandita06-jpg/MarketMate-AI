package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.PermanentDrawerSheet
import androidx.compose.material3.PermanentNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MarketMateLogoBadge
import com.example.ui.state.AppDestination
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftOffWhite
import com.example.ui.viewmodel.MarketMateViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MarketMateApp(viewModel: MarketMateViewModel) {
    val activeUserId by viewModel.activeUserId.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    if (activeUserId == null) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            containerColor = SoftOffWhite
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
                WelcomeAuthScreen(
                    isLoading = authLoading,
                    authError = authError,
                    onClearError = viewModel::clearAuthError,
                    onLogin = viewModel::login,
                    onRegisterBusiness = viewModel::registerBusiness
                )
            }
        }
        return
    }

    val currentUserId = activeUserId ?: return
    val currentUser by viewModel.currentUser.collectAsStateWithLifecycle()
    val businessProfile by viewModel.businessProfile.collectAsStateWithLifecycle()
    val products by viewModel.products.collectAsStateWithLifecycle()
    val generatedContents by viewModel.generatedContents.collectAsStateWithLifecycle()
    val campaigns by viewModel.campaigns.collectAsStateWithLifecycle()
    val customerInsights by viewModel.customerInsights.collectAsStateWithLifecycle()
    val promotionalOffers by viewModel.promotionalOffers.collectAsStateWithLifecycle()
    val performanceRecords by viewModel.performanceRecords.collectAsStateWithLifecycle()
    val defaultLanguage by viewModel.defaultLanguage.collectAsStateWithLifecycle()
    val defaultPlatform by viewModel.defaultPlatform.collectAsStateWithLifecycle()

    val contentState by viewModel.contentState.collectAsStateWithLifecycle()
    val campaignPlanState by viewModel.campaignPlanState.collectAsStateWithLifecycle()
    val customerInsightState by viewModel.customerInsightState.collectAsStateWithLifecycle()
    val offersState by viewModel.offersState.collectAsStateWithLifecycle()
    val advisorState by viewModel.advisorState.collectAsStateWithLifecycle()

    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.Dashboard) }
    var showLogoutConfirm by remember { mutableStateOf(false) }

    // Ensure hardware/system back returns to Dashboard from any secondary screen
    BackHandler(enabled = currentDestination != AppDestination.Dashboard) {
        currentDestination = AppDestination.Dashboard
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    val onSelectDestination: (AppDestination) -> Unit = { dest ->
        scope.launch { drawerState.close() }
        if (dest == AppDestination.Logout) {
            showLogoutConfirm = true
        } else {
            currentDestination = dest
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 840.dp

        val drawerBody: @Composable () -> Unit = {
            SidebarContent(
                businessName = businessProfile?.businessName ?: "My Business",
                ownerName = businessProfile?.ownerName ?: currentUser?.ownerName ?: "",
                currentDestination = currentDestination,
                onSelect = onSelectDestination
            )
        }

        val mainContent: @Composable () -> Unit = {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                containerColor = SoftOffWhite,
                topBar = {
                    TopAppBar(
                        title = {
                            Column {
                                Text(
                                    text = currentDestination.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NavySecondary
                                )
                                businessProfile?.businessName?.let { name ->
                                    Text(
                                        text = name,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SlateMuted
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            if (!isWideScreen) {
                                IconButton(
                                    onClick = { scope.launch { drawerState.open() } },
                                    modifier = Modifier.testTag("open_drawer_button")
                                ) {
                                    Icon(Icons.Outlined.Menu, contentDescription = "Open navigation menu", tint = NavySecondary)
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.White
                        )
                    )
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(SoftOffWhite),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 920.dp).fillMaxSize()) {
                        when (currentDestination) {
                            AppDestination.Dashboard -> DashboardScreen(
                                business = businessProfile,
                                products = products,
                                campaigns = campaigns,
                                contents = generatedContents,
                                performanceRecords = performanceRecords,
                                onNavigate = { currentDestination = it }
                            )

                            AppDestination.BusinessProfile -> BusinessProfileScreen(
                                userId = currentUserId,
                                profile = businessProfile,
                                onSaveProfile = viewModel::updateBusinessProfile
                            )

                            AppDestination.Products -> ProductsScreen(
                                business = businessProfile,
                                products = products,
                                onSaveProduct = viewModel::saveProduct,
                                onDeleteProduct = viewModel::deleteProduct
                            )

                            AppDestination.ContentGenerator -> ContentGeneratorScreen(
                                business = businessProfile,
                                products = products,
                                defaultLanguage = defaultLanguage,
                                defaultPlatform = defaultPlatform,
                                contentState = contentState,
                                savedContents = generatedContents,
                                onGenerate = viewModel::generateContent,
                                onSaveContent = viewModel::saveGeneratedContent,
                                onDeleteSavedContent = viewModel::deleteGeneratedContent,
                                onShowMessage = viewModel::showMessage
                            )

                            AppDestination.CampaignPlanner -> CampaignPlannerScreen(
                                business = businessProfile,
                                products = products,
                                campaigns = campaigns,
                                planState = campaignPlanState,
                                onGeneratePlan = viewModel::generateCampaignPlan,
                                onSaveCampaign = { name, productName, objective, targetAudience, budget, duration, platform, status, plan ->
                                    viewModel.saveCampaign(
                                        name = name,
                                        productName = productName,
                                        objective = objective,
                                        targetAudience = targetAudience,
                                        budget = budget,
                                        duration = duration,
                                        platform = platform,
                                        status = status,
                                        plan = plan
                                    )
                                },
                                onUpdateCampaign = viewModel::updateExistingCampaign,
                                onDeleteCampaign = viewModel::deleteCampaign
                            )

                            AppDestination.CustomerInsights -> CustomerInsightsScreen(
                                business = businessProfile,
                                products = products,
                                insightState = customerInsightState,
                                savedInsights = customerInsights,
                                onAnalyzeCustomers = viewModel::analyzeCustomers,
                                onSaveInsight = viewModel::saveCustomerInsight,
                                onDeleteInsight = viewModel::deleteCustomerInsight
                            )

                            AppDestination.OffersDiscounts -> OffersDiscountsScreen(
                                business = businessProfile,
                                products = products,
                                offersState = offersState,
                                savedOffers = promotionalOffers,
                                onGenerateOffers = viewModel::generateOffers,
                                onSaveOffer = viewModel::saveOffer,
                                onDeleteOffer = viewModel::deleteOffer
                            )

                            AppDestination.Analytics -> AnalyticsScreen(
                                campaigns = campaigns,
                                contents = generatedContents,
                                performanceRecords = performanceRecords,
                                onRecordPerformance = viewModel::savePerformanceRecord,
                                onDeletePerformance = viewModel::deletePerformanceRecord
                            )

                            AppDestination.Advisor -> AdvisorScreen(
                                campaigns = campaigns,
                                performanceRecords = performanceRecords,
                                advisorState = advisorState,
                                onGenerateAdvice = viewModel::generateAdvisorInsights,
                                onNavigate = { currentDestination = it }
                            )

                            AppDestination.Settings -> SettingsScreen(
                                user = currentUser,
                                defaultLanguage = defaultLanguage,
                                defaultPlatform = defaultPlatform,
                                onSelectDefaultLanguage = viewModel::setDefaultLanguage,
                                onSelectDefaultPlatform = viewModel::setDefaultPlatform,
                                onClearAllData = viewModel::clearAllUserData
                            )

                            AppDestination.Logout -> Unit
                        }
                    }
                }
            }
        }

        if (isWideScreen) {
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(272.dp),
                        drawerContainerColor = Color.White
                    ) {
                        drawerBody()
                    }
                },
                content = mainContent
            )
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(292.dp),
                        drawerContainerColor = Color.White
                    ) {
                        drawerBody()
                    }
                },
                content = mainContent
            )
        }
    }

    if (showLogoutConfirm) {
        ConfirmActionDialog(
            title = "Log Out?",
            message = "Your saved products, campaigns, content, and analytics remain safely stored for when you log back in.",
            confirmLabel = "Log Out",
            isDestructive = false,
            onConfirm = {
                showLogoutConfirm = false
                currentDestination = AppDestination.Dashboard
                viewModel.logout()
            },
            onDismiss = { showLogoutConfirm = false }
        )
    }
}

@Composable
private fun SidebarContent(
    businessName: String,
    ownerName: String,
    currentDestination: AppDestination,
    onSelect: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 16.dp)
    ) {
        MarketMateLogoBadge(compact = true, modifier = Modifier.padding(horizontal = 8.dp))
        Spacer(modifier = Modifier.height(12.dp))
        Surface(
            color = SoftOffWhite,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp)
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(businessName, style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                if (ownerName.isNotBlank()) {
                    Text(ownerName, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = SlateBorder)
        Spacer(modifier = Modifier.height(8.dp))

        AppDestination.entries.forEach { dest ->
            if (dest == AppDestination.Settings) {
                Spacer(modifier = Modifier.height(6.dp))
                HorizontalDivider(color = SlateBorder)
                Spacer(modifier = Modifier.height(6.dp))
            }
            val isLogout = dest == AppDestination.Logout
            NavigationDrawerItem(
                selected = currentDestination == dest,
                onClick = { onSelect(dest) },
                icon = {
                    Icon(
                        imageVector = dest.icon,
                        contentDescription = dest.title,
                        tint = if (isLogout) ErrorRed else if (currentDestination == dest) EmeraldDark else SlateMuted
                    )
                },
                label = {
                    Text(
                        text = dest.title,
                        color = if (isLogout) ErrorRed else if (currentDestination == dest) EmeraldDark else NavySecondary
                    )
                },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MintAccent,
                    unselectedContainerColor = Color.Transparent
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .padding(vertical = 2.dp)
                    .testTag("nav_${dest.route}")
            )
        }
    }
}
