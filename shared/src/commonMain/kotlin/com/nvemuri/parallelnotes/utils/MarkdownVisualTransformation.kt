package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ParagraphStyle
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextIndent
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import org.jetbrains.compose.resources.Font
import com.nvemuri.parallelnotes.resources.Res
import com.nvemuri.parallelnotes.resources.jetbrains_mono_bold
import com.nvemuri.parallelnotes.resources.jetbrains_mono_bold_italic
import com.nvemuri.parallelnotes.resources.jetbrains_mono_italic
import com.nvemuri.parallelnotes.resources.jetbrains_mono_regular

private val BASE_FONT_SIZE = 32.sp

// Heading multipliers matching the usual markdown defaults.
private val HEADING_MULTIPLIERS = floatArrayOf(2.0f, 1.5f, 1.17f, 1.0f, 0.83f, 0.67f)

// Markers (#, **, *, `, ~~) stay visible but are de-emphasized so they read as controls.
private val MARKER_COLOR = Color(0xFFB0B0B0)

// Bullet glyphs per nesting depth, mirroring the rendered list style.
private val BULLET_GLYPHS = charArrayOf('•', '◦', '▪') // • ◦ ▪

/**
 * Bundled monospace font for tables (JetBrains Mono NL, SIL OFL 1.1). The system "monospace"
 * family can't be trusted: some OEMs (OnePlus, at least) map it to their proportional UI
 * font, and then padded table cells stop lining up.
 *
 * Compose resources only load fonts inside composition, so this is a composable: get it once
 * in the screen and pass it to [buildMarkdownAnnotatedString] / [MarkdownVisualTransformation].
 */
@Composable
fun tableMonospace(): FontFamily {
    val regular = Font(Res.font.jetbrains_mono_regular, FontWeight.Normal, FontStyle.Normal)
    val bold = Font(Res.font.jetbrains_mono_bold, FontWeight.Bold, FontStyle.Normal)
    val italic = Font(Res.font.jetbrains_mono_italic, FontWeight.Normal, FontStyle.Italic)
    val boldItalic = Font(Res.font.jetbrains_mono_bold_italic, FontWeight.Bold, FontStyle.Italic)
    // One instance across recompositions, so the editor's transformation compares equal.
    return remember(regular, bold, italic, boldItalic) { FontFamily(regular, bold, italic, boldItalic) }
}

private const val INDENT_BASE_SP = 12f
private const val INDENT_PER_LEVEL_SP = 24f

/**
 * The single source of truth for how markdown looks in this app.
 *
 * Both the editor (via [MarkdownVisualTransformation]) and the idle/rendered text element
 * draw this exact AnnotatedString, so the box looks identical whether or not it is being
 * edited — and, because the glyphs are the same, so does its measured height.
 *
 * Offsets are preserved 1:1 with [raw]: markers stay in the string (dimmed) and list
 * markers are swapped char-for-char, which is what lets the editor use an identity
 * offset mapping.
 */
fun buildMarkdownAnnotatedString(raw: String, tableFont: FontFamily): AnnotatedString {
    // Build the displayed string by swapping leading list markers for bullet glyphs.
    // Each swap is a single char for a single char, so length is preserved and the
    // identity offset mapping stays valid (no cursor remapping needed).
    val displayChars = raw.toCharArray()
    val bulletLineRegex = Regex("^(\\s*)([-*+])(\\s)", RegexOption.MULTILINE)
    bulletLineRegex.findAll(raw).forEach { match ->
        val leadingSpaces = match.groupValues[1].length
        val markerIndex = match.range.first + leadingSpaces
        val depth = leadingSpaces / 2
        displayChars[markerIndex] = BULLET_GLYPHS[depth.coerceIn(0, BULLET_GLYPHS.size - 1)]
    }

    val builder = AnnotatedString.Builder(String(displayChars))

    // Bold: **text**
    Regex("\\*\\*(.*?)\\*\\*").findAll(raw).forEach { match ->
        builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
        // Dim the surrounding ** markers.
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.first, match.range.first + 2)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.last - 1, match.range.last + 1)
    }

    // Italic: *text* (avoid matching **)
    Regex("(?<!\\*)\\*(?!\\*)(.*?)(?<!\\*)\\*(?!\\*)").findAll(raw).forEach { match ->
        builder.addStyle(SpanStyle(fontStyle = FontStyle.Italic), match.range.first, match.range.last + 1)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.first, match.range.first + 1)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.last, match.range.last + 1)
    }

    // Strikethrough: ~~text~~
    Regex("~~(.*?)~~").findAll(raw).forEach { match ->
        builder.addStyle(SpanStyle(textDecoration = TextDecoration.LineThrough), match.range.first, match.range.last + 1)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.first, match.range.first + 2)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.last - 1, match.range.last + 1)
    }

    // Headers: # Header
    Regex("^(#{1,6})\\s+(.*)", RegexOption.MULTILINE).findAll(raw).forEach { match ->
        val level = match.groupValues[1].length
        val size = BASE_FONT_SIZE * HEADING_MULTIPLIERS[level - 1]
        builder.addStyle(SpanStyle(fontSize = size, fontWeight = FontWeight.Bold), match.range.first, match.range.last + 1)
        // Dim and shrink the "# " prefix so it recedes behind the header text.
        val contentStart = match.groups[2]?.range?.first ?: (match.range.first + level)
        builder.addStyle(
            SpanStyle(color = MARKER_COLOR, fontSize = BASE_FONT_SIZE, fontWeight = FontWeight.Normal),
            match.range.first,
            contentStart
        )
    }

    // Tables: monospace so padded cells line up, pipes and the separator row dimmed, header
    // row bold. Bold doesn't change a monospace glyph's width, so alignment holds.
    val tableLines = Regex("^\\s*\\|.*$", RegexOption.MULTILINE).findAll(raw).toList()
    tableLines.forEachIndexed { i, match ->
        val start = match.range.first
        val end = match.range.last + 1
        builder.addStyle(SpanStyle(fontFamily = tableFont), start, end)
        val isSeparator = Regex("^\\s*\\|(\\s*:?-+:?\\s*\\|)+\\s*$").matches(match.value)
        if (isSeparator) {
            builder.addStyle(SpanStyle(color = MARKER_COLOR), start, end)
        } else {
            // A header is a row directly followed by the separator line.
            val next = tableLines.getOrNull(i + 1)
            val nextIsSeparator = next != null && next.range.first == end + 1 &&
                Regex("^\\s*\\|(\\s*:?-+:?\\s*\\|)+\\s*$").matches(next.value)
            if (nextIsSeparator) builder.addStyle(SpanStyle(fontWeight = FontWeight.Bold), start, end)
            match.value.forEachIndexed { j, c ->
                if (c == '|') builder.addStyle(SpanStyle(color = MARKER_COLOR), start + j, start + j + 1)
            }
        }
    }

    // Inline code: `code`
    Regex("`(.*?)`").findAll(raw).forEach { match ->
        builder.addStyle(
            SpanStyle(background = Color.LightGray.copy(alpha = 0.5f), color = Color.DarkGray),
            match.range.first,
            match.range.last + 1
        )
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.first, match.range.first + 1)
        builder.addStyle(SpanStyle(color = MARKER_COLOR), match.range.last, match.range.last + 1)
    }

    // Nested-bullet indentation: a per-line ParagraphStyle that steps in with depth,
    // amplifying the otherwise tiny 2-space indent so it reads like the rendered list.
    // Ranges are aligned to line boundaries (and disjoint) to avoid overlapping
    // ParagraphStyle errors.
    bulletLineRegex.findAll(raw).forEach { match ->
        val depth = match.groupValues[1].length / 2
        val lineStart = match.range.first
        val newlineIdx = raw.indexOf('\n', startIndex = lineStart)
        val lineEnd = if (newlineIdx == -1) raw.length else newlineIdx + 1
        val indent = (INDENT_BASE_SP + depth * INDENT_PER_LEVEL_SP).sp
        builder.addStyle(
            ParagraphStyle(
                textIndent = TextIndent(firstLine = indent, restLine = indent),
                // Drop per-paragraph font padding; otherwise each bullet line adds
                // top+bottom padding and the list spreads out vertically vs. the rendered view.
                platformStyle = noFontPadding
            ),
            lineStart,
            lineEnd
        )
    }

    return builder.toAnnotatedString()
}

/**
 * The editor's styling. With a [suggestion], its grey ghost text is drawn after the cursor;
 * that's the one case where the mapping isn't the identity: offsets after the cursor shift by
 * the ghost's length, and every offset inside the ghost maps back to the cursor.
 */
data class MarkdownVisualTransformation(
    val tableFont: FontFamily,
    val suggestion: LatexSuggestion? = null,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val s = suggestion
        // The suggestion is computed from the same value, but check it still fits this text.
        val fits = s != null && s.position <= raw.length &&
            raw.regionMatches(s.position - s.typed.length - 1, "\\" + s.typed, 0, s.typed.length + 1)
        if (!fits) return TransformedText(buildMarkdownAnnotatedString(raw, tableFont), OffsetMapping.Identity)

        val pos = s!!.position
        val ghost = s.ghost
        // Styled with the ghost already in the string, so paragraph styles (list indents) cover
        // it as part of its line; then the ghost itself is greyed.
        val shown = buildMarkdownAnnotatedString(raw.substring(0, pos) + ghost + raw.substring(pos), tableFont)
        val styled = AnnotatedString.Builder(shown).apply {
            addStyle(SpanStyle(color = MARKER_COLOR, fontWeight = FontWeight.Normal), pos, pos + ghost.length)
        }.toAnnotatedString()
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = if (offset <= pos) offset else offset + ghost.length
            override fun transformedToOriginal(offset: Int) = when {
                offset <= pos -> offset
                offset <= pos + ghost.length -> pos
                else -> offset - ghost.length
            }
        }
        return TransformedText(styled, mapping)
    }
}

/** Per-paragraph style that turns off Android's extra font padding (null where there's none). */
internal expect val noFontPadding: androidx.compose.ui.text.PlatformParagraphStyle?
