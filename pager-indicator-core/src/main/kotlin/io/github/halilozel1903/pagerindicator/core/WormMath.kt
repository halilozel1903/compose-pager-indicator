package io.github.halilozel1903.pagerindicator.core

import kotlin.math.PI
import kotlin.math.sin

/**
 * The worm: a pill that stretches from the current dot toward the next one, then pulls its tail after it. In the first
 * half of a swipe the leading end moves, in the second half the trailing end follows. Swiping backwards works the same
 * way, so the end facing the swipe always leads.
 */
public object WormMath {

    /** The worm's tail and head in pages (`start <= end`). At rest both are on the current page. */
    public fun span(position: Float, pageCount: Int): Span {
        val (page, fraction) = PagePosition.split(position, pageCount)
        val base = page.toFloat()
        return if (fraction <= 0.5f) {
            Span(base, base + 2f * fraction)
        } else {
            Span(base + 2f * (fraction - 0.5f), base + 1f)
        }
    }
}

/** The jumping dot: it travels with the position and arcs over the dots between pages. */
public object JumpMath {

    /** Where the dot is (in pages) and how high it is, from 0 (resting on a page) to 1 (halfway between two pages). */
    public fun frame(position: Float, pageCount: Int): Jump {
        val clamped = PagePosition.clamp(position, pageCount)
        val fraction = PagePosition.split(clamped, pageCount).fraction
        return Jump(clamped, sin(PI * fraction).toFloat().coerceIn(0f, 1f))
    }
}

/** A frame of the jumping dot: its [position] in pages and its [lift] from 0 to 1. */
public data class Jump(val position: Float, val lift: Float)
