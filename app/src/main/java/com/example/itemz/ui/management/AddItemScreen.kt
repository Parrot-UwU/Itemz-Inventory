package com.example.itemz.ui.management

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.itemz.data.local.entity.ItemEntity
import com.example.itemz.data.local.entity.ItemFlag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddItemScreen(
    viewModel: ManagementViewModel,
    onBackClick: () -> Unit
) {
    val categories by viewModel.categories.collectAsState()
    
    var name by remember { mutableStateOf("") }
    var selectedCategoryId by remember { mutableLongStateOf(0L) }
    var quantity by remember { mutableStateOf("1.0") }
    var unitPrimary by remember { mutableStateOf("pcs") }
    var trackingId by remember { mutableStateOf("") }
    var carrier by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("0.0") }
    
    var categoryExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Add Item", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Item Name") },
                modifier = Modifier.fillMaxWidth()
            )

            // Category Selector
            Box {
                OutlinedTextField(
                    value = categories.find { it.id == selectedCategoryId }?.name ?: "Select Category",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Category") },
                    modifier = Modifier.fillMaxWidth(),
                    trailingIcon = {
                        IconButton(onClick = { categoryExpanded = true }) {
                            Icon(Icons.Filled.Category, contentDescription = null)
                        }
                    }
                )
                DropdownMenu(
                    expanded = categoryExpanded,
                    onDismissRequest = { categoryExpanded = false }
                ) {
                    categories.forEach { category ->
                        DropdownMenuItem(
                            text = { Text(category.name) },
                            onClick = {
                                selectedCategoryId = category.id
                                categoryExpanded = false
                            }
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = quantity,
                    onValueChange = { quantity = it },
                    label = { Text("Quantity") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = unitPrimary,
                    onValueChange = { unitPrimary = it },
                    label = { Text("Unit") },
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = price,
                onValueChange = { price = it },
                label = { Text("Price ($)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = trackingId,
                onValueChange = { trackingId = it },
                label = { Text("Tracking ID") },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = carrier,
                onValueChange = { carrier = it },
                label = { Text("Carrier") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = {
                    val item = ItemEntity(
                        name = name,
                        categoryId = if (selectedCategoryId != 0L) selectedCategoryId else null,
                        quantity = quantity.toDoubleOrNull() ?: 0.0,
                        unitPrimary = unitPrimary,
                        unitSecondary = null,
                        unitConversionRate = 1.0,
                        trackingId = trackingId.ifBlank { null },
                        carrier = carrier.ifBlank { null },
                        price = price.toDoubleOrNull() ?: 0.0,
                        flag = ItemFlag.NONE
                    )
                    viewModel.saveItem(item)
                    onBackClick()
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = name.isNotBlank()
            ) {
                Text("Save Item")
            }
        }
    }
}
