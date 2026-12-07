package com.example.ui.screens

import android.util.Patterns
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.BusinessProfileEntity
import com.example.ui.components.MarketMateDropdown
import com.example.ui.state.MarketingConstants
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted

@Composable
fun BusinessProfileScreen(
    userId: Long,
    profile: BusinessProfileEntity?,
    onSaveProfile: (BusinessProfileEntity) -> Unit
) {
    var businessName by remember { mutableStateOf(profile?.businessName ?: "") }
    var ownerName by remember { mutableStateOf(profile?.ownerName ?: "") }
    var email by remember { mutableStateOf(profile?.email ?: "") }
    var category by remember { mutableStateOf(profile?.category ?: MarketingConstants.businessCategories.first()) }
    var location by remember { mutableStateOf(profile?.location ?: "") }
    var contactNumber by remember { mutableStateOf(profile?.contactNumber ?: "") }
    var description by remember { mutableStateOf(profile?.description ?: "") }
    var targetCustomerGroup by remember { mutableStateOf(profile?.targetCustomerGroup ?: "") }
    var budget by remember { mutableStateOf(profile?.budget ?: "") }
    var validationError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(profile) {
        if (profile != null) {
            businessName = profile.businessName
            ownerName = profile.ownerName
            email = profile.email
            category = profile.category
            location = profile.location
            contactNumber = profile.contactNumber
            description = profile.description
            targetCustomerGroup = profile.targetCustomerGroup
            budget = profile.budget
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, SlateBorder)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Business Profile", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                Text(
                    "Keep your business details current so AI content, campaign plans, and customer insights reflect your brand accurately.",
                    style = MaterialTheme.typography.bodySmall,
                    color = SlateMuted
                )

                if (validationError != null) {
                    Surface(
                        color = ErrorContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = validationError.orEmpty(),
                            color = Color(0xFF7F1D1D),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = businessName,
                    onValueChange = { businessName = it; validationError = null },
                    label = { Text("Business Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("profile_business_name")
                )
                OutlinedTextField(
                    value = ownerName,
                    onValueChange = { ownerName = it; validationError = null },
                    label = { Text("Owner Name *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; validationError = null },
                    label = { Text("Email Address *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                MarketMateDropdown(
                    label = "Business Category *",
                    options = MarketingConstants.businessCategories,
                    selectedOption = category,
                    onOptionSelected = { category = it }
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it; validationError = null },
                    label = { Text("Business Location *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = contactNumber,
                    onValueChange = { contactNumber = it; validationError = null },
                    label = { Text("Contact Number *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; validationError = null },
                    label = { Text("Business Description *") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetCustomerGroup,
                    onValueChange = { targetCustomerGroup = it; validationError = null },
                    label = { Text("Target Customer Group *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = budget,
                    onValueChange = { budget = it },
                    label = { Text("Monthly Marketing Budget (Optional)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = {
                        when {
                            businessName.isBlank() -> validationError = "Business Name cannot be empty."
                            ownerName.isBlank() -> validationError = "Owner Name cannot be empty."
                            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> validationError = "Enter a valid Email Address."
                            location.isBlank() -> validationError = "Business Location cannot be empty."
                            contactNumber.trim().length < 7 -> validationError = "Enter a valid Contact Number."
                            description.isBlank() -> validationError = "Business Description cannot be empty."
                            targetCustomerGroup.isBlank() -> validationError = "Target Customer Group cannot be empty."
                            else -> onSaveProfile(
                                BusinessProfileEntity(
                                    id = profile?.id ?: 0L,
                                    userId = userId,
                                    businessName = businessName.trim(),
                                    ownerName = ownerName.trim(),
                                    email = email.trim(),
                                    category = category,
                                    location = location.trim(),
                                    contactNumber = contactNumber.trim(),
                                    description = description.trim(),
                                    targetCustomerGroup = targetCustomerGroup.trim(),
                                    budget = budget.trim()
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("save_profile_button")
                ) {
                    Text("Save Business Profile")
                }
            }
        }
    }
}
