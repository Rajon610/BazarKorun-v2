package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import com.example.R
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.Category
import com.example.data.model.CategoryTreeHelper
import com.example.data.model.Product
import com.example.ui.theme.BinanceCardAlt
import com.example.ui.theme.BinanceDivider
import com.example.ui.theme.PureWhite

@Composable
fun CategoryMenuBarStrip(
    menuTitle: String,
    selectedCategoryName: String?,
    cartCount: Int,
    onOpenDrawer: () -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_menu_strip_bar")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp)
        ) {
            // মেনু বাটন একপাশে (বামে) — সবুজ বৃত্তে সাদা আইকন
            Surface(
                onClick = onOpenDrawer,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(40.dp)
                    .testTag("menu_bar_quick_drawer_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Menu,
                        contentDescription = "ক্যাটাগরি ড্রয়ার",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenDrawer)
                    .defaultMinSize(minHeight = 48.dp)
                    .padding(horizontal = 12.dp)
                    .testTag("menu_bar_categories_button")
            ) {
                Text(
                    text = menuTitle.ifBlank { "পণ্য তালিকা" },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!selectedCategoryName.isNullOrBlank()) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = selectedCategoryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onOpenCart,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("menu_bar_cart_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (cartCount > 0) {
                                Badge(
                                    containerColor = MaterialTheme.colorScheme.secondary,
                                    contentColor = Color.White
                                ) {
                                    Text(
                                        text = "$cartCount",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingCart,
                            contentDescription = "কার্ট দেখুন",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryMenuDrawerOverlay(
    visible: Boolean,
    categories: List<Category>,
    products: List<Product>,
    selectedCategoryId: String?,
    allCategoriesLabel: String,
    brandTitle: String = "বাজার করুন",
    onSelectCategory: (String?) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = visible, onBack = onDismiss)

    val rootCategories = remember(categories) { CategoryTreeHelper.roots(categories) }
    // মেনু খুললেই সব ক্যাটাগরি ও সাব-ক্যাটাগরি দেখাবে: সবগুলো ডিফল্টভাবে খোলা থাকে
    val expandableRootIds = remember(categories) {
        rootCategories.filter { CategoryTreeHelper.childrenOf(categories, it.id).isNotEmpty() }
            .map { it.id }.toSet()
    }
    val expandableSubIds = remember(categories) {
        categories.filter { CategoryTreeHelper.childrenOf(categories, it.id).isNotEmpty() }
            .map { it.id }.toSet()
    }
    var expandedRootIds by remember(visible) { mutableStateOf(expandableRootIds) }
    var expandedSubIds by remember(visible) { mutableStateOf(expandableSubIds) }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(animationSpec = tween(220)),
            exit = fadeOut(animationSpec = tween(200))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.56f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )
        }

        AnimatedVisibility(
            visible = visible,
            enter = slideInHorizontally(
                animationSpec = tween(260),
                initialOffsetX = { -it }
            ),
            exit = slideOutHorizontally(
                animationSpec = tween(220),
                targetOffsetX = { -it }
            )
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("category_menu_drawer")
            ) {
                val drawerWidth = (maxWidth * 0.82f).coerceAtMost(330.dp)
                // ড্রয়ার বাম পাশে (start): প্রথমে ড্রয়ার, তারপর ডানদিকে স্ক্রিম
                Row(modifier = Modifier.fillMaxSize()) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 16.dp,
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(drawerWidth)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = {}
                            )
                    ) {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 24.dp),
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                    ) {
                        // ড্রয়ার হেডার: উপরে লোগো, লোগোর নিচে ব্র্যান্ডের নাম
                        item(key = "drawer_brand_header") {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 16.dp, bottom = 12.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.size(72.dp)
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_bazar_korun_logo),
                                        contentDescription = "বাজার করুন লোগো",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = brandTitle.ifBlank { "বাজার করুন" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            HorizontalDivider(
                                thickness = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                        }

                        item(key = "drawer_all_products") {
                            val isAllSelected = selectedCategoryId == null
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelectCategory(null)
                                        onDismiss()
                                    }
                                    .defaultMinSize(minHeight = 56.dp)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                                    .testTag("drawer_all_categories")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(MaterialTheme.colorScheme.primaryContainer)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.GridView,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = allCategoriesLabel.ifBlank { "সব পণ্য" },
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (isAllSelected) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                                if (isAllSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "নির্বাচিত",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            HorizontalDivider(
                                thickness = 0.8.dp,
                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f)
                            )
                        }

                        items(rootCategories, key = { it.id }) { category ->
                            val subCategories = remember(categories, category.id) {
                                CategoryTreeHelper.childrenOf(categories, category.id)
                            }
                            val repProduct = remember(products, categories, category.id) {
                                products.firstOrNull {
                                    CategoryTreeHelper.productMatchesCategory(it, category.id, categories)
                                }
                            }
                            val isExpanded = category.id in expandedRootIds && subCategories.isNotEmpty()
                            val isSelected = selectedCategoryId == category.id

                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            if (subCategories.isNotEmpty()) {
                                                expandedRootIds = if (isExpanded) {
                                                    expandedRootIds - category.id
                                                } else {
                                                    expandedRootIds + category.id
                                                }
                                            } else {
                                                onSelectCategory(category.id)
                                                onDismiss()
                                            }
                                        }
                                        .defaultMinSize(minHeight = 56.dp)
                                        .padding(horizontal = 16.dp, vertical = 8.dp)
                                        .testTag("drawer_category_${category.id}")
                                ) {
                                    CategoryThumbnailBadge(
                                        category = category,
                                        representativeProduct = repProduct
                                    )
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Text(
                                        text = category.name,
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = if (isSelected || isExpanded) FontWeight.SemiBold else FontWeight.Medium,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurface
                                        },
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (subCategories.isNotEmpty()) {
                                        Icon(
                                            imageVector = if (isExpanded) {
                                                Icons.Rounded.ExpandLess
                                            } else {
                                                Icons.Rounded.ExpandMore
                                            },
                                            contentDescription = if (isExpanded) "বন্ধ করুন" else "সাব-ক্যাটাগরি দেখুন",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                AnimatedVisibility(
                                    visible = isExpanded,
                                    enter = expandVertically(animationSpec = tween(200)) + fadeIn(),
                                    exit = shrinkVertically(animationSpec = tween(180)) + fadeOut()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.36f))
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    onSelectCategory(category.id)
                                                    onDismiss()
                                                }
                                                .defaultMinSize(minHeight = 48.dp)
                                                .padding(start = 32.dp, end = 16.dp)
                                                .testTag("drawer_all_in_${category.id}")
                                        ) {
                                            Text(
                                                text = "সব ${category.name} দেখুন",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MaterialTheme.colorScheme.primary,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }

                                        subCategories.forEach { subCat ->
                                            val subSubCats = remember(categories, subCat.id) {
                                                CategoryTreeHelper.childrenOf(categories, subCat.id)
                                            }
                                            val subRep = remember(products, categories, subCat.id) {
                                                products.firstOrNull {
                                                    CategoryTreeHelper.productMatchesCategory(it, subCat.id, categories)
                                                }
                                            }
                                            val isSubExpanded = subCat.id in expandedSubIds && subSubCats.isNotEmpty()
                                            val isSubSelected = selectedCategoryId == subCat.id

                                            HorizontalDivider(
                                                thickness = 0.6.dp,
                                                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.16f),
                                                modifier = Modifier.padding(start = 24.dp)
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        if (subSubCats.isNotEmpty()) {
                                                            expandedSubIds = if (isSubExpanded) {
                                                                expandedSubIds - subCat.id
                                                            } else {
                                                                expandedSubIds + subCat.id
                                                            }
                                                        } else {
                                                            onSelectCategory(subCat.id)
                                                            onDismiss()
                                                        }
                                                    }
                                                    .defaultMinSize(minHeight = 48.dp)
                                                    .padding(start = 26.dp, end = 16.dp, top = 6.dp, bottom = 6.dp)
                                                    .testTag("drawer_subcategory_${subCat.id}")
                                            ) {
                                                if (subRep != null) {
                                                    ProductThumbnail(
                                                        imageKey = subRep.imageKey,
                                                        customImageBase64 = subRep.customImageBase64,
                                                        contentDescription = subCat.name,
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                    )
                                                } else {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .size(30.dp)
                                                            .clip(RoundedCornerShape(6.dp))
                                                            .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f))
                                                    ) {
                                                        Icon(
                                                            imageVector = categoryIconFor(subCat.iconKey),
                                                            contentDescription = null,
                                                            tint = MaterialTheme.colorScheme.primary,
                                                            modifier = Modifier.size(16.dp)
                                                        )
                                                    }
                                                }
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text(
                                                    text = subCat.name,
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (isSubSelected) {
                                                        MaterialTheme.colorScheme.primary
                                                    } else {
                                                        MaterialTheme.colorScheme.onSurface
                                                    },
                                                    modifier = Modifier.weight(1f)
                                                )
                                                if (subSubCats.isNotEmpty()) {
                                                    Icon(
                                                        imageVector = if (isSubExpanded) {
                                                            Icons.Rounded.ExpandLess
                                                        } else {
                                                            Icons.Rounded.ExpandMore
                                                        },
                                                        contentDescription = if (isSubExpanded) "বন্ধ করুন" else "আরও দেখুন",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(20.dp)
                                                    )
                                                }
                                            }

                                            AnimatedVisibility(visible = isSubExpanded) {
                                                Column(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.6f))
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .clickable {
                                                                onSelectCategory(subCat.id)
                                                                onDismiss()
                                                            }
                                                            .defaultMinSize(minHeight = 48.dp)
                                                            .padding(start = 48.dp, end = 16.dp)
                                                    ) {
                                                        Text(
                                                            text = "• সব ${subCat.name}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = MaterialTheme.colorScheme.primary,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                    }
                                                    subSubCats.forEach { subSub ->
                                                        Row(
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .clickable {
                                                                    onSelectCategory(subSub.id)
                                                                    onDismiss()
                                                                }
                                                                .defaultMinSize(minHeight = 48.dp)
                                                                .padding(start = 48.dp, end = 16.dp)
                                                                .testTag("drawer_subsubcategory_${subSub.id}")
                                                        ) {
                                                            Text(
                                                                text = "↳ ${subSub.name}",
                                                                style = MaterialTheme.typography.bodySmall,
                                                                fontWeight = if (selectedCategoryId == subSub.id) {
                                                                    FontWeight.Bold
                                                                } else {
                                                                    FontWeight.Normal
                                                                },
                                                                color = if (selectedCategoryId == subSub.id) {
                                                                    MaterialTheme.colorScheme.primary
                                                                } else {
                                                                    MaterialTheme.colorScheme.onSurface
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    thickness = 0.8.dp,
                                    color = MaterialTheme.colorScheme.outline.copy(alpha = 0.25f)
                                )
                            }
                        }
                    }
                    // Right scrim area with prominent Close 'X' button immediately beside drawer edge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .statusBarsPadding()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onDismiss
                            )
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.35f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(start = 10.dp, top = 12.dp)
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("category_drawer_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "মেনু বন্ধ করুন",
                                    tint = PureWhite,
                                    modifier = Modifier.size(24.dp)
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
private fun CategoryThumbnailBadge(
    category: Category,
    representativeProduct: Product?
) {
    if (representativeProduct != null) {
        ProductThumbnail(
            imageKey = representativeProduct.imageKey,
            customImageBase64 = representativeProduct.customImageBase64,
            contentDescription = category.name,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
        )
    } else {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f))
        ) {
            Icon(
                imageVector = categoryIconFor(category.iconKey),
                contentDescription = category.name,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
