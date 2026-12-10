package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * LaTeX-style symbols in text boxes: type `\alpha` (or `\infty`, `\leq`, ...) and, as soon as
 * the next character that isn't a letter goes in (space, punctuation, Enter, a digit, `_`,
 * `^`, another `\`), the command turns into α. The box text stores the real Unicode
 * character, so it exports and searches as plain text. `\\alpha` (an escaped backslash) is
 * left alone.
 *
 * While a command is being typed the editor shows a grey completion after the cursor (see
 * [latexSuggestion]); Tab accepts it ([acceptLatexSuggestion]).
 *
 * Greek capitals follow the lowercase name with an initial capital (`\Delta` → Δ), including
 * the ones LaTeX itself lacks (`\Alpha` → Α). `\epsilon` and `\phi` give the everyday ε and φ;
 * `\varepsilon` and `\varphi` give the other forms.
 *
 * Order matters: when several names complete what's been typed, the first one listed is
 * suggested. Greek comes first, then the most common math symbols.
 */
internal val LATEX_SYMBOLS: Map<String, String> = buildMap {
    val greek = listOf(
        "alpha" to "αΑ", "beta" to "βΒ", "gamma" to "γΓ", "delta" to "δΔ", "epsilon" to "εΕ",
        "zeta" to "ζΖ", "eta" to "ηΗ", "theta" to "θΘ", "iota" to "ιΙ", "kappa" to "κΚ",
        "lambda" to "λΛ", "mu" to "μΜ", "nu" to "νΝ", "xi" to "ξΞ", "omicron" to "οΟ",
        "pi" to "πΠ", "rho" to "ρΡ", "sigma" to "σΣ", "tau" to "τΤ", "upsilon" to "υΥ",
        "phi" to "φΦ", "chi" to "χΧ", "psi" to "ψΨ", "omega" to "ωΩ",
    )
    greek.forEach { (name, pair) -> put(name, pair[0].toString()) }
    greek.forEach { (name, pair) -> put(name.replaceFirstChar { it.uppercaseChar() }, pair[1].toString()) }
    listOf(
        "varepsilon" to "ϵ", "vartheta" to "ϑ", "varphi" to "ϕ", "varpi" to "ϖ",
        "varrho" to "ϱ", "varsigma" to "ς", "varkappa" to "ϰ",
        // Relations
        "leq" to "≤", "geq" to "≥", "neq" to "≠", "le" to "≤", "ge" to "≥", "ne" to "≠",
        "approx" to "≈", "equiv" to "≡", "sim" to "∼", "simeq" to "≃", "cong" to "≅",
        "propto" to "∝", "ll" to "≪", "gg" to "≫",
        // Arithmetic and operators
        "infty" to "∞", "pm" to "±", "mp" to "∓", "times" to "×", "div" to "÷", "cdot" to "·",
        "circ" to "∘", "ast" to "∗", "star" to "⋆", "bullet" to "•", "oplus" to "⊕", "otimes" to "⊗",
        "sqrt" to "√", "sum" to "∑", "prod" to "∏", "int" to "∫", "iint" to "∬", "oint" to "∮",
        "partial" to "∂", "nabla" to "∇", "degree" to "°", "prime" to "′",
        // Arrows
        "to" to "→", "rightarrow" to "→", "leftarrow" to "←", "gets" to "←",
        "leftrightarrow" to "↔", "uparrow" to "↑", "downarrow" to "↓", "mapsto" to "↦",
        "Rightarrow" to "⇒", "Leftarrow" to "⇐", "Leftrightarrow" to "⇔",
        "implies" to "⇒", "iff" to "⇔",
        // Logic and sets
        "forall" to "∀", "exists" to "∃", "nexists" to "∄", "neg" to "¬", "lnot" to "¬",
        "land" to "∧", "lor" to "∨", "wedge" to "∧", "vee" to "∨",
        "in" to "∈", "notin" to "∉", "ni" to "∋", "subset" to "⊂", "supset" to "⊃",
        "subseteq" to "⊆", "supseteq" to "⊇", "cup" to "∪", "cap" to "∩", "setminus" to "∖",
        "emptyset" to "∅", "varnothing" to "∅", "therefore" to "∴", "because" to "∵",
        "top" to "⊤", "bot" to "⊥", "vdash" to "⊢", "models" to "⊨",
        // Number sets (shorthands for \mathbb N etc.)
        "N" to "ℕ", "Z" to "ℤ", "Q" to "ℚ", "R" to "ℝ", "C" to "ℂ",
        // Geometry, dots, brackets, letters
        "perp" to "⊥", "parallel" to "∥", "angle" to "∠", "triangle" to "△",
        "ldots" to "…", "cdots" to "⋯", "vdots" to "⋮", "ddots" to "⋱", "dots" to "…",
        "langle" to "⟨", "rangle" to "⟩", "lfloor" to "⌊", "rfloor" to "⌋", "lceil" to "⌈", "rceil" to "⌉",
        "hbar" to "ℏ", "ell" to "ℓ", "Re" to "ℜ", "Im" to "ℑ", "aleph" to "ℵ",
        "dagger" to "†", "checkmark" to "✓",
    ).forEach { (name, symbol) -> put(name, symbol) }
}

private val TRAILING_COMMAND = Regex("""\\([A-Za-z]+)$""")

/** The `\name` ending at [end] in [text]: (start of the backslash, name), unless escaped. */
private fun commandBefore(text: String, end: Int): Pair<Int, String>? {
    val match = TRAILING_COMMAND.find(text.substring(0, end)) ?: return null
    val start = match.range.first
    // A backslash before ours escapes it: "\\alpha" is meant literally.
    if (start > 0 && text[start - 1] == '\\') return null
    return start to match.groupValues[1]
}

/**
 * If [new] is [old] plus one typed non-letter that ends a known `\name`, returns both values
 * with the command swapped for its symbol: the old one too, so later edit handling (list and
 * table Enter) still sees a single-character insertion. Null when there's nothing to replace.
 */
internal fun replaceLatexCommand(old: TextFieldValue, new: TextFieldValue): Pair<TextFieldValue, TextFieldValue>? {
    if (new.text.length != old.text.length + 1 || !new.selection.collapsed) return null
    val c = new.selection.start
    if (c < 1) return null
    if (new.text[c - 1].isLetter()) return null
    // Exactly one character inserted, just before the cursor.
    if (new.text.substring(0, c - 1) + new.text.substring(c) != old.text) return null

    val (start, name) = commandBefore(new.text, c - 1) ?: return null
    val symbol = LATEX_SYMBOLS[name] ?: return null
    val end = c - 1
    val shrink = (end - start) - symbol.length
    val newText = new.text.substring(0, start) + symbol + new.text.substring(end)
    val oldText = old.text.substring(0, start) + symbol + old.text.substring(end)
    return TextFieldValue(oldText, TextRange(c - 1 - shrink)) to TextFieldValue(newText, TextRange(c - shrink))
}

/**
 * A completion for the command being typed at the cursor. [position] is the cursor, [typed]
 * the letters after the backslash, [name] the suggested command and [symbol] what it makes.
 */
data class LatexSuggestion(val position: Int, val typed: String, val name: String, val symbol: String) {
    /** The grey text drawn after the cursor: the rest of the name, then the symbol. */
    val ghost: String get() = name.substring(typed.length) + " " + symbol
}

/**
 * What to suggest for the cursor in [value]: an exact match if there is one, otherwise the
 * first listed name that starts with what's been typed (case-sensitive). Null unless the
 * cursor sits right after `\letters` with no letter after it.
 */
fun latexSuggestion(value: TextFieldValue): LatexSuggestion? {
    if (!value.selection.collapsed) return null
    val c = value.selection.start
    val text = value.text
    if (c > text.length || (c < text.length && text[c].isLetter())) return null
    val (_, typed) = commandBefore(text, c) ?: return null
    LATEX_SYMBOLS[typed]?.let { return LatexSuggestion(c, typed, typed, it) }
    val name = LATEX_SYMBOLS.keys.firstOrNull { it.startsWith(typed) } ?: return null
    return LatexSuggestion(c, typed, name, LATEX_SYMBOLS.getValue(name))
}

/** Tab on a suggestion: replace the `\typed` command with the suggested symbol. */
fun acceptLatexSuggestion(value: TextFieldValue): TextFieldValue? {
    val s = latexSuggestion(value) ?: return null
    val start = s.position - s.typed.length - 1
    val text = value.text.substring(0, start) + s.symbol + value.text.substring(s.position)
    return TextFieldValue(text, TextRange(start + s.symbol.length))
}
