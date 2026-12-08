package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * LaTeX-style Greek letters in text boxes: type `\alpha` and, as soon as the next character
 * that isn't a letter goes in (space, punctuation, Enter, a digit, `_`, `^`, another `\`), the
 * command turns into α. The box text stores the real Unicode letter, so it exports and
 * searches as plain text. `\\alpha` (an escaped backslash) is left alone.
 *
 * Capitals follow the lowercase name with an initial capital (`\Delta` → Δ), including the
 * ones LaTeX itself lacks (`\Alpha` → Α). `\epsilon` and `\phi` give the everyday ε and φ;
 * `\varepsilon` and `\varphi` give the other forms.
 */
internal val GREEK_LETTERS: Map<String, String> = buildMap {
    val names = listOf(
        "alpha" to "αΑ", "beta" to "βΒ", "gamma" to "γΓ", "delta" to "δΔ", "epsilon" to "εΕ",
        "zeta" to "ζΖ", "eta" to "ηΗ", "theta" to "θΘ", "iota" to "ιΙ", "kappa" to "κΚ",
        "lambda" to "λΛ", "mu" to "μΜ", "nu" to "νΝ", "xi" to "ξΞ", "omicron" to "οΟ",
        "pi" to "πΠ", "rho" to "ρΡ", "sigma" to "σΣ", "tau" to "τΤ", "upsilon" to "υΥ",
        "phi" to "φΦ", "chi" to "χΧ", "psi" to "ψΨ", "omega" to "ωΩ",
    )
    names.forEach { (name, pair) ->
        put(name, pair[0].toString())
        put(name.replaceFirstChar { it.uppercaseChar() }, pair[1].toString())
    }
    put("varepsilon", "ϵ")
    put("vartheta", "ϑ")
    put("varphi", "ϕ")
    put("varpi", "ϖ")
    put("varrho", "ϱ")
    put("varsigma", "ς")
    put("varkappa", "ϰ")
}

private val TRAILING_COMMAND = Regex("""\\([A-Za-z]+)$""")

/**
 * If [new] is [old] plus one typed non-letter that ends a known `\name`, returns both values
 * with the command swapped for its letter: the old one too, so later edit handling (list and
 * table Enter) still sees a single-character insertion. Null when there's nothing to replace.
 */
internal fun replaceGreekCommand(old: TextFieldValue, new: TextFieldValue): Pair<TextFieldValue, TextFieldValue>? {
    if (new.text.length != old.text.length + 1 || !new.selection.collapsed) return null
    val c = new.selection.start
    if (c < 1) return null
    val typed = new.text[c - 1]
    if (typed.isLetter()) return null
    // Exactly one character inserted, just before the cursor.
    if (new.text.substring(0, c - 1) + new.text.substring(c) != old.text) return null

    val before = new.text.substring(0, c - 1)
    val match = TRAILING_COMMAND.find(before) ?: return null
    val letter = GREEK_LETTERS[match.groupValues[1]] ?: return null
    val start = match.range.first
    // A backslash before ours escapes it: "\\alpha" is meant literally.
    if (start > 0 && before[start - 1] == '\\') return null

    val end = match.range.last + 1
    val shrink = (end - start) - letter.length
    val newText = new.text.substring(0, start) + letter + new.text.substring(end)
    val oldText = old.text.substring(0, start) + letter + old.text.substring(end)
    return TextFieldValue(oldText, TextRange(c - 1 - shrink)) to TextFieldValue(newText, TextRange(c - shrink))
}
