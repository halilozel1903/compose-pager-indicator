package io.github.halilozel1903.pagerindicator.core

import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min

/**
 * Limits how many dots are shown at once. With more pages than [maxVisible], the dots scroll so the current page stays
 * in the middle, and the [edgeDots] closest to an edge shrink down to [edgeScale] when more pages are hidden past that
 * edge. Everything is continuous in the position, so the window glides while you drag.
 */
public data class DotWindow(
    val maxVisible: Int = 7,
    val edgeDots: Int = 2,
    val edgeScale: Float = 0.5f,
) {
    init {
        require(maxVisible >= 1) { "maxVisible must be at least 1, was $maxVisible" }
        require(edgeDots >= 0) { "edgeDots must not be negative, was $edgeDots" }
        require(edgeScale in 0f..1f) { "edgeScale must be in 0..1, was $edgeScale" }
    }

    /** How many slots the window takes: the page count, up to [maxVisible]. */
    public fun visibleSlots(pageCount: Int): Int = min(max(pageCount, 0), maxVisible)

    /** The page shown in the first slot. Fractional while the window scrolls. */
    public fun start(pageCount: Int, position: Float): Float {
        val visible = visibleSlots(pageCount)
        val maxStart = max(pageCount - visible, 0).toFloat()
        val centered = PagePosition.clamp(position, pageCount) - (visible - 1) / 2f
        return centered.coerceIn(0f, maxStart)
    }

    /** The dots to draw at [position]: each page that is at least partly inside the window, with its slot and scale. */
    public fun frame(pageCount: Int, position: Float): WindowFrame {
        val visible = visibleSlots(pageCount)
        if (visible == 0) return WindowFrame(pageCount = 0, start = 0f, visibleSlots = 0, dots = emptyList())
        val start = start(pageCount, position)
        val first = max(floor(start).toInt(), 0)
        val last = min(ceil(start + visible - 1).toInt(), pageCount - 1)
        val dots = buildList<WindowDot> {
            for (index in first..last) {
                val slot = index - start
                val scale = scaleAt(slot, start, visible, pageCount)
                if (scale > 0f) add(WindowDot(index, slot, scale))
            }
        }
        return WindowFrame(pageCount, start, visible, dots)
    }

    /** The scale of a dot in [slot]: 1 inside the window, smaller near an edge with hidden pages behind it. */
    public fun scaleAt(slot: Float, start: Float, visibleSlots: Int, pageCount: Int): Float {
        val hiddenBefore = start.coerceIn(0f, 1f)
        val hiddenAfter = (pageCount - visibleSlots - start).coerceIn(0f, 1f)
        val fromStart = falloff(slot, hiddenBefore)
        val fromEnd = falloff(visibleSlots - 1 - slot, hiddenAfter)
        return min(fromStart, fromEnd)
    }

    /** [distance] is in slots from the window edge; it is negative for a dot sliding out of the window. */
    private fun falloff(distance: Float, hidden: Float): Float {
        if (distance < 0f) return (shrink(0f, hidden) * (1f + distance)).coerceAtLeast(0f)
        return shrink(distance, hidden)
    }

    private fun shrink(distance: Float, hidden: Float): Float {
        if (edgeDots == 0 || hidden == 0f) return 1f
        val t = (distance / edgeDots).coerceIn(0f, 1f)
        val shrunk = edgeScale + (1f - edgeScale) * t
        return 1f - hidden * (1f - shrunk)
    }

    public companion object {
        /** Shows every page; no scrolling and no shrinking. */
        public val Unlimited: DotWindow = DotWindow(maxVisible = Int.MAX_VALUE, edgeDots = 0)
    }
}

/** One page's dot inside a [WindowFrame]. [slot] is its place in the window (0 is the first slot), [scale] its size. */
public data class WindowDot(val index: Int, val slot: Float, val scale: Float)

/** The dots of a [DotWindow] at one position. */
public data class WindowFrame(
    val pageCount: Int,
    val start: Float,
    val visibleSlots: Int,
    val dots: List<WindowDot>,
) {
    /** The slot of a (possibly fractional) page, such as the current position or the head of a worm. */
    public fun slotOf(page: Float): Float = page - start

    /** The center of [slot] along the main axis, for slots [slotSize] long and [spacing] apart. */
    public fun center(slot: Float, slotSize: Float, spacing: Float): Float = slotSize / 2f + slot * (slotSize + spacing)

    /** The length of the whole window along the main axis. */
    public fun length(slotSize: Float, spacing: Float): Float =
        if (visibleSlots == 0) 0f else visibleSlots * slotSize + (visibleSlots - 1) * spacing

    /**
     * The page under [main] (a distance along the main axis), or null for an empty pager. Used for taps; a tap past
     * either end of the window picks the outermost visible dot.
     */
    public fun indexAt(main: Float, slotSize: Float, spacing: Float): Int? {
        if (pageCount <= 0) return null
        val slot = ((main - slotSize / 2f) / (slotSize + spacing)).coerceIn(0f, (visibleSlots - 1).toFloat())
        return floor(start + slot + 0.5f).toInt().coerceIn(0, pageCount - 1)
    }
}
