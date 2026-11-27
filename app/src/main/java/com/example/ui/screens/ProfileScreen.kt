package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.onGoogleWebOAuthClicked
import com.example.data.auth.signOutUser
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.DeliveryArea
import com.example.data.model.UserProfile
import com.example.data.repository.BazarRepository
import com.example.ui.components.AdminEmailLoginCard
import com.example.ui.components.AdminSwitchAccountCard
import com.example.ui.components.SavedCustomerProfileCard

private val BangladeshGreen = Color(0xFF006A4E)
private val BangladeshRed = Color(0xFFF42A41)

private enum class SettingsModal {
    ACCOUNT_INFO,
    ADDRESS_BOOK,
    LANGUAGE,
    SECURITY_ADMIN,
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
    isAdmin: Boolean,
    isAdminMode: Boolean,
    isBusy: Boolean,
    onToggleAdminMode: (Boolean) -> Unit,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onSaveProfile: (name: String, phone: String, area: DeliveryArea, address: String) -> Unit,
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
                onAuthError("১-ট্যাপ Google পপ-আপ সম্পন্ন হয়নি। 'ব্রাউজার দিয়ে সহজ এডমিন লগইন' ব্যবহার করুন।")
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

    LazyColumn(
        contentPadding = PaddingValues(vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp)
            ) {
                Column {
                    Text(
                        text = "আমার প্রোফাইল",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "ডেলিভারি তথ্য সংরক্ষণ ও অর্ডার সেটিংস",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    onClick = { showMenuSheet = true },
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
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
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "মেনু",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.Bold
                        )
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
                    onClearInfo = {
                        onClearLocalCustomerInfo()
                        onShowMessage("সংরক্ষিত তথ্য মুছে ফেলা হয়েছে")
                    },
                    onShowMessage = onShowMessage,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            item {
                AdminEmailLoginCard(
                    onAdminSignInRequested = onAdminSignInRequested,
                    onAuthSuccess = onAuthSuccess,
                    onAuthError = onAuthError,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        } else {
            item {
                val effectivePhone = userProfile?.phone?.ifBlank { userPhone } ?: userPhone
                Card(
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.padding(18.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text(
                                    text = (userProfile?.name?.ifBlank { defaultName } ?: defaultName)
                                        .take(1)
                                        .ifBlank { "ব" },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = userProfile?.name?.ifBlank { defaultName } ?: defaultName.ifBlank { "কাস্টমার" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                if (userEmail.isNotBlank()) {
                                    Text(
                                        text = userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                if (effectivePhone.isNotBlank()) {
                                    Text(
                                        text = "মোবাইল: $effectivePhone",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                if (isAdmin) {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = MaterialTheme.colorScheme.secondaryContainer
                                    ) {
                                        Text(
                                            text = "ভেরিফায়েড অ্যাডমিন",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (!userProfile?.deliveryArea.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocationOn,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${userProfile?.deliveryArea} • ${userProfile?.addressNote?.ifBlank { "ঠিকানা সেট করা আছে" }}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (isAdmin) {
                item {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isAdminMode) Icons.Rounded.AdminPanelSettings else Icons.Rounded.Storefront,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (isAdminMode) "এডমিন প্যানেল চালু আছে" else "কাস্টমার প্যানেল চালু আছে",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "এডমিন ও কাস্টমার প্যানেল সুইচ করুন",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                }
                                Switch(
                                    checked = isAdminMode,
                                    onCheckedChange = onToggleAdminMode,
                                    modifier = Modifier.testTag("profile_admin_mode_switch")
                                )
                            }
                            if (!isAdminMode) {
                                Button(
                                    onClick = { onToggleAdminMode(true) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("enter_admin_panel_button")
                                ) {
                                    Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "এডমিন প্যানেলে প্রবেশ করুন",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                val effectiveSaved = if (savedCustomerInfo.hasSavedDetails) {
                    savedCustomerInfo
                } else {
                    SavedCustomerInfo(
                        name = userProfile?.name?.ifBlank { defaultName } ?: defaultName,
                        phone = userProfile?.phone?.ifBlank { userPhone } ?: userPhone,
                        deliveryArea = if (userProfile?.deliveryArea.isNullOrBlank()) {
                            DeliveryArea.POLLI_BIDYUT
                        } else {
                            DeliveryArea.fromTitle(userProfile.deliveryArea)
                        },
                        addressNote = userProfile?.addressNote.orEmpty()
                    )
                }
                SavedCustomerProfileCard(
                    savedInfo = effectiveSaved,
                    isBusy = isBusy,
                    onSaveInfo = { info ->
                        onSaveLocalCustomerInfo(info)
                        onSaveProfile(info.name, info.phone, info.deliveryArea, info.addressNote)
                    },
                    onClearInfo = {
                        onClearLocalCustomerInfo()
                        onShowMessage("সংরক্ষিত তথ্য মুছে ফেলা হয়েছে")
                    },
                    onShowMessage = onShowMessage,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }

            if (!isAdmin) {
                item {
                    AdminSwitchAccountCard(
                        currentEmail = userEmail,
                        onSwitchOneTap = { onSwitchAdminAccount(false) },
                        onSwitchWebOAuth = { onSwitchAdminAccount(true) },
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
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
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Logout (লগ আউট)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.error,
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
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "বাজার করুন • ফ্রি হোম ডেলিভারি (ক্যাশ অন ডেলিভারি)",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    // All 9 Settings items tucked cleanly inside the Menu Bottom Sheet
    if (showMenuSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showMenuSheet = false },
            sheetState = sheetState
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
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsListRow(
                            title = "Account Information (আমার তথ্য)",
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
                            subtitle = if (savedCustomerInfo.hasSavedDetails) {
                                "${savedCustomerInfo.deliveryArea.title} • ${savedCustomerInfo.addressNote.ifBlank { "ঠিকানা সংরক্ষিত" }}"
                            } else if (isAuthenticated && !userProfile?.deliveryArea.isNullOrBlank()) {
                                "${userProfile?.deliveryArea} • ${userProfile?.addressNote?.ifBlank { "ঠিকানা যোগ করুন" }}"
                            } else {
                                "পল্লী বিদ্যুৎ, কবরস্থান রোড, আর ই বি রোড, বটতলা"
                            },
                            testTag = "settings_address_book",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.ADDRESS_BOOK }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Messages (মেসেজ)",
                            subtitle = "অর্ডার আপডেট ও এডমিনের সাথে কথা বলুন",
                            testTag = "settings_messages",
                            onClick = { showMenuSheet = false; onOpenMessages() }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsListRow(
                            title = "Country (দেশ)",
                            subtitle = "Bangladesh (বাংলাদেশ)",
                            leadingContent = { BangladeshCircleFlag() },
                            testTag = "settings_country",
                            onClick = {}
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "ভাষা - Language",
                            subtitle = "বাংলা / English",
                            testTag = "settings_language",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.LANGUAGE }
                        )
                        SettingsRowDivider()
                        SettingsListRow(
                            title = "Account Security (নিরাপত্তা ও এডমিন)",
                            subtitle = if (isAdmin) "ভেরিফায়েড এডমিন অ্যাকাউন্ট সক্রিয়" else "অ্যাকাউন্ট নিরাপত্তা ও এডমিন লগইন",
                            testTag = "settings_security",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.SECURITY_ADMIN }
                        )
                        SettingsRowDivider()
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
                            subtitle = "আপনার মতামত এডমিনকে জানান",
                            testTag = "settings_feedback",
                            onClick = { showMenuSheet = false; activeModal = SettingsModal.FEEDBACK }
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
                val area = if (savedCustomerInfo.hasSavedDetails) savedCustomerInfo.deliveryArea
                else if (userProfile?.deliveryArea.isNullOrBlank()) DeliveryArea.POLLI_BIDYUT
                else DeliveryArea.fromTitle(userProfile?.deliveryArea.orEmpty())
                val address = savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() }
                onSaveLocalCustomerInfo(
                    savedCustomerInfo.copy(
                        name = name,
                        phone = phone,
                        deliveryArea = area,
                        addressNote = address
                    )
                )
                if (isAuthenticated) {
                    onSaveProfile(name, phone, area, address)
                } else {
                    onShowMessage("আপনার নাম ও মোবাইল নাম্বার সংরক্ষণ হয়েছে")
                }
                activeModal = null
            },
            onDismiss = { activeModal = null }
        )

        SettingsModal.ADDRESS_BOOK -> AddressBookDialog(
            savedCustomerInfo = savedCustomerInfo,
            defaultName = defaultName,
            userProfile = userProfile,
            isBusy = isBusy,
            onSave = { area, address ->
                val name = savedCustomerInfo.name.ifBlank {
                    userProfile?.name?.ifBlank { defaultName } ?: defaultName.ifBlank { "কাস্টমার" }
                }
                val phone = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
                onSaveLocalCustomerInfo(
                    savedCustomerInfo.copy(
                        name = name,
                        phone = phone,
                        deliveryArea = area,
                        addressNote = address
                    )
                )
                if (isAuthenticated) {
                    onSaveProfile(name, phone, area, address)
                } else {
                    onShowMessage("আপনার ডেলিভারি ঠিকানা সংরক্ষণ হয়েছে")
                }
                activeModal = null
            },
            onDismiss = { activeModal = null }
        )

        SettingsModal.LANGUAGE -> InfoDialog(
            title = "ভাষা - Language",
            body = "বর্তমানে অ্যাপের ইন্টারফেস বাংলায় এবং পণ্যের দাম ও পরিমাণ সহজবোধ্য ইংরেজি সংখ্যায় প্রদর্শিত হচ্ছে।",
            onDismiss = { activeModal = null }
        )

        SettingsModal.SECURITY_ADMIN -> SecurityAndAdminDialog(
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
            body = "• আমাদের ফ্রি ডেলিভারি এলাকা: পল্লী বিদ্যুৎ, কবরস্থান রোড, আর ই বি রোড, বটতলা।\n• ডেলিভারি চার্জ সম্পূর্ণ ফ্রি ডেলিভারি।\n• পেমেন্ট পদ্ধতি: ক্যাশ অন ডেলিভারি।\n• প্রতিটি সবজির জন্য এডমিনের নির্ধারিত ন্যূনতম পরিমাণ মেনে অর্ডার করা যায়।",
            onDismiss = { activeModal = null }
        )

        SettingsModal.HELP -> ActionInfoDialog(
            title = "সহায়তা (Help)",
            body = "অর্ডার, ডেলিভারি সময় বা পণ্যের মান সম্পর্কে জানতে সরাসরি এডমিনকে মেসেজ পাঠাতে পারেন।",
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
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
}

@Composable
private fun BangladeshCircleFlag() {
    Canvas(modifier = Modifier.size(34.dp)) {
        val radius = size.minDimension / 2f
        drawCircle(color = BangladeshGreen, radius = radius, center = center)
        drawCircle(color = BangladeshRed, radius = radius * 0.44f, center = Offset(center.x - radius * 0.06f, center.y))
    }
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
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("মোবাইল নাম্বার") },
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddressBookDialog(
    savedCustomerInfo: SavedCustomerInfo,
    defaultName: String,
    userProfile: UserProfile?,
    isBusy: Boolean,
    onSave: (DeliveryArea, String) -> Unit,
    onDismiss: () -> Unit
) {
    var area by remember(savedCustomerInfo.deliveryArea, userProfile?.deliveryArea) {
        mutableStateOf(
            when {
                savedCustomerInfo.hasSavedDetails -> savedCustomerInfo.deliveryArea
                !userProfile?.deliveryArea.isNullOrBlank() -> DeliveryArea.fromTitle(userProfile.deliveryArea)
                else -> DeliveryArea.POLLI_BIDYUT
            }
        )
    }
    var address by remember(savedCustomerInfo.addressNote, userProfile?.addressNote) {
        mutableStateOf(savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() })
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("ঠিকানা বই (ফ্রি ডেলিভারি)", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("ডেলিভারি এলাকা নির্বাচন করুন:", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    DeliveryArea.entries.forEach { entry ->
                        FilterChip(
                            selected = area == entry,
                            onClick = { area = entry },
                            label = { Text(entry.title) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            )
                        )
                    }
                }
                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text("বাড়ি / রাস্তার বিস্তারিত ঠিকানা") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(area, address.trim()) },
                enabled = !isBusy,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
            ) { Text("ঠিকানা সংরক্ষণ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("বন্ধ করুন") } }
    )
}

@Composable
private fun SecurityAndAdminDialog(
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
        icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
        title = { Text("এডমিন প্যানেল লগইন", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Text(
                            text = "নির্ধারিত এডমিন প্রবেশাধিকার",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "শুধুমাত্র অনুমোদিত দোকানদার Gmail অ্যাকাউন্ট দিয়ে লগইন করলেই এডমিন প্যানেল চালু হবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (isAuthenticated && userEmail.isNotBlank()) {
                    Text("বর্তমান অ্যাকাউন্ট: $userEmail", style = MaterialTheme.typography.bodySmall)
                }
                if (!isAuthenticated) {
                    Button(onClick = onAdminWebOAuthSignIn, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ব্রাউজার দিয়ে সহজ এডমিন লগইন")
                    }
                    OutlinedButton(onClick = onAdminSignIn, modifier = Modifier.fillMaxWidth()) {
                        Text("১-ট্যাপ Google লগইন")
                    }
                } else if (isAdmin) {
                    Button(onClick = { onToggleAdminMode(!isAdminMode) }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (isAdminMode) "কাস্টমার প্যানেলে যান" else "এডমিন প্যানেল খুলুন")
                    }
                } else {
                    OutlinedButton(onClick = onSwitchGoogleAccount, modifier = Modifier.fillMaxWidth()) {
                        Text("এডমিন জিমেইল দিয়ে লগইন করুন")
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
