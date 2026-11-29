package com.example.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.R
import com.example.data.DefaultCatalog
import com.example.data.auth.onGoogleSignInClicked
import com.example.data.model.AppReview
import com.example.data.model.CartItem
import com.example.data.model.Category
import com.example.data.model.OfferBanner
import com.example.data.model.PendingAppReviewDraft
import com.example.data.model.Product
import com.example.data.model.ProductReview
import com.example.data.model.RatingSummary
import com.example.data.model.StoreSettings
import com.example.data.model.formatTaka
import com.example.ui.components.ProductThumbnail
import com.example.ui.components.VegetableProductCard
import com.example.ui.components.categoryIconFor
import com.example.ui.components.drawableResForKey
import com.example.ui.theme.parseHexColorOrNull
import com.example.util.AppUpdateInfo
import com.example.util.MediaHelper
import com.example.util.SduiActionType
import com.example.util.SduiEngine
import com.example.util.SduiSectionType
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    categories: List<Category>,
    products: List<Product>,
    banners: List<OfferBanner>,
    storeSettings: StoreSettings,
    cartItems: List<CartItem>,
    selectedCategoryId: String?,
    productRatings: Map<String, RatingSummary> = emptyMap(),
    appReviews: List<AppReview> = emptyList(),
    isAuthenticated: Boolean = false,
    defaultReviewerName: String = "",
    updateInfo: AppUpdateInfo? = null,
    onUpdateAppClick: () -> Unit = {},
    onSelectCategory: (String?) -> Unit,
    onProductClick: (Product) -> Unit,
    onAddProduct: (Product) -> Unit,
    onIncrement: (String) -> Unit,
    onDecrement: (String) -> Unit,
    onSubmitAppReview: (reviewerName: String, rating: Int, comment: String, onDone: () -> Unit) -> Unit = { _, _, _, _ -> },
    onPendingGuestAppReviewSubmit: (PendingAppReviewDraft) -> Unit = {},
    onShowMessage: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showNoticeDialog by remember { mutableStateOf(false) }
    var showAppReviewDialog by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current
    val context = LocalContext.current
    val cartQtyMap = remember(cartItems) {
        cartItems.associate { it.product.id to it.quantity }
    }
    val sduiSections = remember(storeSettings.sduiLayoutJson) {
        SduiEngine.parseOrDefault(storeSettings.sduiLayoutJson)
    }

    val trimmedQuery = if (storeSettings.showSearchBar) searchQuery.trim() else ""
    val filteredProducts = remember(products, selectedCategoryId, trimmedQuery) {
        products.filter { prod ->
            val matchesCat = selectedCategoryId == null || prod.categoryId == selectedCategoryId
            val matchesQuery = trimmedQuery.isBlank() ||
                prod.name.contains(trimmedQuery, ignoreCase = true) ||
                prod.categoryName.contains(trimmedQuery, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Pinned top search bar (remotely toggleable & customizable from Admin Controls)
        if (storeSettings.showSearchBar) {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            storeSettings.searchPlaceholder.ifBlank {
                                "সবজির নাম লিখে খুঁজুন (যেমন: আলু, টমেটো, শাক)..."
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "সবজি খুঁজুন",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("home_search_clear")
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "সার্চ মুছুন")
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { keyboardController?.hide() }
                    ),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .testTag("home_search_input")
                )
            }
        }

        BoxWithConstraints(modifier = Modifier.weight(1f).fillMaxWidth()) {
            val columns = when {
                maxWidth >= 840.dp -> 4
                maxWidth >= 600.dp -> 3
                else -> 2
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                sduiSections.filter { it.visible }.forEach { section ->
                    when (section.type) {
                        SduiSectionType.UPDATE_BANNER -> {
                            if (updateInfo?.isUpdateAvailable == true) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    Surface(
                                        onClick = onUpdateAppClick,
                                        shape = RoundedCornerShape(18.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 52.dp)
                                            .testTag("home_in_app_update_banner")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.SystemUpdate,
                                                    contentDescription = "অ্যাপ আপডেট",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = "নতুন অ্যাপ আপডেট (v${updateInfo.latestVersionName})",
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = updateInfo.releaseNotes.ifBlank {
                                                            "ট্যাপ করে সরাসরি নতুন ভার্সন ডাউনলোড ও আপডেট করুন"
                                                        },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primary
                                            ) {
                                                Text(
                                                    text = "আপডেট",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimary,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SduiSectionType.SHOP_STATUS -> {
                            if (!storeSettings.shopOpen) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = MaterialTheme.colorScheme.errorContainer,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Storefront,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = storeSettings.shopClosedMessage.ifBlank {
                                                    "দোকান সাময়িকভাবে বন্ধ আছে — শীঘ্রই ডেলিভারি শুরু হবে"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.onErrorContainer,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SduiSectionType.OFFER_BANNERS -> {
                            if (trimmedQuery.isBlank() && storeSettings.showOfferBanners) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    HeroBannerSlideshow(
                                        banners = banners,
                                        onBannerClick = { banner ->
                                            val linked = banner.linkedProductId?.let { id ->
                                                products.firstOrNull { it.id == id }
                                            }
                                            if (linked != null) {
                                                onProductClick(linked)
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        SduiSectionType.CATEGORIES -> {
                            item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    item {
                                        FilterChip(
                                            selected = selectedCategoryId == null,
                                            onClick = { onSelectCategory(null) },
                                            label = { Text(storeSettings.allCategoriesChipLabel.ifBlank { "সব সবজি" }) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("filter_all_categories")
                                        )
                                    }
                                    items(categories, key = { it.id }) { cat ->
                                        FilterChip(
                                            selected = selectedCategoryId == cat.id,
                                            onClick = {
                                                onSelectCategory(if (selectedCategoryId == cat.id) null else cat.id)
                                            },
                                            leadingIcon = {
                                                Icon(
                                                    imageVector = categoryIconFor(cat.iconKey),
                                                    contentDescription = null,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            },
                                            label = { Text(cat.name) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                                            ),
                                            modifier = Modifier.testTag("filter_cat_${cat.id}")
                                        )
                                    }
                                }
                            }
                        }

                        SduiSectionType.NOTICE_BANNER -> {
                            if (storeSettings.showNoticeBanner && storeSettings.announcementText.isNotBlank() && trimmedQuery.isBlank()) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    Surface(
                                        onClick = { showNoticeDialog = true },
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color(0xFF14181E),
                                        border = BorderStroke(1.dp, Color(0xFFF0B90B).copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("home_middle_notice_button")
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(0xFFF0B90B).copy(alpha = 0.18f),
                                                    modifier = Modifier.size(32.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Campaign,
                                                            contentDescription = "নোটিশ",
                                                            tint = Color(0xFFF0B90B),
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Column {
                                                    Text(
                                                        text = storeSettings.noticeTitle.ifBlank { "দোকানের নোটিশ ও ডেলিভারি তথ্য" },
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = Color(0xFFF0B90B),
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = storeSettings.announcementText,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color.White.copy(alpha = 0.82f),
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = Color(0xFFF0B90B)
                                            ) {
                                                Text(
                                                    text = "দেখুন",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFF0B0E11),
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        SduiSectionType.PRODUCTS_HEADER -> {
                            if (storeSettings.homeProductsTitle.isNotBlank()) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(top = 2.dp)
                                    ) {
                                        Text(
                                            text = storeSettings.homeProductsTitle,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onBackground,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = storeSettings.freeDeliveryBadgeText.ifBlank { "ফ্রি ডেলিভারি" },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        SduiSectionType.PRODUCTS_GRID -> {
                            if (trimmedQuery.isNotBlank()) {
                                item(key = "search_summary_${section.id}", span = { GridItemSpan(columns) }) {
                                    Text(
                                        text = "\"$trimmedQuery\" — ${filteredProducts.size} টি সবজি পাওয়া গেছে",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                }
                            }
                            if (filteredProducts.isEmpty()) {
                                item(key = "empty_${section.id}", span = { GridItemSpan(columns) }) {
                                    Card(
                                        shape = RoundedCornerShape(20.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 24.dp)
                                    ) {
                                        Column(
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(32.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.ShoppingBag,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(48.dp)
                                            )
                                            Text(
                                                text = "কোনো সবজি পাওয়া যায়নি",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Text(
                                                text = "অন্য ক্যাটাগরি নির্বাচন করুন বা সার্চ পরিবর্তন করুন",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            } else {
                                items(filteredProducts, key = { it.id }) { product ->
                                    VegetableProductCard(
                                        product = product,
                                        cartQuantity = cartQtyMap[product.id] ?: 0,
                                        ratingSummary = productRatings[product.id],
                                        showRatingBadge = storeSettings.showProductRatings,
                                        onCardClick = { onProductClick(product) },
                                        onAddClick = { onAddProduct(product) },
                                        onIncrement = { onIncrement(product.id) },
                                        onDecrement = { onDecrement(product.id) }
                                    )
                                }
                            }
                        }

                        SduiSectionType.APP_REVIEWS -> {
                            if (storeSettings.showAppReviewsSection && trimmedQuery.isBlank()) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    HomeAppReviewsSection(
                                        title = storeSettings.appReviewsSectionTitle.ifBlank { "বাজার করুন অ্যাপ রিভিউ" },
                                        appReviews = appReviews,
                                        onWriteReviewClick = { showAppReviewDialog = true }
                                    )
                                }
                            }
                        }

                        SduiSectionType.PROMO_CARD -> {
                            if (trimmedQuery.isBlank()) {
                                item(key = "sdui_${section.id}", span = { GridItemSpan(columns) }) {
                                    val accentColor = parseHexColorOrNull(section.accentHex) ?: MaterialTheme.colorScheme.primary
                                    Surface(
                                        onClick = {
                                            when (section.actionType) {
                                                SduiActionType.FILTER_CATEGORY -> {
                                                    if (section.actionTarget.isNotBlank()) {
                                                        onSelectCategory(section.actionTarget)
                                                    }
                                                }
                                                SduiActionType.OPEN_PRODUCT -> {
                                                    products.firstOrNull { it.id == section.actionTarget }?.let(onProductClick)
                                                }
                                                SduiActionType.OPEN_NOTICE -> showNoticeDialog = true
                                                SduiActionType.OPEN_UPDATE -> onUpdateAppClick()
                                                SduiActionType.NONE -> Unit
                                            }
                                        },
                                        shape = RoundedCornerShape(18.dp),
                                        color = accentColor.copy(alpha = 0.12f),
                                        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.padding(14.dp)
                                        ) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                if (section.badgeText.isNotBlank()) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = accentColor
                                                    ) {
                                                        Text(
                                                            text = section.badgeText,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                if (section.title.isNotBlank()) {
                                                    Text(
                                                        text = section.title,
                                                        style = MaterialTheme.typography.titleMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface
                                                    )
                                                }
                                                if (section.subtitle.isNotBlank()) {
                                                    Text(
                                                        text = section.subtitle,
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            if (section.ctaText.isNotBlank()) {
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Surface(
                                                    shape = RoundedCornerShape(12.dp),
                                                    color = accentColor
                                                ) {
                                                    Text(
                                                        text = section.ctaText,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = Color.White,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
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

                if (storeSettings.showSocialLinks && storeSettings.hasAnySocialLink() && trimmedQuery.isBlank()) {
                    item(key = "home_social_links", span = { GridItemSpan(columns) }) {
                        SocialLinksStripCard(
                            storeSettings = storeSettings,
                            onError = { onShowMessage(it) }
                        )
                    }
                }

                item(span = { GridItemSpan(columns) }) {
                    Spacer(modifier = Modifier.height(16.dp))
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
                Text(
                    text = storeSettings.noticeTitle.ifBlank { "দোকানের নোটিশ ও ঘোষণা" },
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = storeSettings.announcementText.ifBlank { "এই মুহূর্তে কোনো বিশেষ নোটিশ নেই।" },
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = if (storeSettings.shopOpen) {
                            storeSettings.shopOpenLabel.ifBlank { "ডেলিভারি সার্ভিস চালু আছে" }
                        } else {
                            storeSettings.shopClosedMessage.ifBlank { "দোকান সাময়িকভাবে বন্ধ আছে।" }
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = if (storeSettings.shopOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showNoticeDialog = false }) {
                    Text("ঠিক আছে")
                }
            }
        )
    }

    if (showAppReviewDialog) {
        AppReviewComposerDialog(
            isAuthenticated = isAuthenticated,
            defaultReviewerName = defaultReviewerName,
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
}

@Composable
fun HeroBannerSlideshow(
    banners: List<OfferBanner>,
    onBannerClick: (OfferBanner) -> Unit = {}
) {
    val activeBanners = remember(banners) {
        banners.filter { it.active }.ifEmpty { DefaultCatalog.offerBanners }
    }
    val pagerState = rememberPagerState(pageCount = { activeBanners.size })

    LaunchedEffect(activeBanners.size) {
        if (activeBanners.size > 1) {
            while (true) {
                delay(4000L)
                val nextPage = (pagerState.currentPage + 1) % activeBanners.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "banner_shimmer")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "badge_float"
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        HorizontalPager(
            state = pagerState,
            pageSpacing = 12.dp,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("hero_banner_slideshow")
        ) { page ->
            val banner = activeBanners[page]
            val isCurrentPage = pagerState.currentPage == page
            var textRevealed by remember(page, pagerState.currentPage) { mutableStateOf(false) }
            LaunchedEffect(isCurrentPage) {
                if (isCurrentPage) {
                    textRevealed = false
                    delay(80)
                    textRevealed = true
                }
            }
            val gradientColors = when (banner.accentColorKey) {
                "mango" -> listOf(Color(0xF0581C0C), Color(0xCC9A3412), Color(0x337C2D12))
                "crimson" -> listOf(Color(0xF0611018), Color(0xCC991B1B), Color(0x337F1D1D))
                "teal" -> listOf(Color(0xF00B3B38), Color(0xCC0F766E), Color(0x33134E4A))
                else -> listOf(Color(0xF0042614), Color(0xCC0B5D2B), Color(0x33052E16))
            }
            val customBitmap = remember(banner.customImageBase64) {
                MediaHelper.decodeBase64ToBitmap(banner.customImageBase64)
            }

            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .clickable { onBannerClick(banner) }
                    .testTag("hero_banner_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp)
                ) {
                    if (customBitmap != null) {
                        Image(
                            bitmap = customBitmap.asImageBitmap(),
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        val resId = if (banner.imageKey == "hero_veggies") {
                            R.drawable.img_hero_fresh_veggies
                        } else {
                            drawableResForKey(banner.imageKey)
                        }
                        Image(
                            painter = painterResource(id = resId),
                            contentDescription = banner.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.horizontalGradient(colors = gradientColors))
                    )
                    Column(
                        verticalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFF0B90B),
                            shadowElevation = 2.dp,
                            modifier = Modifier.offset(y = floatOffset.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.LocalShipping,
                                    contentDescription = null,
                                    tint = Color(0xFF0B0E11),
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = banner.badgeText.ifBlank { "স্পেশাল অফার" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF0B0E11),
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.4.sp
                                )
                            }
                        }

                        AnimatedVisibility(
                            visible = textRevealed || !isCurrentPage,
                            enter = fadeIn(animationSpec = tween(420)) +
                                slideInVertically(animationSpec = tween(420), initialOffsetY = { it / 3 })
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text(
                                    text = banner.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = 21.sp,
                                        lineHeight = 26.sp,
                                        shadow = Shadow(
                                            color = Color.Black.copy(alpha = 0.55f),
                                            offset = Offset(0f, 2f),
                                            blurRadius = 6f
                                        )
                                    ),
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = banner.subtitle,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            shadow = Shadow(
                                                color = Color.Black.copy(alpha = 0.45f),
                                                offset = Offset(0f, 1f),
                                                blurRadius = 4f
                                            )
                                        ),
                                        color = Color(0xFFF8FAFC).copy(alpha = 0.94f),
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (!banner.linkedProductId.isNullOrBlank()) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.White.copy(alpha = 0.22f),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                            modifier = Modifier.size(30.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(16.dp)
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
        }

        if (activeBanners.size > 1) {
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(activeBanners.size) { index ->
                    val selected = pagerState.currentPage == index
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 3.dp)
                            .height(6.dp)
                            .width(if (selected) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(
                                if (selected) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.primary.copy(alpha = 0.28f)
                            )
                    )
                }
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    categories: List<Category>,
    products: List<Product>,
    onCategorySelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "সবজির ক্যাটাগরি",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "আপনার পছন্দের ক্যাটাগরিতে ট্যাপ করে টাটকা সবজি দেখুন",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(categories, key = { it.id }) { category ->
            val count = products.count { it.categoryId == category.id }
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { onCategorySelected(category.id) }
                    .testTag("category_row_${category.id}")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Icon(
                            imageVector = categoryIconFor(category.iconKey),
                            contentDescription = category.name,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "$count টি টাটকা সবজি পাওয়া যাচ্ছে",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = "$count",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailSheet(
    product: Product,
    initialCartQty: Int,
    productReviews: List<ProductReview> = emptyList(),
    ratingSummary: RatingSummary? = null,
    showRatings: Boolean = true,
    onDismiss: () -> Unit,
    onAddOrUpdateCart: (Int) -> Unit
) {
    BackHandler(onBack = onDismiss)
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val minQty = product.minQuantity.toInt().coerceAtLeast(1)
    val step = product.stepQuantity.toInt().coerceAtLeast(1)
    var selectedQty by remember(product.id, initialCartQty) {
        mutableIntStateOf(if (initialCartQty >= minQty) initialCartQty else minQty)
    }
    val galleryImages = remember(product.id, product.customImageBase64, product.galleryImagesBase64) {
        product.allImagesBase64()
    }
    val pagerState = rememberPagerState(pageCount = { galleryImages.size.coerceAtLeast(1) })

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
            ) {
                if (galleryImages.isEmpty()) {
                    ProductThumbnail(
                        imageKey = product.imageKey,
                        customImageBase64 = null,
                        contentDescription = product.name,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        modifier = Modifier.fillMaxSize()
                    ) { page ->
                        ProductThumbnail(
                            imageKey = product.imageKey,
                            customImageBase64 = galleryImages.getOrNull(page),
                            contentDescription = "${product.name} ছবি ${page + 1}",
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = product.categoryName,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    if (product.subCategory.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.secondary
                        ) {
                            Text(
                                text = product.subCategory,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                if (galleryImages.size > 1) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xB3000000),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1}/${galleryImages.size}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 10.dp)
                    ) {
                        repeat(galleryImages.size) { index ->
                            val selected = pagerState.currentPage == index
                            Box(
                                modifier = Modifier
                                    .height(6.dp)
                                    .width(if (selected) 18.dp else 6.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (selected) Color.White else Color.White.copy(alpha = 0.45f)
                                    )
                            )
                        }
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = product.minQuantityBadge(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (showRatings && ratingSummary != null && ratingSummary.count > 0) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = Color(0xFFF59E0B),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "${ratingSummary.average} (${ratingSummary.count} রিভিউ)",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = product.priceHeadline(),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    )
                }
            }

            val baseQtyPrice = product.calculateBasePriceForQuantity(selectedQty)
            val finalQtyPrice = product.calculatePriceForQuantity(selectedQty)
            val offerApplied = product.isOfferAppliedFor(selectedQty)
            val offerHint = product.offerBadgeText()

            if (offerHint != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (offerApplied) "অফার প্রযোজ্য হয়েছে: $offerHint" else "অফার: $offerHint",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Quantity & Dynamic Price Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "পরিমাণ নির্বাচন করুন",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${product.formatQuantity(selectedQty)} = ${formatTaka(finalQtyPrice)}",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            if (offerApplied && baseQtyPrice > finalQtyPrice) {
                                Text(
                                    text = formatTaka(baseQtyPrice),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textDecoration = TextDecoration.LineThrough
                                    ),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primaryContainer,
                                RoundedCornerShape(14.dp)
                            )
                    ) {
                        IconButton(
                            onClick = {
                                val next = selectedQty - step
                                if (next >= minQty) selectedQty = next
                            },
                            enabled = selectedQty - step >= minQty,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Remove, contentDescription = "পরিমাণ কমান")
                        }
                        Text(
                            text = product.formatQuantity(selectedQty),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )
                        IconButton(
                            onClick = { selectedQty += step },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "পরিমাণ বাড়ান")
                        }
                    }
                }
            }

            if (product.description.isNotBlank()) {
                DetailInfoSection(
                    icon = Icons.Rounded.Verified,
                    title = "গুণাগুণ",
                    body = product.description,
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            if (product.benefits.isNotBlank()) {
                DetailInfoSection(
                    icon = Icons.Rounded.Favorite,
                    title = "স্বাস্থ্য উপকারিতা",
                    body = product.benefits,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
            if (product.nutrition.isNotBlank()) {
                DetailInfoSection(
                    icon = Icons.Rounded.Science,
                    title = "পুষ্টি উপাদান",
                    body = product.nutrition,
                    tint = Color(0xFF0284C7)
                )
            }

            if (showRatings) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "কাস্টমার রিভিউ (${productReviews.size})",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (ratingSummary != null && ratingSummary.count > 0) {
                                Text(
                                    text = "★ ${ratingSummary.average}/5",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color(0xFFD97706),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        if (productReviews.isEmpty()) {
                            Text(
                                text = "এখনো কোনো রিভিউ নেই। ডেলিভারি সম্পন্ন হলে আপনার অর্ডার তালিকা থেকে রিভিউ দিতে পারবেন।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            productReviews.take(10).forEach { review ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(3.dp),
                                        modifier = Modifier.padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = review.reviewerName.ifBlank { "সম্মানিত ক্রেতা" },
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold
                                            )
                                            StarRatingRow(rating = review.rating, starSize = 14)
                                        }
                                        if (review.comment.isNotBlank()) {
                                            Text(
                                                text = review.comment,
                                                style = MaterialTheme.typography.bodySmall,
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

            Button(
                onClick = {
                    onAddOrUpdateCart(selectedQty)
                    onDismiss()
                },
                enabled = product.inStock,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("detail_add_to_cart_button")
            ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (product.inStock) {
                        "কার্টে যোগ করুন • ${formatTaka(product.calculatePriceForQuantity(selectedQty))}"
                    } else {
                        "এই মুহূর্তে স্টকে নেই"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun HomeAppReviewsSection(
    title: String,
    appReviews: List<AppReview>,
    onWriteReviewClick: () -> Unit
) {
    val avgRating = remember(appReviews) {
        if (appReviews.isEmpty()) 0.0
        else ((appReviews.map { it.rating }.average() * 10.0).toInt() / 10.0)
    }
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_app_reviews_section")
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (appReviews.isEmpty()) {
                            "প্রথম রিভিউটি আপনিই দিন!"
                        } else {
                            "★ $avgRating (${appReviews.size} জন কাস্টমার রিভিউ)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                OutlinedButton(
                    onClick = onWriteReviewClick,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("home_write_app_review_button")
                ) {
                    Icon(Icons.Rounded.RateReview, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("রিভিউ দিন")
                }
            }
            if (appReviews.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(appReviews.take(12), key = { it.id }) { rev ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
                            modifier = Modifier.width(220.dp)
                        ) {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(12.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = rev.reviewerName.ifBlank { "সম্মানিত ক্রেতা" },
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    StarRatingRow(rating = rev.rating, starSize = 13)
                                }
                                if (rev.comment.isNotBlank()) {
                                    Text(
                                        text = rev.comment,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 3,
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
}

@Composable
fun StarRatingRow(rating: Int, starSize: Int = 16) {
    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
        for (i in 1..5) {
            Icon(
                imageVector = if (i <= rating) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                contentDescription = null,
                tint = if (i <= rating) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(starSize.dp)
            )
        }
    }
}

@Composable
fun AppReviewComposerDialog(
    isAuthenticated: Boolean,
    defaultReviewerName: String,
    onDismiss: () -> Unit,
    onSubmitAuthenticated: (reviewerName: String, rating: Int, comment: String, onDone: () -> Unit) -> Unit,
    onPendingGuestDraft: (PendingAppReviewDraft) -> Unit,
    onShowMessage: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var reviewerName by remember(defaultReviewerName) { mutableStateOf(defaultReviewerName) }
    var rating by remember { mutableIntStateOf(5) }
    var comment by remember { mutableStateOf("") }
    var isSubmitting by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(Icons.Rounded.RateReview, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        },
        title = {
            Text("বাজার করুন অ্যাপ রিভিউ", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = reviewerName,
                    onValueChange = { reviewerName = it },
                    label = { Text("আপনার নাম *") },
                    placeholder = { Text("আপনার নাম টাইপ করুন") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_review_name_input")
                )
                Text("রেটিং দিন:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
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
                    label = { Text("আপনার মতামত (ঐচ্ছিক)") },
                    placeholder = { Text("বাজার করুন অ্যাপ সম্পর্কে কিছু লিখুন...") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("app_review_comment_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val cleanName = reviewerName.trim()
                    if (cleanName.isEmpty()) {
                        onShowMessage("আপনার নাম টাইপ করুন")
                    } else if (isAuthenticated) {
                        isSubmitting = true
                        onSubmitAuthenticated(cleanName, rating, comment.trim()) {
                            isSubmitting = false
                        }
                    } else {
                        isSubmitting = true
                        onPendingGuestDraft(
                            PendingAppReviewDraft(
                                reviewerName = cleanName,
                                rating = rating,
                                comment = comment.trim()
                            )
                        )
                        onGoogleSignInClicked(
                            context = context,
                            credentialManager = credentialManager,
                            onAuthSuccess = {
                                isSubmitting = false
                                onDismiss()
                            },
                            onAuthError = { err ->
                                isSubmitting = false
                                onShowMessage(err)
                            },
                            scope = scope,
                            onAuthCancelled = {
                                isSubmitting = false
                                onShowMessage("রিভিউ জমা দিতে Google যাচাই সম্পন্ন হয়নি")
                            }
                        )
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.testTag("app_review_submit_button")
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                } else {
                    Text("জমা দিন")
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        }
    )
}

fun StoreSettings.hasAnySocialLink(): Boolean =
    socialFacebookUrl.isNotBlank() ||
        socialWhatsAppNumber.isNotBlank() ||
        socialYouTubeUrl.isNotBlank() ||
        socialWebsiteUrl.isNotBlank()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SocialLinksStripCard(
    storeSettings: StoreSettings,
    onError: (String) -> Unit
) {
    val context = LocalContext.current
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(14.dp)
        ) {
            Text(
                text = "আমাদের সাথে যুক্ত থাকুন",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (storeSettings.socialFacebookUrl.isNotBlank()) {
                    SocialLinkChip(
                        label = "Facebook",
                        icon = Icons.Rounded.Public,
                        onClick = { openExternalSocialUri(context, storeSettings.socialFacebookUrl, onError) }
                    )
                }
                if (storeSettings.socialWhatsAppNumber.isNotBlank()) {
                    val waDigits = storeSettings.socialWhatsAppNumber.filter { it.isDigit() }
                    val waUrl = if (waDigits.startsWith("88")) "https://wa.me/$waDigits" else "https://wa.me/88$waDigits"
                    SocialLinkChip(
                        label = "WhatsApp",
                        icon = Icons.Rounded.Verified,
                        onClick = { openExternalSocialUri(context, waUrl, onError) }
                    )
                }
                if (storeSettings.socialYouTubeUrl.isNotBlank()) {
                    SocialLinkChip(
                        label = "YouTube",
                        icon = Icons.Rounded.PlayCircle,
                        onClick = { openExternalSocialUri(context, storeSettings.socialYouTubeUrl, onError) }
                    )
                }
                if (storeSettings.socialWebsiteUrl.isNotBlank()) {
                    SocialLinkChip(
                        label = "Website",
                        icon = Icons.Rounded.Language,
                        onClick = { openExternalSocialUri(context, storeSettings.socialWebsiteUrl, onError) }
                    )
                }
            }
        }
    }
}

@Composable
private fun SocialLinkChip(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
    ) {
        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(label, maxLines = 1)
    }
}

private fun openExternalSocialUri(context: Context, rawUrl: String, onError: (String) -> Unit) {
    val clean = rawUrl.trim()
    val url = if (clean.startsWith("http://", true) || clean.startsWith("https://", true)) clean else "https://$clean"
    runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    }.onFailure {
        onError("লিঙ্ক খোলা যায়নি")
    }
}

@Composable
private fun DetailInfoSection(
    icon: ImageVector,
    title: String,
    body: String,
    tint: Color
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.Top,
            modifier = Modifier.padding(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(tint.copy(alpha = 0.12f))
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = body,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
