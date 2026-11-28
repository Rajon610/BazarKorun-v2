package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.BuildConfig
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.auth.attemptAutoSignIn
import com.example.data.auth.authStateFlow
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.onGoogleWebOAuthClicked
import com.example.data.auth.resumePendingGoogleOAuthIfAny
import com.example.data.auth.signOutUser
import com.example.data.local.LocalCustomerPrefs
import com.example.data.local.LocalStoreConfigCache
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.AdminRecord
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.MessageType
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PendingOrderDraft
import com.example.data.model.Product
import com.example.data.model.SenderRole
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.repository.BazarRepository
import com.example.ui.components.FloatingAlertBanner
import com.example.ui.screens.AdminPanelScreen
import com.example.ui.screens.CartCheckoutScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CustomerInboxScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProductDetailSheet
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.BazarKorunTheme
import com.example.ui.theme.BinanceEmerald
import com.example.ui.theme.BinanceGold
import com.example.ui.theme.BinanceObsidian
import com.example.ui.theme.parseHexColorOrNull
import com.example.util.AppUpdateHelper
import com.example.util.AppUpdateInfo
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BazarAppRoot(auth: FirebaseAuth? = null) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val cartController = remember { CartController() }
    val resolvedAuth = remember(auth, context) {
        auth ?: if (FirebaseApp.getApps(context).isNotEmpty()) Firebase.auth else null
    }

    var pendingAdminLogin by remember(context) {
        mutableStateOf(LocalCustomerPrefs.isPendingAdminLogin(context))
    }
    val setPendingAdminLogin: (Boolean) -> Unit = { pending ->
        LocalCustomerPrefs.setPendingAdminLogin(context, pending)
        pendingAdminLogin = pending
    }
    var pendingOrderDraft by remember { mutableStateOf<PendingOrderDraft?>(null) }
    var savedCustomerInfo by remember(context) { mutableStateOf(LocalCustomerPrefs.load(context)) }
    var cachedStoreSettings by remember(context) {
        mutableStateOf(LocalStoreConfigCache.loadStoreSettings(context))
    }

    val saveLocalCustomerInfo: (SavedCustomerInfo) -> Unit = { info ->
        LocalCustomerPrefs.save(context, info)
        savedCustomerInfo = info
    }
    val clearLocalCustomerInfo: () -> Unit = {
        LocalCustomerPrefs.clear(context)
        savedCustomerInfo = SavedCustomerInfo()
    }

    var authSwitchError by remember { mutableStateOf<String?>(null) }
    val switchAdminAccount: (Boolean) -> Unit = { useWebOAuth ->
        authSwitchError = null
        setPendingAdminLogin(true)
        signOutUser(credentialManager, scope) {
            if (useWebOAuth) {
                onGoogleWebOAuthClicked(
                    context = context,
                    onAuthSuccess = {},
                    onAuthError = { msg -> authSwitchError = msg },
                    scope = scope
                )
            } else {
                onGoogleSignInClicked(
                    context = context,
                    credentialManager = credentialManager,
                    onAuthSuccess = {},
                    onAuthError = { msg -> authSwitchError = msg },
                    scope = scope,
                    onAuthCancelled = {
                        authSwitchError = "১-ট্যাপ Google পপ-আপ সম্পন্ন হয়নি। ব্রাউজার দিয়ে সহজ এডমিন লগইন ব্যবহার করুন।"
                    }
                )
            }
        }
    }

    var showLaunchBrand by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(1250L)
        showLaunchBrand = false
    }

    Box(modifier = Modifier.fillMaxSize()) {
        if (resolvedAuth == null) {
            GuestBazarShell(
                cartController = cartController,
                storeSettings = cachedStoreSettings,
                savedCustomerInfo = savedCustomerInfo,
                onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                onClearLocalCustomerInfo = clearLocalCustomerInfo,
                onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                onAdminSignInRequested = { setPendingAdminLogin(true) },
                onSwitchAdminAccount = switchAdminAccount,
                externalMessage = authSwitchError,
                onClearExternalMessage = { authSwitchError = null }
            )
        } else {
            val currentUser by resolvedAuth.authStateFlow()
                .collectAsStateWithLifecycle(initialValue = resolvedAuth.currentUser)

            LaunchedEffect(resolvedAuth) {
                resumePendingGoogleOAuthIfAny(resolvedAuth)
                if (resolvedAuth.currentUser == null) {
                    attemptAutoSignIn(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {},
                        onUnauthenticated = {},
                        scope = scope
                    )
                }
            }

            val user = currentUser
            if (user == null) {
                GuestBazarShell(
                    cartController = cartController,
                    storeSettings = cachedStoreSettings,
                    savedCustomerInfo = savedCustomerInfo,
                    onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                    onClearLocalCustomerInfo = clearLocalCustomerInfo,
                    onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                    onAdminSignInRequested = { setPendingAdminLogin(true) },
                    onSwitchAdminAccount = switchAdminAccount,
                    externalMessage = authSwitchError,
                    onClearExternalMessage = { authSwitchError = null }
                )
            } else {
                key(user.uid) {
                    AuthenticatedBazarShell(
                        user = user,
                        cartController = cartController,
                        initialStoreSettings = cachedStoreSettings,
                        onStoreSettingsCached = { cachedStoreSettings = it },
                        savedCustomerInfo = savedCustomerInfo,
                        onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                        onClearLocalCustomerInfo = clearLocalCustomerInfo,
                        pendingAdminLogin = pendingAdminLogin,
                        pendingOrderDraft = pendingOrderDraft,
                        onClearPendingAdminLogin = { setPendingAdminLogin(false) },
                        onClearPendingOrderDraft = { pendingOrderDraft = null },
                        onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                        onAdminSignInRequested = { setPendingAdminLogin(true) },
                        onSwitchAdminAccount = switchAdminAccount
                    )
                }
            }
        }

        LaunchBrandOverlay(
            visible = showLaunchBrand,
            onDismiss = { showLaunchBrand = false }
        )
    }
}

@Composable
private fun GuestBazarShell(
    cartController: CartController,
    storeSettings: StoreSettings,
    savedCustomerInfo: SavedCustomerInfo,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    externalMessage: String?,
    onClearExternalMessage: () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val cartItems by cartController.cartItems.collectAsStateWithLifecycle()

    LaunchedEffect(externalMessage) {
        if (!externalMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(externalMessage)
            onClearExternalMessage()
        }
    }

    BazarScaffoldShell(
        categories = DefaultCatalog.categories,
        products = DefaultCatalog.products,
        banners = DefaultCatalog.offerBanners,
        storeSettings = storeSettings,
        cartItems = cartItems,
        isAuthenticated = false,
        userEmail = "",
        userPhone = "",
        defaultName = "",
        savedCustomerInfo = savedCustomerInfo,
        userProfile = null,
        myOrders = emptyList(),
        myThread = null,
        isAdmin = false,
        isAdminMode = false,
        adminSubTab = AdminSubTab.DASHBOARD,
        adminOrders = emptyList(),
        adminUsers = emptyList(),
        adminRecords = emptyList(),
        adminThreads = emptyList(),
        selectedAdminThreadId = null,
        activeMessages = emptyList(),
        alertBanner = null,
        customerAlertBanner = null,
        isBusy = false,
        snackbarHostState = snackbarHostState,
        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        onIncrementCart = { cartController.increment(it) },
        onDecrementCart = { cartController.decrement(it) },
        onRemoveCart = { cartController.remove(it) },
        onAddCartProduct = {
            cartController.addProduct(it)
            scope.launch { snackbarHostState.showSnackbar("${it.name} কার্টে যোগ হয়েছে") }
        },
        onSetCartQuantity = { prod, qty ->
            cartController.setProductQuantity(prod, qty)
            scope.launch { snackbarHostState.showSnackbar("${prod.name} কার্টে আপডেট হয়েছে") }
        },
        onPlaceOrder = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onCancelOrder = {},
        onSaveProfile = { _, _, _, _ -> },
        onToggleAdminMode = {},
        onSelectAdminSubTab = {},
        onSeedDefaultCatalog = {},
        onAddCategory = { _, _, _ -> },
        onUpdateCategory = { _, _, _ -> },
        onDeleteCategory = {},
        onSaveProduct = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onDeleteProduct = {},
        onUpdateOrderStatus = { _, _ -> },
        onMarkOrderSeen = { _, _ -> },
        onDeleteOrder = {},
        onUpdateCustomer = { _, _, _, _, _ -> },
        onMarkCustomerSeen = { _, _ -> },
        onDeleteCustomer = {},
        onSelectAdminThread = {},
        onSetThreadSeen = { _, _ -> },
        onDeleteMessage = { _, _ -> },
        onSendCustomerMessage = { _, _, _, _, _ -> },
        onSendAdminMessage = { _, _, _, _, _, _, _, _ -> },
        onSaveStoreSettings = { _ -> },
        onSaveBanner = { _, _, _, _, _, _, _, _, _, _, _ -> },
        onDeleteBanner = {},
        onGrantAdminAccess = { _, _ -> },
        onRevokeAdminAccess = {},
        onMarkCustomerThreadRead = {},
        onDismissAlertBanner = {},
        onDismissCustomerAlertBanner = {},
        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
        onClearLocalCustomerInfo = onClearLocalCustomerInfo,
        onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
        onAdminSignInRequested = onAdminSignInRequested,
        onSwitchAdminAccount = onSwitchAdminAccount,
        onOpenAdminControls = {}
    )
}

@Composable
private fun AuthenticatedBazarShell(
    user: FirebaseUser,
    cartController: CartController,
    initialStoreSettings: StoreSettings,
    onStoreSettingsCached: (StoreSettings) -> Unit,
    savedCustomerInfo: SavedCustomerInfo,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    pendingAdminLogin: Boolean,
    pendingOrderDraft: PendingOrderDraft?,
    onClearPendingAdminLogin: () -> Unit,
    onClearPendingOrderDraft: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit
) {
    val context = LocalContext.current
    val viewModel: BazarViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY])
                val dbId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(dbId)
                BazarViewModel(
                    repository = BazarRepository(db),
                    currentUserId = user.uid,
                    userEmail = user.email ?: "",
                    userDisplayName = user.displayName ?: "",
                    isEmailVerified = user.isEmailVerified,
                    cartController = cartController,
                    initialStoreSettings = initialStoreSettings
                )
            }
        }
    )

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(user.uid) {
        viewModel.syncStoreConfigCache(context.applicationContext, onStoreSettingsCached)
        viewModel.observeAdminNotifications(context.applicationContext)
        viewModel.observeCustomerNotifications(context.applicationContext)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) {
                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val isAdmin by viewModel.isAdmin.collectAsStateWithLifecycle()
    val isAdminResolved by viewModel.isAdminResolved.collectAsStateWithLifecycle()
    val isAdminMode by viewModel.isAdminMode.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(user.uid, pendingOrderDraft) {
        val draft = pendingOrderDraft
        if (draft != null) {
            viewModel.placeOrder(
                customerName = draft.customerName,
                customerPhone = draft.customerPhone,
                deliveryArea = draft.deliveryArea,
                addressNote = draft.addressNote,
                latitude = draft.latitude,
                longitude = draft.longitude,
                locationAddress = draft.locationAddress,
                paymentType = draft.paymentType,
                paymentWallet = draft.paymentWallet,
                paymentNumber = draft.paymentNumber,
                paymentSenderPhone = draft.paymentSenderPhone,
                paymentTransactionId = draft.paymentTransactionId,
                onSuccess = {}
            )
            onClearPendingOrderDraft()
        } else {
            viewModel.ensureUserProfileOnLogin(
                savedCustomerInfo.phone.ifBlank { user.phoneNumber ?: "" }
            )
        }
    }
    LaunchedEffect(pendingAdminLogin, isAdminResolved, isAdmin) {
        if (pendingAdminLogin && isAdminResolved) {
            if (isAdmin) {
                viewModel.setAdminMode(true)
                snackbarHostState.showSnackbar("এডমিন প্যানেল চালু হয়েছে")
            } else {
                snackbarHostState.showSnackbar("এই অ্যাকাউন্টটি ভেরিফায়েড এডমিন নয়")
            }
            onClearPendingAdminLogin()
        }
    }
    LaunchedEffect(viewModel) {
        viewModel.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val categoriesState by viewModel.categoriesState.collectAsStateWithLifecycle()
    val productsState by viewModel.productsState.collectAsStateWithLifecycle()
    val bannersState by viewModel.bannersState.collectAsStateWithLifecycle()
    val storeSettingsState by viewModel.storeSettingsState.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val myOrdersState by viewModel.myOrdersState.collectAsStateWithLifecycle()
    val myThreadState by viewModel.myThreadState.collectAsStateWithLifecycle()
    val adminOrdersState by viewModel.adminOrdersState.collectAsStateWithLifecycle()
    val adminUsersState by viewModel.adminUsersState.collectAsStateWithLifecycle()
    val adminRecordsState by viewModel.adminRecordsState.collectAsStateWithLifecycle()
    val adminThreadsState by viewModel.adminThreadsState.collectAsStateWithLifecycle()
    val activeMessagesState by viewModel.activeMessagesState.collectAsStateWithLifecycle()
    val selectedAdminThreadId by viewModel.selectedAdminThreadId.collectAsStateWithLifecycle()
    val alertBanner by viewModel.alertBanner.collectAsStateWithLifecycle()
    val customerAlertBanner by viewModel.customerAlertBanner.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val cartItems by cartController.cartItems.collectAsStateWithLifecycle()

    val categories = (categoriesState as? UiState.Success)?.data ?: DefaultCatalog.categories
    val products = (productsState as? UiState.Success)?.data ?: DefaultCatalog.products
    val banners = (bannersState as? UiState.Success)?.data ?: DefaultCatalog.offerBanners
    val storeSettings = (storeSettingsState as? UiState.Success)?.data ?: initialStoreSettings
    val userProfile = (profileState as? UiState.Success)?.data
    val myOrders = (myOrdersState as? UiState.Success)?.data ?: emptyList()
    val myThread = (myThreadState as? UiState.Success)?.data
    val adminOrders = (adminOrdersState as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersState as? UiState.Success)?.data ?: emptyList()
    val adminRecords = (adminRecordsState as? UiState.Success)?.data ?: emptyList()
    val adminThreads = (adminThreadsState as? UiState.Success)?.data ?: emptyList()
    val activeMessages = (activeMessagesState as? UiState.Success)?.data ?: emptyList()

    var adminSubTab by remember { mutableStateOf(AdminSubTab.DASHBOARD) }
    val scope = rememberCoroutineScope()

    BazarScaffoldShell(
        categories = categories,
        products = products,
        banners = banners,
        storeSettings = storeSettings,
        cartItems = cartItems,
        isAuthenticated = true,
        userEmail = user.email ?: "",
        userPhone = user.phoneNumber ?: "",
        defaultName = user.displayName ?: "",
        savedCustomerInfo = savedCustomerInfo,
        userProfile = userProfile,
        myOrders = myOrders,
        myThread = myThread,
        isAdmin = isAdmin,
        isAdminMode = isAdminMode,
        adminSubTab = adminSubTab,
        adminOrders = adminOrders,
        adminUsers = adminUsers,
        adminRecords = adminRecords,
        adminThreads = adminThreads,
        selectedAdminThreadId = selectedAdminThreadId,
        activeMessages = activeMessages,
        alertBanner = alertBanner,
        customerAlertBanner = customerAlertBanner,
        isBusy = isBusy,
        snackbarHostState = snackbarHostState,
        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        onIncrementCart = { cartController.increment(it) },
        onDecrementCart = { cartController.decrement(it) },
        onRemoveCart = { cartController.remove(it) },
        onAddCartProduct = {
            cartController.addProduct(it)
            scope.launch { snackbarHostState.showSnackbar("${it.name} কার্টে যোগ হয়েছে") }
        },
        onSetCartQuantity = { prod, qty ->
            cartController.setProductQuantity(prod, qty)
            scope.launch { snackbarHostState.showSnackbar("${prod.name} কার্টে আপডেট হয়েছে") }
        },
        onPlaceOrder = { name, phone, area, addr, lat, lng, locAddr, payType, payWallet, payNumber, senderPhone, trxId ->
            viewModel.placeOrder(
                customerName = name,
                customerPhone = phone,
                deliveryArea = area,
                addressNote = addr,
                latitude = lat,
                longitude = lng,
                locationAddress = locAddr,
                paymentType = payType,
                paymentWallet = payWallet,
                paymentNumber = payNumber,
                paymentSenderPhone = senderPhone,
                paymentTransactionId = trxId,
                onSuccess = {}
            )
        },
        onCancelOrder = { orderId -> viewModel.updateOrderStatus(orderId, OrderStatus.CANCELLED) },
        onSaveProfile = { name, phone, area, addr -> viewModel.saveProfile(name, phone, area, addr) },
        onToggleAdminMode = { viewModel.setAdminMode(it) },
        onSelectAdminSubTab = { adminSubTab = it },
        onSeedDefaultCatalog = { viewModel.seedDefaultCatalog() },
        onAddCategory = { n, i, s -> viewModel.addCategory(n, i, s) },
        onUpdateCategory = { id, n, i -> viewModel.updateCategory(id, n, i) },
        onDeleteCategory = { viewModel.deleteCategory(it) },
        onSaveProduct = { id, n, cId, cName, price, uType, uLabel, minQ, stepQ, minUnit, imgK, b64, desc, ben, nut, stock, offerMinQ, offerDisc, offerLbl, onDone ->
            viewModel.saveProduct(
                existingProductId = id,
                name = n,
                categoryId = cId,
                categoryName = cName,
                pricePerBaseUnit = price,
                unitType = uType,
                unitLabel = uLabel,
                minQuantity = minQ,
                stepQuantity = stepQ,
                minQuantityUnit = minUnit,
                imageKey = imgK,
                customImageBase64 = b64,
                description = desc,
                benefits = ben,
                nutrition = nut,
                inStock = stock,
                offerMinQuantity = offerMinQ,
                offerDiscountAmount = offerDisc,
                offerLabel = offerLbl,
                onDone = onDone
            )
        },
        onDeleteProduct = { viewModel.deleteProduct(it) },
        onUpdateOrderStatus = { id, st -> viewModel.updateOrderStatus(id, st) },
        onMarkOrderSeen = { id, seen -> viewModel.markOrderSeen(id, seen) },
        onDeleteOrder = { viewModel.deleteOrder(it) },
        onUpdateCustomer = { uid, name, phone, email, addr ->
            viewModel.updateCustomerByAdmin(uid, name, phone, email, addr)
        },
        onMarkCustomerSeen = { uid, seen -> viewModel.markCustomerSeen(uid, seen) },
        onDeleteCustomer = { viewModel.deleteCustomerByAdmin(it) },
        onSelectAdminThread = { viewModel.selectAdminThread(it) },
        onSetThreadSeen = { tId, seen -> viewModel.setThreadSeenStatus(tId, seen) },
        onDeleteMessage = { tId, msgId -> viewModel.deleteMessage(tId, msgId) },
        onSendCustomerMessage = { type, text, b64, uri, mediaName ->
            val customerName = userProfile?.name?.ifBlank { user.displayName ?: "কাস্টমার" }
                ?: user.displayName.orEmpty().ifBlank { "কাস্টমার" }
            val customerPhone = userProfile?.phone?.ifBlank { user.phoneNumber.orEmpty() } ?: user.phoneNumber.orEmpty()
            viewModel.sendMessage(
                threadId = user.uid,
                customerName = customerName,
                customerPhone = customerPhone,
                senderRole = SenderRole.CUSTOMER,
                messageType = type,
                text = text,
                mediaBase64 = b64,
                mediaUri = uri,
                mediaName = mediaName
            )
        },
        onSendAdminMessage = { tId, cName, cPhone, type, text, b64, uri, mediaName ->
            viewModel.sendMessage(
                threadId = tId,
                customerName = cName,
                customerPhone = cPhone,
                senderRole = SenderRole.ADMIN,
                messageType = type,
                text = text,
                mediaBase64 = b64,
                mediaUri = uri,
                mediaName = mediaName
            )
        },
        onSaveStoreSettings = { settings ->
            viewModel.saveStoreSettings(settings)
        },
        onSaveBanner = { id, t, s, b, img, b64, pId, acc, act, ord, done ->
            viewModel.saveBanner(id, t, s, b, img, b64, pId, acc, act, ord, done)
        },
        onDeleteBanner = { viewModel.deleteBanner(it) },
        onGrantAdminAccess = { uid, em -> viewModel.grantAdminAccess(uid, em) },
        onRevokeAdminAccess = { viewModel.revokeAdminAccess(it) },
        onMarkCustomerThreadRead = { viewModel.markCustomerThreadRead() },
        onDismissAlertBanner = { viewModel.dismissAlertBanner() },
        onDismissCustomerAlertBanner = { viewModel.dismissCustomerAlertBanner() },
        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
        onClearLocalCustomerInfo = onClearLocalCustomerInfo,
        onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
        onAdminSignInRequested = onAdminSignInRequested,
        onSwitchAdminAccount = onSwitchAdminAccount,
        onOpenAdminControls = {
            viewModel.setAdminMode(true)
            adminSubTab = AdminSubTab.CONTROLS
        }
    )
}

@Composable
private fun BazarScaffoldShell(
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    storeSettings: StoreSettings,
    cartItems: List<CartItem>,
    isAuthenticated: Boolean,
    userEmail: String,
    userPhone: String,
    defaultName: String,
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    myOrders: List<Order>,
    myThread: ChatThread?,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    adminSubTab: AdminSubTab,
    adminOrders: List<Order>,
    adminUsers: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    adminThreads: List<ChatThread>,
    selectedAdminThreadId: String?,
    activeMessages: List<ChatMessage>,
    alertBanner: InAppAlertBanner?,
    customerAlertBanner: InAppAlertBanner?,
    isBusy: Boolean,
    snackbarHostState: SnackbarHostState,
    onShowMessage: (String) -> Unit,
    onIncrementCart: (String) -> Unit,
    onDecrementCart: (String) -> Unit,
    onRemoveCart: (String) -> Unit,
    onAddCartProduct: (Product) -> Unit,
    onSetCartQuantity: (Product, Int) -> Unit,
    onPlaceOrder: (String, String, com.example.data.model.DeliveryArea?, String, Double?, Double?, String, String, String, String, String, String) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSaveProfile: (String, String, com.example.data.model.DeliveryArea?, String) -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onSelectAdminSubTab: (AdminSubTab) -> Unit,
    onSeedDefaultCatalog: () -> Unit,
    onAddCategory: (String, String, Long) -> Unit,
    onUpdateCategory: (String, String, String) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveProduct: (
        String?, String, String, String, Double, String, String, Long, Long, String,
        String, String?, String, String, String, Boolean, Long, Double, String, () -> Unit
    ) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus) -> Unit,
    onMarkOrderSeen: (String, Boolean) -> Unit,
    onDeleteOrder: (String) -> Unit,
    onUpdateCustomer: (String, String, String, String, String) -> Unit,
    onMarkCustomerSeen: (String, Boolean) -> Unit,
    onDeleteCustomer: (String) -> Unit,
    onSelectAdminThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onSendCustomerMessage: (MessageType, String, String?, String?, String?) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (
        String?, String, String, String, String, String?, String?, String, Boolean, Long, () -> Unit
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onGrantAdminAccess: (String, String) -> Unit,
    onRevokeAdminAccess: (String) -> Unit,
    onMarkCustomerThreadRead: () -> Unit,
    onDismissAlertBanner: () -> Unit,
    onDismissCustomerAlertBanner: () -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    onOpenAdminControls: () -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var detailProduct by remember { mutableStateOf<Product?>(null) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var githubUpdateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updatePromptDismissed by remember { mutableStateOf(false) }
    var forceShowUpdateDialog by remember { mutableStateOf(false) }

    LaunchedEffect(storeSettings.appDownloadUrl) {
        githubUpdateInfo = AppUpdateHelper.checkGitHubReleaseUpdate(
            downloadUrl = storeSettings.appDownloadUrl,
            currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
            currentVersionName = BuildConfig.VERSION_NAME
        )
    }

    val storeUpdateInfo = remember(storeSettings) {
        AppUpdateHelper.resolveFromStoreSettings(
            storeSettings = storeSettings,
            currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
            currentVersionName = BuildConfig.VERSION_NAME
        )
    }
    val activeUpdateInfo = remember(storeUpdateInfo, githubUpdateInfo) {
        AppUpdateHelper.mergeUpdateInfo(storeUpdateInfo, githubUpdateInfo)
    }

    if (currentTab != AppTab.HOME && !isAdminMode) {
        BackHandler { currentTab = AppTab.HOME }
    }
    if (isAdminMode) {
        BackHandler { onToggleAdminMode(false) }
    }

    val adminUnreadTotal = remember(adminThreads) { adminThreads.sumOf { it.unreadByAdmin }.toInt() }
    val customerUnread = (myThread?.unreadByCustomer ?: 0L).toInt()

    BazarKorunTheme(storeSettings = storeSettings) {
        Scaffold(
            contentWindowInsets = WindowInsets.navigationBars,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                FullWidthBrandHeader(
                    storeSettings = storeSettings,
                    isAdmin = isAdmin,
                    isAdminMode = isAdminMode,
                    adminUnreadTotal = adminUnreadTotal,
                    onToggleAdminMode = { onToggleAdminMode(!isAdminMode) }
                )
            },
        bottomBar = {
            if (!isAdminMode) {
                NavigationBar {
                    AppTab.entries.forEach { tab ->
                        val selected = currentTab == tab
                        val badgeCount = when (tab) {
                            AppTab.CART -> cartItems.size
                            AppTab.MESSAGES -> customerUnread
                            else -> 0
                        }
                        val icon = when (tab) {
                            AppTab.HOME -> if (selected) Icons.Rounded.Home else Icons.Outlined.Home
                            AppTab.CATEGORIES -> if (selected) Icons.Rounded.Category else Icons.Outlined.Category
                            AppTab.CART -> if (selected) Icons.Rounded.ShoppingCart else Icons.Outlined.ShoppingCart
                            AppTab.MESSAGES -> if (selected) Icons.Rounded.ChatBubble else Icons.Outlined.ChatBubbleOutline
                            AppTab.ME -> if (selected) Icons.Rounded.Person else Icons.Outlined.PersonOutline
                        }

                        NavigationBarItem(
                            selected = selected,
                            onClick = { currentTab = tab },
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (badgeCount > 0) {
                                            Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                                Text("$badgeCount", color = Color.White)
                                            }
                                        }
                                    }
                                ) {
                                    Icon(icon, contentDescription = tab.labelBn)
                                }
                            },
                            label = { Text(tab.labelBn) },
                            modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isAdminMode && isAdmin) {
                AdminPanelScreen(
                    activeSubTab = adminSubTab,
                    onSelectSubTab = onSelectAdminSubTab,
                    categories = categories,
                    products = products,
                    banners = banners,
                    storeSettings = storeSettings,
                    orders = adminOrders,
                    users = adminUsers,
                    adminRecords = adminRecords,
                    threads = adminThreads,
                    selectedThreadId = selectedAdminThreadId,
                    messages = activeMessages,
                    isBusy = isBusy,
                    onSeedDefaultCatalog = onSeedDefaultCatalog,
                    onAddCategory = onAddCategory,
                    onUpdateCategory = onUpdateCategory,
                    onDeleteCategory = onDeleteCategory,
                    onSaveProduct = onSaveProduct,
                    onDeleteProduct = onDeleteProduct,
                    onUpdateOrderStatus = onUpdateOrderStatus,
                    onMarkOrderSeen = onMarkOrderSeen,
                    onDeleteOrder = onDeleteOrder,
                    onUpdateCustomer = onUpdateCustomer,
                    onMarkCustomerSeen = onMarkCustomerSeen,
                    onDeleteCustomer = onDeleteCustomer,
                    onSelectThread = onSelectAdminThread,
                    onSetThreadSeen = onSetThreadSeen,
                    onDeleteMessage = onDeleteMessage,
                    onSendAdminMessage = onSendAdminMessage,
                    onSaveStoreSettings = onSaveStoreSettings,
                    onSaveBanner = onSaveBanner,
                    onDeleteBanner = onDeleteBanner,
                    onGrantAdminAccess = onGrantAdminAccess,
                    onRevokeAdminAccess = onRevokeAdminAccess,
                    onShowMessage = onShowMessage
                )
            } else {
                when (currentTab) {
                    AppTab.HOME -> HomeScreen(
                        categories = categories,
                        products = products,
                        banners = banners,
                        storeSettings = storeSettings,
                        cartItems = cartItems,
                        selectedCategoryId = selectedCategoryId,
                        updateInfo = activeUpdateInfo,
                        onUpdateAppClick = {
                            if (!AppUpdateHelper.openUpdateDownload(context, activeUpdateInfo.downloadUrl)) {
                                forceShowUpdateDialog = true
                            }
                        },
                        onSelectCategory = { selectedCategoryId = it },
                        onProductClick = { detailProduct = it },
                        onAddProduct = onAddCartProduct,
                        onIncrement = onIncrementCart,
                        onDecrement = onDecrementCart
                    )

                    AppTab.CATEGORIES -> CategoriesScreen(
                        categories = categories,
                        products = products,
                        onCategorySelected = { catId ->
                            selectedCategoryId = catId
                            currentTab = AppTab.HOME
                        }
                    )

                    AppTab.CART -> CartCheckoutScreen(
                        cartItems = cartItems,
                        isAuthenticated = isAuthenticated,
                        savedCustomerInfo = savedCustomerInfo,
                        userProfile = userProfile,
                        storeSettings = storeSettings,
                        defaultName = defaultName,
                        myOrders = myOrders,
                        isBusy = isBusy,
                        onIncrement = onIncrementCart,
                        onDecrement = onDecrementCart,
                        onRemove = onRemoveCart,
                        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
                        onPlaceOrder = onPlaceOrder,
                        onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
                        onCancelOrder = onCancelOrder,
                        onAuthSuccess = { onShowMessage("সফলভাবে যাচাই হয়েছে") },
                        onAuthError = onShowMessage,
                        onShowMessage = onShowMessage
                    )

                    AppTab.MESSAGES -> CustomerInboxScreen(
                        isAuthenticated = isAuthenticated,
                        messages = activeMessages,
                        onSendMessage = onSendCustomerMessage,
                        onMarkRead = onMarkCustomerThreadRead,
                        onAuthSuccess = { onShowMessage("সফলভাবে লগইন হয়েছে") },
                        onAuthError = onShowMessage,
                        onShowMessage = onShowMessage
                    )

                    AppTab.ME -> ProfileScreen(
                        isAuthenticated = isAuthenticated,
                        userEmail = userEmail,
                        userPhone = userPhone,
                        defaultName = defaultName,
                        savedCustomerInfo = savedCustomerInfo,
                        userProfile = userProfile,
                        storeSettings = storeSettings,
                        isAdmin = isAdmin,
                        isAdminMode = isAdminMode,
                        isBusy = isBusy,
                        updateInfo = activeUpdateInfo,
                        onCheckForUpdate = {
                            scope.launch {
                                val remoteGitHub = AppUpdateHelper.checkGitHubReleaseUpdate(
                                    downloadUrl = storeSettings.appDownloadUrl,
                                    currentVersionCode = BuildConfig.VERSION_CODE.toLong(),
                                    currentVersionName = BuildConfig.VERSION_NAME
                                )
                                githubUpdateInfo = remoteGitHub
                                val merged = AppUpdateHelper.mergeUpdateInfo(storeUpdateInfo, remoteGitHub)
                                if (merged.isUpdateAvailable) {
                                    forceShowUpdateDialog = true
                                } else {
                                    onShowMessage("আপনার অ্যাপটি সর্বশেষ ভার্সনে (v${BuildConfig.VERSION_NAME}) আছে")
                                }
                            }
                        },
                        onToggleAdminMode = onToggleAdminMode,
                        onOpenAdminControls = onOpenAdminControls,
                        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
                        onClearLocalCustomerInfo = onClearLocalCustomerInfo,
                        onSaveProfile = onSaveProfile,
                        onOpenMessages = { currentTab = AppTab.MESSAGES },
                        onAdminSignInRequested = onAdminSignInRequested,
                        onSwitchAdminAccount = onSwitchAdminAccount,
                        onAuthSuccess = { onShowMessage("সফলভাবে লগইন হয়েছে") },
                        onAuthError = onShowMessage,
                        onShowMessage = onShowMessage
                    )
                }
            }

            // Live alert banner for Admin (new orders & customer messages)
            FloatingAlertBanner(
                banner = if (isAdmin) alertBanner else null,
                onClick = {
                    val threadId = alertBanner?.threadId
                    onDismissAlertBanner()
                    onToggleAdminMode(true)
                    if (threadId != null) {
                        onSelectAdminSubTab(AdminSubTab.INBOX)
                        onSelectAdminThread(threadId)
                    } else {
                        onSelectAdminSubTab(AdminSubTab.ORDERS)
                    }
                },
                onDismiss = onDismissAlertBanner,
                modifier = Modifier.align(Alignment.TopCenter)
            )

            // Live alert banner for Customer (Admin reply)
            FloatingAlertBanner(
                banner = if (!isAdminMode) customerAlertBanner else null,
                onClick = {
                    onDismissCustomerAlertBanner()
                    onMarkCustomerThreadRead()
                    currentTab = AppTab.MESSAGES
                },
                onDismiss = onDismissCustomerAlertBanner,
                modifier = Modifier.align(Alignment.TopCenter)
            )
        }
    }

    val activeDetail = detailProduct
    if (activeDetail != null) {
        val currentCartQty = cartItems.firstOrNull { it.product.id == activeDetail.id }?.quantity ?: 0
        ProductDetailSheet(
            product = activeDetail,
            initialCartQty = currentCartQty,
            onDismiss = { detailProduct = null },
            onAddOrUpdateCart = { qty ->
                onSetCartQuantity(activeDetail, qty)
            }
        )
    }

    val shouldShowUpdateDialog = !isAdminMode && activeUpdateInfo.isUpdateAvailable &&
        (forceShowUpdateDialog || activeUpdateInfo.isForceUpdate || !updatePromptDismissed)

    if (shouldShowUpdateDialog) {
        AlertDialog(
            onDismissRequest = {
                if (!activeUpdateInfo.isForceUpdate) {
                    updatePromptDismissed = true
                    forceShowUpdateDialog = false
                }
            },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.SystemUpdate,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(
                    text = "নতুন অ্যাপ আপডেট পাওয়া গেছে!",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "বর্তমান: v${BuildConfig.VERSION_NAME}  →  নতুন: v${activeUpdateInfo.latestVersionName}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    if (activeUpdateInfo.releaseNotes.isNotBlank()) {
                        Text(
                            text = activeUpdateInfo.releaseNotes,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    } else {
                        Text(
                            text = "নতুন ফিচার, দ্রুত গতি ও আরও উন্নত অভিজ্ঞতা পেতে এক্ষুণি আপডেট করুন।",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "ইনস্টলের সময় Play Protect সতর্কতা দেখালে 'Got it' না দিয়ে উপরের 'Install anyway'-তে ট্যাপ করুন।",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val opened = AppUpdateHelper.openUpdateDownload(context, activeUpdateInfo.downloadUrl)
                        if (!opened) {
                            onShowMessage("আপডেট লিঙ্ক খোলা যায়নি")
                        }
                        if (!activeUpdateInfo.isForceUpdate) {
                            updatePromptDismissed = true
                            forceShowUpdateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("in_app_update_confirm_button")
                ) {
                    Text("এখনই আপডেট করুন")
                }
            },
            dismissButton = {
                if (!activeUpdateInfo.isForceUpdate) {
                    TextButton(
                        onClick = {
                            updatePromptDismissed = true
                            forceShowUpdateDialog = false
                        },
                        modifier = Modifier.testTag("in_app_update_later_button")
                    ) {
                        Text("পরে করব")
                    }
                }
            }
        )
    }
    }
}

@Composable
private fun FullWidthBrandHeader(
    storeSettings: StoreSettings,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    adminUnreadTotal: Int,
    onToggleAdminMode: () -> Unit
) {
    val headerStart = parseHexColorOrNull(storeSettings.headerStartColorHex) ?: Color(0xFF0B5D2B)
    val headerEnd = parseHexColorOrNull(storeSettings.headerEndColorHex) ?: Color(0xFF16A34A)
    val gradient = if (isAdminMode) {
        Brush.horizontalGradient(listOf(Color(0xFF0F3D2E), Color(0xFF14532D), Color(0xFF1E3A8A)))
    } else {
        Brush.horizontalGradient(listOf(headerStart, headerEnd))
    }

    Surface(
        shadowElevation = 4.dp,
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .background(gradient)
            .statusBarsPadding()
            .testTag("full_width_brand_header")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                if (isAdminMode) {
                    Surface(
                        shape = CircleShape,
                        color = Color.White.copy(alpha = 0.18f),
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "এডমিন প্যানেল লোগো",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, Color.White.copy(alpha = 0.55f)),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                            contentDescription = "বাজার করুন লোগো",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isAdminMode) "এডমিন প্যানেল" else storeSettings.brandTitle.ifBlank { "বাজার করুন" },
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isAdminMode) {
                            "লাইভ ম্যানেজমেন্ট ও অটো সিঙ্ক"
                        } else {
                            storeSettings.brandSubtitle.ifBlank { "টাটকা সবজি • ফ্রি হোম ডেলিভারি" }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFDCFCE7),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            if (isAdmin) {
                Surface(
                    onClick = onToggleAdminMode,
                    shape = RoundedCornerShape(50),
                    color = Color.White,
                    modifier = Modifier.testTag("top_panel_switch_button")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        BadgedBox(
                            badge = {
                                if (!isAdminMode && adminUnreadTotal > 0) {
                                    Badge(containerColor = MaterialTheme.colorScheme.secondary) {
                                        Text("$adminUnreadTotal", color = Color.White)
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = if (isAdminMode) Icons.Rounded.Storefront else Icons.Rounded.AdminPanelSettings,
                                contentDescription = "প্যানেল পরিবর্তন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isAdminMode) "কাস্টমার ভিউ" else "Console",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = storeSettings.freeDeliveryBadgeText.ifBlank { "ফ্রি ডেলিভারি" },
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LaunchBrandOverlay(
    visible: Boolean,
    onDismiss: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn() + scaleIn(
            initialScale = 0.94f,
            animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
        ),
        exit = fadeOut()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF071A12),
                            BinanceObsidian,
                            Color(0xFF0A2E1B)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismiss
                )
                .testTag("launch_brand_overlay")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(24.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF102A1E),
                    border = BorderStroke(2.5.dp, BinanceGold),
                    shadowElevation = 14.dp,
                    modifier = Modifier.size(118.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                        contentDescription = "বাজার করুন লোগো",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "বাজার করুন",
                    fontSize = 34.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.5.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = BinanceEmerald.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, BinanceGold.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "টাটকা সবজি • ফ্রি হোম ডেলিভারি",
                        style = MaterialTheme.typography.labelLarge,
                        color = BinanceGold,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}

