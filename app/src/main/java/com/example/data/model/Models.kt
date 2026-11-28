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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Category(
    @DocumentId val id: String = "",
    val name: String = "",
    val iconKey: String = "eco",
    val catalogScope: String = "public",
    val sortOrder: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class Product(
    @DocumentId val id: String = "",
    val name: String = "",
    val categoryId: String = "",
    val categoryName: String = "",
    val pricePerBaseUnit: Double = 0.0,
    val unitType: String = "kg", // "kg", "piece", "bunch"
    val unitLabel: String = "কেজি",
    val minQuantity: Long = 250L,
    val stepQuantity: Long = 250L,
    val minQuantityUnit: String = "gram", // "gram", "kg", "piece", "bunch"
    val imageKey: String = "veg_roots",
    val customImageBase64: String? = null,
    val description: String = "",
    val benefits: String = "",
    val nutrition: String = "",
    val inStock: Boolean = true,
    val offerMinQuantity: Long = 0L,
    val offerDiscountAmount: Double = 0.0,
    val offerLabel: String = "",
    val catalogScope: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun calculateBasePriceForQuantity(qty: Int): Int {
        val safeQty = qty.coerceAtLeast(minQuantity.toInt().coerceAtLeast(1))
        val raw = when {
            minQuantityUnit == "gram" && unitType == "kg" -> pricePerBaseUnit * (safeQty / 1000.0)
            else -> pricePerBaseUnit * safeQty
        }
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

    fun formatQuantity(qty: Int): String {
        return when (minQuantityUnit) {
            "gram" -> if (qty >= 1000 && qty % 1000 == 0) "${qty / 1000} kg" else "${qty}g"
            "kg" -> "$qty kg"
            "piece" -> "$qty পিস"
            "bunch" -> "$qty আঁটি"
            else -> "$qty"
        }
    }

    fun minQuantityBadge(): String = "সর্বনিম্ন ${formatQuantity(minQuantity.toInt().coerceAtLeast(1))}"

    fun priceHeadline(): String = "৳${pricePerBaseUnit.roundToInt()} / $unitLabel"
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
    val paymentMethod: String = "ক্যাশ অন ডেলিভারি",
    val deliveryChargeText: String = "ফ্রি ডেলিভারি",
    val totalAmount: Double = 0.0,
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
data class StoreSettings(
    @DocumentId val id: String = "store",
    val shopOpen: Boolean = true,
    val announcementText: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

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
    val locationAddress: String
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
