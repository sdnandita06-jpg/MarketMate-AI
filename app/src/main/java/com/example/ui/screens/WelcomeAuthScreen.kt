package com.example.ui.screens

import android.util.Patterns
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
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
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.repository.RegistrationInput
import com.example.ui.components.MarketMateDropdown
import com.example.ui.components.MarketMateLogoBadge
import com.example.ui.state.MarketingConstants
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorContainer
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.SoftOffWhite

@Composable
fun WelcomeAuthScreen(
    isLoading: Boolean,
    authError: String?,
    onClearError: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onRegisterBusiness: (RegistrationInput) -> Unit
) {
    // 0 = Welcome Landing, 1 = Sign Up & Register Business, 2 = Login
    var mode by rememberSaveable { mutableIntStateOf(0) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    // Login state
    var loginEmail by rememberSaveable { mutableStateOf("") }
    var loginPassword by rememberSaveable { mutableStateOf("") }
    var showLoginPassword by rememberSaveable { mutableStateOf(false) }

    // Registration state (all 9 business fields + password)
    var businessName by rememberSaveable { mutableStateOf("") }
    var ownerName by rememberSaveable { mutableStateOf("") }
    var regEmail by rememberSaveable { mutableStateOf("") }
    var regPassword by rememberSaveable { mutableStateOf("") }
    var showRegPassword by rememberSaveable { mutableStateOf(false) }
    var category by rememberSaveable { mutableStateOf(MarketingConstants.businessCategories.first()) }
    var location by rememberSaveable { mutableStateOf("") }
    var contactNumber by rememberSaveable { mutableStateOf("") }
    var description by rememberSaveable { mutableStateOf("") }
    var targetCustomerGroup by rememberSaveable { mutableStateOf("") }
    var budget by rememberSaveable { mutableStateOf("") }

    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SoftOffWhite)
            .windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                MarketMateLogoBadge()
            }

            if (mode == 0) {
                // Welcome Hero Card
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, SlateBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Image(
                            painter = painterResource(id = R.drawable.img_welcome_hero),
                            contentDescription = "Small business marketing assistant illustration",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Surface(
                            color = MintAccent,
                            shape = RoundedCornerShape(99.dp)
                        ) {
                            Text(
                                text = "Smart Marketing Assistant for Small Businesses",
                                style = MaterialTheme.typography.labelMedium,
                                color = EmeraldDark,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Grow your local business without agency costs.",
                            style = MaterialTheme.typography.headlineMedium,
                            color = NavySecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Manage products, generate multilingual social content, plan targeted campaigns, build budget-safe offers, and track real campaign engagement in one place.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        Button(
                            onClick = {
                                localError = null
                                onClearError()
                                mode = 1
                            },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("get_started_button")
                        ) {
                            Text("Get Started", style = MaterialTheme.typography.labelLarge)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.AutoMirrored.Outlined.ArrowForward, contentDescription = null)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    localError = null
                                    onClearError()
                                    mode = 2
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("welcome_login_button")
                            ) {
                                Text("Log In")
                            }
                            OutlinedButton(
                                onClick = {
                                    localError = null
                                    onClearError()
                                    mode = 1
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("welcome_signup_button")
                            ) {
                                Text("Sign Up")
                            }
                        }
                    }
                }

                // Feature highlights
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(20.dp))
                        .background(
                            Brush.linearGradient(listOf(NavySecondary, Color(0xFF1F4259)))
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Built for Shops, Cafes, Boutiques & Makers",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                        Text(
                            text = "• Content Generator in 6 languages\n• Smart Campaign Planner & Offer Caps\n• Customer Segmentation & Performance Analytics",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
            } else {
                // Switcher between Sign Up & Log In
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = mode == 1,
                        onClick = {
                            localError = null
                            onClearError()
                            mode = 1
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("tab_signup")
                    ) {
                        Text("Sign Up & Register")
                    }
                    SegmentedButton(
                        selected = mode == 2,
                        onClick = {
                            localError = null
                            onClearError()
                            mode = 2
                        },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("tab_login")
                    ) {
                        Text("Log In")
                    }
                }

                val displayError = localError ?: authError
                AnimatedVisibility(visible = displayError != null) {
                    Surface(
                        color = ErrorContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = displayError.orEmpty(),
                            color = Color(0xFF7F1D1D),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                if (mode == 2) {
                    // Login Card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Welcome Back", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                            Text("Log in with your registered business email.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)

                            OutlinedTextField(
                                value = loginEmail,
                                onValueChange = { loginEmail = it; localError = null; onClearError() },
                                label = { Text("Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_email_input")
                            )

                            OutlinedTextField(
                                value = loginPassword,
                                onValueChange = { loginPassword = it; localError = null; onClearError() },
                                label = { Text("Password *") },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(onClick = { showLoginPassword = !showLoginPassword }) {
                                        Icon(
                                            if (showLoginPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                visualTransformation = if (showLoginPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input")
                            )

                            Button(
                                onClick = {
                                    if (!Patterns.EMAIL_ADDRESS.matcher(loginEmail.trim()).matches()) {
                                        localError = "Please enter a valid email address."
                                    } else if (loginPassword.length < 6) {
                                        localError = "Password must be at least 6 characters."
                                    } else {
                                        onLogin(loginEmail, loginPassword)
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("login_submit_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Log In to Dashboard")
                                }
                            }
                        }
                    }
                } else {
                    // Business Registration Card
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text("Create Account & Register Business", style = MaterialTheme.typography.headlineSmall, color = NavySecondary)
                            Text("Tell MarketMate AI about your business to personalize your marketing workspace.", style = MaterialTheme.typography.bodySmall, color = SlateMuted)

                            OutlinedTextField(
                                value = businessName,
                                onValueChange = { businessName = it; localError = null },
                                label = { Text("1. Business Name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_business_name")
                            )
                            OutlinedTextField(
                                value = ownerName,
                                onValueChange = { ownerName = it; localError = null },
                                label = { Text("2. Owner Name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_owner_name")
                            )
                            OutlinedTextField(
                                value = regEmail,
                                onValueChange = { regEmail = it; localError = null; onClearError() },
                                label = { Text("3. Email Address *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_email")
                            )
                            OutlinedTextField(
                                value = regPassword,
                                onValueChange = { regPassword = it; localError = null },
                                label = { Text("Account Password (min 6 chars) *") },
                                singleLine = true,
                                trailingIcon = {
                                    IconButton(onClick = { showRegPassword = !showRegPassword }) {
                                        Icon(
                                            if (showRegPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                            contentDescription = "Toggle password visibility"
                                        )
                                    }
                                },
                                visualTransformation = if (showRegPassword) VisualTransformation.None else PasswordVisualTransformation(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_password")
                            )
                            MarketMateDropdown(
                                label = "4. Business Category *",
                                options = MarketingConstants.businessCategories,
                                selectedOption = category,
                                onOptionSelected = { category = it },
                                testTag = "reg_category"
                            )
                            OutlinedTextField(
                                value = location,
                                onValueChange = { location = it; localError = null },
                                label = { Text("5. Business Location (City / Area) *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_location")
                            )
                            OutlinedTextField(
                                value = contactNumber,
                                onValueChange = { contactNumber = it; localError = null },
                                label = { Text("6. Contact Number *") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_contact")
                            )
                            OutlinedTextField(
                                value = description,
                                onValueChange = { description = it; localError = null },
                                label = { Text("7. Business Description *") },
                                minLines = 2,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_description")
                            )
                            OutlinedTextField(
                                value = targetCustomerGroup,
                                onValueChange = { targetCustomerGroup = it; localError = null },
                                label = { Text("8. Target Customer Group *") },
                                singleLine = true,
                                placeholder = { Text("e.g., Local families, college students") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_target_group")
                            )
                            OutlinedTextField(
                                value = budget,
                                onValueChange = { budget = it },
                                label = { Text("9. Monthly Marketing Budget (Optional)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reg_budget")
                            )

                            Button(
                                onClick = {
                                    when {
                                        businessName.isBlank() -> localError = "Business Name is required."
                                        ownerName.isBlank() -> localError = "Owner Name is required."
                                        !Patterns.EMAIL_ADDRESS.matcher(regEmail.trim()).matches() -> localError = "Please enter a valid Email Address."
                                        regPassword.length < 6 -> localError = "Password must be at least 6 characters."
                                        location.isBlank() -> localError = "Business Location is required."
                                        contactNumber.trim().length < 7 -> localError = "Please enter a valid Contact Number."
                                        description.isBlank() -> localError = "Business Description is required."
                                        targetCustomerGroup.isBlank() -> localError = "Target Customer Group is required."
                                        else -> onRegisterBusiness(
                                            RegistrationInput(
                                                businessName = businessName,
                                                ownerName = ownerName,
                                                email = regEmail,
                                                password = regPassword,
                                                category = category,
                                                location = location,
                                                contactNumber = contactNumber,
                                                description = description,
                                                targetCustomerGroup = targetCustomerGroup,
                                                budget = budget
                                            )
                                        )
                                    }
                                },
                                enabled = !isLoading,
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("reg_submit_button")
                            ) {
                                if (isLoading) {
                                    CircularProgressIndicator(modifier = Modifier.size(22.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Register Business & Launch Dashboard")
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
