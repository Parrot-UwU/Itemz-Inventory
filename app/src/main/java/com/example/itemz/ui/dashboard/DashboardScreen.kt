package com.example.itemz.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.tooling.preview.Preview
import com.example.itemz.data.local.entity.CategoryEntity
import com.example.itemz.data.local.entity.ItemEntity
import com.example.itemz.data.local.entity.ItemFlag
import com.example.itemz.data.local.entity.ItemWithCategory
import com.example.itemz.ui.theme.ItemzTheme

import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.example.itemz.ui.management.ManagementViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    managementViewModel: ManagementViewModel,
    onAddItemClick: () -> Unit = {},
    onSmartPasteClick: () -> Unit = {},
    onAnalyticsClick: () -> Unit = {}
) {
    val items by viewModel.items.collectAsState()
    val context = LocalContext.current
    var showMenu by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    val mUiState by managementViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(mUiState.message) {
        mUiState.message?.let {
            snackbarHostState.showSnackbar(it)
            managementViewModel.resetMessage()
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Reset Quantities") },
            text = { Text("Are you sure you want to reset all item quantities to zero? This action cannot be undone.") },
            confirmButton = {
                TextButton(onClick = {
                    managementViewModel.resetAllQuantities()
                    showResetDialog = false
                }) {
                    Text("Reset", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Itemz", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onAnalyticsClick) {
                        Icon(Icons.Filled.PieChart, contentDescription = "Analytics")
                    }
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "More")
                        }
                        DropdownMenu(
                            expanded = showMenu,
                            onDismissRequest = { showMenu = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Export CSV") },
                                onClick = {
                                    managementViewModel.exportToCsv(context, items)
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.FileUpload, contentDescription = null) }
                            )
                            DropdownMenuItem(
                                text = { Text("Reset All") },
                                onClick = {
                                    showResetDialog = true
                                    showMenu = false
                                },
                                leadingIcon = { Icon(Icons.Default.RestartAlt, contentDescription = null) }
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = onSmartPasteClick,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = "Smart Paste")
                }
                Spacer(modifier = Modifier.height(16.dp))
                LargeFloatingActionButton(
                    onClick = onAddItemClick,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Item")
                }
            }
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No items yet. Tap + to add.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 80.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(innerPadding)
            ) {
                items(items, key = { it.item.id }) { itemWithCategory ->
                    val trackingStatuses by viewModel.trackingStatuses.collectAsState()
                    val status = trackingStatuses[itemWithCategory.item.id]

                    ItemCard(
                        itemWithCategory = itemWithCategory,
                        status = status,
                        onQuantityChange = { change ->
                            viewModel.updateQuantity(itemWithCategory, change)
                        },
                        onUpdateStatus = {
                            itemWithCategory.item.trackingId?.let { id ->
                                viewModel.fetchTrackingStatus(
                                    itemId = itemWithCategory.item.id,
                                    courier = itemWithCategory.item.carrier ?: "auto",
                                    trackingNumber = id
                                )
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun ItemCard(
    itemWithCategory: ItemWithCategory,
    status: String? = null,
    onQuantityChange: (Double) -> Unit,
    onUpdateStatus: () -> Unit = {}
) {
    val categoryColor = try {
        Color(android.graphics.Color.parseColor(itemWithCategory.category?.hexColor ?: "#FFFFFF"))
    } catch (e: Exception) {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = categoryColor.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            ) {
                AsyncImage(
                    model = itemWithCategory.item.imagePath ?: "https://via.placeholder.com/150",
                    contentDescription = itemWithCategory.item.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // Flag icon
                if (itemWithCategory.item.flag != ItemFlag.NONE) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(4.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = when (itemWithCategory.item.flag) {
                                ItemFlag.STAR -> Icons.Filled.Star
                                ItemFlag.WARNING -> Icons.Filled.Warning
                                else -> Icons.Filled.Star // Should not happen
                            },
                            contentDescription = null,
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp),
                            tint = when (itemWithCategory.item.flag) {
                                ItemFlag.STAR -> Color(0xFFFFD700) // Gold
                                ItemFlag.WARNING -> MaterialTheme.colorScheme.error
                                else -> Color.Unspecified
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = itemWithCategory.item.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            Text(
                text = "${itemWithCategory.item.quantity.toInt()} ${itemWithCategory.item.unitPrimary}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Tracking Badge
            if (!itemWithCategory.item.trackingId.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    onClick = onUpdateStatus,
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            Icons.Filled.LocalShipping,
                            contentDescription = null,
                            modifier = Modifier.size(12.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = status ?: "Check Status",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick controls
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuantityButton(label = "-5", onClick = { onQuantityChange(-5.0) })
                QuantityButton(label = "-1", onClick = { onQuantityChange(-1.0) })
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuantityButton(label = "+1", onClick = { onQuantityChange(1.0) })
                QuantityButton(label = "+5", onClick = { onQuantityChange(5.0) })
            }
        }
    }
}

@Composable
fun QuantityButton(
    label: String,
    onClick: () -> Unit
) {
    FilledTonalButton(
        onClick = onClick,
        modifier = Modifier
            .width(60.dp)
            .height(36.dp),
        contentPadding = PaddingValues(0.dp),
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(text = label, style = MaterialTheme.typography.labelMedium)
    }
}

@Preview(showBackground = true, device = "spec:width=411dp,height=891dp,navigationButtons=false")
@Composable
fun DashboardPreview() {
    ItemzTheme {
        val mockItems = listOf(
            ItemWithCategory(
                item = ItemEntity(
                    id = 1,
                    name = "String Lights",
                    categoryId = 1,
                    quantity = 2.0,
                    unitPrimary = "packs",
                    unitSecondary = "pcs",
                    unitConversionRate = 10.0,
                    flag = ItemFlag.STAR
                ),
                category = CategoryEntity(id = 1, name = "Decor", hexColor = "#FFEB3B")
            ),
            ItemWithCategory(
                item = ItemEntity(
                    id = 2,
                    name = "SSD 1TB",
                    categoryId = 2,
                    quantity = 5.0,
                    unitPrimary = "pcs",
                    unitSecondary = null,
                    unitConversionRate = 1.0,
                    flag = ItemFlag.WARNING
                ),
                category = CategoryEntity(id = 2, name = "Tech", hexColor = "#2196F3")
            )
        )
        
        // Note: DashboardViewModel needs a repository, which is hard to mock in preview without DI.
        // For preview, we can extract the content of DashboardScreen to a stateless version.
        DashboardContent(items = mockItems)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardContent(
    items: List<ItemWithCategory>,
    onAddItemClick: () -> Unit = {},
    onQuantityChange: (ItemWithCategory, Double) -> Unit = { _, _ -> }
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Itemz", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface,
                )
            )
        },
        floatingActionButton = {
            LargeFloatingActionButton(
                onClick = onAddItemClick,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add Item")
            }
        }
    ) { innerPadding ->
        if (items.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No items yet. Tap + to add.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(
                    start = 12.dp,
                    end = 12.dp,
                    top = 12.dp,
                    bottom = 80.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(innerPadding)
            ) {
                items(items, key = { it.item.id }) { itemWithCategory ->
                    ItemCard(
                        itemWithCategory = itemWithCategory,
                        onQuantityChange = { change ->
                            onQuantityChange(itemWithCategory, change)
                        }
                    )
                }
            }
        }
    }
}
