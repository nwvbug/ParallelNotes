package com.nvemuri.parallelnotes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nvemuri.parallelnotes.utils.cycleHeading
import com.nvemuri.parallelnotes.utils.indentLines
import com.nvemuri.parallelnotes.utils.toggleBulletList
import com.nvemuri.parallelnotes.utils.toggleInlineMarker
import com.nvemuri.parallelnotes.utils.toggleNumberedList
import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownFormattingTest {

    /** Builds a value from text with "|" as the cursor, or "[" … "]" as a selection. */
    private fun v(spec: String): TextFieldValue {
        val caret = spec.indexOf('|')
        if (caret >= 0) return TextFieldValue(spec.removeRange(caret, caret + 1), TextRange(caret))
        val s = spec.indexOf('[')
        val e = spec.indexOf(']') - 1
        return TextFieldValue(spec.replace("[", "").replace("]", ""), TextRange(s, e))
    }

    /** Renders a value back into the same notation, for readable assertions. */
    private fun r(value: TextFieldValue): String {
        val t = value.text
        val sel = value.selection
        return if (sel.collapsed) t.substring(0, sel.start) + "|" + t.substring(sel.start)
        else t.substring(0, sel.min) + "[" + t.substring(sel.min, sel.max) + "]" + t.substring(sel.max)
    }

    @Test fun boldInsertsPairAtCursor() = assertEquals("a **|**b", r(toggleInlineMarker(v("a |b"), "**")))
    @Test fun boldWrapsSelection() = assertEquals("a **[word]** b", r(toggleInlineMarker(v("a [word] b"), "**")))
    @Test fun boldUnwrapsSelection() = assertEquals("a [word] b", r(toggleInlineMarker(v("a **[word]** b"), "**")))
    @Test fun boldUnwrapsWhenMarkersSelected() = assertEquals("a [word] b", r(toggleInlineMarker(v("a [**word**] b"), "**")))
    @Test fun boldRemovesEmptyPair() = assertEquals("a |b", r(toggleInlineMarker(v("a **|**b"), "**")))
    @Test fun boldStepsOutOfClosingMarker() = assertEquals("**bold**|", r(toggleInlineMarker(v("**bold|**"), "**")))

    @Test fun italicWrapsSelection() = assertEquals("*[x]*", r(toggleInlineMarker(v("[x]"), "*")))
    @Test fun italicInsideBoldWraps() = assertEquals("***[x]***", r(toggleInlineMarker(v("**[x]**"), "*")))
    @Test fun italicUnwrapsBoldItalicToBold() = assertEquals("**[x]**", r(toggleInlineMarker(v("***[x]***"), "*")))
    @Test fun boldUnwrapsBoldItalicToItalic() = assertEquals("*[x]*", r(toggleInlineMarker(v("***[x]***"), "**")))
    @Test fun italicStepsOut() = assertEquals("*ital*|", r(toggleInlineMarker(v("*ital|*"), "*")))
    @Test fun italicDoesNotStepOutOfBold() = assertEquals("**bold*|***", r(toggleInlineMarker(v("**bold|**"), "*")))

    @Test fun codeAndStrike() {
        assertEquals("`[x]`", r(toggleInlineMarker(v("[x]"), "`")))
        assertEquals("~~[x]~~", r(toggleInlineMarker(v("[x]"), "~~")))
    }

    @Test fun headingCycles() {
        var value = v("Title|")
        val seen = mutableListOf<String>()
        repeat(4) { value = cycleHeading(value); seen += r(value) }
        assertEquals(listOf("# Title|", "## Title|", "### Title|", "Title|"), seen)
    }

    @Test fun headingOnlyTouchesCursorLine() =
        assertEquals("a\n# b|\nc", r(cycleHeading(v("a\nb|\nc"))))

    @Test fun bulletToggles() {
        assertEquals("- item|", r(toggleBulletList(v("item|"))))
        assertEquals("item|", r(toggleBulletList(v("- item|"))))
    }

    @Test fun bulletKeepsIndentAndConvertsNumbered() =
        assertEquals("  - x|", r(toggleBulletList(v("  1. x|"))))

    @Test fun bulletOnMultiLineSelection() =
        assertEquals("- [a\n- b]", r(toggleBulletList(v("[a\nb]"))))

    @Test fun bulletOnEmptyLine() = assertEquals("- |", r(toggleBulletList(v("|"))))

    @Test fun numberedNumbersInOrder() =
        assertEquals("1. [a\n2. b\n3. c]", r(toggleNumberedList(v("[a\nb\nc]"))))

    @Test fun indentAndOutdent() {
        assertEquals("  - a|", r(indentLines(v("- a|"), outdent = false)))
        assertEquals("- a|", r(indentLines(v("  - a|"), outdent = true)))
        assertEquals("a|", r(indentLines(v("a|"), outdent = true)))
    }

    @Test fun indentMultipleLines() =
        assertEquals("x\n  [a\n  b]", r(indentLines(v("x\n[a\nb]"), outdent = false)))
}
