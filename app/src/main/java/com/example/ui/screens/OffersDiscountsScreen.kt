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
import androidx.compose.material.icons.outlined.LocalOffer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.ProductEntity
import com.example.data.local.PromotionalOfferEntity
import com.example.data.repository.AiOfferSuggestion
import com.example.data.repository.AiOffersResult
import com.example.data.repository.OfferGenerationRequest
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.SampleAiNoticeBanner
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
fun OffersDiscountsScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    offersState: UiState<AiOffersResult>,
    savedOffers: List<PromotionalOfferEntity>,
    onGenerateOffers: (OfferGenerationRequest) -> Unit,
    onSaveOffer: (OfferGenerationRequest, AiOfferSuggestion) -> Unit,
    onDeleteOffer: (Long) -> Unit
) {
    var productName by remember(products) { mutableStateOf(products.firstOrNull()?.name ?: "") }
    var originalPriceText by remember(products) { mutableStateOf(products.firstOrNull()?.price?.toInt()?.toString() ?: "500") }
    var category by remember(business) { mutableStateOf(business?.category ?: MarketingConstants.businessCategories.first()) }
    var targetCustomers by remember(business) { mutableStateOf(business?.targetCustomerGroup ?: "") }
    var maxDiscountText by remember { mutableStateOf("20") }
    var validationError by remember { mutableStateOf<String?>(null) }
    var lastRequest by remember { mutableStateOf<OfferGenerationRequest?>(null) }
    var offerToDelete by remember { mutableStateOf<PromotionalOfferEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SampleAiNoticeBanner(
            extraMessage = "Every generated discount strictly respects your Maximum Discount Budget (%) cap."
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
                Text("AI Offers & Discounts Generator", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)

                if (validationError != null) {
                    Surface(color = ErrorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(validationError.orEmpty(), color = Color(0xFF7F1D1D), modifier = Modifier.padding(12.dp))
                    }
                }

                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it; validationError = null },
                    label = { Text("Product Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("offer_product_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = originalPriceText,
                        onValueChange = { originalPriceText = it; validationError = null },
                        label = { Text("Original Price (₹) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("offer_price_input")
                    )
                    OutlinedTextField(
                        value = maxDiscountText,
                        onValueChange = { maxDiscountText = it; validationError = null },
                        label = { Text("Max Discount (%) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("offer_max_discount_input")
                    )
                }
                MarketMateDropdown(
                    label = "Business Category *",
                    options = MarketingConstants.businessCategories,
                    selectedOption = category,
                    onOptionSelected = { category = it }
                )
                OutlinedTextField(
                    value = targetCustomers,
                    onValueChange = { targetCustomers = it; validationError = null },
                    label = { Text("Target Customers *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("offer_audience_input")
                )

                Button(
                    onClick = {
                        val price = originalPriceText.toDoubleOrNull()
                        val maxDisc = maxDiscountText.toDoubleOrNull()
                        when {
                            productName.isBlank() -> validationError = "Product Name is required."
                            price == null || price <= 0.0 -> validationError = "Enter a valid Original Price."
                            maxDisc == null || maxDisc <= 0.0 || maxDisc > 90.0 -> validationError = "Enter a Maximum Discount Budget between 1% and 90%."
                            targetCustomers.isBlank() -> validationError = "Target Customers is required."
                            else -> {
                                validationError = null
                                val req = OfferGenerationRequest(productName, price, category, targetCustomers, maxDisc)
                                lastRequest = req
                                onGenerateOffers(req)
                            }
                        }
                    },
                    enabled = offersState !is UiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("generate_offers_button")
                ) {
                    if (offersState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generating Offers...")
                    } else {
                        Icon(Icons.Outlined.LocalOffer, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Promotional Offers")
                    }
                }
            }
        }

        when (offersState) {
            is UiState.Error -> {
                Surface(color = ErrorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(offersState.message, color = Color(0xFF7F1D1D), modifier = Modifier.padding(14.dp))
                }
            }

            is UiState.Success -> {
                Text("Suggested Offers", style = MaterialTheme.typography.titleLarge, color = NavySecondary)
                offersState.data.offers.forEach { offer ->
                    val req = lastRequest
                    val discountedPrice = if (req != null) {
                        req.originalPrice * (1.0 - (offer.discountPercent / 100.0))
                    } else 0.0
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
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(offer.offerType, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                                    Text(offer.title, style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                                }
                                Surface(color = MintAccent, shape = RoundedCornerShape(99.dp)) {
                                    Text(
                                        text = "${offer.discountPercent.toInt()}% OFF",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = EmeraldDark,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (req != null) {
                                Text(
                                    text = "Promo Price: ₹${String.format("%.0f", discountedPrice)} (from ₹${req.originalPrice.toInt()}) • Code: ${offer.promoCode}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NavySecondary
                                )
                            }
                            Text(offer.description, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                            if (req != null) {
                                OutlinedButton(
                                    onClick = { onSaveOffer(req, offer) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Select & Save Offer")
                                }
                            }
                        }
                    }
                }
            }

            else -> Unit
        }

        Text("Saved Promotional Offers (${savedOffers.size})", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
        savedOffers.forEach { saved ->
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
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${saved.title} (${saved.discountPercent.toInt()}% OFF)", style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                            Text("${saved.productName} • Code: ${saved.promoCode} • Max Cap: ${saved.maxDiscountBudget.toInt()}%", style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                        }
                        IconButton(onClick = { offerToDelete = saved }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Delete offer", tint = ErrorRed)
                        }
                    }
                    Text(saved.description, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    offerToDelete?.let { off ->
        ConfirmActionDialog(
            title = "Delete Offer?",
            message = "Remove saved offer \"${off.title}\"?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteOffer(off.id)
                offerToDelete = null
            },
            onDismiss = { offerToDelete = null }
        )
    }
}
