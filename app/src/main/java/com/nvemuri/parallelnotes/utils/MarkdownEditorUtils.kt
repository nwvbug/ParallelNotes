package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

fun handleMarkdownTextEdit(typedOld: TextFieldValue, typedNew: TextFieldValue): TextFieldValue {
    // A finished \alpha (or \infty, ...) becomes its symbol first; the rest then sees the edit with it already swapped.
    val (oldValue, newValue) = replaceLatexCommand(typedOld, typedNew) ?: (typedOld to typedNew)
    // Check if exactly one character was added and it's a newline
    if (newValue.text.length - oldValue.text.length == 1) {
        val insertionPos = newValue.selection.start - 1
        if (insertionPos >= 0 && insertionPos < newValue.text.length && newValue.text[insertionPos] == '\n') {
            
            val textBeforeNewline = newValue.text.substring(0, insertionPos)
            val lastLineStart = textBeforeNewline.lastIndexOf('\n').let { if (it == -1) 0 else it + 1 }
            val lastLine = textBeforeNewline.substring(lastLineStart)

            // Enter on a table row adds a row (or leaves the table from an empty last row).
            if (isTableLine(lastLine)) tableEnter(oldValue)?.let { return it }
            
            // Regex to match a bullet or numbered list item, capturing the prefix
            val emptyBulletRegex = Regex("^(\\s*([-*+]|\\d+\\.)\\s+)$")
            if (emptyBulletRegex.matches(lastLine)) {
                // Pressed enter on an empty bullet -> remove the bullet from the previous line
                val newText = newValue.text.substring(0, lastLineStart) + newValue.text.substring(insertionPos)
                val newCursor = insertionPos + 1 - lastLine.length
                return TextFieldValue(text = newText, selection = TextRange(maxOf(0, newCursor)))
            }
            
            val bulletRegex = Regex("^(\\s*([-*+]|\\d+\\.)\\s+).*")
            val match = bulletRegex.matchEntire(lastLine)
            if (match != null) {
                val bulletPrefix = nextListPrefix(match.groupValues[1])
                // Auto-insert the prefix after the newline: the same bullet, or the next number.
                val before = newValue.text.substring(0, insertionPos + 1) + bulletPrefix
                // Items below the new one move down a place, so renumber them to follow on.
                val after = renumberFollowingItems(newValue.text.substring(insertionPos + 1), bulletPrefix)
                val newCursor = insertionPos + 1 + bulletPrefix.length
                return TextFieldValue(text = before + after, selection = TextRange(newCursor))
            }
        }
    }
    // Moving the cursor out of a table aligns it.
    return alignTableOnLeave(oldValue, newValue) ?: newValue
}

private val NUMBERED_PREFIX = Regex("^(\\s*)(\\d+)\\.(\\s+)$")
private val NUMBERED_LINE = Regex("^(\\s*)(\\d+)\\.(\\s+.*)?$")

/** "3. " → "4. " (indent and spacing kept); bullets come back unchanged. */
internal fun nextListPrefix(prefix: String): String {
    val m = NUMBERED_PREFIX.matchEntire(prefix) ?: return prefix
    val (indent, number, spacing) = m.destructured
    return "$indent${number.toLong() + 1}.$spacing"
}

/**
 * Renumber the numbered items that follow a newly inserted one, so a list stays 1, 2, 3…
 * when an item is added in the middle. [rest] is the text after the inserted item's line
 * break; it starts with whatever followed the cursor on the split line, which belongs to the
 * new item and is left alone. Walks the list's later lines at the same indent, skipping
 * deeper (nested) lines, and stops at a blank line, a shallower line or a non-numbered line.
 */
internal fun renumberFollowingItems(rest: String, newItemPrefix: String): String {
    val m = NUMBERED_PREFIX.matchEntire(newItemPrefix) ?: return rest
    val indent = m.groupValues[1].length
    var next = m.groupValues[2].toLong() + 1
    val lines = rest.split('\n').toMutableList()
    for (i in 1 until lines.size) {
        val line = lines[i]
        if (line.isBlank()) break
        val lineIndent = line.takeWhile { it == ' ' || it == '\t' }.length
        if (lineIndent > indent) continue
        if (lineIndent < indent) break
        val item = NUMBERED_LINE.matchEntire(line) ?: break
        lines[i] = item.groupValues[1] + next + "." + item.groupValues[3]
        next++
    }
    return lines.joinToString("\n")
}

// Indenting a numbered item renumbers it for its new level (see renumberListItems).
fun handleTabIndent(currentValue: TextFieldValue, isShiftPressed: Boolean): TextFieldValue? {
    val cursor = currentValue.selection.start
    val text = currentValue.text
    val lineStart = text.lastIndexOf('\n', cursor - 1).let { if (it == -1) 0 else it + 1 }
    
    if (isShiftPressed) {
        // Outdent: remove up to 2 spaces at the beginning of the line
        var spacesToRemove = 0
        if (lineStart < text.length && text[lineStart] == ' ') spacesToRemove++
        if (lineStart + 1 < text.length && text[lineStart + 1] == ' ') spacesToRemove++
        
        if (spacesToRemove > 0) {
            val newText = text.substring(0, lineStart) + text.substring(lineStart + spacesToRemove)
            val newCursor = maxOf(lineStart, cursor - spacesToRemove)
            return renumberListItems(TextFieldValue(newText, TextRange(newCursor)))
        }
    } else {
        // Indent: insert 2 spaces
        val newText = text.substring(0, lineStart) + "  " + text.substring(lineStart)
        val newCursor = cursor + 2
        return renumberListItems(TextFieldValue(newText, TextRange(newCursor)))
    }
    return null
}
