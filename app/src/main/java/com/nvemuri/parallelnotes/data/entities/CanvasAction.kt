package com.nvemuri.parallelnotes.data.entities

sealed class CanvasAction {
    data class AddElements(val elements: List<CanvasElement>) : CanvasAction()
    data class RemoveElements(val elements: List<CanvasElement>) : CanvasAction()
    data class MoveElements(val elements: List<CanvasElement>, val dx: Float, val dy: Float) : CanvasAction()
    /**
     * One text-editing session on a single [TextElement], from entering edit mode to leaving it.
     *
     * Only the text is captured, not the whole element: geometry belongs to
     * [MoveElements]/[ResizeElements], and a box's height is recomputed from its content
     * anyway, so restoring a stale rect here would fight those actions.
     */
    data class EditTextElement(
        val elementId: String,
        val before: String,
        val after: String
    ) : CanvasAction()

    data class ResizeElements(
        val originalElements: List<CanvasElement>,  // state before resize
        val resizedElements: List<CanvasElement>    // state after resize
    ) : CanvasAction()
}
