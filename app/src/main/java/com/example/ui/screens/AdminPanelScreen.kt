package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.MarkEmailUnread
import androidx.compose.material.icons.rounded.PhotoCamera
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import com.example.data.model.AdminRecord
import com.example.data.model.Category
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.MessageType
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.formatTaka
import com.example.ui.AdminSubTab
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.categoryIconFor
import com.example.util.MediaHelper
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AdminPanelScreen(
    activeSubTab: AdminSubTab,
    onSelectSubTab: (AdminSubTab) -> Unit,
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    storeSettings: StoreSettings,
    orders: List<Order>,
    users: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    threads: List<ChatThread>,
    selectedThreadId: String?,
    messages: List<ChatMessage>,
    isBusy: Boolean,
    onSeedDefaultCatalog: () -> Unit,
    onAddCategory: (name: String, iconKey: String, sortOrder: Long) -> Unit,
    onUpdateCategory: (categoryId: String, name: String, iconKey: String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveProduct: (
        existingId: String?,
        name: String,
        catId: String,
        catName: String,
        price: Double,
        unitType: String,
        unitLabel: String,
        minQty: Long,
        stepQty: Long,
        minQtyUnit: String,
        imageKey: String,
        customBase64: String?,
        desc: String,
        benefits: String,
        nutrition: String,
        inStock: Boolean,
        offerMinQuantity: Long,
        offerDiscountAmount: Double,
        offerLabel: String,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onDeleteOrder: (String) -> Unit,
    onUpdateCustomer: (userId: String, name: String, phone: String, email: String, addressNote: String) -> Unit,
    onMarkCustomerSeen: (String, Boolean) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (
        String?, String, String, String, String, String?, String?, String, Boolean, Long, () -> Unit
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onGrantAdminAccess: (String, String) -> Unit,
    onRevokeAdminAccess: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductForm by remember { mutableStateOf(false) }

    val unreadCount = remember(threads) { threads.sumOf { it.unreadByAdmin }.toInt() }
    val pendingOrderCount = remember(orders) {
        orders.count { it.status == OrderStatus.PENDING.name }
    }

    Scaffold(
        floatingActionButton = {
            if (activeSubTab == AdminSubTab.PRODUCTS) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null
                        showProductForm = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("admin_add_product_fab")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "নতুন সবজি যোগ করুন")
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = activeSubTab.ordinal,
                edgePadding = 12.dp
            ) {
                AdminSubTab.entries.forEach { tab ->
                    val badgeNum = when (tab) {
                        AdminSubTab.DASHBOARD, AdminSubTab.ORDERS -> pendingOrderCount
                        AdminSubTab.INBOX -> unreadCount
                        else -> 0
                    }
                    Tab(
                        selected = activeSubTab == tab,
                        onClick = { onSelectSubTab(tab) },
                        text = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(tab.labelBn, maxLines = 1)
                                if (badgeNum > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                        Text("$badgeNum", color = Color.White)
                                    }
                                }
                            }
                        },
                        modifier = Modifier.testTag("admin_tab_${tab.name.lowercase()}")
                    )
                }
            }

            when (activeSubTab) {
                AdminSubTab.DASHBOARD -> AdminDashboardScreen(
                    orders = orders,
                    registeredCustomersCount = users.size,
                    unreadMessagesCount = unreadCount,
                    isBusy = isBusy,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onOpenCustomerThread = { customerUid ->
                        onSelectThread(customerUid)
                        onSelectSubTab(AdminSubTab.INBOX)
                    },
                    onOpenCustomers = { onSelectSubTab(AdminSubTab.CUSTOMERS) },
                    onOpenAllOrders = { onSelectSubTab(AdminSubTab.ORDERS) },
                    onOpenInbox = { onSelectSubTab(AdminSubTab.INBOX) }
                )

                AdminSubTab.ORDERS -> AdminOrdersTab(
                    orders = orders,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onMarkOrderSeen = onMarkOrderSeen,
                    onDeleteOrder = onDeleteOrder
                )

                AdminSubTab.CUSTOMERS -> AdminCustomersTab(
                    users = users,
                    orders = orders,
                    isBusy = isBusy,
                    onOpenCustomerThread = { customerUid ->
                        onSelectThread(customerUid)
                        onSelectSubTab(AdminSubTab.INBOX)
                    },
                    onMarkCustomerSeen = onMarkCustomerSeen,
                    onUpdateCustomer = onUpdateCustomer,
                    onDeleteCustomer = onDeleteCustomer
                )

                AdminSubTab.PRODUCTS -> AdminProductsTab(
                    products = products,
                    onSeedDefaultCatalog = onSeedDefaultCatalog,
                    onEditProduct = {
                        editingProduct = it
                        showProductForm = true
                    },
                    onDeleteProduct = onDeleteProduct
                )

                AdminSubTab.CATEGORIES -> AdminCategoriesTab(
                    categories = categories,
                    isBusy = isBusy,
                    onAddCategory = onAddCategory,
                    onUpdateCategory = onUpdateCategory,
                    onDeleteCategory = onDeleteCategory
                )

                AdminSubTab.CONTROLS -> AdminControlsTab(
                    banners = banners,
                    storeSettings = storeSettings,
                    products = products,
                    users = users,
                    adminRecords = adminRecords,
                    isBusy = isBusy,
                    onSaveStoreSettings = onSaveStoreSettings,
                    onSaveBanner = onSaveBanner,
                    onDeleteBanner = onDeleteBanner,
                    onGrantAdminAccess = onGrantAdminAccess,
                    onRevokeAdminAccess = onRevokeAdminAccess,
                    onShowMessage = onShowMessage
                )

                AdminSubTab.INBOX -> AdminThreadsInboxScreen(
                    threads = threads,
                    selectedThreadId = selectedThreadId,
                    messages = messages,
                    onSelectThread = onSelectThread,
                    onSetThreadSeen = onSetThreadSeen,
                    onDeleteMessage = onDeleteMessage,
                    onSendMessage = onSendAdminMessage,
                    onShowMessage = onShowMessage
                )
            }
        }
    }

    if (showProductForm) {
        ProductEditorDialog(
            existingProduct = editingProduct,
            categories = categories,
            isBusy = isBusy,
            onAddCategory = onAddCategory,
            onDeleteCategory = onDeleteCategory,
            onDismiss = { showProductForm = false },
            onSave = { name, catId, catName, price, unitType, unitLabel, minQty, stepQty, minUnit, imageKey, customB64, desc, benefits, nutrition, inStock, offerMinQty, offerDiscount, offerLabel ->
                onSaveProduct(
                    editingProduct?.id,
                    name,
                    catId,
                    catName,
                    price,
                    unitType,
                    unitLabel,
                    minQty,
                    stepQty,
                    minUnit,
                    imageKey,
                    customB64,
                    desc,
                    benefits,
                    nutrition,
                    inStock,
                    offerMinQty,
                    offerDiscount,
                    offerLabel
                ) {
                    showProductForm = false
                }
            },
            onShowMessage = onShowMessage
        )
    }
}

@Composable
private fun AdminProductsTab(
    products: List<Product>,
    onSeedDefaultCatalog: () -> Unit,
    onEditProduct: (Product) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var isGridView by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "সবজির তালিকা (${products.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = { isGridView = !isGridView },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_products_view_toggle")
                    ) {
                        Icon(
                            imageVector = if (isGridView) Icons.Rounded.ViewList else Icons.Rounded.GridView,
                            contentDescription = if (isGridView) "লিস্ট ভিউ" else "গ্রিড ভিউ",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = onSeedDefaultCatalog,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Rounded.Sync, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ডিফল্ট লোড")
                    }
                }
            }
        }

        if (isGridView) {
            items(products.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { prod ->
                        AdminProductGridCard(
                            product = prod,
                            onEdit = { onEditProduct(prod) },
                            onDelete = { onDeleteProduct(prod.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(products, key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        ProductThumbnail(
                            imageKey = prod.imageKey,
                            customImageBase64 = prod.customImageBase64,
                            contentDescription = prod.name,
                            modifier = Modifier
                                .size(62.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prod.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${prod.priceHeadline()} • ${prod.minQuantityBadge()}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            val offerBadge = prod.offerBadgeText()
                            if (offerBadge != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = offerBadge,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "${prod.categoryName} • ${if (prod.inStock) "স্টক আছে" else "স্টক শেষ"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onEditProduct(prod) }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onDeleteProduct(prod.id) }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@Composable
private fun AdminProductGridCard(
    product: Product,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = modifier
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(10.dp)
        ) {
            ProductThumbnail(
                imageKey = product.imageKey,
                customImageBase64 = product.customImageBase64,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(98.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = product.priceHeadline(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            val offerBadge = product.offerBadgeText()
            if (offerBadge != null) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text(
                        text = offerBadge,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = "${product.categoryName} • ${if (product.inStock) "স্টক আছে" else "শেষ"}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(
                    onClick = onEdit,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary)
                }
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    isBusy: Boolean,
    onAddCategory: (String, String, Long) -> Unit,
    onUpdateCategory: (String, String, String) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("eco") }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    val icons = listOf("eco" to "পাতা", "grass" to "মূল", "spa" to "লতা", "local_florist" to "ফুল/মসলা")

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = "নতুন ক্যাটাগরি যোগ করুন",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = { Text("ক্যাটাগরির নাম") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_new_category_input")
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        icons.forEach { (key, label) ->
                            FilterChip(
                                selected = selectedIcon == key,
                                onClick = { selectedIcon = key },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIconFor(key),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                    Button(
                        onClick = {
                            if (newName.trim().isNotEmpty()) {
                                onAddCategory(newName.trim(), selectedIcon, (categories.size + 1).toLong())
                                newName = ""
                            }
                        },
                        enabled = !isBusy && newName.trim().isNotEmpty(),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_category_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("ক্যাটাগরি যোগ করুন")
                    }
                }
            }
        }

        items(categories, key = { it.id }) { cat ->
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = categoryIconFor(cat.iconKey),
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = cat.name,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(
                        onClick = { editingCategory = cat },
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("admin_edit_category_${cat.id}")
                    ) {
                        Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(
                        onClick = { onDeleteCategory(cat.id) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }

    val catToEdit = editingCategory
    if (catToEdit != null) {
        var editCatName by remember(catToEdit.id) { mutableStateOf(catToEdit.name) }
        var editCatIcon by remember(catToEdit.id) { mutableStateOf(catToEdit.iconKey) }

        AlertDialog(
            onDismissRequest = { editingCategory = null },
            title = { Text("ক্যাটাগরি এডিট করুন", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = editCatName,
                        onValueChange = { editCatName = it },
                        label = { Text("ক্যাটাগরির নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        icons.forEach { (key, label) ->
                            FilterChip(
                                selected = editCatIcon == key,
                                onClick = { editCatIcon = key },
                                leadingIcon = {
                                    Icon(
                                        imageVector = categoryIconFor(key),
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                label = { Text(label) }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editCatName.trim().isNotEmpty()) {
                            onUpdateCategory(catToEdit.id, editCatName.trim(), editCatIcon)
                            editingCategory = null
                        }
                    },
                    enabled = !isBusy && editCatName.trim().isNotEmpty()
                ) {
                    Text("আপডেট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCategory = null }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrdersTab(
    orders: List<Order>,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onDeleteOrder: (String) -> Unit
) {
    var orderPendingDelete by remember { mutableStateOf<Order?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "কাস্টমারের অর্ডার (${orders.size})",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        if (orders.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "এখনো কোনো অর্ডার আসেনি",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(orders, key = { it.id }) { order ->
                val currentStatus = OrderStatus.fromRaw(order.status)
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = order.customerName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (order.seenByAdmin) {
                                            MaterialTheme.colorScheme.primaryContainer
                                        } else {
                                            MaterialTheme.colorScheme.tertiaryContainer
                                        }
                                    ) {
                                        Text(
                                            text = if (order.seenByAdmin) "Seen" else "নতুন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (order.seenByAdmin) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.onTertiaryContainer
                                            },
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = "📞 ${order.customerPhone} • 📍 ${order.deliveryArea.ifBlank { "হোম ডেলিভারি" }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.primaryContainer
                                ) {
                                    Text(
                                        text = formatTaka(order.totalAmount),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMarkOrderSeen(order.id, !order.seenByAdmin) },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_seen_order_${order.id}")
                                ) {
                                    Icon(
                                        imageVector = if (order.seenByAdmin) Icons.Rounded.DoneAll else Icons.Rounded.MarkEmailUnread,
                                        contentDescription = if (order.seenByAdmin) "Unseen করুন" else "Seen মার্ক করুন",
                                        tint = if (order.seenByAdmin) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                                    )
                                }
                                IconButton(
                                    onClick = { orderPendingDelete = order },
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("admin_delete_order_${order.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = "অর্ডার ডিলিট",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        if (order.addressNote.isNotBlank()) {
                            Text(
                                text = "ঠিকানা: ${order.addressNote}",
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        if (order.latitude != null && order.longitude != null) {
                            val context = LocalContext.current
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = order.locationAddress.ifBlank {
                                                "GPS: ${String.format(Locale.US, "%.5f, %.5f", order.latitude, order.longitude)}"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = {
                                            val label = Uri.encode(order.customerName)
                                            val geoUri = Uri.parse("geo:${order.latitude},${order.longitude}?q=${order.latitude},${order.longitude}($label)")
                                            val mapIntent = Intent(Intent.ACTION_VIEW, geoUri)
                                            try {
                                                context.startActivity(mapIntent)
                                            } catch (_: Exception) {
                                                val webUri = Uri.parse("https://maps.google.com/?q=${order.latitude},${order.longitude}")
                                                context.startActivity(Intent(Intent.ACTION_VIEW, webUri))
                                            }
                                        },
                                        shape = RoundedCornerShape(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Map,
                                            contentDescription = "ম্যাপে দেখুন",
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("ম্যাপ")
                                    }
                                }
                            }
                        }

                        Text(
                            text = order.itemsSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (order.paymentType == "PREPAYMENT") {
                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = "পেমেন্ট: ${order.paymentMethod}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                if (order.paymentType == "PREPAYMENT") {
                                    Text(
                                        text = "TrxID: ${order.paymentTransactionId.ifBlank { "দেওয়া হয়নি" }}${if (order.paymentSenderPhone.isNotBlank()) " • প্রেরক: ${order.paymentSenderPhone}" else ""}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer
                                    )
                                }
                            }
                        }

                        Text(
                            text = "স্ট্যাটাস পরিবর্তন করুন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OrderStatus.entries.forEach { st ->
                                FilterChip(
                                    selected = currentStatus == st,
                                    onClick = {
                                        if (currentStatus != st) {
                                            onUpdateOrderStatus(order.id, st)
                                        }
                                    },
                                    label = { Text(st.labelBn) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    val delOrder = orderPendingDelete
    if (delOrder != null) {
        AlertDialog(
            onDismissRequest = { orderPendingDelete = null },
            title = { Text("অর্ডার ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "${delOrder.customerName}-এর ${formatTaka(delOrder.totalAmount)} মূল্যের অর্ডারটি স্থায়ীভাবে মুছে ফেলা হবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteOrder(delOrder.id)
                        orderPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { orderPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductEditorDialog(
    existingProduct: Product?,
    categories: List<Category>,
    isBusy: Boolean,
    onAddCategory: (name: String, iconKey: String, sortOrder: Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        catId: String,
        catName: String,
        price: Double,
        unitType: String,
        unitLabel: String,
        minQty: Long,
        stepQty: Long,
        minUnit: String,
        imageKey: String,
        customBase64: String?,
        desc: String,
        benefits: String,
        nutrition: String,
        inStock: Boolean,
        offerMinQuantity: Long,
        offerDiscountAmount: Double,
        offerLabel: String
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == existingProduct?.categoryId } ?: categories.firstOrNull()
        )
    }
    LaunchedEffect(categories) {
        if (selectedCategory == null || categories.none { it.id == selectedCategory?.id }) {
            selectedCategory = categories.firstOrNull()
        }
    }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showQuickAddCategoryDialog by remember { mutableStateOf(false) }
    var categoryPendingDelete by remember { mutableStateOf<Category?>(null) }

    var priceText by remember {
        mutableStateOf(existingProduct?.pricePerBaseUnit?.toInt()?.toString() ?: "")
    }
    var unitType by remember { mutableStateOf(existingProduct?.unitType ?: "kg") }
    var minQtyText by remember {
        mutableStateOf(existingProduct?.minQuantity?.toString() ?: "250")
    }
    var stepQtyText by remember {
        mutableStateOf(existingProduct?.stepQuantity?.toString() ?: "250")
    }
    var minQtyUnit by remember { mutableStateOf(existingProduct?.minQuantityUnit ?: "gram") }
    var imageKey by remember { mutableStateOf(existingProduct?.imageKey ?: "veg_roots") }
    var customBase64 by remember { mutableStateOf(existingProduct?.customImageBase64) }
    var description by remember { mutableStateOf(existingProduct?.description ?: "") }
    var benefits by remember { mutableStateOf(existingProduct?.benefits ?: "") }
    var nutrition by remember { mutableStateOf(existingProduct?.nutrition ?: "") }
    var inStock by remember { mutableStateOf(existingProduct?.inStock ?: true) }

    var offerMinQtyText by remember {
        mutableStateOf(
            existingProduct?.offerMinQuantity?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var offerDiscountText by remember {
        mutableStateOf(
            existingProduct?.offerDiscountAmount?.takeIf { it > 0.0 }?.toInt()?.toString() ?: ""
        )
    }
    var offerLabelText by remember {
        mutableStateOf(existingProduct?.offerLabel ?: "")
    }

    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val galleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressImageToBase64(context, uri)
                if (b64 != null) {
                    customBase64 = b64
                    onShowMessage("গ্যালারি থেকে ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressImageToBase64(context, uri)
                if (b64 != null) {
                    customBase64 = b64
                    onShowMessage("ক্যামেরা থেকে ছবি তোলা হয়েছে")
                } else {
                    onShowMessage("ছবি প্রসেস করা যায়নি")
                }
            }
        }
    }

    val launchCameraCapture: () -> Unit = {
        val uri = MediaHelper.createCameraImageFileUri(context)
        pendingCameraUri = uri
        cameraLauncher.launch(uri)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchCameraCapture()
        } else {
            onShowMessage("ক্যামেরা ব্যবহারের অনুমতি দেওয়া হয়নি")
        }
    }

    val unitHint = when (minQtyUnit) {
        "gram" -> "গ্রাম"
        "kg" -> "কেজি"
        "piece" -> "পিস"
        "bunch" -> "আঁটি"
        else -> minQtyUnit
    }

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false,
            dismissOnBackPress = false
        )
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 560.dp)
                .padding(horizontal = 14.dp, vertical = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Header bar with explicit Close (✕) button
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 8.dp)
                ) {
                    Text(
                        text = if (existingProduct == null) "নতুন সবজি যোগ করুন" else "সবজি এডিট করুন",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("close_product_editor_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 20.dp, vertical = 16.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("সবজির নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Category ExposedDropdownMenuBox with Add & Delete inside
                    ExposedDropdownMenuBox(
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.name ?: "ক্যাটাগরি নির্বাচন করুন",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("ক্যাটাগরি *") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded)
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable, enabled = true)
                                .testTag("product_category_dropdown")
                        )
                        ExposedDropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            categories.forEach { cat ->
                                DropdownMenuItem(
                                    text = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = cat.name,
                                                fontWeight = if (selectedCategory?.id == cat.id) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.weight(1f)
                                            )
                                            IconButton(
                                                onClick = {
                                                    categoryDropdownExpanded = false
                                                    categoryPendingDelete = cat
                                                },
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.DeleteOutline,
                                                    contentDescription = "ক্যাটাগরি ডিলিট",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    },
                                    onClick = {
                                        selectedCategory = cat
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                            HorizontalDivider()
                            DropdownMenuItem(
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                },
                                text = {
                                    Text(
                                        text = "নতুন ক্যাটাগরি যোগ করুন",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                onClick = {
                                    categoryDropdownExpanded = false
                                    showQuickAddCategoryDialog = true
                                }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { priceText = it },
                            label = { Text("দাম (৳) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = minQtyText,
                            onValueChange = { minQtyText = it },
                            label = { Text("ন্যূনতম পরিমাণ *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text("মূল একক (দাম নির্ধারণ)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("kg" to "কেজি", "piece" to "পিস", "bunch" to "আঁটি").forEach { (u, lbl) ->
                            FilterChip(
                                selected = unitType == u,
                                onClick = {
                                    unitType = u
                                    if (u == "kg") {
                                        minQtyUnit = "gram"
                                        if (minQtyText == "1") minQtyText = "250"
                                        stepQtyText = "250"
                                    } else {
                                        minQtyUnit = u
                                        minQtyText = "1"
                                        stepQtyText = "1"
                                    }
                                },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    Text("ন্যূনতম পরিমাণের একক", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("gram" to "গ্রাম", "kg" to "কেজি", "piece" to "পিস", "bunch" to "আঁটি").forEach { (u, lbl) ->
                            FilterChip(
                                selected = minQtyUnit == u,
                                onClick = { minQtyUnit = u },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = stepQtyText,
                        onValueChange = { stepQtyText = it },
                        label = { Text("কার্টে বাড়ানো/কমানোর ধাপ (Step)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Offer Price / Bulk Discount Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalOffer,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "অফার মূল্য / পরিমাণ ছাড় (ঐচ্ছিক)",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = offerMinQtyText,
                                    onValueChange = { offerMinQtyText = it },
                                    label = { Text("ন্যূনতম ($unitHint)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = offerDiscountText,
                                    onValueChange = { offerDiscountText = it },
                                    label = { Text("ছাড় (৳)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = offerLabelText,
                                onValueChange = { offerLabelText = it },
                                label = { Text("অফার ব্যাজ লেখা (ঐচ্ছিক)") },
                                placeholder = { Text("যেমন: 1 kg নিলে ৳20 ছাড়") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }

                    // Camera & Gallery Photo Upload (preset icon chips removed)
                    Text("সবজির ছবি", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            ProductThumbnail(
                                imageKey = imageKey,
                                customImageBase64 = customBase64,
                                contentDescription = "সবজির ছবি প্রিভিউ",
                                modifier = Modifier
                                    .size(72.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            if (customBase64 != null) {
                                Surface(
                                    onClick = { customBase64 = null },
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Close,
                                            contentDescription = "ছবি মুছুন",
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.CAMERA
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        launchCameraCapture()
                                    } else {
                                        cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("product_camera_button")
                            ) {
                                Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ক্যামেরা")
                            }
                            OutlinedButton(
                                onClick = {
                                    galleryPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("product_gallery_button")
                            ) {
                                Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("গ্যালারি")
                            }
                        }
                    }

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("গুণাগুণ *") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = benefits,
                        onValueChange = { benefits = it },
                        label = { Text("স্বাস্থ্য উপকারিতা *") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nutrition,
                        onValueChange = { nutrition = it },
                        label = { Text("পুষ্টি উপাদান *") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("স্টকে আছে", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = inStock, onCheckedChange = { inStock = it })
                    }

                    Button(
                        onClick = {
                            val cat = selectedCategory
                            val price = priceText.toDoubleOrNull() ?: 0.0
                            val minQty = minQtyText.toLongOrNull() ?: 1L
                            val stepQty = stepQtyText.toLongOrNull() ?: 1L
                            val offerMinQty = offerMinQtyText.toLongOrNull() ?: 0L
                            val offerDiscount = offerDiscountText.toDoubleOrNull() ?: 0.0
                            val unitLbl = when (unitType) {
                                "piece" -> "পিস"
                                "bunch" -> "আঁটি"
                                else -> "কেজি"
                            }
                            if (name.isBlank() || cat == null || price <= 0.0) {
                                onShowMessage("সবজির নাম, ক্যাটাগরি ও সঠিক দাম লিখুন")
                            } else {
                                onSave(
                                    name,
                                    cat.id,
                                    cat.name,
                                    price,
                                    unitType,
                                    unitLbl,
                                    minQty,
                                    stepQty,
                                    minQtyUnit,
                                    imageKey,
                                    customBase64,
                                    description,
                                    benefits,
                                    nutrition,
                                    inStock,
                                    offerMinQty,
                                    offerDiscount,
                                    offerLabelText.trim()
                                )
                            }
                        },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                    ) {
                        Text("সংরক্ষণ করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showQuickAddCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showQuickAddCategoryDialog = false },
            title = { Text("নতুন ক্যাটাগরি যোগ করুন", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = newCatName,
                    onValueChange = { newCatName = it },
                    label = { Text("ক্যাটাগরির নাম") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCatName.trim().isNotEmpty()) {
                            onAddCategory(newCatName.trim(), "eco", (categories.size + 1).toLong())
                            showQuickAddCategoryDialog = false
                        }
                    },
                    enabled = newCatName.trim().isNotEmpty()
                ) {
                    Text("যোগ করুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showQuickAddCategoryDialog = false }) { Text("বাতিল") }
            }
        )
    }

    val catToDelete = categoryPendingDelete
    if (catToDelete != null) {
        AlertDialog(
            onDismissRequest = { categoryPendingDelete = null },
            title = { Text("ক্যাটাগরি ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("\"${catToDelete.name}\" ক্যাটাগরি মুছে ফেলা হবে।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(catToDelete.id)
                        if (selectedCategory?.id == catToDelete.id) {
                            selectedCategory = categories.firstOrNull { it.id != catToDelete.id }
                        }
                        categoryPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { categoryPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }
}
