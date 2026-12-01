package com.example.ui.screens

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.CartItem
import com.example.data.model.DeliveryArea
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PendingOrderDraft
import com.example.data.model.PrepaymentWallet
import com.example.data.model.ProductReview
import com.example.data.model.QrLinkItem
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.formatTaka
import com.example.data.model.normalizeCustomerPhoneDigits
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.PremiumQuantityStepper
import com.example.ui.components.ProductThumbnail
import com.example.util.AppSectionCopy
import com.example.util.CapturedLocation
import com.example.util.LocationHelper
import com.example.util.LoyaltyDiscount
import com.example.util.MediaHelper
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartCheckoutScreen(
    cartItems: List<CartItem>,
    isAuthenticated: Boolean,
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    storeSettings: StoreSettings = StoreSettings(),
    defaultName: String,
    myOrders: List<Order>,
    productReviews: List<ProductReview> = emptyList(),
    sectionCopy: AppSectionCopy = AppSectionCopy(),
    qrLinks: List<QrLinkItem> = emptyList(),
    isBusy: Boolean,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onPlaceOrder: (
        name: String,
        phone: String,
        area: DeliveryArea?,
        address: String,
        latitude: Double?,
        longitude: Double?,
        locationAddress: String,
        paymentType: String,
        paymentWallet: String,
        paymentNumber: String,
        paymentSenderPhone: String,
        paymentTransactionId: String
    ) -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onCancelOrder: (String) -> Unit,
    onSubmitProductReview: (
        orderId: String,
        productId: String,
        productName: String,
        reviewerName: String,
        rating: Int,
        comment: String,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _ -> },
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var name by remember(savedCustomerInfo.name, userProfile?.name, defaultName) {
        mutableStateOf(
            savedCustomerInfo.name.ifBlank {
                userProfile?.name?.ifBlank { defaultName } ?: defaultName
            }
        )
    }
    var phone by remember(savedCustomerInfo.phone, userProfile?.phone) {
        mutableStateOf(savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() })
    }
    var addressNote by remember(savedCustomerInfo.addressNote, userProfile?.addressNote) {
        mutableStateOf(savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() })
    }
    var capturedLocation by remember(savedCustomerInfo.latitude, savedCustomerInfo.longitude) {
        mutableStateOf(
            if (savedCustomerInfo.latitude != null && savedCustomerInfo.longitude != null) {
                CapturedLocation(
                    latitude = savedCustomerInfo.latitude,
                    longitude = savedCustomerInfo.longitude,
                    addressText = savedCustomerInfo.locationAddress
                )
            } else null
        )
    }
    val enabledWallets = remember(storeSettings) {
        PrepaymentWallet.entries.filter { storeSettings.isWalletEnabled(it) }
    }
    var isPrepayment by remember { mutableStateOf(!storeSettings.enableCod && enabledWallets.isNotEmpty()) }
    // সেন্ড মানি মাধ্যমগুলো এক বাটনের ভিতরে (#২৮) — ট্যাপ করলে খুলবে।
    var sendMoneyExpanded by remember {
        mutableStateOf(!storeSettings.enableCod && enabledWallets.isNotEmpty())
    }
    LaunchedEffect(isPrepayment) {
        if (isPrepayment) sendMoneyExpanded = true
    }
    var selectedWallet by remember {
        mutableStateOf(enabledWallets.firstOrNull() ?: PrepaymentWallet.BKASH)
    }
    LaunchedEffect(storeSettings.enableCod, enabledWallets) {
        if (isPrepayment && enabledWallets.isNotEmpty() && selectedWallet !in enabledWallets) {
            selectedWallet = enabledWallets.first()
        } else if (isPrepayment && enabledWallets.isEmpty() && storeSettings.enableCod) {
            isPrepayment = false
        } else if (!isPrepayment && !storeSettings.enableCod && enabledWallets.isNotEmpty()) {
            isPrepayment = true
            selectedWallet = enabledWallets.first()
        }
    }
    var senderPhone by remember(savedCustomerInfo.phone) {
        mutableStateOf(savedCustomerInfo.phone)
    }
    var transactionId by remember { mutableStateOf("") }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var isVerifyingSubmit by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }
    var reviewTargetOrder by remember { mutableStateOf<Order?>(null) }

    val sendMoneyNumber = storeSettings.numberForWallet(selectedWallet)

    val captureAndAutoSaveLocation: () -> Unit = {
        scope.launch {
            isFetchingLocation = true
            locationError = null
            LocationHelper.fetchCurrentLocation(context)
                .onSuccess { loc ->
                    capturedLocation = loc
                    val nextAddress = if (addressNote.isBlank()) {
                        loc.addressText.take(180)
                    } else {
                        addressNote
                    }
                    addressNote = nextAddress
                    onSaveLocalCustomerInfo(
                        savedCustomerInfo.copy(
                            name = name.trim().take(60),
                            phone = normalizeCustomerPhoneDigits(phone).take(20),
                            deliveryArea = null,
                            addressNote = nextAddress.trim().take(200),
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            locationAddress = loc.addressText.trim().take(300)
                        )
                    )
                    onShowMessage("বর্তমান GPS লোকেশন যুক্ত ও সংরক্ষণ হয়েছে")
                }
                .onFailure { err ->
                    val msg = err.message ?: "লোকেশন পাওয়া যায়নি"
                    locationError = msg
                    onShowMessage(msg)
                }
            isFetchingLocation = false
        }
    }

    val gpsResolutionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            captureAndAutoSaveLocation()
        } else {
            isFetchingLocation = false
            val msg = "GPS চালু না করায় লোকেশন নেওয়া যায়নি, হাতে ঠিকানা লিখুন"
            locationError = msg
            onShowMessage(msg)
        }
    }

    val ensureGpsAndCapture: () -> Unit = {
        scope.launch {
            isFetchingLocation = true
            locationError = null
            if (!LocationHelper.isLocationServiceEnabled(context)) {
                val prompt = LocationHelper.resolveGpsSettings(context)
                if (prompt != null) {
                    gpsResolutionLauncher.launch(prompt)
                } else {
                    captureAndAutoSaveLocation()
                }
            } else {
                captureAndAutoSaveLocation()
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            ensureGpsAndCapture()
        } else {
            val msg = "লোকেশন পারমিশন দেওয়া হয়নি, হাতে ঠিকানা লিখুন"
            locationError = msg
            onShowMessage(msg)
        }
    }

    LaunchedEffect(userProfile, savedCustomerInfo) {
        if (name.isBlank()) {
            name = savedCustomerInfo.name.ifBlank { userProfile?.name.orEmpty() }
        }
        if (phone.isBlank()) {
            phone = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
        }
        if (addressNote.isBlank()) {
            addressNote = savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() }
        }
        if (capturedLocation == null && savedCustomerInfo.latitude != null && savedCustomerInfo.longitude != null) {
            capturedLocation = CapturedLocation(
                latitude = savedCustomerInfo.latitude,
                longitude = savedCustomerInfo.longitude,
                addressText = savedCustomerInfo.locationAddress
            )
        }
    }

    val totalAmount = remember(cartItems) { cartItems.sumOf { it.subtotal } }
    val deliveryFee = remember(totalAmount, storeSettings) {
        storeSettings.calculateDeliveryFee(totalAmount.toDouble()).roundToInt()
    }
    val grandTotal = totalAmount + deliveryFee

    // ছাড় (#২১-গ — চূড়ান্ত নিয়ম): শুধু এই একক অর্ডারের মোটের উপর —
    // প্রতি discountBlockBdt টাকায় discountAmountBdt টাকা ছাড়।
    // আগের অর্ডারের মোট আর গোনা হয় না, তাই myOrders লোডের উপর নির্ভর নেই।
    // এই ছাড়ের কথা কার্ট/চেকআউট ছাড়া আর কোথাও দেখানো হয় না।
    val loyaltyDiscount = remember(grandTotal, storeSettings) {
        if (cartItems.isNotEmpty()) {
            LoyaltyDiscount.discountForOrder(
                grandTotal.toDouble(),
                enabled = storeSettings.discountEnabled,
                blockBdt = storeSettings.discountBlockBdt,
                amountBdt = storeSettings.discountAmountBdt
            )
        } else 0
    }
    // পরের মাইলফলক পর্যন্ত বাকি টাকা ও তখনকার ছাড় — শুধু এই অর্ডারের হিসাবে।
    val loyaltyNudge = remember(grandTotal, storeSettings) {
        if (cartItems.isNotEmpty()) {
            LoyaltyDiscount.nextMilestone(
                grandTotal.toDouble(),
                enabled = storeSettings.discountEnabled,
                blockBdt = storeSettings.discountBlockBdt,
                amountBdt = storeSettings.discountAmountBdt
            )
        } else null
    }
    // ছাড়ের পর আসল পরিশোধযোগ্য মোট।
    val payableTotal = (grandTotal - loyaltyDiscount).coerceAtLeast(0)
    val deliveryChargeLabel = remember(totalAmount, storeSettings) {
        storeSettings.resolveDeliveryChargeText(totalAmount.toDouble())
    }
    val deliveryRuleBanner = remember(totalAmount, storeSettings) {
        if (storeSettings.showCartDeliveryRuleBanner) {
            storeSettings.deliveryRuleBannerText(totalAmount.toDouble())
        } else null
    }

    LazyColumn(
        contentPadding = PaddingValues(12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = storeSettings.cartTitle.ifBlank { "আমার বাজারের কার্ট" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                if (sectionCopy.cartHeadline.isNotBlank()) {
                    Text(
                        text = sectionCopy.cartHeadline,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                if (sectionCopy.cartDescription.isNotBlank()) {
                    Text(
                        text = sectionCopy.cartDescription,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        if (cartItems.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(48.dp)
                        )
                        Text(
                            text = "আপনার কার্ট এখন খালি",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "হোম পেজ থেকে টাটকা পণ্য কার্টে যোগ করুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            // ধাপ ১ — আপনার পণ্য (#২৪): নম্বরযুক্ত শিরোনামে গোছানো।
            item {
                CartStepHeader(
                    step = "১",
                    title = "আপনার পণ্য",
                    subtitle = "${cartItems.size} টি পণ্য • পরিমাণ বদলাতে স্টেপার ব্যবহার করুন"
                )
            }
            items(cartItems, key = { it.product.id }) { item ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(10.dp)
                    ) {
                        ProductThumbnail(
                            imageKey = item.product.imageKey,
                            customImageBase64 = item.product.customImageBase64,
                            contentDescription = item.product.name,
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = item.product.minQuantityBadge(),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = formatTaka(item.subtotal),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (item.product.isOfferAppliedFor(item.quantity)) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "অফার যুক্ত",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                        }
                        // কমপ্যাক্ট পরিমাণ স্টেপার (− পরিমাণ +) ও বাদ দেওয়ার বোতাম —
                        // তিনটি আলাদা বোতাম ছড়ানো নয়, এক জায়গায় গোছানো (#২৪)।
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = { onRemove(item.product.id) },
                                modifier = Modifier
                                    .size(36.dp)
                                    .testTag("cart_remove_${item.product.id}")
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "বাদ দিন",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            PremiumQuantityStepper(
                                quantityText = item.formattedQuantity,
                                onIncrement = { onIncrement(item.product.id) },
                                onDecrement = { onDecrement(item.product.id) },
                                modifier = Modifier.width(120.dp)
                            )
                        }
                    }
                }
            }

            // ধাপ ২ — বিলের হিসাব (#২৪)।
            item {
                CartStepHeader(
                    step = "২",
                    title = "বিলের হিসাব",
                    subtitle = "পণ্যের মূল্য, ডেলিভারি চার্জ ও ছাড়"
                )
            }

            // Bill Summary
            item {
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        if (deliveryRuleBanner != null) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.padding(10.dp)
                                ) {
                                    Text(
                                        text = deliveryRuleBanner,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    if (storeSettings.freeDeliveryMinOrderBdt > 0.0) {
                                        LinearProgressIndicator(
                                            progress = { storeSettings.freeDeliveryProgress(totalAmount.toDouble()) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                        )
                                    }
                                }
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("পণ্যের মোট মূল্য", style = MaterialTheme.typography.bodyLarge)
                            Text(
                                formatTaka(totalAmount),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("ডেলিভারি চার্জ", style = MaterialTheme.typography.bodyLarge)
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = deliveryChargeLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Payments,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("পেমেন্ট পদ্ধতি", style = MaterialTheme.typography.bodyLarge)
                            }
                            Text(
                                text = if (isPrepayment) {
                                    "${selectedWallet.buildPaymentMethodTitle()} ($sendMoneyNumber)"
                                } else {
                                    PrepaymentWallet.COD_PAYMENT_METHOD
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        // ছাড় (#২১-গ) — শুধু এই রানিং অর্ডারেই দেখাবে।
                        if (loyaltyDiscount > 0) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = LoyaltyDiscount.discountLabel(
                                        storeSettings.discountBlockBdt,
                                        storeSettings.discountAmountBdt
                                    ),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "−${formatTaka(loyaltyDiscount)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (loyaltyNudge != null) {
                            val (remainingAmount, nextDiscount) = loyaltyNudge
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "আর মাত্র ${formatTaka(remainingAmount)} টাকার প্রোডাক্ট অর্ডার করলেই আপনি ৳$nextDiscount ছাড় পাবেন",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                )
                            }
                        }
                        HorizontalDivider()
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                "সর্বমোট পরিশোধযোগ্য",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                formatTaka(payableTotal),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // ধাপ ৩ — ডেলিভারি তথ্য (#২৪): শিরোনাম কার্ডের বাইরে, ধাপের আকারে।
            item {
                CartStepHeader(
                    step = "৩",
                    title = "ডেলিভারি তথ্য",
                    subtitle = "নাম, মোবাইল, ঠিকানা ও লোকেশন"
                )
            }

            // Direct Checkout Form
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; formError = null },
                            label = { Text("আপনার নাম *") },
                            placeholder = {
                                Text(
                                    text = "আপনার নাম লিখুন",
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; formError = null },
                            label = { Text("মোবাইল নাম্বার *") },
                            placeholder = {
                                Text(
                                    text = "মোবাইল নাম্বার",
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )
                        OutlinedTextField(
                            value = addressNote,
                            onValueChange = { addressNote = it },
                            label = { Text("বাড়ি / রাস্তার ঠিকানা") },
                            placeholder = {
                                Text(
                                    text = "বাসা নং, রোড বা পরিচিত স্থান লিখুন",
                                    fontWeight = FontWeight.Normal,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                                )
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Current GPS Location capture card with Play Services turn-on prompt
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (capturedLocation != null) {
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            border = BorderStroke(
                                1.dp,
                                if (capturedLocation != null) {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                val loc = capturedLocation
                                if (loc == null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.MyLocation,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "বর্তমান লোকেশন (GPS)",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "লোকেশন দিলে ডেলিভারি কর্মী আপনার ঠিকানা সহজে খুঁজে পাবে",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (LocationHelper.hasLocationPermission(context)) {
                                                    ensureGpsAndCapture()
                                                } else {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                }
                                            },
                                            enabled = !isFetchingLocation && !isBusy && !isVerifyingSubmit,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.testTag("checkout_capture_location_button")
                                        ) {
                                            if (isFetchingLocation) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("খুঁজছে...")
                                            } else {
                                                Text("লোকেশন নিন")
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "বর্তমান লোকেশন যুক্ত হয়েছে",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = loc.addressText,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (LocationHelper.hasLocationPermission(context)) {
                                                    ensureGpsAndCapture()
                                                } else {
                                                    locationPermissionLauncher.launch(
                                                        arrayOf(
                                                            Manifest.permission.ACCESS_FINE_LOCATION,
                                                            Manifest.permission.ACCESS_COARSE_LOCATION
                                                        )
                                                    )
                                                }
                                            },
                                            enabled = !isFetchingLocation
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Refresh,
                                                contentDescription = "লোকেশন রিফ্রেশ করুন",
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        IconButton(onClick = { capturedLocation = null }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "লোকেশন বাদ দিন",
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }

                                if (!locationError.isNullOrBlank()) {
                                    Text(
                                        text = locationError.orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }

                        // ডেলিভারি তথ্য ও পেমেন্ট — দুটো আলাদা অংশ বোঝাতে বিভাজক (#২৪)।
                        HorizontalDivider()

                        // Payment Method Selection: COD (Default) + bKash / Nagad / Rocket Prepayment with dedicated numbers
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.padding(14.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = sectionCopy.checkoutTitle.ifBlank { "পেমেন্ট পদ্ধতি নির্বাচন করুন" },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = sectionCopy.checkoutDescription.ifBlank {
                                                "ডিফল্ট ক্যাশ অন ডেলিভারি অথবা বিকাশ / নগদ / রকেট বেছে নিন"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    if (storeSettings.enableCod) {
                                        val codSelected = !isPrepayment
                                        Surface(
                                            onClick = {
                                                isPrepayment = false
                                                formError = null
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (codSelected) {
                                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                if (codSelected) 1.5.dp else 1.dp,
                                                if (codSelected) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("payment_cod_chip")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "ক্যাশ অন ডেলিভারি (বাই ডিফল্ট)",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (codSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = "পণ্য হাতে পেয়ে ডেলিভারিম্যানের কাছে টাকা পরিশোধ করুন",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (codSelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    // সেন্ড মানি মাধ্যমগুলো এক বাটনের ভিতরে (#২৮) —
                                    // ট্যাপ করলে ভিতরে বিকাশ / নগদ / রকেট দেখাবে।
                                    if (enabledWallets.isNotEmpty()) {
                                        val sendMoneySelected = isPrepayment
                                        Surface(
                                            onClick = {
                                                sendMoneyExpanded = !sendMoneyExpanded
                                                formError = null
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = if (sendMoneySelected) {
                                                MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            border = BorderStroke(
                                                if (sendMoneySelected) 1.5.dp else 1.dp,
                                                if (sendMoneySelected) MaterialTheme.colorScheme.secondary
                                                else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("payment_send_money_button")
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "সেন্ড মানি (বিকাশ / নগদ / রকেট)",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (sendMoneySelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                                    )
                                                    Text(
                                                        text = if (sendMoneySelected) {
                                                            "${selectedWallet.labelBn} বেছে নেওয়া হয়েছে — ${storeSettings.numberForWallet(selectedWallet)}"
                                                        } else {
                                                            "ট্যাপ করে পেমেন্ট মাধ্যম বেছে নিন"
                                                        },
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                                if (sendMoneySelected) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.CheckCircle,
                                                        contentDescription = null,
                                                        tint = MaterialTheme.colorScheme.secondary
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                }
                                                Icon(
                                                    imageVector = if (sendMoneyExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                                    contentDescription = if (sendMoneyExpanded) "বন্ধ করুন" else "খুলুন",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        AnimatedVisibility(visible = sendMoneyExpanded) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                FlowRow(
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    enabledWallets.forEach { wallet ->
                                                val walletSelected = isPrepayment && selectedWallet == wallet
                                                val walletNumber = storeSettings.numberForWallet(wallet)
                                                Surface(
                                                    onClick = {
                                                        isPrepayment = true
                                                        selectedWallet = wallet
                                                        formError = null
                                                    },
                                                    shape = RoundedCornerShape(14.dp),
                                                    color = if (walletSelected) {
                                                        MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f)
                                                    } else {
                                                        MaterialTheme.colorScheme.surface
                                                    },
                                                    border = BorderStroke(
                                                        if (walletSelected) 1.5.dp else 1.dp,
                                                        if (walletSelected) MaterialTheme.colorScheme.secondary
                                                        else MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                                                    ),
                                                    modifier = Modifier
                                                        .defaultMinSize(minHeight = 48.dp)
                                                        .testTag("wallet_chip_${wallet.name.lowercase()}")
                                                ) {
                                                    Column(
                                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                                                    ) {
                                                        Text(
                                                            text = "${wallet.labelBn} (${wallet.brandLabel})",
                                                            style = MaterialTheme.typography.labelLarge,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (walletSelected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface
                                                        )
                                                        Text(
                                                            text = walletNumber,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                            }
                                        }
                                    }
                                }

                                if (isPrepayment && enabledWallets.isNotEmpty()) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(6.dp),
                                                modifier = Modifier.padding(12.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${selectedWallet.labelBn} সেন্ড মানি (Send Money) নাম্বার",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Text(
                                                            text = sendMoneyNumber,
                                                            style = MaterialTheme.typography.titleLarge,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                                        )
                                                        Text(
                                                            text = "${selectedWallet.labelBn} Personal • Send Money",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                                        )
                                                    }
                                                    OutlinedButton(
                                                        onClick = {
                                                            clipboardManager.setText(AnnotatedString(sendMoneyNumber))
                                                            onShowMessage("সেন্ড মানি নাম্বার কপি হয়েছে: $sendMoneyNumber")
                                                        },
                                                        shape = RoundedCornerShape(12.dp),
                                                        modifier = Modifier.testTag("copy_send_money_number_button")
                                                    ) {
                                                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("কপি")
                                                    }
                                                }
                                                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                                Text(
                                    text = "আপনার ${selectedWallet.labelBn} অ্যাপ থেকে $sendMoneyNumber নাম্বারে মোট ${formatTaka(payableTotal)} সেন্ড মানি (Send Money) করে নিচে প্রেরক নাম্বার ও TrxID দিন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }

                        OutlinedTextField(
                            value = senderPhone,
                            onValueChange = { senderPhone = it; formError = null },
                            label = { Text("যে নাম্বার থেকে টাকা পাঠিয়েছেন") },
                            placeholder = { Text("প্রেরকের মোবাইল নাম্বার (ঐচ্ছিক)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prepay_sender_phone_input")
                        )
                        OutlinedTextField(
                            value = transactionId,
                            onValueChange = { transactionId = it; formError = null },
                            label = { Text("Transaction ID (TrxID) *") },
                            placeholder = { Text("টাকা পাঠানোর পর পাওয়া TrxID লিখুন") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prepay_trx_id_input")
                        )
                    }
                }

                                val paymentQrs = remember(qrLinks) {
                                    qrLinks.filter { it.matchesPlacement("payment") }.sortedBy { it.sortOrder }
                                }
                                if (paymentQrs.isNotEmpty()) {
                                    HorizontalDivider()
                                    Text(
                                        text = sectionCopy.qrSectionTitle.ifBlank { "পেমেন্ট লিংক" },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    LazyRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        items(paymentQrs, key = { it.id }) { qrItem ->
                                            val cBmp = remember(qrItem.customImageBase64) {
                                                MediaHelper.decodeBase64ToBitmap(qrItem.customImageBase64)
                                            }
                                            Surface(
                                                onClick = {
                                                    if (qrItem.targetUrl.isNotBlank()) {
                                                        runCatching {
                                                            context.startActivity(
                                                                Intent(
                                                                    Intent.ACTION_VIEW,
                                                                    Uri.parse(qrItem.targetUrl.trim())
                                                                )
                                                            )
                                                        }.onFailure {
                                                            onShowMessage("লিংক খোলা যায়নি")
                                                        }
                                                    }
                                                },
                                                shape = RoundedCornerShape(12.dp),
                                                color = MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                                                modifier = Modifier
                                                    .width(126.dp)
                                                    .testTag("payment_qr_card_${qrItem.id}")
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                                    modifier = Modifier.padding(8.dp)
                                                ) {
                                                    if (cBmp != null) {
                                                        Image(
                                                            bitmap = cBmp.asImageBitmap(),
                                                            contentDescription = qrItem.title,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier.size(72.dp)
                                                        )
                                                    } else {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Link,
                                                            contentDescription = qrItem.title,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(44.dp)
                                                        )
                                                    }
                                                    Text(
                                                        text = qrItem.title.ifBlank { "পেমেন্ট লিংক" },
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

        if (formError != null) {
            Text(
                text = formError!!,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error
            )
        }

        Button(
            onClick = {
                val cleanName = name.trim()
                val cleanPhone = normalizeCustomerPhoneDigits(phone)
                val cleanSender = normalizeCustomerPhoneDigits(senderPhone)
                val cleanTrx = transactionId.trim()
                when {
                    storeSettings.minOrderAmountBdt > 0.0 && totalAmount < storeSettings.minOrderAmountBdt -> {
                        formError = "অর্ডার করতে কমপক্ষে ৳${storeSettings.minOrderAmountBdt.roundToInt()} টাকার পণ্য নিন"
                    }
                    cleanName.isEmpty() -> formError = "আপনার নাম লিখুন"
                    cleanPhone.length < 5 -> formError = "সঠিক মোবাইল নাম্বার লিখুন"
                    isPrepayment && cleanTrx.length < 4 -> {
                        formError = "${selectedWallet.labelBn}-এ সেন্ড মানি করে সঠিক Transaction ID (TrxID) লিখুন"
                    }
                    else -> {
                                        formError = null
                                        val cleanAddress = addressNote.trim()
                                        val payType = if (isPrepayment) "PREPAYMENT" else "COD"
                                        val payWallet = if (isPrepayment) selectedWallet.labelBn else ""
                                        val payNum = if (isPrepayment) sendMoneyNumber else ""
                                        val paySender = if (isPrepayment) cleanSender else ""
                                        val payTrx = if (isPrepayment) cleanTrx else ""

                                        onSaveLocalCustomerInfo(
                                            SavedCustomerInfo(
                                                name = cleanName.take(60),
                                                phone = cleanPhone.take(20),
                                                deliveryArea = null,
                                                addressNote = cleanAddress.take(200),
                                                latitude = capturedLocation?.latitude,
                                                longitude = capturedLocation?.longitude,
                                                locationAddress = capturedLocation?.addressText.orEmpty()
                                            )
                                        )
                                        if (isAuthenticated) {
                                            onPlaceOrder(
                                                cleanName,
                                                cleanPhone,
                                                null,
                                                cleanAddress,
                                                capturedLocation?.latitude,
                                                capturedLocation?.longitude,
                                                capturedLocation?.addressText.orEmpty(),
                                                payType,
                                                payWallet,
                                                payNum,
                                                paySender,
                                                payTrx
                                            )
                                        } else {
                                            isVerifyingSubmit = true
                                            onPendingGuestOrderSubmit(
                                                PendingOrderDraft(
                                                    customerName = cleanName,
                                                    customerPhone = cleanPhone,
                                                    deliveryArea = null,
                                                    addressNote = cleanAddress,
                                                    latitude = capturedLocation?.latitude,
                                                    longitude = capturedLocation?.longitude,
                                                    locationAddress = capturedLocation?.addressText.orEmpty(),
                                                    paymentType = payType,
                                                    paymentWallet = payWallet,
                                                    paymentNumber = payNum,
                                                    paymentSenderPhone = paySender,
                                                    paymentTransactionId = payTrx
                                                )
                                            )
                                            onGoogleSignInClicked(
                                                context = context,
                                                credentialManager = credentialManager,
                                                onAuthSuccess = {
                                                    isVerifyingSubmit = false
                                                    onAuthSuccess()
                                                },
                                                onAuthError = { err ->
                                                    isVerifyingSubmit = false
                                                    formError = err
                                                    onAuthError(err)
                                                },
                                                scope = scope,
                                                onAuthCancelled = {
                                                    isVerifyingSubmit = false
                                                    val cancelMsg = "অর্ডার পাঠাতে Google নিশ্চিত করা হয়নি। ফোনের Google অ্যাকাউন্ট দিয়ে আবার চেষ্টা করুন।"
                                                    formError = cancelMsg
                                                    onAuthError(cancelMsg)
                                                }
                                            )
                                        }
                                    }
                                }
                            },
                            enabled = !isBusy && !isVerifyingSubmit,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("place_order_button")
                        ) {
                            if (isBusy || isVerifyingSubmit) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    color = Color.White,
                                    strokeWidth = 2.5.dp
                                )
                            } else {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isPrepayment) {
                                        "প্রিপেমেন্ট অর্ডার কনফার্ম (${formatTaka(payableTotal)})"
                                    } else {
                                        "অর্ডার কনফার্ম করুন (${formatTaka(payableTotal)})"
                                    },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (!isAuthenticated) {
                            Text(
                                text = "কোনো সাইন-আপ বা OTP ছাড়াই অর্ডার পাঠানো যাবে—প্রথমবার অর্ডারে শুধু ১-ট্যাপ Google নিশ্চিত হবে।",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // My Orders Section
        if (isAuthenticated && myOrders.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(6.dp))
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.AutoMirrored.Rounded.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "${sectionCopy.ordersSectionTitle.ifBlank { "আমার অর্ডারসমূহ" }} (${myOrders.size})",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (sectionCopy.ordersSectionDesc.isNotBlank()) {
                        Text(
                            text = sectionCopy.ordersSectionDesc,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            items(myOrders, key = { it.id }) { order ->
                val status = OrderStatus.fromRaw(order.status)
                val orderHeading = if (order.deliveryArea.isNotBlank()) {
                    "${order.deliveryArea} • ${formatTaka(order.totalAmount)}"
                } else {
                    "হোম ডেলিভারি • ${formatTaka(order.totalAmount)}"
                }
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = orderHeading,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = status.labelBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = order.itemsSummary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${order.deliveryChargeText} • ${order.paymentMethod}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (order.paymentType == "PREPAYMENT" && order.paymentTransactionId.isNotBlank()) {
                            Text(
                                text = "TrxID: ${order.paymentTransactionId}${if (order.paymentSenderPhone.isNotBlank()) " • প্রেরক: ${order.paymentSenderPhone}" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (order.latitude != null && order.longitude != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = order.locationAddress.ifBlank { "GPS লোকেশন সংযুক্ত" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (status == OrderStatus.PENDING) {
                            OutlinedButton(
                                onClick = { onCancelOrder(order.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.padding(top = 4.dp)
                            ) {
                                Text("অর্ডার বাতিল করুন", color = MaterialTheme.colorScheme.error)
                            }
                        } else if (status == OrderStatus.DELIVERED && order.items.isNotEmpty()) {
                            OutlinedButton(
                                onClick = { reviewTargetOrder = order },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .padding(top = 4.dp)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("review_delivered_order_${order.id}")
                            ) {
                                Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("পণ্যের রিভিউ দিন")
                            }
                        }
                    }
                }
            }
        }
    }

    val orderForReview = reviewTargetOrder
    if (orderForReview != null) {
        DeliveredOrderReviewDialog(
            order = orderForReview,
            existingProductReviews = productReviews,
            onDismiss = { reviewTargetOrder = null },
            onSubmit = { productId, productName, reviewerName, rating, comment, onDone ->
                onSubmitProductReview(
                    orderForReview.id,
                    productId,
                    productName,
                    reviewerName,
                    rating,
                    comment,
                    onDone
                )
            },
            onShowMessage = onShowMessage
        )
    }

}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeliveredOrderReviewDialog(
    order: Order,
    existingProductReviews: List<ProductReview>,
    onDismiss: () -> Unit,
    onSubmit: (productId: String, productName: String, reviewerName: String, rating: Int, comment: String, onDone: () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val lineItems = remember(order.id, order.items) {
        order.items.mapNotNull { item ->
            val pid = (item["productId"] as? String).orEmpty()
            val pname = (item["name"] as? String).orEmpty()
            val qtyText = (item["quantityText"] as? String).orEmpty()
            if (pid.isNotBlank() && pname.isNotBlank()) Triple(pid, pname, qtyText) else null
        }
    }
    var selectedItem by remember(order.id) { mutableStateOf(lineItems.firstOrNull()) }
    var reviewerName by remember(order.id) { mutableStateOf(order.customerName.ifBlank { "সম্মানিত ক্রেতা" }) }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    // রিভিউ প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = "ডেলিভারি হওয়া পণ্যের রিভিউ",
        onBack = onDismiss,
        saveLabel = "রিভিউ জমা দিন",
        cancelLabel = "বন্ধ করুন",
        saveEnabled = lineItems.isNotEmpty() && !isSubmitting,
        isBusy = isSubmitting,
        onSave = {
            val target = selectedItem
            val cleanName = reviewerName.trim()
            if (target == null || cleanName.isEmpty()) {
                onShowMessage("পণ্য ও আপনার নাম দিন")
            } else {
                isSubmitting = true
                onSubmit(target.first, target.second, cleanName, rating, comment.trim()) {
                    isSubmitting = false
                    onDismiss()
                }
            }
        }
    ) {
                if (lineItems.isEmpty()) {
                    Text("এই অর্ডারে রিভিউ দেওয়ার মতো পণ্য পাওয়া যায়নি।")
                } else {
                    Text("কোন পণ্যটির রিভিউ দিতে চান:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        lineItems.forEach { triple ->
                            val alreadyReviewed = existingProductReviews.any {
                                it.orderId == order.id && it.productId == triple.first
                            }
                            FilterChip(
                                selected = selectedItem?.first == triple.first,
                                onClick = { selectedItem = triple },
                                label = {
                                    Text(if (alreadyReviewed) "${triple.second} (দেওয়া হয়েছে)" else triple.second)
                                }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = reviewerName,
                        onValueChange = { reviewerName = it },
                        label = { Text("আপনার নাম *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("রেটিং দিন:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        for (i in 1..5) {
                            IconButton(
                                onClick = { rating = i },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    imageVector = if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                    contentDescription = "$i স্টার",
                                    tint = if (i <= rating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = comment,
                        onValueChange = { comment = it },
                        label = { Text("মন্তব্য লিখুন (ঐচ্ছিক)") },
                        placeholder = { Text("পণ্যের মান ও তাজাভাব কেমন ছিল?") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
    }
}

/**
 * কার্ট/চেকআউটের ধাপের শিরোনাম (#২৪) — নম্বরযুক্ত বৃত্ত + শিরোনাম,
 * যাতে কার্টের অংশগুলো (পণ্য → বিল → ডেলিভারি → পেমেন্ট) গোছানো লাগে।
 */
@Composable
private fun CartStepHeader(
    step: String,
    title: String,
    subtitle: String? = null,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier.fillMaxWidth()
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = step,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
