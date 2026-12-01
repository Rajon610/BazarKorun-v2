package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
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
import com.example.data.model.PrepaymentWallet
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.ProductSortMode
import com.example.data.model.QrLinkItem
import com.example.data.model.SenderRole
import com.example.data.model.StoreNotice
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.resolveReferralCode
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class BazarRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("অপারেশন সম্পন্ন করতে আগে Google দিয়ে লগইন করুন।")
    }

    private fun newCleanId(prefix: String): String {
        val raw = UUID.randomUUID().toString().replace("-", "").take(16)
        return "${prefix}_$raw"
    }

    suspend fun checkIsAdmin(uid: String, email: String?, emailVerified: Boolean): Boolean {
        if (uid.isBlank()) return false
        val normalizedEmail = email?.trim()?.lowercase().orEmpty()
        if (emailVerified && normalizedEmail in BOOTSTRAP_ADMIN_EMAILS) return true
        return try {
            db.collection("admins").document(uid).get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, "admins/$uid")
            false
        }
    }

    fun observeCategories(): Flow<List<Category>> = flow {
        val path = "categories"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Category::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeProducts(): Flow<List<Product>> = flow {
        val path = "products"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Product::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedWith(compareBy<Product> { it.sortOrder }.thenByDescending { it.createdAt?.seconds ?: 0L })
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeBanners(): Flow<List<OfferBanner>> = flow {
        val path = "banners"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        OfferBanner::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeQrLinks(): Flow<List<QrLinkItem>> = flow {
        val path = "qrLinks"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        QrLinkItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.sortOrder }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeStoreNotices(): Flow<List<StoreNotice>> = flow {
        val path = "storeNotices"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        StoreNotice::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    suspend fun saveStoreNotice(
        title: String,
        message: String,
        productId: String = ""
    ): Result<Unit> {
        val docPath = "storeNotices"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(90)
            val cleanMessage = message.trim().take(300)
            require(cleanTitle.isNotEmpty() || cleanMessage.isNotEmpty()) { "নোটিশের লেখা দিন" }
            val noticeId = newCleanId("notice")
            val docRef = db.collection("storeNotices").document(noticeId)
            docRef.set(
                mapOf(
                    "title" to cleanTitle,
                    "message" to cleanMessage,
                    "productId" to productId.trim().take(80),
                    "catalogScope" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    // স্টোর নোটিশ ডিলিট (#৩৭) — এডমিনের জন্য। রুলসে update: false, তাই
    // নোটিশ এডিট = নতুন নোটিশ বানিয়ে পুরনোটা ডিলিট (ViewModel-এ)।
    suspend fun deleteStoreNotice(noticeId: String): Result<Unit> {
        val docPath = "storeNotices/$noticeId"
        return try {
            requireUserId()
            require(noticeId.isNotBlank()) { "Invalid noticeId" }
            db.collection("storeNotices").document(noticeId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    fun observeStoreSettings(): Flow<StoreSettings> = flow {
        val path = "appSettings/store"
        emitAll(
            db.collection("appSettings").document("store")
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            StoreSettings::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        ) ?: DefaultCatalog.defaultStoreSettings
                    } else {
                        DefaultCatalog.defaultStoreSettings
                    }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeProductReviews(): Flow<List<ProductReview>> = flow {
        val path = "productReviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ProductReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAppReviews(): Flow<List<AppReview>> = flow {
        val path = "appReviews"
        emitAll(
            db.collection(path)
                .whereEqualTo("catalogScope", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AppReview::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMyReferralsCount(referralCode: String): Flow<Int> = flow {
        requireUserId()
        val cleanCode = referralCode.trim().uppercase()
        if (cleanCode.length < 4) {
            emit(0)
            return@flow
        }
        val path = "referrals"
        emitAll(
            db.collection(path)
                .whereEqualTo("referrerCode", cleanCode)
                .snapshots()
                .map { it.size() }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAdmins(): Flow<List<AdminRecord>> = flow {
        requireUserId()
        val path = "admins"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        AdminRecord::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeUserProfile(uid: String): Flow<UserProfile?> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Signed-in user mismatch" }
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            UserProfile::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeMyOrders(uid: String): Flow<List<Order>> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Signed-in user mismatch" }
        val path = "orders"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Order::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllOrders(): Flow<List<Order>> = flow {
        requireUserId()
        val path = "orders"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Order::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMyThread(uid: String): Flow<ChatThread?> = flow {
        val currentUid = requireUserId()
        check(currentUid == uid) { "Signed-in user mismatch" }
        val path = "threads/$uid"
        emitAll(
            db.collection("threads").document(uid)
                .snapshots()
                .map { snapshot ->
                    if (snapshot.exists()) {
                        snapshot.toObject(
                            ChatThread::class.java,
                            DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                        )
                    } else null
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.GET, path)
                    throw error
                }
        )
    }

    fun observeAllUsers(): Flow<List<UserProfile>> = flow {
        requireUserId()
        val path = "users"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        UserProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeAllThreads(): Flow<List<ChatThread>> = flow {
        requireUserId()
        val path = "threads"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatThread::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.updatedAt?.seconds ?: 0L }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    fun observeMessages(threadId: String): Flow<List<ChatMessage>> = flow {
        requireUserId()
        val path = "threads/$threadId/messages"
        emitAll(
            db.collection("threads").document(threadId).collection("messages")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        ChatMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedBy { it.createdAt?.seconds ?: Long.MAX_VALUE }
                }
                .catch { error ->
                    logStreamErrorIfAuthenticated(error, OperationType.LIST, path)
                    throw error
                }
        )
    }

    private fun logStreamErrorIfAuthenticated(
        error: Throwable,
        opType: OperationType,
        path: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser != null) {
            handleFirestoreError(exceptionToLog, opType, path)
        }
    }

    suspend fun saveUserProfile(
        name: String,
        phone: String,
        deliveryArea: String,
        addressNote: String,
        gender: String = "",
        dateOfBirth: String = "",
        photoBase64: String? = null
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val email = auth.currentUser?.email ?: ""
            val authPhone = auth.currentUser?.phoneNumber ?: ""
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "আপনার নাম লিখুন" }
            val cleanPhone = phone.trim().ifBlank { authPhone }.take(20)
            val cleanArea = if (deliveryArea in DeliveryArea.entries.map { it.title }) deliveryArea else ""
            val cleanAddress = addressNote.trim().take(200)
            val cleanGender = gender.trim().take(20)
            val cleanDob = dateOfBirth.trim().take(20)
            val cleanPhoto = photoBase64?.trim()?.takeIf { it.isNotEmpty() && it.length <= 200000 }

            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val myCode = resolveReferralCode(uid, existing.getString("referralCode").orEmpty())
            if (existing.exists()) {
                val updatePayload = mutableMapOf<String, Any>(
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "deliveryArea" to cleanArea,
                    "addressNote" to cleanAddress,
                    "gender" to cleanGender,
                    "dateOfBirth" to cleanDob,
                    "referralCode" to myCode,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) {
                    updatePayload["photoBase64"] = cleanPhoto
                } else if (photoBase64 != null) {
                    updatePayload["photoBase64"] = FieldValue.delete()
                }
                docRef.update(updatePayload).await()
            } else {
                val setPayload = mutableMapOf<String, Any>(
                    "userId" to uid,
                    "name" to cleanName,
                    "phone" to cleanPhone,
                    "email" to email.take(100),
                    "deliveryArea" to cleanArea,
                    "addressNote" to cleanAddress,
                    "gender" to cleanGender,
                    "dateOfBirth" to cleanDob,
                    "referralCode" to myCode,
                    "referredByCode" to "",
                    "referralCount" to 0L,
                    "rewardPoints" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanPhoto != null) setPayload["photoBase64"] = cleanPhoto
                docRef.set(setPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    /**
     * Deletes the customer's account: their Firestore customer document and
     * their Firebase Auth user. Firebase requires a recent sign-in for this;
     * when the session is too old the call fails and the UI asks the user to
     * sign in again first. Callers must sign the user out locally afterwards.
     */
    suspend fun deleteCustomerAccount(): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val user = auth.currentUser
                ?: return Result.failure(IllegalStateException("লগইন করা নেই"))
            docPath = "users/$uid"
            runCatching { db.collection("users").document(uid).delete().await() }
            user.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun ensureUserProfileExists(
        displayName: String,
        email: String,
        phone: String = ""
    ): Result<Unit> {
        var docPath = "users/unauthenticated"
        return try {
            val uid = requireUserId()
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            val existing = docRef.get().await()
            val cleanPhone = phone.trim().ifBlank { auth.currentUser?.phoneNumber.orEmpty() }.take(20)
            val myCode = resolveReferralCode(uid, existing.getString("referralCode").orEmpty())
            if (!existing.exists()) {
                val fallbackName = displayName.trim()
                    .ifBlank { email.substringBefore('@').trim() }
                    .ifBlank { cleanPhone }
                    .ifBlank { "কাস্টমার" }
                    .take(60)
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to fallbackName,
                        "phone" to cleanPhone,
                        "email" to email.trim().take(100),
                        "deliveryArea" to "",
                        "addressNote" to "",
                        "referralCode" to myCode,
                        "referredByCode" to "",
                        "referralCount" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val patch = mutableMapOf<String, Any>()
                // সাইন আপের নাম অটো আসবে (#৩৪) — প্রোফাইলে নাম খালি থাকলে
                // Google অ্যাকাউন্টের নাম বসিয়ে দেওয়া হবে, যাতে চেকআউটে
                // নাম-ঠিকানা অটো পূরণ হয়।
                val cleanName = displayName.trim().take(60)
                if (cleanName.isNotBlank() && existing.getString("name").isNullOrBlank()) {
                    patch["name"] = cleanName
                }
                if (cleanPhone.isNotBlank() && existing.getString("phone").isNullOrBlank()) {
                    patch["phone"] = cleanPhone
                }
                if (existing.getString("referralCode").isNullOrBlank()) {
                    patch["referralCode"] = myCode
                }
                if (patch.isNotEmpty()) {
                    patch["updatedAt"] = FieldValue.serverTimestamp()
                    docRef.update(patch).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun seedDefaultCatalogIfNeeded(): Result<Unit> {
        return try {
            requireUserId()
            val existingCats = db.collection("categories")
                .whereEqualTo("catalogScope", "public")
                .get()
                .await()
            val existingProds = db.collection("products")
                .whereEqualTo("catalogScope", "public")
                .get()
                .await()
            val existingBanners = db.collection("banners")
                .whereEqualTo("catalogScope", "public")
                .get()
                .await()
            val existingSettings = db.collection("appSettings").document("store").get().await()

            if (!existingCats.isEmpty && !existingProds.isEmpty && !existingBanners.isEmpty && existingSettings.exists()) {
                return Result.success(Unit)
            }

            val batch = db.batch()
            if (existingCats.isEmpty) {
                DefaultCatalog.categories.forEach { cat ->
                    val ref = db.collection("categories").document(cat.id)
                    batch.set(
                        ref,
                        mapOf(
                            "name" to cat.name,
                            "iconKey" to cat.iconKey,
                            "catalogScope" to "public",
                            "sortOrder" to cat.sortOrder,
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (existingProds.isEmpty) {
                DefaultCatalog.products.forEach { prod ->
                    val ref = db.collection("products").document(prod.id)
                    batch.set(
                        ref,
                        mapOf(
                            "name" to prod.name,
                            "categoryId" to prod.categoryId,
                            "categoryName" to prod.categoryName,
                            "subCategoryId" to prod.subCategoryId,
                            "subCategory" to prod.subCategory,
                            "subSubCategoryId" to prod.subSubCategoryId,
                            "subSubCategory" to prod.subSubCategory,
                            "sortOrder" to prod.sortOrder,
                            "pricePerBaseUnit" to prod.pricePerBaseUnit,
                            "unitType" to prod.unitType,
                            "unitLabel" to prod.unitLabel,
                            "displayPriceQuantity" to prod.displayPriceQuantity,
                            "displayPriceUnit" to prod.displayPriceUnit,
                            "displayPriceLabel" to prod.displayPriceLabel,
                            "minQuantity" to prod.minQuantity,
                            "stepQuantity" to prod.stepQuantity,
                            "minQuantityUnit" to prod.minQuantityUnit,
                            "imageKey" to prod.imageKey,
                            "description" to prod.description,
                            "descriptionEn" to prod.descriptionEn,
                            "headline" to prod.headline,
                            "headlineEn" to prod.headlineEn,
                            "showOnHome" to prod.showOnHome,
                            "inStock" to prod.inStock,
                            "offerMinQuantity" to prod.offerMinQuantity,
                            "offerDiscountAmount" to prod.offerDiscountAmount,
                            "offerLabel" to prod.offerLabel,
                            "catalogScope" to "public",
                            "createdAt" to FieldValue.serverTimestamp(),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
            if (existingBanners.isEmpty) {
                DefaultCatalog.offerBanners.forEach { ban ->
                    val ref = db.collection("banners").document(ban.id)
                    val map = mutableMapOf<String, Any>(
                        "title" to ban.title,
                        "subtitle" to ban.subtitle,
                        "badgeText" to ban.badgeText,
                        "imageKey" to ban.imageKey,
                        "accentColorKey" to ban.accentColorKey,
                        "active" to ban.active,
                        "sortOrder" to ban.sortOrder,
                        "catalogScope" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    if (!ban.linkedProductId.isNullOrBlank()) {
                        map["linkedProductId"] = ban.linkedProductId
                    }
                    batch.set(ref, map)
                }
            }
            if (!existingSettings.exists()) {
                val settingsRef = db.collection("appSettings").document("store")
                val defaults = DefaultCatalog.defaultStoreSettings
                batch.set(
                    settingsRef,
                    mapOf(
                        "shopOpen" to defaults.shopOpen,
                        "announcementText" to defaults.announcementText,
                        "prepaymentNumber" to defaults.prepaymentNumber,
                        "enableCod" to defaults.enableCod,
                        "enableBkash" to defaults.enableBkash,
                        "bkashNumber" to defaults.bkashNumber,
                        "enableNagad" to defaults.enableNagad,
                        "nagadNumber" to defaults.nagadNumber,
                        "enableRocket" to defaults.enableRocket,
                        "rocketNumber" to defaults.rocketNumber,
                        "appDownloadUrl" to defaults.appDownloadUrl,
                        "appDriveDownloadUrl" to defaults.appDriveDownloadUrl,
                        "themePreset" to defaults.themePreset,
                        "darkThemeMode" to defaults.darkThemeMode,
                        "primaryColorHex" to defaults.primaryColorHex,
                        "secondaryColorHex" to defaults.secondaryColorHex,
                        "backgroundColorHex" to defaults.backgroundColorHex,
                        "surfaceColorHex" to defaults.surfaceColorHex,
                        "headerStartColorHex" to defaults.headerStartColorHex,
                        "headerEndColorHex" to defaults.headerEndColorHex,
                        "brandTitle" to defaults.brandTitle,
                        "brandSubtitle" to defaults.brandSubtitle,
                        "freeDeliveryBadgeText" to defaults.freeDeliveryBadgeText,
                        "showSearchBar" to defaults.showSearchBar,
                        "searchPlaceholder" to defaults.searchPlaceholder,
                        "showOfferBanners" to defaults.showOfferBanners,
                        "showNoticeBanner" to defaults.showNoticeBanner,
                        "noticeTitle" to defaults.noticeTitle,
                        "allCategoriesChipLabel" to defaults.allCategoriesChipLabel,
                        "shopClosedMessage" to defaults.shopClosedMessage,
                        "homeProductsTitle" to defaults.homeProductsTitle,
                        "cartTitle" to defaults.cartTitle,
                        "latestVersionCode" to defaults.latestVersionCode,
                        "latestVersionName" to defaults.latestVersionName,
                        "updateReleaseNotes" to defaults.updateReleaseNotes,
                        "forceUpdate" to defaults.forceUpdate,
                        "profileThemeMode" to defaults.profileThemeMode,
                        "profileBgColorHex" to defaults.profileBgColorHex,
                        "profileCardColorHex" to defaults.profileCardColorHex,
                        "profileAccentColorHex" to defaults.profileAccentColorHex,
                        "profileDefaultName" to defaults.profileDefaultName,
                        "profileDefaultSubtitle" to defaults.profileDefaultSubtitle,
                        "profileMenuTitle" to defaults.profileMenuTitle,
                        "profileNoticeBtnLabel" to defaults.profileNoticeBtnLabel,
                        "profileInviteBtnLabel" to defaults.profileInviteBtnLabel,
                        "profileDeliveryCardTitle" to defaults.profileDeliveryCardTitle,
                        "profileDeliveryCardSubtitle" to defaults.profileDeliveryCardSubtitle,
                        "showProfileNoticeBtn" to defaults.showProfileNoticeBtn,
                        "showProfileInviteBtn" to defaults.showProfileInviteBtn,
                        "showProfileUpdateBtn" to defaults.showProfileUpdateBtn,
                        "deliveryFeeBdt" to defaults.deliveryFeeBdt,
                        "freeDeliveryMinOrderBdt" to defaults.freeDeliveryMinOrderBdt,
                        "minOrderAmountBdt" to defaults.minOrderAmountBdt,
                        "sduiLayoutJson" to defaults.sduiLayoutJson,
                        "sectionCopyJson" to defaults.sectionCopyJson,
                        "shopOpenLabel" to defaults.shopOpenLabel,
                        "savedInfoCardTitle" to defaults.savedInfoCardTitle,
                        "logoutButtonLabel" to defaults.logoutButtonLabel,
                        "tabHomeLabel" to defaults.tabHomeLabel,
                        "tabCategoriesLabel" to defaults.tabCategoriesLabel,
                        "tabCartLabel" to defaults.tabCartLabel,
                        "tabMessagesLabel" to defaults.tabMessagesLabel,
                        "tabProfileLabel" to defaults.tabProfileLabel,
                        "productSortMode" to defaults.productSortMode,
                        "showProductRatings" to defaults.showProductRatings,
                        "showAppReviewsSection" to defaults.showAppReviewsSection,
                        "appReviewsSectionTitle" to defaults.appReviewsSectionTitle,
                        "showCategoriesTab" to defaults.showCategoriesTab,
                        "showCartTab" to defaults.showCartTab,
                        "showMessagesTab" to defaults.showMessagesTab,
                        "showCartDeliveryRuleBanner" to defaults.showCartDeliveryRuleBanner,
                        "showProfileOrdersSection" to defaults.showProfileOrdersSection,
                        "showReferralSection" to defaults.showReferralSection,
                        "qrCustomTitle" to defaults.qrCustomTitle,
                        "qrCustomHint" to defaults.qrCustomHint,
                        "socialFacebookUrl" to defaults.socialFacebookUrl,
                        "socialWhatsAppNumber" to defaults.socialWhatsAppNumber,
                        "socialYouTubeUrl" to defaults.socialYouTubeUrl,
                        "socialWebsiteUrl" to defaults.socialWebsiteUrl,
                        "showSocialLinks" to defaults.showSocialLinks,
                        "contactTitle" to defaults.contactTitle,
                        "contactLink" to defaults.contactLink,
                        "contactDescription" to defaults.contactDescription,
                        "showContactSection" to defaults.showContactSection,
                        "downloadSectionTitle" to defaults.downloadSectionTitle,
                        "launchPopupEnabled" to defaults.launchPopupEnabled,
                        "launchPopupTitle" to defaults.launchPopupTitle,
                        "launchPopupMessage" to defaults.launchPopupMessage,
                        "launchPopupCtaText" to defaults.launchPopupCtaText,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "categories_products_seed")
            Result.failure(e)
        }
    }

    suspend fun addCategory(
        name: String,
        iconKey: String,
        sortOrder: Long,
        parentId: String = "",
        level: Long = 0L,
        iconImageBase64: String = ""
    ): Result<String> {
        var docPath = "categories"
        return try {
            requireUserId()
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "ক্যাটাগরির নাম লিখুন" }
            val cleanParent = parentId.trim().take(128)
            val resolvedLevel = if (cleanParent.isBlank()) 0L else level.coerceIn(1L, 2L)
            val catId = newCleanId("cat")
            val docRef = db.collection("categories").document(catId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "name" to cleanName,
                    "iconKey" to iconKey.trim().ifEmpty { "eco" }.take(30),
                    "iconImageBase64" to iconImageBase64.trim().take(200000),
                    "parentId" to cleanParent,
                    "level" to resolvedLevel,
                    "catalogScope" to "public",
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(catId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCategory(
        categoryId: String,
        name: String,
        iconKey: String,
        parentId: String? = null,
        level: Long? = null,
        iconImageBase64: String? = null
    ): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            require(categoryId.isNotBlank()) { "Invalid categoryId" }
            val cleanName = name.trim().take(40)
            require(cleanName.isNotEmpty()) { "ক্যাটাগরির নাম লিখুন" }
            val payload = mutableMapOf<String, Any>(
                "name" to cleanName,
                "iconKey" to iconKey.trim().ifEmpty { "eco" }.take(30),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (iconImageBase64 != null) {
                // null = leave unchanged; blank = remove icon; otherwise set it.
                val cleanIcon = iconImageBase64.trim()
                if (cleanIcon.isNotEmpty() && cleanIcon.length <= 200000) {
                    payload["iconImageBase64"] = cleanIcon
                } else {
                    payload["iconImageBase64"] = FieldValue.delete()
                }
            }
            if (parentId != null) {
                val cleanParent = parentId.trim().take(128).takeIf { it != categoryId }.orEmpty()
                payload["parentId"] = cleanParent
                payload["level"] = if (cleanParent.isBlank()) 0L else (level ?: 1L).coerceIn(1L, 2L)
            }
            db.collection("categories").document(categoryId).update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCategorySortOrder(categoryId: String, sortOrder: Long): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            require(categoryId.isNotBlank()) { "Invalid categoryId" }
            db.collection("categories").document(categoryId).update(
                mapOf(
                    "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCategory(categoryId: String): Result<Unit> {
        val docPath = "categories/$categoryId"
        return try {
            requireUserId()
            require(categoryId.isNotBlank()) { "Invalid categoryId" }
            db.collection("categories").document(categoryId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveProduct(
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
        offerLabel: String = ""
    ): Result<Unit> {
        var docPath = "products"
        return try {
            requireUserId()
            val cleanName = name.trim().take(80)
            require(cleanName.isNotEmpty()) { "পণ্যের নাম লিখুন" }
            require(categoryId.isNotBlank()) { "ক্যাটাগরি নির্বাচন করুন" }
            require(pricePerBaseUnit > 0 && pricePerBaseUnit <= 100000) { "সঠিক দাম লিখুন" }
            val validUnitTypes = setOf("kg", "half_kg", "gram", "piece", "bunch", "dozen", "packet", "liter", "box")
            val validMinUnits = setOf("gram", "kg", "piece", "bunch", "dozen", "packet", "ml", "liter", "box")
            val safeUnitType = unitType.trim().lowercase().takeIf { it in validUnitTypes } ?: "kg"
            val safeMinUnit = minQuantityUnit.trim().lowercase().takeIf { it in validMinUnits } ?: "gram"
            val safeMin = minQuantity.coerceIn(1L, 10000L)
            val safeStep = stepQuantity.coerceIn(1L, 10000L)
            val safeDisplayQty = displayPriceQuantity.coerceIn(0L, 100000L)
            val safeDisplayUnit = if (safeDisplayQty > 0L) displayPriceUnit.trim().lowercase().take(20) else ""
            val safeDisplayLabel = if (safeDisplayQty > 0L) displayPriceLabel.trim().take(40) else ""
            val safeGallery = galleryImagesBase64
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.length <= 210000 }
                .distinct()
                .take(4)
            val hasValidOffer = offerMinQuantity > 0L && offerDiscountAmount > 0.0
            val cleanOfferMin = if (hasValidOffer) offerMinQuantity.coerceIn(1L, 100000L) else null
            val cleanOfferDiscount = if (hasValidOffer) offerDiscountAmount.coerceIn(1.0, 100000.0) else null
            val cleanOfferLabel = if (hasValidOffer) offerLabel.trim().take(80).takeIf { it.isNotEmpty() } else null

            val payload = mutableMapOf<String, Any?>(
                "name" to cleanName,
                "nameEn" to nameEn.trim().take(80),
                "categoryId" to categoryId,
                "categoryName" to categoryName.trim().take(40).ifEmpty { "সবজি" },
                "subCategoryId" to subCategoryId.trim().take(128),
                "subCategory" to subCategory.trim().take(50),
                "subSubCategoryId" to subSubCategoryId.trim().take(128),
                "subSubCategory" to subSubCategory.trim().take(50),
                "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                "pricePerBaseUnit" to pricePerBaseUnit,
                "unitType" to safeUnitType,
                "unitLabel" to unitLabel.trim().take(20).ifEmpty { "কেজি" },
                "displayPriceQuantity" to safeDisplayQty,
                "displayPriceUnit" to safeDisplayUnit,
                "displayPriceLabel" to safeDisplayLabel,
                "minQuantity" to safeMin,
                "stepQuantity" to safeStep,
                "minQuantityUnit" to safeMinUnit,
                "imageKey" to imageKey.take(50).ifEmpty { "veg_roots" },
                "customImageBase64" to customImageBase64?.takeIf { it.length <= 350000 },
                "galleryImagesBase64" to safeGallery,
                "description" to description.trim().take(800),
                "descriptionEn" to descriptionEn.trim().take(800),
                "headline" to headline.trim().take(200),
                "headlineEn" to headlineEn.trim().take(200),
                "showOnHome" to showOnHome,
                "inStock" to inStock,
                "offerMinQuantity" to cleanOfferMin,
                "offerDiscountAmount" to cleanOfferDiscount,
                "offerLabel" to cleanOfferLabel,
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existingProductId.isNullOrBlank()) {
                val prodId = newCleanId("prod")
                val docRef = db.collection("products").document(prodId)
                docPath = docRef.path
                payload["catalogScope"] = "public"
                payload["createdAt"] = FieldValue.serverTimestamp()
                @Suppress("UNCHECKED_CAST")
                docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            } else {
                val docRef = db.collection("products").document(existingProductId)
                docPath = docRef.path
                val updatePayload = payload.filterValues { it != null }.toMutableMap()
                if (customImageBase64 == null) {
                    updatePayload["customImageBase64"] = FieldValue.delete()
                }
                if (!hasValidOffer) {
                    updatePayload["offerMinQuantity"] = FieldValue.delete()
                    updatePayload["offerDiscountAmount"] = FieldValue.delete()
                    updatePayload["offerLabel"] = FieldValue.delete()
                } else if (cleanOfferLabel == null) {
                    updatePayload["offerLabel"] = FieldValue.delete()
                }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updatePayload as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateProductSortOrder(productId: String, sortOrder: Long): Result<Unit> {
        val docPath = "products/$productId"
        return try {
            requireUserId()
            require(productId.isNotBlank()) { "Invalid productId" }
            db.collection("products").document(productId).update(
                mapOf(
                    "sortOrder" to sortOrder.coerceIn(0L, 10000L),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProduct(productId: String): Result<Unit> {
        val docPath = "products/$productId"
        return try {
            requireUserId()
            require(productId.isNotBlank()) { "Invalid productId" }
            db.collection("products").document(productId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun placeOrder(
        customerName: String,
        customerPhone: String,
        deliveryArea: DeliveryArea? = null,
        addressNote: String,
        cartItems: List<CartItem>,
        latitude: Double? = null,
        longitude: Double? = null,
        locationAddress: String = "",
        paymentType: String = "COD",
        paymentWallet: String = "",
        paymentNumber: String = "",
        paymentSenderPhone: String = "",
        paymentTransactionId: String = "",
        deliveryFee: Double = 0.0,
        deliveryChargeText: String = "ফ্রি ডেলিভারি",
        // ছাড় (#২১-গ) — সিঙ্গেল অর্ডারে প্রতি ৫০০ টাকায় ১০ টাকা।
        loyaltyDiscount: Double = 0.0
    ): Result<Unit> {
        var docPath = "orders"
        return try {
            val uid = requireUserId()
            val cleanName = customerName.trim().take(60)
            val cleanPhone = customerPhone.trim().take(20)
            require(cleanName.isNotEmpty()) { "আপনার নাম লিখুন" }
            require(cleanPhone.length >= 5) { "সঠিক মোবাইল নাম্বার দিন" }
            require(cartItems.isNotEmpty()) { "কার্টে কোনো পণ্য নেই" }

            val isPrepay = paymentType == "PREPAYMENT"
            val resolvedWallet = if (isPrepay) PrepaymentWallet.fromRaw(paymentWallet) else null
            val cleanMerchantNumber = if (isPrepay) {
                paymentNumber.trim().take(30).ifEmpty { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER }
            } else ""
            val cleanSenderPhone = if (isPrepay) paymentSenderPhone.trim().take(30) else ""
            val cleanTrxId = if (isPrepay) paymentTransactionId.trim().take(60) else ""
            if (isPrepay) {
                require(cleanTrxId.length >= 4) { "সঠিক Transaction ID (TrxID) লিখুন" }
            }
            val resolvedPaymentMethod = resolvedWallet?.buildPaymentMethodTitle()
                ?: PrepaymentWallet.COD_PAYMENT_METHOD

            val cleanDeliveryFee = deliveryFee.takeIf { !it.isNaN() }?.coerceIn(0.0, 50000.0) ?: 0.0
            val cleanDeliveryText = deliveryChargeText.trim().take(60).ifEmpty {
                if (cleanDeliveryFee <= 0.0) "ফ্রি ডেলিভারি" else "৳${cleanDeliveryFee.toInt()} ডেলিভারি চার্জ"
            }
            val itemsTotal = cartItems.sumOf { it.subtotal }.toDouble()
            val cleanDiscount = loyaltyDiscount.takeIf { !it.isNaN() }
                ?.coerceIn(0.0, itemsTotal) ?: 0.0
            val total = (itemsTotal + cleanDeliveryFee - cleanDiscount)
                .coerceAtMost(500000.0).coerceAtLeast(0.0)
            val summary = cartItems.joinToString(", ") {
                "${it.product.name} (${it.formattedQuantity}) - ৳${it.subtotal}"
            }.take(1500)
            val lineMaps = cartItems.take(50).map {
                mapOf(
                    "productId" to it.product.id,
                    "name" to it.product.name,
                    "quantityText" to it.formattedQuantity,
                    "subtotal" to it.subtotal.toLong()
                )
            }

            val validLat = latitude?.takeIf { it in -90.0..90.0 }
            val validLng = longitude?.takeIf { it in -180.0..180.0 }
            val cleanLocAddress = locationAddress.trim().take(300).takeIf { it.isNotEmpty() }

            val orderId = newCleanId("ord")
            val docRef = db.collection("orders").document(orderId)
            docPath = docRef.path
            val payload = mutableMapOf<String, Any?>(
                "userId" to uid,
                "customerName" to cleanName,
                "customerPhone" to cleanPhone,
                "deliveryArea" to (deliveryArea?.title ?: ""),
                "addressNote" to addressNote.trim().take(200),
                "latitude" to validLat,
                "longitude" to validLng,
                "locationAddress" to cleanLocAddress,
                "paymentMethod" to resolvedPaymentMethod,
                "paymentType" to if (isPrepay) "PREPAYMENT" else "COD",
                "paymentWallet" to (resolvedWallet?.labelBn ?: ""),
                "paymentNumber" to cleanMerchantNumber,
                "paymentSenderPhone" to cleanSenderPhone,
                "paymentTransactionId" to cleanTrxId,
                "deliveryChargeText" to cleanDeliveryText,
                "deliveryFeeAmount" to cleanDeliveryFee,
                "totalAmount" to total,
                "loyaltyDiscount" to cleanDiscount,
                "itemsSummary" to summary,
                "items" to lineMaps,
                "status" to OrderStatus.PENDING.name,
                "seenByAdmin" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            @Suppress("UNCHECKED_CAST")
            docRef.set(payload as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderStatus(orderId: String, status: OrderStatus): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Invalid orderId" }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "status" to status.name,
                    "seenByAdmin" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markOrderSeen(orderId: String, seen: Boolean): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Invalid orderId" }
            db.collection("orders").document(orderId).update(
                mapOf(
                    "seenByAdmin" to seen,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteOrder(orderId: String): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Invalid orderId" }
            db.collection("orders").document(orderId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createManualOrderByAdmin(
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
    ): Result<String> {
        var docPath = "orders"
        return try {
            val adminUid = requireUserId()
            val cleanName = customerName.trim().take(60)
            val cleanPhone = customerPhone.trim().take(20)
            val cleanSummary = itemsSummary.trim().take(1500)
            require(cleanName.isNotEmpty()) { "গ্রাহকের নাম লিখুন" }
            require(cleanPhone.length >= 5) { "সঠিক মোবাইল নাম্বার লিখুন (কমপক্ষে ৫ অক্ষর)" }
            require(cleanSummary.isNotEmpty()) { "পণ্যের বিবরণ লিখুন" }
            require(totalAmount > 0.0 && totalAmount <= 500000.0) { "সঠিক মোট টাকা লিখুন" }

            val cleanArea = deliveryArea.trim().take(80)
            val cleanAddress = addressNote.trim().take(200)
            val cleanFee = deliveryFeeAmount.takeIf { !it.isNaN() }?.coerceIn(0.0, 50000.0) ?: 0.0
            val cleanChargeText = deliveryChargeText.trim().take(60).ifEmpty {
                if (cleanFee <= 0.0) "ফ্রি ডেলিভারি" else "৳${cleanFee.toInt()} ডেলিভারি চার্জ"
            }
            val cleanPayment = paymentMethod.trim().take(100).ifEmpty { PrepaymentWallet.COD_PAYMENT_METHOD }
            val lineMaps = listOf(
                mapOf(
                    "productId" to "manual",
                    "name" to cleanSummary.take(80),
                    "quantityText" to "ম্যানুয়াল অর্ডার",
                    "subtotal" to totalAmount.toLong()
                )
            )
            val orderId = newCleanId("ord")
            val docRef = db.collection("orders").document(orderId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to adminUid,
                    "customerName" to cleanName,
                    "customerPhone" to cleanPhone,
                    "deliveryArea" to cleanArea,
                    "addressNote" to cleanAddress,
                    "paymentMethod" to cleanPayment,
                    "paymentType" to if (cleanPayment.contains("প্রিপেমেন্ট")) "PREPAYMENT" else "COD",
                    "paymentWallet" to "",
                    "deliveryChargeText" to cleanChargeText,
                    "deliveryFeeAmount" to cleanFee,
                    "totalAmount" to totalAmount,
                    "itemsSummary" to cleanSummary,
                    "items" to lineMaps,
                    "status" to status.name,
                    "seenByAdmin" to true,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(orderId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateOrderByAdmin(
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
        status: OrderStatus
    ): Result<Unit> {
        val docPath = "orders/$orderId"
        return try {
            requireUserId()
            require(orderId.isNotBlank()) { "Invalid orderId" }
            val cleanName = customerName.trim().take(60)
            val cleanPhone = customerPhone.trim().take(20)
            val cleanSummary = itemsSummary.trim().take(1500)
            require(cleanName.isNotEmpty()) { "গ্রাহকের নাম লিখুন" }
            require(cleanPhone.length >= 5) { "সঠিক মোবাইল নাম্বার লিখুন" }
            require(cleanSummary.isNotEmpty()) { "পণ্যের বিবরণ লিখুন" }
            require(totalAmount > 0.0 && totalAmount <= 500000.0) { "সঠিক মোট টাকা লিখুন" }

            val cleanFee = deliveryFeeAmount.takeIf { !it.isNaN() }?.coerceIn(0.0, 50000.0) ?: 0.0
            val cleanChargeText = deliveryChargeText.trim().take(60).ifEmpty {
                if (cleanFee <= 0.0) "ফ্রি ডেলিভারি" else "৳${cleanFee.toInt()} ডেলিভারি চার্জ"
            }
            val cleanPayment = paymentMethod.trim().take(100).ifEmpty { PrepaymentWallet.COD_PAYMENT_METHOD }

            val docRef = db.collection("orders").document(orderId)
            val snap = docRef.get().await()
            val existingItems = snap.get("items") as? List<*>
            val payload = mutableMapOf<String, Any>(
                "customerName" to cleanName,
                "customerPhone" to cleanPhone,
                "deliveryArea" to deliveryArea.trim().take(80),
                "addressNote" to addressNote.trim().take(200),
                "paymentMethod" to cleanPayment,
                "deliveryChargeText" to cleanChargeText,
                "deliveryFeeAmount" to cleanFee,
                "totalAmount" to totalAmount,
                "itemsSummary" to cleanSummary,
                "status" to status.name,
                "seenByAdmin" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingItems.isNullOrEmpty()) {
                payload["items"] = listOf(
                    mapOf(
                        "productId" to "manual",
                        "name" to cleanSummary.take(80),
                        "quantityText" to "আপডেট",
                        "subtotal" to totalAmount.toLong()
                    )
                )
            }
            docRef.update(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createCustomerByAdmin(
        name: String,
        phone: String,
        email: String,
        deliveryArea: String,
        addressNote: String
    ): Result<String> {
        var docPath = "users"
        return try {
            requireUserId()
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "গ্রাহকের নাম লিখুন" }
            val uid = newCleanId("cust")
            val docRef = db.collection("users").document(uid)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "name" to cleanName,
                    "phone" to phone.trim().take(20),
                    "email" to email.trim().take(100),
                    "deliveryArea" to deliveryArea.trim().take(80),
                    "addressNote" to addressNote.trim().take(200),
                    "seenByAdmin" to true,
                    "referralCode" to resolveReferralCode(uid),
                    "referredByCode" to "",
                    "referralCount" to 0L,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(uid)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCustomerByAdmin(
        userId: String,
        name: String,
        phone: String,
        email: String,
        addressNote: String,
        deliveryArea: String = ""
    ): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            requireUserId()
            require(userId.isNotBlank()) { "Invalid userId" }
            val cleanName = name.trim().take(60)
            require(cleanName.isNotEmpty()) { "গ্রাহকের নাম লিখুন" }
            db.collection("users").document(userId).update(
                mapOf(
                    "name" to cleanName,
                    "phone" to phone.trim().take(20),
                    "email" to email.trim().take(100),
                    "deliveryArea" to deliveryArea.trim().take(80),
                    "addressNote" to addressNote.trim().take(200),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markCustomerSeen(userId: String, seen: Boolean): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            requireUserId()
            require(userId.isNotBlank()) { "Invalid userId" }
            db.collection("users").document(userId).update(
                mapOf(
                    "seenByAdmin" to seen,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCustomerByAdmin(userId: String): Result<Unit> {
        val docPath = "users/$userId"
        return try {
            requireUserId()
            require(userId.isNotBlank()) { "Invalid userId" }
            db.collection("users").document(userId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun sendMessage(
        threadId: String,
        customerName: String,
        customerPhone: String,
        senderRole: SenderRole,
        messageType: MessageType,
        text: String,
        mediaBase64: String? = null,
        mediaUri: String? = null,
        mediaName: String? = null
    ): Result<Unit> {
        var docPath = "threads/$threadId"
        return try {
            val uid = requireUserId()
            val cleanText = text.trim().take(1000)
            val preview = when (messageType) {
                MessageType.TEXT -> cleanText
                MessageType.IMAGE -> cleanText.ifEmpty { "ছবি পাঠানো হয়েছে" }
                MessageType.VIDEO -> cleanText.ifEmpty { "ভিডিও পাঠানো হয়েছে" }
                MessageType.AUDIO -> cleanText.ifEmpty { "ভয়েস / অডিও মেসেজ" }
            }.take(300)

            val threadRef = db.collection("threads").document(threadId)
            val threadSnapshot = threadRef.get().await()
            val currentUnreadAdmin = (threadSnapshot.getLong("unreadByAdmin") ?: 0L)
            val currentUnreadCustomer = (threadSnapshot.getLong("unreadByCustomer") ?: 0L)

            if (!threadSnapshot.exists()) {
                threadRef.set(
                    mapOf(
                        "userId" to threadId,
                        "customerName" to customerName.trim().take(60).ifEmpty { "কাস্টমার" },
                        "customerPhone" to customerPhone.trim().take(20),
                        "lastMessageText" to preview,
                        "lastMessageType" to messageType.name,
                        "lastSenderRole" to senderRole.name,
                        "unreadByAdmin" to if (senderRole == SenderRole.CUSTOMER) 1L else 0L,
                        "unreadByCustomer" to if (senderRole == SenderRole.ADMIN) 1L else 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                threadRef.update(
                    mapOf(
                        "customerName" to customerName.trim().take(60).ifEmpty {
                            threadSnapshot.getString("customerName") ?: "কাস্টমার"
                        },
                        "customerPhone" to customerPhone.trim().take(20).ifEmpty {
                            threadSnapshot.getString("customerPhone") ?: ""
                        },
                        "lastMessageText" to preview,
                        "lastMessageType" to messageType.name,
                        "lastSenderRole" to senderRole.name,
                        "unreadByAdmin" to if (senderRole == SenderRole.CUSTOMER) (currentUnreadAdmin + 1L).coerceAtMost(9999L) else 0L,
                        "unreadByCustomer" to if (senderRole == SenderRole.ADMIN) (currentUnreadCustomer + 1L).coerceAtMost(9999L) else 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }

            val msgId = newCleanId("msg")
            val msgRef = threadRef.collection("messages").document(msgId)
            docPath = msgRef.path
            val msgPayload = mapOf(
                "threadUserId" to threadId,
                "senderId" to uid,
                "senderRole" to senderRole.name,
                "messageType" to messageType.name,
                "text" to cleanText,
                "mediaBase64" to mediaBase64?.takeIf { it.length <= 450000 },
                "mediaUri" to mediaUri?.takeIf { it.length <= 500 },
                "mediaName" to mediaName?.takeIf { it.length <= 120 },
                "createdAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }
            @Suppress("UNCHECKED_CAST")
            msgRef.set(msgPayload as Map<String, Any>).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun markThreadRead(threadId: String, asAdmin: Boolean): Result<Unit> {
        val docPath = "threads/$threadId"
        return try {
            requireUserId()
            val ref = db.collection("threads").document(threadId)
            if (ref.get().await().exists()) {
                val field = if (asAdmin) "unreadByAdmin" else "unreadByCustomer"
                ref.update(
                    mapOf(
                        field to 0L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun setThreadSeenStatus(threadId: String, seen: Boolean): Result<Unit> {
        val docPath = "threads/$threadId"
        return try {
            requireUserId()
            require(threadId.isNotBlank()) { "Invalid threadId" }
            val ref = db.collection("threads").document(threadId)
            if (ref.get().await().exists()) {
                ref.update(
                    mapOf(
                        "unreadByAdmin" to if (seen) 0L else 1L,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteMessage(threadId: String, messageId: String): Result<Unit> {
        val docPath = "threads/$threadId/messages/$messageId"
        return try {
            requireUserId()
            require(threadId.isNotBlank() && messageId.isNotBlank()) { "Invalid message reference" }
            db.collection("threads").document(threadId)
                .collection("messages").document(messageId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun createOrUpdateThreadByAdmin(
        existingThreadId: String?,
        customerName: String,
        customerPhone: String,
        initialMessageText: String
    ): Result<String> {
        var docPath = "threads"
        return try {
            val adminUid = requireUserId()
            val cleanName = customerName.trim().take(60)
            val cleanPhone = customerPhone.trim().take(20)
            val cleanMsg = initialMessageText.trim().take(1000)
            require(cleanName.isNotEmpty()) { "গ্রাহকের নাম লিখুন" }

            val threadId = existingThreadId?.trim()?.takeIf { it.isNotEmpty() } ?: newCleanId("thr")
            val threadRef = db.collection("threads").document(threadId)
            docPath = threadRef.path
            val snap = threadRef.get().await()

            if (!snap.exists()) {
                val preview = cleanMsg.ifEmpty { "অ্যাডমিন থেকে নতুন কথোপকথন শুরু" }.take(300)
                threadRef.set(
                    mapOf(
                        "userId" to threadId,
                        "customerName" to cleanName,
                        "customerPhone" to cleanPhone,
                        "lastMessageText" to preview,
                        "lastMessageType" to MessageType.TEXT.name,
                        "lastSenderRole" to SenderRole.ADMIN.name,
                        "unreadByAdmin" to 0L,
                        "unreadByCustomer" to if (cleanMsg.isNotEmpty()) 1L else 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                val updates = mutableMapOf<String, Any>(
                    "customerName" to cleanName,
                    "customerPhone" to cleanPhone,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                if (cleanMsg.isNotEmpty()) {
                    val curUnreadCust = snap.getLong("unreadByCustomer") ?: 0L
                    updates["lastMessageText"] = cleanMsg.take(300)
                    updates["lastMessageType"] = MessageType.TEXT.name
                    updates["lastSenderRole"] = SenderRole.ADMIN.name
                    updates["unreadByAdmin"] = 0L
                    updates["unreadByCustomer"] = (curUnreadCust + 1L).coerceAtMost(9999L)
                }
                threadRef.update(updates).await()
            }

            if (cleanMsg.isNotEmpty()) {
                val msgRef = threadRef.collection("messages").document(newCleanId("msg"))
                msgRef.set(
                    mapOf(
                        "threadUserId" to threadId,
                        "senderId" to adminUid,
                        "senderRole" to SenderRole.ADMIN.name,
                        "messageType" to MessageType.TEXT.name,
                        "text" to cleanMsg,
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(threadId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteThreadByAdmin(threadId: String): Result<Unit> {
        val docPath = "threads/$threadId"
        return try {
            requireUserId()
            require(threadId.isNotBlank()) { "Invalid threadId" }
            val threadRef = db.collection("threads").document(threadId)
            val msgs = threadRef.collection("messages").get().await()
            msgs.documents.chunked(400).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it.reference) }
                batch.commit().await()
            }
            threadRef.delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveBanner(
        existingBannerId: String?,
        title: String,
        subtitle: String,
        badgeText: String,
        imageKey: String,
        customImageBase64: String?,
        linkedProductId: String?,
        accentColorKey: String,
        active: Boolean,
        sortOrder: Long
    ): Result<Unit> {
        var docPath = "banners"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(80)
            val cleanSubtitle = subtitle.trim().take(160)
            val cleanBadge = badgeText.trim().take(50).ifEmpty { "স্পেশাল অফার" }
            require(cleanTitle.isNotEmpty()) { "ব্যানারের শিরোনাম লিখুন" }
            require(cleanSubtitle.isNotEmpty()) { "ব্যানারের বিবরণ লিখুন" }
            val cleanAccent = if (accentColorKey in listOf("emerald", "mango", "crimson", "teal")) {
                accentColorKey
            } else "emerald"
            val cleanLinked = linkedProductId?.trim()?.take(128)?.takeIf { it.isNotEmpty() }

            val payload = mutableMapOf<String, Any?>(
                "title" to cleanTitle,
                "subtitle" to cleanSubtitle,
                "badgeText" to cleanBadge,
                "imageKey" to imageKey.trim().take(50).ifEmpty { "hero_veggies" },
                "customImageBase64" to customImageBase64?.takeIf { it.length <= 350000 },
                "linkedProductId" to cleanLinked,
                "accentColorKey" to cleanAccent,
                "active" to active,
                "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (existingBannerId.isNullOrBlank()) {
                val banId = newCleanId("ban")
                val docRef = db.collection("banners").document(banId)
                docPath = docRef.path
                payload["catalogScope"] = "public"
                payload["createdAt"] = FieldValue.serverTimestamp()
                @Suppress("UNCHECKED_CAST")
                docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            } else {
                val docRef = db.collection("banners").document(existingBannerId)
                docPath = docRef.path
                val updatePayload = payload.filterValues { it != null }.toMutableMap()
                if (customImageBase64 == null) {
                    updatePayload["customImageBase64"] = FieldValue.delete()
                }
                if (cleanLinked == null) {
                    updatePayload["linkedProductId"] = FieldValue.delete()
                }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updatePayload as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteBanner(bannerId: String): Result<Unit> {
        val docPath = "banners/$bannerId"
        return try {
            requireUserId()
            require(bannerId.isNotBlank()) { "Invalid bannerId" }
            db.collection("banners").document(bannerId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveQrLink(
        existingQrId: String?,
        title: String,
        description: String,
        targetUrl: String,
        customImageBase64: String?,
        placement: String,
        active: Boolean,
        sortOrder: Long
    ): Result<Unit> {
        var docPath = "qrLinks"
        return try {
            requireUserId()
            val cleanTitle = title.trim().take(80)
            require(cleanTitle.isNotEmpty()) { "QR / লিংকের নাম লিখুন" }
            val cleanDesc = description.trim().take(240)
            val cleanUrl = targetUrl.trim().take(500)
            val cleanImg = customImageBase64?.trim()?.takeIf { it.isNotEmpty() && it.length <= 250000 }
            require(cleanUrl.isNotEmpty() || cleanImg != null) { "URL লিংক লিখুন অথবা QR ছবি আপলোড করুন" }
            val cleanPlacement = placement.trim().lowercase()
                .takeIf { it in listOf("all", "home", "profile", "payment") } ?: "all"

            val payload = mutableMapOf<String, Any?>(
                "title" to cleanTitle,
                "description" to cleanDesc,
                "targetUrl" to cleanUrl,
                "customImageBase64" to cleanImg,
                "placement" to cleanPlacement,
                "active" to active,
                "sortOrder" to sortOrder.coerceIn(0L, 1000L),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (existingQrId.isNullOrBlank()) {
                val qrId = newCleanId("qr")
                val docRef = db.collection("qrLinks").document(qrId)
                docPath = docRef.path
                payload["catalogScope"] = "public"
                payload["createdAt"] = FieldValue.serverTimestamp()
                @Suppress("UNCHECKED_CAST")
                docRef.set(payload.filterValues { it != null } as Map<String, Any>).await()
            } else {
                val docRef = db.collection("qrLinks").document(existingQrId)
                docPath = docRef.path
                val updatePayload = payload.filterValues { it != null }.toMutableMap()
                if (cleanImg == null) {
                    updatePayload["customImageBase64"] = FieldValue.delete()
                }
                @Suppress("UNCHECKED_CAST")
                docRef.update(updatePayload as Map<String, Any>).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteQrLink(qrId: String): Result<Unit> {
        val docPath = "qrLinks/$qrId"
        return try {
            requireUserId()
            require(qrId.isNotBlank()) { "Invalid qrId" }
            db.collection("qrLinks").document(qrId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun saveStoreSettings(settings: StoreSettings): Result<Unit> {
        val docRef = db.collection("appSettings").document("store")
        val docPath = docRef.path
        return try {
            requireUserId()
            val preset = com.example.data.model.AppThemePreset.fromKey(settings.themePreset)
            val fallbackNumber = settings.prepaymentNumber.trim().take(30)
                .ifEmpty { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER }
            val darkMode = settings.darkThemeMode.trim().lowercase()
                .takeIf { it in listOf("system", "light", "dark") } ?: "system"
            val profileMode = settings.profileThemeMode.trim().lowercase()
                .takeIf { it in listOf("follow_app", "light", "dark", "custom") } ?: "follow_app"
            val payload = mapOf(
                "shopOpen" to settings.shopOpen,
                "announcementText" to settings.announcementText.trim().take(300),
                "prepaymentNumber" to fallbackNumber,
                "enableCod" to settings.enableCod,
                "enableBkash" to settings.enableBkash,
                "bkashNumber" to settings.bkashNumber.trim().take(30).ifEmpty { fallbackNumber },
                "enableNagad" to settings.enableNagad,
                "nagadNumber" to settings.nagadNumber.trim().take(30).ifEmpty { fallbackNumber },
                "enableRocket" to settings.enableRocket,
                "rocketNumber" to settings.rocketNumber.trim().take(30).ifEmpty { fallbackNumber },
                "appDownloadUrl" to settings.appDownloadUrl.trim().take(500),
                "appDriveDownloadUrl" to settings.appDriveDownloadUrl.trim().take(500),
                "themePreset" to preset.key,
                "darkThemeMode" to darkMode,
                "primaryColorHex" to com.example.data.model.sanitizeHexColor(settings.primaryColorHex, preset.primaryHex),
                "secondaryColorHex" to com.example.data.model.sanitizeHexColor(settings.secondaryColorHex, preset.secondaryHex),
                "backgroundColorHex" to com.example.data.model.sanitizeHexColor(settings.backgroundColorHex, preset.backgroundLightHex),
                "surfaceColorHex" to com.example.data.model.sanitizeHexColor(settings.surfaceColorHex, preset.surfaceLightHex),
                "headerStartColorHex" to com.example.data.model.sanitizeHexColor(settings.headerStartColorHex, preset.headerStartHex),
                "headerEndColorHex" to com.example.data.model.sanitizeHexColor(settings.headerEndColorHex, preset.headerEndHex),
                "brandTitle" to settings.brandTitle.trim().take(60).ifEmpty { "বাজার করুন" },
                "brandSubtitle" to settings.brandSubtitle.trim().take(100),
                "freeDeliveryBadgeText" to settings.freeDeliveryBadgeText.trim().take(40).ifEmpty { "ফ্রি ডেলিভারি" },
                "showSearchBar" to settings.showSearchBar,
                "searchPlaceholder" to settings.searchPlaceholder.trim().take(120)
                    .ifEmpty { "পণ্যের নাম লিখে খুঁজুন (যেমন: আলু, টমেটো, শাক)..." },
                "showOfferBanners" to settings.showOfferBanners,
                "showNoticeBanner" to settings.showNoticeBanner,
                "noticeTitle" to settings.noticeTitle.trim().take(80).ifEmpty { "দোকানের নোটিশ ও ডেলিভারি তথ্য" },
                "allCategoriesChipLabel" to settings.allCategoriesChipLabel.trim().take(40).ifEmpty { "সব পণ্য" },
                "shopClosedMessage" to settings.shopClosedMessage.trim().take(200)
                    .ifEmpty { "দোকান সাময়িকভাবে বন্ধ আছে — শীঘ্রই ডেলিভারি শুরু হবে" },
                "homeProductsTitle" to settings.homeProductsTitle.trim().take(60),
                "cartTitle" to settings.cartTitle.trim().take(60).ifEmpty { "আমার বাজারের কার্ট" },
                "latestVersionCode" to settings.latestVersionCode.coerceIn(1L, 1000000L),
                "latestVersionName" to settings.latestVersionName.trim().take(30).ifEmpty { "1.0" },
                "updateReleaseNotes" to settings.updateReleaseNotes.trim().take(500),
                "forceUpdate" to settings.forceUpdate,
                "profileThemeMode" to profileMode,
                "profileBgColorHex" to com.example.data.model.sanitizeHexColor(settings.profileBgColorHex, "#F4F9F5"),
                "profileCardColorHex" to com.example.data.model.sanitizeHexColor(settings.profileCardColorHex, "#FFFFFF"),
                "profileAccentColorHex" to com.example.data.model.sanitizeHexColor(settings.profileAccentColorHex, preset.primaryHex),
                "profileDefaultName" to settings.profileDefaultName.trim().take(60).ifEmpty { "সম্মানিত ক্রেতা" },
                "profileDefaultSubtitle" to settings.profileDefaultSubtitle.trim().take(100)
                    .ifEmpty { "বাজার করুন মেম্বার • ফ্রি হোম ডেলিভারি" },
                "profileMenuTitle" to settings.profileMenuTitle.trim().take(60).ifEmpty { "মেনু ও সেটিংস" },
                "profileNoticeBtnLabel" to settings.profileNoticeBtnLabel.trim().take(80)
                    .ifEmpty { "দোকানের ঘোষণা ও ফ্রি ডেলিভারি নোটিশ" },
                "profileInviteBtnLabel" to settings.profileInviteBtnLabel.trim().take(80)
                    .ifEmpty { "বন্ধুদের ইনভাইট করুন" },
                "profileDeliveryCardTitle" to settings.profileDeliveryCardTitle.trim().take(80)
                    .ifEmpty { "আমার ডেলিভারি তথ্য" },
                "profileDeliveryCardSubtitle" to settings.profileDeliveryCardSubtitle.trim().take(220)
                    .ifEmpty { "সাইন আপ ছাড়াই এখানে আপনার নাম, মোবাইল ও লোকেশন সংরক্ষণ করুন—অর্ডারের সময় স্বয়ংক্রিয়ভাবে পূরণ হবে।" },
                "showProfileNoticeBtn" to settings.showProfileNoticeBtn,
                "showProfileInviteBtn" to settings.showProfileInviteBtn,
                "showProfileUpdateBtn" to settings.showProfileUpdateBtn,
                "deliveryFeeBdt" to (settings.deliveryFeeBdt.takeIf { !it.isNaN() }?.coerceIn(0.0, 50000.0) ?: 0.0),
                "freeDeliveryMinOrderBdt" to (settings.freeDeliveryMinOrderBdt.takeIf { !it.isNaN() }?.coerceIn(0.0, 500000.0) ?: 0.0),
                "minOrderAmountBdt" to (settings.minOrderAmountBdt.takeIf { !it.isNaN() }?.coerceIn(0.0, 500000.0) ?: 0.0),
                "discountEnabled" to settings.discountEnabled,
                "discountBlockBdt" to settings.discountBlockBdt.coerceIn(100L, 100000L),
                "discountAmountBdt" to settings.discountAmountBdt.coerceIn(0L, 100000L),
                "sduiLayoutJson" to settings.sduiLayoutJson.trim().take(16000),
                "sectionCopyJson" to settings.sectionCopyJson.trim().take(8000),
                "shopOpenLabel" to settings.shopOpenLabel.trim().take(80).ifEmpty { "ডেলিভারি সার্ভিস চালু আছে" },
                "savedInfoCardTitle" to settings.savedInfoCardTitle.trim().take(80).ifEmpty { "সংরক্ষিত কাস্টমার তথ্য" },
                "logoutButtonLabel" to settings.logoutButtonLabel.trim().take(60).ifEmpty { "Logout (লগ আউট)" },
                "tabHomeLabel" to settings.tabHomeLabel.trim().take(24).ifEmpty { "হোম" },
                "tabCategoriesLabel" to settings.tabCategoriesLabel.trim().take(24).ifEmpty { "ক্যাটাগরি" },
                "tabCartLabel" to settings.tabCartLabel.trim().take(24).ifEmpty { "কার্ট" },
                "tabMessagesLabel" to settings.tabMessagesLabel.trim().take(24).ifEmpty { "মেসেজ" },
                "tabProfileLabel" to settings.tabProfileLabel.trim().take(24).ifEmpty { "আমি" },
                "productSortMode" to ProductSortMode.fromKey(settings.productSortMode).key,
                "showProductRatings" to settings.showProductRatings,
                "showAppReviewsSection" to settings.showAppReviewsSection,
                "appReviewsSectionTitle" to settings.appReviewsSectionTitle.trim().take(60).ifEmpty { "বাজার করুন অ্যাপ রিভিউ" },
                "showCategoriesTab" to settings.showCategoriesTab,
                "showCartTab" to settings.showCartTab,
                "showMessagesTab" to settings.showMessagesTab,
                "showCartDeliveryRuleBanner" to settings.showCartDeliveryRuleBanner,
                "showProfileOrdersSection" to settings.showProfileOrdersSection,
                "showReferralSection" to settings.showReferralSection,
                "qrCustomTitle" to settings.qrCustomTitle.trim().take(80).ifEmpty { "বন্ধুদের ইনভাইট করুন" },
                "qrCustomHint" to settings.qrCustomHint.trim().take(180),
                "socialFacebookUrl" to settings.socialFacebookUrl.trim().take(300),
                "socialWhatsAppNumber" to settings.socialWhatsAppNumber.trim().take(30),
                "socialYouTubeUrl" to settings.socialYouTubeUrl.trim().take(300),
                "socialWebsiteUrl" to settings.socialWebsiteUrl.trim().take(300),
                "showSocialLinks" to settings.showSocialLinks,
                "contactTitle" to settings.contactTitle.trim().take(80).ifEmpty { "আমাদের সাথে যোগাযোগ" },
                "contactLink" to settings.contactLink.trim().take(300),
                "contactDescription" to settings.contactDescription.trim().take(300),
                "showContactSection" to settings.showContactSection,
                "downloadSectionTitle" to settings.downloadSectionTitle.trim().take(80).ifEmpty { "অ্যাপ ডাউনলোড করুন" },
                "launchPopupEnabled" to settings.launchPopupEnabled,
                "launchPopupTitle" to settings.launchPopupTitle.trim().take(100),
                "launchPopupMessage" to settings.launchPopupMessage.trim().take(400),
                "launchPopupCtaText" to settings.launchPopupCtaText.trim().take(40).ifEmpty { "ঠিক আছে" },
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val cleanPopupImg = settings.launchPopupImageBase64?.trim()?.takeIf { it.isNotEmpty() && it.length <= 300000 }
            val existing = docRef.get().await()
            if (existing.exists()) {
                val updateMap = payload.toMutableMap()
                updateMap["launchPopupImageBase64"] = cleanPopupImg ?: FieldValue.delete()
                docRef.update(updateMap).await()
            } else {
                val createMap = payload.toMutableMap()
                if (cleanPopupImg != null) {
                    createMap["launchPopupImageBase64"] = cleanPopupImg
                }
                docRef.set(createMap).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitProductReview(
        orderId: String,
        productId: String,
        productName: String,
        reviewerName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "productReviews"
        return try {
            val uid = requireUserId()
            val cleanOrderId = orderId.trim()
            val cleanProductId = productId.trim()
            val cleanName = reviewerName.trim().take(60).ifEmpty { "সম্মানিত ক্রেতা" }
            val cleanProdName = productName.trim().take(80).ifEmpty { "পণ্য" }
            val safeRating = rating.coerceIn(1, 5)
            val cleanComment = comment.trim().take(500)
            require(cleanOrderId.isNotEmpty() && cleanProductId.isNotEmpty()) { "অর্ডার বা পণ্য খুঁজে পাওয়া যায়নি" }
            val reviewId = "rev_${cleanOrderId}_${cleanProductId}".replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(120)
            val docRef = db.collection("productReviews").document(reviewId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "productId" to cleanProductId,
                    "productName" to cleanProdName,
                    "orderId" to cleanOrderId,
                    "userId" to uid,
                    "reviewerName" to cleanName,
                    "rating" to safeRating,
                    "comment" to cleanComment,
                    "catalogScope" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun submitAppReview(
        reviewerName: String,
        rating: Int,
        comment: String
    ): Result<Unit> {
        var docPath = "appReviews"
        return try {
            val uid = requireUserId()
            val cleanName = reviewerName.trim().take(60)
            val cleanComment = comment.trim().take(500)
            require(cleanName.isNotEmpty()) { "আপনার নাম লিখুন" }
            require(cleanComment.isNotEmpty()) { "বাজার করুন সম্পর্কে আপনার মতামত লিখুন" }
            val revId = newCleanId("apprev")
            val docRef = db.collection("appReviews").document(revId)
            docPath = docRef.path
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "reviewerName" to cleanName,
                    "rating" to rating.coerceIn(1, 5),
                    "comment" to cleanComment,
                    "catalogScope" to "public",
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteProductReview(reviewId: String): Result<Unit> {
        val docPath = "productReviews/$reviewId"
        return try {
            requireUserId()
            require(reviewId.isNotBlank()) { "Invalid reviewId" }
            db.collection("productReviews").document(reviewId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteAppReview(reviewId: String): Result<Unit> {
        val docPath = "appReviews/$reviewId"
        return try {
            requireUserId()
            require(reviewId.isNotBlank()) { "Invalid reviewId" }
            db.collection("appReviews").document(reviewId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    suspend fun redeemReferralCode(code: String): Result<Unit> {
        var docPath = "referrals"
        return try {
            val uid = requireUserId()
            val cleanCode = code.trim().uppercase().filter { it.isLetterOrDigit() }.take(20)
            require(cleanCode.length >= 4) { "সঠিক রেফারেল কোড লিখুন" }
            val myCode = resolveReferralCode(uid)
            require(cleanCode != myCode) { "নিজের রেফারেল কোড ব্যবহার করা যাবে না" }
            val refDoc = db.collection("referrals").document(uid)
            docPath = refDoc.path
            val existingRef = refDoc.get().await()
            require(!existingRef.exists()) { "আপনি ইতিমধ্যে একটি রেফারেল কোড ব্যবহার করেছেন" }
            refDoc.set(
                mapOf(
                    "refereeUid" to uid,
                    "referrerCode" to cleanCode,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val userRef = db.collection("users").document(uid)
            if (userRef.get().await().exists()) {
                userRef.update(
                    mapOf(
                        "referredByCode" to cleanCode,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun grantAdminAccess(uid: String, email: String): Result<Unit> {
        val cleanUid = uid.trim()
        val docPath = "admins/$cleanUid"
        return try {
            requireUserId()
            require(cleanUid.matches(Regex("^[a-zA-Z0-9_\\-]{1,128}$"))) { "সঠিক User UID লিখুন" }
            db.collection("admins").document(cleanUid).set(
                mapOf(
                    "uid" to cleanUid,
                    "email" to email.trim().take(100),
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun revokeAdminAccess(uid: String): Result<Unit> {
        val cleanUid = uid.trim()
        val docPath = "admins/$cleanUid"
        return try {
            requireUserId()
            require(cleanUid.isNotBlank()) { "Invalid UID" }
            db.collection("admins").document(cleanUid).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    companion object {
        const val BOOTSTRAP_ADMIN_EMAIL = "tuberrajon610@gmail.com"
        val BOOTSTRAP_ADMIN_EMAILS = setOf(
            "tuberrajon610@gmail.com",
            "mdrajonahmed50@gmail.com"
        )
    }
}
