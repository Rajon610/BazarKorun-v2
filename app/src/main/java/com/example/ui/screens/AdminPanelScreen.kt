package com.example.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Collections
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
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.data.model.AdminRecord
import com.example.data.model.AppReview
import com.example.data.model.Category
import com.example.data.model.CategoryTreeHelper
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.DISPLAY_PRICE_UNIT_OPTIONS
import com.example.data.model.MessageType
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PrepaymentWallet
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.QUANTITY_UNIT_OPTIONS
import com.example.data.model.QrLinkItem
import com.example.data.model.SELLING_UNIT_OPTIONS
import com.example.data.model.StoreSettings
import com.example.data.model.StoreNotice
import com.example.data.model.UserProfile
import com.example.data.model.computePackPriceFromUnitRate
import com.example.data.model.computeUnitRateFromPack
import com.example.data.model.formatTaka
import com.example.ui.AdminSubTab
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.PremiumCategoryChip
import com.example.ui.components.PremiumEmptyState
import com.example.ui.components.PremiumFormSection
import com.example.ui.components.PremiumSearchField
import com.example.ui.components.PremiumSectionHeader
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.categoryIconFor
import com.example.util.EnglishNameGenerator
import com.example.util.MediaHelper
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun AdminPanelScreen(
    activeSubTab: AdminSubTab,
    onSelectSubTab: (AdminSubTab) -> Unit,
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    qrLinks: List<QrLinkItem> = emptyList(),
    storeSettings: StoreSettings,
    orders: List<Order>,
    users: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    threads: List<ChatThread>,
    selectedThreadId: String?,
    messages: List<ChatMessage>,
    productReviews: List<ProductReview> = emptyList(),
    appReviews: List<AppReview> = emptyList(),
    storeNotices: List<StoreNotice> = emptyList(),
    isBusy: Boolean,
    onSeedDefaultCatalog: () -> Unit,
    onAddCategory: (name: String, iconKey: String, sortOrder: Long, parentId: String, level: Long, iconImageBase64: String) -> Unit,
    onUpdateCategory: (categoryId: String, name: String, iconKey: String, parentId: String?, level: Long?, iconImageBase64: String?) -> Unit,
    onReorderCategory: (categoryId: String, sortOrder: Long) -> Unit = { _, _ -> },
    onDeleteCategory: (String) -> Unit,
    onSaveProduct: (
        existingId: String?,
        name: String,
        nameEn: String,
        catId: String,
        catName: String,
        subCatId: String,
        subCategory: String,
        subSubCatId: String,
        subSubCategory: String,
        sortOrder: Long,
        price: Double,
        unitType: String,
        unitLabel: String,
        displayPriceQuantity: Long,
        displayPriceUnit: String,
        displayPriceLabel: String,
        minQty: Long,
        stepQty: Long,
        minQtyUnit: String,
        imageKey: String,
        customBase64: String?,
        galleryImagesBase64: List<String>,
        desc: String,
        descEn: String,
        headline: String,
        headlineEn: String,
        showOnHome: Boolean,
        inStock: Boolean,
        offerMinQuantity: Long,
        offerDiscountAmount: Double,
        offerLabel: String,
        onDone: () -> Unit
    ) -> Unit,
    onReorderProduct: (productId: String, sortOrder: Long) -> Unit = { _, _ -> },
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onCreateManualOrder: (
        customerName: String,
        customerPhone: String,
        deliveryArea: String,
        addressNote: String,
        itemsSummary: String,
        totalAmount: Double,
        deliveryFeeAmount: Double,
        deliveryChargeText: String,
        paymentMethod: String,
        status: OrderStatus,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _ -> },
    onUpdateOrderByAdmin: (
        orderId: String,
        customerName: String,
        customerPhone: String,
        deliveryArea: String,
        addressNote: String,
        itemsSummary: String,
        totalAmount: Double,
        deliveryFeeAmount: Double,
        deliveryChargeText: String,
        paymentMethod: String,
        status: OrderStatus,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onDeleteOrder: (String) -> Unit,
    onCreateCustomer: (name: String, phone: String, email: String, deliveryArea: String, addressNote: String, onDone: () -> Unit) -> Unit = { _, _, _, _, _, _ -> },
    onUpdateCustomer: (userId: String, name: String, phone: String, email: String, addressNote: String, deliveryArea: String) -> Unit,
    onMarkCustomerSeen: (String, Boolean) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onCreateOrUpdateThread: (existingThreadId: String?, customerName: String, customerPhone: String, initialMessageText: String) -> Unit = { _, _, _, _ -> },
    onDeleteThread: (String) -> Unit = {},
    onDeleteMessage: (String, String) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (
        String?, String, String, String, String, String?, String?, String, Boolean, Long, () -> Unit
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveStoreNotice: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onUpdateStoreNotice: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteStoreNotice: (String) -> Unit = {},
    onSaveQrLink: (
        existingQrId: String?,
        title: String,
        description: String,
        targetUrl: String,
        customImageBase64: String?,
        placement: String,
        active: Boolean,
        sortOrder: Long,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteQrLink: (String) -> Unit = {},
    onGrantAdminAccess: (String, String) -> Unit,
    onRevokeAdminAccess: (String) -> Unit,
    onDeleteProductReview: (String) -> Unit = {},
    onDeleteAppReview: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingProduct by remember { mutableStateOf<Product?>(null) }
    var showProductForm by remember { mutableStateOf(false) }

    // ড্যাশবোর্ডের সাম্প্রতিক অর্ডার থেকে সরাসরি নতুন অর্ডার / এডিট (#৩৭)।
    var showDashboardOrderEditor by remember { mutableStateOf(false) }
    var dashboardEditingOrder by remember { mutableStateOf<Order?>(null) }

    val unreadCount = remember(threads) { threads.sumOf { it.unreadByAdmin }.toInt() }
    val pendingOrderCount = remember(orders) {
        orders.count { it.status == OrderStatus.PENDING.name }
    }

    val adminDrawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val adminScope = rememberCoroutineScope()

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
                    Icon(Icons.Rounded.Add, contentDescription = "নতুন পণ্য যোগ করুন")
                }
            }
        },
        modifier = modifier.fillMaxSize()
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val useRail = maxWidth >= 840.dp
            val adminContent: @Composable () -> Unit = {
                AdminPanelContent(
                    activeSubTab = activeSubTab,
                    onSelectSubTab = onSelectSubTab,
                    categories = categories,
                    products = products,
                    banners = banners,
                    qrLinks = qrLinks,
                    storeSettings = storeSettings,
                    orders = orders,
                    users = users,
                    adminRecords = adminRecords,
                    threads = threads,
                    selectedThreadId = selectedThreadId,
                    messages = messages,
                    productReviews = productReviews,
                    appReviews = appReviews,
                    storeNotices = storeNotices,
                    isBusy = isBusy,
                    onSeedDefaultCatalog = onSeedDefaultCatalog,
                    onAddCategory = onAddCategory,
                    onUpdateCategory = onUpdateCategory,
                    onReorderCategory = onReorderCategory,
                    onDeleteCategory = onDeleteCategory,
                    onEditProduct = {
                        editingProduct = it
                        showProductForm = true
                    },
                    onAddProduct = {
                        editingProduct = null
                        showProductForm = true
                    },
                    onReorderProduct = onReorderProduct,
                    onDeleteProduct = onDeleteProduct,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onMarkOrderSeen = onMarkOrderSeen,
                    onCreateManualOrder = onCreateManualOrder,
                    onUpdateOrderByAdmin = onUpdateOrderByAdmin,
                    onDeleteOrder = onDeleteOrder,
                    onCreateCustomer = onCreateCustomer,
                    onUpdateCustomer = onUpdateCustomer,
                    onMarkCustomerSeen = onMarkCustomerSeen,
                    onDeleteCustomer = onDeleteCustomer,
                    onSelectThread = onSelectThread,
                    onSetThreadSeen = onSetThreadSeen,
                    onCreateOrUpdateThread = onCreateOrUpdateThread,
                    onDeleteThread = onDeleteThread,
                    onDeleteMessage = onDeleteMessage,
                    onSendAdminMessage = onSendAdminMessage,
                    onSaveStoreSettings = onSaveStoreSettings,
                    onSaveBanner = onSaveBanner,
                    onDeleteBanner = onDeleteBanner,
                    onSaveStoreNotice = onSaveStoreNotice,
                    onUpdateStoreNotice = onUpdateStoreNotice,
                    onDeleteStoreNotice = onDeleteStoreNotice,
                    onAddDashboardOrder = {
                        dashboardEditingOrder = null
                        showDashboardOrderEditor = true
                    },
                    onEditDashboardOrder = {
                        dashboardEditingOrder = it
                        showDashboardOrderEditor = true
                    },
                    onDeleteDashboardOrder = onDeleteOrder,
                    onSaveQrLink = onSaveQrLink,
                    onDeleteQrLink = onDeleteQrLink,
                    onGrantAdminAccess = onGrantAdminAccess,
                    onRevokeAdminAccess = onRevokeAdminAccess,
                    onDeleteProductReview = onDeleteProductReview,
                    onDeleteAppReview = onDeleteAppReview,
                    onShowMessage = onShowMessage
                )
            }
            if (useRail) {
                Row(modifier = Modifier.fillMaxSize()) {
                    AdminNavRail(
                        activeSubTab = activeSubTab,
                        pendingOrderCount = pendingOrderCount,
                        unreadCount = unreadCount,
                        onSelectSubTab = onSelectSubTab
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        adminContent()
                    }
                }
            } else {
                ModalNavigationDrawer(
                    drawerState = adminDrawerState,
                    drawerContent = {
                        ModalDrawerSheet {
                            AdminNavDrawerContent(
                                activeSubTab = activeSubTab,
                                pendingOrderCount = pendingOrderCount,
                                unreadCount = unreadCount,
                                onSelectSubTab = {
                                    onSelectSubTab(it)
                                    adminScope.launch { adminDrawerState.close() }
                                }
                            )
                        }
                    }
                ) {
                    Column(modifier = Modifier.fillMaxSize()) {
                        AdminTopBar(
                            activeSubTab = activeSubTab,
                            pendingOrderCount = pendingOrderCount,
                            onMenuClick = { adminScope.launch { adminDrawerState.open() } }
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        ) {
                            adminContent()
                        }
                    }
                }
            }
        }
    }

    if (showProductForm) {
        ProductEditorDialog(
            existingProduct = editingProduct,
            categories = categories,
            defaultSortOrder = (products.size + 1).toLong(),
            isBusy = isBusy,
            onAddCategory = onAddCategory,
            onDeleteCategory = onDeleteCategory,
            onDismiss = { showProductForm = false },
            onSave = { name, nameEn, catId, catName, subCatId, subCategory, subSubCatId, subSubCategory, sortOrder, price, unitType, unitLabel, displayPriceQty, displayPriceUnit, displayPriceLabel, minQty, stepQty, minUnit, imageKey, customB64, gallery, desc, descEn, headline, headlineEn, showHome, inStock, offerMinQty, offerDiscount, offerLabel ->
                onSaveProduct(
                    editingProduct?.id,
                    name,
                    nameEn,
                    catId,
                    catName,
                    subCatId,
                    subCategory,
                    subSubCatId,
                    subSubCategory,
                    sortOrder,
                    price,
                    unitType,
                    unitLabel,
                    displayPriceQty,
                    displayPriceUnit,
                    displayPriceLabel,
                    minQty,
                    stepQty,
                    minUnit,
                    imageKey,
                    customB64,
                    gallery,
                    desc,
                    descEn,
                    headline,
                    headlineEn,
                    showHome,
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

    // ড্যাশবোর্ড থেকে নতুন অর্ডার / অর্ডার এডিট (#৩৭) — একই এডিটর পেজ।
    if (showDashboardOrderEditor) {
        OrderEditorDialog(
            existingOrder = dashboardEditingOrder,
            isBusy = isBusy,
            onDismiss = { showDashboardOrderEditor = false },
            onSave = { cName, cPhone, dArea, addr, summary, total, fee, chargeTxt, payMethod, status ->
                val target = dashboardEditingOrder
                if (target == null) {
                    onCreateManualOrder(
                        cName,
                        cPhone,
                        dArea,
                        addr,
                        summary,
                        total,
                        fee,
                        chargeTxt,
                        payMethod,
                        status
                    ) {
                        showDashboardOrderEditor = false
                    }
                } else {
                    onUpdateOrderByAdmin(
                        target.id,
                        cName,
                        cPhone,
                        dArea,
                        addr,
                        summary,
                        total,
                        fee,
                        chargeTxt,
                        payMethod,
                        status
                    ) {
                        showDashboardOrderEditor = false
                    }
                }
            }
        )
    }
}


@Composable
private fun AdminPanelContent(
    activeSubTab: AdminSubTab,
    onSelectSubTab: (AdminSubTab) -> Unit,
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    qrLinks: List<QrLinkItem>,
    storeSettings: StoreSettings,
    orders: List<Order>,
    users: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    threads: List<ChatThread>,
    selectedThreadId: String?,
    messages: List<ChatMessage>,
    productReviews: List<ProductReview>,
    appReviews: List<AppReview>,
    storeNotices: List<StoreNotice> = emptyList(),
    isBusy: Boolean,
    onSeedDefaultCatalog: () -> Unit,
    onAddCategory: (String, String, Long, String, Long, String) -> Unit,
    onUpdateCategory: (String, String, String, String?, Long?, String?) -> Unit,
    onReorderCategory: (String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onAddProduct: () -> Unit = {},
    onEditProduct: (Product) -> Unit,
    onReorderProduct: (String, Long) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onCreateManualOrder: (String, String, String, String, String, Double, Double, String, String, OrderStatus, () -> Unit) -> Unit,
    onUpdateOrderByAdmin: (String, String, String, String, String, String, Double, Double, String, String, OrderStatus, () -> Unit) -> Unit,
    onDeleteOrder: (String) -> Unit,
    onCreateCustomer: (String, String, String, String, String, () -> Unit) -> Unit,
    onUpdateCustomer: (String, String, String, String, String, String) -> Unit,
    onMarkCustomerSeen: (String, Boolean) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onSelectThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onCreateOrUpdateThread: (String?, String, String, String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (String?, String, String, String, String, String?, String?, String, Boolean, Long, () -> Unit) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveStoreNotice: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onUpdateStoreNotice: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteStoreNotice: (String) -> Unit = {},
    onAddDashboardOrder: () -> Unit = {},
    onEditDashboardOrder: (Order) -> Unit = {},
    onDeleteDashboardOrder: (String) -> Unit = {},
    onSaveQrLink: (String?, String, String, String, String?, String, Boolean, Long, () -> Unit) -> Unit,
    onDeleteQrLink: (String) -> Unit,
    onGrantAdminAccess: (String, String) -> Unit,
    onRevokeAdminAccess: (String) -> Unit,
    onDeleteProductReview: (String) -> Unit,
    onDeleteAppReview: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val unreadCount = remember(threads) { threads.sumOf { it.unreadByAdmin }.toInt() }

    when (activeSubTab) {
        AdminSubTab.DASHBOARD -> AdminDashboardScreen(
            orders = orders,
            registeredCustomersCount = users.size,
            productsCount = products.size,
            unreadMessagesCount = unreadCount,
            isBusy = isBusy,
            onUpdateOrderStatus = onUpdateOrderStatus,
            onOpenCustomerThread = { customerUid ->
                onSelectThread(customerUid)
                onSelectSubTab(AdminSubTab.INBOX)
            },
            onOpenCustomers = { onSelectSubTab(AdminSubTab.CUSTOMERS) },
            onOpenAllOrders = { onSelectSubTab(AdminSubTab.ORDERS) },
            onOpenInbox = { onSelectSubTab(AdminSubTab.INBOX) },
            onAddOrder = onAddDashboardOrder,
            onEditOrder = onEditDashboardOrder,
            onDeleteOrder = onDeleteDashboardOrder
        )

        AdminSubTab.ORDERS -> AdminOrdersTab(
            orders = orders,
            isBusy = isBusy,
            onUpdateOrderStatus = onUpdateOrderStatus,
            onMarkOrderSeen = onMarkOrderSeen,
            onCreateManualOrder = onCreateManualOrder,
            onUpdateOrder = onUpdateOrderByAdmin,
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
            onCreateCustomer = onCreateCustomer,
            onUpdateCustomer = onUpdateCustomer,
            onDeleteCustomer = onDeleteCustomer
        )

        AdminSubTab.PRODUCTS -> AdminProductsTab(
            categories = categories,
            products = products,
            onSeedDefaultCatalog = onSeedDefaultCatalog,
            onAddProduct = onAddProduct,
            onEditProduct = onEditProduct,
            onReorderProduct = onReorderProduct,
            onDeleteProduct = onDeleteProduct
        )

        AdminSubTab.CATEGORIES -> AdminCategoriesTab(
            categories = categories,
            isBusy = isBusy,
            onAddCategory = onAddCategory,
            onUpdateCategory = onUpdateCategory,
            onReorderCategory = onReorderCategory,
            onDeleteCategory = onDeleteCategory
        )

        AdminSubTab.CONTROLS -> AdminControlsTab(
            banners = banners,
            qrLinks = qrLinks,
            storeSettings = storeSettings,
            products = products,
            users = users,
            adminRecords = adminRecords,
            productReviews = productReviews,
            appReviews = appReviews,
            storeNotices = storeNotices,
            isBusy = isBusy,
            onSaveStoreSettings = onSaveStoreSettings,
            onSaveBanner = onSaveBanner,
            onDeleteBanner = onDeleteBanner,
            onSaveStoreNotice = onSaveStoreNotice,
            onUpdateStoreNotice = onUpdateStoreNotice,
            onDeleteStoreNotice = onDeleteStoreNotice,
            onSaveQrLink = onSaveQrLink,
            onDeleteQrLink = onDeleteQrLink,
            onGrantAdminAccess = onGrantAdminAccess,
            onRevokeAdminAccess = onRevokeAdminAccess,
            onDeleteProductReview = onDeleteProductReview,
            onDeleteAppReview = onDeleteAppReview,
            onShowMessage = onShowMessage
        )

        AdminSubTab.INBOX -> AdminThreadsInboxScreen(
            threads = threads,
            selectedThreadId = selectedThreadId,
            messages = messages,
            isBusy = isBusy,
            onSelectThread = onSelectThread,
            onSetThreadSeen = onSetThreadSeen,
            onCreateOrUpdateThread = onCreateOrUpdateThread,
            onDeleteThread = onDeleteThread,
            onDeleteMessage = onDeleteMessage,
            onSendMessage = onSendAdminMessage,
            onShowMessage = onShowMessage
        )
    }
}

private fun adminTabIcon(tab: AdminSubTab): androidx.compose.ui.graphics.vector.ImageVector =
    when (tab) {
        AdminSubTab.DASHBOARD -> Icons.Rounded.Dashboard
        AdminSubTab.ORDERS -> Icons.Rounded.ReceiptLong
        AdminSubTab.CUSTOMERS -> Icons.Rounded.People
        AdminSubTab.PRODUCTS -> Icons.Rounded.Inventory2
        AdminSubTab.CATEGORIES -> Icons.Rounded.Category
        AdminSubTab.CONTROLS -> Icons.Rounded.Settings
        AdminSubTab.INBOX -> Icons.Rounded.ChatBubble
    }

private fun adminTabBadge(tab: AdminSubTab, pendingOrderCount: Int, unreadCount: Int): Int =
    when (tab) {
        AdminSubTab.DASHBOARD, AdminSubTab.ORDERS -> pendingOrderCount
        AdminSubTab.INBOX -> unreadCount
        else -> 0
    }

/** Left navigation rail for wide screens (tablets / landscape). */
@Composable
private fun AdminNavRail(
    activeSubTab: AdminSubTab,
    pendingOrderCount: Int,
    unreadCount: Int,
    onSelectSubTab: (AdminSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = modifier.testTag("admin_nav_rail")
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        AdminSubTab.entries.forEach { tab ->
            val badgeNum = adminTabBadge(tab, pendingOrderCount, unreadCount)
            NavigationRailItem(
                selected = activeSubTab == tab,
                onClick = { onSelectSubTab(tab) },
                icon = {
                    BadgedBox(
                        badge = {
                            if (badgeNum > 0) {
                                Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                    Text("$badgeNum", color = Color.White)
                                }
                            }
                        }
                    ) {
                        Icon(adminTabIcon(tab), contentDescription = tab.labelBn)
                    }
                },
                label = { Text(tab.labelBn, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.testTag("admin_rail_${tab.name.lowercase()}")
            )
        }
    }
}

/** Drawer content for phones — brand header + one clean item per section. */
@Composable
private fun AdminNavDrawerContent(
    activeSubTab: AdminSubTab,
    pendingOrderCount: Int,
    unreadCount: Int,
    onSelectSubTab: (AdminSubTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFF0B5D2B), Color(0xFF16A34A))
                    )
                )
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.AdminPanelSettings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "বাজার করুন",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "এডমিন প্যানেল",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color(0xFFDCFCE7)
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        AdminSubTab.entries.forEach { tab ->
            val badgeNum = adminTabBadge(tab, pendingOrderCount, unreadCount)
            NavigationDrawerItem(
                label = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = tab.labelBn,
                            maxLines = 1,
                            modifier = Modifier.weight(1f)
                        )
                        if (badgeNum > 0) {
                            Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                Text("$badgeNum", color = Color.White)
                            }
                        }
                    }
                },
                selected = activeSubTab == tab,
                onClick = { onSelectSubTab(tab) },
                icon = { Icon(adminTabIcon(tab), contentDescription = null) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedIconColor = MaterialTheme.colorScheme.primary,
                    selectedTextColor = MaterialTheme.colorScheme.primary,
                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    unselectedTextColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .padding(NavigationDrawerItemDefaults.ItemPadding)
                    .testTag("admin_drawer_${tab.name.lowercase()}")
            )
        }
    }
}

/** Slim top bar for phones — menu button + current section + pending orders. */
@Composable
private fun AdminTopBar(
    activeSubTab: AdminSubTab,
    pendingOrderCount: Int,
    onMenuClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            IconButton(
                onClick = onMenuClick,
                modifier = Modifier.testTag("admin_menu_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "এডমিন মেনু",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Text(
                text = "এডমিন • ${activeSubTab.labelBn}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (pendingOrderCount > 0) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary
                ) {
                    Text(
                        text = "$pendingOrderCount টি নতুন অর্ডার",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminProductsTab(
    categories: List<Category>,
    products: List<Product>,
    onSeedDefaultCatalog: () -> Unit,
    onAddProduct: () -> Unit = {},
    onEditProduct: (Product) -> Unit,
    onReorderProduct: (String, Long) -> Unit,
    onDeleteProduct: (String) -> Unit
) {
    var isGridView by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedProductDetail by remember { mutableStateOf<Product?>(null) }
    var productPendingDelete by remember { mutableStateOf<Product?>(null) }
    var selectedCategoryFilter by remember { mutableStateOf<String?>(null) }
    var stockFilter by remember { mutableStateOf("all") }

    val sortedAll = remember(products) {
        products.sortedWith(compareBy<Product> { it.sortOrder }.thenBy { it.name.lowercase() })
    }
    val filteredProducts = remember(sortedAll, searchQuery, selectedCategoryFilter, stockFilter) {
        val clean = searchQuery.trim().lowercase()
        sortedAll.filter { p ->
            val matchesQuery = clean.isEmpty() ||
                p.name.lowercase().contains(clean) ||
                p.nameEn.lowercase().contains(clean) ||
                p.categoryName.lowercase().contains(clean) ||
                p.subCategory.lowercase().contains(clean) ||
                p.subSubCategory.lowercase().contains(clean)
            val matchesCat = CategoryTreeHelper.productMatchesCategory(p, selectedCategoryFilter, categories)
            val matchesStock = when (stockFilter) {
                "in_stock" -> p.inStock
                "out_of_stock" -> !p.inStock
                else -> true
            }
            matchesQuery && matchesCat && matchesStock
        }
    }

    val moveProductInGlobalList: (Product, Int) -> Unit = { targetProd, delta ->
        val idx = sortedAll.indexOfFirst { it.id == targetProd.id }
        val newIdx = idx + delta
        if (idx in sortedAll.indices && newIdx in sortedAll.indices) {
            val reordered = sortedAll.toMutableList()
            val moved = reordered.removeAt(idx)
            reordered.add(newIdx, moved)
            reordered.forEachIndexed { pos, item ->
                val desiredOrder = (pos + 1).toLong()
                if (item.sortOrder != desiredOrder) {
                    onReorderProduct(item.id, desiredOrder)
                }
            }
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PremiumSectionHeader(
                        title = "পণ্যের তালিকা",
                        subtitle = "${filteredProducts.size} / ${products.size} টি পণ্য দেখানো হচ্ছে",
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

                PremiumSearchField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = "পণ্য, ক্যাটাগরি বা সাব-ক্যাটাগরি খুঁজুন...",
                    testTagValue = "admin_products_search"
                )

                // উপরে স্পষ্ট অ্যাড বাটন (#৩৭) — নতুন পণ্য যোগ করুন।
                Button(
                    onClick = onAddProduct,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("admin_add_product_button")
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("নতুন পণ্য")
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        PremiumCategoryChip(
                            selected = selectedCategoryFilter == null,
                            label = "সব ক্যাটাগরি",
                            onClick = { selectedCategoryFilter = null }
                        )
                    }
                    items(categories, key = { "filter_${it.id}" }) { cat ->
                        PremiumCategoryChip(
                            selected = selectedCategoryFilter == cat.id,
                            label = cat.name,
                            onClick = {
                                selectedCategoryFilter = if (selectedCategoryFilter == cat.id) null else cat.id
                            }
                        )
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("all" to "সব স্টক", "in_stock" to "স্টকে আছে", "out_of_stock" to "স্টক শেষ").forEach { (key, lbl) ->
                        PremiumCategoryChip(
                            selected = stockFilter == key,
                            label = lbl,
                            onClick = { stockFilter = key }
                        )
                    }
                }
            }
        }

        if (filteredProducts.isEmpty()) {
            item {
                PremiumEmptyState(
                    icon = Icons.Rounded.Search,
                    title = "মিলে যাওয়া কোনো পণ্য পাওয়া যায়নি",
                    description = "অন্য নাম লিখে খুঁজুন বা ফিল্টার পরিবর্তন করুন"
                )
            }
        } else if (isGridView) {
            items(filteredProducts.chunked(2), key = { row -> row.joinToString("_") { it.id } }) { rowItems ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    rowItems.forEach { prod ->
                        val globalIdx = sortedAll.indexOfFirst { it.id == prod.id }
                        AdminProductGridCard(
                            product = prod,
                            canMoveUp = globalIdx > 0,
                            canMoveDown = globalIdx in 0 until sortedAll.lastIndex,
                            onMoveUp = { moveProductInGlobalList(prod, -1) },
                            onMoveDown = { moveProductInGlobalList(prod, 1) },
                            onEdit = { onEditProduct(prod) },
                            onDelete = { productPendingDelete = prod },
                            onOpenDetail = { selectedProductDetail = prod },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(filteredProducts, key = { it.id }) { prod ->
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedProductDetail = prod }
                        .testTag("admin_product_row_${prod.id}")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        ProductThumbnail(
                            imageKey = prod.imageKey,
                            customImageBase64 = prod.customImageBase64,
                            contentDescription = prod.name,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = prod.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = prod.priceHeadline(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (prod.inStock) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = if (prod.inStock) "স্টক আছে" else "স্টক শেষ",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (prod.inStock) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        // সারিতেই চোখে পড়ে এমন এডিট + ডিলিট (#৩৭)।
                        IconButton(
                            onClick = { onEditProduct(prod) },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "এডিট",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        IconButton(
                            onClick = { productPendingDelete = prod },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Delete,
                                contentDescription = "ডিলিট",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "বিস্তারিত দেখুন",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(72.dp)) }
    }

    val detailProduct = selectedProductDetail
    if (detailProduct != null) {
        val detailIdx = sortedAll.indexOfFirst { it.id == detailProduct.id }
        AdminProductDetailDialog(
            product = detailProduct,
            categories = categories,
            canMoveUp = detailIdx > 0,
            canMoveDown = detailIdx in 0 until sortedAll.lastIndex,
            onMoveUp = { moveProductInGlobalList(detailProduct, -1) },
            onMoveDown = { moveProductInGlobalList(detailProduct, 1) },
            onEdit = {
                selectedProductDetail = null
                onEditProduct(detailProduct)
            },
            onDelete = {
                selectedProductDetail = null
                productPendingDelete = detailProduct
            },
            onDismiss = { selectedProductDetail = null }
        )
    }

    // পণ্য ডিলিটে সবসময় কনফার্মেশন (#৩৭)।
    val prodPendingDel = productPendingDelete
    if (prodPendingDel != null) {
        AlertDialog(
            onDismissRequest = { productPendingDelete = null },
            title = { Text("পণ্য ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "\"${prodPendingDel.name}\" পণ্যটি স্থায়ীভাবে মুছে ফেলা হবে।",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProduct(prodPendingDel.id)
                        productPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { productPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun AdminProductGridCard(
    product: Product,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onOpenDetail: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    // গ্রিড কার্ডেও সারিতেই এডিট + ডিলিট বাটন (#৩৭); ট্যাপ করলে
    // বিস্তারিত পেজ খুলবে।
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        modifier = modifier.clickable { onOpenDetail() }
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            ProductThumbnail(
                imageKey = product.imageKey,
                customImageBase64 = product.customImageBase64,
                contentDescription = product.name,
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = product.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = product.priceHeadline(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (product.inStock) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.errorContainer
            ) {
                Text(
                    text = if (product.inStock) "স্টক" else "শেষ",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = if (product.inStock) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
            IconButton(
                onClick = onEdit,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "এডিট",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Delete,
                    contentDescription = "ডিলিট",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun AdminProductDetailDialog(
    product: Product,
    categories: List<Category>,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val catBreadcrumb = CategoryTreeHelper.breadcrumbNames(
        categories = categories,
        categoryId = product.categoryId,
        subCategoryId = product.subCategoryId,
        subSubCategoryId = product.subSubCategoryId,
        fallbackCategoryName = product.categoryName,
        fallbackSubCategory = product.subCategory,
        fallbackSubSubCategory = product.subSubCategory
    ).joinToString(" › ")
    val offerBadge = product.offerBadgeText()
    // বিস্তারিত পেজ (#৩১) — পপ-আপ নয়, আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = product.name,
        onBack = onDismiss,
        saveLabel = "এডিট করুন",
        cancelLabel = "বন্ধ করুন",
        onSave = onEdit
    ) {
                ProductThumbnail(
                    imageKey = product.imageKey,
                    customImageBase64 = product.customImageBase64,
                    contentDescription = product.name,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                if (product.nameEn.isNotBlank()) {
                    Text(
                        text = "English: ${product.nameEn}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = "${product.priceHeadline()} • ${product.minQuantityBadge()}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "ক্যাটাগরি: $catBreadcrumb",
                    style = MaterialTheme.typography.bodyMedium
                )
                if (offerBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = offerBadge,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = "স্টক: ${if (product.inStock) "স্টক আছে" else "স্টক শেষ"} • হোম স্ক্রিনে: ${if (product.showOnHome) "দেখাবে" else "দেখাবে না"} • ক্রম #${product.sortOrder}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (product.galleryImagesBase64.isNotEmpty()) {
                    Text(
                        text = "আরও ${product.galleryImagesBase64.size}টি ছবি যুক্ত আছে",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (product.headline.isNotBlank()) {
                    Text(text = product.headline, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                if (product.description.isNotBlank()) {
                    Text(text = product.description, style = MaterialTheme.typography.bodyMedium)
                }
                if (product.headlineEn.isNotBlank()) {
                    Text(text = product.headlineEn, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                }
                if (product.descriptionEn.isNotBlank()) {
                    Text(text = product.descriptionEn, style = MaterialTheme.typography.bodyMedium)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = onMoveUp,
                        enabled = canMoveUp,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("উপরে", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onMoveDown,
                        enabled = canMoveDown,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নিচে", maxLines = 1)
                    }
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ডিলিট", maxLines = 1)
                    }
                }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminCategoriesTab(
    categories: List<Category>,
    isBusy: Boolean,
    onAddCategory: (String, String, Long, String, Long, String) -> Unit,
    onUpdateCategory: (String, String, String, String?, Long?, String?) -> Unit,
    onReorderCategory: (String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    val context = LocalContext.current
    val iconScope = rememberCoroutineScope()
    var newName by remember { mutableStateOf("") }
    var newParentId by remember { mutableStateOf("") }
    var newLevel by remember { mutableStateOf(0L) }
    var editingCategory by remember { mutableStateOf<Category?>(null) }
    var deletingCategory by remember { mutableStateOf<Category?>(null) }
    var catQuery by remember { mutableStateOf("") }
    var newIconBase64 by remember { mutableStateOf("") }
    var editIconBase64 by remember { mutableStateOf("") }

    val newIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            iconScope.launch {
                MediaHelper.compressGalleryImageToBase64(context, uri, 140_000)?.let { newIconBase64 = it }
            }
        }
    }
    val editIconPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            iconScope.launch {
                MediaHelper.compressGalleryImageToBase64(context, uri, 140_000)?.let { editIconBase64 = it }
            }
        }
    }

    val flattenedTree = remember(categories) {
        CategoryTreeHelper.flattenWithDepth(categories)
    }
    val rootCats = remember(categories) { CategoryTreeHelper.roots(categories) }
    val level1Cats = remember(categories) {
        categories.filter { it.level == 1L && it.parentId.isNotBlank() }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name })
    }
    val filteredTree = remember(flattenedTree, catQuery) {
        val clean = catQuery.trim().lowercase()
        if (clean.isEmpty()) flattenedTree
        else flattenedTree.filter { (cat, _) -> cat.name.lowercase().contains(clean) }
    }

    val moveCategory: (Category, Int) -> Unit = { target, delta ->
        val siblings = categories.filter { it.parentId == target.parentId }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
        val idx = siblings.indexOfFirst { it.id == target.id }
        val newIdx = idx + delta
        if (idx in siblings.indices && newIdx in siblings.indices) {
            val reordered = siblings.toMutableList()
            val moved = reordered.removeAt(idx)
            reordered.add(newIdx, moved)
            reordered.forEachIndexed { pos, item ->
                val desiredOrder = (pos + 1).toLong()
                if (item.sortOrder != desiredOrder) {
                    onReorderCategory(item.id, desiredOrder)
                }
            }
        }
    }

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
                        text = "৩-স্তরের ক্যাটাগরি ম্যানেজার",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "মূল ক্যাটাগরি → সাব-ক্যাটাগরি → সাব-সাব ক্যাটাগরি তৈরি ও সাজান",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        FilterChip(
                            selected = newLevel == 0L,
                            onClick = {
                                newLevel = 0L
                                newParentId = ""
                            },
                            label = { Text("১. মূল ক্যাটাগরি") }
                        )
                        FilterChip(
                            selected = newLevel == 1L,
                            onClick = {
                                newLevel = 1L
                                newParentId = rootCats.firstOrNull()?.id ?: ""
                            },
                            enabled = rootCats.isNotEmpty(),
                            label = { Text("২. সাব-ক্যাটাগরি") }
                        )
                        FilterChip(
                            selected = newLevel == 2L,
                            onClick = {
                                newLevel = 2L
                                newParentId = level1Cats.firstOrNull()?.id ?: ""
                            },
                            enabled = level1Cats.isNotEmpty(),
                            label = { Text("৩. সাব-সাব ক্যাটাগরি") }
                        )
                    }

                    if (newLevel == 1L && rootCats.isNotEmpty()) {
                        Text(
                            text = "মূল ক্যাটাগরি বেছে নিন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            rootCats.forEach { parent ->
                                FilterChip(
                                    selected = newParentId == parent.id,
                                    onClick = { newParentId = parent.id },
                                    label = { Text(parent.name) }
                                )
                            }
                        }
                    } else if (newLevel == 2L && level1Cats.isNotEmpty()) {
                        Text(
                            text = "সাব-ক্যাটাগরি বেছে নিন:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            level1Cats.forEach { parent ->
                                val parentRootName = categories.firstOrNull { it.id == parent.parentId }?.name.orEmpty()
                                FilterChip(
                                    selected = newParentId == parent.id,
                                    onClick = { newParentId = parent.id },
                                    label = {
                                        Text(
                                            if (parentRootName.isNotBlank()) "$parentRootName › ${parent.name}" else parent.name
                                        )
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = newName,
                        onValueChange = { newName = it },
                        label = {
                            Text(
                                when (newLevel) {
                                    1L -> "সাব-ক্যাটাগরির নাম"
                                    2L -> "সাব-সাব ক্যাটাগরির নাম"
                                    else -> "মূল ক্যাটাগরির নাম"
                                }
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_new_category_input")
                    )
                    // Per-category icon: uploaded image if any, otherwise the default art
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val newIconBitmap = remember(newIconBase64) {
                            MediaHelper.decodeBase64ToBitmap(newIconBase64)
                        }
                        if (newIconBitmap != null) {
                            Image(
                                bitmap = newIconBitmap.asImageBitmap(),
                                contentDescription = "ক্যাটাগরির আইকন",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Icon(
                                imageVector = categoryIconFor("eco"),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = { newIconPicker.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("আইকন বাছুন", maxLines = 1)
                        }
                        if (newIconBase64.isNotBlank()) {
                            TextButton(onClick = { newIconBase64 = "" }) { Text("আইকন সরান") }
                        }
                    }
                    Button(
                        onClick = {
                            if (newName.trim().isNotEmpty()) {
                                val resolvedParent = if (newLevel == 0L) "" else newParentId
                                val siblingCount = categories.count { it.parentId == resolvedParent }
                                onAddCategory(
                                    newName.trim(),
                                    "eco",
                                    (siblingCount + 1).toLong(),
                                    resolvedParent,
                                    newLevel,
                                    newIconBase64
                                )
                                newName = ""
                                newIconBase64 = ""
                            }
                        },
                        enabled = !isBusy && newName.trim().isNotEmpty() && (newLevel == 0L || newParentId.isNotBlank()),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_add_category_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            when (newLevel) {
                                1L -> "সাব-ক্যাটাগরি যোগ করুন"
                                2L -> "সাব-সাব ক্যাটাগরি যোগ করুন"
                                else -> "মূল ক্যাটাগরি যোগ করুন"
                            }
                        )
                    }
                }
            }
        }

        item {
            OutlinedTextField(
                value = catQuery,
                onValueChange = { catQuery = it },
                placeholder = { Text("ক্যাটাগরি / সাব-ক্যাটাগরি খুঁজুন...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (catQuery.isNotEmpty()) {
                        IconButton(onClick = { catQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_categories_search")
            )
        }

        items(filteredTree, key = { it.first.id }) { (cat, depth) ->
            val levelLabel = when (depth) {
                0 -> "মূল"
                1 -> "সাব"
                else -> "সাব-সাব"
            }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = (depth * 14).dp)
                    .clickable {
                        editIconBase64 = cat.iconImageBase64
                        editingCategory = cat
                    }
                    .testTag("admin_category_row_${cat.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    val rowIconBitmap = remember(cat.iconImageBase64) {
                        MediaHelper.decodeBase64ToBitmap(cat.iconImageBase64)
                    }
                    if (rowIconBitmap != null) {
                        Image(
                            bitmap = rowIconBitmap.asImageBitmap(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                    } else {
                        Icon(
                            imageVector = categoryIconFor(cat.iconKey),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = if (depth > 0) "↳ ${cat.name}" else cat.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = when (depth) {
                            0 -> MaterialTheme.colorScheme.primaryContainer
                            1 -> MaterialTheme.colorScheme.secondaryContainer
                            else -> MaterialTheme.colorScheme.tertiaryContainer
                        }
                    ) {
                        Text(
                            text = levelLabel,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    // সারিতেই চোখে পড়ে এমন এডিট + ডিলিট (#৩৭)।
                    IconButton(
                        onClick = {
                            editIconBase64 = cat.iconImageBase64
                            editingCategory = cat
                        },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "এডিট",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = { deletingCategory = cat },
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "ডিলিট",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "এডিট করুন",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }

    val catToEdit = editingCategory
    if (catToEdit != null) {
        var editCatName by remember(catToEdit.id) { mutableStateOf(catToEdit.name) }
        var editCatIcon by remember(catToEdit.id) { mutableStateOf(catToEdit.iconKey) }
        var editParentId by remember(catToEdit.id) { mutableStateOf(catToEdit.parentId) }
        var editLevel by remember(catToEdit.id) { mutableStateOf(catToEdit.level) }

        val possibleLevel1 = level1Cats.filter { it.id != catToEdit.id }
        val possibleRoots = rootCats.filter { it.id != catToEdit.id }
        val editSiblings = categories.filter { it.parentId == catToEdit.parentId }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
        val editSiblingIdx = editSiblings.indexOfFirst { it.id == catToEdit.id }

        // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        FullScreenEditPage(
            title = "ক্যাটাগরি এডিট করুন",
            onBack = { editingCategory = null },
            saveLabel = "আপডেট করুন",
            saveEnabled = !isBusy && editCatName.trim().isNotEmpty(),
            isBusy = isBusy,
            onSave = {
                if (editCatName.trim().isNotEmpty()) {
                    onUpdateCategory(
                        catToEdit.id,
                        editCatName.trim(),
                        editCatIcon,
                        if (editLevel == 0L) "" else editParentId,
                        editLevel,
                        editIconBase64
                    )
                    editingCategory = null
                }
            }
        ) {
                    OutlinedTextField(
                        value = editCatName,
                        onValueChange = { editCatName = it },
                        label = { Text("ক্যাটাগরির নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("স্তর (Level):", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = editLevel == 0L,
                            onClick = {
                                editLevel = 0L
                                editParentId = ""
                            },
                            label = { Text("মূল") }
                        )
                        if (possibleRoots.isNotEmpty()) {
                            FilterChip(
                                selected = editLevel == 1L,
                                onClick = {
                                    editLevel = 1L
                                    if (editParentId.isBlank()) editParentId = possibleRoots.first().id
                                },
                                label = { Text("সাব") }
                            )
                        }
                        if (possibleLevel1.isNotEmpty()) {
                            FilterChip(
                                selected = editLevel == 2L,
                                onClick = {
                                    editLevel = 2L
                                    if (editParentId.isBlank()) editParentId = possibleLevel1.first().id
                                },
                                label = { Text("সাব-সাব") }
                            )
                        }
                    }
                    if (editLevel == 1L && possibleRoots.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            possibleRoots.forEach { p ->
                                FilterChip(
                                    selected = editParentId == p.id,
                                    onClick = { editParentId = p.id },
                                    label = { Text(p.name) }
                                )
                            }
                        }
                    } else if (editLevel == 2L && possibleLevel1.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            possibleLevel1.forEach { p ->
                                FilterChip(
                                    selected = editParentId == p.id,
                                    onClick = { editParentId = p.id },
                                    label = { Text(p.name) }
                                )
                            }
                        }
                    }
                    // Per-category icon: uploaded image if any, otherwise the icon art
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val editIconBitmap = remember(editIconBase64) {
                            MediaHelper.decodeBase64ToBitmap(editIconBase64)
                        }
                        if (editIconBitmap != null) {
                            Image(
                                bitmap = editIconBitmap.asImageBitmap(),
                                contentDescription = "ক্যাটাগরির আইকন",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Icon(
                                imageVector = categoryIconFor(editCatIcon),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        OutlinedButton(
                            onClick = { editIconPicker.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("আইকন বাছুন", maxLines = 1)
                        }
                        if (editIconBase64.isNotBlank()) {
                            TextButton(onClick = { editIconBase64 = "" }) { Text("আইকন সরান") }
                        }
                    }
                    // Row actions moved here from the single-line list row
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { moveCategory(catToEdit, -1) },
                            enabled = editSiblingIdx > 0,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("উপরে", maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = { moveCategory(catToEdit, 1) },
                            enabled = editSiblingIdx in 0 until editSiblings.lastIndex,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("নিচে", maxLines = 1)
                        }
                    }
                    if (catToEdit.level < 2L) {
                        TextButton(
                            onClick = {
                                newLevel = (catToEdit.level + 1L)
                                newParentId = catToEdit.id
                                editingCategory = null
                            }
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (catToEdit.level == 0L) "+ সাব-ক্যাটাগরি যোগ করুন" else "+ সাব-সাব ক্যাটাগরি যোগ করুন")
                        }
                    }
                    TextButton(
                        onClick = {
                            deletingCategory = catToEdit
                            editingCategory = null
                        }
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ক্যাটাগরি ডিলিট করুন", color = MaterialTheme.colorScheme.error)
                    }
        }
    }

    val catPendingDel = deletingCategory
    if (catPendingDel != null) {
        val childCount = CategoryTreeHelper.childrenOf(categories, catPendingDel.id).size
        AlertDialog(
            onDismissRequest = { deletingCategory = null },
            title = { Text("ক্যাটাগরি ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    if (childCount > 0) {
                        "\"${catPendingDel.name}\" ও এর অধীনে থাকা $childCount টি সাব-ক্যাটাগরি প্রভাবিত হবে। ডিলিট করবেন?"
                    } else {
                        "\"${catPendingDel.name}\" ক্যাটাগরিটি স্থায়ীভাবে মুছে ফেলা হবে।"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(catPendingDel.id)
                        deletingCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingCategory = null }) { Text("বাতিল") }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrdersTab(
    orders: List<Order>,
    isBusy: Boolean,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onCreateManualOrder: (
        customerName: String,
        customerPhone: String,
        deliveryArea: String,
        addressNote: String,
        itemsSummary: String,
        totalAmount: Double,
        deliveryFeeAmount: Double,
        deliveryChargeText: String,
        paymentMethod: String,
        status: OrderStatus,
        onDone: () -> Unit
    ) -> Unit,
    onUpdateOrder: (
        orderId: String,
        customerName: String,
        customerPhone: String,
        deliveryArea: String,
        addressNote: String,
        itemsSummary: String,
        totalAmount: Double,
        deliveryFeeAmount: Double,
        deliveryChargeText: String,
        paymentMethod: String,
        status: OrderStatus,
        onDone: () -> Unit
    ) -> Unit,
    onDeleteOrder: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var filterKey by remember { mutableStateOf("all") }
    var showCreateOrderDialog by remember { mutableStateOf(false) }
    var selectedOrderDetail by remember { mutableStateOf<Order?>(null) }
    var editingOrder by remember { mutableStateOf<Order?>(null) }
    var orderPendingDelete by remember { mutableStateOf<Order?>(null) }

    val filteredOrders = remember(orders, query, filterKey) {
        val clean = query.trim().lowercase()
        orders.filter { ord ->
            val matchesQuery = clean.isEmpty() ||
                ord.customerName.lowercase().contains(clean) ||
                ord.customerPhone.lowercase().contains(clean) ||
                ord.deliveryArea.lowercase().contains(clean) ||
                ord.addressNote.lowercase().contains(clean) ||
                ord.itemsSummary.lowercase().contains(clean) ||
                ord.paymentTransactionId.lowercase().contains(clean) ||
                ord.paymentMethod.lowercase().contains(clean)

            val matchesFilter = when (filterKey) {
                "unseen" -> !ord.seenByAdmin
                "prepayment" -> ord.paymentType == "PREPAYMENT"
                "pending" -> ord.status == OrderStatus.PENDING.name
                "confirmed" -> ord.status == OrderStatus.CONFIRMED.name
                "delivering" -> ord.status == OrderStatus.DELIVERING.name
                "delivered" -> ord.status == OrderStatus.DELIVERED.name
                "cancelled" -> ord.status == OrderStatus.CANCELLED.name
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    PremiumSectionHeader(
                        title = "অর্ডারসমূহ",
                        subtitle = "${filteredOrders.size} / ${orders.size} টি অর্ডার দেখানো হচ্ছে",
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { showCreateOrderDialog = true },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("admin_add_order_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নতুন অর্ডার")
                    }
                }

                PremiumSearchField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = "নাম, মোবাইল, পণ্য, TrxID বা এলাকা খুঁজুন...",
                    testTagValue = "admin_orders_search"
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(
                        "all" to "সব",
                        "unseen" to "নতুন",
                        "pending" to "পেন্ডিং",
                        "confirmed" to "কনফার্মড",
                        "delivering" to "ডেলিভারি চলছে",
                        "delivered" to "সম্পন্ন",
                        "cancelled" to "বাতিল",
                        "prepayment" to "প্রিপেমেন্ট"
                    )
                    items(chips, key = { it.first }) { (key, label) ->
                        PremiumCategoryChip(
                            selected = filterKey == key,
                            label = label,
                            onClick = { filterKey = key }
                        )
                    }
                }
            }
        }

        if (filteredOrders.isEmpty()) {
            item {
                PremiumEmptyState(
                    icon = Icons.Rounded.ReceiptLong,
                    title = if (orders.isEmpty()) "এখনো কোনো অর্ডার আসেনি" else "খোঁজা অনুযায়ী কোনো অর্ডার পাওয়া যায়নি",
                    description = "নতুন অর্ডার এলে এখানে সাথে সাথে দেখাবে।"
                )
            }
        } else {
            items(filteredOrders, key = { it.id }) { order ->
                val currentStatus = OrderStatus.fromRaw(order.status)
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedOrderDetail = order }
                        .testTag("admin_order_row_${order.id}")
                ) {
                    // কাস্টমারের পুরো নাম দেখাবে (#৩৬) — কেটে "..." দেখাবে না।
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = order.customerName.ifBlank { "কাস্টমার" },
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                modifier = Modifier.weight(1f)
                            )
                            if (!order.seenByAdmin) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = MaterialTheme.colorScheme.tertiaryContainer
                                ) {
                                    Text(
                                        text = "নতুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = formatTaka(order.totalAmount),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = currentStatus.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            Spacer(modifier = Modifier.weight(1f))
                            // সারিতেই চোখে পড়ে এমন এডিট + ডিলিট (#৩৭)।
                            IconButton(
                                onClick = { editingOrder = order },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = "এডিট",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            IconButton(
                                onClick = { orderPendingDelete = order },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Delete,
                                    contentDescription = "ডিলিট",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                contentDescription = "বিস্তারিত দেখুন",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    val detailOrder = selectedOrderDetail
    if (detailOrder != null) {
        AdminOrderDetailDialog(
            order = detailOrder,
            isBusy = isBusy,
            onUpdateOrderStatus = onUpdateOrderStatus,
            onMarkOrderSeen = onMarkOrderSeen,
            onEdit = {
                selectedOrderDetail = null
                editingOrder = detailOrder
            },
            onDelete = {
                selectedOrderDetail = null
                orderPendingDelete = detailOrder
            },
            onDismiss = { selectedOrderDetail = null }
        )
    }

    if (showCreateOrderDialog) {
        OrderEditorDialog(
            existingOrder = null,
            isBusy = isBusy,
            onDismiss = { showCreateOrderDialog = false },
            onSave = { cName, cPhone, dArea, addr, summary, total, fee, chargeTxt, payMethod, status ->
                onCreateManualOrder(
                    cName,
                    cPhone,
                    dArea,
                    addr,
                    summary,
                    total,
                    fee,
                    chargeTxt,
                    payMethod,
                    status
                ) {
                    showCreateOrderDialog = false
                }
            }
        )
    }

    val editOrd = editingOrder
    if (editOrd != null) {
        OrderEditorDialog(
            existingOrder = editOrd,
            isBusy = isBusy,
            onDismiss = { editingOrder = null },
            onSave = { cName, cPhone, dArea, addr, summary, total, fee, chargeTxt, payMethod, status ->
                onUpdateOrder(
                    editOrd.id,
                    cName,
                    cPhone,
                    dArea,
                    addr,
                    summary,
                    total,
                    fee,
                    chargeTxt,
                    payMethod,
                    status
                ) {
                    editingOrder = null
                }
            }
        )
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminOrderDetailDialog(
    order: Order,
    isBusy: Boolean,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val currentStatus = OrderStatus.fromRaw(order.status)
    val timeText = remember(order.createdAt) {
        order.createdAt?.toDate()?.let { date ->
            SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.ENGLISH).format(date)
        } ?: ""
    }
    // বিস্তারিত পেজ (#৩১) — পপ-আপ নয়, আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = order.customerName.ifBlank { "কাস্টমার" },
        onBack = onDismiss,
        saveLabel = "এডিট করুন",
        cancelLabel = "বন্ধ করুন",
        onSave = onEdit
    ) {
                Text(
                    text = "📞 ${order.customerPhone} • 📍 ${order.deliveryArea.ifBlank { "হোম ডেলিভারি" }}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (timeText.isNotBlank()) {
                    Text(
                        text = "সময়: $timeText",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (order.addressNote.isNotBlank()) {
                    Text(text = "ঠিকানা: ${order.addressNote}", style = MaterialTheme.typography.bodyMedium)
                }
                if (order.latitude != null && order.longitude != null) {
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
                Text(text = order.itemsSummary, style = MaterialTheme.typography.bodyMedium)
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
                        Text(
                            text = "মোট: ${formatTaka(order.totalAmount)} • ${order.deliveryChargeText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onMarkOrderSeen(order.id, !order.seenByAdmin) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (order.seenByAdmin) Icons.Rounded.DoneAll else Icons.Rounded.MarkEmailUnread,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (order.seenByAdmin) "Unseen" else "Seen", maxLines = 1)
                    }
                    Button(
                        onClick = onDelete,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ডিলিট", maxLines = 1)
                    }
                }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun OrderEditorDialog(
    existingOrder: Order?,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        customerName: String,
        customerPhone: String,
        deliveryArea: String,
        addressNote: String,
        itemsSummary: String,
        totalAmount: Double,
        deliveryFeeAmount: Double,
        deliveryChargeText: String,
        paymentMethod: String,
        status: OrderStatus
    ) -> Unit
) {
    var customerName by remember(existingOrder?.id) { mutableStateOf(existingOrder?.customerName ?: "") }
    var customerPhone by remember(existingOrder?.id) { mutableStateOf(existingOrder?.customerPhone ?: "") }
    var deliveryArea by remember(existingOrder?.id) { mutableStateOf(existingOrder?.deliveryArea ?: "হোম ডেলিভারি") }
    var addressNote by remember(existingOrder?.id) { mutableStateOf(existingOrder?.addressNote ?: "") }
    var itemsSummary by remember(existingOrder?.id) { mutableStateOf(existingOrder?.itemsSummary ?: "") }
    var totalAmountText by remember(existingOrder?.id) {
        mutableStateOf(
            if (existingOrder != null && existingOrder.totalAmount > 0.0) {
                if (existingOrder.totalAmount % 1.0 == 0.0) existingOrder.totalAmount.toInt().toString()
                else existingOrder.totalAmount.toString()
            } else ""
        )
    }
    var deliveryFeeText by remember(existingOrder?.id) {
        mutableStateOf(
            if (existingOrder != null && existingOrder.deliveryFeeAmount > 0.0) {
                existingOrder.deliveryFeeAmount.roundToInt().toString()
            } else "0"
        )
    }
    var paymentMethod by remember(existingOrder?.id) {
        mutableStateOf(existingOrder?.paymentMethod ?: PrepaymentWallet.COD_PAYMENT_METHOD)
    }
    var selectedStatus by remember(existingOrder?.id) {
        mutableStateOf(existingOrder?.let { OrderStatus.fromRaw(it.status) } ?: OrderStatus.CONFIRMED)
    }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = if (existingOrder == null) "নতুন ম্যানুয়াল অর্ডার" else "অর্ডার এডিট করুন",
        onBack = onDismiss,
        saveLabel = if (existingOrder == null) "অর্ডার যোগ করুন" else "আপডেট করুন",
        saveEnabled = !isBusy && customerName.trim().isNotEmpty() && (totalAmountText.toDoubleOrNull() ?: 0.0) > 0.0,
        isBusy = isBusy,
        onSave = {
            val totalVal = totalAmountText.toDoubleOrNull() ?: 0.0
            val feeVal = deliveryFeeText.toDoubleOrNull() ?: 0.0
            val chargeTxt = if (feeVal <= 0.0) "ফ্রি ডেলিভারি" else "৳${feeVal.roundToInt()} ডেলিভারি চার্জ"
            onSave(
                customerName.trim(),
                customerPhone.trim(),
                deliveryArea.trim(),
                addressNote.trim(),
                itemsSummary.trim(),
                totalVal,
                feeVal,
                chargeTxt,
                paymentMethod.trim().ifBlank { PrepaymentWallet.COD_PAYMENT_METHOD },
                selectedStatus
            )
        }
    ) {
                OutlinedTextField(
                    value = customerName,
                    onValueChange = { customerName = it },
                    label = { Text("গ্রাহকের নাম *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = customerPhone,
                    onValueChange = { customerPhone = it },
                    label = { Text("মোবাইল নাম্বার *") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = deliveryArea,
                    onValueChange = { deliveryArea = it },
                    label = { Text("এলাকা") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = addressNote,
                    onValueChange = { addressNote = it },
                    label = { Text("ঠিকানা / নোট") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = itemsSummary,
                    onValueChange = { itemsSummary = it },
                    label = { Text("পণ্যের বিবরণ (যেমন: আলু ২ কেজি, টমেটো ১ কেজি)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = totalAmountText,
                        onValueChange = { totalAmountText = it },
                        label = { Text("মোট টাকা (৳) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = deliveryFeeText,
                        onValueChange = { deliveryFeeText = it },
                        label = { Text("ডেলিভারি ফি (৳)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = paymentMethod,
                    onValueChange = { paymentMethod = it },
                    label = { Text("পেমেন্ট মেথড") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("অর্ডার স্ট্যাটাস:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    OrderStatus.entries.forEach { st ->
                        FilterChip(
                            selected = selectedStatus == st,
                            onClick = { selectedStatus = st },
                            label = { Text(st.labelBn) }
                        )
                    }
                }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProductEditorDialog(
    existingProduct: Product?,
    categories: List<Category>,
    defaultSortOrder: Long,
    isBusy: Boolean,
    onAddCategory: (name: String, iconKey: String, sortOrder: Long, parentId: String, level: Long, iconImageBase64: String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        nameEn: String,
        catId: String,
        catName: String,
        subCatId: String,
        subCategory: String,
        subSubCatId: String,
        subSubCategory: String,
        sortOrder: Long,
        price: Double,
        unitType: String,
        unitLabel: String,
        displayPriceQuantity: Long,
        displayPriceUnit: String,
        displayPriceLabel: String,
        minQty: Long,
        stepQty: Long,
        minUnit: String,
        imageKey: String,
        customBase64: String?,
        galleryImagesBase64: List<String>,
        desc: String,
        descEn: String,
        headline: String,
        headlineEn: String,
        showOnHome: Boolean,
        inStock: Boolean,
        offerMinQuantity: Long,
        offerDiscountAmount: Double,
        offerLabel: String
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val rootCategories = remember(categories) {
        CategoryTreeHelper.roots(categories).ifEmpty { categories }
    }

    var name by remember { mutableStateOf(existingProduct?.name ?: "") }
    var nameEn by remember { mutableStateOf(existingProduct?.nameEn ?: "") }
    var nameEnManuallyEdited by remember { mutableStateOf(existingProduct?.nameEn?.isNotBlank() == true) }
    var selectedCategory by remember {
        mutableStateOf(
            rootCategories.firstOrNull { it.id == existingProduct?.categoryId }
                ?: categories.firstOrNull { it.id == existingProduct?.categoryId }
                ?: rootCategories.firstOrNull()
        )
    }
    LaunchedEffect(categories) {
        if (selectedCategory == null || categories.none { it.id == selectedCategory?.id }) {
            selectedCategory = rootCategories.firstOrNull()
        }
    }

    val subCatOptions = remember(categories, selectedCategory?.id) {
        val cid = selectedCategory?.id.orEmpty()
        if (cid.isBlank()) emptyList() else CategoryTreeHelper.childrenOf(categories, cid)
    }
    var selectedSubCat by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == existingProduct?.subCategoryId }
                ?: subCatOptions.firstOrNull { it.name.equals(existingProduct?.subCategory, ignoreCase = true) }
        )
    }
    var subCategory by remember { mutableStateOf(existingProduct?.subCategory ?: "") }

    val subSubCatOptions = remember(categories, selectedSubCat?.id) {
        val sid = selectedSubCat?.id.orEmpty()
        if (sid.isBlank()) emptyList() else CategoryTreeHelper.childrenOf(categories, sid)
    }
    var selectedSubSubCat by remember {
        mutableStateOf(
            categories.firstOrNull { it.id == existingProduct?.subSubCategoryId }
                ?: subSubCatOptions.firstOrNull { it.name.equals(existingProduct?.subSubCategory, ignoreCase = true) }
        )
    }
    var subSubCategory by remember { mutableStateOf(existingProduct?.subSubCategory ?: "") }

    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    var showQuickAddCategoryDialog by remember { mutableStateOf(false) }
    var quickAddLevel by remember { mutableStateOf(0L) }
    var quickAddParentId by remember { mutableStateOf("") }
    var categoryPendingDelete by remember { mutableStateOf<Category?>(null) }

    var sortOrderText by remember {
        mutableStateOf((existingProduct?.sortOrder?.takeIf { it > 0L } ?: defaultSortOrder).toString())
    }
    var unitType by remember { mutableStateOf(existingProduct?.unitType ?: "kg") }
    var minQtyText by remember {
        mutableStateOf(existingProduct?.minQuantity?.toString() ?: "250")
    }
    var stepQtyText by remember {
        mutableStateOf(existingProduct?.stepQuantity?.toString() ?: "250")
    }
    var minQtyUnit by remember { mutableStateOf(existingProduct?.minQuantityUnit ?: "gram") }

    val initialRate = existingProduct?.pricePerBaseUnit ?: 0.0
    var priceText by remember {
        mutableStateOf(
            if (initialRate > 0.0) {
                if (initialRate % 1.0 == 0.0) initialRate.toInt().toString() else initialRate.toString()
            } else ""
        )
    }
    var packPriceText by remember {
        mutableStateOf(
            if (initialRate > 0.0) {
                val computed = computePackPriceFromUnitRate(
                    baseRate = initialRate,
                    sellingUnitType = existingProduct?.unitType ?: "kg",
                    minQty = existingProduct?.minQuantity ?: 250L,
                    minQtyUnit = existingProduct?.minQuantityUnit ?: "gram"
                )
                if (computed % 1.0 == 0.0) computed.roundToInt().toString() else computed.toString()
            } else ""
        )
    }

    var displayPriceQtyText by remember {
        mutableStateOf(
            existingProduct?.displayPriceQuantity?.takeIf { it > 0L }?.toString() ?: ""
        )
    }
    var displayPriceUnit by remember {
        mutableStateOf(existingProduct?.displayPriceUnit ?: "")
    }
    var displayPriceLabel by remember {
        mutableStateOf(existingProduct?.displayPriceLabel ?: "")
    }

    val syncPackFromRate: (String, String, Long, String) -> Unit = { rateRaw, uType, mQty, mUnit ->
        val rateVal = rateRaw.toDoubleOrNull()
        packPriceText = if (rateVal != null && rateVal > 0.0) {
            val packVal = computePackPriceFromUnitRate(rateVal, uType, mQty, mUnit)
            if (packVal % 1.0 == 0.0) packVal.roundToInt().toString() else packVal.toString()
        } else ""
    }

    var imageKey by remember { mutableStateOf(existingProduct?.imageKey ?: "veg_roots") }
    var customBase64 by remember { mutableStateOf(existingProduct?.customImageBase64) }
    var galleryImagesBase64 by remember {
        mutableStateOf(existingProduct?.galleryImagesBase64 ?: emptyList())
    }
    var descriptionField by remember {
        mutableStateOf(TextFieldValue(existingProduct?.description ?: ""))
    }
    var descriptionEnField by remember {
        mutableStateOf(TextFieldValue(existingProduct?.descriptionEn ?: ""))
    }
    var headlineField by remember {
        mutableStateOf(TextFieldValue(existingProduct?.headline ?: ""))
    }
    var headlineEnField by remember {
        mutableStateOf(TextFieldValue(existingProduct?.headlineEn ?: ""))
    }

    // Wraps the current selection (or inserts an empty tag pair at the cursor)
    // with <b>...</b> / <small>...</small> for the description rich text.
    fun wrapDescriptionWith(tag: String) {
        val current = descriptionField
        val text = current.text
        val selection = current.selection
        val openTag = "<$tag>"
        val closeTag = "</$tag>"
        if (selection.collapsed) {
            val cursor = selection.start.coerceIn(0, text.length)
            val newText = text.substring(0, cursor) + openTag + closeTag + text.substring(cursor)
            descriptionField = current.copy(
                text = newText,
                selection = TextRange(cursor + openTag.length)
            )
        } else {
            val start = selection.min.coerceIn(0, text.length)
            val end = selection.max.coerceIn(0, text.length)
            val wrapped = openTag + text.substring(start, end) + closeTag
            val newText = text.substring(0, start) + wrapped + text.substring(end)
            descriptionField = current.copy(
                text = newText,
                selection = TextRange(start + wrapped.length)
            )
        }
    }

    // Same wrap helper for the English description field.
    fun wrapDescriptionEnWith(tag: String) {
        val current = descriptionEnField
        val text = current.text
        val selection = current.selection
        val openTag = "<$tag>"
        val closeTag = "</$tag>"
        if (selection.collapsed) {
            val cursor = selection.start.coerceIn(0, text.length)
            val newText = text.substring(0, cursor) + openTag + closeTag + text.substring(cursor)
            descriptionEnField = current.copy(
                text = newText,
                selection = TextRange(cursor + openTag.length)
            )
        } else {
            val start = selection.min.coerceIn(0, text.length)
            val end = selection.max.coerceIn(0, text.length)
            val wrapped = openTag + text.substring(start, end) + closeTag
            val newText = text.substring(0, start) + wrapped + text.substring(end)
            descriptionEnField = current.copy(
                text = newText,
                selection = TextRange(start + wrapped.length)
            )
        }
    }

    // Same wrap helper for the Bengali headline field.
    fun wrapHeadlineWith(tag: String) {
        val current = headlineField
        val text = current.text
        val selection = current.selection
        val openTag = "<$tag>"
        val closeTag = "</$tag>"
        if (selection.collapsed) {
            val cursor = selection.start.coerceIn(0, text.length)
            val newText = text.substring(0, cursor) + openTag + closeTag + text.substring(cursor)
            headlineField = current.copy(
                text = newText,
                selection = TextRange(cursor + openTag.length)
            )
        } else {
            val start = selection.min.coerceIn(0, text.length)
            val end = selection.max.coerceIn(0, text.length)
            val wrapped = openTag + text.substring(start, end) + closeTag
            val newText = text.substring(0, start) + wrapped + text.substring(end)
            headlineField = current.copy(
                text = newText,
                selection = TextRange(start + wrapped.length)
            )
        }
    }

    // Same wrap helper for the English headline field.
    fun wrapHeadlineEnWith(tag: String) {
        val current = headlineEnField
        val text = current.text
        val selection = current.selection
        val openTag = "<$tag>"
        val closeTag = "</$tag>"
        if (selection.collapsed) {
            val cursor = selection.start.coerceIn(0, text.length)
            val newText = text.substring(0, cursor) + openTag + closeTag + text.substring(cursor)
            headlineEnField = current.copy(
                text = newText,
                selection = TextRange(cursor + openTag.length)
            )
        } else {
            val start = selection.min.coerceIn(0, text.length)
            val end = selection.max.coerceIn(0, text.length)
            val wrapped = openTag + text.substring(start, end) + closeTag
            val newText = text.substring(0, start) + wrapped + text.substring(end)
            headlineEnField = current.copy(
                text = newText,
                selection = TextRange(start + wrapped.length)
            )
        }
    }
    var inStock by remember { mutableStateOf(existingProduct?.inStock ?: true) }
    var showOnHome by remember { mutableStateOf(existingProduct?.showOnHome ?: true) }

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
                    onShowMessage("গ্যালারি থেকে মূল ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    val multiGalleryPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(4)
    ) { uris ->
        if (uris.isNotEmpty()) {
            scope.launch {
                val encoded = uris.mapNotNull { uri ->
                    MediaHelper.compressGalleryImageToBase64(context, uri)
                }
                if (encoded.isNotEmpty()) {
                    val merged = (galleryImagesBase64 + encoded).distinct().take(4)
                    galleryImagesBase64 = merged
                    onShowMessage("${encoded.size}টি গ্যালারি ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবিগুলো প্রসেস করা যায়নি, ছোট ছবি দিন")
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

    val unitHint = QUANTITY_UNIT_OPTIONS.firstOrNull { it.key == minQtyUnit }?.shortLabelBn ?: minQtyUnit
    val sellingUnitOpt = SELLING_UNIT_OPTIONS.firstOrNull { it.key == unitType }
    val sellingUnitShort = sellingUnitOpt?.shortLabelBn ?: "কেজি"

    val previewProduct = remember(
        priceText, unitType, sellingUnitShort, displayPriceQtyText, displayPriceUnit, displayPriceLabel
    ) {
        Product(
            pricePerBaseUnit = priceText.toDoubleOrNull() ?: 0.0,
            unitType = unitType,
            unitLabel = sellingUnitShort,
            displayPriceQuantity = displayPriceQtyText.toLongOrNull() ?: 0L,
            displayPriceUnit = displayPriceUnit.trim(),
            displayPriceLabel = displayPriceLabel.trim()
        )
    }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = if (existingProduct == null) "নতুন পণ্য যোগ করুন" else "পণ্য এডিট করুন",
        onBack = onDismiss,
        saveLabel = "সংরক্ষণ করুন",
        saveEnabled = !isBusy,
        isBusy = isBusy,
        onSave = {
            val cat = selectedCategory
            val price = priceText.toDoubleOrNull() ?: 0.0
            val minQty = minQtyText.toLongOrNull() ?: 1L
            val stepQty = stepQtyText.toLongOrNull() ?: 1L
            val sortOrd = sortOrderText.toLongOrNull() ?: defaultSortOrder
            val offerMinQty = offerMinQtyText.toLongOrNull() ?: 0L
            val offerDiscount = offerDiscountText.toDoubleOrNull() ?: 0.0
            val unitLbl = SELLING_UNIT_OPTIONS.firstOrNull { it.key == unitType }?.shortLabelBn ?: "কেজি"
            if (name.isBlank() || cat == null || price <= 0.0) {
                onShowMessage("পণ্যের নাম, ক্যাটাগরি ও সঠিক দাম লিখুন")
            } else {
                onSave(
                    name.trim(),
                    nameEn.trim(),
                    cat.id,
                    cat.name,
                    selectedSubCat?.id ?: "",
                    subCategory.trim(),
                    selectedSubSubCat?.id ?: "",
                    subSubCategory.trim(),
                    sortOrd,
                    price,
                    unitType,
                    unitLbl,
                    displayPriceQtyText.toLongOrNull() ?: 0L,
                    displayPriceUnit.trim(),
                    displayPriceLabel.trim(),
                    minQty,
                    stepQty,
                    minQtyUnit,
                    imageKey,
                    customBase64,
                    galleryImagesBase64,
                    descriptionField.text,
                    descriptionEnField.text,
                    headlineField.text,
                    headlineEnField.text,
                    showOnHome,
                    inStock,
                    offerMinQty,
                    offerDiscount,
                    offerLabelText.trim()
                )
            }
        }
    ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = { next ->
                            name = next
                            if (!nameEnManuallyEdited) {
                                val generated = EnglishNameGenerator.generateEnglishName(next)
                                if (generated.isNotBlank()) nameEn = generated
                            }
                        },
                        label = { Text("পণ্যের নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = nameEn,
                        onValueChange = {
                            nameEn = it
                            nameEnManuallyEdited = true
                        },
                        label = { Text("ইংরেজি নাম (English Name)") },
                        placeholder = { Text("যেমন: Potato") },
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
                            value = selectedCategory?.name ?: "মূল ক্যাটাগরি নির্বাচন করুন",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("মূল ক্যাটাগরি (স্তর ১) *") },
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
                            rootCategories.forEach { cat ->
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
                                        if (selectedCategory?.id != cat.id) {
                                            selectedCategory = cat
                                            selectedSubCat = null
                                            selectedSubSubCat = null
                                        }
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
                                        text = "নতুন মূল ক্যাটাগরি যোগ করুন",
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                },
                                onClick = {
                                    categoryDropdownExpanded = false
                                    quickAddLevel = 0L
                                    quickAddParentId = ""
                                    showQuickAddCategoryDialog = true
                                }
                            )
                        }
                    }

                    // Cascading Level 2 (Sub-category) chips + quick add + custom input
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "সাব-ক্যাটাগরি (স্তর ২):",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (selectedCategory != null) {
                            TextButton(
                                onClick = {
                                    quickAddLevel = 1L
                                    quickAddParentId = selectedCategory?.id ?: ""
                                    showQuickAddCategoryDialog = true
                                }
                            ) {
                                Text("+ নতুন সাব")
                            }
                        }
                    }
                    if (subCatOptions.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = selectedSubCat == null,
                                onClick = {
                                    selectedSubCat = null
                                    selectedSubSubCat = null
                                    subCategory = ""
                                    subSubCategory = ""
                                },
                                label = { Text("কোনোটি না") }
                            )
                            subCatOptions.forEach { sub ->
                                FilterChip(
                                    selected = selectedSubCat?.id == sub.id,
                                    onClick = {
                                        selectedSubCat = sub
                                        subCategory = sub.name
                                        selectedSubSubCat = null
                                        subSubCategory = ""
                                    },
                                    label = { Text(sub.name) }
                                )
                            }
                        }
                    }

                    // Cascading Level 3 (Sub-sub-category) chips + quick add
                    if (selectedSubCat != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "সাব-সাব ক্যাটাগরি (স্তর ৩):",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            TextButton(
                                onClick = {
                                    quickAddLevel = 2L
                                    quickAddParentId = selectedSubCat?.id ?: ""
                                    showQuickAddCategoryDialog = true
                                }
                            ) {
                                Text("+ সাব-সাব")
                            }
                        }
                        if (subSubCatOptions.isNotEmpty()) {
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                FilterChip(
                                    selected = selectedSubSubCat == null,
                                    onClick = {
                                        selectedSubSubCat = null
                                        subSubCategory = ""
                                    },
                                    label = { Text("কোনোটি না") }
                                )
                                subSubCatOptions.forEach { ss ->
                                    FilterChip(
                                        selected = selectedSubSubCat?.id == ss.id,
                                        onClick = {
                                            selectedSubSubCat = ss
                                            subSubCategory = ss.name
                                        },
                                        label = { Text(ss.name) }
                                    )
                                }
                            }
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = subCategory,
                            onValueChange = { subCategory = it },
                            label = { Text("সাব-ক্যাটাগরি লেখা") },
                            placeholder = { Text("দেশি / অরগানিক") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = subSubCategory,
                            onValueChange = { subSubCategory = it },
                            label = { Text("সাব-সাব লেখা") },
                            placeholder = { Text("নতুন / হাইব্রিড") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = sortOrderText,
                            onValueChange = { sortOrderText = it.filter { c -> c.isDigit() } },
                            label = { Text("ক্রম") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.width(72.dp)
                        )
                    }

                    // Price inputs synced with any selling & quantity unit
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = priceText,
                            onValueChange = { next ->
                                priceText = next
                                val mQty = minQtyText.toLongOrNull() ?: 1L
                                syncPackFromRate(next, unitType, mQty, minQtyUnit)
                            },
                            label = { Text("প্রতি $sellingUnitShort দর (৳) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_kg_price_input")
                        )
                        OutlinedTextField(
                            value = packPriceText,
                            onValueChange = { nextPack ->
                                packPriceText = nextPack
                                val packVal = nextPack.toDoubleOrNull()
                                val mQty = minQtyText.toLongOrNull() ?: 1L
                                priceText = if (packVal != null && packVal > 0.0) {
                                    val rateVal = computeUnitRateFromPack(packVal, unitType, mQty, minQtyUnit)
                                    if (rateVal % 1.0 == 0.0) rateVal.roundToInt().toString() else rateVal.toString()
                                } else ""
                            },
                            label = { Text("প্যাক (${minQtyText.ifBlank { "1" }} $unitHint) ৳") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("product_pack_price_input")
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = minQtyText,
                            onValueChange = { nextMin ->
                                minQtyText = nextMin
                                val mQty = nextMin.toLongOrNull() ?: 1L
                                syncPackFromRate(priceText, unitType, mQty, minQtyUnit)
                            },
                            label = { Text("ন্যূনতম পরিমাণ *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = stepQtyText,
                            onValueChange = { stepQtyText = it },
                            label = { Text("ধাপ (Step)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Text(
                        text = "বিক্রয়ের মূল একক (দাম নির্ধারণের ভিত্তি)",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SELLING_UNIT_OPTIONS, key = { it.key }) { opt ->
                            FilterChip(
                                selected = unitType == opt.key,
                                onClick = {
                                    unitType = opt.key
                                    when (opt.key) {
                                        "kg" -> {
                                            minQtyUnit = "gram"
                                            minQtyText = "250"
                                            stepQtyText = "250"
                                        }
                                        "half_kg" -> {
                                            minQtyUnit = "gram"
                                            minQtyText = "500"
                                            stepQtyText = "250"
                                        }
                                        "gram" -> {
                                            minQtyUnit = "gram"
                                            minQtyText = "100"
                                            stepQtyText = "100"
                                        }
                                        "liter" -> {
                                            minQtyUnit = "ml"
                                            minQtyText = "500"
                                            stepQtyText = "250"
                                        }
                                        "dozen" -> {
                                            minQtyUnit = "piece"
                                            minQtyText = "6"
                                            stepQtyText = "6"
                                        }
                                        else -> {
                                            minQtyUnit = opt.key
                                            minQtyText = "1"
                                            stepQtyText = "1"
                                        }
                                    }
                                    syncPackFromRate(
                                        priceText,
                                        opt.key,
                                        minQtyText.toLongOrNull() ?: 1L,
                                        minQtyUnit
                                    )
                                },
                                label = { Text(opt.labelBn) }
                            )
                        }
                    }

                    Text(
                        text = "অর্ডার / প্যাক পরিমাপের একক",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(QUANTITY_UNIT_OPTIONS, key = { it.key }) { opt ->
                            FilterChip(
                                selected = minQtyUnit == opt.key,
                                onClick = {
                                    minQtyUnit = opt.key
                                    syncPackFromRate(
                                        priceText,
                                        unitType,
                                        minQtyText.toLongOrNull() ?: 1L,
                                        opt.key
                                    )
                                },
                                label = { Text(opt.labelBn) }
                            )
                        }
                    }

                    // Custom Display Price Unit Section
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(10.dp)
                        ) {
                            Text(
                                text = "কাস্টম ডিসপ্লে প্রাইস (ইচ্ছামত এককে দাম দেখান)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "প্রিভিউ (গ্রাহক দেখবে): ${previewProduct.priceHeadline()}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = displayPriceQtyText.isBlank() && displayPriceUnit.isBlank(),
                                        onClick = {
                                            displayPriceQtyText = ""
                                            displayPriceUnit = ""
                                            displayPriceLabel = ""
                                        },
                                        label = { Text("ডিফল্ট ($sellingUnitShort)") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = displayPriceUnit == "half_kg" || (displayPriceQtyText == "500" && displayPriceUnit == "gram"),
                                        onClick = {
                                            displayPriceQtyText = "1"
                                            displayPriceUnit = "half_kg"
                                            displayPriceLabel = "আধা কেজি"
                                        },
                                        label = { Text("আধা কেজি") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = displayPriceQtyText == "250" && displayPriceUnit == "gram",
                                        onClick = {
                                            displayPriceQtyText = "250"
                                            displayPriceUnit = "gram"
                                            displayPriceLabel = "২৫০ গ্রাম"
                                        },
                                        label = { Text("২৫০ গ্রাম") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = displayPriceQtyText == "1" && displayPriceUnit == "kg",
                                        onClick = {
                                            displayPriceQtyText = "1"
                                            displayPriceUnit = "kg"
                                            displayPriceLabel = "১ কেজি"
                                        },
                                        label = { Text("১ কেজি") }
                                    )
                                }
                                item {
                                    FilterChip(
                                        selected = displayPriceQtyText == "1" && displayPriceUnit == "piece",
                                        onClick = {
                                            displayPriceQtyText = "1"
                                            displayPriceUnit = "piece"
                                            displayPriceLabel = "১ পিস"
                                        },
                                        label = { Text("১ পিস") }
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = displayPriceQtyText,
                                    onValueChange = { displayPriceQtyText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("পরিমাণ (যেমন ১ বা ২৫০)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = displayPriceLabel,
                                    onValueChange = { displayPriceLabel = it },
                                    label = { Text("কাস্টম লেখা (ঐচ্ছিক)") },
                                    placeholder = { Text("আধা কেজি / ১২ পিস") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(DISPLAY_PRICE_UNIT_OPTIONS, key = { "disp_${it.key}" }) { opt ->
                                    FilterChip(
                                        selected = displayPriceUnit == opt.key,
                                        onClick = {
                                            displayPriceUnit = opt.key
                                            if (displayPriceQtyText.isBlank()) {
                                                displayPriceQtyText = if (opt.key == "gram") "250" else "1"
                                            }
                                        },
                                        label = { Text(opt.shortLabelBn) }
                                    )
                                }
                            }
                        }
                    }

                    // Offer Price / Bulk Discount Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.32f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(10.dp)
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

                    // Camera & Gallery Photo Upload (Main + Multi-Image Gallery)
                    Text("পণ্যের ছবি", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Box(contentAlignment = Alignment.TopEnd) {
                            ProductThumbnail(
                                imageKey = imageKey,
                                customImageBase64 = customBase64,
                                contentDescription = "পণ্যের ছবি প্রিভিউ",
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
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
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
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("product_camera_button")
                                ) {
                                    Icon(Icons.Rounded.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("ক্যামেরা", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = {
                                        galleryPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("product_gallery_button")
                                ) {
                                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("গ্যালারি", maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = {
                                    multiGalleryPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                enabled = galleryImagesBase64.size < 4,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("product_multi_gallery_button")
                            ) {
                                Icon(Icons.Rounded.Collections, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("আরও ছবি যোগ (${galleryImagesBase64.size}/৪টি)", maxLines = 1)
                            }
                        }
                    }

                    if (galleryImagesBase64.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(galleryImagesBase64) { idx, b64 ->
                                val bmp = remember(b64) { MediaHelper.decodeBase64ToBitmap(b64) }
                                Box(contentAlignment = Alignment.TopEnd) {
                                    if (bmp != null) {
                                        Image(
                                            bitmap = bmp.asImageBitmap(),
                                            contentDescription = "গ্যালারি ছবি ${idx + 1}",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(58.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            galleryImagesBase64 = galleryImagesBase64.filterIndexed { i, _ -> i != idx }
                                        },
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "মুছুন",
                                                tint = Color.White,
                                                modifier = Modifier.size(12.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    PremiumFormSection(
                        title = "শিরোনাম ও বিবরণ",
                        subtitle = "চারটি ঘরই ঐচ্ছিক — ফাঁকা রাখলে কিছু দেখাবে না"
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { wrapHeadlineWith("b") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("B", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { wrapHeadlineWith("small") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("ছোট")
                            }
                            Text(
                                "লেখা সিলেক্ট করে বোল্ড / ছোট করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = headlineField,
                            onValueChange = { headlineField = it },
                            label = { Text("শিরোনাম (বাংলা)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { wrapDescriptionWith("b") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("B", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { wrapDescriptionWith("small") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("ছোট")
                            }
                            Text(
                                "লেখা সিলেক্ট করে বোল্ড / ছোট করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = descriptionField,
                            onValueChange = { descriptionField = it },
                            label = { Text("বিবরণ (বাংলা)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { wrapHeadlineEnWith("b") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("B", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { wrapHeadlineEnWith("small") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("ছোট")
                            }
                            Text(
                                "ইংরেজি লেখা সিলেক্ট করে বোল্ড / ছোট করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = headlineEnField,
                            onValueChange = { headlineEnField = it },
                            label = { Text("Headline (English)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { wrapDescriptionEnWith("b") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("B", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { wrapDescriptionEnWith("small") },
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("ছোট")
                            }
                            Text(
                                "ইংরেজি লেখা সিলেক্ট করে বোল্ড / ছোট করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedTextField(
                            value = descriptionEnField,
                            onValueChange = { descriptionEnField = it },
                            label = { Text("Description (English)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("স্টকে আছে", style = MaterialTheme.typography.titleMedium)
                        Switch(checked = inStock, onCheckedChange = { inStock = it })
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("হোম স্ক্রিনে দেখান", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "বন্ধ করলে পণ্যটি হোম স্ক্রিনে দেখাবে না, ক্যাটাগরি থেকে পাওয়া যাবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = showOnHome, onCheckedChange = { showOnHome = it })
                    }
    }

    if (showQuickAddCategoryDialog) {
        var newCatName by remember { mutableStateOf("") }
        FullScreenEditPage(
            title = when (quickAddLevel) {
                1L -> "নতুন সাব-ক্যাটাগরি যোগ"
                2L -> "নতুন সাব-সাব ক্যাটাগরি যোগ"
                else -> "নতুন মূল ক্যাটাগরি যোগ"
            },
            onBack = { showQuickAddCategoryDialog = false },
            saveLabel = "যোগ করুন",
            saveEnabled = newCatName.trim().isNotEmpty(),
            onSave = {
                if (newCatName.trim().isNotEmpty()) {
                    onAddCategory(
                        newCatName.trim(),
                        "eco",
                        (categories.size + 1).toLong(),
                        quickAddParentId,
                        quickAddLevel,
                        ""
                    )
                    showQuickAddCategoryDialog = false
                }
            }
        ) {
            OutlinedTextField(
                value = newCatName,
                onValueChange = { newCatName = it },
                label = { Text("ক্যাটাগরির নাম") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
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
