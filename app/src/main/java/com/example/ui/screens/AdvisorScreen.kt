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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.CampaignEntity
import com.example.data.local.CampaignPerformanceEntity
import com.example.data.repository.AiAdvisorResult
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.state.AppDestination
import com.example.ui.state.UiState
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.WarningContainer

@Composable
fun AdvisorScreen(
    campaigns: List<CampaignEntity>,
    performanceRecords: List<CampaignPerformanceEntity>,
    advisorState: UiState<AiAdvisorResult>,
    onGenerateAdvice: () -> Unit,
    onNavigate: (AppDestination) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        SampleAiNoticeBanner(
            extraMessage = "The Advisor evaluates your actual saved campaigns and logged performance metrics — never invented stats."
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
                Text("AI Marketing Advisor", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                Text(
                    "Current data available: ${campaigns.size} campaign(s) and ${performanceRecords.size} performance log(s).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )

                Button(
                    onClick = onGenerateAdvice,
                    enabled = advisorState !is UiState.Loading,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier.fillMaxWidth().height(52.dp).testTag("analyze_advice_button")
                ) {
                    if (advisorState is UiState.Loading) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyzing Performance...")
                    } else {
                        Icon(Icons.Outlined.Psychology, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Analyze Campaigns & Get Advice")
                    }
                }
            }
        }

        when (advisorState) {
            is UiState.Error -> {
                Surface(color = ErrorContainer, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(advisorState.message, color = Color(0xFF7F1D1D), modifier = Modifier.padding(14.dp))
                }
            }

            is UiState.Success -> {
                val res = advisorState.data
                if (!res.hasSufficientData) {
                    Surface(
                        color = WarningContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("More Campaign Data Needed", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                            Text(res.missingDataPrompt, style = MaterialTheme.typography.bodyMedium, color = NavySecondary)
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedButton(
                                    onClick = { onNavigate(AppDestination.CampaignPlanner) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Add Campaign")
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(AppDestination.Analytics) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Log Results")
                                }
                            }
                        }
                    }
                } else {
                    AdvisorSectionCard("What Worked Well", res.whatWorkedWell)
                    AdvisorSectionCard("What Needs Improvement", res.needsImprovement)
                    AdvisorSectionCard("Better Promotional Strategies", res.betterStrategies)
                    AdvisorSectionCard("Suitable Posting Times (General Recommendations)", res.postingTimes)
                    AdvisorSectionCard("Better Target Audience Focus", listOf(res.betterTargetAudience))
                    AdvisorSectionCard("Content Improvement Ideas", res.contentIdeas)
                    AdvisorSectionCard("Future Campaign Suggestions", res.futureCampaigns)
                }
            }

            else -> Unit
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun AdvisorSectionCard(title: String, items: List<String>) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, SlateBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = EmeraldPrimary)
            items.forEach { line ->
                Text("• $line", style = MaterialTheme.typography.bodyMedium, color = NavySecondary)
            }
        }
    }
}
