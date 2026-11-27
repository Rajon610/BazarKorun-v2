package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Badge
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.unit.dp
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
        onDone: () -> Unit
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (Boolean, String) -> Unit,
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
                        AdminSubTab.CUSTOMERS -> users.size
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
                    onUpdateOrderStatus = onUpdateOrderStatus
                )

                AdminSubTab.CUSTOMERS -> AdminCustomersTab(
                    users = users,
                    orders = orders,
                    onOpenCustomerThread = { customerUid ->
                        onSelectThread(customerUid)
                        onSelectSubTab(AdminSubTab.INBOX)
                    }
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
                    onSendMessage = onSendAdminMessage,
                    onShowMessage = onShowMessage
                )
            }
        }
    }

    if (showProductForm) {
        ProductEditorSheet(
            existingProduct = editingProduct,
            categories = categories,
            isBusy = isBusy,
            onDismiss = { showProductForm = false },
            onSave = { name, catId, catName, price, unitType, unitLabel, minQty, stepQty, minUnit, imageKey, customB64, desc, benefits, nutrition, inStock ->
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
                    inStock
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
                    fontWeight = FontWeight.Bold
                )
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

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    isBusy: Boolean,
    onAddCategory: (String, String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("eco") }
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
                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrdersTab(
    orders: List<Order>,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit
) {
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
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column {
                                Text(
                                    text = order.customerName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "📞 ${order.customerPhone} • 📍 ${order.deliveryArea}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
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
                                                "GPS: ${String.format(java.util.Locale.US, "%.5f, %.5f", order.latitude, order.longitude)}"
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
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorSheet(
    existingProduct: Product?,
    categories: List<Category>,
    isBusy: Boolean,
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
        inStock: Boolean
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var selectedCategory by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == existingProduct?.categoryId } ?: categories.firstOrNull()
        )
    }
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

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressImageToBase64(context, uri)
                if (b64 != null) {
                    customBase64 = b64
                    onShowMessage("ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = if (existingProduct == null) "নতুন সবজি যোগ করুন" else "সবজি এডিট করুন",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("সবজির নাম *") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Text("ক্যাটাগরি *", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory?.id == cat.id,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.name) }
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

            Text("ছবি নির্বাচন", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("veg_roots" to "মূল", "veg_leafy" to "শাক", "veg_gourds" to "লাউ").forEach { (k, l) ->
                    FilterChip(
                        selected = imageKey == k && customBase64 == null,
                        onClick = {
                            imageKey = k
                            customBase64 = null
                        },
                        label = { Text(l) }
                    )
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    }
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("গ্যালারি")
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
                            inStock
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
