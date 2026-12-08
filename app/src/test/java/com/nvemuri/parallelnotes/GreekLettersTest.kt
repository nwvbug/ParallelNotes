package com.nvemuri.parallelnotes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nvemuri.parallelnotes.utils.handleMarkdownTextEdit
import org.junit.Assert.assertEquals
import org.junit.Test

class GreekLettersTest {

    /** Type [ch] at "^" in [spec] and return the result with "^" marking the cursor. */
    private fun type(spec: String, ch: Char): String {
        val c = spec.indexOf('^')
        val text = spec.removeRange(c, c + 1)
        val old = TextFieldValue(text, TextRange(c))
        val new = TextFieldValue(text.substring(0, c) + ch + text.substring(c), TextRange(c + 1))
        val out = handleMarkdownTextEdit(old, new)
        return out.text.substring(0, out.selection.start) + "^" + out.text.substring(out.selection.start)
    }

    @Test fun spaceFinishesLowercase() = assertEquals("α ^", type("\\alpha^", ' '))
    @Test fun capitalName() = assertEquals("Δ ^", type("\\Delta^", ' '))
    @Test fun capitalLatexLacks() = assertEquals("Α ^", type("\\Alpha^", ' '))
    @Test fun punctuationFinishes() = assertEquals("x = π)^ more", type("x = \\pi^ more", ')'))
    @Test fun subscriptFinishes() = assertEquals("σ_^", type("\\sigma^", '_'))
    @Test fun backslashChains() = assertEquals("α\\^", type("\\alpha^", '\\'))
    @Test fun varForms() = assertEquals("ϕ ^", type("\\varphi^", ' '))
    @Test fun letterKeepsTyping() = assertEquals("\\alphab^", type("\\alpha^", 'b'))
    @Test fun unknownLeftAlone() = assertEquals("\\frac ^", type("\\frac^", ' '))
    @Test fun escapedLeftAlone() = assertEquals("\\\\alpha ^", type("\\\\alpha^", ' '))
    @Test fun enterInListStillContinues() = assertEquals("- θ\n- ^", type("- \\theta^", '\n'))
    @Test fun midTextReplacement() = assertEquals("a β ^b", type("a \\beta^b", ' '))
}
