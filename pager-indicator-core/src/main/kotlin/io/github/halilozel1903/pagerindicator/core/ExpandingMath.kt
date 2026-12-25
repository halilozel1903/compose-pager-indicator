package io.github.halilozel1903.pagerindicator.core

/**
 * Expanding dots: the current dot grows into a pill and hands its extra length to the next dot while you swipe. The
 * selections of two neighbouring pages add up to 1, so the total length stays the same during a swipe.
 */
public object ExpandingMath {

    /**
     * Lays out the dots of [frame] at [position]. Each dot starts where the slots before it (and the extra length of
     * the expanded dots before it) end. All values are along the main axis, in the unit of [dotSize].
     */
    public fun layout(
        frame: WindowFrame,
        position: Float,
        dotSize: Float,
        expandedSize: Float,
        spacing: Float,
    ): List<ExpandedDot> {
        val extra = (expandedSize - dotSize).coerceAtLeast(0f)
        val clamped = PagePosition.clamp(position, frame.pageCount)
        var shift = 0f
        return frame.dots.map { dot ->
            val selection = PagePosition.selection(dot.index, clamped)
            val start = dot.slot * (dotSize + spacing) + shift
            val length = dotSize + extra * selection
            shift += extra * selection
            ExpandedDot(dot.index, start, length, selection, dot.scale)
        }
    }

    /** The length of the whole indicator: the window plus one expanded dot's extra length. */
    public fun length(frame: WindowFrame, dotSize: Float, expandedSize: Float, spacing: Float): Float {
        if (frame.visibleSlots == 0) return 0f
        return frame.length(dotSize, spacing) + (expandedSize - dotSize).coerceAtLeast(0f)
    }
}

/** One dot of [ExpandingMath.layout]: where it starts, how long it is, how selected it is and its window scale. */
public data class ExpandedDot(
    val index: Int,
    val start: Float,
    val length: Float,
    val selection: Float,
    val scale: Float,
)
