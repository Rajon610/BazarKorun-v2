package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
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
import com.example.R
import com.example.data.model.AdminRecord
import com.example.data.model.OfferBanner
import com.example.data.model.Product
import com.example.data.model.StoreSettings
import com.example.data.model.UserProfile
import com.example.data.repository.BazarRepository
import com.example.ui.components.drawableResForKey
import com.example.util.MediaHelper
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminControlsTab(
    banners: List<OfferBanner>,
    storeSettings: StoreSettings,
    products: List<Product>,
    users: List<UserProfile>,
    adminRecords: List<AdminRecord>,
    isBusy: Boolean,
    onSaveStoreSettings: (shopOpen: Boolean, announcementText: String) -> Unit,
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
    onGrantAdminAccess: (uid: String, email: String) -> Unit,
    onRevokeAdminAccess: (uid: String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var shopOpen by remember(storeSettings.shopOpen) { mutableStateOf(storeSettings.shopOpen) }
    var announcement by remember(storeSettings.announcementText) {
        mutableStateOf(storeSettings.announcementText)
    }
    LaunchedEffect(storeSettings) {
        shopOpen = storeSettings.shopOpen
        announcement = storeSettings.announcementText
    }

    var editingBanner by remember { mutableStateOf<OfferBanner?>(null) }
    var showBannerEditor by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize()
    ) {
        // 1. Live Store Open/Closed + Storefront Notice Control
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Storefront,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Storefront Control Center",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "লাইভ নোটিশ ও দোকানের খোলা/বন্ধ অবস্থা এখান থেকে নিয়ন্ত্রণ করুন",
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
                                text = if (shopOpen) "দোকান এখন খোলা আছে" else "দোকান সাময়িকভাবে বন্ধ",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (shopOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "বন্ধ করলে গ্রাহকের হোম ও প্রোফাইলে বন্ধ বার্তা দেখাবে",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = shopOpen,
                            onCheckedChange = { next ->
                                shopOpen = next
                                onSaveStoreSettings(next, announcement)
                            },
                            modifier = Modifier.testTag("admin_shop_open_switch")
                        )
                    }
                    OutlinedTextField(
                        value = announcement,
                        onValueChange = { announcement = it },
                        label = { Text("গ্রাহক নোটিশ বার্তা (হোম মাঝখানে ও 'আমি' প্রোফাইল বাটনে দেখায়)") },
                        leadingIcon = { Icon(Icons.Rounded.Campaign, contentDescription = null) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            Text(
                                text = "গ্রাহক প্রিভিউ (${if (shopOpen) "খোলা" else "বন্ধ"})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = announcement.ifBlank { "কোনো নোটিশ লেখা নেই" },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    Button(
                        onClick = { onSaveStoreSettings(shopOpen, announcement) },
                        enabled = !isBusy,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("নোটিশ ও দোকান স্ট্যাটাস আপডেট করুন")
                    }
                }
            }
        }

        // 2. Home Offer Banner Slideshow Manager
        item {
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
                        text = "সবজির অফার স্লাইড শো যোগ ও নিয়ন্ত্রণ করুন",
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
        }

        items(banners, key = { it.id }) { banner ->
            Card(
                shape = RoundedCornerShape(18.dp),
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
                    IconButton(onClick = { onDeleteBanner(banner.id) }) {
                        Icon(Icons.Rounded.Delete, contentDescription = "ডিলিট", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        // 3. Admin Credentials & Access Management
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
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

        item { Spacer(modifier = Modifier.height(24.dp)) }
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
    BackHandler(onBack = onDismiss)
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text(
                text = if (existingBanner == null) "নতুন অফার স্লাইড যোগ করুন" else "অফার স্লাইড এডিট করুন",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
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

            Text("স্লাইডে ক্লিক করলে যে সবজি খুলবে (ঐচ্ছিক)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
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

            Button(
                onClick = {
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
                },
                enabled = !isBusy,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Text("ব্যানার সংরক্ষণ করুন", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
