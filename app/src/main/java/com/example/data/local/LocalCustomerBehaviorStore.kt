package com.example.data.local

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class CustomerBehaviorSnapshot(
    val searchTerms: List<String> = emptyList(),
    val categoryTaps: Map<String, Int> = emptyMap(),
    val viewedProductIds: List<String> = emptyList(),
    val cartedProductIds: List<String> = emptyList()
) {
    val hasAnySignal: Boolean
        get() = searchTerms.isNotEmpty() || categoryTaps.isNotEmpty() ||
            viewedProductIds.isNotEmpty() || cartedProductIds.isNotEmpty()
}

object LocalCustomerBehaviorStore {
    private const val PREF_NAME = "bazar_korun_customer_behavior"
    private const val MAX_SEARCH_TERMS = 25
    private const val MAX_PRODUCT_IDS = 30
    private const val MAX_CATEGORIES = 40

    private fun keyFor(userKey: String): String {
        val clean = userKey.trim().ifBlank { "guest" }
        return "behavior_$clean"
    }

    fun loadSnapshot(context: Context, userKey: String = "guest"): CustomerBehaviorSnapshot {
        val primary = loadSingle(context, userKey)
        if (userKey == "guest" || userKey.isBlank()) return primary
        val guest = loadSingle(context, "guest")
        if (!guest.hasAnySignal) return primary
        if (!primary.hasAnySignal) return guest

        val mergedSearches = (primary.searchTerms + guest.searchTerms).distinct().take(MAX_SEARCH_TERMS)
        val mergedCats = primary.categoryTaps.toMutableMap()
        guest.categoryTaps.forEach { (id, count) ->
            mergedCats[id] = ((mergedCats[id] ?: 0) + count).coerceAtMost(999)
        }
        val mergedViews = (primary.viewedProductIds + guest.viewedProductIds).distinct().take(MAX_PRODUCT_IDS)
        val mergedCarts = (primary.cartedProductIds + guest.cartedProductIds).distinct().take(MAX_PRODUCT_IDS)
        return CustomerBehaviorSnapshot(
            searchTerms = mergedSearches,
            categoryTaps = mergedCats,
            viewedProductIds = mergedViews,
            cartedProductIds = mergedCarts
        )
    }

    private fun loadSingle(context: Context, userKey: String): CustomerBehaviorSnapshot {
        val raw = runCatching {
            context.applicationContext
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .getString(keyFor(userKey), null)
        }.getOrNull() ?: return CustomerBehaviorSnapshot()
        if (raw.isBlank()) return CustomerBehaviorSnapshot()

        return runCatching {
            val obj = JSONObject(raw)
            val searches = buildList {
                val arr = obj.optJSONArray("searchTerms")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val term = arr.optString(i).trim()
                        if (term.isNotEmpty()) add(term)
                    }
                }
            }
            val catsObj = obj.optJSONObject("categoryTaps")
            val catMap = linkedMapOf<String, Int>()
            if (catsObj != null) {
                val keys = catsObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val v = catsObj.optInt(k, 0)
                    if (k.isNotBlank() && v > 0) catMap[k] = v
                }
            }
            val views = buildList {
                val arr = obj.optJSONArray("viewedProductIds")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i).trim()
                        if (id.isNotEmpty()) add(id)
                    }
                }
            }
            val carts = buildList {
                val arr = obj.optJSONArray("cartedProductIds")
                if (arr != null) {
                    for (i in 0 until arr.length()) {
                        val id = arr.optString(i).trim()
                        if (id.isNotEmpty()) add(id)
                    }
                }
            }
            CustomerBehaviorSnapshot(
                searchTerms = searches.take(MAX_SEARCH_TERMS),
                categoryTaps = catMap,
                viewedProductIds = views.take(MAX_PRODUCT_IDS),
                cartedProductIds = carts.take(MAX_PRODUCT_IDS)
            )
        }.getOrElse { CustomerBehaviorSnapshot() }
    }

    private fun saveSingle(context: Context, userKey: String, snapshot: CustomerBehaviorSnapshot) {
        runCatching {
            val obj = JSONObject().apply {
                put("searchTerms", JSONArray(snapshot.searchTerms.take(MAX_SEARCH_TERMS)))
                put("categoryTaps", JSONObject().apply {
                    snapshot.categoryTaps.entries
                        .sortedByDescending { it.value }
                        .take(MAX_CATEGORIES)
                        .forEach { (k, v) -> put(k, v) }
                })
                put("viewedProductIds", JSONArray(snapshot.viewedProductIds.take(MAX_PRODUCT_IDS)))
                put("cartedProductIds", JSONArray(snapshot.cartedProductIds.take(MAX_PRODUCT_IDS)))
            }
            context.applicationContext
                .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(keyFor(userKey), obj.toString())
                .apply()
        }
    }

    fun recordSearch(context: Context, userKey: String, query: String): CustomerBehaviorSnapshot {
        val clean = query.trim().take(60)
        val current = loadSingle(context, userKey)
        if (clean.length < 2) return loadSnapshot(context, userKey)
        val nextSearches = (listOf(clean) + current.searchTerms.filterNot {
            it.equals(clean, ignoreCase = true)
        }).take(MAX_SEARCH_TERMS)
        saveSingle(context, userKey, current.copy(searchTerms = nextSearches))
        return loadSnapshot(context, userKey)
    }

    fun recordCategoryTap(context: Context, userKey: String, categoryId: String?): CustomerBehaviorSnapshot {
        val clean = categoryId?.trim().orEmpty()
        val current = loadSingle(context, userKey)
        if (clean.isEmpty()) return loadSnapshot(context, userKey)
        val updated = current.categoryTaps.toMutableMap()
        updated[clean] = ((updated[clean] ?: 0) + 1).coerceAtMost(999)
        saveSingle(context, userKey, current.copy(categoryTaps = updated))
        return loadSnapshot(context, userKey)
    }

    fun recordProductView(context: Context, userKey: String, productId: String): CustomerBehaviorSnapshot {
        val clean = productId.trim()
        val current = loadSingle(context, userKey)
        if (clean.isEmpty()) return loadSnapshot(context, userKey)
        val nextViews = (listOf(clean) + current.viewedProductIds.filterNot { it == clean })
            .take(MAX_PRODUCT_IDS)
        saveSingle(context, userKey, current.copy(viewedProductIds = nextViews))
        return loadSnapshot(context, userKey)
    }

    fun recordAddToCart(context: Context, userKey: String, productId: String): CustomerBehaviorSnapshot {
        val clean = productId.trim()
        val current = loadSingle(context, userKey)
        if (clean.isEmpty()) return loadSnapshot(context, userKey)
        val nextCarts = (listOf(clean) + current.cartedProductIds.filterNot { it == clean })
            .take(MAX_PRODUCT_IDS)
        saveSingle(context, userKey, current.copy(cartedProductIds = nextCarts))
        return loadSnapshot(context, userKey)
    }
}
