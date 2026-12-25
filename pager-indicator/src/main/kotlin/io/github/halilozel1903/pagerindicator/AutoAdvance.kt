package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import io.github.halilozel1903.pagerindicator.core.AutoAdvanceMath

/** The progress of an auto-advancing pager, from [rememberAutoAdvance]. Pass `{ state.progress }` to [LineIndicator]. */
@Stable
public class AutoAdvanceState internal constructor(initialPage: Int) {
    /** How far through the current page the timer is, from 0 to 1. */
    public var progress: Float by mutableFloatStateOf(0f)
        internal set

    internal var page: Int = initialPage
}

/**
 * Moves [pagerState] to the next page every [durationMillis], like stories. The timer pauses while [paused] is true
 * or the user drags the pager, and starts over when the page changes. On the last page it stops, or goes back to the
 * first page when [loop] is true.
 *
 * The timer counts frame time itself, so it keeps its pace when the system's animation scale is changed or off.
 */
@Composable
public fun rememberAutoAdvance(
    pagerState: PagerState,
    durationMillis: Long = 5_000L,
    paused: Boolean = false,
    loop: Boolean = false,
): AutoAdvanceState {
    val state = remember(pagerState) { AutoAdvanceState(pagerState.settledPage) }
    val dragged by pagerState.interactionSource.collectIsDraggedAsState()
    val page = pagerState.settledPage
    val running = !paused && !dragged
    LaunchedEffect(state, page, running, durationMillis, loop) {
        if (state.page != page) {
            state.page = page
            state.progress = 0f
        }
        if (!running) return@LaunchedEffect
        val from = state.progress
        val startedAt = withFrameMillis { it }
        while (state.progress < 1f) {
            withFrameMillis { now -> state.progress = AutoAdvanceMath.progress(from, now - startedAt, durationMillis) }
        }
        val next = AutoAdvanceMath.nextPage(page, pagerState.pageCount, loop) ?: return@LaunchedEffect
        pagerState.animateScrollToPage(next)
    }
    return state
}
