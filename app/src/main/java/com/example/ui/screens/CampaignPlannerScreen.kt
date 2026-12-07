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
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.local.CampaignEntity
import com.example.data.local.ProductEntity
import com.example.data.repository.AiCampaignPlanResult
import com.example.data.repository.CampaignPlanRequest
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
fun CampaignPlannerScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    campaigns: List<CampaignEntity>,
    planState: UiState<AiCampaignPlanResult>,
    onGeneratePlan: (CampaignPlanRequest) -> Unit,
    onSaveCampaign: (
        name: String,
        productName: String,
        objective: String,
        targetAudience: String,
        budget: Double,
        duration: String,
        platform: String,
        status: String,
        plan: AiCampaignPlanResult
    ) -> Unit,
    onUpdateCampaign: (CampaignEntity) -> Unit,
    onDeleteCampaign: (Long) -> Unit
) {
    var campaignName by remember { mutableStateOf("") }
    var productName by remember(products) { mutableStateOf(products.firstOrNull()?.name ?: "") }
    var objective by remember { mutableStateOf(MarketingConstants.campaignObjectives.first()) }
    var targetAudience by remember(business) { mutableStateOf(business?.targetCustomerGroup ?: "") }
    var budgetText by remember { mutableStateOf("2000") }
    var duration by remember { mutableStateOf("14 Days") }
    var preferredPlatform by remember { mutableStateOf(MarketingConstants.socialPlatforms.first()) }
    var validationError by remember { mutableStateOf<String?>(null) }

    var campaignToEdit by remember { mutableStateOf<CampaignEntity?>(null) }
    var campaignToDelete by remember { mutableStateOf<CampaignEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SampleAiNoticeBanner(
            extraMessage = "Campaign forecasts and reach goals are AI-generated estimates, not guaranteed results."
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
                Text("AI Marketing Campaign Planner", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)

                if (validationError != null) {
                    Surface(color = ErrorContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(validationError.orEmpty(), color = Color(0xFF7F1D1D), modifier = Modifier.padding(12.dp))
                    }
                }

                OutlinedTextField(
                    value = campaignName,
                    onValueChange = { campaignName = it; validationError = null },
                    label = { Text("Campaign Name *") },
                    singleLine = true,
                    placeholder = { Text("e.g., Festive Weekend Launch") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("campaign_name_input")
                )
                OutlinedTextField(
                    value = productName,
                    onValueChange = { productName = it; validationError = null },
                    label = { Text("Product or Service *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("campaign_product_input")
                )
                MarketMateDropdown(
                    label = "Campaign Objective *",
                    options = MarketingConstants.campaignObjectives,
                    selectedOption = objective,
                    onOptionSelected = { objective = it }
                )
                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it; validationError = null },
                    label = { Text("Target Audience *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("campaign_audience_input")
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = budgetText,
                        onValueChange = { budgetText = it; validationError = null },
                        label = { Text("Budget (₹) *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("campaign_budget_input")
                    )
                    OutlinedTextField(
                        value = duration,
                        onValueChange = { duration = it; validationError = null },
                        label = { Text("Duration *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f).testTag("campaign_duration_input")
                    )
                }
                MarketMateDropdown(
                    label = "Preferred Platform",
                    options = MarketingConstants.socialPlatforms,
                    selectedOption = preferredPlatform,
                    onOptionSelected = { preferredPlatform = it }
                )

                Button(
                    onClick = {
                        val budget = budgetText.toDoubleOrNull()
                        when {
                            campaignName.isBlank() -> validationError = "Campaign Name is required."
                            productName.isBlank() -> validationError = "Product or Service is required."
                            targetAudience.isBlank() -> validationError = "Target Audience is required."
                            budget == null || budget < 0.0 -> validationError = "Enter a valid non-negative budget."
                            duration.isBlank() -> validationError = "Campaign Duration is required."
                            else -> {
                                validationError = null
                                onGeneratePlan(
                                    CampaignPlanRequest(
                                        campaignName = campaignName,
                                        productName = productName,
                                        objective = objective,
                                        targetAudience = targetAudience,
                                        budget = budget,
                                        duration = duration,
                                        preferredPlatform = preferredPlatform,
                                        businessCategory = business?.category ?: "Small Business",
                                        location = business?.location ?: "Local Area"
                                    )
                                )
                            }
                        }
                    },
                    enabled = planState !is UiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("generate_campaign_plan_button")
                ) {
                    if (planState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Planning...")
                    } else {
                        Icon(Icons.Outlined.Campaign, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Generate Campaign Plan")
                    }
                }
            }
        }

        when (planState) {
            is UiState.Error -> {
                Surface(color = ErrorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(planState.message, color = Color(0xFF7F1D1D), modifier = Modifier.padding(14.dp))
                }
            }

            is UiState.Success -> {
                val plan = planState.data
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.4f))
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Generated Campaign Plan (AI Estimates)", style = MaterialTheme.typography.titleLarge, color = NavySecondary)
                        PlanDetailRow("1. Campaign Strategy", plan.strategy)
                        PlanDetailRow("2. Recommended Platform", plan.recommendedPlatform)
                        PlanDetailRow("3. Target Audience", plan.targetAudience)
                        PlanDetailRow("4. Suggested Promotional Content", plan.suggestedContent)
                        PlanDetailRow("5. Recommended Offers", plan.recommendedOffers)
                        PlanDetailRow("6. Campaign Duration", plan.duration)
                        PlanDetailRow("7. Budget Allocation", plan.budgetAllocation)
                        PlanDetailRow("8. Expected Marketing Goals (Estimate)", plan.expectedGoals)

                        Button(
                            onClick = {
                                val budget = budgetText.toDoubleOrNull() ?: 0.0
                                onSaveCampaign(
                                    campaignName.ifBlank { "$productName Campaign" },
                                    productName,
                                    objective,
                                    targetAudience,
                                    budget,
                                    duration,
                                    preferredPlatform,
                                    "Active",
                                    plan
                                )
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_campaign_button")
                        ) {
                            Icon(Icons.Outlined.BookmarkAdded, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Campaign")
                        }
                    }
                }
            }

            else -> Unit
        }

        // Saved Campaigns List
        Text("Saved Campaigns (${campaigns.size})", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
        if (campaigns.isEmpty()) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, SlateBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    "No campaigns saved yet. Generate a plan above and tap Save Campaign.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            campaigns.forEach { camp ->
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
                                Text(camp.name, style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                                Text(
                                    "${camp.productName} • ${camp.objective} • ₹${camp.budget.toInt()}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }
                            Surface(color = MintAccent, shape = RoundedCornerShape(99.dp)) {
                                Text(
                                    camp.status,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EmeraldDark,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(camp.strategy, style = MaterialTheme.typography.bodySmall, color = NavySecondary)
                        Text(camp.expectedGoals, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { campaignToEdit = camp }) {
                                Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit")
                            }
                            TextButton(onClick = { campaignToDelete = camp }) {
                                Icon(Icons.Outlined.Delete, contentDescription = null, tint = ErrorRed, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Delete", color = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    campaignToEdit?.let { camp ->
        var editName by remember(camp) { mutableStateOf(camp.name) }
        var editStatus by remember(camp) { mutableStateOf(camp.status) }
        var editBudget by remember(camp) { mutableStateOf(camp.budget.toInt().toString()) }
        AlertDialog(
            onDismissRequest = { campaignToEdit = null },
            title = { Text("Edit Campaign") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editName,
                        onValueChange = { editName = it },
                        label = { Text("Campaign Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    MarketMateDropdown(
                        label = "Status",
                        options = MarketingConstants.campaignStatuses,
                        selectedOption = editStatus,
                        onOptionSelected = { editStatus = it }
                    )
                    OutlinedTextField(
                        value = editBudget,
                        onValueChange = { editBudget = it },
                        label = { Text("Budget (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateCampaign(
                            camp.copy(
                                name = editName.ifBlank { camp.name },
                                status = editStatus,
                                budget = editBudget.toDoubleOrNull() ?: camp.budget
                            )
                        )
                        campaignToEdit = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary)
                ) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { campaignToEdit = null }) { Text("Cancel") }
            }
        )
    }

    campaignToDelete?.let { camp ->
        ConfirmActionDialog(
            title = "Delete Campaign?",
            message = "Delete \"${camp.name}\"? This cannot be undone.",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteCampaign(camp.id)
                campaignToDelete = null
            },
            onDismiss = { campaignToDelete = null }
        )
    }
}

@Composable
private fun PlanDetailRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge, color = EmeraldPrimary)
        Text(value, style = MaterialTheme.typography.bodyMedium, color = NavySecondary)
    }
}
