package com.nvemuri.parallelnotes

import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.nvemuri.parallelnotes.utils.addTableColumn
import com.nvemuri.parallelnotes.utils.addTableRow
import com.nvemuri.parallelnotes.utils.deleteTableColumn
import com.nvemuri.parallelnotes.utils.alignTableOnLeave
import com.nvemuri.parallelnotes.utils.handleMarkdownTextEdit
import com.nvemuri.parallelnotes.utils.insertTable
import com.nvemuri.parallelnotes.utils.isInTable
import com.nvemuri.parallelnotes.utils.moveToTableCell
import com.nvemuri.parallelnotes.utils.tableColumnCount
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MarkdownTablesTest {

    /** "|" can't mark the cursor in a table, so "^" is the cursor and "[...]" a selection. */
    private fun v(spec: String): TextFieldValue {
        val caret = spec.indexOf('^')
        if (caret >= 0) return TextFieldValue(spec.removeRange(caret, caret + 1), TextRange(caret))
        val s = spec.indexOf('[')
        val e = spec.indexOf(']') - 1
        return TextFieldValue(spec.replace("[", "").replace("]", ""), TextRange(s, e))
    }

    private fun r(value: TextFieldValue): String {
        val t = value.text
        val sel = value.selection
        return if (sel.collapsed) t.substring(0, sel.start) + "^" + t.substring(sel.start)
        else t.substring(0, sel.min) + "[" + t.substring(sel.min, sel.max) + "]" + t.substring(sel.max)
    }

    private fun enter(spec: String): String {
        val old = v(spec)
        val c = old.selection.start
        val typed = TextFieldValue(old.text.substring(0, c) + "\n" + old.text.substring(c), TextRange(c + 1))
        return r(handleMarkdownTextEdit(old, typed))
    }

    @Test fun insertOnBlankLineSelectsFirstHeader() =
        assertEquals(
            "| [Column 1] | Column 2 |\n| -------- | -------- |\n|          |          |",
            r(insertTable(v("^")))
        )

    @Test fun insertAfterTextGoesOnNewLine() =
        assertEquals(
            "Notes\n| [Column 1] | Column 2 |\n| -------- | -------- |\n|          |          |\nmore",
            r(insertTable(v("Notes^\nmore")))
        )

    @Test fun tabAlignsAndSelectsNextCell() =
        assertEquals(
            "| Topic | [Notes] |\n| ----- | ----- |\n| DP    | x     |",
            r(moveToTableCell(v("| Topic^ | Notes |\n|---|---|\n| DP | x |"), backwards = false)!!)
        )

    @Test fun tabWrapsToNextRowSkippingSeparator() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n| [c]   | d   |",
            r(moveToTableCell(v("| a | b^ |\n|---|---|\n| c | d |"), backwards = false)!!)
        )

    @Test fun tabFromLastCellAddsRow() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n| c   | d   |\n| ^    |     |",
            r(moveToTableCell(v("| a | b |\n|---|---|\n| c | d^ |"), backwards = false)!!)
        )

    @Test fun shiftTabGoesBack() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n| [c]   | d   |",
            r(moveToTableCell(v("| a | b |\n|---|---|\n| c | d^ |"), backwards = true)!!)
        )

    @Test fun tabOutsideTableIsNull() = assertNull(moveToTableCell(v("text^"), backwards = false))

    @Test fun enterAddsRowBelow() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n| c   | d   |\n| ^    |     |",
            enter("| a | b |\n|---|---|\n| c^ | d |")
        )

    @Test fun enterOnHeaderAddsRowBelowSeparator() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n| ^    |     |\n| c   | d   |",
            enter("| a^ | b |\n|---|---|\n| c | d |")
        )

    @Test fun enterOnEmptyLastRowLeavesTable() =
        assertEquals(
            "| a   | b   |\n| --- | --- |\n\n^",
            enter("| a | b |\n|---|---|\n|  ^ |   |")
        )

    @Test fun widensColumnForLongContent() =
        assertEquals(
            "| a            | b   |\n| ------------ | --- |\n| ^             |     |\n| long content | d   |",
            r(addTableRow(v("| a^ | b |\n|---|---|\n| long content | d |"))!!)
        )

    @Test fun keepsAlignmentColons() =
        assertEquals(
            "| a   | b   |\n| :-- | --: |\n| ^    |     |",
            r(addTableRow(v("| a^ | b |\n|:-|-:|"))!!)
        )

    @Test fun leavingTableAligns() {
        val old = v("| a | bbbb |\n|-|-|\n| c^ | d |\nafter")
        val moved = TextFieldValue(old.text, TextRange(old.text.length))
        assertEquals(
            "| a   | bbbb |\n| --- | ---- |\n| c   | d    |\nafter^",
            r(alignTableOnLeave(old, moved)!!)
        )
    }

    @Test fun movingWithinTableDoesNotAlign() {
        val old = v("| a | bbbb |\n|-|-|\n| c^ | d |")
        assertNull(alignTableOnLeave(old, TextFieldValue(old.text, TextRange(2))))
    }

    @Test fun detectsTable() {
        assertTrue(isInTable(v("x\n| a^ |")))
        assertFalse(isInTable(v("x^\n| a |")))
    }

    @Test fun nonTableEnterUnchanged() = assertEquals("- a\n- ^", enter("- a^"))

    @Test fun addColumnRightOfCursorInEveryRow() =
        assertEquals(
            "| a   | ^    | b   |\n| --- | --- | --- |\n| 1   |     | 2   |",
            r(addTableColumn(v("| a^ | b |\n|---|---|\n| 1 | 2 |"))!!)
        )

    @Test fun addColumnFromLastCellAppends() =
        assertEquals(
            "| a   | b   | ^    |\n| --- | --- | --- |",
            r(addTableColumn(v("| a | b^ |\n|---|---|"))!!)
        )

    @Test fun addColumnKeepsSeparatorAlignment() =
        assertEquals(
            "| a   | ^    |\n| :-- | --- |",
            r(addTableColumn(v("| a^ |\n| :-- |"))!!)
        )

    @Test fun deleteColumnRemovesItFromEveryRow() =
        assertEquals(
            "| ^b   |\n| --- |\n| 2   |",
            r(deleteTableColumn(v("| a^ | b |\n|---|---|\n| 1 | 2 |"))!!)
        )

    @Test fun deleteLastColumnMovesCursorLeft() =
        assertEquals(
            "| ^a   |\n| --- |",
            r(deleteTableColumn(v("| a | b^ |\n|---|---|"))!!)
        )

    @Test fun deleteOnlyColumnIsRefused() = assertNull(deleteTableColumn(v("| a^ |\n|---|")))

    @Test fun columnActionsOutsideTableAreNull() {
        assertNull(addTableColumn(v("text^")))
        assertNull(deleteTableColumn(v("text^")))
        assertEquals(0, tableColumnCount(v("text^")))
    }

    @Test fun columnCountUsesWidestRow() = assertEquals(3, tableColumnCount(v("| a^ |\n| 1 | 2 | 3 |")))
}
