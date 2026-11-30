package com.example.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.em

/**
 * Parses the small markup used in product descriptions:
 * <b>...</b> or **...** for bold, <small>...</small> or [[...]] for smaller
 * text (~0.8x). Both conventions render the same way, so descriptions
 * written from either the app editor or the web editor display correctly.
 *
 * Any other tag (for example <i>, <br> or <p>) is stripped from the output.
 * Malformed markup never crashes: an unclosed tag styles text to the end,
 * a stray closing tag is ignored, and a '<' that does not start a tag is
 * kept as plain text.
 */
fun parseProductDescription(raw: String): AnnotatedString {
    if (raw.isEmpty()) return AnnotatedString("")
    // Normalise the markdown-style markers to the tag form first.
    val normalised = raw
        .replace(Regex("\\*\\*(.+?)\\*\\*"), "<b>$1</b>")
        .replace(Regex("\\[\\[(.+?)\\]\\]"), "<small>$1</small>")
    val tagRegex = Regex("<(/?)([A-Za-z]+)[^>]*>")
    var boldDepth = 0
    var smallDepth = 0
    return buildAnnotatedString {
        var pos = 0
        for (match in tagRegex.findAll(normalised)) {
            if (match.range.first > pos) {
                appendStyled(normalised.substring(pos, match.range.first), boldDepth > 0, smallDepth > 0)
            }
            val closing = match.groupValues[1] == "/"
            when (match.groupValues[2].lowercase()) {
                "b" -> boldDepth = if (closing) (boldDepth - 1).coerceAtLeast(0) else boldDepth + 1
                "small" -> smallDepth = if (closing) (smallDepth - 1).coerceAtLeast(0) else smallDepth + 1
                // Any other tag: stripped, no style change.
            }
            pos = match.range.last + 1
        }
        if (pos < normalised.length) {
            appendStyled(normalised.substring(pos), boldDepth > 0, smallDepth > 0)
        }
    }
}

private fun AnnotatedString.Builder.appendStyled(text: String, bold: Boolean, small: Boolean) {
    if (text.isEmpty()) return
    if (!bold && !small) {
        append(text)
        return
    }
    val style = SpanStyle(
        fontWeight = if (bold) FontWeight.Bold else null,
        fontSize = if (small) 0.8.em else TextUnit.Unspecified
    )
    withStyle(style) { append(text) }
}
