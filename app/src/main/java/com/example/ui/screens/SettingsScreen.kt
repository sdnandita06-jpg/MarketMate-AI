package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.SampleAiNoticeBanner
import com.example.ui.state.MarketingConstants
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted

@Composable
fun SettingsScreen(
    user: UserEntity?,
    defaultLanguage: String,
    defaultPlatform: String,
    onSelectDefaultLanguage: (String) -> Unit,
    onSelectDefaultPlatform: (String) -> Unit,
    onClearAllData: () -> Unit
) {
    var showClearConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("Workspace Preferences", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                Text(
                    "Signed in as: ${user?.ownerName ?: "Business Owner"} (${user?.email ?: ""})",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )

                MarketMateDropdown(
                    label = "Default Content Language",
                    options = MarketingConstants.contentLanguages,
                    selectedOption = defaultLanguage,
                    onOptionSelected = onSelectDefaultLanguage,
                    testTag = "settings_language_dropdown"
                )
                MarketMateDropdown(
                    label = "Default Social Platform",
                    options = MarketingConstants.socialPlatforms,
                    selectedOption = defaultPlatform,
                    onOptionSelected = onSelectDefaultPlatform,
                    testTag = "settings_platform_dropdown"
                )
            }
        }

        SampleAiNoticeBanner(
            extraMessage = "Gemini AI in Android apps built in AI Studio connects through Firebase AI Logic (no client API keys). Because Firebase setup was declined, AI screens return clearly labeled sample previews. Enable Firebase in AI Studio whenever you are ready to switch to live Gemini responses."
        )

        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Data Management", style = MaterialTheme.typography.titleMedium, color = NavySecondary)
                Text(
                    "Your account, business profile, products, saved AI content, campaigns, offers, and analytics logs are stored persistently on this device.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )
                OutlinedButton(
                    onClick = { showClearConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRed),
                    border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("clear_data_button")
                ) {
                    Text("Clear Products, Campaigns & Saved Logs")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }

    if (showClearConfirm) {
        ConfirmActionDialog(
            title = "Clear Business Records?",
            message = "This removes all products, campaigns, saved content, offers, insights, and analytics logs for this account. Your business profile stays intact.",
            confirmLabel = "Clear All",
            onConfirm = {
                onClearAllData()
                showClearConfirm = false
            },
            onDismiss = { showClearConfirm = false }
        )
    }
}
