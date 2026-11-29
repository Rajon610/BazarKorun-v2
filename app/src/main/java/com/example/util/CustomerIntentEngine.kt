package com.example.util

import com.example.data.local.CustomerBehaviorSnapshot
import com.example.data.model.Category
import com.example.data.model.CategoryTreeHelper
import com.example.data.model.OfferBanner
import com.example.data.model.Order
import com.example.data.model.Product

data class MindsetTrait(
    val key: String,
    val labelBn: String
)

data class PersonalizedProductItem(
    val product: Product,
    val score: Double,
    val reasonTag: String
)

data class PersonalizedRecommendationBundle(
    val mindsetHeadline: String,
    val mindsetDescription: String,
    val traits: List<MindsetTrait>,
    val recommendedProducts: List<PersonalizedProductItem>,
    val recommendedBanners: List<OfferBanner>,
    val isPersonalizedFromActivity: Boolean
)

object CustomerIntentEngine {

    private val OFFER_KEYWORDS = listOf("অফার", "ছাড়", "ডিসকাউন্ট", "offer", "discount", "কম", "সস্তা", "deal")
    private val HEALTHY_LEAFY_KEYWORDS = listOf("শাক", "পালং", "লাল", "ধনে", "সজনে", "লাউ", "করলা", "পুঁই", "কচু", "healthy", "fresh", "তাজা")
    private val DAILY_STAPLES_KEYWORDS = listOf("আলু", "পেঁয়াজ", "টমেটো", "রসুন", "আদা", "মরিচ", "গাজর", "মসলা")
    private val GOURD_CURRY_KEYWORDS = listOf("লাউ", "ঢেঁড়স", "বেগুন", "পটল", "কুমড়া", "ঝিঙা", "চিচিঙ্গা", "তরকারি", "করলা")

    fun analyze(
        snapshot: CustomerBehaviorSnapshot,
        products: List<Product>,
        categories: List<Category>,
        banners: List<OfferBanner>,
        myOrders: List<Order>,
        customHeadline: String = "",
        customDescription: String = ""
    ): PersonalizedRecommendationBundle {
        val inStockProducts = products.filter { it.inStock }
        val pool = if (inStockProducts.isNotEmpty()) inStockProducts else products
        val activeBanners = banners.filter { it.active }.sortedBy { it.sortOrder }

        val orderProductCounts = hashMapOf<String, Int>()
        val orderSummaryTokens = mutableListOf<String>()
        myOrders.forEach { order ->
            order.items.forEach { item ->
                val pid = (item["productId"] as? String).orEmpty()
                if (pid.isNotBlank() && pid != "manual") {
                    orderProductCounts[pid] = (orderProductCounts[pid] ?: 0) + 1
                }
                val itemName = (item["name"] as? String).orEmpty()
                if (itemName.isNotBlank()) orderSummaryTokens.add(itemName.lowercase())
            }
            if (order.itemsSummary.isNotBlank()) {
                orderSummaryTokens.add(order.itemsSummary.lowercase())
            }
        }

        val searchTokens = snapshot.searchTerms
            .flatMap { it.trim().lowercase().split(Regex("\\s+")) }
            .filter { it.length >= 2 }
            .distinct()

        val viewedIndex = snapshot.viewedProductIds.mapIndexed { idx, id -> id to idx }.toMap()
        val cartedIndex = snapshot.cartedProductIds.mapIndexed { idx, id -> id to idx }.toMap()
        val byId = pool.associateBy { it.id }

        // Build preferred category weights from taps, views, cart adds, and past orders
        val preferredCategoryWeights = hashMapOf<String, Double>()
        snapshot.categoryTaps.forEach { (catId, count) ->
            CategoryTreeHelper.descendantIds(categories, catId).forEach { targetId ->
                preferredCategoryWeights[targetId] = (preferredCategoryWeights[targetId] ?: 0.0) + count * 6.0
            }
        }
        snapshot.viewedProductIds.forEach { pid ->
            byId[pid]?.let { p ->
                if (p.categoryId.isNotBlank()) {
                    preferredCategoryWeights[p.categoryId] = (preferredCategoryWeights[p.categoryId] ?: 0.0) + 4.0
                }
                if (p.subCategoryId.isNotBlank()) {
                    preferredCategoryWeights[p.subCategoryId] = (preferredCategoryWeights[p.subCategoryId] ?: 0.0) + 6.0
                }
            }
        }
        snapshot.cartedProductIds.forEach { pid ->
            byId[pid]?.let { p ->
                if (p.categoryId.isNotBlank()) {
                    preferredCategoryWeights[p.categoryId] = (preferredCategoryWeights[p.categoryId] ?: 0.0) + 7.0
                }
                if (p.subCategoryId.isNotBlank()) {
                    preferredCategoryWeights[p.subCategoryId] = (preferredCategoryWeights[p.subCategoryId] ?: 0.0) + 9.0
                }
            }
        }

        // Detect customer mindset traits
        val interactedProducts = (
            snapshot.viewedProductIds.mapNotNull { byId[it] } +
                snapshot.cartedProductIds.mapNotNull { byId[it] } +
                orderProductCounts.keys.mapNotNull { byId[it] }
            ).distinctBy { it.id }

        val combinedBehaviorText = (
            snapshot.searchTerms +
                orderSummaryTokens +
                interactedProducts.map { "${it.name} ${it.categoryName} ${it.subCategory} ${it.subSubCategory} ${it.benefits}" }
            ).joinToString(" ").lowercase()

        val wantsOffers = searchTokens.any { tok -> OFFER_KEYWORDS.any { tok.contains(it) } } ||
            interactedProducts.any { it.hasOffer() }
        val likesLeafyHealthy = HEALTHY_LEAFY_KEYWORDS.count { combinedBehaviorText.contains(it) } >= 1
        val likesDailyStaples = DAILY_STAPLES_KEYWORDS.count { combinedBehaviorText.contains(it) } >= 1
        val likesGourdCurry = GOURD_CURRY_KEYWORDS.count { combinedBehaviorText.contains(it) } >= 1
        val prefersBudgetPacks = interactedProducts.any {
            it.calculatePriceForQuantity(it.minQuantity.toInt().coerceAtLeast(1)) <= 45
        } || searchTokens.any { it.contains("কম") || it.contains("সাশ্রয়") || it.contains("আধা") }

        val traits = buildList {
            if (wantsOffers) add(MindsetTrait("offer_seeker", "অফার-সন্ধানী"))
            if (likesLeafyHealthy) add(MindsetTrait("health_leafy", "স্বাস্থ্য-সচেতন ও শাকপ্রেমী"))
            if (likesDailyStaples) add(MindsetTrait("daily_kitchen", "নিত্যদিনের বাজার"))
            if (likesGourdCurry) add(MindsetTrait("gourd_curry", "তরকারি ও লাউপ্রেমী"))
            if (prefersBudgetPacks) add(MindsetTrait("budget_smart", "সাশ্রয়ী ক্রেতা"))
            if (isEmpty()) {
                add(MindsetTrait("fresh_morning", "তাজা ও সতেজ পছন্দ"))
                add(MindsetTrait("daily_kitchen", "দৈনন্দিন রান্নাঘর"))
            }
        }.take(4)

        val hasActivity = snapshot.hasAnySignal || myOrders.isNotEmpty()

        val scoredProducts = pool.map { product ->
            var score = 0.0
            var primaryReason = ""
            var bestReasonPriority = 0

            fun assignReason(priority: Int, label: String) {
                if (priority > bestReasonPriority) {
                    bestReasonPriority = priority
                    primaryReason = label
                }
            }

            val searchable = "${product.name} ${product.categoryName} ${product.subCategory} ${product.subSubCategory} ${product.description} ${product.benefits}".lowercase()

            // 1. Direct search term match (strongest intent signal)
            var searchHits = 0
            snapshot.searchTerms.forEachIndexed { idx, rawQuery ->
                val q = rawQuery.trim().lowercase()
                if (q.length >= 2 && searchable.contains(q)) {
                    val recencyBoost = (10 - idx).coerceAtLeast(2)
                    score += 38.0 + recencyBoost * 2.5
                    searchHits++
                } else {
                    q.split(Regex("\\s+")).filter { it.length >= 2 }.forEach { token ->
                        if (searchable.contains(token)) {
                            score += 18.0
                            searchHits++
                        }
                    }
                }
            }
            if (searchHits > 0) assignReason(5, "আপনার সার্চ অনুযায়ী")

            // 2. Previous order frequency
            val orderCount = orderProductCounts[product.id] ?: 0
            val orderedByName = orderSummaryTokens.any { it.contains(product.name.lowercase()) }
            if (orderCount > 0 || orderedByName) {
                score += 28.0 + orderCount * 8.0
                assignReason(4, "আগে অর্ডার করেছেন")
            }

            // 3. Added to cart history
            cartedIndex[product.id]?.let { idx ->
                score += (26.0 - idx * 1.2).coerceAtLeast(8.0)
                assignReason(4, "কার্টের পছন্দের সাথে মিলে")
            }

            // 4. Recently viewed
            viewedIndex[product.id]?.let { idx ->
                score += (20.0 - idx * 1.0).coerceAtLeast(5.0)
                assignReason(3, "সম্প্রতি দেখেছেন")
            }

            // 5. Category / sub-category / sub-sub-category interest
            val catScore = listOf(product.categoryId, product.subCategoryId, product.subSubCategoryId)
                .filter { it.isNotBlank() }
                .sumOf { preferredCategoryWeights[it] ?: 0.0 }
            if (catScore > 0.0) {
                score += catScore.coerceAtMost(35.0)
                assignReason(2, "পছন্দের ক্যাটাগরি")
            }

            // 6. Mindset alignment & active offers
            if (product.hasOffer()) {
                score += if (wantsOffers) 24.0 else 10.0
                assignReason(if (wantsOffers) 4 else 1, "স্পেশাল ছাড় অফার")
            }
            if (likesLeafyHealthy && HEALTHY_LEAFY_KEYWORDS.any { searchable.contains(it) }) {
                score += 12.0
                assignReason(1, "স্বাস্থ্যকর বাছাই")
            }
            if (likesDailyStaples && DAILY_STAPLES_KEYWORDS.any { searchable.contains(it) }) {
                score += 11.0
                assignReason(1, "প্রতিদিনের দরকারি")
            }
            if (prefersBudgetPacks && product.calculatePriceForQuantity(product.minQuantity.toInt().coerceAtLeast(1)) <= 45) {
                score += 9.0
                assignReason(1, "সাশ্রয়ী প্যাক")
            }

            // Cold-start deterministic tie-breaker based on stock & admin sortOrder
            score += (20.0 - product.sortOrder.coerceIn(0L, 20L)) * 0.25

            if (primaryReason.isBlank()) {
                primaryReason = if (product.hasOffer()) "আজকের সেরা অফার" else "সতেজ কালেকশন"
            }

            PersonalizedProductItem(
                product = product,
                score = score,
                reasonTag = primaryReason
            )
        }.sortedWith(
            compareByDescending<PersonalizedProductItem> { it.score }
                .thenBy { it.product.sortOrder }
                .thenBy { it.product.name }
        ).take(8)

        val topProductIds = scoredProducts.take(5).map { it.product.id }.toSet()
        val scoredBanners = activeBanners.sortedByDescending { banner ->
            var bScore = 0.0
            if (banner.linkedProductId != null && banner.linkedProductId in topProductIds) {
                bScore += 30.0
            }
            val bannerText = "${banner.title} ${banner.subtitle} ${banner.badgeText}".lowercase()
            searchTokens.forEach { tok ->
                if (bannerText.contains(tok)) bScore += 16.0
            }
            if (wantsOffers && (bannerText.contains("ছাড়") || bannerText.contains("অফার"))) {
                bScore += 14.0
            }
            if (likesLeafyHealthy && HEALTHY_LEAFY_KEYWORDS.any { bannerText.contains(it) }) {
                bScore += 12.0
            }
            bScore - banner.sortOrder * 0.1
        }

        val resolvedHeadline = customHeadline.trim().ifBlank {
            when {
                !hasActivity -> "আপনার জন্য বাছাইকৃত সেরা সবজি ও অফার"
                searchTokens.isNotEmpty() -> "“${snapshot.searchTerms.first()}” ও আপনার আগ্রহ অনুযায়ী পরামর্শ"
                traits.any { it.key == "offer_seeker" } -> "সেরা ডিসকাউন্ট ও সাশ্রয়ী অফার বাছাই"
                traits.any { it.key == "health_leafy" } -> "আপনার স্বাস্থ্যসচেতন বাজার অনুযায়ী তাজা শাকসবজি"
                else -> "আপনার বাজারের ধরন ও চাহিদা অনুযায়ী বাছাই"
            }
        }

        val resolvedDescription = customDescription.trim().ifBlank {
            when {
                !hasActivity -> "আপনি যেসব সবজি খুঁজবেন বা দেখবেন, সেই চাহিদা বুঝে এখানে স্বয়ংক্রিয়ভাবে মানানসই অফার ও পণ্য দেখানো হবে।"
                myOrders.isNotEmpty() -> "পূর্বের অর্ডার, সার্চ তালিকা ও দেখা পণ্যগুলো বিশ্লেষণ করে এই তালিকা সাজানো হয়েছে।"
                snapshot.searchTerms.isNotEmpty() -> "আপনার সাম্প্রতিক সার্চ ও ব্রাউজিং অনুযায়ী সবচেয়ে প্রাসঙ্গিক সবজি ও অফারগুলো আগে দেখানো হয়েছে।"
                else -> "আপনার পছন্দের ক্যাটাগরি ও দেখা আইটেম বিশ্লেষণ করে সেরা পণ্যগুলো সাজানো হয়েছে।"
            }
        }

        return PersonalizedRecommendationBundle(
            mindsetHeadline = resolvedHeadline,
            mindsetDescription = resolvedDescription,
            traits = traits,
            recommendedProducts = scoredProducts,
            recommendedBanners = scoredBanners,
            isPersonalizedFromActivity = hasActivity
        )
    }
}
