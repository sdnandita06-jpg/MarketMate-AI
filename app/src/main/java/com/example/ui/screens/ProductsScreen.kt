package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.BusinessProfileEntity
import com.example.data.local.ProductEntity
import com.example.ui.components.ConfirmActionDialog
import com.example.ui.components.EmptyStateIllustrationCard
import com.example.ui.components.MarketMateDropdown
import com.example.ui.state.MarketingConstants
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.MintAccent
import com.example.ui.theme.NavySecondary
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateMuted

@Composable
fun ProductsScreen(
    business: BusinessProfileEntity?,
    products: List<ProductEntity>,
    onSaveProduct: (
        id: Long,
        name: String,
        description: String,
        category: String,
        price: Double,
        imageUri: String,
        targetAudience: String,
        specialFeatures: String,
        availableDiscount: String
    ) -> Unit,
    onDeleteProduct: (Long) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    var showFormDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var productToDelete by remember { mutableStateOf<ProductEntity?>(null) }

    val categories = listOf("All") + (MarketingConstants.businessCategories + products.map { it.category }).distinct()

    val filteredProducts = products.filter { product ->
        val matchesSearch = searchQuery.isBlank() ||
            product.name.contains(searchQuery, ignoreCase = true) ||
            product.description.contains(searchQuery, ignoreCase = true) ||
            product.targetAudience.contains(searchQuery, ignoreCase = true)
        val matchesCategory = selectedCategory == "All" || product.category == selectedCategory
        matchesSearch && matchesCategory
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search products or services...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = "Search") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("product_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filteredProducts.isEmpty()) {
                item {
                    EmptyStateIllustrationCard(
                        title = if (products.isEmpty()) "No products or services yet" else "No matching products",
                        description = if (products.isEmpty()) {
                            "Add your products so MarketMate AI can craft personalized captions, campaign plans, and offers."
                        } else {
                            "Try clearing your search or selecting a different category."
                        },
                        actionLabel = if (products.isEmpty()) "Add First Product" else null,
                        onActionClick = if (products.isEmpty()) {
                            { editingProduct = null; showFormDialog = true }
                        } else null
                    )
                }
            } else {
                items(filteredProducts, key = { it.id }) { product ->
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                if (product.imageUri.isNotBlank()) {
                                    AsyncImage(
                                        model = Uri.parse(product.imageUri),
                                        contentDescription = product.name,
                                        modifier = Modifier
                                            .size(68.dp)
                                            .clip(RoundedCornerShape(12.dp)),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = product.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = NavySecondary,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                        Surface(color = MintAccent, shape = RoundedCornerShape(99.dp)) {
                                            Text(
                                                text = "₹${String.format("%.0f", product.price)}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldDark,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = product.category + if (product.availableDiscount.isNotBlank()) " • Discount: ${product.availableDiscount}" else "",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = EmeraldPrimary
                                    )
                                    Text(
                                        text = product.description,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = SlateMuted
                                    )
                                }
                            }

                            Text(
                                text = "Audience: ${product.targetAudience}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NavySecondary
                            )
                            if (product.specialFeatures.isNotBlank()) {
                                Text(
                                    text = "Features: ${product.specialFeatures}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SlateMuted
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = {
                                        editingProduct = product
                                        showFormDialog = true
                                    }
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = "Edit product", modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit")
                                }
                                TextButton(
                                    onClick = { productToDelete = product }
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Delete product", tint = ErrorRed, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Delete", color = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(76.dp)) }
        }

        FloatingActionButton(
            onClick = { editingProduct = null; showFormDialog = true },
            containerColor = EmeraldPrimary,
            contentColor = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(18.dp)
                .testTag("add_product_fab")
        ) {
            Icon(Icons.Outlined.Add, contentDescription = "Add product")
        }
    }

    if (showFormDialog) {
        ProductFormDialog(
            initial = editingProduct,
            defaultCategory = business?.category ?: MarketingConstants.businessCategories.first(),
            defaultAudience = business?.targetCustomerGroup ?: "",
            onDismiss = { showFormDialog = false },
            onSave = { name, desc, cat, price, imageUri, audience, features, discount ->
                onSaveProduct(
                    editingProduct?.id ?: 0L,
                    name,
                    desc,
                    cat,
                    price,
                    imageUri,
                    audience,
                    features,
                    discount
                )
                showFormDialog = false
            }
        )
    }

    productToDelete?.let { prod ->
        ConfirmActionDialog(
            title = "Delete Product?",
            message = "Are you sure you want to remove \"${prod.name}\" from your catalog?",
            confirmLabel = "Delete",
            onConfirm = {
                onDeleteProduct(prod.id)
                productToDelete = null
            },
            onDismiss = { productToDelete = null }
        )
    }
}

@Composable
private fun ProductFormDialog(
    initial: ProductEntity?,
    defaultCategory: String,
    defaultAudience: String,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        description: String,
        category: String,
        price: Double,
        imageUri: String,
        targetAudience: String,
        specialFeatures: String,
        availableDiscount: String
    ) -> Unit
) {
    var name by remember { mutableStateOf(initial?.name ?: "") }
    var description by remember { mutableStateOf(initial?.description ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: defaultCategory) }
    var priceText by remember { mutableStateOf(initial?.price?.let { String.format("%.0f", it) } ?: "") }
    var imageUri by remember { mutableStateOf(initial?.imageUri ?: "") }
    var targetAudience by remember { mutableStateOf(initial?.targetAudience ?: defaultAudience) }
    var specialFeatures by remember { mutableStateOf(initial?.specialFeatures ?: "") }
    var availableDiscount by remember { mutableStateOf(initial?.availableDiscount ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUri = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initial == null) "Add Product or Service" else "Edit Product",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (error != null) {
                    Text(error.orEmpty(), color = ErrorRed, style = MaterialTheme.typography.bodySmall)
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; error = null },
                    label = { Text("Product Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("product_name_input")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it; error = null },
                    label = { Text("Product Description *") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth().testTag("product_desc_input")
                )
                MarketMateDropdown(
                    label = "Category *",
                    options = MarketingConstants.businessCategories,
                    selectedOption = category,
                    onOptionSelected = { category = it }
                )
                OutlinedTextField(
                    value = priceText,
                    onValueChange = { priceText = it; error = null },
                    label = { Text("Product Price (₹) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth().testTag("product_price_input")
                )
                OutlinedTextField(
                    value = targetAudience,
                    onValueChange = { targetAudience = it; error = null },
                    label = { Text("Target Audience *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("product_audience_input")
                )
                OutlinedTextField(
                    value = specialFeatures,
                    onValueChange = { specialFeatures = it },
                    label = { Text("Special Features") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("product_features_input")
                )
                OutlinedTextField(
                    value = availableDiscount,
                    onValueChange = { availableDiscount = it },
                    label = { Text("Available Discount (Optional)") },
                    singleLine = true,
                    placeholder = { Text("e.g. 10% off or Buy 2 Get 1") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (imageUri.isBlank()) "Pick Product Image (Optional)" else "Change Selected Image")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val price = priceText.toDoubleOrNull()
                    when {
                        name.isBlank() -> error = "Product Name is required."
                        description.isBlank() -> error = "Product Description is required."
                        price == null || price < 0.0 -> error = "Enter a valid non-negative price."
                        targetAudience.isBlank() -> error = "Target Audience is required."
                        else -> onSave(name, description, category, price, imageUri, targetAudience, specialFeatures, availableDiscount)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = EmeraldPrimary),
                modifier = Modifier.testTag("save_product_button")
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
