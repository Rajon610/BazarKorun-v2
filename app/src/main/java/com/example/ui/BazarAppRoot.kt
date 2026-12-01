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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ShoppingCart
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChatBubble
import androidx.compose.material.icons.rounded.Close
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
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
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
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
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
import com.example.data.local.LocalCustomerBehaviorStore
import com.example.data.local.LocalCustomerPrefs
import com.example.data.local.LocalStoreConfigCache
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.AdminRecord
import com.example.data.model.AppReview
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.MessageType
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PendingAppReviewDraft
import com.example.data.model.PendingOrderDraft
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.QrLinkItem
import com.example.data.model.RatingSummary
import com.example.data.model.SenderRole
import com.example.data.model.StoreNotice
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.computeProductRatingsMap
import com.example.data.model.sortProducts
import com.example.data.repository.BazarRepository
import com.example.ui.components.CategoryMenuBarStrip
import com.example.ui.components.CategoryMenuDrawerOverlay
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
import com.example.util.CustomerIntentEngine
import com.example.util.MediaHelper
import com.example.util.SduiEngine
import com.example.util.SduiSectionType
import com.example.util.SectionCopyCodec
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOf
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
    var pendingAppReviewDraft by remember { mutableStateOf<PendingAppReviewDraft?>(null) }
    var savedCustomerInfo by remember(context) { mutableStateOf(LocalCustomerPrefs.load(context)) }
    var cachedStoreSettings by remember(context) {
        mutableStateOf(LocalStoreConfigCache.loadStoreSettings(context))
    }
    var hasDismissedLaunchPopupThisSession by rememberSaveable { mutableStateOf(false) }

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
                onStoreSettingsCached = {
                    cachedStoreSettings = it
                    LocalStoreConfigCache.saveStoreSettings(context.applicationContext, it)
                },
                savedCustomerInfo = savedCustomerInfo,
                onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                onClearLocalCustomerInfo = clearLocalCustomerInfo,
                onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                onPendingGuestAppReviewSubmit = { pendingAppReviewDraft = it },
                onAdminSignInRequested = { setPendingAdminLogin(true) },
                onSwitchAdminAccount = switchAdminAccount,
                externalMessage = authSwitchError,
                onClearExternalMessage = { authSwitchError = null },
                hasFinishedSplash = !showLaunchBrand,
                hasDismissedLaunchPopup = hasDismissedLaunchPopupThisSession,
                onDismissLaunchPopup = { hasDismissedLaunchPopupThisSession = true }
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
                    onStoreSettingsCached = {
                        cachedStoreSettings = it
                        LocalStoreConfigCache.saveStoreSettings(context.applicationContext, it)
                    },
                    savedCustomerInfo = savedCustomerInfo,
                    onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                    onClearLocalCustomerInfo = clearLocalCustomerInfo,
                    onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                    onPendingGuestAppReviewSubmit = { pendingAppReviewDraft = it },
                    onAdminSignInRequested = { setPendingAdminLogin(true) },
                    onSwitchAdminAccount = switchAdminAccount,
                    externalMessage = authSwitchError,
                    onClearExternalMessage = { authSwitchError = null },
                    hasFinishedSplash = !showLaunchBrand,
                    hasDismissedLaunchPopup = hasDismissedLaunchPopupThisSession,
                    onDismissLaunchPopup = { hasDismissedLaunchPopupThisSession = true }
                )
            } else {
                key(user.uid) {
                    AuthenticatedBazarShell(
                        user = user,
                        credentialManager = credentialManager,
                        cartController = cartController,
                        initialStoreSettings = cachedStoreSettings,
                        onStoreSettingsCached = { cachedStoreSettings = it },
                        savedCustomerInfo = savedCustomerInfo,
                        onSaveLocalCustomerInfo = saveLocalCustomerInfo,
                        onClearLocalCustomerInfo = clearLocalCustomerInfo,
                        pendingAdminLogin = pendingAdminLogin,
                        pendingOrderDraft = pendingOrderDraft,
                        pendingAppReviewDraft = pendingAppReviewDraft,
                        onClearPendingAdminLogin = { setPendingAdminLogin(false) },
                        onClearPendingOrderDraft = { pendingOrderDraft = null },
                        onClearPendingAppReviewDraft = { pendingAppReviewDraft = null },
                        onPendingGuestOrderSubmit = { pendingOrderDraft = it },
                        onPendingGuestAppReviewSubmit = { pendingAppReviewDraft = it },
                        onAdminSignInRequested = { setPendingAdminLogin(true) },
                        onSwitchAdminAccount = switchAdminAccount,
                        hasFinishedSplash = !showLaunchBrand,
                        hasDismissedLaunchPopup = hasDismissedLaunchPopupThisSession,
                        onDismissLaunchPopup = { hasDismissedLaunchPopupThisSession = true }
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
    onStoreSettingsCached: (StoreSettings) -> Unit,
    savedCustomerInfo: SavedCustomerInfo,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onPendingGuestAppReviewSubmit: (PendingAppReviewDraft) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    externalMessage: String?,
    onClearExternalMessage: () -> Unit,
    hasFinishedSplash: Boolean,
    hasDismissedLaunchPopup: Boolean,
    onDismissLaunchPopup: () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val cartItems by cartController.cartItems.collectAsStateWithLifecycle()

    val publicRepo = remember(context) {
        if (FirebaseApp.getApps(context).isNotEmpty()) {
            val dbId = context.applicationContext.getString(R.string.firestore_database_id)
            BazarRepository(FirebaseFirestore.getInstance(dbId))
        } else null
    }

    val liveCategories by remember(publicRepo) {
        publicRepo?.observeCategories()?.catch { emit(DefaultCatalog.categories) }
            ?: flowOf(DefaultCatalog.categories)
    }.collectAsStateWithLifecycle(initialValue = DefaultCatalog.categories)

    val liveProducts by remember(publicRepo) {
        publicRepo?.observeProducts()?.catch { emit(DefaultCatalog.products) }
            ?: flowOf(DefaultCatalog.products)
    }.collectAsStateWithLifecycle(initialValue = DefaultCatalog.products)

    val liveBanners by remember(publicRepo) {
        publicRepo?.observeBanners()?.catch { emit(DefaultCatalog.offerBanners) }
            ?: flowOf(DefaultCatalog.offerBanners)
    }.collectAsStateWithLifecycle(initialValue = DefaultCatalog.offerBanners)

    val liveQrLinks by remember(publicRepo) {
        publicRepo?.observeQrLinks()?.catch { emit(emptyList()) }
            ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val liveStoreSettings by remember(publicRepo) {
        publicRepo?.observeStoreSettings()?.catch { emit(storeSettings) }
            ?: flowOf(storeSettings)
    }.collectAsStateWithLifecycle(initialValue = storeSettings)

    val liveProductReviews by remember(publicRepo) {
        publicRepo?.observeProductReviews()?.catch { emit(emptyList()) }
            ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    val liveAppReviews by remember(publicRepo) {
        publicRepo?.observeAppReviews()?.catch { emit(emptyList()) }
            ?: flowOf(emptyList())
    }.collectAsStateWithLifecycle(initialValue = emptyList())

    LaunchedEffect(liveStoreSettings) {
        onStoreSettingsCached(liveStoreSettings)
    }

    LaunchedEffect(externalMessage) {
        if (!externalMessage.isNullOrBlank()) {
            snackbarHostState.showSnackbar(externalMessage)
            onClearExternalMessage()
        }
    }

    BazarScaffoldShell(
        behaviorUserKey = "guest",
        categories = liveCategories.ifEmpty { DefaultCatalog.categories },
        products = liveProducts.ifEmpty { DefaultCatalog.products },
        banners = liveBanners.ifEmpty { DefaultCatalog.offerBanners },
        qrLinks = liveQrLinks,
        storeSettings = liveStoreSettings,
        productReviews = liveProductReviews,
        appReviews = liveAppReviews,
        myReferralCount = 0,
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
        latestStoreNotice = null,
        isBusy = false,
        snackbarHostState = snackbarHostState,
        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        onIncrementCart = { cartController.increment(it) },
        onDecrementCart = { cartController.decrement(it) },
        onRemoveCart = { cartController.remove(it) },
        onAddCartProduct = {
            cartController.addProduct(it)
            scope.launch { snackbarHostState.showSnackbar("${it.name} কার্টে যোগ করা হয়েছে") }
        },
        onSetCartQuantity = { prod, qty ->
            cartController.setProductQuantity(prod, qty)
            scope.launch { snackbarHostState.showSnackbar("${prod.name} কার্টে আপডেট হয়েছে") }
        },
        onPlaceOrder = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onCancelOrder = {},
        onSaveProfile = { _, _, _, _ -> },
        onSavePersonalInfo = { _, _, _, _, _ -> },
        onDeleteAccount = {},
        onToggleAdminMode = {},
        onSelectAdminSubTab = {},
        onSeedDefaultCatalog = {},
        onAddCategory = { _, _, _, _, _, _ -> },
        onUpdateCategory = { _, _, _, _, _, _ -> },
        onReorderCategory = { _, _ -> },
        onDeleteCategory = {},
        onSaveProduct = { _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onReorderProduct = { _, _ -> },
        onDeleteProduct = {},
        onUpdateOrderStatus = { _, _ -> },
        onMarkOrderSeen = { _, _ -> },
        onCreateManualOrder = { _, _, _, _, _, _, _, _, _, _, _ -> },
        onUpdateOrderByAdmin = { _, _, _, _, _, _, _, _, _, _, _, _ -> },
        onDeleteOrder = {},
        onCreateCustomer = { _, _, _, _, _, _ -> },
        onUpdateCustomer = { _, _, _, _, _, _ -> },
        onMarkCustomerSeen = { _, _ -> },
        onDeleteCustomer = {},
        onSelectAdminThread = {},
        onSetThreadSeen = { _, _ -> },
        onCreateOrUpdateThread = { _, _, _, _ -> },
        onDeleteThread = {},
        onDeleteMessage = { _, _ -> },
        onSendCustomerMessage = { _, _, _, _, _ -> },
        onSendAdminMessage = { _, _, _, _, _, _, _, _ -> },
        onSaveStoreSettings = { _ -> },
        onSaveBanner = { _, _, _, _, _, _, _, _, _, _, _ -> },
        onDeleteBanner = {},
        onSaveQrLink = { _, _, _, _, _, _, _, _, _ -> },
        onDeleteQrLink = {},
        onGrantAdminAccess = { _, _ -> },
        onRevokeAdminAccess = {},
        onMarkCustomerThreadRead = {},
        onDismissAlertBanner = {},
        onDismissCustomerAlertBanner = {},
        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
        onClearLocalCustomerInfo = onClearLocalCustomerInfo,
        onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
        onPendingGuestAppReviewSubmit = onPendingGuestAppReviewSubmit,
        onSubmitProductReview = { _, _, _, _, _, _, _ -> },
        onSubmitAppReview = { _, _, _, _ -> },
        onDeleteProductReview = {},
        onDeleteAppReview = {},
        onRedeemReferralCode = {},
        onAdminSignInRequested = onAdminSignInRequested,
        onSwitchAdminAccount = onSwitchAdminAccount,
        onOpenAdminControls = {},
        hasFinishedSplash = hasFinishedSplash,
        hasDismissedLaunchPopup = hasDismissedLaunchPopup,
        onDismissLaunchPopup = onDismissLaunchPopup
    )
}

@Composable
private fun AuthenticatedBazarShell(
    user: FirebaseUser,
    credentialManager: CredentialManager,
    cartController: CartController,
    initialStoreSettings: StoreSettings,
    onStoreSettingsCached: (StoreSettings) -> Unit,
    savedCustomerInfo: SavedCustomerInfo,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    pendingAdminLogin: Boolean,
    pendingOrderDraft: PendingOrderDraft?,
    pendingAppReviewDraft: PendingAppReviewDraft?,
    onClearPendingAdminLogin: () -> Unit,
    onClearPendingOrderDraft: () -> Unit,
    onClearPendingAppReviewDraft: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onPendingGuestAppReviewSubmit: (PendingAppReviewDraft) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    hasFinishedSplash: Boolean,
    hasDismissedLaunchPopup: Boolean,
    onDismissLaunchPopup: () -> Unit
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
        viewModel.observeCustomerStoreNotices(context.applicationContext)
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
    LaunchedEffect(user.uid, pendingOrderDraft, pendingAppReviewDraft) {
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
        val reviewDraft = pendingAppReviewDraft
        if (reviewDraft != null) {
            viewModel.submitAppReview(
                reviewerName = reviewDraft.reviewerName,
                rating = reviewDraft.rating,
                comment = reviewDraft.comment,
                onDone = {}
            )
            onClearPendingAppReviewDraft()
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
    val qrLinksState by viewModel.qrLinksState.collectAsStateWithLifecycle()
    val storeSettingsState by viewModel.storeSettingsState.collectAsStateWithLifecycle()
    val profileState by viewModel.userProfileState.collectAsStateWithLifecycle()
    val productReviewsState by viewModel.productReviewsState.collectAsStateWithLifecycle()
    val appReviewsState by viewModel.appReviewsState.collectAsStateWithLifecycle()
    val myReferralCount by viewModel.myReferralCountState.collectAsStateWithLifecycle()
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
    val latestStoreNotice by viewModel.latestStoreNotice.collectAsStateWithLifecycle()
    val storeNoticesState by viewModel.storeNoticesState.collectAsStateWithLifecycle()
    val isBusy by viewModel.isBusy.collectAsStateWithLifecycle()
    val cartItems by cartController.cartItems.collectAsStateWithLifecycle()

    val categories = (categoriesState as? UiState.Success)?.data ?: DefaultCatalog.categories
    val products = (productsState as? UiState.Success)?.data ?: DefaultCatalog.products
    val banners = (bannersState as? UiState.Success)?.data ?: DefaultCatalog.offerBanners
    val qrLinks = (qrLinksState as? UiState.Success)?.data ?: emptyList()
    val storeSettings = (storeSettingsState as? UiState.Success)?.data ?: initialStoreSettings
    val userProfile = (profileState as? UiState.Success)?.data
    val productReviews = (productReviewsState as? UiState.Success)?.data ?: emptyList()
    val appReviews = (appReviewsState as? UiState.Success)?.data ?: emptyList()
    val myOrders = (myOrdersState as? UiState.Success)?.data ?: emptyList()
    val myThread = (myThreadState as? UiState.Success)?.data
    val adminOrders = (adminOrdersState as? UiState.Success)?.data ?: emptyList()
    val adminUsers = (adminUsersState as? UiState.Success)?.data ?: emptyList()
    val adminRecords = (adminRecordsState as? UiState.Success)?.data ?: emptyList()
    val adminThreads = (adminThreadsState as? UiState.Success)?.data ?: emptyList()
    val activeMessages = (activeMessagesState as? UiState.Success)?.data ?: emptyList()
    val storeNotices = (storeNoticesState as? UiState.Success)?.data ?: emptyList()

    var adminSubTab by remember { mutableStateOf(AdminSubTab.DASHBOARD) }
    val scope = rememberCoroutineScope()

    BazarScaffoldShell(
        behaviorUserKey = user.uid,
        categories = categories,
        products = products,
        banners = banners,
        qrLinks = qrLinks,
        storeSettings = storeSettings,
        productReviews = productReviews,
        appReviews = appReviews,
        myReferralCount = myReferralCount,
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
        latestStoreNotice = latestStoreNotice,
        storeNotices = storeNotices,
        isBusy = isBusy,
        snackbarHostState = snackbarHostState,
        onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
        onIncrementCart = { cartController.increment(it) },
        onDecrementCart = { cartController.decrement(it) },
        onRemoveCart = { cartController.remove(it) },
        onAddCartProduct = {
            cartController.addProduct(it)
            scope.launch { snackbarHostState.showSnackbar("${it.name} কার্টে যোগ করা হয়েছে") }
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
        onSavePersonalInfo = { name, phone, gender, dateOfBirth, photoBase64 ->
            viewModel.saveProfile(
                name, phone,
                area = savedCustomerInfo.deliveryArea,
                addressNote = savedCustomerInfo.addressNote,
                gender = gender,
                dateOfBirth = dateOfBirth,
                photoBase64 = photoBase64
            )
        },
        onDeleteAccount = {
            viewModel.deleteCustomerAccount { ok, _ ->
                if (ok) {
                    signOutUser(credentialManager, scope)
                }
            }
        },
        onToggleAdminMode = { viewModel.setAdminMode(it) },
        onSelectAdminSubTab = { adminSubTab = it },
        onSeedDefaultCatalog = { viewModel.seedDefaultCatalog() },
        onAddCategory = { n, i, s, pId, lvl, ic -> viewModel.addCategory(n, i, s, pId, lvl, iconImageBase64 = ic) },
        onUpdateCategory = { id, n, i, pId, lvl, ic -> viewModel.updateCategory(id, n, i, pId, lvl, iconImageBase64 = ic) },
        onReorderCategory = { id, s -> viewModel.reorderCategory(id, s) },
        onDeleteCategory = { viewModel.deleteCategory(it) },
        onSaveProduct = { id, n, nEn, cId, cName, subCatId, subCat, subSubCatId, subSubCat, sortOrd, price, uType, uLabel, dispQty, dispUnit, dispLabel, minQ, stepQ, minUnit, imgK, b64, gallery, desc, descEn, head, headEn, showHome, stock, offerMinQ, offerDisc, offerLbl, onDone ->
            viewModel.saveProduct(
                existingProductId = id,
                name = n,
                nameEn = nEn,
                categoryId = cId,
                categoryName = cName,
                subCategoryId = subCatId,
                subCategory = subCat,
                subSubCategoryId = subSubCatId,
                subSubCategory = subSubCat,
                sortOrder = sortOrd,
                pricePerBaseUnit = price,
                unitType = uType,
                unitLabel = uLabel,
                displayPriceQuantity = dispQty,
                displayPriceUnit = dispUnit,
                displayPriceLabel = dispLabel,
                minQuantity = minQ,
                stepQuantity = stepQ,
                minQuantityUnit = minUnit,
                imageKey = imgK,
                customImageBase64 = b64,
                galleryImagesBase64 = gallery,
                description = desc,
                descriptionEn = descEn,
                headline = head,
                headlineEn = headEn,
                showOnHome = showHome,
                inStock = stock,
                offerMinQuantity = offerMinQ,
                offerDiscountAmount = offerDisc,
                offerLabel = offerLbl,
                onDone = onDone
            )
        },
        onReorderProduct = { id, s -> viewModel.reorderProduct(id, s) },
        onDeleteProduct = { viewModel.deleteProduct(it) },
        onUpdateOrderStatus = { id, st -> viewModel.updateOrderStatus(id, st) },
        onMarkOrderSeen = { id, seen -> viewModel.markOrderSeen(id, seen) },
        onCreateManualOrder = { cName, cPhone, dArea, addrNote, itemsSum, totalAmt, delFee, delText, payMethod, status, onDone ->
            viewModel.createManualOrderByAdmin(
                customerName = cName,
                customerPhone = cPhone,
                deliveryArea = dArea,
                addressNote = addrNote,
                itemsSummary = itemsSum,
                totalAmount = totalAmt,
                deliveryFeeAmount = delFee,
                deliveryChargeText = delText,
                paymentMethod = payMethod,
                status = status,
                onDone = onDone
            )
        },
        onUpdateOrderByAdmin = { oId, cName, cPhone, dArea, addrNote, itemsSum, totalAmt, delFee, delText, payMethod, status, onDone ->
            viewModel.updateOrderByAdmin(
                orderId = oId,
                customerName = cName,
                customerPhone = cPhone,
                deliveryArea = dArea,
                addressNote = addrNote,
                itemsSummary = itemsSum,
                totalAmount = totalAmt,
                deliveryFeeAmount = delFee,
                deliveryChargeText = delText,
                paymentMethod = payMethod,
                status = status,
                onDone = onDone
            )
        },
        onDeleteOrder = { viewModel.deleteOrder(it) },
        onCreateCustomer = { name, phone, email, area, addr, onDone ->
            viewModel.createCustomerByAdmin(name, phone, email, area, addr, onDone)
        },
        onUpdateCustomer = { uid, name, phone, email, addr, area ->
            viewModel.updateCustomerByAdmin(uid, name, phone, email, addr, area)
        },
        onMarkCustomerSeen = { uid, seen -> viewModel.markCustomerSeen(uid, seen) },
        onDeleteCustomer = { viewModel.deleteCustomerByAdmin(it) },
        onSelectAdminThread = { viewModel.selectAdminThread(it) },
        onSetThreadSeen = { tId, seen -> viewModel.setThreadSeenStatus(tId, seen) },
        onCreateOrUpdateThread = { existingId, cName, cPhone, initMsg ->
            viewModel.createOrUpdateThreadByAdmin(existingId, cName, cPhone, initMsg)
        },
        onDeleteThread = { viewModel.deleteThreadByAdmin(it) },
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
        onSaveStoreNotice = { title, message, done -> viewModel.saveStoreNoticeByAdmin(title, message, done) },
        onUpdateStoreNotice = { id, title, message, done -> viewModel.updateStoreNoticeByAdmin(id, title, message, done) },
        onDeleteStoreNotice = { viewModel.deleteStoreNoticeByAdmin(it) },
        onSaveQrLink = { existingId, title, desc, url, b64, placement, active, sortOrd, done ->
            viewModel.saveQrLink(existingId, title, desc, url, b64, placement, active, sortOrd, done)
        },
        onDeleteQrLink = { viewModel.deleteQrLink(it) },
        onGrantAdminAccess = { uid, em -> viewModel.grantAdminAccess(uid, em) },
        onRevokeAdminAccess = { viewModel.revokeAdminAccess(it) },
        onMarkCustomerThreadRead = { viewModel.markCustomerThreadRead() },
        onDismissAlertBanner = { viewModel.dismissAlertBanner() },
        onDismissCustomerAlertBanner = { viewModel.dismissCustomerAlertBanner() },
        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
        onClearLocalCustomerInfo = onClearLocalCustomerInfo,
        onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
        onPendingGuestAppReviewSubmit = onPendingGuestAppReviewSubmit,
        onSubmitProductReview = { ordId, pId, pName, rName, rating, comment, done ->
            viewModel.submitProductReview(ordId, pId, pName, rName, rating, comment, done)
        },
        onSubmitAppReview = { rName, rating, comment, done ->
            viewModel.submitAppReview(rName, rating, comment, done)
        },
        onDeleteProductReview = { viewModel.deleteProductReview(it) },
        onDeleteAppReview = { viewModel.deleteAppReview(it) },
        onRedeemReferralCode = { viewModel.redeemReferralCode(it) },
        onAdminSignInRequested = onAdminSignInRequested,
        onSwitchAdminAccount = onSwitchAdminAccount,
        onOpenAdminControls = {
            viewModel.setAdminMode(true)
            adminSubTab = AdminSubTab.CONTROLS
        },
        hasFinishedSplash = hasFinishedSplash,
        hasDismissedLaunchPopup = hasDismissedLaunchPopup,
        onDismissLaunchPopup = onDismissLaunchPopup
    )
}

@Composable
private fun BazarScaffoldShell(
    behaviorUserKey: String,
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    qrLinks: List<QrLinkItem>,
    storeSettings: StoreSettings,
    productReviews: List<ProductReview>,
    appReviews: List<AppReview>,
    myReferralCount: Int,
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
    latestStoreNotice: StoreNotice?,
    storeNotices: List<StoreNotice> = emptyList(),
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
    onSavePersonalInfo: (String, String, String, String, String?) -> Unit,
    onDeleteAccount: () -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onSelectAdminSubTab: (AdminSubTab) -> Unit,
    onSeedDefaultCatalog: () -> Unit,
    onAddCategory: (String, String, Long, String, Long, String) -> Unit,
    onUpdateCategory: (String, String, String, String?, Long?, String?) -> Unit,
    onReorderCategory: (String, Long) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSaveProduct: (
        String?, String, String, String, String, String, String, String, String, Long,
        Double, String, String, Long, String, String, Long, Long, String,
        String, String?, List<String>, String, String, String, String, Boolean, Boolean, Long, Double, String, () -> Unit
    ) -> Unit,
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
    onSelectAdminThread: (String?) -> Unit,
    onSetThreadSeen: (String, Boolean) -> Unit,
    onCreateOrUpdateThread: (String?, String, String, String) -> Unit,
    onDeleteThread: (String) -> Unit,
    onDeleteMessage: (String, String) -> Unit,
    onSendCustomerMessage: (MessageType, String, String?, String?, String?) -> Unit,
    onSendAdminMessage: (String, String, String, MessageType, String, String?, String?, String?) -> Unit,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (
        String?, String, String, String, String, String?, String?, String, Boolean, Long, () -> Unit
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveStoreNotice: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onUpdateStoreNotice: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteStoreNotice: (String) -> Unit = {},
    onSaveQrLink: (String?, String, String, String, String?, String, Boolean, Long, () -> Unit) -> Unit,
    onDeleteQrLink: (String) -> Unit,
    onGrantAdminAccess: (String, String) -> Unit,
    onRevokeAdminAccess: (String) -> Unit,
    onMarkCustomerThreadRead: () -> Unit,
    onDismissAlertBanner: () -> Unit,
    onDismissCustomerAlertBanner: () -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onPendingGuestAppReviewSubmit: (PendingAppReviewDraft) -> Unit,
    onSubmitProductReview: (String, String, String, String, Int, String, () -> Unit) -> Unit,
    onSubmitAppReview: (String, Int, String, () -> Unit) -> Unit,
    onDeleteProductReview: (String) -> Unit,
    onDeleteAppReview: (String) -> Unit,
    onRedeemReferralCode: (String) -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    onOpenAdminControls: () -> Unit,
    hasFinishedSplash: Boolean,
    hasDismissedLaunchPopup: Boolean,
    onDismissLaunchPopup: () -> Unit
) {
    var currentTab by remember { mutableStateOf(AppTab.HOME) }
    var selectedCategoryId by remember { mutableStateOf<String?>(null) }
    var detailProduct by remember { mutableStateOf<Product?>(null) }
    var isCategoryDrawerOpen by remember { mutableStateOf(false) }

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var githubUpdateInfo by remember { mutableStateOf<AppUpdateInfo?>(null) }
    var updatePromptDismissed by remember { mutableStateOf(false) }
    var forceShowUpdateDialog by remember { mutableStateOf(false) }
    // Version code the customer dismissed with the cross button (persisted
    // in prefs so the same version is not prompted again, even after the
    // app restarts). A newer version still prompts normally.
    var dismissedUpdateVersionCode by remember(context) {
        mutableStateOf(LocalCustomerPrefs.getDismissedUpdateVersionCode(context))
    }
    // Dismisses the update prompt for the current version: hides it for the
    // rest of this session AND remembers the version, so the customer can
    // keep using the app and update later. Updates are never forced — the
    // Firestore forceUpdate flag no longer blocks app use.
    val dismissUpdatePrompt: (AppUpdateInfo) -> Unit = { info ->
        updatePromptDismissed = true
        forceShowUpdateDialog = false
        dismissedUpdateVersionCode = info.latestVersionCode
        LocalCustomerPrefs.setDismissedUpdateVersionCode(context, info.latestVersionCode)
    }

    var behaviorSnapshot by remember(behaviorUserKey) {
        mutableStateOf(LocalCustomerBehaviorStore.loadSnapshot(context, behaviorUserKey))
    }

    val sortedProducts = remember(products, storeSettings.productSortMode) {
        sortProducts(products, storeSettings.productSortMode)
    }
    val productRatings: Map<String, RatingSummary> = remember(productReviews) {
        computeProductRatingsMap(productReviews)
    }
    val sectionCopy = remember(storeSettings.sectionCopyJson) {
        SectionCopyCodec.parseOrDefault(storeSettings.sectionCopyJson)
    }
    val sduiSections = remember(storeSettings.sduiLayoutJson) {
        SduiEngine.parseOrDefault(storeSettings.sduiLayoutJson)
    }
    val personalizedSection = remember(sduiSections) {
        sduiSections.firstOrNull { it.type == SduiSectionType.PERSONALIZED_FOR_YOU }
    }
    val personalizedBundle = remember(
        behaviorSnapshot,
        sortedProducts,
        categories,
        banners,
        myOrders,
        personalizedSection,
        sectionCopy
    ) {
        CustomerIntentEngine.analyze(
            snapshot = behaviorSnapshot,
            products = sortedProducts,
            categories = categories,
            banners = banners,
            myOrders = myOrders,
            customHeadline = personalizedSection?.headline?.takeIf { it.isNotBlank() }
                ?: sectionCopy.personalizedHeadline,
            customDescription = personalizedSection?.description?.takeIf { it.isNotBlank() }
                ?: sectionCopy.personalizedDescription
        )
    }
    val visibleTabs = remember(
        storeSettings.showCategoriesTab,
        storeSettings.showCartTab,
        storeSettings.showMessagesTab
    ) {
        AppTab.entries.filter { tab ->
            when (tab) {
                AppTab.CATEGORIES -> storeSettings.showCategoriesTab
                AppTab.CART -> storeSettings.showCartTab
                AppTab.MESSAGES -> storeSettings.showMessagesTab
                else -> true
            }
        }
    }
    LaunchedEffect(visibleTabs) {
        if (currentTab !in visibleTabs) {
            currentTab = AppTab.HOME
        }
    }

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

    LaunchedEffect(isAdminMode) {
        if (isAdminMode) isCategoryDrawerOpen = false
    }

    if (currentTab != AppTab.HOME && !isAdminMode && !isCategoryDrawerOpen) {
        BackHandler { currentTab = AppTab.HOME }
    }
    if (isAdminMode) {
        BackHandler { onToggleAdminMode(false) }
    }

    val adminUnreadTotal = remember(adminThreads) { adminThreads.sumOf { it.unreadByAdmin }.toInt() }
    val customerUnread = (myThread?.unreadByCustomer ?: 0L).toInt()
    val selectedCategoryName = remember(categories, selectedCategoryId) {
        categories.firstOrNull { it.id == selectedCategoryId }?.name
    }

    BazarKorunTheme(storeSettings = storeSettings) {
        Box(modifier = Modifier.fillMaxSize()) {
            Scaffold(
                contentWindowInsets = WindowInsets.navigationBars,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                floatingActionButton = {
                    // Floating SMS/message button (bottom-right): opens the
                    // Messages tab so the customer can message the shop.
                    // Our own theme/icon — not the reference app's mascot.
                    if (!isAdminMode && AppTab.MESSAGES in visibleTabs) {
                        ExtendedFloatingActionButton(
                            onClick = { currentTab = AppTab.MESSAGES },
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.testTag("floating_message_button"),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.ChatBubble,
                                    contentDescription = null
                                )
                            },
                            text = { Text("মেসেজ", fontWeight = FontWeight.Bold) }
                        )
                    }
                },
                topBar = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        FullWidthBrandHeader(
                            storeSettings = storeSettings,
                            isAdmin = isAdmin,
                            isAdminMode = isAdminMode,
                            adminUnreadTotal = adminUnreadTotal,
                            onToggleAdminMode = { onToggleAdminMode(!isAdminMode) }
                        )
                        if (!isAdminMode) {
                            CategoryMenuBarStrip(
                                menuTitle = sectionCopy.categoriesScreenTitle.ifBlank { "পণ্য তালিকা" },
                                selectedCategoryName = selectedCategoryName,
                                cartCount = cartItems.size,
                                onOpenDrawer = { isCategoryDrawerOpen = true },
                                onOpenCart = {
                                    isCategoryDrawerOpen = false
                                    if (AppTab.CART in visibleTabs) {
                                        currentTab = AppTab.CART
                                    }
                                }
                            )
                        }
                    }
                },
            bottomBar = {
                if (!isAdminMode) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        visibleTabs.forEach { tab ->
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
                            val customLabel = when (tab) {
                                AppTab.HOME -> storeSettings.tabHomeLabel.ifBlank { tab.labelBn }
                                AppTab.CATEGORIES -> storeSettings.tabCategoriesLabel.ifBlank { tab.labelBn }
                                AppTab.CART -> storeSettings.tabCartLabel.ifBlank { tab.labelBn }
                                AppTab.MESSAGES -> storeSettings.tabMessagesLabel.ifBlank { tab.labelBn }
                                AppTab.ME -> storeSettings.tabProfileLabel.ifBlank { tab.labelBn }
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
                                        Icon(icon, contentDescription = customLabel)
                                    }
                                },
                                label = {
                                    Text(
                                        customLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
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
                        qrLinks = qrLinks,
                        storeSettings = storeSettings,
                        orders = adminOrders,
                        users = adminUsers,
                        adminRecords = adminRecords,
                        threads = adminThreads,
                        selectedThreadId = selectedAdminThreadId,
                        messages = activeMessages,
                        productReviews = productReviews,
                        appReviews = appReviews,
                        storeNotices = storeNotices,
                        isBusy = isBusy,
                        onSeedDefaultCatalog = onSeedDefaultCatalog,
                        onAddCategory = onAddCategory,
                        onUpdateCategory = onUpdateCategory,
                        onReorderCategory = onReorderCategory,
                        onDeleteCategory = onDeleteCategory,
                        onSaveProduct = onSaveProduct,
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
                        onSelectThread = onSelectAdminThread,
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
                        onSaveQrLink = onSaveQrLink,
                        onDeleteQrLink = onDeleteQrLink,
                        onGrantAdminAccess = onGrantAdminAccess,
                        onRevokeAdminAccess = onRevokeAdminAccess,
                        onDeleteProductReview = onDeleteProductReview,
                        onDeleteAppReview = onDeleteAppReview,
                        onShowMessage = onShowMessage
                    )
                } else {
                    when (currentTab) {
                        AppTab.HOME -> HomeScreen(
                            categories = categories,
                            products = sortedProducts,
                            banners = banners,
                            storeSettings = storeSettings,
                            cartItems = cartItems,
                            productRatings = productRatings,
                            appReviews = appReviews,
                            sectionCopy = sectionCopy,
                            personalizedBundle = personalizedBundle,
                            qrLinks = qrLinks,
                            latestStoreNotice = latestStoreNotice,
                            isAuthenticated = isAuthenticated,
                            defaultReviewerName = userProfile?.name?.ifBlank { defaultName } ?: savedCustomerInfo.name.ifBlank { defaultName },
                            selectedCategoryId = selectedCategoryId,
                            updateInfo = activeUpdateInfo,
                            onUpdateAppClick = {
                                if (!AppUpdateHelper.openUpdateDownload(context, activeUpdateInfo.downloadUrl)) {
                                    forceShowUpdateDialog = true
                                }
                            },
                            onSelectCategory = { catId ->
                                selectedCategoryId = catId
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordCategoryTap(
                                    context,
                                    behaviorUserKey,
                                    catId
                                )
                            },
                            onProductClick = { prod ->
                                detailProduct = prod
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordProductView(
                                    context,
                                    behaviorUserKey,
                                    prod.id
                                )
                            },
                            onAddProduct = { prod ->
                                onAddCartProduct(prod)
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordAddToCart(
                                    context,
                                    behaviorUserKey,
                                    prod.id
                                )
                            },
                            onIncrement = onIncrementCart,
                            onDecrement = onDecrementCart,
                            onTrackSearch = { query ->
                                if (query.trim().length >= 2) {
                                    behaviorSnapshot = LocalCustomerBehaviorStore.recordSearch(
                                        context,
                                        behaviorUserKey,
                                        query
                                    )
                                }
                            },
                            onTrackCategory = { catId ->
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordCategoryTap(
                                    context,
                                    behaviorUserKey,
                                    catId
                                )
                            },
                            onTrackProductView = { prod ->
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordProductView(
                                    context,
                                    behaviorUserKey,
                                    prod.id
                                )
                            },
                            onSubmitAppReview = onSubmitAppReview,
                            onPendingGuestAppReviewSubmit = onPendingGuestAppReviewSubmit,
                            onShowMessage = onShowMessage
                        )

                        AppTab.CATEGORIES -> CategoriesScreen(
                            categories = categories,
                            products = sortedProducts,
                            sectionCopy = sectionCopy,
                            onCategorySelected = { catId ->
                                selectedCategoryId = catId
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordCategoryTap(
                                    context,
                                    behaviorUserKey,
                                    catId
                                )
                                currentTab = AppTab.HOME
                            },
                            // "সব পণ্য" টাইল (#১৮) — সব ফিল্টার তুলে হোমে সব পণ্য দেখাবে।
                            onSelectAllProducts = {
                                selectedCategoryId = null
                                behaviorSnapshot = LocalCustomerBehaviorStore.recordCategoryTap(
                                    context,
                                    behaviorUserKey,
                                    null
                                )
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
                            productReviews = productReviews,
                            sectionCopy = sectionCopy,
                            qrLinks = qrLinks,
                            isBusy = isBusy,
                            onIncrement = onIncrementCart,
                            onDecrement = onDecrementCart,
                            onRemove = onRemoveCart,
                            onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
                            onPlaceOrder = onPlaceOrder,
                            onPendingGuestOrderSubmit = onPendingGuestOrderSubmit,
                            onCancelOrder = onCancelOrder,
                            onSubmitProductReview = onSubmitProductReview,
                            onAuthSuccess = { onShowMessage("সফলভাবে যাচাই হয়েছে") },
                            onAuthError = onShowMessage,
                            onShowMessage = onShowMessage
                        )

                        AppTab.MESSAGES -> CustomerInboxScreen(
                            isAuthenticated = isAuthenticated,
                            messages = activeMessages,
                            sectionCopy = sectionCopy,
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
                            myOrders = myOrders,
                            myReferralCount = myReferralCount,
                            appReviews = appReviews,
                            sectionCopy = sectionCopy,
                            qrLinks = qrLinks,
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
                            // Personal Info page (items 2–3): save name/phone/
                            // gender/DOB/photo; keep the saved delivery area
                            // and address (edited separately in Address Book).
                            onSavePersonalInfo = onSavePersonalInfo,
                            // Delete Account (item 2): remove the Firestore
                            // customer doc + Firebase user, then sign out
                            // locally so the guest screen shows. If the
                            // delete needs a recent login, the ViewModel
                            // shows the error and nothing is signed out.
                            onDeleteAccount = onDeleteAccount,
                            onOpenMessages = { currentTab = AppTab.MESSAGES },
                            onOpenCartOrders = { currentTab = AppTab.CART },
                            onRedeemReferralCode = onRedeemReferralCode,
                            onSubmitAppReview = onSubmitAppReview,
                            onPendingGuestAppReviewSubmit = onPendingGuestAppReviewSubmit,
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
            val reviewsForProduct = remember(productReviews, activeDetail.id) {
                productReviews.filter { it.productId == activeDetail.id }
            }
            ProductDetailSheet(
                product = activeDetail,
                categories = categories,
                initialCartQty = currentCartQty,
                productReviews = reviewsForProduct,
                ratingSummary = productRatings[activeDetail.id],
                showRatings = storeSettings.showProductRatings,
                onDismiss = { detailProduct = null },
                onAddOrUpdateCart = { qty ->
                    onSetCartQuantity(activeDetail, qty)
                    if (qty > 0) {
                        behaviorSnapshot = LocalCustomerBehaviorStore.recordAddToCart(
                            context,
                            behaviorUserKey,
                            activeDetail.id
                        )
                    }
                }
            )
        }

        // Updates are always optional now: the customer can tap the cross
        // button or "পরে করব" to skip and keep using the app, updating
        // later. The Firestore forceUpdate flag no longer blocks use.
        // A version dismissed once is not prompted again (session + prefs);
        // an explicit "check for update" tap still shows the dialog.
        val shouldShowUpdateDialog = !isAdminMode && activeUpdateInfo.isUpdateAvailable &&
            (forceShowUpdateDialog ||
                (!updatePromptDismissed && activeUpdateInfo.latestVersionCode != dismissedUpdateVersionCode))

        if (shouldShowUpdateDialog) {
            AlertDialog(
                onDismissRequest = { dismissUpdatePrompt(activeUpdateInfo) },
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.SystemUpdate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                },
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "নতুন অ্যাপ আপডেট পাওয়া গেছে!",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { dismissUpdatePrompt(activeUpdateInfo) },
                            modifier = Modifier.testTag("in_app_update_close_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "পরে আপডেট করব",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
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
                            dismissUpdatePrompt(activeUpdateInfo)
                        },
                        modifier = Modifier.testTag("in_app_update_confirm_button")
                    ) {
                        Text("এখনই আপডেট করুন")
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = { dismissUpdatePrompt(activeUpdateInfo) },
                        modifier = Modifier.testTag("in_app_update_later_button")
                    ) {
                        Text("পরে করব")
                    }
                }
            )
        }

        val hasPopupContent = storeSettings.launchPopupTitle.isNotBlank() ||
            storeSettings.launchPopupMessage.isNotBlank() ||
            !storeSettings.launchPopupImageBase64.isNullOrBlank()
        if (hasFinishedSplash && !isAdminMode && !shouldShowUpdateDialog &&
            !hasDismissedLaunchPopup && storeSettings.launchPopupEnabled && hasPopupContent
        ) {
            LaunchAnnouncementPopup(
                settings = storeSettings,
                onDismiss = onDismissLaunchPopup
            )
        }

            CategoryMenuDrawerOverlay(
                visible = isCategoryDrawerOpen && !isAdminMode,
                categories = categories,
                products = sortedProducts,
                selectedCategoryId = selectedCategoryId,
                allCategoriesLabel = storeSettings.allCategoriesChipLabel.ifBlank { "সব পণ্য" },
                brandTitle = storeSettings.brandTitle.ifBlank { "বাজার করুন" },
                onSelectCategory = { catId ->
                    selectedCategoryId = catId
                    behaviorSnapshot = LocalCustomerBehaviorStore.recordCategoryTap(
                        context,
                        behaviorUserKey,
                        catId
                    )
                    currentTab = AppTab.HOME
                },
                onDismiss = { isCategoryDrawerOpen = false }
            )
        }
    }
}

@Composable
private fun LaunchAnnouncementPopup(
    settings: StoreSettings,
    onDismiss: () -> Unit
) {
    val popupBitmap = remember(settings.launchPopupImageBase64) {
        MediaHelper.decodeBase64ToBitmap(settings.launchPopupImageBase64)?.asImageBitmap()
    }
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 14.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 390.dp)
                .heightIn(max = 520.dp)
                .testTag("launch_announcement_popup")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (popupBitmap != null) {
                        Image(
                            bitmap = popupBitmap,
                            contentDescription = settings.launchPopupTitle.ifBlank { "বিশেষ ঘোষণা" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                        )
                    } else {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp)
                            )
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.45f),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                    ) {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "বন্ধ করুন",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(18.dp)
                ) {
                    if (settings.launchPopupTitle.isNotBlank()) {
                        Text(
                            text = settings.launchPopupTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (settings.launchPopupMessage.isNotBlank()) {
                        Text(
                            text = settings.launchPopupMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = settings.launchPopupCtaText.ifBlank { "ঠিক আছে" },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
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
                            storeSettings.brandSubtitle.ifBlank { "টাটকা পণ্য • ফ্রি হোম ডেলিভারি" }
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
                        text = "টাটকা পণ্য • ফ্রি হোম ডেলিভারি",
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

