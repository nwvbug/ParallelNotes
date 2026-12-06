package com.nvemuri.parallelnotes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nvemuri.parallelnotes.utils.handleMarkdownTextEdit
import org.junit.Assert.assertEquals
import org.junit.Test

class MarkdownListContinuationTest {

    /** Press Enter at "|" in [spec]; returns the result with "|" marking the cursor. */
    private fun enter(spec: String): String {
        val caret = spec.indexOf('|')
        val text = spec.removeRange(caret, caret + 1)
        val old = TextFieldValue(text, TextRange(caret))
        val typed = TextFieldValue(text.substring(0, caret) + "\n" + text.substring(caret), TextRange(caret + 1))
        val out = handleMarkdownTextEdit(old, typed)
        return out.text.substring(0, out.selection.start) + "|" + out.text.substring(out.selection.start)
    }

    @Test fun numberedIncrements() = assertEquals("1. a\n2. |", enter("1. a|"))
    @Test fun numberedFromLargerNumber() = assertEquals("9. a\n10. |", enter("9. a|"))
    @Test fun numberedKeepsIndent() = assertEquals("  3. a\n  4. |", enter("  3. a|"))
    @Test fun bulletRepeats() = assertEquals("- a\n- |", enter("- a|"))
    // Existing behaviour: the empty marker is cleared and the line break is kept.
    @Test fun emptyItemEndsList() = assertEquals("1. a\n\n|", enter("1. a\n2. |"))

    @Test fun insertingMidListRenumbersTheRest() =
        assertEquals("1. a\n2. |\n3. b\n4. c", enter("1. a|\n2. b\n3. c"))

    @Test fun renumberSkipsNestedItemsAndStopsAtBlankLine() =
        assertEquals(
            "1. a\n2. |\n  1. nested\n3. b\n\n1. other list",
            enter("1. a|\n  1. nested\n2. b\n\n1. other list")
        )

    @Test fun splittingAnItemMovesTheTailIntoTheNewItem() =
        assertEquals("1. ab\n2. |cd\n3. e", enter("1. ab|cd\n2. e"))
}
