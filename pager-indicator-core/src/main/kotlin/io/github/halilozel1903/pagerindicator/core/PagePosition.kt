package io.github.halilozel1903.pagerindicator.core

import kotlin.math.abs
import kotlin.math.floor

/**
 * A pager's scroll position as one number: `2.25f` means a quarter of the way from the third page to the fourth.
 * `PagerState` exposes it as `currentPage + currentPageOffsetFraction`.
 */
public object PagePosition {

    /** `currentPage + offsetFraction`, kept inside `0..pageCount - 1`. */
    public fun of(currentPage: Int, offsetFraction: Float, pageCount: Int): Float =
        clamp(currentPage + offsetFraction, pageCount)

    /** Keeps [position] inside `0..pageCount - 1`. NaN and an empty pager give 0. */
    public fun clamp(position: Float, pageCount: Int): Float {
        if (pageCount <= 1 || position.isNaN()) return 0f
        return position.coerceIn(0f, (pageCount - 1).toFloat())
    }

    /** The page closest to [position]; halfway rounds up, like `PagerState.currentPage`. */
    public fun nearestPage(position: Float, pageCount: Int): Int {
        if (pageCount <= 0) return 0
        return floor(clamp(position, pageCount) + 0.5f).toInt().coerceIn(0, pageCount - 1)
    }

    /**
     * How selected page [index] is at [position], from 0 (a page or more away) to 1 (exactly on it). The two pages on
     * either side of a fractional position always add up to 1.
     */
    public fun selection(index: Int, position: Float): Float = (1f - abs(position - index)).coerceIn(0f, 1f)

    /** Splits [position] into the page it has passed and how far it is toward the next one (`0 <= fraction < 1`). */
    public fun split(position: Float, pageCount: Int): PageSplit {
        val clamped = clamp(position, pageCount)
        val page = floor(clamped)
        return PageSplit(page.toInt(), clamped - page)
    }
}

/** A position split into a whole page and the fraction toward the next one. */
public data class PageSplit(val page: Int, val fraction: Float)
