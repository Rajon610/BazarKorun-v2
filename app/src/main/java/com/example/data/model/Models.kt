package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlin.math.roundToInt

enum class DeliveryArea(val title: String) {
    POLLI_BIDYUT("পল্লী বিদ্যুৎ"),
    KOBORSTHAN_ROAD("কবরস্থান রোড"),
    REB_ROAD("আর ই বি রোড"),
    BOTTOLA("বটতলা");

    companion object {
        fun fromTitle(raw: String): DeliveryArea =
            entries.firstOrNull { it.title == raw } ?: POLLI_BIDYUT
    }
}

enum class OrderStatus(val labelBn: String) {
    PENDING("পেন্ডিং"),
    CONFIRMED("কনফার্মড"),
    DELIVERING("ডেলিভারি চলছে"),
    DELIVERED("ডেলিভারি সম্পন্ন"),
    CANCELLED("বাতিল");

    companion object {
        fun fromRaw(raw: String): OrderStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class PrepaymentWallet(val labelBn: String, val brandLabel: String) {
    BKASH("বিকাশ", "bKash"),
    NAGAD("নগদ", "Nagad"),
    ROCKET("রকেট", "Rocket");

    fun buildPaymentMethodTitle(): String = "প্রিপেমেন্ট - $labelBn (সেন্ড মানি)"

    companion object {
        const val MERCHANT_SEND_MONEY_NUMBER = "01784636496"
        const val COD_PAYMENT_METHOD = "ক্যাশ অন ডেলিভারি"

        fun fromRaw(raw: String): PrepaymentWallet =
            entries.firstOrNull { it.name == raw || it.labelBn == raw } ?: BKASH
    }
}

enum class MessageType {
    TEXT, IMAGE, VIDEO, AUDIO;

    companion object {
        fun fromRaw(raw: String): MessageType =
            entries.firstOrNull { it.name == raw } ?: TEXT
    }
}

enum class SenderRole {
    CUSTOMER, ADMIN;

    companion object {
        fun fromRaw(raw: String): SenderRole =
            entries.firstOrNull { it.name == raw } ?: CUSTOMER
    }
}

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val phone: String = "",
    val email: String = "",
    val deliveryArea: String = "",
    val addressNote: String = "",
    val seenByAdmin: Boolean = false,
    val referralCode: String = "",
    val referredByCode: String = "",
    val referralCount: Long = 0L,
    val rewardPoints: Long = 0L,
    val gender: String = "",
    val dateOfBirth: String = "",
    val photoBase64: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun resolveReferralCode(uid: String, existingCode: String = ""): String {
    val cleanExisting = existingCode.trim().uppercase().filter { it.isLetterOrDigit() }
    if (cleanExisting.length >= 4) return cleanExisting.take(12)
    val cleanUid = uid.filter { it.isLetterOrDigit() }.uppercase()
    return ("BK" + cleanUid.take(6)).ifBlank { "BKUSER" }
}

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconKey: String = "eco",
    val iconImageBase64: String = "",
    val parentId: String = "",
    val level: Long = 0L,
    val catalogScope: String = "public",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

object CategoryTreeHelper {
    fun roots(categories: List<Category>): List<Category> {
        val allIds = categories.map { it.id }.toSet()
        return categories
            .filter { it.parentId.isBlank() || it.level <= 0L || it.parentId !in allIds }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })
    }

    fun childrenOf(categories: List<Category>, parentId: String): List<Category> =
        categories
            .filter { it.parentId == parentId }
            .sortedWith(compareBy<Category> { it.sortOrder }.thenBy { it.name.lowercase() })

    fun descendantIds(categories: List<Category>, rootId: String): Set<String> {
        if (rootId.isBlank()) return emptySet()
        val result = linkedSetOf(rootId)
        val queue = ArrayDeque<String>()
        queue.add(rootId)
        while (queue.isNotEmpty()) {
            val current = queue.removeFirst()
            for (child in categories) {
                if (child.parentId == current && child.id.isNotBlank() && result.add(child.id)) {
                    queue.add(child.id)
                }
            }
        }
        return result
    }

    fun breadcrumbNames(
        categories: List<Category>,
        categoryId: String,
        subCategoryId: String = "",
        subSubCategoryId: String = "",
        fallbackCategoryName: String = "",
        fallbackSubCategory: String = "",
        fallbackSubSubCategory: String = ""
    ): List<String> {
        val byId = categories.associateBy { it.id }
        val rootName = byId[categoryId]?.name?.takeIf { it.isNotBlank() } ?: fallbackCategoryName.trim()
        val subName = byId[subCategoryId]?.name?.takeIf { it.isNotBlank() } ?: fallbackSubCategory.trim()
        val subSubName = byId[subSubCategoryId]?.name?.takeIf { it.isNotBlank() } ?: fallbackSubSubCategory.trim()
        return listOf(rootName, subName, subSubName)
            .filter { it.isNotBlank() }
            .distinct()
    }

    fun productMatchesCategory(
        product: Product,
        selectedCategoryId: String?,
        categories: List<Category>
    ): Boolean {
        if (selectedCategoryId.isNullOrBlank()) return true
        val matchingIds = descendantIds(categories, selectedCategoryId)
        if (product.categoryId in matchingIds ||
            (product.subCategoryId.isNotBlank() && product.subCategoryId in matchingIds) ||
            (product.subSubCategoryId.isNotBlank() && product.subSubCategoryId in matchingIds)
        ) {
            return true
        }
        val selectedNames = matchingIds.mapNotNull { id ->
            categories.firstOrNull { it.id == id }?.name?.trim()?.lowercase()
        }.toSet()
        return (product.subCategory.isNotBlank() && product.subCategory.trim().lowercase() in selectedNames) ||
            (product.subSubCategory.isNotBlank() && product.subSubCategory.trim().lowercase() in selectedNames)
    }

    fun flattenWithDepth(categories: List<Category>): List<Pair<Category, Int>> {
        val ordered = mutableListOf<Pair<Category, Int>>()
        val visited = hashSetOf<String>()
        fun dfs(node: Category, depth: Int) {
            if (node.id.isNotBlank() && !visited.add(node.id)) return
            ordered.add(node to depth.coerceIn(0, 2))
            if (depth < 2) {
                childrenOf(categories, node.id).forEach { child -> dfs(child, depth + 1) }
            }
        }
        roots(categories).forEach { root -> dfs(root, 0) }
        categories.forEach { cat ->
            if (cat.id !in visited) ordered.add(cat to cat.level.toInt().coerceIn(0, 2))
        }
        return ordered
    }
}

data class UnitOption(
    val key: String,
    val labelBn: String,
    val shortLabelBn: String,
    val group: String
)

val SELLING_UNIT_OPTIONS = listOf(
    UnitOption("kg", "কেজি (১ কেজি)", "কেজি", "mass"),
    UnitOption("half_kg", "আধা কেজি (৫০০ গ্রাম)", "৫০০ গ্রাম", "mass"),
    UnitOption("gram", "গ্রাম (প্রতি গ্রাম)", "গ্রাম", "mass"),
    UnitOption("piece", "পিস (প্রতি পিস)", "পিস", "count"),
    UnitOption("dozen", "ডজন (১২ পিস)", "ডজন", "count"),
    UnitOption("bunch", "আঁটি (প্রতি আঁটি)", "আঁটি", "bunch"),
    UnitOption("packet", "প্যাকেট (প্রতি প্যাকেট)", "প্যাকেট", "packet"),
    UnitOption("liter", "লিটার (১ লিটার)", "লিটার", "volume"),
    UnitOption("box", "বক্স / ঝুড়ি", "বক্স", "box")
)

val QUANTITY_UNIT_OPTIONS = listOf(
    UnitOption("gram", "গ্রাম (g)", "গ্রাম", "mass"),
    UnitOption("kg", "কেজি (kg)", "কেজি", "mass"),
    UnitOption("piece", "পিস", "পিস", "count"),
    UnitOption("dozen", "ডজন", "ডজন", "count"),
    UnitOption("bunch", "আঁটি", "আঁটি", "bunch"),
    UnitOption("packet", "প্যাকেট", "প্যাকেট", "packet"),
    UnitOption("ml", "মিলি (ml)", "মিলি", "volume"),
    UnitOption("liter", "লিটার (L)", "লিটার", "volume"),
    UnitOption("box", "বক্স", "বক্স", "box")
)

val DISPLAY_PRICE_UNIT_OPTIONS = listOf(
    UnitOption("gram", "গ্রাম (যেমন ৫০০/২৫০ গ্রাম)", "গ্রাম", "mass"),
    UnitOption("half_kg", "আধা কেজি (৫০০ গ্রাম)", "আধা কেজি", "mass"),
    UnitOption("kg", "কেজি", "কেজি", "mass"),
    UnitOption("piece", "পিস", "পিস", "count"),
    UnitOption("dozen", "ডজন", "ডজন", "count"),
    UnitOption("bunch", "আঁটি", "আঁটি", "bunch"),
    UnitOption("packet", "প্যাকেট", "প্যাকেট", "packet"),
    UnitOption("ml", "মিলি (ml)", "মিলি", "volume"),
    UnitOption("liter", "লিটার", "লিটার", "volume"),
    UnitOption("box", "বক্স", "বক্স", "box")
)

fun unitFamily(unit: String): String = when (unit.trim().lowercase()) {
    "gram", "half_kg", "kg" -> "mass"
    "piece", "dozen" -> "count"
    "ml", "liter" -> "volume"
    "bunch" -> "bunch"
    "packet" -> "packet"
    "box" -> "box"
    else -> unit.trim().lowercase()
}

fun unitToBaseFactor(unit: String): Double = when (unit.trim().lowercase()) {
    "gram" -> 1.0
    "half_kg" -> 500.0
    "kg" -> 1000.0
    "piece" -> 1.0
    "dozen" -> 12.0
    "ml" -> 1.0
    "liter" -> 1000.0
    else -> 1.0
}

fun computeUnitPrice(
    pricePerBaseUnit: Double,
    sellingUnitType: String,
    targetQuantity: Long,
    targetUnit: String
): Double {
    val safeQty = targetQuantity.coerceAtLeast(1L).toDouble()
    val sell = sellingUnitType.trim().lowercase()
    val target = targetUnit.trim().lowercase()
    if (sell == target) return pricePerBaseUnit * safeQty
    return if (unitFamily(sell) == unitFamily(target)) {
        val sellFactor = unitToBaseFactor(sell)
        val targetFactor = unitToBaseFactor(target)
        pricePerBaseUnit * ((safeQty * targetFactor) / sellFactor)
    } else {
        pricePerBaseUnit * safeQty
    }
}

fun formatUnitQuantity(qty: Int, unit: String): String {
    return when (unit.trim().lowercase()) {
        "gram" -> if (qty >= 1000 && qty % 1000 == 0) "${qty / 1000} kg" else "${qty}g"
        "half_kg" -> if (qty == 1) "আধা কেজি (500g)" else "${qty * 500}g"
        "kg" -> "$qty kg"
        "piece" -> "$qty পিস"
        "dozen" -> "$qty ডজন"
        "bunch" -> "$qty আঁটি"
        "packet" -> "$qty প্যাকেট"
        "ml" -> if (qty >= 1000 && qty % 1000 == 0) "${qty / 1000} লিটার" else "${qty}ml"
        "liter" -> "$qty লিটার"
        "box" -> "$qty বক্স"
        else -> "$qty"
    }
}

fun formatDisplayUnitQuantity(qty: Int, unit: String): String {
    val safeQty = qty.coerceAtLeast(1)
    return when (unit.trim().lowercase()) {
        "gram" -> when (safeQty) {
            500 -> "৫০০ গ্রাম (আধা কেজি)"
            1000 -> "১ কেজি"
            else -> "$safeQty গ্রাম"
        }
        "half_kg" -> if (safeQty == 1) "আধা কেজি (৫০০ গ্রাম)" else "${safeQty * 500} গ্রাম"
        "kg" -> "$safeQty কেজি"
        "piece" -> "$safeQty পিস"
        "dozen" -> "$safeQty ডজন"
        "bunch" -> "$safeQty আঁটি"
        "packet" -> "$safeQty প্যাকেট"
        "ml" -> "$safeQty মিলি"
        "liter" -> "$safeQty লিটার"
        "box" -> "$safeQty বক্স"
        else -> "$safeQty $unit"
    }
}

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val nameEn: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val subCategoryId: String = "",
    val subCategory: String = "",
    val subSubCategoryId: String = "",
    val subSubCategory: String = "",
    val sortOrder: Long = 0L,
    val pricePerBaseUnit: Double = 0.0,
    val unitType: String = "kg", // "kg", "half_kg", "gram", "piece", "bunch", "dozen", "packet", "liter", "box"
    val unitLabel: String = "কেজি",
    val displayPriceQuantity: Long = 0L,
    val displayPriceUnit: String = "",
    val displayPriceLabel: String = "",
    val minQuantity: Long = 250L,
    val stepQuantity: Long = 250L,
    val minQuantityUnit: String = "gram", // "gram", "kg", "piece", "bunch", "dozen", "packet", "ml", "liter", "box"
    val imageKey: String = "veg_roots",
    val customImageBase64: String? = null,
    val galleryImagesBase64: List<String> = emptyList(),
    val description: String = "",
    val descriptionEn: String = "",
    val headline: String = "",
    val headlineEn: String = "",
    val showOnHome: Boolean = true,
    val inStock: Boolean = true,
    val offerMinQuantity: Long = 0L,
    val offerDiscountAmount: Double = 0.0,
    val offerLabel: String = "",
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun allImagesBase64(): List<String> {
        val list = mutableListOf<String>()
        if (!customImageBase64.isNullOrBlank()) list.add(customImageBase64)
        galleryImagesBase64.forEach { img ->
            if (img.isNotBlank() && !list.contains(img)) list.add(img)
        }
        return list.take(5)
    }

    fun calculateBasePriceForQuantity(qty: Int): Int {
        val safeQty = qty.coerceAtLeast(minQuantity.toInt().coerceAtLeast(1))
        val raw = computeUnitPrice(
            pricePerBaseUnit = pricePerBaseUnit,
            sellingUnitType = unitType,
            targetQuantity = safeQty.toLong(),
            targetUnit = minQuantityUnit
        )
        return raw.roundToInt().coerceAtLeast(1)
    }

    fun hasOffer(): Boolean = offerMinQuantity > 0L && offerDiscountAmount > 0.0

    fun isOfferAppliedFor(qty: Int): Boolean = hasOffer() && qty >= offerMinQuantity

    fun calculatePriceForQuantity(qty: Int): Int {
        val base = calculateBasePriceForQuantity(qty)
        if (!isOfferAppliedFor(qty)) return base
        val discounted = base - offerDiscountAmount.roundToInt()
        return discounted.coerceAtLeast(1)
    }

    fun offerBadgeText(): String? {
        if (!hasOffer()) return null
        if (offerLabel.isNotBlank()) return offerLabel
        return "${formatQuantity(offerMinQuantity.toInt())}+ নিলে ৳${offerDiscountAmount.roundToInt()} ছাড়"
    }

    fun formatQuantity(qty: Int): String = formatUnitQuantity(qty, minQuantityUnit)

    fun minQuantityBadge(): String = "সর্বনিম্ন ${formatQuantity(minQuantity.toInt().coerceAtLeast(1))}"

    fun priceHeadline(): String {
        if (displayPriceQuantity > 0L && displayPriceUnit.isNotBlank()) {
            val computed = computeUnitPrice(
                pricePerBaseUnit = pricePerBaseUnit,
                sellingUnitType = unitType,
                targetQuantity = displayPriceQuantity,
                targetUnit = displayPriceUnit
            ).roundToInt().coerceAtLeast(1)
            val customUnitText = displayPriceLabel.trim().ifBlank {
                formatDisplayUnitQuantity(displayPriceQuantity.toInt(), displayPriceUnit)
            }
            return "৳$computed / $customUnitText"
        }
        return "৳${pricePerBaseUnit.roundToInt()} / $unitLabel"
    }
}

data class CartItem(
    val product: Product,
    val quantity: Int
) {
    val subtotal: Int
        get() = product.calculatePriceForQuantity(quantity)

    val formattedQuantity: String
        get() = product.formatQuantity(quantity)
}

@Keep
@IgnoreExtraProperties
data class OrderLineItem(
    val productId: String = "",
    val name: String = "",
    val quantityText: String = "",
    val subtotal: Long = 0L
)

@Keep
@IgnoreExtraProperties
data class Order(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val deliveryArea: String = "",
    val addressNote: String = "",
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationAddress: String = "",
    val paymentMethod: String = PrepaymentWallet.COD_PAYMENT_METHOD,
    val paymentType: String = "COD",
    val paymentWallet: String = "",
    val paymentNumber: String = "",
    val paymentSenderPhone: String = "",
    val paymentTransactionId: String = "",
    val deliveryChargeText: String = "ফ্রি ডেলিভারি",
    val deliveryFeeAmount: Double = 0.0,
    val totalAmount: Double = 0.0,
    // ছাড় (#২১-গ) — এই অর্ডারে কত টাকা ছাড় দেওয়া হয়েছে
    // (সিঙ্গেল অর্ডারে প্রতি ৫০০ টাকায় ১০ টাকা)।
    val loyaltyDiscount: Double = 0.0,
    val itemsSummary: String = "",
    val items: List<Map<String, Any>> = emptyList(),
    val status: String = OrderStatus.PENDING.name,
    val seenByAdmin: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatThread(
    @DocumentId val id: String = "",
    val userId: String = "",
    val customerName: String = "",
    val customerPhone: String = "",
    val lastMessageText: String = "",
    val lastMessageType: String = MessageType.TEXT.name,
    val lastSenderRole: String = SenderRole.CUSTOMER.name,
    val unreadByAdmin: Long = 0L,
    val unreadByCustomer: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ChatMessage(
    @DocumentId val id: String = "",
    val threadUserId: String = "",
    val senderId: String = "",
    val senderRole: String = SenderRole.CUSTOMER.name,
    val messageType: String = MessageType.TEXT.name,
    val text: String = "",
    val mediaBase64: String? = null,
    val mediaUri: String? = null,
    val mediaName: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class OfferBanner(
    @DocumentId val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val badgeText: String = "",
    val imageKey: String = "hero_veggies",
    val customImageBase64: String? = null,
    val linkedProductId: String? = null,
    val accentColorKey: String = "emerald",
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class QrLinkItem(
    @DocumentId val id: String = "",
    val title: String = "",
    val description: String = "",
    val targetUrl: String = "",
    val customImageBase64: String? = null,
    val placement: String = "all", // "all", "home", "profile", "payment"
    val active: Boolean = true,
    val sortOrder: Long = 0L,
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun matchesPlacement(screenKey: String): Boolean {
        if (!active) return false
        val p = placement.trim().lowercase()
        return p == "all" || p == screenKey.trim().lowercase()
    }
}

@Keep
@IgnoreExtraProperties
data class StoreNotice(
    @DocumentId val id: String = "",
    val title: String = "",
    val message: String = "",
    val productId: String = "",
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

enum class AppThemePreset(
    val key: String,
    val labelBn: String,
    val primaryHex: String,
    val secondaryHex: String,
    val backgroundLightHex: String,
    val surfaceLightHex: String,
    val headerStartHex: String,
    val headerEndHex: String,
    val defaultDarkMode: String = "system"
) {
    EMERALD(
        key = "emerald",
        labelBn = "সতেজ সবুজ",
        primaryHex = "#15803D",
        secondaryHex = "#EA580C",
        backgroundLightHex = "#F4F9F5",
        surfaceLightHex = "#FFFFFF",
        headerStartHex = "#0B5D2B",
        headerEndHex = "#16A34A",
        defaultDarkMode = "system"
    ),
    MIDNIGHT_GOLD(
        key = "midnight_gold",
        labelBn = "প্রিমিয়াম গোল্ড",
        primaryHex = "#F0B90B",
        secondaryHex = "#0ECB81",
        backgroundLightHex = "#0B0E11",
        surfaceLightHex = "#181A20",
        headerStartHex = "#0B0E11",
        headerEndHex = "#1E2329",
        defaultDarkMode = "dark"
    ),
    OCEAN_BLUE(
        key = "ocean_blue",
        labelBn = "নীল সাগর",
        primaryHex = "#0284C7",
        secondaryHex = "#F59E0B",
        backgroundLightHex = "#F0F9FF",
        surfaceLightHex = "#FFFFFF",
        headerStartHex = "#075985",
        headerEndHex = "#0284C7",
        defaultDarkMode = "light"
    ),
    CRIMSON_SPICE(
        key = "crimson_spice",
        labelBn = "স্পাইসি লাল",
        primaryHex = "#DC2626",
        secondaryHex = "#F59E0B",
        backgroundLightHex = "#FEF2F2",
        surfaceLightHex = "#FFFFFF",
        headerStartHex = "#7F1D1D",
        headerEndHex = "#DC2626",
        defaultDarkMode = "light"
    ),
    ROYAL_VIOLET(
        key = "royal_violet",
        labelBn = "রয়্যাল বেগুনি",
        primaryHex = "#7C3AED",
        secondaryHex = "#10B981",
        backgroundLightHex = "#F5F3FF",
        surfaceLightHex = "#FFFFFF",
        headerStartHex = "#4C1D95",
        headerEndHex = "#7C3AED",
        defaultDarkMode = "light"
    ),
    CUSTOM(
        key = "custom",
        labelBn = "কাস্টম রঙ",
        primaryHex = "#15803D",
        secondaryHex = "#EA580C",
        backgroundLightHex = "#F4F9F5",
        surfaceLightHex = "#FFFFFF",
        headerStartHex = "#0B5D2B",
        headerEndHex = "#16A34A",
        defaultDarkMode = "system"
    );

    companion object {
        fun fromKey(raw: String): AppThemePreset =
            entries.firstOrNull { it.key.equals(raw.trim(), ignoreCase = true) } ?: EMERALD
    }
}

fun sanitizeHexColor(raw: String, fallback: String): String {
    val clean = raw.trim().uppercase()
    val normalized = if (clean.startsWith("#")) clean else "#$clean"
    return if (normalized.matches(Regex("^#([0-9A-F]{6}|[0-9A-F]{8})$"))) {
        normalized
    } else {
        fallback
    }
}

@Keep
@IgnoreExtraProperties
data class StoreSettings(
    @DocumentId val id: String = "store",
    val shopOpen: Boolean = true,
    val announcementText: String = "",
    val prepaymentNumber: String = PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER,
    val enableCod: Boolean = true,
    val enableBkash: Boolean = true,
    val bkashNumber: String = PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER,
    val enableNagad: Boolean = true,
    val nagadNumber: String = PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER,
    val enableRocket: Boolean = true,
    val rocketNumber: String = PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER,
    val appDownloadUrl: String = "",
    val appDriveDownloadUrl: String = "",
    val themePreset: String = AppThemePreset.EMERALD.key,
    val darkThemeMode: String = "system",
    val primaryColorHex: String = AppThemePreset.EMERALD.primaryHex,
    val secondaryColorHex: String = AppThemePreset.EMERALD.secondaryHex,
    val backgroundColorHex: String = AppThemePreset.EMERALD.backgroundLightHex,
    val surfaceColorHex: String = AppThemePreset.EMERALD.surfaceLightHex,
    val headerStartColorHex: String = AppThemePreset.EMERALD.headerStartHex,
    val headerEndColorHex: String = AppThemePreset.EMERALD.headerEndHex,
    val brandTitle: String = "বাজার করুন",
    val brandSubtitle: String = "টাটকা পণ্য • ফ্রি হোম ডেলিভারি",
    val freeDeliveryBadgeText: String = "ফ্রি ডেলিভারি",
    val showSearchBar: Boolean = true,
    val searchPlaceholder: String = "পণ্যের নাম লিখে খুঁজুন (যেমন: আলু, টমেটো, শাক)...",
    val showOfferBanners: Boolean = true,
    val showNoticeBanner: Boolean = true,
    val noticeTitle: String = "দোকানের নোটিশ ও ডেলিভারি তথ্য",
    val allCategoriesChipLabel: String = "সব পণ্য",
    val shopClosedMessage: String = "দোকান সাময়িকভাবে বন্ধ আছে — শীঘ্রই ডেলিভারি শুরু হবে",
    val homeProductsTitle: String = "",
    val cartTitle: String = "আমার বাজারের কার্ট",
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val updateReleaseNotes: String = "",
    val forceUpdate: Boolean = false,
    val profileThemeMode: String = "follow_app",
    val profileBgColorHex: String = "#F4F9F5",
    val profileCardColorHex: String = "#FFFFFF",
    val profileAccentColorHex: String = "#15803D",
    val profileDefaultName: String = "সম্মানিত ক্রেতা",
    val profileDefaultSubtitle: String = "বাজার করুন মেম্বার • ফ্রি হোম ডেলিভারি",
    val profileMenuTitle: String = "মেনু ও সেটিংস",
    val profileNoticeBtnLabel: String = "দোকানের ঘোষণা ও ফ্রি ডেলিভারি নোটিশ",
    val profileInviteBtnLabel: String = "বন্ধুদের ইনভাইট করুন",
    val profileDeliveryCardTitle: String = "আমার ডেলিভারি তথ্য",
    val profileDeliveryCardSubtitle: String = "সাইন আপ ছাড়াই এখানে আপনার নাম, মোবাইল ও লোকেশন সংরক্ষণ করুন—অর্ডারের সময় স্বয়ংক্রিয়ভাবে পূরণ হবে।",
    val showProfileNoticeBtn: Boolean = true,
    val showProfileInviteBtn: Boolean = false,
    val showProfileUpdateBtn: Boolean = true,
    val deliveryFeeBdt: Double = 0.0,
    val freeDeliveryMinOrderBdt: Double = 0.0,
    val minOrderAmountBdt: Double = 0.0,
    // ছাড়ের নিয়ন্ত্রণ (#২১-ঘ) — এডমিন প্যানেল থেকে এডিট করা যায়।
    // চূড়ান্ত নিয়ম (#২১-গ): সিঙ্গেল অর্ডারে প্রতি discountBlockBdt টাকায়
    // discountAmountBdt টাকা ছাড়। Firestore-এ একই নামে থাকে (ওয়েবেও তাই)।
    val discountEnabled: Boolean = true,
    val discountBlockBdt: Long = 500L,
    val discountAmountBdt: Long = 10L,
    val sduiLayoutJson: String = "",
    val sectionCopyJson: String = "",
    val shopOpenLabel: String = "ডেলিভারি সার্ভিস চালু আছে",
    val savedInfoCardTitle: String = "সংরক্ষিত কাস্টমার তথ্য",
    val logoutButtonLabel: String = "Logout (লগ আউট)",
    val tabHomeLabel: String = "হোম",
    val tabCategoriesLabel: String = "ক্যাটাগরি",
    val tabCartLabel: String = "কার্ট",
    val tabMessagesLabel: String = "মেসেজ",
    val tabProfileLabel: String = "আমি",
    val productSortMode: String = ProductSortMode.CUSTOM.key,
    val showProductRatings: Boolean = true,
    val showAppReviewsSection: Boolean = true,
    val appReviewsSectionTitle: String = "বাজার করুন অ্যাপ রিভিউ",
    val showCategoriesTab: Boolean = true,
    val showCartTab: Boolean = true,
    val showMessagesTab: Boolean = true,
    val showCartDeliveryRuleBanner: Boolean = true,
    val showProfileOrdersSection: Boolean = true,
    val showReferralSection: Boolean = true,
    val qrCustomTitle: String = "বন্ধুদের ইনভাইট করুন",
    val qrCustomHint: String = "Google Drive লিংক থেকে সরাসরি বাজার করুন অ্যাপ ডাউনলোড করুন",
    val socialFacebookUrl: String = "",
    val socialWhatsAppNumber: String = "",
    val socialYouTubeUrl: String = "",
    val socialWebsiteUrl: String = "",
    val showSocialLinks: Boolean = true,
    val contactTitle: String = "আমাদের সাথে যোগাযোগ",
    val contactLink: String = "",
    val contactDescription: String = "",
    val showContactSection: Boolean = true,
    val downloadSectionTitle: String = "অ্যাপ ডাউনলোড করুন",
    val launchPopupEnabled: Boolean = false,
    val launchPopupTitle: String = "",
    val launchPopupMessage: String = "",
    val launchPopupImageBase64: String? = null,
    val launchPopupCtaText: String = "ঠিক আছে",
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun numberForWallet(wallet: PrepaymentWallet): String = when (wallet) {
        PrepaymentWallet.BKASH -> bkashNumber.ifBlank { prepaymentNumber }
        PrepaymentWallet.NAGAD -> nagadNumber.ifBlank { prepaymentNumber }
        PrepaymentWallet.ROCKET -> rocketNumber.ifBlank { prepaymentNumber }
    }.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER }

    fun isWalletEnabled(wallet: PrepaymentWallet): Boolean = when (wallet) {
        PrepaymentWallet.BKASH -> enableBkash
        PrepaymentWallet.NAGAD -> enableNagad
        PrepaymentWallet.ROCKET -> enableRocket
    }

    fun calculateDeliveryFee(itemsSubtotal: Double): Double {
        if (deliveryFeeBdt <= 0.0) return 0.0
        if (freeDeliveryMinOrderBdt > 0.0 && itemsSubtotal >= freeDeliveryMinOrderBdt) return 0.0
        return deliveryFeeBdt
    }

    fun resolveDeliveryChargeText(itemsSubtotal: Double): String {
        val fee = calculateDeliveryFee(itemsSubtotal)
        return if (fee <= 0.0) {
            freeDeliveryBadgeText.ifBlank { "ফ্রি ডেলিভারি" }
        } else {
            "৳${fee.roundToInt()} ডেলিভারি চার্জ"
        }
    }

    fun deliveryRuleBannerText(itemsSubtotal: Double): String? {
        if (deliveryFeeBdt <= 0.0) return null
        return if (freeDeliveryMinOrderBdt > 0.0) {
            if (itemsSubtotal < freeDeliveryMinOrderBdt) {
                val remaining = (freeDeliveryMinOrderBdt - itemsSubtotal).roundToInt().coerceAtLeast(1)
                "আরও ৳$remaining টাকার পণ্য যোগ করলে ফ্রি ডেলিভারি পাবেন!"
            } else {
                "অভিনন্দন! আপনার অর্ডারে সম্পূর্ণ ফ্রি ডেলিভারি প্রযোজ্য হয়েছে।"
            }
        } else {
            "ডেলিভারি চার্জ ৳${deliveryFeeBdt.roundToInt()}"
        }
    }

    fun freeDeliveryProgress(itemsSubtotal: Double): Float {
        if (deliveryFeeBdt <= 0.0 || freeDeliveryMinOrderBdt <= 0.0) return 1f
        return (itemsSubtotal / freeDeliveryMinOrderBdt).toFloat().coerceIn(0f, 1f)
    }

    fun adminDeliveryRuleSummary(): String {
        val feeStr = if (deliveryFeeBdt <= 0.0) "সব সময় ফ্রি ডেলিভারি"
        else if (freeDeliveryMinOrderBdt > 0.0) "ডেলিভারি চার্জ ৳${deliveryFeeBdt.roundToInt()} (৳${freeDeliveryMinOrderBdt.roundToInt()}+ অর্ডারে ফ্রি)"
        else "প্রতি অর্ডারে ডেলিভারি চার্জ ৳${deliveryFeeBdt.roundToInt()}"
        val minStr = if (minOrderAmountBdt > 0.0) " • সর্বনিম্ন অর্ডার ৳${minOrderAmountBdt.roundToInt()}" else ""
        return "$feeStr$minStr"
    }

    fun hasAppUpdate(currentVersionCode: Long, currentVersionName: String = ""): Boolean {
        if (latestVersionCode > currentVersionCode) return true
        val cleanRemoteName = latestVersionName.trim().removePrefix("v").removePrefix("V")
        val cleanLocalName = currentVersionName.trim().removePrefix("v").removePrefix("V")
        return cleanRemoteName.isNotBlank() &&
            cleanLocalName.isNotBlank() &&
            compareSemanticVersions(cleanRemoteName, cleanLocalName) > 0
    }
}

fun compareSemanticVersions(remote: String, local: String): Int {
    val remoteParts = remote.trim().removePrefix("v").removePrefix("V")
        .substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
    val localParts = local.trim().removePrefix("v").removePrefix("V")
        .substringBefore("-").split(".").map { it.toIntOrNull() ?: 0 }
    val maxLen = maxOf(remoteParts.size, localParts.size)
    for (i in 0 until maxLen) {
        val r = remoteParts.getOrElse(i) { 0 }
        val l = localParts.getOrElse(i) { 0 }
        if (r != l) return r.compareTo(l)
    }
    return 0
}

@Keep
@IgnoreExtraProperties
data class AdminRecord(
    @DocumentId val id: String = "",
    val uid: String = "",
    val email: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PendingOrderDraft(
    val customerName: String,
    val customerPhone: String,
    val deliveryArea: DeliveryArea? = null,
    val addressNote: String,
    val latitude: Double?,
    val longitude: Double?,
    val locationAddress: String,
    val paymentType: String = "COD",
    val paymentWallet: String = "",
    val paymentNumber: String = "",
    val paymentSenderPhone: String = "",
    val paymentTransactionId: String = ""
)

data class SignUpDraft(
    val name: String,
    val phone: String,
    val deliveryArea: DeliveryArea? = null,
    val addressNote: String = ""
)

fun normalizeCustomerPhoneDigits(phone: String): String = buildString(phone.length) {
    for (ch in phone.trim()) {
        when (ch) {
            in '০'..'৯' -> append(('0'.code + (ch.code - '০'.code)).toChar())
            ' ', '-' -> Unit
            else -> append(ch)
        }
    }
}

fun validateSignUpDraft(
    name: String,
    phone: String,
    area: DeliveryArea? = null,
    address: String = ""
): Result<SignUpDraft> {
    val cleanName = name.trim()
    val cleanAddress = address.trim()
    val cleanPhone = normalizeCustomerPhoneDigits(phone)
    if (cleanName.isEmpty()) {
        return Result.failure(IllegalArgumentException("সাইন আপ করতে আপনার পূর্ণ নাম লিখুন"))
    }
    if (cleanPhone.isEmpty()) {
        return Result.failure(IllegalArgumentException("সাইন আপ করতে আপনার মোবাইল নাম্বার লিখুন"))
    }
    if (!cleanPhone.matches(Regex("^(\\+?88)?01[3-9][0-9]{8}$"))) {
        return Result.failure(IllegalArgumentException("সঠিক ১১ ডিজিটের মোবাইল নাম্বার লিখুন"))
    }
    return Result.success(
        SignUpDraft(
            name = cleanName.take(60),
            phone = cleanPhone.take(20),
            deliveryArea = area,
            addressNote = cleanAddress.take(200)
        )
    )
}

fun formatTaka(amount: Number): String = "৳${amount.toDouble().roundToInt()}"

enum class ProductSortMode(val key: String, val labelBn: String) {
    CUSTOM("custom", "অ্যাডমিনের কাস্টম ক্রম"),
    PRICE_ASC("price_asc", "কম দাম থেকে বেশি"),
    PRICE_DESC("price_desc", "বেশি দাম থেকে কম"),
    NAME_ASC("name_asc", "নাম অনুযায়ী (A–Z / অ–হ)"),
    NEWEST("newest", "নতুন যোগ করা আগে");

    companion object {
        fun fromKey(raw: String): ProductSortMode =
            entries.firstOrNull { it.key.equals(raw.trim(), ignoreCase = true) } ?: CUSTOM
    }
}

fun sortProducts(products: List<Product>, rawMode: String): List<Product> {
    val mode = ProductSortMode.fromKey(rawMode)
    return when (mode) {
        ProductSortMode.CUSTOM -> products.sortedWith(
            compareBy<Product> { it.sortOrder }.thenBy { it.name.lowercase() }
        )
        ProductSortMode.PRICE_ASC -> products.sortedWith(
            compareBy<Product> { it.calculatePriceForQuantity(it.minQuantity.toInt().coerceAtLeast(1)) }
                .thenBy { it.sortOrder }
        )
        ProductSortMode.PRICE_DESC -> products.sortedWith(
            compareByDescending<Product> { it.calculatePriceForQuantity(it.minQuantity.toInt().coerceAtLeast(1)) }
                .thenBy { it.sortOrder }
        )
        ProductSortMode.NAME_ASC -> products.sortedWith(
            compareBy<Product> { it.name.trim().lowercase() }.thenBy { it.sortOrder }
        )
        ProductSortMode.NEWEST -> products.sortedWith(
            compareByDescending<Product> { it.createdAt?.seconds ?: 0L }.thenBy { it.sortOrder }
        )
    }
}

fun computePackPriceFromUnitRate(
    baseRate: Double,
    sellingUnitType: String,
    minQty: Long,
    minQtyUnit: String
): Double {
    if (baseRate <= 0.0) return 0.0
    val safeQty = minQty.coerceAtLeast(1L)
    return computeUnitPrice(
        pricePerBaseUnit = baseRate,
        sellingUnitType = sellingUnitType,
        targetQuantity = safeQty,
        targetUnit = minQtyUnit
    ).let { (it * 100.0).roundToInt() / 100.0 }
}

fun computeUnitRateFromPack(
    packPrice: Double,
    sellingUnitType: String,
    minQty: Long,
    minQtyUnit: String
): Double {
    if (packPrice <= 0.0) return 0.0
    val unitWeightForOne = computeUnitPrice(
        pricePerBaseUnit = 1.0,
        sellingUnitType = sellingUnitType,
        targetQuantity = minQty.coerceAtLeast(1L),
        targetUnit = minQtyUnit
    )
    if (unitWeightForOne <= 0.0) return packPrice
    return ((packPrice / unitWeightForOne) * 100.0).roundToInt() / 100.0
}

fun computePackPriceFromKgRate(kgRate: Double, minQty: Long, minQtyUnit: String): Double {
    if (kgRate <= 0.0) return 0.0
    val safeQty = minQty.coerceAtLeast(1L).toDouble()
    return when (minQtyUnit) {
        "gram" -> (kgRate * (safeQty / 1000.0))
        "kg" -> kgRate * safeQty
        else -> kgRate
    }.let { (it * 100.0).roundToInt() / 100.0 }
}

fun computeKgRateFromPack(packPrice: Double, minQty: Long, minQtyUnit: String): Double {
    if (packPrice <= 0.0) return 0.0
    val safeQty = minQty.coerceAtLeast(1L).toDouble()
    return when (minQtyUnit) {
        "gram" -> packPrice * (1000.0 / safeQty)
        "kg" -> packPrice / safeQty
        else -> packPrice
    }.let { (it * 100.0).roundToInt() / 100.0 }
}

@Keep
@IgnoreExtraProperties
data class ProductReview(
    @DocumentId val id: String = "",
    val productId: String = "",
    val productName: String = "",
    val orderId: String = "",
    val userId: String = "",
    val reviewerName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class AppReview(
    @DocumentId val id: String = "",
    val userId: String = "",
    val reviewerName: String = "",
    val rating: Int = 5,
    val comment: String = "",
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PendingAppReviewDraft(
    val reviewerName: String,
    val rating: Int,
    val comment: String
)

data class RatingSummary(
    val average: Double,
    val count: Int
)

fun computeProductRatingsMap(reviews: List<ProductReview>): Map<String, RatingSummary> =
    reviews
        .filter { it.productId.isNotBlank() && it.rating in 1..5 }
        .groupBy { it.productId }
        .mapValues { (_, list) ->
            val avg = list.map { it.rating }.average()
            RatingSummary(
                average = ((avg * 10.0).roundToInt() / 10.0),
                count = list.size
            )
        }
