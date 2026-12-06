package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Markdown formatting actions for the text box toolbar. Each takes the editor's current
 * value (text + selection) and returns the new one, inserting or removing the Markdown
 * syntax itself — the box stays plain Markdown, exactly as if it had been typed.
 */

// ---- Inline markers: **bold**, *italic*, ~~strike~~, `code` ----

/**
 * Toggle an inline [marker] around the selection.
 *
 * - Selection already wrapped (markers just outside it, or included in it): unwrap.
 * - Otherwise: wrap it, keeping the same text selected.
 * - Collapsed cursor sitting between an empty pair: remove the pair.
 * - Collapsed cursor just before a closing marker: move past it.
 * - Collapsed cursor elsewhere: insert a pair and put the cursor between.
 */
fun toggleInlineMarker(value: TextFieldValue, marker: String): TextFieldValue {
    val text = value.text
    val s = value.selection.min
    val e = value.selection.max
    val m = marker.length
    val ch = marker[0]

    // Markers immediately outside the selection. Count the whole run of the marker char so
    // "*" can tell italic apart from the "**" of bold: an odd run on both sides means italic
    // is active (* or ***), and a run of at least two means bold/strike is.
    val runBefore = generateSequence(s - 1) { it - 1 }.takeWhile { it >= 0 && text[it] == ch }.count()
    val runAfter = generateSequence(e) { it + 1 }.takeWhile { it < text.length && text[it] == ch }.count()
    val run = minOf(runBefore, runAfter)
    val wrappedOutside = if (marker == "*") run % 2 == 1 else run >= m

    if (wrappedOutside) {
        val newText = text.substring(0, s - m) + text.substring(s, e) + text.substring(e + m)
        return TextFieldValue(newText, TextRange(s - m, e - m))
    }

    if (s < e) {
        val selected = text.substring(s, e)
        if (selected.length >= 2 * m && selected.startsWith(marker) && selected.endsWith(marker) &&
            (marker != "*" || !selected.startsWith("**") || selected.startsWith("***"))
        ) {
            val inner = selected.substring(m, selected.length - m)
            val newText = text.substring(0, s) + inner + text.substring(e)
            return TextFieldValue(newText, TextRange(s, s + inner.length))
        }
        val newText = text.substring(0, s) + marker + selected + marker + text.substring(e)
        return TextFieldValue(newText, TextRange(s + m, e + m))
    }

    // Cursor right before a closing marker (e.g. after typing inside **|**): step out past
    // it, so pressing the button again ends the formatting and typing carries on as plain.
    val lineStart = text.lastIndexOf('\n', s - 1) + 1
    val closesHere = if (marker == "*") runAfter % 2 == 1 else runAfter >= m
    if (closesHere && text.substring(lineStart, s).contains(marker)) {
        return TextFieldValue(text, TextRange(s + m))
    }

    val newText = text.substring(0, s) + marker + marker + text.substring(s)
    return TextFieldValue(newText, TextRange(s + m))
}

// ---- Line prefixes: headings, lists, indentation ----

private val HEADING_PREFIX = Regex("^(#{1,6})\\s+")
private val LIST_PREFIX = Regex("^([-*+]|\\d+\\.)\\s+")

/** Cycle the selected lines' heading level: none → # → ## → ### → none. */
fun cycleHeading(value: TextFieldValue): TextFieldValue {
    val (start, end) = lineSpan(value)
    val firstLine = value.text.substring(start, end).substringBefore('\n')
    val level = HEADING_PREFIX.find(firstLine)?.groupValues?.get(1)?.length ?: 0
    val next = if (level >= 3) 0 else level + 1
    val prefix = if (next == 0) "" else "#".repeat(next) + " "
    return transformLines(value) { _, line -> prefix + line.replaceFirst(HEADING_PREFIX, "") }
}

/** Toggle "- " bullets on the selected lines (converting numbered items). */
fun toggleBulletList(value: TextFieldValue): TextFieldValue {
    val allBulleted = selectedLines(value).all { Regex("^\\s*[-*+]\\s+").containsMatchIn(it) }
    return transformLines(value) { _, line ->
        val indent = line.takeWhile { it == ' ' }
        val body = line.substring(indent.length).replaceFirst(LIST_PREFIX, "")
        if (allBulleted) indent + body else "$indent- $body"
    }
}

/** Toggle "1. " numbering on the selected lines (converting bullets), numbered in order. */
fun toggleNumberedList(value: TextFieldValue): TextFieldValue {
    val allNumbered = selectedLines(value).all { Regex("^\\s*\\d+\\.\\s+").containsMatchIn(it) }
    return transformLines(value) { i, line ->
        val indent = line.takeWhile { it == ' ' }
        val body = line.substring(indent.length).replaceFirst(LIST_PREFIX, "")
        if (allNumbered) indent + body else "$indent${i + 1}. $body"
    }
}

/** Indent (or outdent) every selected line by two spaces — same step as the Tab key. */
fun indentLines(value: TextFieldValue, outdent: Boolean): TextFieldValue =
    transformLines(value) { _, line ->
        if (outdent) line.removePrefix(if (line.startsWith("  ")) "  " else " ") else "  $line"
    }

/** [start, end) of the full lines the selection touches (end excludes the final newline). */
private fun lineSpan(value: TextFieldValue): Pair<Int, Int> {
    val text = value.text
    val s = value.selection.min
    val e = value.selection.max
    val start = text.lastIndexOf('\n', s - 1).let { if (it == -1) 0 else it + 1 }
    val end = text.indexOf('\n', e).let { if (it == -1) text.length else it }
    return start to end
}

private fun selectedLines(value: TextFieldValue): List<String> {
    val (start, end) = lineSpan(value)
    return value.text.substring(start, end).split('\n')
}

/**
 * Rewrite each selected line with [f] (which only ever changes a line's prefix) and carry
 * the selection along: a position keeps its place in the line's body, shifting with the
 * prefix's change in length.
 */
private fun transformLines(value: TextFieldValue, f: (index: Int, line: String) -> String): TextFieldValue {
    val text = value.text
    val (start, end) = lineSpan(value)
    val oldLines = text.substring(start, end).split('\n')
    val newLines = oldLines.mapIndexed(f)

    fun map(pos: Int): Int {
        var oldLineStart = start
        var newLineStart = start
        for (i in oldLines.indices) {
            val oldLen = oldLines[i].length
            if (pos <= oldLineStart + oldLen) {
                val col = pos - oldLineStart
                val delta = newLines[i].length - oldLen
                return newLineStart + (col + delta).coerceIn(0, newLines[i].length)
            }
            oldLineStart += oldLen + 1
            newLineStart += newLines[i].length + 1
        }
        return pos - (end - start) + newLines.sumOf { it.length + 1 } - 1
    }

    val newText = text.substring(0, start) + newLines.joinToString("\n") + text.substring(end)
    val sel = value.selection
    return TextFieldValue(newText, TextRange(map(sel.start), map(sel.end)))
}
