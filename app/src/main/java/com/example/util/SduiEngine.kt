package com.example.util

import com.example.data.model.sanitizeHexColor

enum class SduiSectionType(val labelBn: String, val supportsToggle: Boolean = true) {
    UPDATE_BANNER("অ্যাপ আপডেট ব্যানার"),
    SHOP_STATUS("দোকান খোলা/বন্ধ বার্তা"),
    OFFER_BANNERS("হোম অফার ব্যানার স্লাইড"),
    PERSONALIZED_FOR_YOU("কাস্টমারের পছন্দ ও চাহিদা বিশ্লেষণ"),
    CATEGORIES("ক্যাটাগরি ফিল্টার চিপ"),
    NOTICE_BANNER("মাঝখানের নোটিশ বাটন"),
    PRODUCTS_HEADER("পণ্যের উপরের শিরোনাম ও ডেলিভারি ব্যাজ"),
    PRODUCTS_GRID("পণ্যের গ্রিড তালিকা"),
    APP_REVIEWS("গ্রাহকের অ্যাপ রিভিউ সেকশন"),
    QR_LINKS("QR কোড ও দরকারি লিংক সেকশন"),
    PROMO_CARD("কাস্টম SDUI প্রোমো/অফার কার্ড");

    companion object {
        fun fromRaw(raw: String): SduiSectionType? =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
    }
}

enum class SduiActionType(val labelBn: String) {
    NONE("শুধু কার্ড দেখাবে"),
    FILTER_CATEGORY("নির্দিষ্ট ক্যাটাগরি ফিল্টার করবে"),
    OPEN_PRODUCT("নির্দিষ্ট পণ্য খুলবে"),
    OPEN_NOTICE("দোকানের নোটিশ পপ-আপ দেখাবে"),
    OPEN_UPDATE("অ্যাপ আপডেট ডায়ালগ/ডাউনলোড খুলবে");

    companion object {
        fun fromRaw(raw: String): SduiActionType =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: NONE
    }
}

data class SduiSection(
    val id: String,
    val type: SduiSectionType,
    val visible: Boolean = true,
    val title: String = "",
    val headline: String = "",
    val subtitle: String = "",
    val description: String = "",
    val badgeText: String = "",
    val ctaText: String = "",
    val accentHex: String = "#15803D",
    val actionType: SduiActionType = SduiActionType.NONE,
    val actionTarget: String = ""
)

data class AppSectionCopy(
    val personalizedTitle: String = "আপনার পছন্দ ও বাজার পরামর্শ",
    val personalizedHeadline: String = "",
    val personalizedDescription: String = "",
    val categoriesScreenTitle: String = "ক্যাটাগরি ও সাব-ক্যাটাগরি",
    val categoriesScreenHeadline: String = "সহজে আপনার পছন্দের পণ্য খুঁজুন",
    val categoriesScreenDescription: String = "মূল ক্যাটাগরি থেকে ধাপে ধাপে সাব-ক্যাটাগরি ও সাব-সাব ক্যাটাগরি দেখুন",
    val cartHeadline: String = "সহজ ও দ্রুত বাজার চেকআউট",
    val cartDescription: String = "পরিমাণ মিলিয়ে ক্যাশ অন ডেলিভারি বা বিকাশ/নগদ/রকেটে অর্ডার কনফার্ম করুন",
    val checkoutTitle: String = "অর্ডার কনফার্মেশন",
    val checkoutDescription: String = "ডেলিভারির ঠিকানা ও পেমেন্ট মাধ্যম যাচাই করে অর্ডার সম্পন্ন করুন",
    val messagesTitle: String = "কাস্টমার সাপোর্টের সাথে সরাসরি মেসেজ",
    val messagesSubtitle: String = "যেকোনো পণ্য, দাম বা ডেলিভারি সম্পর্কে সরাসরি কথা বলুন",
    val ordersSectionTitle: String = "আমার অর্ডার তালিকা",
    val ordersSectionDesc: String = "চলমান ও সম্পন্ন হওয়া সকল অর্ডারের অবস্থা দেখুন এবং রিভিউ দিন",
    val referralTitle: String = "রেফারেল ও বোনাস",
    val referralDesc: String = "বন্ধুদের ইনভাইট করুন এবং বিশেষ সুবিধা পান",
    val appReviewsHeadline: String = "গ্রাহকদের অভিজ্ঞতা ও মতামত",
    val appReviewsDesc: String = "শুধু আপনার নাম লিখেই বাজার করুন অ্যাপ সম্পর্কে মূল্যবান রিভিউ দিন",
    val qrSectionTitle: String = "QR কোড ও দরকারি লিংক",
    val qrSectionDesc: String = "স্ক্যান করুন অথবা ট্যাপ করে সরাসরি লিংকে যান",
    val emptySearchTitle: String = "কোনো পণ্য পাওয়া যায়নি",
    val emptySearchDesc: String = "অন্য নাম লিখে খুঁজুন অথবা 'সব পণ্য' নির্বাচন করুন"
)

object SectionCopyCodec {
    fun parseOrDefault(rawJson: String): AppSectionCopy {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return AppSectionCopy()
        return runCatching {
            val map = SimpleJsonParser(trimmed).parseValue() as? Map<*, *> ?: return AppSectionCopy()
            val d = AppSectionCopy()
            fun str(key: String, fallback: String, maxLen: Int): String =
                (map[key] as? String)?.trim()?.take(maxLen)?.ifEmpty { fallback } ?: fallback

            fun optStr(key: String, maxLen: Int): String =
                (map[key] as? String)?.trim()?.take(maxLen).orEmpty()

            AppSectionCopy(
                personalizedTitle = str("personalizedTitle", d.personalizedTitle, 90),
                personalizedHeadline = optStr("personalizedHeadline", 140),
                personalizedDescription = optStr("personalizedDescription", 260),
                categoriesScreenTitle = str("categoriesScreenTitle", d.categoriesScreenTitle, 90),
                categoriesScreenHeadline = str("categoriesScreenHeadline", d.categoriesScreenHeadline, 140),
                categoriesScreenDescription = str("categoriesScreenDescription", d.categoriesScreenDescription, 260),
                cartHeadline = str("cartHeadline", d.cartHeadline, 140),
                cartDescription = str("cartDescription", d.cartDescription, 260),
                checkoutTitle = str("checkoutTitle", d.checkoutTitle, 90),
                checkoutDescription = str("checkoutDescription", d.checkoutDescription, 260),
                messagesTitle = str("messagesTitle", d.messagesTitle, 90),
                messagesSubtitle = str("messagesSubtitle", d.messagesSubtitle, 200),
                ordersSectionTitle = str("ordersSectionTitle", d.ordersSectionTitle, 90),
                ordersSectionDesc = str("ordersSectionDesc", d.ordersSectionDesc, 260),
                referralTitle = str("referralTitle", d.referralTitle, 90),
                referralDesc = str("referralDesc", d.referralDesc, 260),
                appReviewsHeadline = str("appReviewsHeadline", d.appReviewsHeadline, 140),
                appReviewsDesc = str("appReviewsDesc", d.appReviewsDesc, 260),
                qrSectionTitle = str("qrSectionTitle", d.qrSectionTitle, 90),
                qrSectionDesc = str("qrSectionDesc", d.qrSectionDesc, 260),
                emptySearchTitle = str("emptySearchTitle", d.emptySearchTitle, 90),
                emptySearchDesc = str("emptySearchDesc", d.emptySearchDesc, 260)
            )
        }.getOrElse { AppSectionCopy() }
    }

    fun toJson(copy: AppSectionCopy): String {
        val entries = listOf(
            "personalizedTitle" to copy.personalizedTitle.take(90),
            "personalizedHeadline" to copy.personalizedHeadline.take(140),
            "personalizedDescription" to copy.personalizedDescription.take(260),
            "categoriesScreenTitle" to copy.categoriesScreenTitle.take(90),
            "categoriesScreenHeadline" to copy.categoriesScreenHeadline.take(140),
            "categoriesScreenDescription" to copy.categoriesScreenDescription.take(260),
            "cartHeadline" to copy.cartHeadline.take(140),
            "cartDescription" to copy.cartDescription.take(260),
            "checkoutTitle" to copy.checkoutTitle.take(90),
            "checkoutDescription" to copy.checkoutDescription.take(260),
            "messagesTitle" to copy.messagesTitle.take(90),
            "messagesSubtitle" to copy.messagesSubtitle.take(200),
            "ordersSectionTitle" to copy.ordersSectionTitle.take(90),
            "ordersSectionDesc" to copy.ordersSectionDesc.take(260),
            "referralTitle" to copy.referralTitle.take(90),
            "referralDesc" to copy.referralDesc.take(260),
            "appReviewsHeadline" to copy.appReviewsHeadline.take(140),
            "appReviewsDesc" to copy.appReviewsDesc.take(260),
            "qrSectionTitle" to copy.qrSectionTitle.take(90),
            "qrSectionDesc" to copy.qrSectionDesc.take(260),
            "emptySearchTitle" to copy.emptySearchTitle.take(90),
            "emptySearchDesc" to copy.emptySearchDesc.take(260)
        )
        return buildString {
            append("{")
            entries.forEachIndexed { idx, (k, v) ->
                if (idx > 0) append(",")
                append("\"").append(SduiEngine.escapeJsonPublic(k)).append("\":\"")
                    .append(SduiEngine.escapeJsonPublic(v.trim())).append("\"")
            }
            append("}")
        }
    }
}

object SduiEngine {

    fun defaultLayout(): List<SduiSection> = listOf(
        SduiSection(
            id = "sec_update",
            type = SduiSectionType.UPDATE_BANNER,
            visible = true,
            title = "অ্যাপ আপডেট ব্যানার"
        ),
        SduiSection(
            id = "sec_shop_status",
            type = SduiSectionType.SHOP_STATUS,
            visible = true,
            title = "দোকান খোলা/বন্ধ সতর্কবার্তা"
        ),
        SduiSection(
            id = "sec_offer_banners",
            type = SduiSectionType.OFFER_BANNERS,
            visible = true,
            title = "অফার ব্যানার স্লাইডশো",
            headline = "আজকের বিশেষ অফার"
        ),
        SduiSection(
            id = "sec_personalized",
            type = SduiSectionType.PERSONALIZED_FOR_YOU,
            visible = true,
            title = "আপনার পছন্দ ও বাজার পরামর্শ",
            headline = "আপনার চাহিদা ও বাজারের ধরন বুঝে বাছাইকৃত",
            description = "আপনার সার্চ, দেখা পণ্য ও অর্ডার বিশ্লেষণ করে এখানে সেরা অফার ও পণ্য দেখানো হয়।"
        ),
        SduiSection(
            id = "sec_categories",
            type = SduiSectionType.CATEGORIES,
            visible = true,
            title = "ক্যাটাগরি ফিল্টার বাটন",
            headline = "পণ্য ও বাজার ক্যাটাগরি"
        ),
        SduiSection(
            id = "sec_notice",
            type = SduiSectionType.NOTICE_BANNER,
            visible = true,
            title = "দোকানের নোটিশ ও ডেলিভারি তথ্য বাটন"
        ),
        SduiSection(
            id = "sec_products_header",
            type = SduiSectionType.PRODUCTS_HEADER,
            visible = true,
            title = "পণ্যের শিরোনাম ও ডেলিভারি নিয়ম"
        ),
        SduiSection(
            id = "sec_products_grid",
            type = SduiSectionType.PRODUCTS_GRID,
            visible = true,
            title = "পণ্যের মূল গ্রিড তালিকা"
        ),
        SduiSection(
            id = "sec_app_reviews",
            type = SduiSectionType.APP_REVIEWS,
            visible = true,
            title = "বাজার করুন অ্যাপ রিভিউ",
            headline = "ক্রেতাদের মতামত ও রেটিং"
        ),
        SduiSection(
            id = "sec_qr_links",
            type = SduiSectionType.QR_LINKS,
            visible = true,
            title = "QR কোড ও দরকারি লিংক",
            headline = "স্ক্যান করুন বা সরাসরি ভিজিট করুন"
        )
    )

    fun parseOrDefault(rawJson: String): List<SduiSection> {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return defaultLayout()
        return runCatching {
            val parsedRoot = SimpleJsonParser(trimmed).parseValue()
            val array = when (parsedRoot) {
                is List<*> -> parsedRoot
                is Map<*, *> -> parsedRoot["sections"] as? List<*>
                else -> null
            } ?: return defaultLayout()

            val parsed = array.mapIndexedNotNull { index, item ->
                val obj = item as? Map<*, *> ?: return@mapIndexedNotNull null
                val rawType = (obj["type"] as? String).orEmpty()
                val type = SduiSectionType.fromRaw(rawType) ?: return@mapIndexedNotNull null
                val id = (obj["id"] as? String)?.trim().orEmpty()
                    .ifEmpty { "sec_${type.name.lowercase()}_$index" }
                val visible = (obj["visible"] as? Boolean) ?: true
                val title = (obj["title"] as? String)?.trim().orEmpty().take(90)
                    .ifEmpty { if (type != SduiSectionType.PROMO_CARD) type.labelBn else "" }
                val headline = (obj["headline"] as? String)?.trim().orEmpty().take(140)
                val subtitle = (obj["subtitle"] as? String)?.trim().orEmpty().take(180)
                val description = (obj["description"] as? String)?.trim().orEmpty().take(300)
                val badgeText = (obj["badgeText"] as? String)?.trim().orEmpty().take(40)
                val ctaText = (obj["ctaText"] as? String)?.trim().orEmpty().take(30)
                val accentHex = sanitizeHexColor((obj["accentHex"] as? String).orEmpty(), "#15803D")
                val actionType = SduiActionType.fromRaw((obj["actionType"] as? String).orEmpty())
                val actionTarget = (obj["actionTarget"] as? String)?.trim().orEmpty().take(128)

                if (type == SduiSectionType.PROMO_CARD && title.isBlank() && subtitle.isBlank() && headline.isBlank()) {
                    return@mapIndexedNotNull null
                }

                SduiSection(
                    id = id,
                    type = type,
                    visible = visible,
                    title = title,
                    headline = headline,
                    subtitle = subtitle,
                    description = description,
                    badgeText = badgeText,
                    ctaText = ctaText,
                    accentHex = accentHex,
                    actionType = actionType,
                    actionTarget = actionTarget
                )
            }
            if (parsed.isEmpty()) return defaultLayout()

            // Append newly introduced built-in section types if missing from legacy saved JSON
            val merged = parsed.toMutableList()
            val presentTypes = parsed.map { it.type }.toSet()
            defaultLayout().forEach { def ->
                if (def.type != SduiSectionType.PROMO_CARD && def.type !in presentTypes) {
                    val insertIdx = when (def.type) {
                        SduiSectionType.PERSONALIZED_FOR_YOU -> {
                            val offerIdx = merged.indexOfFirst { it.type == SduiSectionType.OFFER_BANNERS }
                            if (offerIdx >= 0) offerIdx + 1 else merged.size
                        }
                        else -> merged.size
                    }
                    merged.add(insertIdx, def)
                }
            }
            merged
        }.getOrElse { defaultLayout() }
    }

    fun isValidLayoutJson(rawJson: String): Boolean {
        val trimmed = rawJson.trim()
        if (trimmed.isEmpty()) return true
        return runCatching {
            val parsedRoot = SimpleJsonParser(trimmed).parseValue()
            val array = when (parsedRoot) {
                is List<*> -> parsedRoot
                is Map<*, *> -> parsedRoot["sections"] as? List<*>
                else -> null
            } ?: return false
            array.any { item ->
                val obj = item as? Map<*, *> ?: return@any false
                SduiSectionType.fromRaw((obj["type"] as? String).orEmpty()) != null
            }
        }.getOrDefault(false)
    }

    fun toJson(sections: List<SduiSection>): String {
        val list = if (sections.isEmpty()) defaultLayout() else sections
        return buildString {
            append("[")
            list.forEachIndexed { idx, sec ->
                if (idx > 0) append(",")
                append("{")
                append("\"id\":\"").append(escapeJson(sec.id)).append("\",")
                append("\"type\":\"").append(sec.type.name).append("\",")
                append("\"visible\":").append(sec.visible)
                if (sec.title.isNotBlank()) {
                    append(",\"title\":\"").append(escapeJson(sec.title.take(90))).append("\"")
                }
                if (sec.headline.isNotBlank()) {
                    append(",\"headline\":\"").append(escapeJson(sec.headline.take(140))).append("\"")
                }
                if (sec.subtitle.isNotBlank()) {
                    append(",\"subtitle\":\"").append(escapeJson(sec.subtitle.take(180))).append("\"")
                }
                if (sec.description.isNotBlank()) {
                    append(",\"description\":\"").append(escapeJson(sec.description.take(300))).append("\"")
                }
                if (sec.badgeText.isNotBlank()) {
                    append(",\"badgeText\":\"").append(escapeJson(sec.badgeText.take(40))).append("\"")
                }
                if (sec.ctaText.isNotBlank()) {
                    append(",\"ctaText\":\"").append(escapeJson(sec.ctaText.take(30))).append("\"")
                }
                if (sec.type == SduiSectionType.PROMO_CARD || sec.actionType != SduiActionType.NONE) {
                    append(",\"accentHex\":\"").append(escapeJson(sanitizeHexColor(sec.accentHex, "#15803D"))).append("\"")
                    append(",\"actionType\":\"").append(sec.actionType.name).append("\"")
                    if (sec.actionTarget.isNotBlank()) {
                        append(",\"actionTarget\":\"").append(escapeJson(sec.actionTarget.take(128))).append("\"")
                    }
                }
                append("}")
            }
            append("]")
        }
    }

    fun escapeJsonPublic(value: String): String = escapeJson(value)

    private fun escapeJson(value: String): String = buildString(value.length + 8) {
        for (ch in value) {
            when (ch) {
                '\\' -> append("\\\\")
                '"' -> append("\\\"")
                '\n' -> append("\\n")
                '\r' -> append("\\r")
                '\t' -> append("\\t")
                else -> append(ch)
            }
        }
    }
}

private class SimpleJsonParser(private val src: String) {
    private var pos = 0

    fun parseValue(): Any? {
        skipWhitespace()
        if (pos >= src.length) throw IllegalArgumentException("Unexpected end of JSON")
        return when (val c = src[pos]) {
            '{' -> parseObject()
            '[' -> parseArray()
            '"' -> parseString()
            't', 'f' -> parseBoolean()
            'n' -> parseNull()
            '-', in '0'..'9' -> parseNumber()
            else -> throw IllegalArgumentException("Unexpected char '$c' at $pos")
        }
    }

    private fun parseObject(): Map<String, Any?> {
        expect('{')
        skipWhitespace()
        val map = linkedMapOf<String, Any?>()
        if (peek('}')) {
            pos++
            return map
        }
        while (true) {
            skipWhitespace()
            val key = parseString()
            skipWhitespace()
            expect(':')
            val value = parseValue()
            map[key] = value
            skipWhitespace()
            when {
                peek(',') -> pos++
                peek('}') -> {
                    pos++
                    return map
                }
                else -> throw IllegalArgumentException("Expected ',' or '}' at $pos")
            }
        }
    }

    private fun parseArray(): List<Any?> {
        expect('[')
        skipWhitespace()
        val list = mutableListOf<Any?>()
        if (peek(']')) {
            pos++
            return list
        }
        while (true) {
            list.add(parseValue())
            skipWhitespace()
            when {
                peek(',') -> pos++
                peek(']') -> {
                    pos++
                    return list
                }
                else -> throw IllegalArgumentException("Expected ',' or ']' at $pos")
            }
        }
    }

    private fun parseString(): String {
        expect('"')
        val sb = StringBuilder()
        while (pos < src.length) {
            val ch = src[pos++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (pos >= src.length) throw IllegalArgumentException("Unterminated escape")
                    when (val esc = src[pos++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (pos + 4 > src.length) throw IllegalArgumentException("Invalid unicode escape")
                            val hex = src.substring(pos, pos + 4)
                            sb.append(hex.toInt(16).toChar())
                            pos += 4
                        }
                        else -> throw IllegalArgumentException("Invalid escape \\$esc")
                    }
                }
                else -> sb.append(ch)
            }
        }
        throw IllegalArgumentException("Unterminated string")
    }

    private fun parseBoolean(): Boolean {
        return if (src.startsWith("true", pos)) {
            pos += 4
            true
        } else if (src.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            throw IllegalArgumentException("Invalid boolean at $pos")
        }
    }

    private fun parseNull(): Any? {
        if (src.startsWith("null", pos)) {
            pos += 4
            return null
        }
        throw IllegalArgumentException("Invalid null at $pos")
    }

    private fun parseNumber(): Number {
        val start = pos
        if (peek('-')) pos++
        while (pos < src.length && src[pos].isDigit()) pos++
        var isDouble = false
        if (peek('.')) {
            isDouble = true
            pos++
            while (pos < src.length && src[pos].isDigit()) pos++
        }
        if (pos < src.length && (src[pos] == 'e' || src[pos] == 'E')) {
            isDouble = true
            pos++
            if (pos < src.length && (src[pos] == '+' || src[pos] == '-')) pos++
            while (pos < src.length && src[pos].isDigit()) pos++
        }
        val raw = src.substring(start, pos)
        return if (isDouble) raw.toDouble() else raw.toLong()
    }

    private fun skipWhitespace() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }

    private fun peek(expected: Char): Boolean = pos < src.length && src[pos] == expected

    private fun expect(expected: Char) {
        if (pos >= src.length || src[pos] != expected) {
            throw IllegalArgumentException("Expected '$expected' at $pos")
        }
        pos++
    }
}
