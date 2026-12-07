package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.CustomerInsightEntity
import com.example.data.local.ProductEntity
import com.example.data.repository.AiCustomerInsightResult
import com.example.data.repository.CustomerInsightRequest
import com.example.ui.components.BarChartPoint
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.components.SimpleBarChartCard
import com.example.ui.state.MarketingConstants
import com.example.ui.state.UiState
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted

@Composable
fun CustomerInsightsScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    insightState: UiState<AiCustomerInsightResult>,
    savedInsights: List<CustomerInsightEntity>,
    onAnalyzeCustomers: (CustomerInsightRequest) -> Unit,
    onSaveInsight: (CustomerInsightRequest, AiCustomerInsightResult) -> Unit,
    onDeleteInsight: (Long) -> Unit
) {
    var productOrService by remember(products) { mutableStateOf(products.firstOrNull()?.name ?: "") }
    var location by remember(business) { mutableStateOf(business?.location ?: "") }
    var priceText by remember(products) { mutableStateOf(products.firstOrNull()?.price?.toInt()?.toString() ?: "499") }
    var businessCategory by remember(business) {
        mutableStateOf(business?.category ?: MarketingConstants.businessCategories.first())
    }
    var validationError by remember { mutableStateOf<String?>(null) }
    var lastRequest by remember { mutableStateOf<CustomerInsightRequest?>(null) }
    var insightToDelete by remember { mutableStateOf<CustomerInsightEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SampleAiNoticeBanner(
            extraMessage = "Audience segments shown here are AI-generated audience suggestions, not verified customer data."
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("AI Customer Segmentation", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                Text(
                    "Discover potential customer segments, interests, buying habits, and best outreach channels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )

                if (validationError != null) {
                    Surface(color = ErrorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(validationError.orEmpty(), color = Color(0xFF7F1D1D), modifier = Modifier.padding(12.dp))
                    }
                }

                OutlinedTextField(
                    value = productOrService,
                    onValueChange = { productOrService = it; validationError = null },
                    label = { Text("Product or Service *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("insight_product_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = location,
                        onValueChange = { location = it; validationError = null },
                        label = { Text("Location *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("insight_location_input")
                    )
                    OutlinedTextField(
                        value = priceText,
                        onValueChange = { priceText = it; validationError = null },
                        label = { Text("Price (₹) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("insight_price_input")
                    )
                }
                MarketMateDropdown(
                    label = "Business Category *",
                    options = MarketingConstants.businessCategories,
                    selectedOption = businessCategory,
                    onOptionSelected = { businessCategory = it }
                )

                Button(
                    onClick = {
                        val price = priceText.toDoubleOrNull()
                        when {
                            productOrService.isBlank() -> validationError = "Enter a Product or Service."
                            location.isBlank() -> validationError = "Enter a Location."
                            price == null || price < 0.0 -> validationError = "Enter a valid Price."
                            else -> {
                                validationError = null
                                val req = CustomerInsightRequest(productOrService, location, price, businessCategory)
                                lastRequest = req
                                onAnalyzeCustomers(req)
                            }
                        }
                    },
                    enabled = insightState !is UiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("analyze_customers_button")
                ) {
                    if (insightState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyzing...")
                    } else {
                        Icon(Icons.Outlined.Groups, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Find Target Customers")
                    }
                }
            }
        }

        when (insightState) {
            is UiState.Error -> {
                Surface(color = ErrorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(insightState.message, color = Color(0xFF7F1D1D), modifier = Modifier.padding(14.dp))
                }
            }

            is UiState.Success -> {
                val res = insightState.data
                Text(res.summary, style = MaterialTheme.typography.bodyMedium, color = NavySecondary)

                SimpleBarChartCard(
                    title = "Estimated Audience Fit Score",
                    subtitle = "AI-generated audience suggestions (not verified customer data)",
                    points = res.segments.take(5).mapIndexed { i, seg ->
                        BarChartPoint(
                            label = seg.segmentName.split(" ").first(),
                            value = seg.affinityScore.toFloat(),
                            color = if (i == 0) EmeraldPrimary else NavySecondary.copy(alpha = 0.78f)
                        )
                    }
                )

                res.segments.forEach { seg ->
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(seg.segmentName, style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                                Surface(color = MintAccent, shape = RoundedCornerShape(99.dp)) {
                                    Text(
                                        "Est. Fit ${seg.affinityScore}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldDark,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Text("Interests: ${seg.interests}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            Text("Buying Preferences: ${seg.buyingPreferences}", style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            Text("Platforms: ${seg.suitablePlatforms}", style = MaterialTheme.typography.labelMedium, color = EmeraldPrimary)
                            Text("Strategy: ${seg.promotionalStrategy}", style = MaterialTheme.typography.bodySmall, color = NavySecondary)
                        }
                    }
                }

                lastRequest?.let { req ->
                    Button(
                        onClick = { onSaveInsight(req, res) },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_insight_button")
                    ) {
                        Icon(Icons.Outlined.BookmarkAdded, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Save Customer Insights")
                    }
                }
            }

            else -> Unit
        }

        Text("Saved Insights (${savedInsights.size})", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
        savedInsights.forEach { saved ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${saved.productOrService} (${saved.location})", style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                        IconButton(onClick = { insightToDelete = saved }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete insight", tint = ErrorRed)
                        }
                    }
                    Text("Top Segments: ${saved.segmentsSummary}", style = MaterialTheme.typography.bodySmall, color = EmeraldPrimary)
                    Text(saved.promotionalStrategies, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    insightToDelete?.let { ins ->
        ConfirmActionDialog(
            title = "Delete Insight?",
            message = "Remove saved audience insights for \"${ins.productOrService}\"?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteInsight(ins.id)
                insightToDelete = null
            },
            onDismiss = { insightToDelete = null }
        )
    }
}
