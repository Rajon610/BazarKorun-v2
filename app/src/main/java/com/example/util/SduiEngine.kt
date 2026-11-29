package com.example.util

import com.example.data.model.sanitizeHexColor

enum class SduiSectionType(val labelBn: String, val supportsToggle: Boolean = true) {
    UPDATE_BANNER("অ্যাপ আপডেট ব্যানার"),
    SHOP_STATUS("দোকান খোলা/বন্ধ বার্তা"),
    OFFER_BANNERS("হোম অফার ব্যানার স্লাইড"),
    CATEGORIES("ক্যাটাগরি ফিল্টার চিপ"),
    NOTICE_BANNER("মাঝখানের নোটিশ বাটন"),
    PRODUCTS_HEADER("সবজির উপরের শিরোনাম ও ডেলিভারি ব্যাজ"),
    PRODUCTS_GRID("সবজির গ্রিড তালিকা"),
    APP_REVIEWS("গ্রাহকের অ্যাপ রিভিউ সেকশন"),
    PROMO_CARD("কাস্টম SDUI প্রোমো/অফার কার্ড");

    companion object {
        fun fromRaw(raw: String): SduiSectionType? =
            entries.firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) }
    }
}

enum class SduiActionType(val labelBn: String) {
    NONE("শুধু কার্ড দেখাবে"),
    FILTER_CATEGORY("নির্দিষ্ট ক্যাটাগরি ফিল্টার করবে"),
    OPEN_PRODUCT("নির্দিষ্ট সবজি খুলবে"),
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
    val subtitle: String = "",
    val badgeText: String = "",
    val ctaText: String = "",
    val accentHex: String = "#15803D",
    val actionType: SduiActionType = SduiActionType.NONE,
    val actionTarget: String = ""
)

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
            title = "অফার ব্যানার স্লাইডশো"
        ),
        SduiSection(
            id = "sec_categories",
            type = SduiSectionType.CATEGORIES,
            visible = true,
            title = "ক্যাটাগরি ফিল্টার বাটন"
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
            title = "সবজির শিরোনাম ও ডেলিভারি নিয়ম"
        ),
        SduiSection(
            id = "sec_products_grid",
            type = SduiSectionType.PRODUCTS_GRID,
            visible = true,
            title = "সবজির মূল গ্রিড তালিকা"
        ),
        SduiSection(
            id = "sec_app_reviews",
            type = SduiSectionType.APP_REVIEWS,
            visible = true,
            title = "বাজার করুন অ্যাপ রিভিউ"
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

            val sections = array.mapIndexedNotNull { index, item ->
                val obj = item as? Map<*, *> ?: return@mapIndexedNotNull null
                val rawType = (obj["type"] as? String).orEmpty()
                val type = SduiSectionType.fromRaw(rawType) ?: return@mapIndexedNotNull null
                val id = (obj["id"] as? String)?.trim().orEmpty()
                    .ifEmpty { "sec_${type.name.lowercase()}_$index" }
                val visible = (obj["visible"] as? Boolean) ?: true
                val title = (obj["title"] as? String)?.trim().orEmpty().take(90)
                    .ifEmpty { if (type != SduiSectionType.PROMO_CARD) type.labelBn else "" }
                val subtitle = (obj["subtitle"] as? String)?.trim().orEmpty().take(180)
                val badgeText = (obj["badgeText"] as? String)?.trim().orEmpty().take(40)
                val ctaText = (obj["ctaText"] as? String)?.trim().orEmpty().take(30)
                val accentHex = sanitizeHexColor((obj["accentHex"] as? String).orEmpty(), "#15803D")
                val actionType = SduiActionType.fromRaw((obj["actionType"] as? String).orEmpty())
                val actionTarget = (obj["actionTarget"] as? String)?.trim().orEmpty().take(128)

                if (type == SduiSectionType.PROMO_CARD && title.isBlank() && subtitle.isBlank()) {
                    return@mapIndexedNotNull null
                }

                SduiSection(
                    id = id,
                    type = type,
                    visible = visible,
                    title = title,
                    subtitle = subtitle,
                    badgeText = badgeText,
                    ctaText = ctaText,
                    accentHex = accentHex,
                    actionType = actionType,
                    actionTarget = actionTarget
                )
            }
            if (sections.isEmpty()) defaultLayout() else sections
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
                if (sec.type == SduiSectionType.PROMO_CARD) {
                    if (sec.subtitle.isNotBlank()) {
                        append(",\"subtitle\":\"").append(escapeJson(sec.subtitle.take(180))).append("\"")
                    }
                    if (sec.badgeText.isNotBlank()) {
                        append(",\"badgeText\":\"").append(escapeJson(sec.badgeText.take(40))).append("\"")
                    }
                    if (sec.ctaText.isNotBlank()) {
                        append(",\"ctaText\":\"").append(escapeJson(sec.ctaText.take(30))).append("\"")
                    }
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
