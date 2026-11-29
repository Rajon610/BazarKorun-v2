package com.example.ui.components

import android.Manifest
import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SupportAgent
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.auth.ApkFingerprints
import com.example.data.auth.GoogleSignInButton
import com.example.data.auth.getInstalledApkFingerprints
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.onGoogleWebOAuthClicked
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.StoreSettings
import com.example.data.model.normalizeCustomerPhoneDigits
import com.example.ui.theme.ProfilePalette
import com.example.ui.theme.resolveProfilePalette
import com.example.util.LocationHelper
import kotlinx.coroutines.launch

@Composable
fun SavedCustomerProfileCard(
    savedInfo: SavedCustomerInfo,
    isBusy: Boolean,
    onSaveInfo: (SavedCustomerInfo) -> Unit,
    onAutoSaveGps: (SavedCustomerInfo) -> Unit = {},
    onClearInfo: () -> Unit,
    onShowMessage: (String) -> Unit,
    storeSettings: StoreSettings = StoreSettings(),
    modifier: Modifier = Modifier
) {
    val palette = resolveProfilePalette(storeSettings)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var name by remember(savedInfo.name) { mutableStateOf(savedInfo.name) }
    var phone by remember(savedInfo.phone) { mutableStateOf(savedInfo.phone) }
    var addressNote by remember(savedInfo.addressNote) { mutableStateOf(savedInfo.addressNote) }
    var latitude by remember(savedInfo.latitude) { mutableStateOf(savedInfo.latitude) }
    var longitude by remember(savedInfo.longitude) { mutableStateOf(savedInfo.longitude) }
    var locationAddress by remember(savedInfo.locationAddress) { mutableStateOf(savedInfo.locationAddress) }
    var isEditing by remember { mutableStateOf(!savedInfo.hasSavedDetails) }
    var isFetchingLocation by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(savedInfo) {
        name = savedInfo.name
        phone = savedInfo.phone
        addressNote = savedInfo.addressNote
        latitude = savedInfo.latitude
        longitude = savedInfo.longitude
        locationAddress = savedInfo.locationAddress
        if (!savedInfo.hasSavedDetails) {
            isEditing = true
        }
    }

    val captureAndAutoSaveLocation: () -> Unit = {
        scope.launch {
            isFetchingLocation = true
            formError = null
            LocationHelper.fetchCurrentLocation(context)
                .onSuccess { loc ->
                    latitude = loc.latitude
                    longitude = loc.longitude
                    locationAddress = loc.addressText
                    val nextAddressNote = if (addressNote.isBlank()) {
                        loc.addressText.take(180)
                    } else {
                        addressNote
                    }
                    addressNote = nextAddressNote
                    val updated = SavedCustomerInfo(
                        name = name.trim().take(60),
                        phone = normalizeCustomerPhoneDigits(phone).take(20),
                        deliveryArea = null,
                        addressNote = nextAddressNote.trim().take(200),
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        locationAddress = loc.addressText.trim().take(300)
                    )
                    onAutoSaveGps(updated)
                    onShowMessage("বর্তমান GPS লোকেশন স্বয়ংক্রিয়ভাবে সংরক্ষিত হয়েছে")
                }
                .onFailure { err ->
                    val msg = err.message ?: "লোকেশন পাওয়া যায়নি"
                    formError = msg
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
            formError = msg
            onShowMessage(msg)
        }
    }

    val ensureGpsAndCapture: () -> Unit = {
        scope.launch {
            isFetchingLocation = true
            formError = null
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
            formError = msg
            onShowMessage(msg)
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = palette.textPrimary,
        unfocusedTextColor = palette.textPrimary,
        cursorColor = palette.accent,
        focusedBorderColor = palette.accent,
        unfocusedBorderColor = palette.divider,
        focusedContainerColor = palette.cardAltBg,
        unfocusedContainerColor = palette.cardAltBg,
        focusedLeadingIconColor = palette.accent,
        unfocusedLeadingIconColor = palette.textMuted,
        focusedLabelColor = palette.accent,
        unfocusedLabelColor = palette.textMuted,
        focusedPlaceholderColor = palette.textMuted.copy(alpha = 0.65f),
        unfocusedPlaceholderColor = palette.textMuted.copy(alpha = 0.65f)
    )

    Box(contentAlignment = Alignment.Center, modifier = modifier.fillMaxWidth()) {
        Surface(
            shape = RoundedCornerShape(26.dp),
            color = palette.cardBg,
            shadowElevation = if (palette.isDark) 6.dp else 3.dp,
            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .animateContentSize(animationSpec = spring(dampingRatio = 0.86f, stiffness = 380f))
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isEditing && savedInfo.hasSavedDetails) {
                    SavedCustomerDetailsMenuView(
                        savedInfo = savedInfo,
                        palette = palette,
                        cardTitle = storeSettings.savedInfoCardTitle.ifBlank { "সংরক্ষিত কাস্টমার তথ্য" },
                        onEditClick = {
                            formError = null
                            isEditing = true
                        },
                        onClearClick = {
                            name = ""
                            phone = ""
                            addressNote = ""
                            latitude = null
                            longitude = null
                            locationAddress = ""
                            formError = null
                            isEditing = true
                            onClearInfo()
                        }
                    )
                } else {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        palette.headerGradientStart,
                                        palette.cardBg
                                    )
                                )
                            )
                            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 10.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = CircleShape,
                                color = palette.pageBg,
                                shadowElevation = 4.dp,
                                border = BorderStroke(2.dp, palette.accent),
                                modifier = Modifier
                                    .size(58.dp)
                                    .align(Alignment.Center)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                                    contentDescription = "বাজার করুন লোগো",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(2.dp)
                                        .clip(CircleShape)
                                )
                            }
                            if (savedInfo.hasSavedDetails) {
                                IconButton(
                                    onClick = {
                                        formError = null
                                        isEditing = false
                                    },
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("close_edit_customer_info_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "ফর্ম বন্ধ করুন",
                                        tint = palette.textMuted
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = if (savedInfo.hasSavedDetails) {
                                "ডেলিভারি তথ্য পরিবর্তন করুন"
                            } else {
                                storeSettings.profileDeliveryCardTitle.ifBlank { "আমার ডেলিভারি তথ্য" }
                            },
                            style = MaterialTheme.typography.titleLarge,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = storeSettings.profileDeliveryCardSubtitle.ifBlank {
                                "সাইন আপ ছাড়াই এখানে আপনার নাম, মোবাইল ও লোকেশন সংরক্ষণ করুন—অর্ডারের সময় স্বয়ংক্রিয়ভাবে পূরণ হবে।"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = palette.textMuted,
                            textAlign = TextAlign.Center
                        )
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                    ) {
                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it; formError = null },
                            label = { Text("আপনার নাম *") },
                            placeholder = {
                                Text(
                                    text = "আপনার নাম লিখুন",
                                    fontWeight = FontWeight.Normal,
                                    color = palette.textMuted.copy(alpha = 0.65f)
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("saved_info_name_input")
                        )

                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it; formError = null },
                            label = { Text("মোবাইল নাম্বার *") },
                            placeholder = {
                                Text(
                                    text = "মোবাইল নাম্বার",
                                    fontWeight = FontWeight.Normal,
                                    color = palette.textMuted.copy(alpha = 0.65f)
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Phone,
                                imeAction = ImeAction.Next
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("saved_info_phone_input")
                        )

                        OutlinedTextField(
                            value = addressNote,
                            onValueChange = { addressNote = it; formError = null },
                            label = { Text("বাড়ি / রাস্তার ঠিকানা") },
                            placeholder = {
                                Text(
                                    text = "বাসা নং, রোড বা পরিচিত স্থান লিখুন",
                                    fontWeight = FontWeight.Normal,
                                    color = palette.textMuted.copy(alpha = 0.65f)
                                )
                            },
                            leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(16.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth().testTag("saved_info_address_input")
                        )

                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = palette.cardAltBg,
                            border = BorderStroke(
                                1.dp,
                                if (latitude != null && longitude != null) {
                                    palette.secondaryAccent.copy(alpha = 0.55f)
                                } else {
                                    palette.divider
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                if (latitude == null || longitude == null) {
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
                                                tint = palette.accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column {
                                                Text(
                                                    text = "বর্তমান GPS লোকেশন",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = palette.textPrimary,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "ট্যাপ করলে GPS চালু হয়ে লোকেশন সেভ হবে",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = palette.textMuted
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
                                            enabled = !isFetchingLocation && !isBusy,
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.65f)),
                                            colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.accent),
                                            modifier = Modifier.testTag("saved_info_gps_button")
                                        ) {
                                            if (isFetchingLocation) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    color = palette.accent,
                                                    strokeWidth = 2.dp
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("খুঁজছে...")
                                            } else {
                                                Text("লোকেশন নিন", fontWeight = FontWeight.Bold)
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
                                            tint = palette.secondaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "GPS লোকেশন সংরক্ষিত",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.secondaryAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = locationAddress.ifBlank { "বর্তমান লোকেশন যুক্ত আছে" },
                                                style = MaterialTheme.typography.bodySmall,
                                                color = palette.textPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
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
                                                contentDescription = "লোকেশন রিফ্রেশ",
                                                tint = palette.accent
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                latitude = null
                                                longitude = null
                                                locationAddress = ""
                                            }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = "লোকেশন বাদ দিন",
                                                tint = palette.textMuted
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        AuthErrorBanner(formError)

                        Button(
                            onClick = {
                                val cleanName = name.trim()
                                val cleanPhone = normalizeCustomerPhoneDigits(phone)
                                when {
                                    cleanName.isEmpty() -> formError = "আপনার নাম লিখুন"
                                    cleanPhone.isNotEmpty() && !cleanPhone.matches(Regex("^(\\+?88)?01[3-9][0-9]{8}$")) ->
                                        formError = "সঠিক ১১ ডিজিটের মোবাইল নাম্বার লিখুন"
                                    else -> {
                                        formError = null
                                        isEditing = false
                                        onSaveInfo(
                                            SavedCustomerInfo(
                                                name = cleanName.take(60),
                                                phone = cleanPhone.take(20),
                                                deliveryArea = null,
                                                addressNote = addressNote.trim().take(200),
                                                latitude = latitude,
                                                longitude = longitude,
                                                locationAddress = locationAddress.trim().take(300)
                                            )
                                        )
                                    }
                                }
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = palette.accent,
                                contentColor = palette.buttonContentOnAccent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 52.dp)
                                .testTag("save_local_customer_info_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (savedInfo.hasSavedDetails) "তথ্য আপডেট করুন" else "তথ্য সংরক্ষণ করুন",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (savedInfo.hasSavedDetails) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextButton(
                                    onClick = {
                                        formError = null
                                        isEditing = false
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("বন্ধ করুন", color = palette.textMuted)
                                }
                                TextButton(
                                    onClick = {
                                        name = ""
                                        phone = ""
                                        addressNote = ""
                                        latitude = null
                                        longitude = null
                                        locationAddress = ""
                                        formError = null
                                        onClearInfo()
                                    },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("তথ্য মুছুন", color = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SavedCustomerDetailsMenuView(
    savedInfo: SavedCustomerInfo,
    palette: ProfilePalette,
    cardTitle: String = "সংরক্ষিত কাস্টমার তথ্য",
    onEditClick: () -> Unit,
    onClearClick: () -> Unit
) {
    val hasGps = savedInfo.latitude != null && savedInfo.longitude != null

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            palette.headerGradientStart,
                            palette.cardAltBg
                        )
                    )
                )
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.accent.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, palette.accent),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = cardTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "অর্ডারের সময় স্বয়ংক্রিয়ভাবে পূরণ হবে",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.secondaryAccent
                    )
                }
            }

            OutlinedButton(
                onClick = onEditClick,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.6f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = palette.accent),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("edit_saved_customer_info_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Edit,
                    contentDescription = "তথ্য এডিট করুন",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "এডিট",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(18.dp),
            color = palette.cardAltBg,
            border = BorderStroke(1.dp, palette.divider),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                SavedDetailMenuRow(
                    icon = Icons.Rounded.Person,
                    label = "কাস্টমারের নাম",
                    value = savedInfo.name.ifBlank { "দেওয়া হয়নি" },
                    palette = palette,
                    onClick = onEditClick,
                    testTag = "saved_detail_name_row"
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.divider
                )
                SavedDetailMenuRow(
                    icon = Icons.Rounded.Phone,
                    label = "মোবাইল নাম্বার",
                    value = savedInfo.phone.ifBlank { "দেওয়া হয়নি" },
                    palette = palette,
                    onClick = onEditClick,
                    testTag = "saved_detail_phone_row"
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.divider
                )
                SavedDetailMenuRow(
                    icon = Icons.Rounded.Home,
                    label = "বাড়ি / রাস্তার ঠিকানা",
                    value = savedInfo.addressNote.ifBlank { "যোগ করা হয়নি" },
                    palette = palette,
                    onClick = onEditClick,
                    testTag = "saved_detail_address_row"
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = palette.divider
                )
                SavedDetailMenuRow(
                    icon = Icons.Rounded.LocationOn,
                    label = "GPS লোকেশন",
                    value = if (hasGps) {
                        savedInfo.locationAddress.ifBlank { "বর্তমান GPS লোকেশন যুক্ত আছে" }
                    } else {
                        "যুক্ত করা হয়নি (এডিট থেকে যুক্ত করুন)"
                    },
                    badgeText = if (hasGps) "সংযুক্ত" else null,
                    palette = palette,
                    onClick = onEditClick,
                    testTag = "saved_detail_gps_row"
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
        ) {
            TextButton(
                onClick = onClearClick,
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("clear_saved_customer_info_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "সংরক্ষিত তথ্য মুছুন",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

@Composable
private fun SavedDetailMenuRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    palette: ProfilePalette,
    onClick: () -> Unit,
    testTag: String,
    badgeText: String? = null
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 11.dp)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = palette.accent.copy(alpha = 0.14f),
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = palette.textMuted
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.textPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!badgeText.isNullOrBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.secondaryAccent.copy(alpha = 0.16f)
            ) {
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondaryAccent,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}

@Composable
fun AdminEmailLoginCard(
    onAdminSignInRequested: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isLoading by remember { mutableStateOf(false) }
    var isWebOAuthLoading by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Merchant Console",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Authorized store operations & inventory access",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            AuthErrorBanner(loginError)

            ApkShaFingerprintCard()

            Button(
                onClick = {
                    loginError = null
                    isLoading = true
                    onAdminSignInRequested()
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            loginError = msg
                            onAuthError(msg)
                        },
                        scope = scope,
                        onAuthCancelled = {
                            isLoading = false
                            val msg = "১-ট্যাপ Google পপ-আপ সম্পন্ন হয়নি। নিচের ব্রাউজার লগইন ব্যবহার করুন।"
                            loginError = msg
                            onAuthError(msg)
                        }
                    )
                },
                enabled = !isLoading && !isWebOAuthLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 50.dp)
                    .testTag("admin_login_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "১-ট্যাপ Merchant Google লগইন",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            OutlinedButton(
                onClick = {
                    loginError = null
                    isWebOAuthLoading = true
                    onAdminSignInRequested()
                    onGoogleWebOAuthClicked(
                        context = context,
                        onAuthSuccess = {
                            isWebOAuthLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isWebOAuthLoading = false
                            loginError = msg
                            onAuthError(msg)
                        },
                        scope = scope
                    )
                },
                enabled = !isLoading && !isWebOAuthLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("admin_web_oauth_login_button")
            ) {
                if (isWebOAuthLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "ব্রাউজার দিয়ে Merchant লগইন",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun AdminSwitchAccountCard(
    currentEmail: String,
    onSwitchOneTap: () -> Unit,
    onSwitchWebOAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Merchant Console",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (currentEmail.isNotBlank()) {
                            "বর্তমান অ্যাকাউন্ট ($currentEmail) অনুমোদিত নয়—Merchant Gmail দিয়ে লগইন করুন"
                        } else {
                            "Authorized store operations access"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Button(
                onClick = onSwitchOneTap,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("switch_admin_one_tap_button")
            ) {
                Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "১-ট্যাপ Merchant Gmail পরিবর্তন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            OutlinedButton(
                onClick = onSwitchWebOAuth,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("switch_admin_web_oauth_button")
            ) {
                Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "ব্রাউজার দিয়ে Merchant লগইন",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }

            ApkShaFingerprintCard()
        }
    }
}

@Composable
fun InboxGoogleAccessCard(
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var isWebLoading by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f)),
        modifier = modifier.fillMaxWidth().widthIn(max = 480.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(22.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.SupportAgent,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(30.dp)
                    )
                }
            }
            Text(
                text = "সাপোর্ট মেসেজ",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Text(
                text = "অর্ডার করতে কোনো অ্যাকাউন্ট লাগে না। তবে লাইভ চ্যাট, ছবি বা ভয়েস মেসেজ পাঠাতে Google নিশ্চিত করুন।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            AuthErrorBanner(errorMsg)
            GoogleSignInButton(
                label = "১-ট্যাপ Google দিয়ে মেসেজ চালু করুন",
                onAuthSuccess = {
                    errorMsg = null
                    onAuthSuccess()
                },
                onAuthError = { msg ->
                    errorMsg = msg
                    onAuthError(msg)
                }
            )
            OutlinedButton(
                onClick = {
                    errorMsg = null
                    isWebLoading = true
                    onGoogleWebOAuthClicked(
                        context = context,
                        onAuthSuccess = {
                            isWebLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isWebLoading = false
                            errorMsg = msg
                            onAuthError(msg)
                        },
                        scope = scope
                    )
                },
                enabled = !isWebLoading,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("inbox_web_oauth_button")
            ) {
                if (isWebLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("ব্রাউজার দিয়ে Google লগইন (বিকল্প)")
                }
            }
        }
    }
}

@Composable
fun ApkShaFingerprintCard(
    modifier: Modifier = Modifier,
    onCopiedMessage: ((String) -> Unit)? = null
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var fingerprints by remember { mutableStateOf<ApkFingerprints?>(getInstalledApkFingerprints(context)) }
    var statusLabel by remember { mutableStateOf<String?>(null) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "APK SHA-1 জেনারেটর (Firebase কনফিগ)",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Package: ${fingerprints?.packageName ?: context.packageName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                TextButton(
                    onClick = {
                        fingerprints = getInstalledApkFingerprints(context)
                        statusLabel = "নতুন করে APK SHA-1 জেনারেট সম্পন্ন হয়েছে"
                        onCopiedMessage?.invoke("APK SHA-1 রিফ্রেশ হয়েছে")
                    },
                    modifier = Modifier.testTag("generate_apk_sha1_button")
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("জেনারেট", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            val fp = fingerprints
            if (fp != null) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(10.dp)
                    ) {
                        Text(
                            text = "SHA-1:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = fp.sha1,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "SHA-256:",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        Text(
                            text = fp.sha256,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(fp.sha1))
                            statusLabel = "SHA-1 কপি হয়েছে! Firebase Console-এ Paste করুন"
                            onCopiedMessage?.invoke("SHA-1 কপি হয়েছে!")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("copy_apk_sha1_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHA-1 কপি", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = {
                            clipboardManager.setText(AnnotatedString(fp.sha256))
                            statusLabel = "SHA-256 কপি হয়েছে!"
                            onCopiedMessage?.invoke("SHA-256 কপি হয়েছে!")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("copy_apk_sha256_button")
                    ) {
                        Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SHA-256 কপি", maxLines = 1)
                    }
                }
            } else {
                Text(
                    text = "এই ডিভাইসে সাইনিং সার্টিফিকেট পড়া যায়নি",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }

            if (!statusLabel.isNullOrBlank()) {
                Text(
                    text = statusLabel!!,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(errorText: String?) {
    AnimatedVisibility(visible = !errorText.isNullOrBlank(), enter = fadeIn(), exit = fadeOut()) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.errorContainer,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = errorText.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

