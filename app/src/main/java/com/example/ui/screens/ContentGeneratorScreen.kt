package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkAdded
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shuffle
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.GeneratedContentEntity
import com.example.data.local.ProductEntity
import com.example.data.repository.AiContentResult
import com.example.data.repository.ContentGenerationRequest
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.state.MarketingConstants
import com.example.ui.state.UiState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintSurface
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted

@Composable
fun ContentGeneratorScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    defaultLanguage: String,
    defaultPlatform: String,
    contentState: UiState<AiContentResult>,
    savedContents: List<GeneratedContentEntity>,
    onGenerate: (ContentGenerationRequest) -> Unit,
    onSaveContent: (productId: Long?, productName: String, platform: String, language: String, tone: String, result: AiContentResult) -> Unit,
    onDeleteSavedContent: (Long) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val productOptions = if (products.isEmpty()) listOf("Custom Product / Service") else products.map { it.name } + "Custom Product / Service"
    var selectedProductName by remember(products) { mutableStateOf(productOptions.first()) }
    var customProductName by remember { mutableStateOf("") }
    var productDescription by remember(products) {
        mutableStateOf(products.firstOrNull()?.description ?: "")
    }
    var targetAudience by remember(products, business) {
        mutableStateOf(products.firstOrNull()?.targetAudience ?: business?.targetCustomerGroup ?: "")
    }
    var platform by remember(defaultPlatform) { mutableStateOf(defaultPlatform) }
    var language by remember(defaultLanguage) { mutableStateOf(defaultLanguage) }
    var tone by remember { mutableStateOf(MarketingConstants.contentTones.first()) }
    var variantIndex by remember { mutableIntStateOf(0) }
    var validationError by remember { mutableStateOf<String?>(null) }
    var contentToDelete by remember { mutableStateOf<GeneratedContentEntity?>(null) }

    val selectedProductObj = products.firstOrNull { it.name == selectedProductName }
    val effectiveProductName = if (selectedProductName == "Custom Product / Service") customProductName else selectedProductName

    fun triggerGenerate(nextVariant: Int) {
        when {
            effectiveProductName.isBlank() -> validationError = "Please select or enter a Product Name."
            productDescription.isBlank() -> validationError = "Product Description is required."
            targetAudience.isBlank() -> validationError = "Target Audience is required."
            else -> {
                validationError = null
                variantIndex = nextVariant
                onGenerate(
                    ContentGenerationRequest(
                        productName = effectiveProductName,
                        productDescription = productDescription,
                        targetAudience = targetAudience,
                        platform = platform,
                        language = language,
                        tone = tone,
                        businessName = business?.businessName ?: "",
                        location = business?.location ?: "",
                        variantIndex = nextVariant
                    )
                )
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SampleAiNoticeBanner()

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("AI Content Generator", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                Text(
                    "Generate captions, headlines, hashtags, CTAs, and WhatsApp promos tailored to your exact product.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )

                if (validationError != null) {
                    Surface(color = ErrorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(validationError.orEmpty(), color = Color(0xFF7F1D1D), modifier = Modifier.padding(12.dp))
                    }
                }

                MarketMateDropdown(
                    label = "Select Product",
                    options = productOptions,
                    selectedOption = selectedProductName,
                    onOptionSelected = { choice ->
                        selectedProductName = choice
                        val found = products.firstOrNull { it.name == choice }
                        if (found != null) {
                            productDescription = found.description
                            targetAudience = found.targetAudience
                        }
                    },
                    testTag = "content_product_dropdown"
                )

                if (selectedProductName == "Custom Product / Service") {
                    OutlinedTextField(
                        value = customProductName,
                        onValueChange = { customProductName = it; validationError = null },
                        label = { Text("Custom Product / Service Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("content_custom_product")
                    )
                }

                OutlinedTextField(
                    value = productDescription,
                    onValueChange = { productDescription = it; validationError = null },
                    label = { Text("Product Description *") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("content_description_input")
                )

                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it; validationError = null },
                    label = { Text("Target Audience *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("content_audience_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MarketMateDropdown(
                        label = "Platform",
                        options = MarketingConstants.socialPlatforms,
                        selectedOption = platform,
                        onOptionSelected = { platform = it },
                        modifier = Modifier.weight(1f)
                    )
                    MarketMateDropdown(
                        label = "Language",
                        options = MarketingConstants.contentLanguages,
                        selectedOption = language,
                        onOptionSelected = { language = it },
                        modifier = Modifier.weight(1f)
                    )
                }

                MarketMateDropdown(
                    label = "Content Tone",
                    options = MarketingConstants.contentTones,
                    selectedOption = tone,
                    onOptionSelected = { tone = it }
                )

                Button(
                    onClick = { triggerGenerate(0) },
                    enabled = contentState !is UiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("generate_with_ai_button")
                ) {
                    if (contentState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Generating...")
                    } else {
                        Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("GENERATE WITH AI")
                    }
                }
            }
        }

        when (contentState) {
            is UiState.Error -> {
                Surface(color = ErrorContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(contentState.message, color = Color(0xFF7F1D1D), modifier = Modifier.padding(14.dp))
                }
            }

            is UiState.Success -> {
                val res = contentState.data
                Text("Generated Results", style = MaterialTheme.typography.titleLarge, color = NavySecondary)

                GeneratedSectionCard("1. Catchy Headline", res.headline)
                GeneratedSectionCard("2. Promotional Caption", res.caption)
                GeneratedSectionCard("3. Product Description", res.productDescription)
                GeneratedSectionCard("4. Relevant Hashtags", res.hashtags)
                GeneratedSectionCard("5. Call-to-Action", res.callToAction)
                GeneratedSectionCard("6. WhatsApp Promotional Message", res.whatsappMessage)

                // Functional Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val combined = buildString {
                                appendLine(res.headline)
                                appendLine()
                                appendLine(res.caption)
                                appendLine()
                                appendLine(res.callToAction)
                                appendLine()
                                appendLine(res.hashtags)
                            }
                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            cm.setPrimaryClip(ClipData.newPlainText("MarketMate Content", combined))
                            onShowMessage("Copied full content to clipboard.")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("copy_content_button")
                    ) {
                        Icon(Icons.Outlined.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copy Content")
                    }

                    Button(
                        onClick = {
                            onSaveContent(
                                selectedProductObj?.id,
                                effectiveProductName,
                                platform,
                                language,
                                tone,
                                res
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("save_content_button")
                    ) {
                        Icon(Icons.Outlined.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save Content")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { triggerGenerate(variantIndex) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Regenerate")
                    }
                    OutlinedButton(
                        onClick = { triggerGenerate(variantIndex + 1) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Shuffle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Another Version")
                    }
                }
            }

            else -> Unit
        }

        // Saved Content Library
        Text("Saved Content Library (${savedContents.size})", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
        if (savedContents.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "Saved AI content will appear here and remain available after restarting the app.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            savedContents.forEach { saved ->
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
                            Surface(color = MintSurface, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = "${saved.productName} • ${saved.platform} • ${saved.language} • ${saved.tone}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                            IconButton(onClick = { contentToDelete = saved }) {
                                Icon(Icons.Outlined.Delete, contentDescription = "Delete saved content", tint = ErrorRed)
                            }
                        }
                        Text(saved.headline, style = MaterialTheme.typography.titleSmall, color = NavySecondary)
                        Text(saved.caption, style = MaterialTheme.typography.bodySmall, color = SlateMuted)
                        Text(saved.hashtags, style = MaterialTheme.typography.labelSmall, color = EmeraldPrimary)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    contentToDelete?.let { item ->
        ConfirmActionDialog(
            title = "Delete Saved Content?",
            message = "Remove \"${item.headline}\" from your saved library?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteSavedContent(item.id)
                contentToDelete = null
            },
            onDismiss = { contentToDelete = null }
        )
    }
}

@Composable
private fun GeneratedSectionCard(title: String, body: String) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
            Text(body, style = MaterialTheme.typography.bodyMedium, color = NavySecondary)
        }
    }
}
