package io.github.halilozel1903.pagerindicator.core

/** The axis an indicator is laid out along. */
public enum class IndicatorOrientation {
    /** Left to right (right to left in RTL layouts). Pairs with `HorizontalPager`. */
    Horizontal,

    /** Top to bottom. Pairs with `VerticalPager`. */
    Vertical,
}

/** A range along the indicator's main axis, in pixels or in pages depending on where it comes from. */
public data class Span(val start: Float, val end: Float) {
    /** `end - start`. */
    val length: Float get() = end - start
}

/** How a segmented line indicator fills its segments while following a pager. */
public enum class LineFill {
    /** Every segment up to the current page is filled, and the next one fills as you swipe toward it. */
    Cumulative,

    /** Only the current segment is filled; it cross-fades into the next one while swiping. */
    Current,
}
