package com.nvemuri.parallelnotes.utils

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue

/**
 * Markdown pipe tables, edited as source. The text stays a plain GFM table:
 *
 *     | Topic | Notes |
 *     | ----- | ----- |
 *     | DP    | ...   |
 *
 * Table lines are drawn in monospace (see buildMarkdownAnnotatedString), so padding every
 * cell to its column's width lines the pipes up. Alignment happens at discrete moments —
 * moving between cells, adding a row, leaving the table — never per keystroke, because
 * rewriting the text mid-word would fight the keyboard's composing region.
 */

private val TABLE_LINE = Regex("^\\s*\\|")
private val SEPARATOR_CELL = Regex("^\\s*:?-+:?\\s*$")

internal fun isTableLine(line: String) = TABLE_LINE.containsMatchIn(line)

/** A table's lines: [startLine, endLine] inclusive, as indices into text.split('\n'). */
private data class TableBlock(val startLine: Int, val endLine: Int)

private fun lineIndexAt(text: String, pos: Int) = text.substring(0, pos.coerceIn(0, text.length)).count { it == '\n' }

private fun tableBlockAt(lines: List<String>, lineIndex: Int): TableBlock? {
    if (lineIndex !in lines.indices || !isTableLine(lines[lineIndex])) return null
    var start = lineIndex
    while (start > 0 && isTableLine(lines[start - 1])) start--
    var end = lineIndex
    while (end < lines.size - 1 && isTableLine(lines[end + 1])) end++
    return TableBlock(start, end)
}

/** One row split into cells, with where each cell's content starts in the line. */
private class Row(val indent: String, val cells: List<String>, val contentStarts: List<Int>, val cellEnds: List<Int>) {
    val isSeparator get() = cells.isNotEmpty() && cells.all { SEPARATOR_CELL.matches(it) || it.isBlank() } && cells.any { SEPARATOR_CELL.matches(it) }
}

private fun parseRow(line: String): Row {
    val indent = line.takeWhile { it == ' ' || it == '\t' }
    val pipes = line.indices.filter { line[it] == '|' && (it == 0 || line[it - 1] != '\\') }
    val cells = mutableListOf<String>()
    val starts = mutableListOf<Int>()
    val ends = mutableListOf<Int>()
    for (k in pipes.indices) {
        val from = pipes[k] + 1
        val to = if (k + 1 < pipes.size) pipes[k + 1] else line.length
        // Text after the last pipe is a cell only if there is any (a row being typed).
        if (k + 1 == pipes.size && line.substring(from).isBlank()) break
        val raw = line.substring(from, to)
        cells += raw.trim()
        starts += from + (raw.length - raw.trimStart().length)
        ends += to
    }
    return Row(indent, cells, starts, ends)
}

/** Cell under a column offset in a row: (cell index, offset within its trimmed content). */
private fun cellAt(row: Row, col: Int): Pair<Int, Int> {
    if (row.cells.isEmpty()) return 0 to 0
    val idx = row.cellEnds.indexOfFirst { col <= it }.let { if (it == -1) row.cells.lastIndex else it }
    val offset = (col - row.contentStarts[idx]).coerceIn(0, row.cells[idx].length)
    return idx to offset
}

/** Render rows padded to common column widths. Returns the lines and each cell's content start. */
private fun renderTable(rows: List<Row>): Pair<List<String>, List<List<Int>>> {
    val columns = rows.maxOf { it.cells.size }.coerceAtLeast(1)
    val widths = IntArray(columns) { 3 }
    rows.filterNot { it.isSeparator }.forEach { row ->
        row.cells.forEachIndexed { i, c -> widths[i] = maxOf(widths[i], c.length) }
    }
    val indent = rows.first().indent
    val lines = mutableListOf<String>()
    val starts = mutableListOf<List<Int>>()
    rows.forEach { row ->
        val sb = StringBuilder(indent).append('|')
        val rowStarts = mutableListOf<Int>()
        for (i in 0 until columns) {
            val cell = row.cells.getOrElse(i) { "" }
            sb.append(' ')
            rowStarts += sb.length
            if (row.isSeparator) {
                val left = cell.trim().startsWith(':')
                val right = cell.trim().endsWith(':')
                val dashes = widths[i] - (if (left) 1 else 0) - (if (right) 1 else 0)
                sb.append(if (left) ":" else "").append("-".repeat(dashes)).append(if (right) ":" else "")
            } else {
                sb.append(cell.padEnd(widths[i]))
            }
            sb.append(" |")
        }
        lines += sb.toString()
        starts += rowStarts
    }
    return lines to starts
}

/**
 * Align the table containing [pos] and return the new text with [pos] (and the rest of the
 * selection) mapped to the same cell and offset. [edit] can change the rows first; it gets
 * the parsed rows and the cursor's (row, cell, offset) and returns new rows plus where the
 * cursor should end up, optionally selecting that cell's content.
 */
private fun reformatTable(
    value: TextFieldValue,
    pos: Int,
    edit: ((rows: MutableList<Row>, row: Int, cell: Int, offset: Int) -> Target)? = null
): TextFieldValue? {
    val text = value.text
    val lines = text.split('\n')
    val lineIdx = lineIndexAt(text, pos)
    val block = tableBlockAt(lines, lineIdx) ?: return null
    val rows = (block.startLine..block.endLine).map { parseRow(lines[it]) }.toMutableList()
    val lineStart = lines.take(lineIdx).sumOf { it.length + 1 }
    val (cell, offset) = cellAt(rows[lineIdx - block.startLine], pos - lineStart)
    val target = edit?.invoke(rows, lineIdx - block.startLine, cell, offset)
        ?: Target(lineIdx - block.startLine, cell, offset)

    val (newBlockLines, starts) = renderTable(rows)
    val newLines = lines.take(block.startLine) + newBlockLines + lines.drop(block.endLine + 1)
    val newText = newLines.joinToString("\n")
    val blockStart = lines.take(block.startLine).sumOf { it.length + 1 }
    val rowStart = blockStart + newBlockLines.take(target.row).sumOf { it.length + 1 }
    val cellIdx = target.cell.coerceIn(0, starts[target.row].lastIndex)
    val contentStart = rowStart + starts[target.row][cellIdx]
    val content = rows[target.row].cells.getOrElse(cellIdx) { "" }
    val selection = if (target.selectCell && content.isNotEmpty()) {
        TextRange(contentStart, contentStart + content.length)
    } else {
        TextRange(contentStart + target.offset.coerceIn(0, content.length))
    }
    return TextFieldValue(newText, selection)
}

private data class Target(val row: Int, val cell: Int, val offset: Int, val selectCell: Boolean = false)

private fun emptyRow(columns: Int) = Row("", List(columns) { "" }, List(columns) { 0 }, List(columns) { 0 })

// ---- Public actions ----

/** True when the cursor is on a table line. */
fun isInTable(value: TextFieldValue): Boolean {
    val lines = value.text.split('\n')
    return tableBlockAt(lines, lineIndexAt(value.text, value.selection.start)) != null
}

/** Insert a 2×2 table template on its own lines at the cursor, with the first header selected. */
fun insertTable(value: TextFieldValue): TextFieldValue {
    val text = value.text
    val pos = value.selection.max
    val lineStart = text.lastIndexOf('\n', pos - 1) + 1
    val lineEnd = text.indexOf('\n', pos).let { if (it == -1) text.length else it }
    val currentLineBlank = text.substring(lineStart, lineEnd).isBlank()
    val template = "| Column 1 | Column 2 |\n| -------- | -------- |\n|          |          |"
    // On a blank line, the table replaces it; otherwise it goes on a new line below.
    val (insertAt, prefix) = if (currentLineBlank) lineStart to "" else lineEnd to "\n"
    val newText = text.substring(0, insertAt) + prefix + template + text.substring(lineEnd)
    val headerStart = insertAt + prefix.length + 2
    return TextFieldValue(newText, TextRange(headerStart, headerStart + "Column 1".length))
}

/**
 * Tab inside a table: align it and select the next cell's content (Shift-Tab / [backwards]:
 * the previous cell). Tab from the last cell adds a row. Returns null outside a table.
 */
fun moveToTableCell(value: TextFieldValue, backwards: Boolean): TextFieldValue? =
    reformatTable(value, value.selection.start) { rows, row, cell, _ ->
        val columns = rows.maxOf { it.cells.size }
        var r = row
        var c = cell + if (backwards) -1 else 1
        fun skipSeparator(step: Int) { while (r in rows.indices && rows[r].isSeparator) r += step }
        if (c >= columns) { r++; c = 0; skipSeparator(1) }
        if (c < 0) { r--; c = columns - 1; skipSeparator(-1) }
        when {
            r < 0 -> Target(row, cell, 0, selectCell = true)
            r >= rows.size -> { rows += emptyRow(columns); Target(rows.lastIndex, 0, 0) }
            else -> Target(r, c, 0, selectCell = true)
        }
    }

/**
 * Enter on a table row (given the value *before* the newline): align the table and open a
 * new empty row below, cursor in its first cell. Enter on an empty last row removes it and
 * leaves the table on a fresh line, like ending a list. Returns null outside a table.
 */
fun tableEnter(before: TextFieldValue): TextFieldValue? {
    val text = before.text
    val lines = text.split('\n')
    val lineIdx = lineIndexAt(text, before.selection.start)
    val block = tableBlockAt(lines, lineIdx) ?: return null
    val row = parseRow(lines[lineIdx])
    val isEmptyLastRow = lineIdx == block.endLine && lineIdx > block.startLine &&
        !row.isSeparator && row.cells.all { it.isBlank() }
    if (!isEmptyLastRow) return addTableRow(before)

    // Blank the row out, align what's left of the table, and put the cursor after a blank
    // line: in GFM (and Obsidian) a plain line directly under a table joins it as a row.
    val blanked = lines.toMutableList().also { it[lineIdx] = ""; it.add(lineIdx + 1, "") }
    val prevLineStart = blanked.take(lineIdx - 1).sumOf { it.length + 1 }
    val asText = TextFieldValue(blanked.joinToString("\n"), TextRange(prevLineStart))
    val formatted = reformatTable(asText, prevLineStart) ?: asText
    val cursor = formatted.text.split('\n').take(lineIdx + 1).sumOf { it.length + 1 }
    return TextFieldValue(formatted.text, TextRange(cursor))
}

/** Align the table and add an empty row below the cursor's row, cursor in its first cell. */
fun addTableRow(value: TextFieldValue): TextFieldValue? =
    reformatTable(value, value.selection.start) { rows, r, _, _ ->
        val columns = rows.maxOf { it.cells.size }
        // From the header row, the new row goes below the separator, not between the two.
        val insertAt = if (rows.getOrNull(r + 1)?.isSeparator == true) r + 2 else r + 1
        rows.add(insertAt, emptyRow(columns))
        Target(insertAt, 0, 0)
    }

/**
 * Add an empty column to the right of the cursor's cell, in every row (the separator row gets
 * dashes), and put the cursor in the new cell. Returns null outside a table.
 */
fun addTableColumn(value: TextFieldValue): TextFieldValue? =
    reformatTable(value, value.selection.start) { rows, r, cell, _ ->
        val columns = rows.maxOf { it.cells.size }
        val insertAt = (cell + 1).coerceAtMost(columns)
        for (i in rows.indices) {
            val row = rows[i]
            // Pad short rows first so the new column lands at the same index in every row.
            val cells = row.cells.toMutableList()
            while (cells.size < columns) cells += ""
            cells.add(insertAt, if (row.isSeparator) "---" else "")
            rows[i] = Row(row.indent, cells, List(cells.size) { 0 }, List(cells.size) { 0 })
        }
        Target(r, insertAt, 0)
    }

/**
 * Remove the cursor's column from every row and put the cursor in the cell that took its
 * place (or the new last one). The last remaining column isn't removed. Returns null outside
 * a table, or when there is only one column.
 */
fun deleteTableColumn(value: TextFieldValue): TextFieldValue? {
    if (!isInTable(value)) return null
    var removed = false
    val result = reformatTable(value, value.selection.start) { rows, r, cell, _ ->
        val columns = rows.maxOf { it.cells.size }
        if (columns <= 1) return@reformatTable Target(r, cell, 0)
        removed = true
        for (i in rows.indices) {
            val row = rows[i]
            if (cell >= row.cells.size) continue
            val cells = row.cells.toMutableList().apply { removeAt(cell) }
            rows[i] = Row(row.indent, cells, List(cells.size) { 0 }, List(cells.size) { 0 })
        }
        Target(r, cell.coerceAtMost(columns - 2), 0)
    }
    return if (removed) result else null
}

/** The number of columns in the table under the cursor, or 0 outside a table. */
fun tableColumnCount(value: TextFieldValue): Int {
    val lines = value.text.split('\n')
    val block = tableBlockAt(lines, lineIndexAt(value.text, value.selection.start)) ?: return 0
    return (block.startLine..block.endLine).maxOf { parseRow(lines[it]).cells.size }
}

/**
 * Align a table the cursor just left (a pure cursor move: text unchanged), so tables tidy
 * themselves as you move on. Returns null when there's nothing to do.
 */
fun alignTableOnLeave(old: TextFieldValue, new: TextFieldValue): TextFieldValue? {
    if (old.text != new.text) return null
    val lines = old.text.split('\n')
    val oldBlock = tableBlockAt(lines, lineIndexAt(old.text, old.selection.start)) ?: return null
    val newLine = lineIndexAt(new.text, new.selection.start)
    if (newLine in oldBlock.startLine..oldBlock.endLine) return null
    val formatted = reformatTable(old, old.selection.start) ?: return null
    if (formatted.text == old.text) return null
    // The table changed width but not its line count: carry the new cursor by line/column.
    val newLines = formatted.text.split('\n')
    fun map(pos: Int): Int {
        val li = lineIndexAt(new.text, pos)
        val col = pos - lines.take(li).sumOf { it.length + 1 }
        return newLines.take(li).sumOf { it.length + 1 } + col.coerceAtMost(newLines[li].length)
    }
    return TextFieldValue(formatted.text, TextRange(map(new.selection.start), map(new.selection.end)))
}
