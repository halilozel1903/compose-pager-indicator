package io.github.halilozel1903.pagerindicator.core

import kotlin.math.floor
import kotlin.math.max

/** A segmented line: one segment per page, like the progress bars at the top of stories. */
public object LineMath {

    /** The segments along a line [length] long with [gap] between them. */
    public fun segments(pageCount: Int, length: Float, gap: Float): List<Span> {
        if (pageCount <= 0) return emptyList()
        val segment = segmentLength(pageCount, length, gap)
        return List(pageCount) { index ->
            val start = index * (segment + gap)
            Span(start, start + segment)
        }
    }

    /** How long each segment is. Never negative. */
    public fun segmentLength(pageCount: Int, length: Float, gap: Float): Float {
        if (pageCount <= 0) return 0f
        return max((length - gap * (pageCount - 1)) / pageCount, 0f)
    }

    /** How full each segment is (0..1) while following a pager at [position]. */
    public fun fills(pageCount: Int, position: Float, mode: LineFill = LineFill.Cumulative): FloatArray {
        val clamped = PagePosition.clamp(position, pageCount)
        return FloatArray(max(pageCount, 0)) { index ->
            when (mode) {
                LineFill.Cumulative -> (clamped - index + 1f).coerceIn(0f, 1f)
                LineFill.Current -> PagePosition.selection(index, clamped)
            }
        }
    }

    /**
     * Story style fills: the pages before [page] are full, [page] is [progress] full and the rest are empty.
     */
    public fun storyFills(pageCount: Int, page: Int, progress: Float): FloatArray {
        val current = page.coerceIn(0, max(pageCount - 1, 0))
        val clampedProgress = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
        return FloatArray(max(pageCount, 0)) { index ->
            when {
                index < current -> 1f
                index == current -> clampedProgress
                else -> 0f
            }
        }
    }

    /** The segment under [main] (a distance along the line), or null when there is nothing to hit. */
    public fun segmentAt(main: Float, pageCount: Int, length: Float, gap: Float): Int? {
        if (pageCount <= 0 || length <= 0f) return null
        val pitch = segmentLength(pageCount, length, gap) + gap
        if (pitch <= 0f) return null
        return floor(main / pitch).toInt().coerceIn(0, pageCount - 1)
    }
}
