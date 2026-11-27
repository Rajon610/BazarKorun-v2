package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ShoppingCart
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.CartItem
import com.example.data.model.DeliveryArea
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PendingOrderDraft
import com.example.data.model.UserProfile
import com.example.data.model.formatTaka
import com.example.data.model.normalizeCustomerPhoneDigits
import com.example.ui.components.ProductThumbnail
import com.example.util.CapturedLocation
import com.example.util.LocationHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CartCheckoutScreen(
    cartItems: List<CartItem>,
    isAuthenticated: Boolean,
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    defaultName: String,
    myOrders: List<Order>,
    isBusy: Boolean,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onRemove: (String) -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onPlaceOrder: (
        name: String,
        phone: String,
        area: DeliveryArea,
        address: String,
        latitude: Double?,
        longitude: Double?,
        locationAddress: String
    ) -> Unit,
    onPendingGuestOrderSubmit: (PendingOrderDraft) -> Unit,
    onCancelOrder: (String) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
    var selectedArea by remember(savedCustomerInfo.deliveryArea, userProfile?.deliveryArea) {
        mutableStateOf(
            when {
                !userProfile?.deliveryArea.isNullOrBlank() -> DeliveryArea.fromTitle(userProfile.deliveryArea)
                savedCustomerInfo.hasSavedDetails -> savedCustomerInfo.deliveryArea
                else -> DeliveryArea.POLLI_BIDYUT
            }
        )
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
    var isFetchingLocation by remember { mutableStateOf(false) }
    var isVerifyingSubmit by remember { mutableStateOf(false) }
    var locationError by remember { mutableStateOf<String?>(null) }
    var formError by remember { mutableStateOf<String?>(null) }

    val startLocationCapture: () -> Unit = {
        scope.launch {
            isFetchingLocation = true
            locationError = null
            LocationHelper.fetchCurrentLocation(context)
                .onSuccess { loc ->
                    capturedLocation = loc
                    if (addressNote.isBlank()) {
                        addressNote = loc.addressText.take(180)
                    }
                    onSaveLocalCustomerInfo(
                        savedCustomerInfo.copy(
                            name = name.trim(),
                            phone = normalizeCustomerPhoneDigits(phone),
                            deliveryArea = selectedArea,
                            addressNote = addressNote.trim(),
                            latitude = loc.latitude,
                            longitude = loc.longitude,
                            locationAddress = loc.addressText
                        )
                    )
                    onShowMessage("বর্তমান লোকেশন যুক্ত ও সংরক্ষণ হয়েছে")
                }
                .onFailure { err ->
                    val msg = err.message ?: "লোকেশন পাওয়া যায়নি"
                    locationError = msg
                    onShowMessage(msg)
                }
            isFetchingLocation = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            startLocationCapture()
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

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "আমার বাজারের কার্ট",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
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
                            .padding(28.dp)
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
                            text = "হোম পেজ থেকে টাটকা সবজি কার্টে যোগ করুন",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(cartItems, key = { it.product.id }) { item ->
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
                            imageKey = item.product.imageKey,
                            customImageBase64 = item.product.customImageBase64,
                            contentDescription = item.product.name,
                            modifier = Modifier
                                .size(68.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.product.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${item.formattedQuantity} • ${item.product.minQuantityBadge()}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = formatTaka(item.subtotal),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { onDecrement(item.product.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = "কমান")
                            }
                            IconButton(
                                onClick = { onIncrement(item.product.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = "বাড়ান")
                            }
                            IconButton(
                                onClick = { onRemove(item.product.id) },
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Icon(
                                    Icons.Rounded.DeleteOutline,
                                    contentDescription = "বাদ দিন",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // Bill Summary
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
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("সবজির মোট মূল্য", style = MaterialTheme.typography.bodyLarge)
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
                                    text = "ফ্রি ডেলিভারি",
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
                                text = "ক্যাশ অন ডেলিভারি",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.secondary,
                                fontWeight = FontWeight.Bold
                            )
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
                                formatTaka(totalAmount),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Direct Checkout Form (no Sign-Up or OTP required)
            item {
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Text(
                            text = "ডেলিভারি তথ্য",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; formError = null },
                            label = { Text("আপনার নাম *") },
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
                            placeholder = { Text("017XXXXXXXX") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("checkout_phone_input")
                        )
                        Text(
                            text = "ফ্রি ডেলিভারি এরিয়া নির্বাচন করুন *",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DeliveryArea.entries.forEach { area ->
                                FilterChip(
                                    selected = selectedArea == area,
                                    onClick = { selectedArea = area },
                                    label = { Text(area.title) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                    )
                                )
                            }
                        }
                        OutlinedTextField(
                            value = addressNote,
                            onValueChange = { addressNote = it },
                            label = { Text("বাড়ি / রাস্তার ঠিকানা (ঐচ্ছিক)") },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Current GPS Location capture card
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
                                                    text = "সহজে ডেলিভারি পেতে লোকেশন দিন",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = {
                                                if (LocationHelper.hasLocationPermission(context)) {
                                                    startLocationCapture()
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
                                                    startLocationCapture()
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
                                when {
                                    cleanName.isEmpty() -> formError = "আপনার নাম লিখুন"
                                    cleanPhone.length < 5 -> formError = "সঠিক মোবাইল নাম্বার লিখুন"
                                    else -> {
                                        formError = null
                                        val cleanAddress = addressNote.trim()
                                        onSaveLocalCustomerInfo(
                                            SavedCustomerInfo(
                                                name = cleanName.take(60),
                                                phone = cleanPhone.take(20),
                                                deliveryArea = selectedArea,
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
                                                selectedArea,
                                                cleanAddress,
                                                capturedLocation?.latitude,
                                                capturedLocation?.longitude,
                                                capturedLocation?.addressText.orEmpty()
                                            )
                                        } else {
                                            isVerifyingSubmit = true
                                            onPendingGuestOrderSubmit(
                                                PendingOrderDraft(
                                                    customerName = cleanName,
                                                    customerPhone = cleanPhone,
                                                    deliveryArea = selectedArea,
                                                    addressNote = cleanAddress,
                                                    latitude = capturedLocation?.latitude,
                                                    longitude = capturedLocation?.longitude,
                                                    locationAddress = capturedLocation?.addressText.orEmpty()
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
                                    text = "অর্ডার কনফার্ম করুন (${formatTaka(totalAmount)})",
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.AutoMirrored.Rounded.ReceiptLong,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "আমার অর্ডারসমূহ (${myOrders.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            items(myOrders, key = { it.id }) { order ->
                val status = OrderStatus.fromRaw(order.status)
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
                                text = "${order.deliveryArea} • ${formatTaka(order.totalAmount)}",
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
                        if (order.latitude != null && order.longitude != null) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.LocationOn,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = order.locationAddress.ifBlank { "GPS লোকেশন যুক্ত করা আছে" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (status == OrderStatus.PENDING) {
                            OutlinedButton(
                                onClick = { onCancelOrder(order.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.align(Alignment.End)
                            ) {
                                Text("অর্ডার বাতিল করুন", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}
