package com.example.ui

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.DefaultCatalog
import com.example.data.model.AdminRecord
import com.example.data.model.AppReview
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.ChatMessage
import com.example.data.model.ChatThread
import com.example.data.model.DeliveryArea
import com.example.data.model.MessageType
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.QrLinkItem
import com.example.data.model.SenderRole
import com.example.data.model.StoreNotice
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.resolveReferralCode
import com.example.data.local.LocalCustomerPrefs
import com.example.data.local.LocalStoreConfigCache
import com.example.data.repository.BazarRepository
import com.example.util.AdminAlertJobService
import com.example.util.LoyaltyDiscount
import com.example.util.NotificationHelper
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class InAppAlertBanner(
    val id: String,
    val title: String,
    val body: String,
    val threadId: String? = null
)

enum class AppTab(val labelBn: String) {
    HOME("হোম"),
    CATEGORIES("ক্যাটাগরি"),
    CART("কার্ট"),
    MESSAGES("মেসেজ"),
    ME("আমি")
}

enum class AdminSubTab(val labelBn: String) {
    DASHBOARD("ড্যাশবোর্ড"),
    ORDERS("অর্ডার"),
    CUSTOMERS("গ্রাহক"),
    PRODUCTS("পণ্য"),
    CATEGORIES("ক্যাটাগরি"),
    CONTROLS("কন্ট্রোল"),
    INBOX("মেসেজ")
}

class CartController {
    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    fun addProduct(product: Product) {
        if (!product.inStock) return
        val minQty = product.minQuantity.toInt().coerceAtLeast(1)
        val step = product.stepQuantity.toInt().coerceAtLeast(1)
        _cartItems.update { current ->
            val existing = current.firstOrNull { it.product.id == product.id }
            if (existing != null) {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = it.quantity + step) else it
                }
            } else {
                current + CartItem(product = product, quantity = minQty)
            }
        }
    }

    fun setProductQuantity(product: Product, newQuantity: Int) {
        if (!product.inStock) return
        val minQty = product.minQuantity.toInt().coerceAtLeast(1)
        _cartItems.update { current ->
            val existing = current.firstOrNull { it.product.id == product.id }
            if (newQuantity < minQty) {
                current.filterNot { it.product.id == product.id }
            } else if (existing != null) {
                current.map {
                    if (it.product.id == product.id) it.copy(quantity = newQuantity) else it
                }
            } else {
                current + CartItem(product = product, quantity = newQuantity)
            }
        }
    }

    fun increment(productId: String) {
        _cartItems.update { current ->
            current.map { item ->
                if (item.product.id == productId) {
                    val step = item.product.stepQuantity.toInt().coerceAtLeast(1)
                    item.copy(quantity = item.quantity + step)
                } else item
            }
        }
    }

    fun decrement(productId: String) {
        _cartItems.update { current ->
            current.mapNotNull { item ->
                if (item.product.id == productId) {
                    val minQty = item.product.minQuantity.toInt().coerceAtLeast(1)
                    val step = item.product.stepQuantity.toInt().coerceAtLeast(1)
                    val next = item.quantity - step
                    if (next < minQty) null else item.copy(quantity = next)
                } else item
            }
        }
    }

    fun remove(productId: String) {
        _cartItems.update { current -> current.filterNot { it.product.id == productId } }
    }

    fun clear() {
        _cartItems.value = emptyList()
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class BazarViewModel(
    private val repository: BazarRepository,
    val currentUserId: String,
    val userEmail: String,
    val userDisplayName: String,
    val isEmailVerified: Boolean,
    val cartController: CartController,
    private val initialStoreSettings: StoreSettings = DefaultCatalog.defaultStoreSettings
) : ViewModel() {

    private val _isAdmin = MutableStateFlow(false)
    val isAdmin: StateFlow<Boolean> = _isAdmin.asStateFlow()

    private val _isAdminResolved = MutableStateFlow(false)
    val isAdminResolved: StateFlow<Boolean> = _isAdminResolved.asStateFlow()

    private val _isAdminMode = MutableStateFlow(false)
    val isAdminMode: StateFlow<Boolean> = _isAdminMode.asStateFlow()

    private val _selectedAdminThreadId = MutableStateFlow<String?>(null)
    val selectedAdminThreadId: StateFlow<String?> = _selectedAdminThreadId.asStateFlow()

    private val _alertBanner = MutableStateFlow<InAppAlertBanner?>(null)
    val alertBanner: StateFlow<InAppAlertBanner?> = _alertBanner.asStateFlow()

    private val _customerAlertBanner = MutableStateFlow<InAppAlertBanner?>(null)
    val customerAlertBanner: StateFlow<InAppAlertBanner?> = _customerAlertBanner.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages = _snackbarMessages.asSharedFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private var lastKnownThreadSnapshots = mapOf<String, Long>()
    private var lastKnownOrderIds = setOf<String>()
    private var initialAdminSnapshotLoaded = false
    private var initialAdminOrdersLoaded = false
    private var initialCustomerThreadLoaded = false
    private var lastCustomerReplyTs = 0L

    @Volatile
    private var latestStoreSettings: StoreSettings = initialStoreSettings

    val categoriesState: StateFlow<UiState<List<Category>>> = repository.observeCategories()
        .toUiState({ it.ifEmpty { DefaultCatalog.categories } }, { DefaultCatalog.categories })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val productsState: StateFlow<UiState<List<Product>>> = repository.observeProducts()
        .toUiState({ it.ifEmpty { DefaultCatalog.products } }, { DefaultCatalog.products })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val bannersState: StateFlow<UiState<List<OfferBanner>>> = repository.observeBanners()
        .toUiState({ it.ifEmpty { DefaultCatalog.offerBanners } }, { DefaultCatalog.offerBanners })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val qrLinksState: StateFlow<UiState<List<QrLinkItem>>> = repository.observeQrLinks()
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val storeNoticesState: StateFlow<UiState<List<StoreNotice>>> = repository.observeStoreNotices()
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val latestStoreNotice: StateFlow<StoreNotice?> = storeNoticesState
        .map { state -> (state as? UiState.Success)?.data?.firstOrNull() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), null)

    val storeSettingsState: StateFlow<UiState<StoreSettings>> = repository.observeStoreSettings()
        .onEach { latestStoreSettings = it }
        .map<StoreSettings, UiState<StoreSettings>> { UiState.Success(it) }
        .onStart { emit(UiState.Success(latestStoreSettings)) }
        .catch { error ->
            if (error is CancellationException) throw error
            Log.w(TAG, "StoreSettings stream fallback to local cache", error)
            emit(UiState.Success(latestStoreSettings))
        }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            UiState.Success(initialStoreSettings)
        )

    fun syncStoreConfigCache(appContext: Context, onSettingsUpdated: (StoreSettings) -> Unit = {}) {
        viewModelScope.launch {
            storeSettingsState.collect { state ->
                if (state is UiState.Success) {
                    LocalStoreConfigCache.saveStoreSettings(appContext, state.data)
                    onSettingsUpdated(state.data)
                }
            }
        }
    }

    val userProfileState: StateFlow<UiState<UserProfile?>> = repository.observeUserProfile(currentUserId)
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val productReviewsState: StateFlow<UiState<List<ProductReview>>> = repository.observeProductReviews()
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val appReviewsState: StateFlow<UiState<List<AppReview>>> = repository.observeAppReviews()
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Success(emptyList()))

    val myReferralCountState: StateFlow<Int> = userProfileState
        .flatMapLatest { state ->
            val profile = (state as? UiState.Success)?.data
            val code = resolveReferralCode(currentUserId, profile?.referralCode.orEmpty())
            repository.observeMyReferralsCount(code).catch { emit(0) }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), 0)

    val myOrdersState: StateFlow<UiState<List<Order>>> = repository.observeMyOrders(currentUserId)
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val myThreadState: StateFlow<UiState<ChatThread?>> = repository.observeMyThread(currentUserId)
        .toUiState(transform = { it })
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminOrdersState: StateFlow<UiState<List<Order>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllOrders().toUiState(transform = { it })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminThreadsState: StateFlow<UiState<List<ChatThread>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllThreads().toUiState(transform = { it })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminUsersState: StateFlow<UiState<List<UserProfile>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAllUsers().toUiState(transform = { it })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val adminRecordsState: StateFlow<UiState<List<AdminRecord>>> = _isAdmin
        .flatMapLatest { admin ->
            if (!admin) flowOf(UiState.Success(emptyList()))
            else repository.observeAdmins().toUiState(transform = { it })
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    val activeMessagesState: StateFlow<UiState<List<ChatMessage>>> = _isAdminMode
        .flatMapLatest { adminMode ->
            if (adminMode) {
                _selectedAdminThreadId.flatMapLatest { threadId ->
                    if (threadId.isNullOrBlank()) flowOf(UiState.Success(emptyList()))
                    else repository.observeMessages(threadId).toUiState(transform = { it })
                }
            } else {
                repository.observeMessages(currentUserId).toUiState(transform = { it })
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    init {
        viewModelScope.launch {
            val admin = repository.checkIsAdmin(currentUserId, userEmail, isEmailVerified)
            _isAdmin.value = admin
            _isAdminResolved.value = true
            if (admin) {
                repository.seedDefaultCatalogIfNeeded()
            }
        }
    }

    fun observeAdminNotifications(appContext: Context) {
        viewModelScope.launch {
            isAdminResolved.collect { resolved ->
                if (resolved) {
                    val admin = _isAdmin.value
                    LocalCustomerPrefs.setAdminAlertsEnabled(appContext, admin)
                    if (admin) {
                        AdminAlertJobService.schedule(appContext)
                    } else {
                        AdminAlertJobService.cancel(appContext)
                    }
                }
            }
        }

        viewModelScope.launch {
            adminThreadsState.collect { state ->
                if (_isAdmin.value && state is UiState.Success) {
                    val threads = state.data
                    val maxThreadMs = threads.maxOfOrNull { it.updatedAt?.toDate()?.time ?: 0L } ?: 0L
                    if (maxThreadMs > LocalCustomerPrefs.getLastSeenThreadMs(appContext)) {
                        LocalCustomerPrefs.setLastSeenThreadMs(appContext, maxThreadMs)
                    }
                    val currentTimestamps = threads.associate {
                        it.id to (it.updatedAt?.seconds ?: 0L)
                    }
                    if (!initialAdminSnapshotLoaded) {
                        lastKnownThreadSnapshots = currentTimestamps
                        initialAdminSnapshotLoaded = true
                        val unreadTotal = threads.sumOf { it.unreadByAdmin }
                        if (unreadTotal > 0L) {
                            val top = threads.firstOrNull { it.unreadByAdmin > 0L }
                            if (top != null) {
                                _alertBanner.value = InAppAlertBanner(
                                    id = "${top.id}_${top.updatedAt?.seconds ?: 0L}",
                                    title = "কাস্টমারের নতুন মেসেজ (${top.customerName})",
                                    body = top.lastMessageText,
                                    threadId = top.id
                                )
                            }
                        }
                    } else {
                        threads.forEach { thread ->
                            val prevTs = lastKnownThreadSnapshots[thread.id] ?: 0L
                            val newTs = thread.updatedAt?.seconds ?: 0L
                            if (thread.unreadByAdmin > 0L &&
                                thread.lastSenderRole == SenderRole.CUSTOMER.name &&
                                newTs > prevTs
                            ) {
                                val title = "নতুন মেসেজ: ${thread.customerName}"
                                _alertBanner.value = InAppAlertBanner(
                                    id = "${thread.id}_$newTs",
                                    title = title,
                                    body = thread.lastMessageText,
                                    threadId = thread.id
                                )
                                NotificationHelper.showNotification(
                                    context = appContext,
                                    title = title,
                                    body = thread.lastMessageText,
                                    notificationId = thread.id.hashCode()
                                )
                            }
                        }
                        lastKnownThreadSnapshots = currentTimestamps
                    }
                }
            }
        }

        viewModelScope.launch {
            adminOrdersState.collect { state ->
                if (_isAdmin.value && state is UiState.Success) {
                    val orders = state.data
                    val maxOrderMs = orders.maxOfOrNull { it.createdAt?.toDate()?.time ?: 0L } ?: 0L
                    if (maxOrderMs > LocalCustomerPrefs.getLastSeenOrderMs(appContext)) {
                        LocalCustomerPrefs.setLastSeenOrderMs(appContext, maxOrderMs)
                    }
                    val ids = orders.map { it.id }.toSet()
                    if (!initialAdminOrdersLoaded) {
                        initialAdminOrdersLoaded = true
                    } else {
                        val newOrder = orders.firstOrNull { it.id !in lastKnownOrderIds }
                        if (newOrder != null) {
                            val title = "নতুন অর্ডার: ${newOrder.customerName}"
                            val locPart = newOrder.deliveryArea.ifBlank {
                                newOrder.addressNote.ifBlank { "হোম ডেলিভারি" }
                            }
                            val body = "$locPart • ৳${newOrder.totalAmount.toInt()}"
                            _alertBanner.value = InAppAlertBanner(
                                id = "order_${newOrder.id}",
                                title = title,
                                body = body,
                                threadId = null
                            )
                            NotificationHelper.showNotification(
                                context = appContext,
                                title = title,
                                body = body,
                                notificationId = newOrder.id.hashCode(),
                                playImmediateSound = true
                            )
                        }
                    }
                    lastKnownOrderIds = ids
                }
            }
        }
    }

    fun observeCustomerNotifications(appContext: Context) {
        viewModelScope.launch {
            myThreadState.collect { state ->
                if (!_isAdminMode.value && state is UiState.Success) {
                    val thread = state.data
                    val ts = thread?.updatedAt?.seconds ?: 0L
                    if (!initialCustomerThreadLoaded) {
                        initialCustomerThreadLoaded = true
                        lastCustomerReplyTs = ts
                        if (thread != null &&
                            thread.unreadByCustomer > 0L &&
                            thread.lastSenderRole == SenderRole.ADMIN.name
                        ) {
                            _customerAlertBanner.value = InAppAlertBanner(
                                id = "cust_init_$ts",
                                title = "এডমিন থেকে নতুন রিপ্লাই",
                                body = thread.lastMessageText,
                                threadId = thread.id
                            )
                        }
                    } else {
                        if (thread != null &&
                            thread.unreadByCustomer > 0L &&
                            thread.lastSenderRole == SenderRole.ADMIN.name &&
                            ts > lastCustomerReplyTs
                        ) {
                            val title = "এডমিন থেকে নতুন মেসেজ"
                            _customerAlertBanner.value = InAppAlertBanner(
                                id = "cust_$ts",
                                title = title,
                                body = thread.lastMessageText,
                                threadId = thread.id
                            )
                            NotificationHelper.showNotification(
                                context = appContext,
                                title = title,
                                body = thread.lastMessageText,
                                notificationId = ("cust_" + thread.id).hashCode(),
                                playImmediateSound = true
                            )
                        }
                        lastCustomerReplyTs = ts
                    }
                }
            }
        }
    }

    fun observeCustomerStoreNotices(appContext: Context) {
        viewModelScope.launch {
            var firstLoad = true
            storeNoticesState.collect { state ->
                if (_isAdminMode.value) return@collect
                if (state !is UiState.Success) return@collect
                val latest = state.data.firstOrNull() ?: return@collect
                val lastSeenId = LocalCustomerPrefs.getLastSeenStoreNoticeId(appContext)
                if (firstLoad) {
                    firstLoad = false
                    LocalCustomerPrefs.setLastSeenStoreNoticeId(appContext, latest.id)
                    return@collect
                }
                if (latest.id.isNotBlank() && latest.id != lastSeenId) {
                    LocalCustomerPrefs.setLastSeenStoreNoticeId(appContext, latest.id)
                    val body = latest.message.ifBlank { latest.title }
                    _customerAlertBanner.value = InAppAlertBanner(
                        id = "notice_${latest.id}",
                        title = latest.title.ifBlank { "দোকানের নতুন নোটিশ" },
                        body = body,
                        threadId = null
                    )
                    NotificationHelper.showNotification(
                        context = appContext,
                        title = latest.title.ifBlank { "বাজার করুন নোটিশ" },
                        body = body,
                        notificationId = ("notice_" + latest.id).hashCode(),
                        playImmediateSound = true
                    )
                }
            }
        }
    }

    fun dismissAlertBanner() {
        _alertBanner.value = null
    }

    fun dismissCustomerAlertBanner() {
        _customerAlertBanner.value = null
    }

    fun setAdminMode(enabled: Boolean) {
        if (enabled && !_isAdmin.value) {
            emitSnackbar("অ্যাডমিন অ্যাক্সেস অনুমোদিত নয়")
            return
        }
        _isAdminMode.value = enabled
        if (enabled) {
            viewModelScope.launch {
                repository.seedDefaultCatalogIfNeeded()
            }
        }
    }

    fun selectAdminThread(threadId: String?) {
        _selectedAdminThreadId.value = threadId
        if (!threadId.isNullOrBlank()) {
            viewModelScope.launch {
                repository.markThreadRead(threadId, asAdmin = true)
            }
        }
    }

    fun markCustomerThreadRead() {
        _customerAlertBanner.value = null
        viewModelScope.launch {
            repository.markThreadRead(currentUserId, asAdmin = false)
        }
    }

    fun ensureUserProfileOnLogin(phone: String = "") {
        viewModelScope.launch {
            repository.ensureUserProfileExists(userDisplayName, userEmail, phone)
        }
    }

    fun saveProfile(
        name: String,
        phone: String,
        area: DeliveryArea?,
        addressNote: String,
        gender: String = "",
        dateOfBirth: String = "",
        photoBase64: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveUserProfile(
                name, phone, area?.title.orEmpty(), addressNote,
                gender = gender, dateOfBirth = dateOfBirth, photoBase64 = photoBase64
            )
            _isBusy.value = false
            res.onSuccess { emitSnackbar("প্রোফাইল সফলভাবে সংরক্ষণ হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "প্রোফাইল সংরক্ষণ ব্যর্থ হয়েছে") }
        }
    }

    /**
     * Deletes the signed-in customer's account (Firestore customer doc +
     * Firebase Auth user). The UI must sign out locally and show the guest
     * screen after a successful delete.
     */
    fun deleteCustomerAccount(onDone: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteCustomerAccount()
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("আপনার অ্যাকাউন্ট মুছে ফেলা হয়েছে")
                onDone(true, null)
            }.onFailure {
                val msg = it.localizedMessage ?: "অ্যাকাউন্ট মুছে ফেলা যায়নি"
                emitSnackbar(msg)
                onDone(false, msg)
            }
        }
    }

    fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryArea: DeliveryArea? = null,
        addressNote: String,
        latitude: Double? = null,
        longitude: Double? = null,
        locationAddress: String = "",
        paymentType: String = "COD",
        paymentWallet: String = "",
        paymentNumber: String = "",
        paymentSenderPhone: String = "",
        paymentTransactionId: String = "",
        onSuccess: () -> Unit
    ) {
        val items = cartController.cartItems.value
        if (items.isEmpty()) {
            emitSnackbar("কার্ট খালি! আগে পণ্য যোগ করুন")
            return
        }
        val activeSettings = latestStoreSettings
        val itemsSubtotal = items.sumOf { it.subtotal }.toDouble()
        if (activeSettings.minOrderAmountBdt > 0.0 && itemsSubtotal < activeSettings.minOrderAmountBdt) {
            emitSnackbar("সর্বনিম্ন ৳${activeSettings.minOrderAmountBdt.roundToInt()} টাকার পণ্য অর্ডার করতে হবে")
            return
        }
        val deliveryFee = activeSettings.calculateDeliveryFee(itemsSubtotal)
        val deliveryChargeText = activeSettings.resolveDeliveryChargeText(itemsSubtotal)
        // ছাড় (#২১-গ) — শুধু এই একক অর্ডারের মোটের উপর: প্রতি
        // discountBlockBdt টাকায় discountAmountBdt টাকা ছাড়।
        // আগের অর্ডারের মোট আর গোনা হয় না।
        val loyaltyDiscount = LoyaltyDiscount.discountForOrder(
            itemsSubtotal + deliveryFee,
            enabled = activeSettings.discountEnabled,
            blockBdt = activeSettings.discountBlockBdt,
            amountBdt = activeSettings.discountAmountBdt
        ).toDouble()
        viewModelScope.launch {
            _isBusy.value = true
            repository.saveUserProfile(customerName, customerPhone, deliveryArea?.title.orEmpty(), addressNote)
            val res = repository.placeOrder(
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryArea = deliveryArea,
                addressNote = addressNote,
                cartItems = items,
                latitude = latitude,
                longitude = longitude,
                locationAddress = locationAddress,
                paymentType = paymentType,
                paymentWallet = paymentWallet,
                paymentNumber = paymentNumber,
                paymentSenderPhone = paymentSenderPhone,
                paymentTransactionId = paymentTransactionId,
                deliveryFee = deliveryFee,
                deliveryChargeText = deliveryChargeText,
                loyaltyDiscount = loyaltyDiscount
            )
            _isBusy.value = false
            res.onSuccess {
                cartController.clear()
                val msg = if (paymentType == "PREPAYMENT") {
                    "প্রিপেমেন্ট অর্ডার সফলভাবে সম্পন্ন হয়েছে! TrxID যাচাই করে ডেলিভারি পাঠানো হবে।"
                } else {
                    "অর্ডার সফলভাবে সম্পন্ন হয়েছে! ক্যাশ অন ডেলিভারি।"
                }
                emitSnackbar(msg)
                onSuccess()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "অর্ডার করা যায়নি")
            }
        }
    }

    fun updateOrderStatus(orderId: String, status: OrderStatus) {
        viewModelScope.launch {
            val res = repository.updateOrderStatus(orderId, status)
            res.onSuccess { emitSnackbar("অর্ডার স্ট্যাটাস আপডেট হয়েছে: ${status.labelBn}") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "স্ট্যাটাস আপডেট ব্যর্থ") }
        }
    }

    fun markOrderSeen(orderId: String, seen: Boolean) {
        viewModelScope.launch {
            val res = repository.markOrderSeen(orderId, seen)
            res.onSuccess {
                emitSnackbar(if (seen) "অর্ডারটি Seen হিসেবে মার্ক হয়েছে" else "অর্ডারটি Unseen করা হয়েছে")
            }.onFailure { emitSnackbar(it.localizedMessage ?: "আপডেট ব্যর্থ") }
        }
    }

    fun deleteOrder(orderId: String) {
        viewModelScope.launch {
            val res = repository.deleteOrder(orderId)
            res.onSuccess { emitSnackbar("অর্ডার ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "অর্ডার ডিলিট করা যায়নি") }
        }
    }

    fun createManualOrderByAdmin(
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
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createManualOrderByAdmin(
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryArea = deliveryArea,
                addressNote = addressNote,
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                deliveryFeeAmount = deliveryFeeAmount,
                deliveryChargeText = deliveryChargeText,
                paymentMethod = paymentMethod,
                status = status
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("নতুন ম্যানুয়াল অর্ডার যোগ হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "অর্ডার তৈরি করা যায়নি")
            }
        }
    }

    fun updateOrderByAdmin(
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
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateOrderByAdmin(
                orderId = orderId,
                customerName = customerName,
                customerPhone = customerPhone,
                deliveryArea = deliveryArea,
                addressNote = addressNote,
                itemsSummary = itemsSummary,
                totalAmount = totalAmount,
                deliveryFeeAmount = deliveryFeeAmount,
                deliveryChargeText = deliveryChargeText,
                paymentMethod = paymentMethod,
                status = status
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("অর্ডারের তথ্য আপডেট হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "অর্ডার আপডেট করা যায়নি")
            }
        }
    }

    fun createCustomerByAdmin(
        name: String,
        phone: String,
        email: String,
        deliveryArea: String,
        addressNote: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createCustomerByAdmin(
                name = name,
                phone = phone,
                email = email,
                deliveryArea = deliveryArea,
                addressNote = addressNote
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("নতুন গ্রাহক যোগ হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "গ্রাহক যোগ করা যায়নি")
            }
        }
    }

    fun updateCustomerByAdmin(
        userId: String,
        name: String,
        phone: String,
        email: String,
        addressNote: String,
        deliveryArea: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateCustomerByAdmin(
                userId = userId,
                name = name,
                phone = phone,
                email = email,
                addressNote = addressNote,
                deliveryArea = deliveryArea
            )
            _isBusy.value = false
            res.onSuccess { emitSnackbar("গ্রাহকের তথ্য আপডেট হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "গ্রাহকের তথ্য আপডেট করা যায়নি") }
        }
    }

    fun markCustomerSeen(userId: String, seen: Boolean) {
        viewModelScope.launch {
            val res = repository.markCustomerSeen(userId, seen)
            res.onSuccess {
                emitSnackbar(if (seen) "গ্রাহক Seen হিসেবে মার্ক হয়েছে" else "গ্রাহক Unseen করা হয়েছে")
            }.onFailure { emitSnackbar(it.localizedMessage ?: "আপডেট ব্যর্থ") }
        }
    }

    fun deleteCustomerByAdmin(userId: String) {
        viewModelScope.launch {
            val res = repository.deleteCustomerByAdmin(userId)
            res.onSuccess { emitSnackbar("গ্রাহকের রেকর্ড ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "ডিলিট করা যায়নি") }
        }
    }

    fun addCategory(
        name: String,
        iconKey: String,
        sortOrder: Long,
        parentId: String = "",
        level: Long = 0L,
        iconImageBase64: String = ""
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.addCategory(
                name = name,
                iconKey = iconKey,
                sortOrder = sortOrder,
                parentId = parentId,
                level = level,
                iconImageBase64 = iconImageBase64
            )
            _isBusy.value = false
            res.onSuccess { emitSnackbar("নতুন ক্যাটাগরি যোগ হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "ক্যাটাগরি যোগ করা যায়নি") }
        }
    }

    fun updateCategory(
        categoryId: String,
        name: String,
        iconKey: String,
        parentId: String? = null,
        level: Long? = null,
        iconImageBase64: String? = null
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.updateCategory(
                categoryId = categoryId,
                name = name,
                iconKey = iconKey,
                parentId = parentId,
                level = level,
                iconImageBase64 = iconImageBase64
            )
            _isBusy.value = false
            res.onSuccess { emitSnackbar("ক্যাটাগরি আপডেট হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "ক্যাটাগরি আপডেট করা যায়নি") }
        }
    }

    fun reorderCategory(categoryId: String, sortOrder: Long) {
        viewModelScope.launch {
            val res = repository.updateCategorySortOrder(categoryId, sortOrder)
            res.onFailure { emitSnackbar(it.localizedMessage ?: "ক্রম পরিবর্তন ব্যর্থ") }
        }
    }

    fun deleteCategory(categoryId: String) {
        viewModelScope.launch {
            val res = repository.deleteCategory(categoryId)
            res.onSuccess { emitSnackbar("ক্যাটাগরি ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "ডিলিট করা যায়নি") }
        }
    }

    fun saveProduct(
        existingProductId: String?,
        name: String,
        nameEn: String = "",
        categoryId: String,
        categoryName: String,
        subCategoryId: String = "",
        subCategory: String = "",
        subSubCategoryId: String = "",
        subSubCategory: String = "",
        sortOrder: Long = 0L,
        pricePerBaseUnit: Double,
        unitType: String,
        unitLabel: String,
        displayPriceQuantity: Long = 0L,
        displayPriceUnit: String = "",
        displayPriceLabel: String = "",
        minQuantity: Long,
        stepQuantity: Long,
        minQuantityUnit: String,
        imageKey: String,
        customImageBase64: String?,
        galleryImagesBase64: List<String> = emptyList(),
        description: String,
        descriptionEn: String = "",
        headline: String = "",
        headlineEn: String = "",
        showOnHome: Boolean = true,
        inStock: Boolean,
        offerMinQuantity: Long = 0L,
        offerDiscountAmount: Double = 0.0,
        offerLabel: String = "",
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val oldPrice = (productsState.value as? UiState.Success)?.data
                ?.firstOrNull { it.id == existingProductId }?.pricePerBaseUnit
            val res = repository.saveProduct(
                existingProductId = existingProductId,
                name = name,
                nameEn = nameEn,
                categoryId = categoryId,
                categoryName = categoryName,
                subCategoryId = subCategoryId,
                subCategory = subCategory,
                subSubCategoryId = subSubCategoryId,
                subSubCategory = subSubCategory,
                sortOrder = sortOrder,
                pricePerBaseUnit = pricePerBaseUnit,
                unitType = unitType,
                unitLabel = unitLabel,
                displayPriceQuantity = displayPriceQuantity,
                displayPriceUnit = displayPriceUnit,
                displayPriceLabel = displayPriceLabel,
                minQuantity = minQuantity,
                stepQuantity = stepQuantity,
                minQuantityUnit = minQuantityUnit,
                imageKey = imageKey,
                customImageBase64 = customImageBase64,
                galleryImagesBase64 = galleryImagesBase64,
                description = description,
                descriptionEn = descriptionEn,
                headline = headline,
                headlineEn = headlineEn,
                showOnHome = showOnHome,
                inStock = inStock,
                offerMinQuantity = offerMinQuantity,
                offerDiscountAmount = offerDiscountAmount,
                offerLabel = offerLabel
            )
            _isBusy.value = false
            res.onSuccess {
                val notice = if (existingProductId.isNullOrBlank()) {
                    "নতুন পণ্য এসেছে" to "$name এখন বাজার করুনে পাওয়া যাচ্ছে"
                } else if (oldPrice != null && oldPrice != pricePerBaseUnit) {
                    "দাম পরিবর্তন: $name" to
                        "এখন দাম ৳${pricePerBaseUnit.toInt()} (আগে ৳${oldPrice.toInt()})"
                } else {
                    null
                }
                if (notice != null) {
                    runCatching {
                        repository.saveStoreNotice(
                            title = notice.first,
                            message = notice.second,
                            productId = existingProductId.orEmpty()
                        )
                    }
                }
                emitSnackbar(if (existingProductId == null) "নতুন পণ্য যোগ হয়েছে" else "পণ্যের তথ্য আপডেট হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun reorderProduct(productId: String, sortOrder: Long) {
        viewModelScope.launch {
            val res = repository.updateProductSortOrder(productId, sortOrder)
            res.onFailure { emitSnackbar(it.localizedMessage ?: "পণ্যের ক্রম পরিবর্তন ব্যর্থ") }
        }
    }

    fun deleteProduct(productId: String) {
        viewModelScope.launch {
            val res = repository.deleteProduct(productId)
            res.onSuccess { emitSnackbar("পণ্য মুছে ফেলা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "মুছে ফেলা যায়নি") }
        }
    }

    fun submitProductReview(
        orderId: String,
        productId: String,
        productName: String,
        reviewerName: String,
        rating: Int,
        comment: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitProductReview(
                orderId = orderId,
                productId = productId,
                productName = productName,
                reviewerName = reviewerName,
                rating = rating,
                comment = comment
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("পণ্যের রিভিউ সংরক্ষণ হয়েছে!")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "রিভিউ সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun submitAppReview(
        reviewerName: String,
        rating: Int,
        comment: String,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.submitAppReview(
                reviewerName = reviewerName,
                rating = rating,
                comment = comment
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("বাজার করুন সম্পর্কে আপনার রিভিউ প্রকাশিত হয়েছে!")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "অ্যাপ রিভিউ পাঠানো যায়নি")
            }
        }
    }

    fun deleteProductReview(reviewId: String) {
        viewModelScope.launch {
            val res = repository.deleteProductReview(reviewId)
            res.onSuccess { emitSnackbar("প্রোডাক্ট রিভিউ ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "রিভিউ ডিলিট করা যায়নি") }
        }
    }

    fun deleteAppReview(reviewId: String) {
        viewModelScope.launch {
            val res = repository.deleteAppReview(reviewId)
            res.onSuccess { emitSnackbar("অ্যাপ রিভিউ ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "অ্যাপ রিভিউ ডিলিট করা যায়নি") }
        }
    }

    fun redeemReferralCode(code: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.redeemReferralCode(code)
            _isBusy.value = false
            res.onSuccess { emitSnackbar("রেফারেল কোড সফলভাবে যুক্ত হয়েছে!") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "রেফারেল কোড যুক্ত করা যায়নি") }
        }
    }

    fun seedDefaultCatalog() {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.seedDefaultCatalogIfNeeded()
            _isBusy.value = false
            res.onSuccess { emitSnackbar("ডিফল্ট পণ্য ও ব্যানার সিঙ্ক হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "সিঙ্ক ব্যর্থ হয়েছে") }
        }
    }

    fun saveBanner(
        existingBannerId: String?,
        title: String,
        subtitle: String,
        badgeText: String,
        imageKey: String,
        customImageBase64: String?,
        linkedProductId: String?,
        accentColorKey: String,
        active: Boolean,
        sortOrder: Long,
        onDone: () -> Unit
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveBanner(
                existingBannerId = existingBannerId,
                title = title,
                subtitle = subtitle,
                badgeText = badgeText,
                imageKey = imageKey,
                customImageBase64 = customImageBase64,
                linkedProductId = linkedProductId,
                accentColorKey = accentColorKey,
                active = active,
                sortOrder = sortOrder
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar(if (existingBannerId == null) "নতুন অফার ব্যানার যোগ হয়েছে" else "অফার ব্যানার আপডেট হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "ব্যানার সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun deleteBanner(bannerId: String) {
        viewModelScope.launch {
            val res = repository.deleteBanner(bannerId)
            res.onSuccess { emitSnackbar("ব্যানার মুছে ফেলা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "ব্যানার মুছা যায়নি") }
        }
    }

    // স্টোর নোটিশ (#৩৭) — এডমিনের অ্যাড/এডিট/ডিলিট। রুলসে storeNotices-এর
    // update নিষিদ্ধ (allow update: if false), তাই এডিট = নতুন নোটিশ
    // বানিয়ে তারপর পুরনোটা ডিলিট (আগে বানানো হয়, যাতে ব্যর্থ হলে
    // পুরনো নোটিশ হারিয়ে না যায়)।
    fun saveStoreNoticeByAdmin(title: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveStoreNotice(title = title, message = message)
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar("নতুন নোটিশ যোগ হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "নোটিশ সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun updateStoreNoticeByAdmin(noticeId: String, title: String, message: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            _isBusy.value = true
            val created = repository.saveStoreNotice(title = title, message = message)
            if (created.isSuccess) {
                repository.deleteStoreNotice(noticeId)
                _isBusy.value = false
                emitSnackbar("নোটিশ আপডেট হয়েছে")
                onDone()
            } else {
                _isBusy.value = false
                emitSnackbar(created.exceptionOrNull()?.localizedMessage ?: "নোটিশ আপডেট করা যায়নি")
            }
        }
    }

    fun deleteStoreNoticeByAdmin(noticeId: String) {
        viewModelScope.launch {
            val res = repository.deleteStoreNotice(noticeId)
            res.onSuccess { emitSnackbar("নোটিশ মুছে ফেলা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "নোটিশ মুছা যায়নি") }
        }
    }

    fun saveQrLink(
        existingQrId: String?,
        title: String,
        description: String,
        targetUrl: String,
        customImageBase64: String?,
        placement: String,
        active: Boolean,
        sortOrder: Long,
        onDone: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveQrLink(
                existingQrId = existingQrId,
                title = title,
                description = description,
                targetUrl = targetUrl,
                customImageBase64 = customImageBase64,
                placement = placement,
                active = active,
                sortOrder = sortOrder
            )
            _isBusy.value = false
            res.onSuccess {
                emitSnackbar(if (existingQrId == null) "নতুন QR কোড / লিংক যোগ হয়েছে" else "QR কোড / লিংক আপডেট হয়েছে")
                onDone()
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "QR লিংক সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun deleteQrLink(qrId: String) {
        viewModelScope.launch {
            val res = repository.deleteQrLink(qrId)
            res.onSuccess { emitSnackbar("QR কোড / লিংক মুছে ফেলা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "QR মুছা যায়নি") }
        }
    }

    fun saveStoreSettings(settings: com.example.data.model.StoreSettings) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.saveStoreSettings(settings)
            _isBusy.value = false
            res.onSuccess {
                latestStoreSettings = settings
                emitSnackbar("থিম, SDUI লেআউট, ডেলিভারি নিয়ম ও কন্ট্রোল সাথে সাথে লাইভ আপডেট হয়েছে!")
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "সেটিংস সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun grantAdminAccess(uid: String, email: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.grantAdminAccess(uid, email)
            _isBusy.value = false
            res.onSuccess { emitSnackbar("সহযোগী এডমিন অ্যাক্সেস যোগ হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "এডমিন যোগ করা যায়নি") }
        }
    }

    fun revokeAdminAccess(uid: String) {
        viewModelScope.launch {
            val res = repository.revokeAdminAccess(uid)
            res.onSuccess { emitSnackbar("এডমিন অ্যাক্সেস বাতিল করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "অ্যাক্সেস বাতিল করা যায়নি") }
        }
    }

    fun sendMessage(
        threadId: String,
        customerName: String,
        customerPhone: String,
        senderRole: SenderRole,
        messageType: MessageType,
        text: String,
        mediaBase64: String? = null,
        mediaUri: String? = null,
        mediaName: String? = null
    ) {
        viewModelScope.launch {
            val res = repository.sendMessage(
                threadId = threadId,
                customerName = customerName,
                customerPhone = customerPhone,
                senderRole = senderRole,
                messageType = messageType,
                text = text,
                mediaBase64 = mediaBase64,
                mediaUri = mediaUri,
                mediaName = mediaName
            )
            res.onFailure {
                emitSnackbar(it.localizedMessage ?: "মেসেজ পাঠানো যায়নি")
            }
        }
    }

    fun setThreadSeenStatus(threadId: String, seen: Boolean) {
        viewModelScope.launch {
            val res = repository.setThreadSeenStatus(threadId, seen)
            res.onSuccess {
                emitSnackbar(if (seen) "কথোপকথন Seen করা হয়েছে" else "কথোপকথন Unseen করা হয়েছে")
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "আপডেট ব্যর্থ")
            }
        }
    }

    fun deleteMessage(threadId: String, messageId: String) {
        viewModelScope.launch {
            val res = repository.deleteMessage(threadId, messageId)
            res.onSuccess { emitSnackbar("মেসেজ ডিলিট করা হয়েছে") }
                .onFailure { emitSnackbar(it.localizedMessage ?: "মেসেজ ডিলিট করা যায়নি") }
        }
    }

    fun createOrUpdateThreadByAdmin(
        existingThreadId: String?,
        customerName: String,
        customerPhone: String,
        initialMessageText: String,
        onDone: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.createOrUpdateThreadByAdmin(
                existingThreadId = existingThreadId,
                customerName = customerName,
                customerPhone = customerPhone,
                initialMessageText = initialMessageText
            )
            _isBusy.value = false
            res.onSuccess { tid ->
                emitSnackbar(if (existingThreadId == null) "নতুন মেসেজ থ্রেড তৈরি হয়েছে" else "গ্রাহকের থ্রেড আপডেট হয়েছে")
                onDone(tid)
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "থ্রেড সংরক্ষণ করা যায়নি")
            }
        }
    }

    fun deleteThreadByAdmin(threadId: String) {
        viewModelScope.launch {
            _isBusy.value = true
            val res = repository.deleteThreadByAdmin(threadId)
            _isBusy.value = false
            res.onSuccess {
                if (_selectedAdminThreadId.value == threadId) {
                    _selectedAdminThreadId.value = null
                }
                emitSnackbar("সম্পূর্ণ কথোপকথন ডিলিট করা হয়েছে")
            }.onFailure {
                emitSnackbar(it.localizedMessage ?: "থ্রেড ডিলিট করা যায়নি")
            }
        }
    }

    private fun emitSnackbar(msg: String) {
        _snackbarMessages.tryEmit(msg)
    }

    // v1.4: when a live stream fails (e.g. Firestore free daily quota exhausted
    // -> HTTP 429), show the built-in DefaultCatalog snapshot instead of an
    // error screen, so the product list keeps working. Live data still wins
    // whenever it loads; the fallback only covers the error path (the empty
    // success path already fell back via `transform`).
    private fun <T, R> Flow<T>.toUiState(
        transform: (T) -> R,
        onErrorFallback: (() -> R)? = null
    ): Flow<UiState<R>> =
        this.map<T, UiState<R>> { UiState.Success(transform(it)) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Stream error", rootError)
                if (onErrorFallback != null) {
                    emit(UiState.Success(onErrorFallback()))
                } else {
                    emit(UiState.Error(rootError.localizedMessage ?: "ডেটা লোড করতে সমস্যা হয়েছে"))
                }
            }

    private companion object {
        const val TAG = "BazarViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
