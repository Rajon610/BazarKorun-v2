package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.onGoogleWebOAuthClicked
import com.example.data.auth.signOutUser
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.DeliveryArea
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.ui.components.SavedCustomerProfileCard
import com.example.ui.theme.BinanceCardAlt
import com.example.ui.theme.BinanceCharcoal
import com.example.ui.theme.BinanceDivider
import com.example.ui.theme.BinanceEmerald
import com.example.ui.theme.BinanceGold
import com.example.ui.theme.BinanceObsidian
import com.example.ui.theme.BinanceTextMuted
import com.example.ui.theme.BinanceTextPrimary
import com.example.ui.theme.ErrorCrimson

private enum class SettingsModal {
    ACCOUNT_INFO,
    ADDRESS_BOOK,
    MERCHANT_CONSOLE,
    POLICIES,
    HELP,
    FEEDBACK
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    isAuthenticated: Boolean,
    userEmail: String,
    userPhone: String,
    defaultName: String,
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    storeSettings: StoreSettings,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    isBusy: Boolean,
    onToggleAdminMode: (Boolean) -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onSaveProfile: (name: String, phone: String, area: DeliveryArea?, address: String) -> Unit,
    onOpenMessages: () -> Unit,
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showMenuSheet by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var activeModal by remember { mutableStateOf<SettingsModal?>(null) }

    val triggerAdminGoogleLogin: () -> Unit = {
        onAdminSignInRequested()
        onGoogleSignInClicked(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            scope = scope,
            onAuthCancelled = {
                onAuthError("১-ট্যাপ Google পপ-আপ সম্পন্ন হয়নি। ব্রাউজার দিয়ে সহজ লগইন ব্যবহার করুন।")
            }
        )
    }

    val triggerAdminWebOAuthLogin: () -> Unit = {
        onAdminSignInRequested()
        onGoogleWebOAuthClicked(
            context = context,
            onAuthSuccess = onAuthSuccess,
            onAuthError = onAuthError,
            scope = scope
        )
    }

    val displayName = savedCustomerInfo.name.ifBlank {
        userProfile?.name?.ifBlank { defaultName } ?: defaultName
    }.ifBlank { "সম্মানিত ক্রেতা" }

    val displaySubtitle = savedCustomerInfo.phone.ifBlank {
        userProfile?.phone?.ifBlank { userPhone }.orEmpty()
    }.ifBlank { "বাজার করুন মেম্বার • ফ্রি হোম ডেলিভারি" }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(BinanceObsidian)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Binance-Inspired Luxury Profile Header
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = BinanceCharcoal,
                    border = BorderStroke(1.dp, BinanceGold.copy(alpha = 0.42f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(BinanceObsidian, BinanceCharcoal, BinanceCardAlt)
                                )
                            )
                            .padding(18.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(contentAlignment = Alignment.BottomEnd) {
                                    Surface(
                                        shape = CircleShape,
                                        color = BinanceObsidian,
                                        border = BorderStroke(2.5.dp, BinanceGold),
                                        shadowElevation = 6.dp,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Image(
                                            painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                                            contentDescription = "বাজার করুন প্রোফাইল লোগো",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(3.dp)
                                                .clip(CircleShape)
                                        )
                                    }
                                    Surface(
                                        shape = CircleShape,
                                        color = BinanceGold,
                                        border = BorderStroke(1.5.dp, BinanceObsidian),
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = BinanceObsidian,
                                                modifier = Modifier.size(13.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = displayName,
                                            style = MaterialTheme.typography.titleLarge,
                                            color = BinanceTextPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = displaySubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BinanceTextMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (storeSettings.shopOpen) {
                                            BinanceEmerald.copy(alpha = 0.16f)
                                        } else {
                                            ErrorCrimson.copy(alpha = 0.18f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (storeSettings.shopOpen) BinanceEmerald.copy(alpha = 0.45f)
                                            else ErrorCrimson.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        Text(
                                            text = if (storeSettings.shopOpen) "● দোকান খোলা" else "● দোকান বন্ধ",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (storeSettings.shopOpen) BinanceEmerald else ErrorCrimson,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { showMenuSheet = true },
                                shape = RoundedCornerShape(50),
                                color = BinanceCardAlt,
                                border = BorderStroke(1.dp, BinanceGold.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("profile_menu_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Menu,
                                        contentDescription = "মেনু খুলুন",
                                        tint = BinanceGold,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "মেনু",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BinanceGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Notice CTA button inside Profile ('আমি')
                        Surface(
                            onClick = { showNoticeDialog = true },
                            shape = RoundedCornerShape(16.dp),
                            color = BinanceCardAlt,
                            border = BorderStroke(1.dp, BinanceGold.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("profile_notice_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = BinanceGold.copy(alpha = 0.16f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Campaign,
                                            contentDescription = "দোকানের নোটিশ",
                                            tint = BinanceGold,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "দোকানের ঘোষণা ও ফ্রি ডেলিভারি নোটিশ",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = BinanceTextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = storeSettings.announcementText.ifBlank { "বিস্তারিত নোটিশ দেখতে ট্যাপ করুন" },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = BinanceGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = BinanceGold
                                )
                            }
                        }
                    }
                }
            }

            if (!isAuthenticated) {
                item {
                    SavedCustomerProfileCard(
                        savedInfo = savedCustomerInfo,
                        isBusy = isBusy,
                        onSaveInfo = { info ->
                            onSaveLocalCustomerInfo(info)
                            onShowMessage("আপনার ডেলিভারি তথ্য সংরক্ষণ হয়েছে")
                        },
                        onAutoSaveGps = { info ->
                            onSaveLocalCustomerInfo(info)
                        },
                        onClearInfo = {
                            onClearLocalCustomerInfo()
                            onShowMessage("সংরক্ষিত তথ্য মুছে ফেলা হয়েছে")
                        },
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            } else {
                item {
                    val effectiveSaved = if (savedCustomerInfo.hasSavedDetails) {
                        savedCustomerInfo
                    } else {
                        SavedCustomerInfo(
                            name = userProfile?.name?.ifBlank { defaultName } ?: defaultName,
                            phone = userProfile?.phone?.ifBlank { userPhone } ?: userPhone,
                            deliveryArea = null,
                            addressNote = userProfile?.addressNote.orEmpty()
                        )
                    }
                    SavedCustomerProfileCard(
                        savedInfo = effectiveSaved,
                        isBusy = isBusy,
                        onSaveInfo = { info ->
                            onSaveLocalCustomerInfo(info)
                            onSaveProfile(info.name, info.phone, null, info.addressNote)
                        },
                        onAutoSaveGps = { info ->
                            onSaveLocalCustomerInfo(info)
                        },
                        onClearInfo = {
                            onClearLocalCustomerInfo()
                            onShowMessage("সংরক্ষিত তথ্য মুছে ফেলা হয়েছে")
                        },
                        onShowMessage = onShowMessage,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (userEmail.isNotBlank() || !userProfile?.addressNote.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = BinanceCharcoal,
                            border = BorderStroke(1.dp, BinanceDivider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.padding(16.dp)
                            ) {
                                if (userEmail.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.Verified,
                                            contentDescription = null,
                                            tint = BinanceGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "সংযুক্ত অ্যাকাউন্ট: $userEmail",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BinanceTextMuted
                                        )
                                    }
                                }
                                if (!userProfile?.addressNote.isNullOrBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = BinanceEmerald,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = userProfile?.addressNote.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = BinanceTextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ErrorCrimson.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .defaultMinSize(minHeight = 54.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { signOutUser(credentialManager, scope) }
                            .testTag("sign_out_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 15.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Logout,
                                contentDescription = null,
                                tint = ErrorCrimson,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Logout (লগ আউট)",
                                style = MaterialTheme.typography.titleMedium,
                                color = ErrorCrimson,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            item {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp)
                ) {
                    Text(
                        text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        style = MaterialTheme.typography.bodySmall,
                        color = BinanceTextMuted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "বাজার করুন • ফ্রি হোম ডেলিভারি (ক্যাশ অন ডেলিভারি)",
                        style = MaterialTheme.typography.labelSmall,
                        color = BinanceTextMuted.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showNoticeDialog) {
        AlertDialog(
            onDismissRequest = { showNoticeDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Rounded.Campaign,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text("দোকানের ঘোষণা ও ফ্রি ডেলিভারি", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (storeSettings.shopOpen) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (storeSettings.shopOpen) {
                                    "দোকান এখন খোলা আছে — অর্ডার নেওয়া হচ্ছে"
                                } else {
                                    "দোকান সাময়িকভাবে বন্ধ আছে"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = storeSettings.announcementText.ifBlank {
                            "পল্লী বিদ্যুৎ, কবরস্থান রোড, আর ই বি রোড ও বটতলায় সম্পূর্ণ ফ্রি ডেলিভারি চলছে!"
                        },
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            },
            confirmButton = {
                Button(onClick = { showNoticeDialog = false }) {
                    Text("ঠিক আছে")
                }
            }
        )
    }

    if (showMenuSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = sheetState,
            containerColor = BinanceCharcoal,
            contentColor = BinanceTextPrimary
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
            ) {
                Text(
                    text = "মেনু ও সেটিংস",
                    style = MaterialTheme.typography.titleLarge,
                    color = BinanceGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BinanceCardAlt,
                    border = BorderStroke(1.dp, BinanceDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsListRow(
                            title = "আমার তথ্য",
                            subtitle = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
                                .takeIf { it.isNotBlank() }
                                ?.let { "নাম ও মোবাইল: $it" }
                                ?: "নাম ও মোবাইল নাম্বার সংরক্ষণ করুন",
                            testTag = "settings_account_info",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.ACCOUNT_INFO }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Address Book (ঠিকানা বই)",
                            subtitle = savedCustomerInfo.addressNote.ifBlank {
                                userProfile?.addressNote.orEmpty()
                            }.ifBlank { "বাড়ি / রাস্তার ঠিকানা যোগ করুন" },
                            testTag = "settings_address_book",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.ADDRESS_BOOK }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = BinanceCardAlt,
                    border = BorderStroke(1.dp, BinanceDivider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsListRow(
                            title = "Policies (নীতিমালা)",
                            subtitle = "ফ্রি ডেলিভারি ও ক্যাশ অন ডেলিভারি শর্তাবলি",
                            testTag = "settings_policies",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.POLICIES }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Help (সহায়তা)",
                            subtitle = "অর্ডার ও ডেলিভারি সহায়তা",
                            testTag = "settings_help",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.HELP }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Feedback (মতামত)",
                            subtitle = "আপনার মতামত জানান",
                            testTag = "settings_feedback",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.FEEDBACK }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Merchant Console",
                            subtitle = if (isAdmin) {
                                if (isAdminMode) "Active • Tap to manage mode" else "Verified • Tap to open"
                            } else {
                                "Authorized store operations"
                            },
                            testTag = "settings_security",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.MERCHANT_CONSOLE }
                        )
                    }
                }
            }
        }
    }

    when (activeModal) {
        SettingsModal.ACCOUNT_INFO -> AccountInfoDialog(
            savedCustomerInfo = savedCustomerInfo,
            defaultName = defaultName,
            userProfile = userProfile,
            isBusy = isBusy,
            onSave = { name, phone ->
                val address = savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() }
                onSaveLocalCustomerInfo(
                    savedCustomerInfo.copy(
                        name = name,
                        phone = phone,
                        deliveryArea = null,
                        addressNote = address
                    )
                )
                if (isAuthenticated) {
                    onSaveProfile(name, phone, null, address)
                } else {
                    onShowMessage("আপনার নাম ও মোবাইল নাম্বার সংরক্ষণ হয়েছে")
                }
                activeModal = null
            },
            onDismiss = { activeModal = null }
        )

        SettingsModal.ADDRESS_BOOK -> AddressBookDialog(
            savedCustomerInfo = savedCustomerInfo,
            userProfile = userProfile,
            isBusy = isBusy,
            onSave = { address ->
                val name = savedCustomerInfo.name.ifBlank {
                    userProfile?.name?.ifBlank { defaultName } ?: defaultName.ifBlank { "কাস্টমার" }
                }
                val phone = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
                onSaveLocalCustomerInfo(
                    savedCustomerInfo.copy(
                        name = name,
                        phone = phone,
                        deliveryArea = null,
                        addressNote = address
                    )
                )
                if (isAuthenticated) {
                    onSaveProfile(name, phone, null, address)
                } else {
                    onShowMessage("আপনার ডেলিভারি ঠিকানা সংরক্ষণ হয়েছে")
                }
                activeModal = null
            },
            onDismiss = { activeModal = null }
        )

        SettingsModal.MERCHANT_CONSOLE -> MerchantConsoleDialog(
            isAuthenticated = isAuthenticated,
            userEmail = userEmail,
            isAdmin = isAdmin,
            isAdminMode = isAdminMode,
            onAdminSignIn = { activeModal = null; triggerAdminGoogleLogin() },
            onAdminWebOAuthSignIn = { activeModal = null; triggerAdminWebOAuthLogin() },
            onSwitchGoogleAccount = {
                activeModal = null
                onSwitchAdminAccount(false)
            },
            onToggleAdminMode = { onToggleAdminMode(it); activeModal = null },
            onDismiss = { activeModal = null }
        )

        SettingsModal.POLICIES -> InfoDialog(
            title = "নীতিমালা ও ডেলিভারি তথ্য",
            body = "• ডেলিভারি চার্জ সম্পূর্ণ ফ্রি ডেলিভারি।\n• পেমেন্ট পদ্ধতি: ক্যাশ অন ডেলিভারি।\n• প্রতিটি সবজির নির্ধারিত ন্যূনতম পরিমাণ মেনে সহজেই অর্ডার করা যায়।",
            onDismiss = { activeModal = null }
        )

        SettingsModal.HELP -> ActionInfoDialog(
            title = "সহায়তা (Help)",
            body = "অর্ডার, ডেলিভারি সময় বা পণ্যের মান সম্পর্কে জানতে সরাসরি মেসেজ পাঠাতে পারেন।",
            actionLabel = "মেসেজ পাঠান",
            onAction = { activeModal = null; onOpenMessages() },
            onDismiss = { activeModal = null }
        )

        SettingsModal.FEEDBACK -> ActionInfoDialog(
            title = "মতামত (Feedback)",
            body = "আমাদের সবজির মান বা সেবা নিয়ে আপনার যেকোনো মতামত বা পরামর্শ মেসেজ ট্যাবে পাঠান।",
            actionLabel = "মতামত লিখুন",
            onAction = { activeModal = null; onOpenMessages() },
            onDismiss = { activeModal = null }
        )

        null -> Unit
    }
}

@Composable
private fun SettingsListRow(
    title: String,
    subtitle: String?,
    testTag: String,
    leadingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag)
    ) {
        if (leadingContent != null) {
            leadingContent()
            Spacer(modifier = Modifier.width(14.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = BinanceTextPrimary,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = BinanceTextMuted
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = BinanceGold.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(thickness = 0.5.dp, color = BinanceDivider)
}

@Composable
private fun AccountInfoDialog(
    savedCustomerInfo: SavedCustomerInfo,
    defaultName: String,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSave: (String, String) -> Unit,
    onDismiss: () -> Unit
) {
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
    LaunchedEffect(userProfile, savedCustomerInfo) {
        if (name.isBlank()) name = savedCustomerInfo.name.ifBlank { userProfile?.name.orEmpty() }
        if (phone.isBlank()) phone = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("আমার তথ্য", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("পূর্ণ নাম *") },
                    placeholder = {
                        Text(
                            text = "আপনার নাম লিখুন",
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নাম্বার") },
                    placeholder = {
                        Text(
                            text = "মোবাইল নাম্বার",
                            fontWeight = FontWeight.Normal,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name.trim(), phone.trim()) },
                enabled = !isBusy && name.trim().isNotEmpty(),
                modifier = Modifier.testTag("save_profile_button")
            ) {
                Icon(Icons.Rounded.Save, contentDescription = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text("সংরক্ষণ")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@Composable
private fun AddressBookDialog(
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSave: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var address by remember(savedCustomerInfo.addressNote, userProfile?.addressNote) {
        mutableStateOf(savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ঠিকানা বই (ফ্রি ডেলিভারি)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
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
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(address.trim()) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("ঠিকানা সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@Composable
private fun MerchantConsoleDialog(
    isAuthenticated: Boolean,
    userEmail: String,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    onAdminSignIn: () -> Unit,
    onAdminWebOAuthSignIn: () -> Unit,
    onSwitchGoogleAccount: () -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Merchant Console", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (userEmail.isNotBlank()) {
                    Text(
                        text = "Signed in: $userEmail",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                if (!isAuthenticated) {
                    Button(
                        onClick = onAdminWebOAuthSignIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_web_oauth_button")
                    ) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ব্রাউজার দিয়ে Merchant লগইন")
                    }
                    OutlinedButton(
                        onClick = onAdminSignIn,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_one_tap_button")
                    ) {
                        Text("১-ট্যাপ Google লগইন")
                    }
                } else if (isAdmin) {
                    Button(
                        onClick = { onToggleAdminMode(!isAdminMode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_toggle_mode_button")
                    ) {
                        Text(if (isAdminMode) "Switch to Storefront" else "Open Merchant Console")
                    }
                } else {
                    OutlinedButton(
                        onClick = onSwitchGoogleAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_switch_account_button")
                    ) {
                        Text("Authorized Merchant Gmail লগইন")
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@Composable
private fun InfoDialog(title: String, body: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Rounded.Info, contentDescription = null) },
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@Composable
private fun ActionInfoDialog(
    title: String,
    body: String,
    actionLabel: String,
    onAction: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, fontWeight = FontWeight.Bold) },
        text = { Text(body, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = { Button(onClick = onAction) { Text(actionLabel) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}
