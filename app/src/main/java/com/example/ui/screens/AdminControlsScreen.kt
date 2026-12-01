package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.model.AdminRecord
import com.example.data.model.AppReview
import com.example.data.model.AppThemePreset
import com.example.data.model.OfferBanner
import com.example.data.model.PrepaymentWallet
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.ProductSortMode
import com.example.data.model.QrLinkItem
import com.example.data.model.StoreNotice
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.repository.BazarRepository
import com.example.ui.components.ApkShaFingerprintCard
import com.example.ui.components.FullScreenEditPage
import com.example.ui.components.drawableResForKey
import com.example.ui.theme.parseHexColorOrNull
import com.example.util.AppSectionCopy
import com.example.util.MediaHelper
import com.example.util.SduiActionType
import com.example.util.SduiEngine
import com.example.util.SduiSection
import com.example.util.SduiSectionType
import com.example.util.SectionCopyCodec
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminControlsTab(
    banners: List<OfferBanner>,
    qrLinks: List<QrLinkItem> = emptyList(),
    storeSettings: StoreSettings,
    products: List<Product>,
    users: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    productReviews: List<ProductReview> = emptyList(),
    appReviews: List<AppReview> = emptyList(),
    storeNotices: List<StoreNotice> = emptyList(),
    isBusy: Boolean,
    onSaveStoreSettings: (StoreSettings) -> Unit,
    onSaveBanner: (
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
    ) -> Unit,
    onDeleteBanner: (String) -> Unit,
    onSaveStoreNotice: (String, String, () -> Unit) -> Unit = { _, _, _ -> },
    onUpdateStoreNotice: (String, String, String, () -> Unit) -> Unit = { _, _, _, _ -> },
    onDeleteStoreNotice: (String) -> Unit = {},
    onSaveQrLink: (
        existingQrId: String?,
        title: String,
        description: String,
        targetUrl: String,
        customImageBase64: String?,
        placement: String,
        active: Boolean,
        sortOrder: Long,
        onDone: () -> Unit
    ) -> Unit = { _, _, _, _, _, _, _, _, _ -> },
    onDeleteQrLink: (String) -> Unit = {},
    onGrantAdminAccess: (uid: String, email: String) -> Unit,
    onRevokeAdminAccess: (uid: String) -> Unit,
    onDeleteProductReview: (String) -> Unit = {},
    onDeleteAppReview: (String) -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var draft by remember(storeSettings) {
        mutableStateOf(
            storeSettings.copy(
                prepaymentNumber = storeSettings.prepaymentNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
                bkashNumber = storeSettings.bkashNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
                nagadNumber = storeSettings.nagadNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
                rocketNumber = storeSettings.rocketNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
                appDownloadUrl = storeSettings.appDownloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL },
                appDriveDownloadUrl = storeSettings.appDriveDownloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DRIVE_DOWNLOAD_URL }
            )
        )
    }
    LaunchedEffect(storeSettings) {
        draft = storeSettings.copy(
            prepaymentNumber = storeSettings.prepaymentNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
            bkashNumber = storeSettings.bkashNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
            nagadNumber = storeSettings.nagadNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
            rocketNumber = storeSettings.rocketNumber.ifBlank { PrepaymentWallet.MERCHANT_SEND_MONEY_NUMBER },
            appDownloadUrl = storeSettings.appDownloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL },
            appDriveDownloadUrl = storeSettings.appDriveDownloadUrl.ifBlank { DefaultCatalog.DEFAULT_APP_DRIVE_DOWNLOAD_URL }
        )
    }

    // কন্ট্রোল প্যানেল সিঙ্গেল লাইনে (#১৭) — সব গ্রুপ শুরুতে ভাঁজ করা থাকবে;
    // সারিতে ট্যাপ করলে ভিতরের এডিটর খুলবে। কোনো কন্ট্রোল বাদ দেওয়া হয়নি।
    var expandStoreInfoSection by remember { mutableStateOf(false) }
    var expandPaymentSection by remember { mutableStateOf(false) }
    var expandDiscountSection by remember { mutableStateOf(false) }
    var expandThemeSection by remember { mutableStateOf(false) }
    var expandProfileSection by remember { mutableStateOf(false) }
    var expandUiTextSection by remember { mutableStateOf(false) }
    var expandSduiSection by remember { mutableStateOf(false) }
    var expandSectionCopyEditor by remember { mutableStateOf(false) }
    var expandDeliverySection by remember { mutableStateOf(false) }
    var expandSocialSection by remember { mutableStateOf(false) }
    var expandPopupSection by remember { mutableStateOf(false) }
    var expandUpdateSection by remember { mutableStateOf(false) }
    var showAddPromoDialog by remember { mutableStateOf(false) }
    var editingSduiSection by remember { mutableStateOf<SduiSection?>(null) }

    var bannerSearchQuery by remember { mutableStateOf("") }
    var qrSearchQuery by remember { mutableStateOf("") }
    var editingQrLink by remember { mutableStateOf<QrLinkItem?>(null) }
    var showQrEditor by remember { mutableStateOf(false) }
    var qrPendingDelete by remember { mutableStateOf<QrLinkItem?>(null) }
    // ব্যানার / নোটিশ / রিভিউ ডিলিটে কনফার্মেশন (#৩৭)।
    var bannerPendingDelete by remember { mutableStateOf<OfferBanner?>(null) }
    var noticeSearchQuery by remember { mutableStateOf("") }
    var editingNotice by remember { mutableStateOf<StoreNotice?>(null) }
    var showNoticeEditor by remember { mutableStateOf(false) }
    var noticePendingDelete by remember { mutableStateOf<StoreNotice?>(null) }
    var reviewPendingDelete by remember { mutableStateOf<Pair<String, String>?>(null) }
    var reviewSearchQuery by remember { mutableStateOf("") }
    var reviewTypeFilter by remember { mutableStateOf("all") }

    val popupImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressGalleryImageToBase64(context, uri)
                if (b64 != null) {
                    draft = draft.copy(launchPopupImageBase64 = b64)
                    onShowMessage("পপ-আপ ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    var editingBanner by remember { mutableStateOf<OfferBanner?>(null) }
    var showBannerEditor by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. Live Storefront, Notice, Download Links (GitHub + Google Drive), Payment Wallets & Dynamic Theme/UI Control
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "ডাইনামিক স্টোর, থিম ও কন্ট্রোল",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "অ্যাপ আপডেট ছাড়াই থিম, রঙ, টেক্সট, পেমেন্ট নাম্বার ও ডাউনলোড লিংক পরিবর্তন করুন",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (draft.shopOpen) {
                                    draft.shopOpenLabel.ifBlank { "ডেলিভারি সার্ভিস চালু আছে" }
                                } else {
                                    "ডেলিভারি সার্ভিস সাময়িকভাবে বন্ধ"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (draft.shopOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "বন্ধ করলে গ্রাহকের হোম ও প্রোফাইলে বন্ধ বার্তা দেখাবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = draft.shopOpen,
                            onCheckedChange = { next ->
                                val updated = draft.copy(shopOpen = next)
                                draft = updated
                                onSaveStoreSettings(updated)
                            },
                            modifier = Modifier.testTag("admin_shop_open_switch")
                        )
                    }

                    // স্ট্যাটাসের লেখা, নোটিশ ও ডাউনলোড লিংক (#১৭) — এক লাইনের
                    // সারি; ট্যাপ করলে ভিতরের এডিটর খুলবে।
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandStoreInfoSection = !expandStoreInfoSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Campaign,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "স্ট্যাটাসের লেখা, নোটিশ ও ডাউনলোড লিংক",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Icon(
                                    imageVector = if (expandStoreInfoSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = "স্ট্যাটাস ও লিংক",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            AnimatedVisibility(visible = expandStoreInfoSection) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.padding(top = 8.dp)
                                ) {
                                OutlinedTextField(
                                    value = draft.shopOpenLabel,
                                    onValueChange = { draft = draft.copy(shopOpenLabel = it) },
                                    label = { Text("সার্ভিস চালু থাকার লেখা (স্ট্যাটাস)") },
                                    placeholder = { Text("ডেলিভারি সার্ভিস চালু আছে") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                OutlinedTextField(
                                    value = draft.announcementText,
                                    onValueChange = { draft = draft.copy(announcementText = it) },
                                    label = { Text("গ্রাহক নোটিশ বার্তা") },
                                    leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                // App Download Links: GitHub Release (আপডেট) + Google Drive (ডাউনলোড বাটন)
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(12.dp)
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Rounded.Link,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "অ্যাপ ডাউনলোড লিংক (GitHub + Google Drive)",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        Text(
                                            text = "এক-ট্যাপ আপডেটের পপ-আপ GitHub Release লিংক ব্যবহার করে; প্রোফাইল/হোমের ডাউনলোড বাটন Google Drive লিংক ব্যবহার করে।",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedTextField(
                                            value = draft.appDownloadUrl,
                                            onValueChange = { draft = draft.copy(appDownloadUrl = it) },
                                            label = { Text("GitHub Release ডিরেক্ট APK লিংক (আপডেটের জন্য)") },
                                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_github_release_url_input")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                draft = draft.copy(appDownloadUrl = DefaultCatalog.DEFAULT_APP_DOWNLOAD_URL)
                                                onShowMessage("ডিফল্ট GitHub Release লিংক বসানো হয়েছে")
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("ডিফল্ট GitHub লিংক ব্যবহার করুন")
                                        }
                                        OutlinedTextField(
                                            value = draft.appDriveDownloadUrl,
                                            onValueChange = { draft = draft.copy(appDriveDownloadUrl = it) },
                                            label = { Text("Google Drive ডাউনলোড লিংক (ডাউনলোড বাটনের জন্য)") },
                                            leadingIcon = { Icon(Icons.Rounded.Link, contentDescription = null) },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("admin_drive_download_url_input")
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                draft = draft.copy(appDriveDownloadUrl = DefaultCatalog.DEFAULT_APP_DRIVE_DOWNLOAD_URL)
                                                onShowMessage("ডিফল্ট Google Drive লিংক বসানো হয়েছে")
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Text("ডিফল্ট Drive লিংক ব্যবহার করুন")
                                        }
                                    }
                                }
                                }
                            }
                        }
                    }

                    // Payment Methods & Numbers Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandPaymentSection = !expandPaymentSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Payments,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "পেমেন্ট মেথড ও নির্ধারিত নাম্বার",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandPaymentSection = !expandPaymentSection }) {
                                    Icon(
                                        imageVector = if (expandPaymentSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "পেমেন্ট অপশন"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandPaymentSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("ক্যাশ অন ডেলিভারি (বাই ডিফল্ট)", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.enableCod,
                                            onCheckedChange = { draft = draft.copy(enableCod = it) }
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Switch(
                                            checked = draft.enableBkash,
                                            onCheckedChange = { draft = draft.copy(enableBkash = it) }
                                        )
                                        OutlinedTextField(
                                            value = draft.bkashNumber,
                                            onValueChange = { draft = draft.copy(bkashNumber = it) },
                                            label = { Text("বিকাশ নাম্বার") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Switch(
                                            checked = draft.enableNagad,
                                            onCheckedChange = { draft = draft.copy(enableNagad = it) }
                                        )
                                        OutlinedTextField(
                                            value = draft.nagadNumber,
                                            onValueChange = { draft = draft.copy(nagadNumber = it) },
                                            label = { Text("নগদ নাম্বার") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Switch(
                                            checked = draft.enableRocket,
                                            onCheckedChange = { draft = draft.copy(enableRocket = it) }
                                        )
                                        OutlinedTextField(
                                            value = draft.rocketNumber,
                                            onValueChange = { draft = draft.copy(rocketNumber = it) },
                                            label = { Text("রকেট নাম্বার") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // ছাড় নিয়ন্ত্রণ (#২১-ঘ) — অ্যাডমিন চালু/বন্ধ ও টাকার অঙ্ক বদলাতে পারবেন।
                    // প্রতি ৳৫০০-এর একক অর্ডারে ৳১০ ছাড় (একক অর্ডারের নিয়ম, #২১-গ)।
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandDiscountSection = !expandDiscountSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalOffer,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ছাড় নিয়ন্ত্রণ",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandDiscountSection = !expandDiscountSection }) {
                                    Icon(
                                        imageVector = if (expandDiscountSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "ছাড় অপশন"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandDiscountSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("ছাড় চালু আছে", style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                text = "প্রতি ${draft.discountBlockBdt} টাকার একক অর্ডারে ${draft.discountAmountBdt} টাকা ছাড়",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = draft.discountEnabled,
                                            onCheckedChange = { next ->
                                                val updated = draft.copy(discountEnabled = next)
                                                draft = updated
                                                onSaveStoreSettings(updated)
                                            },
                                            modifier = Modifier.testTag("admin_discount_enabled_switch")
                                        )
                                    }
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = draft.discountBlockBdt.toString(),
                                            onValueChange = { text ->
                                                text.toLongOrNull()?.let { v ->
                                                    draft = draft.copy(discountBlockBdt = v)
                                                }
                                            },
                                            label = { Text("ছাড়ের ধাপ (টাকা)") },
                                            placeholder = { Text("৫০০") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = draft.discountAmountBdt.toString(),
                                            onValueChange = { text ->
                                                text.toLongOrNull()?.let { v ->
                                                    draft = draft.copy(discountAmountBdt = v)
                                                }
                                            },
                                            label = { Text("ছাড়ের পরিমাণ (টাকা)") },
                                            placeholder = { Text("১০") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Text(
                                        text = "উদাহরণ: ধাপ ৫০০ ও পরিমাণ ১০ হলে ৫০০ টাকার অর্ডারে ১০ টাকা, ১০০০ টাকায় ২০ টাকা ছাড়।",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = {
                                            val clamped = draft.copy(
                                                discountBlockBdt = draft.discountBlockBdt.coerceIn(100L, 100000L),
                                                discountAmountBdt = draft.discountAmountBdt.coerceIn(0L, 100000L)
                                            )
                                            draft = clamped
                                            onSaveStoreSettings(clamped)
                                            onShowMessage("ছাড়ের নিয়ম সেভ হয়েছে")
                                        },
                                        enabled = !isBusy,
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("ছাড়ের নিয়ম সেভ করুন")
                                    }
                                }
                            }
                        }
                    }

                    // Dynamic Theme & Colors Control Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandThemeSection = !expandThemeSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Palette,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "থিম ও পেজের রঙ কন্ট্রোল",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandThemeSection = !expandThemeSection }) {
                                    Icon(
                                        imageVector = if (expandThemeSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "থিম কন্ট্রোল"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandThemeSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "রেডিমেড থিম বেছে নিন অথবা নিচে নিজের পছন্দমতো Hex রঙ দিন:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        AppThemePreset.entries.forEach { preset ->
                                            val swatchColor = parseHexColorOrNull(preset.primaryHex) ?: MaterialTheme.colorScheme.primary
                                            FilterChip(
                                                selected = draft.themePreset == preset.key,
                                                onClick = {
                                                    draft = draft.copy(
                                                        themePreset = preset.key,
                                                        darkThemeMode = preset.defaultDarkMode,
                                                        primaryColorHex = preset.primaryHex,
                                                        secondaryColorHex = preset.secondaryHex,
                                                        backgroundColorHex = preset.backgroundLightHex,
                                                        surfaceColorHex = preset.surfaceLightHex,
                                                        headerStartColorHex = preset.headerStartHex,
                                                        headerEndColorHex = preset.headerEndHex
                                                    )
                                                },
                                                leadingIcon = {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(14.dp)
                                                            .clip(CircleShape)
                                                            .background(swatchColor)
                                                    )
                                                },
                                                label = { Text(preset.labelBn) },
                                                modifier = Modifier.testTag("theme_preset_${preset.key}")
                                            )
                                        }
                                    }

                                    Text(
                                        text = "মোড (Light / Dark):",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        listOf("system" to "সিস্টেম", "light" to "লাইট", "dark" to "ডার্ক").forEach { (key, label) ->
                                            FilterChip(
                                                selected = draft.darkThemeMode == key,
                                                onClick = { draft = draft.copy(darkThemeMode = key) },
                                                label = { Text(label) }
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HexColorField(
                                            value = draft.primaryColorHex,
                                            label = "প্রাইমারি রঙ",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, primaryColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HexColorField(
                                            value = draft.secondaryColorHex,
                                            label = "অ্যাকসেন্ট রঙ",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, secondaryColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HexColorField(
                                            value = draft.backgroundColorHex,
                                            label = "পেজ ব্যাকগ্রাউন্ড",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, backgroundColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HexColorField(
                                            value = draft.surfaceColorHex,
                                            label = "কার্ডের রঙ",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, surfaceColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HexColorField(
                                            value = draft.headerStartColorHex,
                                            label = "হেডার শুরু রঙ",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, headerStartColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HexColorField(
                                            value = draft.headerEndColorHex,
                                            label = "হেডার শেষ রঙ",
                                            onValueChange = {
                                                draft = draft.copy(themePreset = AppThemePreset.CUSTOM.key, headerEndColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Profile ('আমি') Page Theme, Colors & Full UI Edit Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_profile_controls_section")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandProfileSection = !expandProfileSection }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Person,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "'আমি' (প্রোফাইল) পেজের থিম ও যাবতীয় এডিট",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandProfileSection = !expandProfileSection }) {
                                    Icon(
                                        imageVector = if (expandProfileSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "প্রোফাইল কন্ট্রোল"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandProfileSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "'আমি' পেজটি অ্যাপের থিম (লাইট/ডার্ক) অনুযায়ী চলবে, নাকি আলাদা থিম/রঙ ও লেখা থাকবে তা এখান থেকে সেট করুন:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        listOf(
                                            "follow_app" to "অ্যাপ অনুযায়ী",
                                            "light" to "লাইট মোড",
                                            "dark" to "ডার্ক / গোল্ড",
                                            "custom" to "কাস্টম রঙ"
                                        ).forEach { (key, label) ->
                                            FilterChip(
                                                selected = draft.profileThemeMode == key,
                                                onClick = { draft = draft.copy(profileThemeMode = key) },
                                                label = { Text(label) },
                                                modifier = Modifier.testTag("profile_theme_chip_$key")
                                            )
                                        }
                                    }

                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        HexColorField(
                                            value = draft.profileBgColorHex,
                                            label = "প্রোফাইল ব্যাকগ্রাউন্ড",
                                            onValueChange = {
                                                draft = draft.copy(profileThemeMode = "custom", profileBgColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HexColorField(
                                            value = draft.profileCardColorHex,
                                            label = "প্রোফাইল কার্ড রঙ",
                                            onValueChange = {
                                                draft = draft.copy(profileThemeMode = "custom", profileCardColorHex = it)
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    HexColorField(
                                        value = draft.profileAccentColorHex,
                                        label = "প্রোফাইল অ্যাকসেন্ট / আইকন রঙ",
                                        onValueChange = {
                                            draft = draft.copy(profileThemeMode = "custom", profileAccentColorHex = it)
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("'আমি'-তে নোটিশ বাটন দেখান", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.showProfileNoticeBtn,
                                            onCheckedChange = { draft = draft.copy(showProfileNoticeBtn = it) }
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("'আমি'-তে অ্যাপ আপডেট বাটন দেখান", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.showProfileUpdateBtn,
                                            onCheckedChange = { draft = draft.copy(showProfileUpdateBtn = it) }
                                        )
                                    }

                                    OutlinedTextField(
                                        value = draft.profileDefaultName,
                                        onValueChange = { draft = draft.copy(profileDefaultName = it) },
                                        label = { Text("প্রোফাইল ডিফল্ট নাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.profileDefaultSubtitle,
                                        onValueChange = { draft = draft.copy(profileDefaultSubtitle = it) },
                                        label = { Text("প্রোফাইল সাবটাইটেল") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.profileMenuTitle,
                                        onValueChange = { draft = draft.copy(profileMenuTitle = it) },
                                        label = { Text("মেনু পেজের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.profileNoticeBtnLabel,
                                        onValueChange = { draft = draft.copy(profileNoticeBtnLabel = it) },
                                        label = { Text("নোটিশ বাটনের লেখা") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.profileDeliveryCardTitle,
                                        onValueChange = { draft = draft.copy(profileDeliveryCardTitle = it) },
                                        label = { Text("ডেলিভারি তথ্য কার্ডের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.profileDeliveryCardSubtitle,
                                        onValueChange = { draft = draft.copy(profileDeliveryCardSubtitle = it) },
                                        label = { Text("ডেলিভারি তথ্য কার্ডের বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Dynamic UI Elements, Search Bar & Text Control Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandUiTextSection = !expandUiTextSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "হেডার, সার্চ বার, ব্যানার ও লেখা এডিট",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandUiTextSection = !expandUiTextSection }) {
                                    Icon(
                                        imageVector = if (expandUiTextSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "UI লেখা এডিট"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandUiTextSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = draft.brandTitle,
                                        onValueChange = { draft = draft.copy(brandTitle = it) },
                                        label = { Text("টপ হেডার শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.brandSubtitle,
                                        onValueChange = { draft = draft.copy(brandSubtitle = it) },
                                        label = { Text("টপ হেডার সাবটাইটেল") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.freeDeliveryBadgeText,
                                        onValueChange = { draft = draft.copy(freeDeliveryBadgeText = it) },
                                        label = { Text("ডেলিভারি ব্যাজ লেখা") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("হোমে সার্চ বার দেখান", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.showSearchBar,
                                            onCheckedChange = { draft = draft.copy(showSearchBar = it) }
                                        )
                                    }
                                    OutlinedTextField(
                                        value = draft.searchPlaceholder,
                                        onValueChange = { draft = draft.copy(searchPlaceholder = it) },
                                        label = { Text("সার্চ বারের ভেতরের লেখা (Placeholder)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("হোম অফার ব্যানার দেখান", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.showOfferBanners,
                                            onCheckedChange = { draft = draft.copy(showOfferBanners = it) }
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("হোম মাঝখানের নোটিশ বাটন দেখান", style = MaterialTheme.typography.bodyMedium)
                                        Switch(
                                            checked = draft.showNoticeBanner,
                                            onCheckedChange = { draft = draft.copy(showNoticeBanner = it) }
                                        )
                                    }
                                    OutlinedTextField(
                                        value = draft.noticeTitle,
                                        onValueChange = { draft = draft.copy(noticeTitle = it) },
                                        label = { Text("নোটিশ বাটনের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.allCategoriesChipLabel,
                                        onValueChange = { draft = draft.copy(allCategoriesChipLabel = it) },
                                        label = { Text("'সব পণ্য' ফিল্টার বাটনের লেখা") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.homeProductsTitle,
                                        onValueChange = { draft = draft.copy(homeProductsTitle = it) },
                                        label = { Text("হোম পণ্যের উপরের শিরোনাম (ঐচ্ছিক)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.shopClosedMessage,
                                        onValueChange = { draft = draft.copy(shopClosedMessage = it) },
                                        label = { Text("দোকান বন্ধ থাকলে দেখানোর বার্তা") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.cartTitle,
                                        onValueChange = { draft = draft.copy(cartTitle = it) },
                                        label = { Text("কার্ট পেজের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.savedInfoCardTitle,
                                        onValueChange = { draft = draft.copy(savedInfoCardTitle = it) },
                                        label = { Text("সেভ করা ঠিকানা কার্ডের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.logoutButtonLabel,
                                        onValueChange = { draft = draft.copy(logoutButtonLabel = it) },
                                        label = { Text("লগ আউট বাটনের লেখা") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.appReviewsSectionTitle,
                                        onValueChange = { draft = draft.copy(appReviewsSectionTitle = it) },
                                        label = { Text("অ্যাপ রিভিউ সেকশনের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.downloadSectionTitle,
                                        onValueChange = { draft = draft.copy(downloadSectionTitle = it) },
                                        label = { Text("ডাউনলোড সেকশনের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    HorizontalDivider()
                                    Text(
                                        text = "নিচের নেভিগেশন ট্যাবের নাম ও প্রদর্শন:",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = draft.tabHomeLabel,
                                            onValueChange = { draft = draft.copy(tabHomeLabel = it) },
                                            label = { Text("হোম ট্যাব") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = draft.tabCategoriesLabel,
                                            onValueChange = { draft = draft.copy(tabCategoriesLabel = it) },
                                            label = { Text("ক্যাটাগরি ট্যাব") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = draft.tabCartLabel,
                                            onValueChange = { draft = draft.copy(tabCartLabel = it) },
                                            label = { Text("কার্ট ট্যাব") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = draft.tabMessagesLabel,
                                            onValueChange = { draft = draft.copy(tabMessagesLabel = it) },
                                            label = { Text("মেসেজ ট্যাব") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = draft.tabProfileLabel,
                                        onValueChange = { draft = draft.copy(tabProfileLabel = it) },
                                        label = { Text("প্রোফাইল ('আমি') ট্যাব") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )

                                    AdminToggleRow("নিচে 'ক্যাটাগরি' ট্যাব দেখান", draft.showCategoriesTab) {
                                        draft = draft.copy(showCategoriesTab = it)
                                    }
                                    AdminToggleRow("নিচে 'কার্ট' ট্যাব দেখান", draft.showCartTab) {
                                        draft = draft.copy(showCartTab = it)
                                    }
                                    AdminToggleRow("নিচে 'মেসেজ' ট্যাব দেখান", draft.showMessagesTab) {
                                        draft = draft.copy(showMessagesTab = it)
                                    }
                                    AdminToggleRow("প্রোফাইলে 'আমার অর্ডারসমূহ' দেখান", draft.showProfileOrdersSection) {
                                        draft = draft.copy(showProfileOrdersSection = it)
                                    }
                                    AdminToggleRow("প্রোফাইলে 'রেফার ও ইনভাইট' দেখান", draft.showReferralSection) {
                                        draft = draft.copy(showReferralSection = it)
                                    }
                                    AdminToggleRow("পণ্য কার্ডে স্টার রেটিং ব্যাজ দেখান", draft.showProductRatings) {
                                        draft = draft.copy(showProductRatings = it)
                                    }
                                    AdminToggleRow("হোমে 'অ্যাপ রিভিউ' সেকশন দেখান", draft.showAppReviewsSection) {
                                        draft = draft.copy(showAppReviewsSection = it)
                                    }
                                }
                            }
                        }
                    }

                    // Server-Driven UI (SDUI) Home Section Order & Show/Hide Manager
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_sdui_layout_section")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandSduiSection = !expandSduiSection }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "SDUI হোম লেআউট ও সেকশন সাজানো",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandSduiSection = !expandSduiSection }) {
                                    Icon(
                                        imageVector = if (expandSduiSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "SDUI লেআউট"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandSduiSection) {
                                val sections = remember(draft.sduiLayoutJson) {
                                    SduiEngine.parseOrDefault(draft.sduiLayoutJson)
                                }
                                val commitSections: (List<SduiSection>) -> Unit = { updatedList ->
                                    draft = draft.copy(sduiLayoutJson = SduiEngine.toJson(updatedList))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "হোম স্ক্রিনের প্রতিটি সেকশন উপরে/নিচে নিন, লুকান অথবা নতুন প্রোমো কার্ড যোগ করুন:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    sections.forEachIndexed { idx, sec ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${idx + 1}. ${sec.title.ifBlank { sec.type.labelBn }}",
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            fontWeight = FontWeight.SemiBold,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                        val previewLine = sec.headline.ifBlank {
                                                            sec.subtitle.ifBlank { sec.description }
                                                        }
                                                        if (previewLine.isNotBlank()) {
                                                            Text(
                                                                text = previewLine,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                    IconButton(
                                                        onClick = { editingSduiSection = sec },
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Icon(
                                                            Icons.Rounded.Edit,
                                                            contentDescription = "সেকশনের লেখা এডিট",
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(17.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            if (idx > 0) {
                                                                val copy = sections.toMutableList()
                                                                val item = copy.removeAt(idx)
                                                                copy.add(idx - 1, item)
                                                                commitSections(copy)
                                                            }
                                                        },
                                                        enabled = idx > 0,
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.ArrowUpward, contentDescription = "উপরে নিন", modifier = Modifier.size(16.dp))
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            if (idx < sections.lastIndex) {
                                                                val copy = sections.toMutableList()
                                                                val item = copy.removeAt(idx)
                                                                copy.add(idx + 1, item)
                                                                commitSections(copy)
                                                            }
                                                        },
                                                        enabled = idx < sections.lastIndex,
                                                        modifier = Modifier.size(34.dp)
                                                    ) {
                                                        Icon(Icons.Rounded.ArrowDownward, contentDescription = "নিচে নিন", modifier = Modifier.size(16.dp))
                                                    }
                                                    Switch(
                                                        checked = sec.visible,
                                                        onCheckedChange = { vis ->
                                                            commitSections(
                                                                sections.mapIndexed { i, item ->
                                                                    if (i == idx) item.copy(visible = vis) else item
                                                                }
                                                            )
                                                        }
                                                    )
                                                    if (sec.type == SduiSectionType.PROMO_CARD) {
                                                        IconButton(
                                                            onClick = {
                                                                commitSections(sections.filterIndexed { i, _ -> i != idx })
                                                            },
                                                            modifier = Modifier.size(34.dp)
                                                        ) {
                                                            Icon(Icons.Rounded.Delete, contentDescription = "মুছুন", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                                        }
                                                    }
                                                }
                                            }
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Button(
                                                onClick = { showAddPromoDialog = true },
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .testTag("admin_add_sdui_promo_button")
                                            ) {
                                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("নতুন প্রোমো কার্ড")
                                            }
                                            OutlinedButton(
                                                onClick = {
                                                    commitSections(SduiEngine.defaultLayout())
                                                    onShowMessage("ডিফল্ট লেআউট রিসেট হয়েছে (সেভ বাটনে চাপুন)")
                                                },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("রিসেট")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                    // Global Section Titles, Headlines & Descriptions Editor (AppSectionCopy)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_section_copy_editor")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandSectionCopyEditor = !expandSectionCopyEditor }
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "সকল পেজ ও সেকশনের হেডলাইন/বিবরণ এডিট",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandSectionCopyEditor = !expandSectionCopyEditor }) {
                                    Icon(
                                        imageVector = if (expandSectionCopyEditor) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "সেকশনের টেক্সট এডিট"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandSectionCopyEditor) {
                                val copy = remember(draft.sectionCopyJson) {
                                    SectionCopyCodec.parseOrDefault(draft.sectionCopyJson)
                                }
                                val commitCopy: (AppSectionCopy) -> Unit = { updated ->
                                    draft = draft.copy(sectionCopyJson = SectionCopyCodec.toJson(updated))
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "কাস্টমারের চাহিদা সাজেশন, ক্যাটাগরি, কার্ট, চেকআউট, মেসেজ, অর্ডার, রেফারেল ও লিংক সেকশনের শিরোনাম, হেডলাইন ও বিবরণ:",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    OutlinedTextField(
                                        value = copy.personalizedTitle,
                                        onValueChange = { commitCopy(copy.copy(personalizedTitle = it)) },
                                        label = { Text("চাহিদা ও পছন্দ সেকশনের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.personalizedHeadline,
                                        onValueChange = { commitCopy(copy.copy(personalizedHeadline = it)) },
                                        label = { Text("কাস্টম হেডলাইন (খালি রাখলে স্বয়ংক্রিয়)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.personalizedDescription,
                                        onValueChange = { commitCopy(copy.copy(personalizedDescription = it)) },
                                        label = { Text("কাস্টম বিবরণ (খালি রাখলে স্বয়ংক্রিয়)") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.categoriesScreenTitle,
                                        onValueChange = { commitCopy(copy.copy(categoriesScreenTitle = it)) },
                                        label = { Text("ক্যাটাগরি পেজ শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.categoriesScreenHeadline,
                                        onValueChange = { commitCopy(copy.copy(categoriesScreenHeadline = it)) },
                                        label = { Text("ক্যাটাগরি পেজ হেডলাইন") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.categoriesScreenDescription,
                                        onValueChange = { commitCopy(copy.copy(categoriesScreenDescription = it)) },
                                        label = { Text("ক্যাটাগরি পেজ বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.cartHeadline,
                                        onValueChange = { commitCopy(copy.copy(cartHeadline = it)) },
                                        label = { Text("কার্ট পেজ হেডলাইন") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.cartDescription,
                                        onValueChange = { commitCopy(copy.copy(cartDescription = it)) },
                                        label = { Text("কার্ট পেজ বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.checkoutTitle,
                                        onValueChange = { commitCopy(copy.copy(checkoutTitle = it)) },
                                        label = { Text("চেকআউট শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.checkoutDescription,
                                        onValueChange = { commitCopy(copy.copy(checkoutDescription = it)) },
                                        label = { Text("চেকআউট বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.messagesTitle,
                                        onValueChange = { commitCopy(copy.copy(messagesTitle = it)) },
                                        label = { Text("মেসেজ পেজ শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.messagesSubtitle,
                                        onValueChange = { commitCopy(copy.copy(messagesSubtitle = it)) },
                                        label = { Text("মেসেজ পেজ বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.ordersSectionTitle,
                                        onValueChange = { commitCopy(copy.copy(ordersSectionTitle = it)) },
                                        label = { Text("অর্ডার তালিকা সেকশন শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.ordersSectionDesc,
                                        onValueChange = { commitCopy(copy.copy(ordersSectionDesc = it)) },
                                        label = { Text("অর্ডার তালিকা বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.referralTitle,
                                        onValueChange = { commitCopy(copy.copy(referralTitle = it)) },
                                        label = { Text("রেফারেল সেকশন শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.referralDesc,
                                        onValueChange = { commitCopy(copy.copy(referralDesc = it)) },
                                        label = { Text("রেফারেল বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.appReviewsHeadline,
                                        onValueChange = { commitCopy(copy.copy(appReviewsHeadline = it)) },
                                        label = { Text("অ্যাপ রিভিউ হেডলাইন") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.appReviewsDesc,
                                        onValueChange = { commitCopy(copy.copy(appReviewsDesc = it)) },
                                        label = { Text("অ্যাপ রিভিউ বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.qrSectionTitle,
                                        onValueChange = { commitCopy(copy.copy(qrSectionTitle = it)) },
                                        label = { Text("লিংক সেকশন শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = copy.qrSectionDesc,
                                        onValueChange = { commitCopy(copy.copy(qrSectionDesc = it)) },
                                        label = { Text("লিংক সেকশন বিবরণ") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedButton(
                                        onClick = {
                                            commitCopy(AppSectionCopy())
                                            onShowMessage("ডিফল্ট টেক্সট রিসেট হয়েছে (সেভ বাটনে চাপুন)")
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("ডিফল্ট টেক্সট রিসেট")
                                    }
                                }
                            }
                        }
                    }

                    // Delivery Rules & Product Sort Mode
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_delivery_rules_section")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandDeliverySection = !expandDeliverySection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalShipping,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ডেলিভারি চার্জ ও পণ্য সাজানোর নিয়ম",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandDeliverySection = !expandDeliverySection }) {
                                    Icon(
                                        imageVector = if (expandDeliverySection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "ডেলিভারি নিয়ম"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandDeliverySection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = if (draft.deliveryFeeBdt > 0.0) draft.deliveryFeeBdt.roundToInt().toString() else "",
                                            onValueChange = { raw ->
                                                val v = raw.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                                                draft = draft.copy(deliveryFeeBdt = v)
                                            },
                                            label = { Text("ডেলিভারি চার্জ (৳)") },
                                            placeholder = { Text("0 = ফ্রি") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = if (draft.freeDeliveryMinOrderBdt > 0.0) draft.freeDeliveryMinOrderBdt.roundToInt().toString() else "",
                                            onValueChange = { raw ->
                                                val v = raw.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                                                draft = draft.copy(freeDeliveryMinOrderBdt = v)
                                            },
                                            label = { Text("ফ্রি ডেলিভারি সীমা (৳)") },
                                            placeholder = { Text("যেমন: 500") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    OutlinedTextField(
                                        value = if (draft.minOrderAmountBdt > 0.0) draft.minOrderAmountBdt.roundToInt().toString() else "",
                                        onValueChange = { raw ->
                                            val v = raw.filter { it.isDigit() }.toDoubleOrNull() ?: 0.0
                                            draft = draft.copy(minOrderAmountBdt = v)
                                        },
                                        label = { Text("সর্বনিম্ন অর্ডার পরিমাণ (৳) — 0 হলে কোনো শর্ত নেই") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    AdminToggleRow("কার্ট পেজে ডেলিভারি নিয়ম ব্যানার দেখান", draft.showCartDeliveryRuleBanner) {
                                        draft = draft.copy(showCartDeliveryRuleBanner = it)
                                    }
                                    Text(
                                        text = "প্রিভিউ: ${draft.adminDeliveryRuleSummary()}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    HorizontalDivider()
                                    Text(
                                        text = "পণ্য সাজানোর ক্রম (Sorting):",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ProductSortMode.entries.forEach { mode ->
                                            FilterChip(
                                                selected = ProductSortMode.fromKey(draft.productSortMode) == mode,
                                                onClick = { draft = draft.copy(productSortMode = mode.key) },
                                                label = { Text(mode.labelBn) }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Social Media Links Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandSocialSection = !expandSocialSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "সোশ্যাল মিডিয়া ও যোগাযোগ লিংক",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandSocialSection = !expandSocialSection }) {
                                    Icon(
                                        imageVector = if (expandSocialSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "সোশ্যাল লিংক"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandSocialSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AdminToggleRow("হোম ও প্রোফাইলে সোশ্যাল বাটন দেখান", draft.showSocialLinks) {
                                        draft = draft.copy(showSocialLinks = it)
                                    }
                                    OutlinedTextField(
                                        value = draft.socialFacebookUrl,
                                        onValueChange = { draft = draft.copy(socialFacebookUrl = it) },
                                        label = { Text("Facebook পেজ / প্রোফাইল লিংক") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.socialWhatsAppNumber,
                                        onValueChange = { draft = draft.copy(socialWhatsAppNumber = it) },
                                        label = { Text("WhatsApp নাম্বার (যেমন: 017XXXXXXXX)") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.socialYouTubeUrl,
                                        onValueChange = { draft = draft.copy(socialYouTubeUrl = it) },
                                        label = { Text("YouTube চ্যানেল লিংক") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.socialWebsiteUrl,
                                        onValueChange = { draft = draft.copy(socialWebsiteUrl = it) },
                                        label = { Text("ওয়েবসাইট লিংক (ঐচ্ছিক)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    HorizontalDivider()
                                    Text(
                                        text = "যোগাযোগ সেকশন (শিরোনাম + লিংক, সোশ্যাল আইকন ছাড়া দেখাবে)",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    AdminToggleRow("হোম ও প্রোফাইলে যোগাযোগ সেকশন দেখান", draft.showContactSection) {
                                        draft = draft.copy(showContactSection = it)
                                    }
                                    OutlinedTextField(
                                        value = draft.contactTitle,
                                        onValueChange = { draft = draft.copy(contactTitle = it) },
                                        label = { Text("যোগাযোগ সেকশনের শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.contactLink,
                                        onValueChange = { draft = draft.copy(contactLink = it) },
                                        label = { Text("যোগাযোগ লিংক (ফোন / WhatsApp / পেজ লিংক)") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.contactDescription,
                                        onValueChange = { draft = draft.copy(contactDescription = it) },
                                        label = { Text("যোগাযোগ বিবরণ (ঐচ্ছিক)") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }

                    // Cold-Start Launch Popup Announcement Control
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandPopupSection = !expandPopupSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "লঞ্চ পপ-আপ ব্যানার (অ্যাপ খুললেই)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandPopupSection = !expandPopupSection }) {
                                    Icon(
                                        imageVector = if (expandPopupSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "লঞ্চ পপ-আপ"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandPopupSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    AdminToggleRow("অ্যাপ চালুর সাথে সাথে পপ-আপ দেখান", draft.launchPopupEnabled) {
                                        draft = draft.copy(launchPopupEnabled = it)
                                    }
                                    OutlinedTextField(
                                        value = draft.launchPopupTitle,
                                        onValueChange = { draft = draft.copy(launchPopupTitle = it) },
                                        label = { Text("পপ-আপ শিরোনাম") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.launchPopupMessage,
                                        onValueChange = { draft = draft.copy(launchPopupMessage = it) },
                                        label = { Text("পপ-আপ বার্তা") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = draft.launchPopupCtaText,
                                        onValueChange = { draft = draft.copy(launchPopupCtaText = it) },
                                        label = { Text("বাটনের লেখা") },
                                        placeholder = { Text("ঠিক আছে") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = {
                                                popupImagePicker.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            shape = RoundedCornerShape(12.dp)
                                        ) {
                                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("পপ-আপ ছবি আপলোড")
                                        }
                                        if (!draft.launchPopupImageBase64.isNullOrBlank()) {
                                            OutlinedButton(
                                                onClick = { draft = draft.copy(launchPopupImageBase64 = null) },
                                                shape = RoundedCornerShape(12.dp)
                                            ) {
                                                Text("ছবি মুছুন", color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                    val popupBmp = remember(draft.launchPopupImageBase64) {
                                        MediaHelper.decodeBase64ToBitmap(draft.launchPopupImageBase64)
                                    }
                                    if (popupBmp != null) {
                                        Image(
                                            bitmap = popupBmp.asImageBitmap(),
                                            contentDescription = "পপ-আপ ছবি প্রিভিউ",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // In-App Update Push Control Section
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { expandUpdateSection = !expandUpdateSection }
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Rounded.SystemUpdate,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "ইন-অ্যাপ আপডেট কন্ট্রোল (নতুন ভার্সন)",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                IconButton(onClick = { expandUpdateSection = !expandUpdateSection }) {
                                    Icon(
                                        imageVector = if (expandUpdateSection) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = "আপডেট কন্ট্রোল"
                                    )
                                }
                            }
                            AnimatedVisibility(visible = expandUpdateSection) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(
                                        text = "নতুন APK GitHub Release-এ দিলে এখানে ভার্সন কোড বাড়ালে সব কাস্টমার অ্যাপের ভেতর থেকেই ট্যাপ করে আপডেট করতে পারবে। (বর্তমান APK: v${BuildConfig.VERSION_NAME} • Code ${BuildConfig.VERSION_CODE})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        OutlinedTextField(
                                            value = draft.latestVersionCode.toString(),
                                            onValueChange = { raw ->
                                                val parsed = raw.filter { it.isDigit() }.toLongOrNull() ?: 1L
                                                draft = draft.copy(latestVersionCode = parsed.coerceAtLeast(1L))
                                            },
                                            label = { Text("ভার্সন কোড") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("admin_latest_version_code_input")
                                        )
                                        OutlinedTextField(
                                            value = draft.latestVersionName,
                                            onValueChange = { draft = draft.copy(latestVersionName = it) },
                                            label = { Text("ভার্সন নাম (যেমন: 1.1)") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("admin_latest_version_name_input")
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val nextCode = maxOf(draft.latestVersionCode, BuildConfig.VERSION_CODE.toLong()) + 1L
                                            draft = draft.copy(
                                                latestVersionCode = nextCode,
                                                latestVersionName = "1.$nextCode"
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.testTag("admin_bump_version_button")
                                    ) {
                                        Icon(Icons.Rounded.SystemUpdate, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("+১ নতুন আপডেট ভার্সন সেট করুন")
                                    }
                                    OutlinedTextField(
                                        value = draft.updateReleaseNotes,
                                        onValueChange = { draft = draft.copy(updateReleaseNotes = it) },
                                        label = { Text("আপডেটে নতুন যা যুক্ত হয়েছে (নোট)") },
                                        placeholder = { Text("যেমন: নতুন ডিজাইন ও দ্রুত অর্ডার সুবিধা যুক্ত হয়েছে") },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            verticalArrangement = Arrangement.spacedBy(2.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("আপডেট নোটিশ দেখান", style = MaterialTheme.typography.bodyMedium)
                                            Text(
                                                "গ্রাহক চাইলে ক্রস (×) চেপে পরে আপডেট করতে পারবে — আপডেট কখনো বাধ্যতামূলক নয়, অ্যাপ ব্যবহার বন্ধ হবে না।",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = draft.forceUpdate,
                                            onCheckedChange = { draft = draft.copy(forceUpdate = it) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = {
                                val reset = DefaultCatalog.defaultStoreSettings.copy(
                                    announcementText = draft.announcementText,
                                    appDownloadUrl = draft.appDownloadUrl
                                )
                                draft = reset
                                onSaveStoreSettings(reset)
                            },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("ডিফল্ট থিম")
                        }
                        Button(
                            onClick = { onSaveStoreSettings(draft) },
                            enabled = !isBusy,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("admin_save_all_store_settings_button")
                        ) {
                            Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("সেভ ও লাইভ পাবলিশ")
                        }
                    }
                }
            }
        }

        // 2. Home Offer Banner Slideshow Manager (Searchable & Reorderable)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "হোম অফার ব্যানার স্লাইড (${banners.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "পণ্যের অফার স্লাইড শো যোগ, সার্চ ও ক্রম নিয়ন্ত্রণ করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingBanner = null
                            showBannerEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("admin_add_banner_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("ব্যানার যোগ")
                    }
                }
                OutlinedTextField(
                    value = bannerSearchQuery,
                    onValueChange = { bannerSearchQuery = it },
                    placeholder = { Text("অফার ব্যানার খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (bannerSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { bannerSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_banners_search")
                )
            }
        }

        val sortedBanners = banners.sortedBy { it.sortOrder }
        val filteredBanners = sortedBanners.filter {
            val clean = bannerSearchQuery.trim().lowercase()
            clean.isEmpty() ||
                it.title.lowercase().contains(clean) ||
                it.subtitle.lowercase().contains(clean) ||
                it.badgeText.lowercase().contains(clean)
        }
        items(filteredBanners, key = { it.id }) { banner ->
            val bIdx = sortedBanners.indexOfFirst { it.id == banner.id }
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(12.dp)
                ) {
                    BannerThumbPreview(
                        imageKey = banner.imageKey,
                        customImageBase64 = banner.customImageBase64,
                        modifier = Modifier.size(64.dp).clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (banner.active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = "${banner.badgeText} • ${if (banner.active) "চালু" else "বন্ধ"}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = banner.title,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = banner.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                if (bIdx > 0) {
                                    val prev = sortedBanners[bIdx - 1]
                                    onSaveBanner(
                                        banner.id, banner.title, banner.subtitle, banner.badgeText,
                                        banner.imageKey, banner.customImageBase64, banner.linkedProductId,
                                        banner.accentColorKey, banner.active, prev.sortOrder.coerceAtMost(banner.sortOrder - 1)
                                    ) {}
                                    onSaveBanner(
                                        prev.id, prev.title, prev.subtitle, prev.badgeText,
                                        prev.imageKey, prev.customImageBase64, prev.linkedProductId,
                                        prev.accentColorKey, prev.active, banner.sortOrder.coerceAtLeast(prev.sortOrder + 1)
                                    ) {}
                                }
                            },
                            enabled = bIdx > 0,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowUpward, contentDescription = "উপরে নিন", modifier = Modifier.size(16.dp))
                        }
                        IconButton(
                            onClick = {
                                if (bIdx in 0 until sortedBanners.lastIndex) {
                                    val next = sortedBanners[bIdx + 1]
                                    onSaveBanner(
                                        banner.id, banner.title, banner.subtitle, banner.badgeText,
                                        banner.imageKey, banner.customImageBase64, banner.linkedProductId,
                                        banner.accentColorKey, banner.active, next.sortOrder.coerceAtLeast(banner.sortOrder + 1)
                                    ) {}
                                    onSaveBanner(
                                        next.id, next.title, next.subtitle, next.badgeText,
                                        next.imageKey, next.customImageBase64, next.linkedProductId,
                                        next.accentColorKey, next.active, banner.sortOrder.coerceAtMost(next.sortOrder - 1)
                                    ) {}
                                }
                            },
                            enabled = bIdx in 0 until sortedBanners.lastIndex,
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(Icons.Rounded.ArrowDownward, contentDescription = "নিচে নিন", modifier = Modifier.size(16.dp))
                        }
                    }
                    Switch(
                        checked = banner.active,
                        onCheckedChange = { isAct ->
                            onSaveBanner(
                                banner.id,
                                banner.title,
                                banner.subtitle,
                                banner.badgeText,
                                banner.imageKey,
                                banner.customImageBase64,
                                banner.linkedProductId,
                                banner.accentColorKey,
                                isAct,
                                banner.sortOrder
                            ) {}
                        }
                    )
                    IconButton(onClick = {
                        editingBanner = banner
                        showBannerEditor = true
                    }) {
                        Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary)
                    }
                    IconButton(onClick = { bannerPendingDelete = banner }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // 2.4 স্টোর নোটিশ ম্যানেজার (#৩৭) — গ্রাহকের হোমে দেখানো নোটিশ
        // যোগ / এডিট / ডিলিট। রুলসে নোটিশের update নিষিদ্ধ, তাই এডিট =
        // নতুন নোটিশ বানিয়ে পুরনোটা ডিলিট (ViewModel-এ)।
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "স্টোর নোটিশ (${storeNotices.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "গ্রাহকের হোম স্ক্রিনে দেখানো নোটিশ যোগ, এডিট ও ডিলিট করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingNotice = null
                            showNoticeEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("admin_add_notice_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("নোটিশ যোগ")
                    }
                }
                OutlinedTextField(
                    value = noticeSearchQuery,
                    onValueChange = { noticeSearchQuery = it },
                    placeholder = { Text("নোটিশ খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (noticeSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { noticeSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_notices_search")
                )
            }
        }

        val filteredNotices = storeNotices.filter {
            val clean = noticeSearchQuery.trim().lowercase()
            clean.isEmpty() ||
                it.title.lowercase().contains(clean) ||
                it.message.lowercase().contains(clean)
        }
        if (filteredNotices.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (storeNotices.isEmpty()) "এখনো কোনো নোটিশ যোগ করা হয়নি" else "কোনো নোটিশ খুঁজে পাওয়া যায়নি",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredNotices, key = { it.id }) { notice ->
                val noticeDate = remember(notice.createdAt) {
                    notice.createdAt?.toDate()?.let { date ->
                        SimpleDateFormat("dd MMM yyyy", Locale.ENGLISH).format(date)
                    } ?: ""
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Campaign,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = notice.title.ifBlank { "নোটিশ" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (notice.message.isNotBlank()) {
                                Text(
                                    text = notice.message,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (noticeDate.isNotBlank()) {
                                Text(
                                    text = noticeDate,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        IconButton(onClick = {
                            editingNotice = notice
                            showNoticeEditor = true
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "এডিট", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { noticePendingDelete = notice }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // 2.5 Link Manager (QR সরানো হয়েছে — শুধু লিংক)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "লিংক ম্যানেজার (${qrLinks.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "পেমেন্ট, ওয়েবসাইট বা দরকারি লিংক আপলোড/এডিট করুন",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            editingQrLink = null
                            showQrEditor = true
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.testTag("admin_add_qr_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("লিংক যোগ")
                    }
                }
                OutlinedTextField(
                    value = qrSearchQuery,
                    onValueChange = { qrSearchQuery = it },
                    placeholder = { Text("শিরোনাম বা লিংক খুঁজুন...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (qrSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { qrSearchQuery = "" }) {
                                Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_qr_search")
                )
            }
        }

        val filteredQrLinks = qrLinks
            .sortedBy { it.sortOrder }
            .filter {
                val clean = qrSearchQuery.trim().lowercase()
                clean.isEmpty() ||
                    it.title.lowercase().contains(clean) ||
                    it.description.lowercase().contains(clean) ||
                    it.targetUrl.lowercase().contains(clean) ||
                    it.placement.lowercase().contains(clean)
            }

        if (filteredQrLinks.isEmpty()) {
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (qrLinks.isEmpty()) "এখনো কোনো লিংক যোগ করা হয়নি" else "কোনো লিংক খুঁজে পাওয়া যায়নি",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(18.dp)
                    )
                }
            }
        } else {
            items(filteredQrLinks, key = { "qr_${it.id}" }) { qr ->
                val customBmp = remember(qr.customImageBase64) {
                    MediaHelper.decodeBase64ToBitmap(qr.customImageBase64)
                }
                val placementLabel = when (qr.placement.lowercase()) {
                    "home" -> "হোম"
                    "profile" -> "প্রোফাইল"
                    "payment" -> "পেমেন্ট"
                    else -> "সব জায়গায়"
                }
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(12.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)),
                            modifier = Modifier.size(62.dp)
                        ) {
                            when {
                                customBmp != null -> Image(
                                    bitmap = customBmp.asImageBitmap(),
                                    contentDescription = qr.title,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize().padding(4.dp)
                                )
                                else -> Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Link, contentDescription = qr.title, tint = Color.Black)
                                }
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (qr.active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = "$placementLabel • ${if (qr.active) "চালু" else "বন্ধ"}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = qr.title.ifBlank { "দরকারি লিংক" },
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (qr.targetUrl.isNotBlank()) {
                                Text(
                                    text = qr.targetUrl,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (qr.description.isNotBlank()) {
                                Text(
                                    text = qr.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Switch(
                            checked = qr.active,
                            onCheckedChange = { nextActive ->
                                onSaveQrLink(
                                    qr.id,
                                    qr.title,
                                    qr.description,
                                    qr.targetUrl,
                                    qr.customImageBase64,
                                    qr.placement,
                                    nextActive,
                                    qr.sortOrder
                                ) {}
                            }
                        )
                        IconButton(onClick = {
                            editingQrLink = qr
                            showQrEditor = true
                        }) {
                            Icon(Icons.Rounded.Edit, contentDescription = "লিংক এডিট", tint = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { qrPendingDelete = qr }) {
                            Icon(Icons.Rounded.Delete, contentDescription = "লিংক ডিলিট", tint = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }

        // 3. Admin Credentials & Access Management
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.AdminPanelSettings,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "এডমিন আইডি ও অ্যাক্সেস নিয়ন্ত্রণ",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "নির্ধারিত প্রধান এডমিন অ্যাকাউন্ট সক্রিয় আছে",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "নিচে চাইলে অন্য নিবন্ধিত ব্যবহারকারীকেও সহযোগী এডমিন অ্যাক্সেস দিতে পারেন:",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    val eligibleUsers = users.filter { u ->
                        u.email.trim().lowercase() !in BazarRepository.BOOTSTRAP_ADMIN_EMAILS &&
                            adminRecords.none { it.uid == u.userId }
                    }.take(6)

                    if (eligibleUsers.isNotEmpty()) {
                        Text(
                            text = "নিবন্ধিত ব্যবহারকারী থেকে সহযোগী এডমিন বানান:",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            eligibleUsers.forEach { user ->
                                OutlinedButton(
                                    onClick = { onGrantAdminAccess(user.userId, user.email) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("${user.name.ifBlank { user.email }} (+এডমিন)")
                                }
                            }
                        }
                    }

                    adminRecords.forEach { record ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f))
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.email.ifBlank { record.uid },
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "UID: ${record.uid}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onRevokeAdminAccess(record.uid) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "অপসারণ", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }

        // 4. Customer Reviews Moderation (Product Reviews & App Reviews)
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.RateReview,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "গ্রাহকের রিভিউ নিয়ন্ত্রণ (পণ্য ${productReviews.size} • অ্যাপ ${appReviews.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    val cleanRevQuery = reviewSearchQuery.trim().lowercase()
                    val matchingAppReviews = remember(appReviews, cleanRevQuery, reviewTypeFilter) {
                        if (reviewTypeFilter == "product") emptyList()
                        else appReviews.filter {
                            cleanRevQuery.isEmpty() ||
                                it.reviewerName.lowercase().contains(cleanRevQuery) ||
                                it.comment.lowercase().contains(cleanRevQuery)
                        }
                    }
                    val matchingProductReviews = remember(productReviews, cleanRevQuery, reviewTypeFilter) {
                        if (reviewTypeFilter == "app") emptyList()
                        else productReviews.filter {
                            cleanRevQuery.isEmpty() ||
                                it.reviewerName.lowercase().contains(cleanRevQuery) ||
                                it.productName.lowercase().contains(cleanRevQuery) ||
                                it.comment.lowercase().contains(cleanRevQuery)
                        }
                    }

                    OutlinedTextField(
                        value = reviewSearchQuery,
                        onValueChange = { reviewSearchQuery = it },
                        placeholder = { Text("রিভিউয়ার, পণ্য বা মন্তব্য খুঁজুন...") },
                        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                        trailingIcon = {
                            if (reviewSearchQuery.isNotEmpty()) {
                                IconButton(onClick = { reviewSearchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = "মুছুন")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_reviews_search")
                    )

                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("all" to "সব", "app" to "অ্যাপ রিভিউ", "product" to "পণ্য রিভিউ").forEach { (k, lbl) ->
                            FilterChip(
                                selected = reviewTypeFilter == k,
                                onClick = { reviewTypeFilter = k },
                                label = { Text(lbl) }
                            )
                        }
                    }

                    if (matchingProductReviews.isEmpty() && matchingAppReviews.isEmpty()) {
                        Text(
                            text = if (productReviews.isEmpty() && appReviews.isEmpty()) "এখনো কোনো গ্রাহক রিভিউ দেয়নি।" else "খোঁজা অনুযায়ী কোনো রিভিউ পাওয়া যায়নি।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (matchingAppReviews.isNotEmpty()) {
                        Text(
                            text = "অ্যাপ রিভিউ (${matchingAppReviews.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        matchingAppReviews.forEach { rev ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = rev.reviewerName.ifBlank { "ক্রেতা" },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = " ${rev.rating}/5",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (rev.comment.isNotBlank()) {
                                            Text(
                                                text = rev.comment,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(onClick = { reviewPendingDelete = "app" to rev.id }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "অ্যাপ রিভিউ ডিলিট", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                    if (matchingProductReviews.isNotEmpty()) {
                        Text(
                            text = "পণ্যের রিভিউ (${matchingProductReviews.size}):",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        matchingProductReviews.forEach { rev ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = "${rev.productName.ifBlank { rev.productId }} • ${rev.reviewerName.ifBlank { "ক্রেতা" }}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Icon(Icons.Rounded.Star, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(14.dp))
                                            Text(
                                                text = " ${rev.rating}/5",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        if (rev.comment.isNotBlank()) {
                                            Text(
                                                text = rev.comment,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    IconButton(onClick = { reviewPendingDelete = "product" to rev.id }) {
                                        Icon(Icons.Rounded.Delete, contentDescription = "পণ্য রিভিউ ডিলিট", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item {
            ApkShaFingerprintCard(onCopiedMessage = onShowMessage)
        }

        item { Spacer(modifier = Modifier.height(24.dp)) }
    }

    val secToEdit = editingSduiSection
    if (secToEdit != null) {
        SduiSectionEditorDialog(
            section = secToEdit,
            categories = products.map { it.categoryId to it.categoryName }.distinctBy { it.first },
            products = products,
            onDismiss = { editingSduiSection = null },
            onSave = { updated ->
                val current = SduiEngine.parseOrDefault(draft.sduiLayoutJson)
                draft = draft.copy(
                    sduiLayoutJson = SduiEngine.toJson(
                        current.map { if (it.id == updated.id) updated else it }
                    )
                )
                editingSduiSection = null
                onShowMessage("সেকশনের লেখা আপডেট হয়েছে (লাইভ করতে 'সেভ ও লাইভ পাবলিশ' চাপুন)")
            }
        )
    }

    if (showAddPromoDialog) {
        SduiPromoCardDialog(
            categories = products.map { it.categoryId to it.categoryName }.distinctBy { it.first },
            products = products,
            onDismiss = { showAddPromoDialog = false },
            onAdd = { newCard ->
                val current = SduiEngine.parseOrDefault(draft.sduiLayoutJson)
                draft = draft.copy(sduiLayoutJson = SduiEngine.toJson(current + newCard))
                showAddPromoDialog = false
                onShowMessage("নতুন প্রোমো কার্ড যুক্ত হয়েছে (লাইভ করতে সেভ করুন)")
            }
        )
    }

    if (showQrEditor) {
        QrLinkEditorDialog(
            existingItem = editingQrLink,
            defaultOrder = qrLinks.size.toLong(),
            isBusy = isBusy,
            onDismiss = { showQrEditor = false },
            onSave = { title, desc, url, b64, placement, active, order ->
                onSaveQrLink(
                    editingQrLink?.id,
                    title,
                    desc,
                    url,
                    b64,
                    placement,
                    active,
                    order
                ) {
                    showQrEditor = false
                }
            },
            onShowMessage = onShowMessage
        )
    }

    val delQr = qrPendingDelete
    if (delQr != null) {
        AlertDialog(
            onDismissRequest = { qrPendingDelete = null },
            title = { Text("লিংক ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("\"${delQr.title.ifBlank { "এই লিংক" }}\" স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteQrLink(delQr.id)
                        qrPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { qrPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }

    // ব্যানার ডিলিটে সবসময় কনফার্মেশন (#৩৭)।
    val bannerToDelete = bannerPendingDelete
    if (bannerToDelete != null) {
        AlertDialog(
            onDismissRequest = { bannerPendingDelete = null },
            title = { Text("ব্যানার ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("\"${bannerToDelete.title.ifBlank { "এই ব্যানার" }}\" স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBanner(bannerToDelete.id)
                        bannerPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { bannerPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }

    // নোটিশ ডিলিটে সবসময় কনফার্মেশন (#৩৭)।
    val noticeToDelete = noticePendingDelete
    if (noticeToDelete != null) {
        AlertDialog(
            onDismissRequest = { noticePendingDelete = null },
            title = { Text("নোটিশ ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("\"${noticeToDelete.title.ifBlank { "এই নোটিশ" }}\" স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteStoreNotice(noticeToDelete.id)
                        noticePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { noticePendingDelete = null }) { Text("বাতিল") }
            }
        )
    }

    // রিভিউ ডিলিটে সবসময় কনফার্মেশন (#৩৭)।
    val revPendingDel = reviewPendingDelete
    if (revPendingDel != null) {
        AlertDialog(
            onDismissRequest = { reviewPendingDelete = null },
            title = { Text("রিভিউ ডিলিট করবেন?", fontWeight = FontWeight.Bold) },
            text = { Text("এই রিভিউটি স্থায়ীভাবে মুছে ফেলা হবে।") },
            confirmButton = {
                Button(
                    onClick = {
                        if (revPendingDel.first == "app") onDeleteAppReview(revPendingDel.second)
                        else onDeleteProductReview(revPendingDel.second)
                        reviewPendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("ডিলিট")
                }
            },
            dismissButton = {
                TextButton(onClick = { reviewPendingDelete = null }) { Text("বাতিল") }
            }
        )
    }

    // নোটিশ অ্যাড / এডিট (#৩৭) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ (#৩১)।
    if (showNoticeEditor) {
        val targetNotice = editingNotice
        var noticeTitle by remember(targetNotice?.id) { mutableStateOf(targetNotice?.title ?: "") }
        var noticeMessage by remember(targetNotice?.id) { mutableStateOf(targetNotice?.message ?: "") }

        FullScreenEditPage(
            title = if (targetNotice == null) "নতুন নোটিশ যোগ করুন" else "নোটিশ এডিট করুন",
            onBack = {
                showNoticeEditor = false
                editingNotice = null
            },
            saveLabel = if (targetNotice == null) "যোগ করুন" else "আপডেট করুন",
            saveEnabled = !isBusy && (noticeTitle.trim().isNotEmpty() || noticeMessage.trim().isNotEmpty()),
            isBusy = isBusy,
            onSave = {
                if (targetNotice == null) {
                    onSaveStoreNotice(noticeTitle.trim(), noticeMessage.trim()) {
                        showNoticeEditor = false
                    }
                } else {
                    onUpdateStoreNotice(targetNotice.id, noticeTitle.trim(), noticeMessage.trim()) {
                        showNoticeEditor = false
                        editingNotice = null
                    }
                }
            }
        ) {
            OutlinedTextField(
                value = noticeTitle,
                onValueChange = { noticeTitle = it },
                label = { Text("নোটিশের শিরোনাম") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = noticeMessage,
                onValueChange = { noticeMessage = it },
                label = { Text("নোটিশের বার্তা") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Text(
                text = "এই নোটিশ গ্রাহকের হোম স্ক্রিনে দেখাবে।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showBannerEditor) {
        BannerEditorSheet(
            existingBanner = editingBanner,
            products = products,
            defaultOrder = banners.size.toLong(),
            isBusy = isBusy,
            onDismiss = { showBannerEditor = false },
            onSave = { title, sub, badge, imgKey, b64, prodId, accent, active, order ->
                onSaveBanner(
                    editingBanner?.id,
                    title,
                    sub,
                    badge,
                    imgKey,
                    b64,
                    prodId,
                    accent,
                    active,
                    order
                ) {
                    showBannerEditor = false
                }
            },
            onShowMessage = onShowMessage
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SduiSectionEditorDialog(
    section: SduiSection,
    categories: List<Pair<String, String>>,
    products: List<Product>,
    onDismiss: () -> Unit,
    onSave: (SduiSection) -> Unit
) {
    var title by remember(section.id) { mutableStateOf(section.title) }
    var headline by remember(section.id) { mutableStateOf(section.headline) }
    var subtitle by remember(section.id) { mutableStateOf(section.subtitle) }
    var description by remember(section.id) { mutableStateOf(section.description) }
    var badgeText by remember(section.id) { mutableStateOf(section.badgeText) }
    var ctaText by remember(section.id) { mutableStateOf(section.ctaText) }
    var accentHex by remember(section.id) { mutableStateOf(section.accentHex) }
    var actionType by remember(section.id) { mutableStateOf(section.actionType) }
    var actionTarget by remember(section.id) { mutableStateOf(section.actionTarget) }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = "সেকশনের লেখা এডিট (${section.type.labelBn})",
        onBack = onDismiss,
        saveLabel = "সেভ",
        onSave = {
            onSave(
                section.copy(
                    title = title.trim(),
                    headline = headline.trim(),
                    subtitle = subtitle.trim(),
                    description = description.trim(),
                    badgeText = badgeText.trim(),
                    ctaText = ctaText.trim(),
                    accentHex = accentHex.trim(),
                    actionType = actionType,
                    actionTarget = actionTarget.trim()
                )
            )
        }
    ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("সেকশনের নাম / টাইটেল") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = headline,
                    onValueChange = { headline = it },
                    label = { Text("হেডলাইন") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("সাবটাইটেল") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("বিবরণ / ডেসক্রিপশন") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                if (section.type == SduiSectionType.PROMO_CARD) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = badgeText,
                            onValueChange = { badgeText = it },
                            label = { Text("ব্যাজ") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = ctaText,
                            onValueChange = { ctaText = it },
                            label = { Text("বাটন") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HexColorField(
                        value = accentHex,
                        label = "অ্যাকসেন্ট রঙ",
                        onValueChange = { accentHex = it },
                        modifier = Modifier.fillMaxWidth()
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SduiActionType.entries.forEach { act ->
                            FilterChip(
                                selected = actionType == act,
                                onClick = {
                                    actionType = act
                                    actionTarget = ""
                                },
                                label = { Text(act.labelBn) }
                            )
                        }
                    }
                    if (actionType == SduiActionType.FILTER_CATEGORY && categories.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            categories.forEach { (catId, catName) ->
                                FilterChip(
                                    selected = actionTarget == catId,
                                    onClick = { actionTarget = catId },
                                    label = { Text(catName) }
                                )
                            }
                        }
                    }
                    if (actionType == SduiActionType.OPEN_PRODUCT && products.isNotEmpty()) {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            products.take(8).forEach { prod ->
                                FilterChip(
                                    selected = actionTarget == prod.id,
                                    onClick = { actionTarget = prod.id },
                                    label = { Text(prod.name) }
                                )
                            }
                        }
                    }
                }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QrLinkEditorDialog(
    existingItem: QrLinkItem?,
    defaultOrder: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        description: String,
        targetUrl: String,
        customImageBase64: String?,
        placement: String,
        active: Boolean,
        sortOrder: Long
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember(existingItem?.id) { mutableStateOf(existingItem?.title ?: "") }
    var description by remember(existingItem?.id) { mutableStateOf(existingItem?.description ?: "") }
    var targetUrl by remember(existingItem?.id) { mutableStateOf(existingItem?.targetUrl ?: "") }
    var customBase64 by remember(existingItem?.id) { mutableStateOf(existingItem?.customImageBase64) }
    var placement by remember(existingItem?.id) { mutableStateOf(existingItem?.placement ?: "all") }
    var active by remember(existingItem?.id) { mutableStateOf(existingItem?.active ?: true) }
    var orderText by remember(existingItem?.id) { mutableStateOf((existingItem?.sortOrder ?: defaultOrder).toString()) }

    val qrPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressImageToBase64(context, uri)
                if (b64 != null) {
                    customBase64 = b64
                    onShowMessage("লিংকের ছবি আপলোড হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = if (existingItem == null) "নতুন লিংক যোগ করুন" else "লিংক এডিট করুন",
        onBack = onDismiss,
        saveLabel = "সংরক্ষণ করুন",
        saveEnabled = !isBusy,
        isBusy = isBusy,
        onSave = {
            if (title.isBlank() && targetUrl.isBlank() && customBase64.isNullOrBlank()) {
                onShowMessage("শিরোনাম, লিংক অথবা ছবি যুক্ত করুন")
            } else {
                onSave(
                    title.trim(),
                    description.trim(),
                    targetUrl.trim(),
                    customBase64,
                    placement,
                    active,
                    orderText.toLongOrNull() ?: defaultOrder
                )
            }
        }
    ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("লিংকের নাম / শিরোনাম *") },
                    placeholder = { Text("যেমন: বিকাশ মার্চেন্ট পে / ফেসবুক পেজ") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("বিবরণ (ঐচ্ছিক)") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = targetUrl,
                    onValueChange = { targetUrl = it },
                    label = { Text("টার্গেট লিংক / URL") },
                    placeholder = { Text("https://...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val customBmp = remember(customBase64) { MediaHelper.decodeBase64ToBitmap(customBase64) }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
                        modifier = Modifier.size(64.dp)
                    ) {
                        when {
                            customBmp != null -> Image(
                                bitmap = customBmp.asImageBitmap(),
                                contentDescription = "লিংকের ছবি",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.fillMaxSize().padding(4.dp)
                            )
                            else -> Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.Link, contentDescription = null, tint = Color.Black)
                            }
                        }
                    }
                    Column(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        OutlinedButton(
                            onClick = { qrPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("লিংকের ছবি আপলোড")
                        }
                        if (customBase64 != null) {
                            TextButton(onClick = { customBase64 = null }) {
                                Text("ছবি সরিয়ে ফেলুন")
                            }
                        }
                    }
                }

                Text("কোথায় দেখানো হবে?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    listOf(
                        "all" to "সব জায়গায়",
                        "home" to "হোম পেজ",
                        "profile" to "প্রোফাইল",
                        "payment" to "পেমেন্ট/কার্ট"
                    ).forEach { (key, lbl) ->
                        FilterChip(
                            selected = placement == key,
                            onClick = { placement = key },
                            label = { Text(lbl) }
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = orderText,
                        onValueChange = { orderText = it.filter { c -> c.isDigit() } },
                        label = { Text("ক্রম নং") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.width(96.dp)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("চালু রাখুন", style = MaterialTheme.typography.bodyMedium)
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                }
    }
}

@Composable
fun BannerThumbPreview(
    imageKey: String,
    customImageBase64: String?,
    modifier: Modifier = Modifier
) {
    val customBitmap = remember(customImageBase64) {
        MediaHelper.decodeBase64ToBitmap(customImageBase64)
    }
    if (customBitmap != null) {
        Image(
            bitmap = customBitmap.asImageBitmap(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        val resId = if (imageKey == "hero_veggies") R.drawable.img_hero_fresh_veggies else drawableResForKey(imageKey)
        Image(
            painter = painterResource(id = resId),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun BannerEditorSheet(
    existingBanner: OfferBanner?,
    products: List<Product>,
    defaultOrder: Long,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        subtitle: String,
        badgeText: String,
        imageKey: String,
        customBase64: String?,
        linkedProductId: String?,
        accentColorKey: String,
        active: Boolean,
        sortOrder: Long
    ) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var title by remember { mutableStateOf(existingBanner?.title ?: "") }
    var subtitle by remember { mutableStateOf(existingBanner?.subtitle ?: "") }
    var badgeText by remember { mutableStateOf(existingBanner?.badgeText ?: "আজকের অফার") }
    var imageKey by remember { mutableStateOf(existingBanner?.imageKey ?: "hero_veggies") }
    var customBase64 by remember { mutableStateOf(existingBanner?.customImageBase64) }
    var linkedProductId by remember { mutableStateOf(existingBanner?.linkedProductId) }
    var accentKey by remember { mutableStateOf(existingBanner?.accentColorKey ?: "emerald") }
    var active by remember { mutableStateOf(existingBanner?.active ?: true) }
    var orderText by remember { mutableStateOf((existingBanner?.sortOrder ?: defaultOrder).toString()) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val b64 = MediaHelper.compressImageToBase64(context, uri)
                if (b64 != null) {
                    customBase64 = b64
                    onShowMessage("ব্যানারের ছবি যুক্ত হয়েছে")
                } else {
                    onShowMessage("ছবি বেশি বড়, অন্য ছবি দিন")
                }
            }
        }
    }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = if (existingBanner == null) "নতুন অফার স্লাইড যোগ করুন" else "অফার স্লাইড এডিট করুন",
        onBack = onDismiss,
        saveLabel = "ব্যানার সংরক্ষণ করুন",
        saveEnabled = !isBusy,
        isBusy = isBusy,
        onSave = {
            if (title.isBlank() || subtitle.isBlank()) {
                onShowMessage("অফারের শিরোনাম ও বিবরণ লিখুন")
            } else {
                onSave(
                    title,
                    subtitle,
                    badgeText,
                    imageKey,
                    customBase64,
                    linkedProductId,
                    accentKey,
                    active,
                    orderText.toLongOrNull() ?: defaultOrder
                )
            }
        }
    ) {
            // পণ্য থেকে ব্যানার বানান (#৩৫) — আপলোড করা পণ্য বেছে নিলে তার
            // নাম ও ছবি ব্যানারে বসে যাবে; অথবা নিচে নতুন করে বানান।
            var productSearch by remember { mutableStateOf("") }
            Text("আপলোড করা পণ্য থেকে বেছে নিন", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = "পণ্য বেছে নিলে তার নাম ও ছবি ব্যানারে বসে যাবে — অথবা নিচের ঘরগুলো নিজে পূরণ করে নতুন ব্যানার বানান।",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = productSearch,
                onValueChange = { productSearch = it },
                label = { Text("পণ্যের নাম লিখে খুঁজুন") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            val bannerProductMatches = remember(productSearch, products) {
                val q = productSearch.trim().lowercase()
                if (q.isBlank()) products.take(8) else products.filter {
                    it.name.lowercase().contains(q) || it.nameEn.lowercase().contains(q)
                }.take(10)
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                bannerProductMatches.forEach { prod ->
                    FilterChip(
                        selected = linkedProductId == prod.id,
                        onClick = {
                            linkedProductId = prod.id
                            title = prod.name
                            if (prod.headline.isNotBlank()) subtitle = prod.headline
                            imageKey = prod.imageKey
                            customBase64 = prod.customImageBase64
                            onShowMessage("“${prod.name}” থেকে ব্যানার বানানো হচ্ছে")
                        },
                        label = { Text(prod.name) }
                    )
                }
            }
            if (bannerProductMatches.isEmpty()) {
                Text(
                    text = "কোনো পণ্য মিলল না — নিচে নতুন করে বানান।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("অফারের শিরোনাম *") },
                placeholder = { Text("যেমন: টাটকা টমেটোতে বিশেষ ছাড়") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = subtitle,
                onValueChange = { subtitle = it },
                label = { Text("অফারের বিবরণ *") },
                placeholder = { Text("যেমন: আজকে অর্ডার করলে ফ্রি ডেলিভারি") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = badgeText,
                    onValueChange = { badgeText = it },
                    label = { Text("ব্যাজ টেক্সট") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = orderText,
                    onValueChange = { orderText = it },
                    label = { Text("স্লাইড নং") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.width(105.dp)
                )
            }

            Text("ব্যানার রঙ", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("emerald" to "সবুজ", "mango" to "কমলা", "crimson" to "লাল", "teal" to "টিল").forEach { (k, lbl) ->
                    FilterChip(selected = accentKey == k, onClick = { accentKey = k }, label = { Text(lbl) })
                }
            }

            Text("ব্যানার ছবি", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("hero_veggies" to "হিরো", "veg_roots" to "আলু/মূল", "veg_leafy" to "শাক", "veg_gourds" to "লাউ").forEach { (k, l) ->
                    FilterChip(
                        selected = imageKey == k && customBase64 == null,
                        onClick = { imageKey = k; customBase64 = null },
                        label = { Text(l) }
                    )
                }
                OutlinedButton(
                    onClick = { photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
                ) {
                    Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("গ্যালারি")
                }
            }

            Text("স্লাইডে ক্লিক করলে যে পণ্য খুলবে (ঐচ্ছিক)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                FilterChip(
                    selected = linkedProductId == null,
                    onClick = { linkedProductId = null },
                    label = { Text("কোনোটি না") }
                )
                products.take(8).forEach { prod ->
                    FilterChip(
                        selected = linkedProductId == prod.id,
                        onClick = { linkedProductId = prod.id },
                        label = { Text(prod.name) }
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("হোম পেজে প্রদর্শন করুন", style = MaterialTheme.typography.titleMedium)
                Switch(checked = active, onCheckedChange = { active = it })
            }
    }
}

@Composable
private fun HexColorField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewColor = parseHexColorOrNull(value) ?: MaterialTheme.colorScheme.surfaceVariant
    OutlinedTextField(
        value = value,
        onValueChange = { next ->
            val trimmed = next.take(9)
            onValueChange(trimmed)
        },
        label = { Text(label, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        leadingIcon = {
            Surface(
                shape = CircleShape,
                color = previewColor,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                modifier = Modifier.size(20.dp)
            ) {}
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    )
}

@Composable
private fun AdminToggleRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SduiPromoCardDialog(
    categories: List<Pair<String, String>>,
    products: List<Product>,
    onDismiss: () -> Unit,
    onAdd: (SduiSection) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var subtitle by remember { mutableStateOf("") }
    var badgeText by remember { mutableStateOf("বিশেষ অফার") }
    var ctaText by remember { mutableStateOf("দেখুন") }
    var accentHex by remember { mutableStateOf("#15803D") }
    var actionType by remember { mutableStateOf(SduiActionType.NONE) }
    var actionTarget by remember { mutableStateOf("") }

    // এডিট প্যানেল পপ-আপ নয় (#৩১) — আলাদা পেজ, স্মার্ট ব্যাক বাটনসহ।
    FullScreenEditPage(
        title = "নতুন SDUI প্রোমো কার্ড",
        onBack = onDismiss,
        saveLabel = "যোগ করুন",
        saveEnabled = title.isNotBlank() || subtitle.isNotBlank(),
        onSave = {
            if (title.isNotBlank() || subtitle.isNotBlank()) {
                onAdd(
                    SduiSection(
                        id = "promo_${System.currentTimeMillis()}",
                        type = SduiSectionType.PROMO_CARD,
                        visible = true,
                        title = title.trim(),
                        subtitle = subtitle.trim(),
                        badgeText = badgeText.trim(),
                        ctaText = ctaText.trim(),
                        accentHex = accentHex.trim(),
                        actionType = actionType,
                        actionTarget = actionTarget.trim()
                    )
                )
            }
        }
    ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("শিরোনাম *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = subtitle,
                    onValueChange = { subtitle = it },
                    label = { Text("বিবরণ") },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = badgeText,
                        onValueChange = { badgeText = it },
                        label = { Text("ব্যাজ") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = ctaText,
                        onValueChange = { ctaText = it },
                        label = { Text("বাটন লেখা") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    )
                }
                HexColorField(
                    value = accentHex,
                    label = "কার্ডের রঙ (Hex)",
                    onValueChange = { accentHex = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Text("কার্ডে ক্লিক করলে কী হবে?", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SduiActionType.entries.forEach { act ->
                        FilterChip(
                            selected = actionType == act,
                            onClick = {
                                actionType = act
                                actionTarget = ""
                            },
                            label = { Text(act.labelBn) }
                        )
                    }
                }
                if (actionType == SduiActionType.FILTER_CATEGORY && categories.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        categories.forEach { (catId, catName) ->
                            FilterChip(
                                selected = actionTarget == catId,
                                onClick = { actionTarget = catId },
                                label = { Text(catName) }
                            )
                        }
                    }
                }
                if (actionType == SduiActionType.OPEN_PRODUCT && products.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        products.take(8).forEach { prod ->
                            FilterChip(
                                selected = actionTarget == prod.id,
                                onClick = { actionTarget = prod.id },
                                label = { Text(prod.name) }
                            )
                        }
                    }
                }
    }
}

