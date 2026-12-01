package com.example.ui.screens

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContactSupport
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Stars
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import com.example.BuildConfig
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.auth.onGoogleWebOAuthClicked
import com.example.data.auth.signOutUser
import com.example.data.local.SavedCustomerInfo
import com.example.data.model.AppReview
import com.example.data.model.DeliveryArea
import com.example.data.model.Order
import com.example.data.model.OrderStatus
import com.example.data.model.PendingAppReviewDraft
import com.example.data.model.PrepaymentWallet
import com.example.data.model.QrLinkItem
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.model.formatTaka
import com.example.data.model.resolveReferralCode
import com.example.ui.components.ApkShaFingerprintCard
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.SavedCustomerProfileCard
import com.example.ui.theme.BinanceGold
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ProfilePalette
import com.example.ui.theme.resolveProfilePalette
import com.example.util.AppSectionCopy
import com.example.util.AppUpdateInfo
import com.example.util.MediaHelper
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.launch

private enum class SettingsModal {
    ACCOUNT_INFO,
    ADDRESS_BOOK,
    MERCHANT_CONSOLE,
    POLICIES,
    HELP,
    FEEDBACK
}

private enum class ProfileSubPage {
    PERSONAL_INFO,
    ORDER_HISTORY,
    REWARD_POINTS,
    ADDRESS_BOOK,
    CONTACT_US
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
    myOrders: List<Order> = emptyList(),
    myReferralCount: Int = 0,
    appReviews: List<AppReview> = emptyList(),
    sectionCopy: AppSectionCopy = AppSectionCopy(),
    qrLinks: List<QrLinkItem> = emptyList(),
    storeSettings: StoreSettings,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    isBusy: Boolean,
    updateInfo: AppUpdateInfo? = null,
    onCheckForUpdate: () -> Unit = {},
    onToggleAdminMode: (Boolean) -> Unit,
    onOpenAdminControls: () -> Unit = {},
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onClearLocalCustomerInfo: () -> Unit,
    onSaveProfile: (name: String, phone: String, area: DeliveryArea?, address: String) -> Unit,
    onSavePersonalInfo: (name: String, phone: String, gender: String, dateOfBirth: String, photoBase64: String?) -> Unit = { _, _, _, _, _ -> },
    onDeleteAccount: () -> Unit = {},
    onOpenMessages: () -> Unit,
    onOpenCartOrders: () -> Unit = {},
    onRedeemReferralCode: (String) -> Unit = {},
    onSubmitAppReview: (String, Int, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onPendingGuestAppReviewSubmit: (PendingAppReviewDraft) -> Unit = {},
    onAdminSignInRequested: () -> Unit,
    onSwitchAdminAccount: (Boolean) -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var showMenuSheet by remember { mutableStateOf(false) }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showSignOutConfirm by remember { mutableStateOf(false) }
    var showAppReviewDialog by remember { mutableStateOf(false) }
    var activeModal by remember { mutableStateOf<SettingsModal?>(null) }
    var activeSubPage by remember { mutableStateOf<ProfileSubPage?>(null) }
    var referralInput by remember { mutableStateOf("") }

    val resolvedDownloadUrl = storeSettings.appDownloadUrl.ifBlank {
        DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL
    }
    val driveDownloadUrl = storeSettings.appDriveDownloadUrl.ifBlank {
        DefaultCatalog.DEFAULT_APP_DRIVE_DOWNLOAD_URL
    }
    val walletSummaryLines = buildList {
        if (storeSettings.enableBkash) add("বিকাশ: ${storeSettings.numberForWallet(PrepaymentWallet.BKASH)}")
        if (storeSettings.enableNagad) add("নগদ: ${storeSettings.numberForWallet(PrepaymentWallet.NAGAD)}")
        if (storeSettings.enableRocket) add("রকেট: ${storeSettings.numberForWallet(PrepaymentWallet.ROCKET)}")
    }.joinToString(" • ").ifBlank {
        PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER
    }

    val palette = resolveProfilePalette(storeSettings)

    val displayName = savedCustomerInfo.name.ifBlank {
        userProfile?.name?.ifBlank { defaultName } ?: defaultName
    }.ifBlank { storeSettings.profileDefaultName.ifBlank { "সম্মানিত ক্রেতা" } }

    val displaySubtitle = savedCustomerInfo.phone.ifBlank {
        userProfile?.phone?.ifBlank { userPhone }.orEmpty()
    }.ifBlank { storeSettings.profileDefaultSubtitle.ifBlank { "বাজার করুন মেম্বার • ফ্রি হোম ডেলিভারি" } }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.pageBg)
    ) {
        LazyColumn(
            contentPadding = PaddingValues(vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // Theme-Adaptive Premium Profile Header
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.42f)),
                    shadowElevation = if (palette.isDark) 6.dp else 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(palette.headerGradientStart, palette.cardBg, palette.headerGradientEnd)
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
                                        color = palette.pageBg,
                                        border = BorderStroke(2.5.dp, palette.accent),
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
                                        color = palette.accent,
                                        border = BorderStroke(1.5.dp, palette.pageBg),
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Verified,
                                                contentDescription = null,
                                                tint = palette.buttonContentOnAccent,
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
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = displaySubtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.textMuted,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (storeSettings.shopOpen) {
                                            palette.secondaryAccent.copy(alpha = 0.16f)
                                        } else {
                                            ErrorCrimson.copy(alpha = 0.18f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (storeSettings.shopOpen) palette.secondaryAccent.copy(alpha = 0.45f)
                                            else ErrorCrimson.copy(alpha = 0.45f)
                                        )
                                    ) {
                                        Text(
                                            text = if (storeSettings.shopOpen) {
                                                "● ${storeSettings.shopOpenLabel.ifBlank { "ডেলিভারি সার্ভিস চালু আছে" }}"
                                            } else {
                                                "● দোকান বন্ধ"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (storeSettings.shopOpen) palette.secondaryAccent else ErrorCrimson,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }

                            Surface(
                                onClick = { showMenuSheet = true },
                                shape = RoundedCornerShape(50),
                                color = palette.cardAltBg,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.55f)),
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
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "মেনু",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.accent,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        // Notice CTA button inside Profile ('আমি')
                        if (storeSettings.showProfileNoticeBtn) {
                            Surface(
                                onClick = { showNoticeDialog = true },
                                shape = RoundedCornerShape(16.dp),
                                color = palette.cardAltBg,
                                border = BorderStroke(1.dp, palette.accent.copy(alpha = 0.35f)),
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
                                        color = palette.accent.copy(alpha = 0.16f),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Campaign,
                                                contentDescription = "দোকানের নোটিশ",
                                                tint = palette.accent,
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = storeSettings.profileNoticeBtnLabel.ifBlank {
                                                "দোকানের ঘোষণা ও ফ্রি ডেলিভারি নোটিশ"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = storeSettings.announcementText.ifBlank { "বিস্তারিত নোটিশ দেখতে ট্যাপ করুন" },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.accent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = palette.accent
                                    )
                                }
                            }
                        }

                        // Google Drive অ্যাপ ডাউনলোড বাটন (প্রোফাইল 'আমি')
                        Surface(
                            onClick = {
                                runCatching {
                                    context.startActivity(
                                        Intent(Intent.ACTION_VIEW, Uri.parse(driveDownloadUrl))
                                    )
                                }.onFailure {
                                    onShowMessage("ডাউনলোড লিঙ্ক খোলা যায়নি")
                                }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = palette.secondaryAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("profile_drive_download_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = palette.secondaryAccent.copy(alpha = 0.2f),
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Link,
                                            contentDescription = "Google Drive ডাউনলোড লিংক",
                                            tint = palette.secondaryAccent,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = storeSettings.downloadSectionTitle.ifBlank {
                                            "অ্যাপ ডাউনলোড করুন"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Google Drive থেকে সরাসরি ডাউনলোড করুন",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = palette.secondaryAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                    contentDescription = null,
                                    tint = palette.secondaryAccent
                                )
                            }
                        }

                        // Check & Install In-App Update CTA button inside Profile ('আমি')
                        if (storeSettings.showProfileUpdateBtn) {
                            Surface(
                                onClick = onCheckForUpdate,
                                shape = RoundedCornerShape(16.dp),
                                color = if (updateInfo?.isUpdateAvailable == true) {
                                    palette.accent.copy(alpha = 0.16f)
                                } else {
                                    palette.cardAltBg
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (updateInfo?.isUpdateAvailable == true) palette.accent.copy(alpha = 0.65f)
                                    else palette.divider
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("profile_check_update_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = palette.accent.copy(alpha = 0.18f),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.SystemUpdate,
                                                contentDescription = "অ্যাপ আপডেট",
                                                tint = palette.accent,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (updateInfo?.isUpdateAvailable == true) {
                                                "নতুন আপডেট পাওয়া গেছে (v${updateInfo.latestVersionName})"
                                            } else {
                                                "অ্যাপ আপডেট চেক করুন"
                                            },
                                            style = MaterialTheme.typography.labelLarge,
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = if (updateInfo?.isUpdateAvailable == true) {
                                                "ট্যাপ করে অ্যাপের ভেতর থেকেই সরাসরি আপডেট করুন"
                                            } else {
                                                "বর্তমান ভার্সন: v${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (updateInfo?.isUpdateAvailable == true) palette.accent else palette.textMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = palette.accent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Organized Profile Menu — each row opens its own full-screen sub-page
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.divider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("profile_menu_section")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        SettingsListRow(
                            title = "ব্যক্তিগত তথ্য",
                            subtitle = "নাম, মোবাইল, ছবি ও জন্ম তারিখ",
                            palette = palette,
                            testTag = "profile_menu_personal_info",
                            leadingContent = {
                                ProfileMenuIcon(
                                    icon = Icons.Rounded.Person,
                                    contentDescription = "ব্যক্তিগত তথ্য",
                                    palette = palette
                                )
                            },
                            onClick = { activeSubPage = ProfileSubPage.PERSONAL_INFO }
                        )
                        SettingsRowDivider(palette)
                        SettingsListRow(
                            title = "অর্ডার হিস্টরি",
                            subtitle = if (myOrders.isEmpty()) "আপনার আগের অর্ডারগুলো দেখুন" else "${myOrders.size}টি অর্ডার",
                            palette = palette,
                            testTag = "profile_menu_order_history",
                            leadingContent = {
                                ProfileMenuIcon(
                                    icon = Icons.Rounded.History,
                                    contentDescription = "অর্ডার হিস্টরি",
                                    palette = palette
                                )
                            },
                            onClick = { activeSubPage = ProfileSubPage.ORDER_HISTORY }
                        )
                        SettingsRowDivider(palette)
                        SettingsListRow(
                            title = "রিওয়ার্ড পয়েন্ট",
                            subtitle = "আপনার জমা হওয়া পয়েন্ট দেখুন",
                            palette = palette,
                            testTag = "profile_menu_reward_points",
                            leadingContent = {
                                ProfileMenuIcon(
                                    icon = Icons.Rounded.Stars,
                                    contentDescription = "রিওয়ার্ড পয়েন্ট",
                                    palette = palette
                                )
                            },
                            onClick = { activeSubPage = ProfileSubPage.REWARD_POINTS }
                        )
                        SettingsRowDivider(palette)
                        SettingsListRow(
                            title = "ঠিকানা বই",
                            subtitle = savedCustomerInfo.addressNote.ifBlank {
                                userProfile?.addressNote.orEmpty()
                            }.ifBlank { "বাড়ি / রাস্তার ঠিকানা যোগ করুন" },
                            palette = palette,
                            testTag = "profile_menu_address_book",
                            leadingContent = {
                                ProfileMenuIcon(
                                    icon = Icons.Rounded.LocationOn,
                                    contentDescription = "ঠিকানা বই",
                                    palette = palette
                                )
                            },
                            onClick = { activeSubPage = ProfileSubPage.ADDRESS_BOOK }
                        )
                        SettingsRowDivider(palette)
                        SettingsListRow(
                            title = "যোগাযোগ করুন",
                            subtitle = "মেসেজ পাঠান বা সরাসরি যোগাযোগ করুন",
                            palette = palette,
                            testTag = "profile_menu_contact_us",
                            leadingContent = {
                                ProfileMenuIcon(
                                    icon = Icons.Rounded.ContactSupport,
                                    contentDescription = "যোগাযোগ করুন",
                                    palette = palette
                                )
                            },
                            onClick = { activeSubPage = ProfileSubPage.CONTACT_US }
                        )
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
                        storeSettings = storeSettings,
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
                        storeSettings = storeSettings,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                if (userEmail.isNotBlank() || !userProfile?.addressNote.isNullOrBlank()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = palette.cardBg,
                            border = BorderStroke(1.dp, palette.divider),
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
                                            tint = palette.accent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "সংযুক্ত অ্যাকাউন্ট: $userEmail",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textMuted
                                        )
                                    }
                                }
                                if (!userProfile?.addressNote.isNullOrBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Rounded.LocationOn,
                                            contentDescription = null,
                                            tint = palette.secondaryAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = userProfile?.addressNote.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = palette.textPrimary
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
                            .clickable { showSignOutConfirm = true }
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
                                text = storeSettings.logoutButtonLabel.ifBlank { "Logout (লগ আউট)" },
                                style = MaterialTheme.typography.titleMedium,
                                color = ErrorCrimson,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Past Orders & Status Section inside Profile
            if (storeSettings.showProfileOrdersSection && isAuthenticated) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardBg,
                        border = BorderStroke(1.dp, palette.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("profile_orders_section")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ReceiptLong,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "${sectionCopy.ordersSectionTitle.ifBlank { "আমার অর্ডারসমূহ" }} (${myOrders.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                TextButton(onClick = onOpenCartOrders) {
                                    Text("সব দেখুন", color = palette.accent)
                                }
                            }
                            if (sectionCopy.ordersSectionDesc.isNotBlank()) {
                                Text(
                                    text = sectionCopy.ordersSectionDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                            }
                            if (myOrders.isEmpty()) {
                                Text(
                                    text = "এখনো কোনো অর্ডার করা হয়নি। কার্ট ট্যাব থেকে সহজে অর্ডার করুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                            } else {
                                myOrders.take(4).forEach { order ->
                                    val status = OrderStatus.fromRaw(order.status)
                                    Surface(
                                        onClick = onOpenCartOrders,
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.cardAltBg,
                                        border = BorderStroke(1.dp, palette.divider),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(12.dp)
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(2.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(
                                                    text = order.itemsSummary.ifBlank { "অর্ডার" },
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = palette.textPrimary,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${formatTaka(order.totalAmount)} • ${order.paymentMethod}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.textMuted
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette.accent.copy(alpha = 0.16f)
                                            ) {
                                                Text(
                                                    text = status.labelBn,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = palette.accent,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Referral System Card
            if (storeSettings.showReferralSection) {
                item {
                    val myCode = resolveReferralCode(
                        uid = userProfile?.userId.orEmpty(),
                        existingCode = userProfile?.referralCode.orEmpty()
                    )
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardBg,
                        border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("profile_referral_section")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.CardGiftcard,
                                        contentDescription = null,
                                        tint = palette.secondaryAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = sectionCopy.referralTitle.ifBlank { "রেফার ও ইনভাইট করুন" },
                                        style = MaterialTheme.typography.titleMedium,
                                        color = palette.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (isAuthenticated) {
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = palette.secondaryAccent.copy(alpha = 0.16f)
                                    ) {
                                        Text(
                                            text = "$myReferralCount জন যুক্ত",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = palette.secondaryAccent,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            if (sectionCopy.referralDesc.isNotBlank()) {
                                Text(
                                    text = sectionCopy.referralDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                            }

                            if (!isAuthenticated) {
                                Text(
                                    text = "আপনার ব্যক্তিগত রেফারেল কোড পেতে মেনু বা অর্ডার থেকে ১-ট্যাপ Google লগইন করুন।",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = palette.cardAltBg,
                                    border = BorderStroke(1.dp, palette.divider),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                    ) {
                                        Column {
                                            Text(
                                                text = "আপনার রেফারেল কোড",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = palette.textMuted
                                            )
                                            Text(
                                                text = myCode,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = palette.accent,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            IconButton(
                                                onClick = {
                                                    clipboardManager.setText(AnnotatedString(myCode))
                                                    onShowMessage("রেফারেল কোড কপি হয়েছে: $myCode")
                                                },
                                                modifier = Modifier.testTag("copy_referral_code_button")
                                            ) {
                                                Icon(Icons.Rounded.ContentCopy, contentDescription = "কপি", tint = palette.accent)
                                            }
                                            IconButton(
                                                onClick = {
                                                    val shareMsg = "টাটকা পণ্য অর্ডার করতে \"বাজার করুন\" অ্যাপ ডাউনলোড করুন ও আমার রেফারেল কোড ($myCode) ব্যবহার করুন:\n$resolvedDownloadUrl"
                                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                                        type = "text/plain"
                                                        putExtra(Intent.EXTRA_TEXT, shareMsg)
                                                    }
                                                    context.startActivity(Intent.createChooser(intent, "রেফারেল শেয়ার করুন"))
                                                },
                                                modifier = Modifier.testTag("share_referral_code_button")
                                            ) {
                                                Icon(Icons.Rounded.Share, contentDescription = "শেয়ার", tint = palette.secondaryAccent)
                                            }
                                        }
                                    }
                                }

                                val alreadyReferred = userProfile?.referredByCode.orEmpty()
                                if (alreadyReferred.isNotBlank()) {
                                    Text(
                                        text = "ব্যবহৃত রেফারেল কোড: $alreadyReferred",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = palette.secondaryAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = referralInput,
                                            onValueChange = { referralInput = it.uppercase() },
                                            label = { Text("বন্ধুর রেফারেল কোড") },
                                            placeholder = { Text("যেমন: BK123456") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("redeem_referral_input")
                                        )
                                        Button(
                                            onClick = {
                                                val code = referralInput.trim()
                                                if (code.length >= 4) {
                                                    onRedeemReferralCode(code)
                                                    referralInput = ""
                                                } else {
                                                    onShowMessage("সঠিক রেফারেল কোড লিখুন")
                                                }
                                            },
                                            enabled = !isBusy && referralInput.trim().length >= 4,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("redeem_referral_button")
                                        ) {
                                            Text("সাবমিট")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // App Review Card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.divider),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(16.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = sectionCopy.appReviewsHeadline.ifBlank {
                                    storeSettings.appReviewsSectionTitle.ifBlank { "বাজার করুন অ্যাপ রিভিউ" }
                                },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (sectionCopy.appReviewsDesc.isNotBlank()) {
                                    "${sectionCopy.appReviewsDesc} (${appReviews.size} রিভিউ)"
                                } else {
                                    "আমাদের অ্যাপ সম্পর্কে আপনার নাম লিখে মতামত দিন (${appReviews.size} রিভিউ)"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = palette.textMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { showAppReviewDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("profile_write_app_review_button")
                        ) {
                            Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("রিভিউ দিন")
                        }
                    }
                }
            }

            // Useful Links strip (QR সরানো হয়েছে — ট্যাপ করলে সরাসরি লিংক খুলবে)
            val profileQrs = qrLinks
                .filter { it.matchesPlacement("profile") }
                .sortedBy { it.sortOrder }
            if (profileQrs.isNotEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = palette.cardBg,
                        border = BorderStroke(1.dp, palette.divider),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .testTag("profile_qr_links_section")
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = sectionCopy.qrSectionTitle.ifBlank { "দরকারি লিংক" },
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (sectionCopy.qrSectionDesc.isNotBlank()) {
                                Text(
                                    text = sectionCopy.qrSectionDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = palette.textMuted
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(profileQrs, key = { it.id }) { qrItem ->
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
                                        shape = RoundedCornerShape(14.dp),
                                        color = palette.cardAltBg,
                                        border = BorderStroke(1.dp, palette.divider),
                                        modifier = Modifier.width(136.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier.padding(10.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color.White,
                                                modifier = Modifier.size(84.dp)
                                            ) {
                                                if (cBmp != null) {
                                                    Image(
                                                        bitmap = cBmp.asImageBitmap(),
                                                        contentDescription = qrItem.title,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.fillMaxSize().padding(4.dp)
                                                    )
                                                } else {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Rounded.Link, contentDescription = qrItem.title, tint = palette.accent, modifier = Modifier.size(36.dp))
                                                    }
                                                }
                                            }
                                            Text(
                                                text = qrItem.title.ifBlank { "দরকারি লিংক" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = palette.textPrimary,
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
            }

            // Social Media Links inside Profile
            if (storeSettings.showSocialLinks && storeSettings.hasAnySocialLink()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        SocialLinksStripCard(
                            storeSettings = storeSettings,
                            onError = onShowMessage
                        )
                    }
                }
            }

            // Contact Section (শিরোনাম + লিংক, কোনো সোশ্যাল আইকন নেই)
            if (storeSettings.showContactSection &&
                (storeSettings.contactLink.isNotBlank() || storeSettings.contactDescription.isNotBlank())
            ) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                        ContactSectionCard(
                            storeSettings = storeSettings,
                            onError = onShowMessage
                        )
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
                        color = palette.textMuted,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "${storeSettings.brandTitle.ifBlank { "বাজার করুন" }} • ${storeSettings.freeDeliveryBadgeText.ifBlank { "ফ্রি ডেলিভারি" }} (ক্যাশ অন ডেলিভারি ও প্রিপেমেন্ট)",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textMuted.copy(alpha = 0.78f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // Full-screen profile sub-pages (menu rows open these, not dialogs)
        if (activeSubPage != null) {
            BackHandler { activeSubPage = null }
            Surface(
                color = palette.pageBg,
                contentColor = palette.textPrimary,
                modifier = Modifier.fillMaxSize()
            ) {
                when (activeSubPage) {
                    ProfileSubPage.PERSONAL_INFO -> PersonalInfoSubPage(
                        savedCustomerInfo = savedCustomerInfo,
                        userProfile = userProfile,
                        defaultName = defaultName,
                        userPhone = userPhone,
                        userEmail = userEmail,
                        isAuthenticated = isAuthenticated,
                        isBusy = isBusy,
                        palette = palette,
                        onSavePersonalInfo = onSavePersonalInfo,
                        onDeleteAccount = onDeleteAccount,
                        onShowMessage = onShowMessage,
                        onBack = { activeSubPage = null }
                    )
                    ProfileSubPage.ORDER_HISTORY -> OrderHistorySubPage(
                        myOrders = myOrders,
                        palette = palette,
                        onBack = { activeSubPage = null }
                    )
                    ProfileSubPage.REWARD_POINTS -> RewardPointsSubPage(
                        userProfile = userProfile,
                        palette = palette,
                        onBack = { activeSubPage = null }
                    )
                    ProfileSubPage.ADDRESS_BOOK -> AddressBookSubPage(
                        savedCustomerInfo = savedCustomerInfo,
                        userProfile = userProfile,
                        isAuthenticated = isAuthenticated,
                        isBusy = isBusy,
                        palette = palette,
                        onSaveLocalCustomerInfo = onSaveLocalCustomerInfo,
                        onSaveProfile = onSaveProfile,
                        onShowMessage = onShowMessage,
                        onBack = { activeSubPage = null }
                    )
                    ProfileSubPage.CONTACT_US -> ContactUsSubPage(
                        storeSettings = storeSettings,
                        palette = palette,
                        onOpenMessages = onOpenMessages,
                        onShowMessage = onShowMessage,
                        onBack = { activeSubPage = null }
                    )
                    null -> Unit
                }
            }
        }
    }

    if (showSignOutConfirm) {
        AlertDialog(
            onDismissRequest = { showSignOutConfirm = false },
            title = { Text("লগ আউট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("আপনার অ্যাকাউন্ট থেকে লগ আউট করা হবে। পরে আবার লগইন করে অর্ডার করতে পারবেন।") },
            confirmButton = {
                Button(
                    onClick = {
                        showSignOutConfirm = false
                        signOutUser(credentialManager, scope)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson)
                ) {
                    Text("লগ আউট")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSignOutConfirm = false }) { Text("বাতিল") }
            }
        )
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
                                    storeSettings.shopOpenLabel.ifBlank { "ডেলিভারি সার্ভিস চালু আছে" }
                                } else {
                                    storeSettings.shopClosedMessage.ifBlank { "দোকান সাময়িকভাবে বন্ধ আছে" }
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

    if (showAppReviewDialog) {
        AppReviewComposerDialog(
            isAuthenticated = isAuthenticated,
            defaultReviewerName = displayName.takeIf { it != "সম্মানিত ক্রেতা" } ?: defaultName,
            onDismiss = { showAppReviewDialog = false },
            onSubmitAuthenticated = { rName, rating, comment, onDone ->
                onSubmitAppReview(rName, rating, comment) {
                    showAppReviewDialog = false
                    onDone()
                }
            },
            onPendingGuestDraft = onPendingGuestAppReviewSubmit,
            onShowMessage = onShowMessage
        )
    }

    // Full-screen persistent Menu Dialog: stays open until explicit Back press or Back arrow tap
    if (showMenuSheet) {
        Dialog(
            onDismissRequest = {
                if (activeModal == null) {
                    showMenuSheet = false
                }
            },
            properties = DialogProperties(
                dismissOnBackPress = true,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            )
        ) {
            BackHandler(enabled = activeModal == null) {
                showMenuSheet = false
            }
            Surface(
                color = palette.pageBg,
                contentColor = palette.textPrimary,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("profile_menu_dialog")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusBarsPadding()
                ) {
                    Surface(
                        color = palette.cardBg,
                        border = BorderStroke(0.5.dp, palette.divider),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 10.dp)
                        ) {
                            IconButton(
                                onClick = { showMenuSheet = false },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("profile_menu_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                    contentDescription = "ফিরে যান",
                                    tint = palette.accent
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = storeSettings.profileMenuTitle.ifBlank { "মেনু ও সেটিংস" },
                                    style = MaterialTheme.typography.titleLarge,
                                    color = palette.accent,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "ব্যাকে না গেলে এই মেনু স্বয়ংক্রিয়ভাবে বন্ধ হবে না",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = palette.textMuted
                                )
                            }
                        }
                    }

                    Column(
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 16.dp, vertical = 16.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.cardAltBg,
                            border = BorderStroke(1.dp, palette.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsListRow(
                                    title = "আমার তথ্য",
                                    subtitle = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
                                        .takeIf { it.isNotBlank() }
                                        ?.let { "নাম ও মোবাইল: $it" }
                                        ?: "নাম ও মোবাইল নাম্বার সংরক্ষণ করুন",
                                    palette = palette,
                                    testTag = "settings_account_info",
                                    onClick = { activeModal = SettingsModal.ACCOUNT_INFO }
                                )
                                SettingsRowDivider(palette)
                                SettingsListRow(
                                    title = "Address Book (ঠিকানা বই)",
                                    subtitle = savedCustomerInfo.addressNote.ifBlank {
                                        userProfile?.addressNote.orEmpty()
                                    }.ifBlank { "বাড়ি / রাস্তার ঠিকানা যোগ করুন" },
                                    palette = palette,
                                    testTag = "settings_address_book",
                                    onClick = { activeModal = SettingsModal.ADDRESS_BOOK }
                                )

                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = palette.cardAltBg,
                            border = BorderStroke(1.dp, palette.divider),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                SettingsListRow(
                                    title = "Policies (নীতিমালা)",
                                    subtitle = "ফ্রি ডেলিভারি, COD ও প্রিপেমেন্ট শর্তাবলি",
                                    palette = palette,
                                    testTag = "settings_policies",
                                    onClick = { activeModal = SettingsModal.POLICIES }
                                )
                                SettingsRowDivider(palette)
                                SettingsListRow(
                                    title = "Help (সহায়তা)",
                                    subtitle = "অর্ডার ও ডেলিভারি সহায়তা",
                                    palette = palette,
                                    testTag = "settings_help",
                                    onClick = { activeModal = SettingsModal.HELP }
                                )
                                SettingsRowDivider(palette)
                                SettingsListRow(
                                    title = "Feedback (মতামত)",
                                    subtitle = "আপনার মতামত জানান",
                                    palette = palette,
                                    testTag = "settings_feedback",
                                    onClick = { activeModal = SettingsModal.FEEDBACK }
                                )
                                SettingsRowDivider(palette)
                                SettingsListRow(
                                    title = "Merchant Console (এডমিন ও SHA-1)",
                                    subtitle = if (isAdmin) {
                                        if (isAdminMode) "Active • ট্যাপ করে পরিবর্তন করুন" else "Verified • এডমিন প্যানেল ও SHA-1"
                                    } else {
                                        "এডমিন লগইন ও APK SHA-1 জেনারেটর"
                                    },
                                    palette = palette,
                                    testTag = "settings_security",
                                    onClick = { activeModal = SettingsModal.MERCHANT_CONSOLE }
                                )
                            }
                        }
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
            onAdminSignInRequested = onAdminSignInRequested,
            onSwitchGoogleAccount = { useWebOAuth ->
                onSwitchAdminAccount(useWebOAuth)
            },
            onToggleAdminMode = {
                onToggleAdminMode(it)
                activeModal = null
                showMenuSheet = false
            },
            onOpenAdminControls = {
                onOpenAdminControls()
                activeModal = null
                showMenuSheet = false
            },
            onAuthSuccess = {
                onAuthSuccess()
                activeModal = null
                showMenuSheet = false
            },
            onAuthError = onAuthError,
            onShowMessage = onShowMessage,
            onDismiss = { activeModal = null }
        )

        SettingsModal.POLICIES -> InfoDialog(
            title = "নীতিমালা ও পেমেন্ট তথ্য",
            body = "• ডেলিভারি চার্জ সম্পূর্ণ ${storeSettings.freeDeliveryBadgeText.ifBlank { "ফ্রি ডেলিভারি" }}।\n• ক্যাশ অন ডেলিভারি (বাই ডিফল্ট): পণ্য হাতে পেয়ে নগদ টাকা পরিশোধ করুন।\n• প্রিপেমেন্ট (সেন্ড মানি): $walletSummaryLines নাম্বারে সেন্ড মানি করে TrxID দিয়ে অর্ডার করুন।",
            onDismiss = { activeModal = null }
        )

        SettingsModal.HELP -> ActionInfoDialog(
            title = "সহায়তা (Help)",
            body = "অর্ডার, ডেলিভারি সময় বা পণ্যের মান সম্পর্কে জানতে সরাসরি মেসেজ পাঠাতে পারেন।",
            actionLabel = "মেসেজ পাঠান",
            onAction = {
                activeModal = null
                showMenuSheet = false
                onOpenMessages()
            },
            onDismiss = { activeModal = null }
        )

        SettingsModal.FEEDBACK -> ActionInfoDialog(
            title = "মতামত (Feedback)",
            body = "আমাদের পণ্যের মান বা সেবা নিয়ে আপনার যেকোনো মতামত বা পরামর্শ মেসেজ ট্যাবে পাঠান।",
            actionLabel = "মতামত লিখুন",
            onAction = {
                activeModal = null
                showMenuSheet = false
                onOpenMessages()
            },
            onDismiss = { activeModal = null }
        )

        null -> Unit
    }

}

@Composable
private fun SettingsListRow(
    title: String,
    subtitle: String?,
    palette: ProfilePalette,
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
                color = palette.textPrimary,
                fontWeight = FontWeight.Medium
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted
                )
            }
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
            contentDescription = null,
            tint = palette.accent.copy(alpha = 0.75f)
        )
    }
}

@Composable
private fun SettingsRowDivider(palette: ProfilePalette) {
    HorizontalDivider(thickness = 0.5.dp, color = palette.divider)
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

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = "আমার তথ্য",
        onBack = onDismiss,
        saveLabel = "সংরক্ষণ",
        cancelLabel = "বন্ধ করুন",
        saveEnabled = !isBusy && name.trim().isNotEmpty(),
        isBusy = isBusy,
        saveTestTag = "save_profile_button",
        onSave = { onSave(name.trim(), phone.trim()) }
    ) {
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

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = "ঠিকানা বই (ফ্রি ডেলিভারি)",
        onBack = onDismiss,
        saveLabel = "ঠিকানা সংরক্ষণ",
        cancelLabel = "বন্ধ করুন",
        saveEnabled = !isBusy,
        isBusy = isBusy,
        onSave = { onSave(address.trim()) }
    ) {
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
}

@Composable
private fun MerchantConsoleDialog(
    isAuthenticated: Boolean,
    userEmail: String,
    isAdmin: Boolean,
    isAdminMode: Boolean,
    onAdminSignInRequested: () -> Unit,
    onSwitchGoogleAccount: (Boolean) -> Unit,
    onToggleAdminMode: (Boolean) -> Unit,
    onOpenAdminControls: () -> Unit,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var isOneTapBusy by remember { mutableStateOf(false) }
    var isWebBusy by remember { mutableStateOf(false) }
    var loginError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Merchant Console ও SHA-1", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (userEmail.isNotBlank()) {
                    Text(
                        text = "Signed in: $userEmail",
                        style = MaterialTheme.typography.bodySmall
                    )
                }

                if (!loginError.isNullOrBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = loginError.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                if (!isAuthenticated) {
                    Button(
                        onClick = {
                            loginError = null
                            isWebBusy = true
                            onAdminSignInRequested()
                            onGoogleWebOAuthClicked(
                                context = context,
                                onAuthSuccess = {
                                    isWebBusy = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isWebBusy = false
                                    loginError = msg
                                    onAuthError(msg)
                                },
                                scope = scope
                            )
                        },
                        enabled = !isOneTapBusy && !isWebBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_web_oauth_button")
                    ) {
                        if (isWebBusy) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Rounded.AdminPanelSettings, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("ব্রাউজার দিয়ে Merchant লগইন")
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            loginError = null
                            isOneTapBusy = true
                            onAdminSignInRequested()
                            onGoogleSignInClicked(
                                context = context,
                                credentialManager = credentialManager,
                                onAuthSuccess = {
                                    isOneTapBusy = false
                                    onAuthSuccess()
                                },
                                onAuthError = { msg ->
                                    isOneTapBusy = false
                                    loginError = msg
                                    onAuthError(msg)
                                },
                                scope = scope,
                                onAuthCancelled = {
                                    isOneTapBusy = false
                                    val msg = "১-ট্যাপ Google পপ-আপ সম্পন্ন হয়নি। নিচের ব্রাউজার লগইন ব্যবহার করুন অথবা SHA-1 কপি করে Firebase-এ বসান।"
                                    loginError = msg
                                    onAuthError(msg)
                                }
                            )
                        },
                        enabled = !isOneTapBusy && !isWebBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_one_tap_button")
                    ) {
                        if (isOneTapBusy) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                        } else {
                            Icon(Icons.Rounded.OpenInBrowser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("১-ট্যাপ Google লগইন")
                        }
                    }
                } else if (isAdmin) {
                    Button(
                        onClick = { onToggleAdminMode(!isAdminMode) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_toggle_mode_button")
                    ) {
                        Text(if (isAdminMode) "কাস্টমার ভিউতে ফিরুন" else "এডমিন প্যানেল খুলুন")
                    }
                    OutlinedButton(
                        onClick = onOpenAdminControls,
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_open_theme_controls_button")
                    ) {
                        Icon(Icons.Rounded.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("থিম, পেমেন্ট ও UI কন্ট্রোল")
                    }
                } else {
                    Button(
                        onClick = { onSwitchGoogleAccount(true) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_switch_web_button")
                    ) {
                        Text("ব্রাউজার দিয়ে Merchant Gmail লগইন")
                    }
                    OutlinedButton(
                        onClick = { onSwitchGoogleAccount(false) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("merchant_switch_account_button")
                    ) {
                        Text("১-ট্যাপ Authorized Gmail পরিবর্তন")
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

                ApkShaFingerprintCard(
                    onCopiedMessage = onShowMessage
                )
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

@Composable
private fun ProfileMenuIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    palette: ProfilePalette
) {
    Surface(
        shape = CircleShape,
        color = palette.accent.copy(alpha = 0.14f),
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = palette.accent,
                modifier = Modifier.size(21.dp)
            )
        }
    }
}

@Composable
private fun ProfileSubPageScaffold(
    title: String,
    palette: ProfilePalette,
    onBack: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Surface(
            color = palette.cardBg,
            border = BorderStroke(0.5.dp, palette.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp)
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "ফিরে যান",
                        tint = palette.accent
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
private fun PersonalInfoSubPage(
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    defaultName: String,
    userPhone: String,
    userEmail: String,
    isAuthenticated: Boolean,
    isBusy: Boolean,
    palette: ProfilePalette,
    onSavePersonalInfo: (name: String, phone: String, gender: String, dateOfBirth: String, photoBase64: String?) -> Unit,
    onDeleteAccount: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val initialName = savedCustomerInfo.name.ifBlank {
        userProfile?.name?.ifBlank { defaultName } ?: defaultName
    }
    val firstSpaceIndex = initialName.indexOf(' ')
    val initialFirstName = if (firstSpaceIndex < 0) initialName else initialName.substring(0, firstSpaceIndex)
    val initialLastName = if (firstSpaceIndex < 0) "" else initialName.substring(firstSpaceIndex + 1).trim()

    var firstName by remember(initialName) { mutableStateOf(initialFirstName) }
    var lastName by remember(initialName) { mutableStateOf(initialLastName) }
    var phone by remember(savedCustomerInfo.phone, userProfile?.phone, userPhone) {
        mutableStateOf(savedCustomerInfo.phone.ifBlank { userProfile?.phone?.ifBlank { userPhone }.orEmpty() })
    }
    val email = userEmail.ifBlank { userProfile?.email.orEmpty() }
    val genderOptions = listOf("পুরুষ", "মহিলা", "অন্যান্য", "বলতে চাই না")
    var gender by remember(userProfile?.gender) {
        mutableStateOf(userProfile?.gender?.takeIf { it in genderOptions }.orEmpty())
    }
    var genderExpanded by remember { mutableStateOf(false) }
    var dateOfBirth by remember(userProfile?.dateOfBirth) {
        mutableStateOf(userProfile?.dateOfBirth.orEmpty())
    }
    var photoBase64State by remember(userProfile?.photoBase64) {
        mutableStateOf(userProfile?.photoBase64)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val compressed = MediaHelper.compressGalleryImageToBase64(context, uri, 140_000)
                if (compressed != null) {
                    photoBase64State = compressed
                } else {
                    onShowMessage("ছবি আপলোড করা যায়নি, আবার চেষ্টা করুন")
                }
            }
        }
    }

    val photoBitmap = remember(photoBase64State) {
        MediaHelper.decodeBase64ToBitmap(photoBase64State)
    }

    fun openDatePicker() {
        val calendar = Calendar.getInstance()
        val parts = dateOfBirth.split("/").mapNotNull { it.toIntOrNull() }
        if (parts.size == 3) {
            calendar.set(Calendar.YEAR, parts[2])
            calendar.set(Calendar.MONTH, parts[1] - 1)
            calendar.set(Calendar.DAY_OF_MONTH, parts[0])
        }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                dateOfBirth = String.format(Locale.ENGLISH, "%02d/%02d/%04d", dayOfMonth, month + 1, year)
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    ProfileSubPageScaffold(
        title = "ব্যক্তিগত তথ্য",
        palette = palette,
        onBack = onBack
    ) {
        // Profile photo with camera button
        Row(
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                Surface(
                    shape = CircleShape,
                    color = palette.cardAltBg,
                    border = BorderStroke(2.dp, palette.accent),
                    modifier = Modifier.size(112.dp)
                ) {
                    if (photoBitmap != null) {
                        Image(
                            bitmap = photoBitmap.asImageBitmap(),
                            contentDescription = "প্রোফাইল ছবি",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                        )
                    } else {
                        Image(
                            painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                            contentDescription = "বাজার করুন লোগো",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(6.dp)
                                .clip(CircleShape)
                        )
                    }
                }
                Surface(
                    onClick = { photoPickerLauncher.launch("image/*") },
                    shape = CircleShape,
                    color = palette.accent,
                    border = BorderStroke(2.dp, palette.pageBg),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.CameraAlt,
                            contentDescription = "ছবি পরিবর্তন করুন",
                            tint = palette.buttonContentOnAccent,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = "ছবি পরিবর্তন করতে ক্যামেরা আইকনে ট্যাপ করুন",
            style = MaterialTheme.typography.bodySmall,
            color = palette.textMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        // First Name / Last Name side by side
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = firstName,
                onValueChange = { firstName = it },
                label = { Text("নামের প্রথম অংশ *") },
                placeholder = { Text("যেমন: রাজন") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = lastName,
                onValueChange = { lastName = it },
                label = { Text("নামের শেষ অংশ") },
                placeholder = { Text("যেমন: আহমেদ") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.weight(1f)
            )
        }

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("মোবাইল নাম্বার") },
            placeholder = { Text("মোবাইল নাম্বার লিখুন") },
            trailingIcon = {
                if (phone.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "যাচাইকৃত",
                        tint = palette.accent
                    )
                }
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = email,
            onValueChange = {},
            readOnly = true,
            label = { Text("ইমেইল") },
            trailingIcon = {
                if (isAuthenticated && email.isNotBlank()) {
                    Icon(
                        imageVector = Icons.Rounded.Verified,
                        contentDescription = "যাচাইকৃত",
                        tint = palette.accent
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // Gender dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = gender,
                onValueChange = {},
                readOnly = true,
                label = { Text("লিঙ্গ") },
                placeholder = { Text("নির্বাচন করুন") },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.ArrowDropDown,
                        contentDescription = null,
                        tint = palette.accent
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { genderExpanded = true }
            )
            DropdownMenu(
                expanded = genderExpanded,
                onDismissRequest = { genderExpanded = false }
            ) {
                genderOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            gender = option
                            genderExpanded = false
                        }
                    )
                }
            }
        }

        // Date of Birth with calendar picker
        OutlinedTextField(
            value = dateOfBirth,
            onValueChange = {},
            readOnly = true,
            label = { Text("জন্ম তারিখ") },
            placeholder = { Text("দিন/মাস/বছর") },
            trailingIcon = {
                IconButton(onClick = { openDatePicker() }) {
                    Icon(
                        imageVector = Icons.Rounded.CalendarMonth,
                        contentDescription = "ক্যালেন্ডার খুলুন",
                        tint = palette.accent
                    )
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { openDatePicker() }
        )

        Button(
            onClick = {
                val fullName = (firstName.trim() + " " + lastName.trim()).trim()
                // Success/failure feedback comes from the ViewModel
                // snackbar; no toast here (it would also fire on failure).
                onSavePersonalInfo(fullName, phone.trim(), gender, dateOfBirth, photoBase64State)
            },
            enabled = !isBusy && firstName.trim().isNotEmpty(),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("update_profile_button")
        ) {
            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("প্রোফাইল আপডেট করুন")
        }

        OutlinedButton(
            onClick = { showDeleteConfirm = true },
            colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorCrimson),
            border = BorderStroke(1.dp, ErrorCrimson.copy(alpha = 0.5f)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 52.dp)
                .testTag("delete_account_button")
        ) {
            Icon(Icons.Rounded.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("অ্যাকাউন্ট ডিলিট করুন")
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("অ্যাকাউন্ট ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = {
                Text("অ্যাকাউন্ট মুছে ফেললে আপনার সব তথ্য ও অর্ডার হিস্টরি মুছে যাবে। এই কাজটি আর ফেরানো যাবে না।")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccount()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorCrimson)
                ) {
                    Text("মুছে ফেলুন")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("বাতিল") }
            }
        )
    }
}

@Composable
private fun OrderHistorySubPage(
    myOrders: List<Order>,
    palette: ProfilePalette,
    onBack: () -> Unit
) {
    var selectedOrder by remember { mutableStateOf<Order?>(null) }

    ProfileSubPageScaffold(
        title = "অর্ডার হিস্টরি",
        palette = palette,
        onBack = onBack
    ) {
        if (myOrders.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "এখনো কোনো অর্ডার করা হয়নি। কার্ট ট্যাব থেকে সহজে অর্ডার করুন।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else {
            myOrders.forEach { order ->
                val status = OrderStatus.fromRaw(order.status)
                Surface(
                    onClick = { selectedOrder = order },
                    shape = RoundedCornerShape(14.dp),
                    color = palette.cardBg,
                    border = BorderStroke(1.dp, palette.divider),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = order.itemsSummary.ifBlank { "অর্ডার" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${formatTaka(order.totalAmount)} • ${order.paymentMethod}",
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.textMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = palette.accent.copy(alpha = 0.16f)
                        ) {
                            Text(
                                text = status.labelBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = palette.accent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    val order = selectedOrder
    if (order != null) {
        val status = OrderStatus.fromRaw(order.status)
        val orderDate = order.createdAt?.toDate()?.let {
            SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.ENGLISH).format(it)
        } ?: "—"
        val fullAddress = listOf(order.addressNote, order.deliveryArea, order.locationAddress)
            .filter { it.isNotBlank() }
            .joinToString(", ")
            .ifBlank { "—" }
        // অর্ডারের বিস্তারিত পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
        ProfileSubPageScaffold(
            title = "অর্ডারের বিস্তারিত",
            palette = palette,
            onBack = { selectedOrder = null }
        ) {
                    Text(
                        text = "ক্রেতা: ${order.customerName.ifBlank { "—" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "মোবাইল: ${order.customerPhone.ifBlank { "—" }}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "ঠিকানা: $fullAddress",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    HorizontalDivider()
                    if (order.items.isNotEmpty()) {
                        order.items.forEach { itemMap ->
                            val itemName = itemMap["name"] as? String ?: ""
                            val itemQty = itemMap["quantityText"] as? String ?: ""
                            val itemSubtotal = (itemMap["subtotal"] as? Number)?.toLong()
                            if (itemName.isNotBlank()) {
                                Text(
                                    text = "• $itemName${if (itemQty.isNotBlank()) " ($itemQty)" else ""}" +
                                        if (itemSubtotal != null) " — ${formatTaka(itemSubtotal)}" else "",
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    } else {
                        Text(
                            text = order.itemsSummary.ifBlank { "অর্ডার" },
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    HorizontalDivider()
                    Text(
                        text = "মোট: ${formatTaka(order.totalAmount)}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "পেমেন্ট: ${order.paymentMethod}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "তারিখ: $orderDate",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "অবস্থা: ${status.labelBn}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
        }
    }
}

@Composable
private fun RewardPointsSubPage(
    userProfile: UserProfile?,
    palette: ProfilePalette,
    onBack: () -> Unit
) {
    ProfileSubPageScaffold(
        title = "রিওয়ার্ড পয়েন্ট",
        palette = palette,
        onBack = onBack
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.secondaryAccent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(24.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = palette.secondaryAccent.copy(alpha = 0.16f),
                    modifier = Modifier.size(72.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Stars,
                            contentDescription = null,
                            tint = palette.secondaryAccent,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }
                Text(
                    text = "আপনার রিওয়ার্ড পয়েন্ট",
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${userProfile?.rewardPoints ?: 0}",
                    style = MaterialTheme.typography.displayMedium,
                    color = palette.accent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "পয়েন্ট জমা হলে এখানে দেখা যাবে",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textMuted,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun AddressBookSubPage(
    savedCustomerInfo: SavedCustomerInfo,
    userProfile: UserProfile?,
    isAuthenticated: Boolean,
    isBusy: Boolean,
    palette: ProfilePalette,
    onSaveLocalCustomerInfo: (SavedCustomerInfo) -> Unit,
    onSaveProfile: (name: String, phone: String, area: DeliveryArea?, address: String) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val savedAddress = savedCustomerInfo.addressNote.ifBlank { userProfile?.addressNote.orEmpty() }
    val savedAreaTitle = savedCustomerInfo.deliveryArea?.title
        ?: userProfile?.deliveryArea?.takeIf { it.isNotBlank() }?.let { DeliveryArea.fromTitle(it).title }
    var editing by remember { mutableStateOf(false) }
    var addressText by remember(savedAddress) { mutableStateOf(savedAddress) }

    ProfileSubPageScaffold(
        title = "ঠিকানা বই",
        palette = palette,
        onBack = onBack
    ) {
        if (savedAddress.isBlank() && savedAreaTitle.isNullOrBlank() && !editing) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "এখনো কোনো ঠিকানা সংরক্ষণ করা হয়নি",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.textMuted,
                    modifier = Modifier.padding(16.dp)
                )
            }
        } else if (!editing) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.LocationOn,
                                contentDescription = null,
                                tint = palette.secondaryAccent,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "ডেলিভারি ঠিকানা",
                                style = MaterialTheme.typography.titleMedium,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        TextButton(
                            onClick = {
                                addressText = savedAddress
                                editing = true
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("এডিট", color = palette.accent)
                        }
                    }
                    if (!savedAreaTitle.isNullOrBlank()) {
                        Text(
                            text = "এলাকা: $savedAreaTitle",
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (savedAddress.isNotBlank()) {
                        Text(
                            text = savedAddress,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }

        if (editing || (savedAddress.isBlank() && savedAreaTitle.isNullOrBlank())) {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = palette.cardBg,
                border = BorderStroke(1.dp, palette.divider),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = if (editing) "ঠিকানা এডিট করুন" else "ঠিকানা যোগ করুন",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    OutlinedTextField(
                        value = addressText,
                        onValueChange = { addressText = it },
                        label = { Text("বাড়ি / রাস্তার ঠিকানা") },
                        placeholder = { Text("বাসা নং, রোড বা পরিচিত স্থান লিখুন") },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                val name = savedCustomerInfo.name.ifBlank { userProfile?.name.orEmpty() }
                                val phone = savedCustomerInfo.phone.ifBlank { userProfile?.phone.orEmpty() }
                                onSaveLocalCustomerInfo(
                                    savedCustomerInfo.copy(
                                        name = name,
                                        phone = phone,
                                        deliveryArea = savedCustomerInfo.deliveryArea,
                                        addressNote = addressText.trim()
                                    )
                                )
                                if (isAuthenticated) {
                                    onSaveProfile(
                                        name,
                                        phone,
                                        savedCustomerInfo.deliveryArea,
                                        addressText.trim()
                                    )
                                }
                                onShowMessage("আপনার ডেলিভারি ঠিকানা সংরক্ষণ হয়েছে")
                                editing = false
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("ঠিকানা সংরক্ষণ")
                        }
                        if (editing) {
                            OutlinedButton(
                                onClick = {
                                    addressText = savedAddress
                                    editing = false
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text("বাতিল")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactUsSubPage(
    storeSettings: StoreSettings,
    palette: ProfilePalette,
    onOpenMessages: () -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val title = storeSettings.contactTitle.ifBlank { "যোগাযোগ করুন" }
    val description = storeSettings.contactDescription
    val link = storeSettings.contactLink.trim()
    val isUrl = link.startsWith("http://") || link.startsWith("https://")

    ProfileSubPageScaffold(
        title = title,
        palette = palette,
        onBack = onBack
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = palette.cardBg,
            border = BorderStroke(1.dp, palette.divider),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.padding(16.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = CircleShape,
                        color = palette.accent.copy(alpha = 0.14f),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.ContactSupport,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                } else {
                    Text(
                        text = "পেমেন্ট / যোগাযোগ নম্বর: ${PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.textPrimary
                    )
                }
                if (link.isNotBlank() && !isUrl) {
                    Text(
                        text = link,
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Button(
                    onClick = onOpenMessages,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 52.dp)
                        .testTag("contact_send_message_button")
                ) {
                    Icon(Icons.Rounded.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("মেসেজ পাঠান")
                }
                if (isUrl) {
                    OutlinedButton(
                        onClick = {
                            runCatching {
                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link)))
                            }.onFailure {
                                onShowMessage("লিংক খোলা যায়নি")
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 52.dp)
                    ) {
                        Icon(Icons.Rounded.OpenInBrowser, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("লিংক খুলুন")
                    }
                }
            }
        }
    }
}
