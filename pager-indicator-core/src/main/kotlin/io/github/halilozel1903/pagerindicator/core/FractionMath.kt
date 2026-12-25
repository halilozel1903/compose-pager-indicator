package io.github.halilozel1903.pagerindicator.core

/** The "3 / 8" counter. Its number rolls to the next one while you swipe. */
public object FractionMath {

    /**
     * The numbers to show at [position], 1-based: [Roll.current] slides out by [Roll.fraction] while [Roll.next]
     * slides in. On the last page there is no next number and the fraction is 0.
     */
    public fun roll(position: Float, pageCount: Int): Roll {
        if (pageCount <= 0) return Roll(current = 0, next = null, fraction = 0f)
        val (page, fraction) = PagePosition.split(position, pageCount)
        val hasNext = page + 1 < pageCount
        return Roll(
            current = page + 1,
            next = if (hasNext) page + 2 else null,
            fraction = if (hasNext) fraction else 0f,
        )
    }

    /** "3 / 8" for page index 2 of 8. */
    public fun label(page: Int, pageCount: Int, separator: String = " / "): String = "${page + 1}$separator$pageCount"
}

/** The rolling numbers of the fraction counter. */
public data class Roll(val current: Int, val next: Int?, val fraction: Float)

/** Auto-advance timing for story style line indicators. */
public object AutoAdvanceMath {

    /** The progress [elapsedMillis] after starting at [startProgress], for a page that takes [durationMillis]. */
    public fun progress(startProgress: Float, elapsedMillis: Long, durationMillis: Long): Float {
        if (durationMillis <= 0L) return 1f
        val start = if (startProgress.isNaN()) 0f else startProgress
        return (start + elapsedMillis.toFloat() / durationMillis).coerceIn(0f, 1f)
    }

    /** The page to go to after [page] finishes, or null when the pager stops on its last page. */
    public fun nextPage(page: Int, pageCount: Int, loop: Boolean): Int? = when {
        pageCount <= 0 -> null
        page + 1 < pageCount -> page + 1
        loop -> 0
        else -> null
    }
}
