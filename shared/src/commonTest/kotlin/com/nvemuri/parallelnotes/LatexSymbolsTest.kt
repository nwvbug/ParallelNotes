package com.nvemuri.parallelnotes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nvemuri.parallelnotes.utils.MarkdownVisualTransformation
import com.nvemuri.parallelnotes.utils.acceptLatexSuggestion
import com.nvemuri.parallelnotes.utils.handleMarkdownTextEdit
import com.nvemuri.parallelnotes.utils.latexSuggestion
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import kotlin.test.assertNull
import kotlin.test.assertEquals
import kotlin.test.Test

class LatexSymbolsTest {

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
    @Test fun unknownLeftAlone() = assertEquals("\\foo ^", type("\\foo^", ' '))
    @Test fun escapedLeftAlone() = assertEquals("\\\\alpha ^", type("\\\\alpha^", ' '))
    @Test fun enterInListStillContinues() = assertEquals("- θ\n- ^", type("- \\theta^", '\n'))
    @Test fun midTextReplacement() = assertEquals("a β ^b", type("a \\beta^b", ' '))

    private fun at(spec: String): TextFieldValue {
        val c = spec.indexOf('^')
        return TextFieldValue(spec.removeRange(c, c + 1), TextRange(c))
    }

    @Test fun mathSymbols() {
        assertEquals("∞ ^", type("\\infty^", ' '))
        assertEquals("a ≤^", type("a \\leq^", ' ').let { it.replace(" ^", "^") })
        assertEquals("x→^", type("x\\to^", ' ').replace(" ^", "^"))
        assertEquals("ℝ ^", type("\\R^", ' '))
    }

    @Test fun suggestsRestOfName() {
        val s = latexSuggestion(at("\\inf^"))!!
        assertEquals("infty", s.name)
        assertEquals("ty ∞", s.ghost)
    }

    @Test fun exactMatchWinsOverLongerNames() = assertEquals("in", latexSuggestion(at("x \\in^"))!!.name)
    @Test fun firstListedWins() = assertEquals("alpha", latexSuggestion(at("\\a^"))!!.name)
    @Test fun capitalsMatchCaseSensitively() = assertEquals("Delta", latexSuggestion(at("\\D^"))!!.name)
    @Test fun noSuggestionMidWord() = assertNull(latexSuggestion(at("\\in^f")))
    @Test fun noSuggestionForBareBackslash() = assertNull(latexSuggestion(at("\\^")))
    @Test fun noSuggestionWhenEscaped() = assertNull(latexSuggestion(at("\\\\in^")))
    @Test fun noSuggestionForUnknownPrefix() = assertNull(latexSuggestion(at("\\qqq^")))

    @Test fun tabAcceptsSuggestion() {
        val out = acceptLatexSuggestion(at("a \\inf^ b"))!!
        assertEquals("a ∞ b", out.text)
        assertEquals(TextRange(3), out.selection)
    }

    @Test fun ghostDrawnAfterCursorWithShiftedMapping() {
        val v = at("x \\inf^ y")
        val t = MarkdownVisualTransformation(FontFamily.Monospace, latexSuggestion(v)).filter(AnnotatedString(v.text))
        assertEquals("x \\infty ∞ y", t.text.text)
        // Cursor at 6; the ghost "ty ∞" is 4 chars.
        assertEquals(6, t.offsetMapping.originalToTransformed(6))
        assertEquals(11, t.offsetMapping.originalToTransformed(7))
        assertEquals(6, t.offsetMapping.transformedToOriginal(9))
        assertEquals(7, t.offsetMapping.transformedToOriginal(11))
    }

    @Test fun staleSuggestionIgnored() {
        val s = latexSuggestion(at("\\inf^"))
        val t = MarkdownVisualTransformation(FontFamily.Monospace, s).filter(AnnotatedString("hello"))
        assertEquals("hello", t.text.text)
    }
}
