package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.JumpMath
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * A dot that jumps from page to page in an arc over the track dots, highest halfway through a swipe. The indicator is
 * [jumpHeight] taller than the dots to make room for the jump (wider when vertical, jumping toward the start side).
 *
 * @param onPageClick Called with the tapped page; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun JumpingDotIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    selectedDotSize: Dp = PagerIndicatorDefaults.SelectedDotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    jumpHeight: Dp = PagerIndicatorDefaults.JumpHeight,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    JumpingDotIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        selectedDotSize = selectedDotSize,
        spacing = spacing,
        jumpHeight = jumpHeight,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/** A jumping dot for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun JumpingDotIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    selectedDotSize: Dp = PagerIndicatorDefaults.SelectedDotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    jumpHeight: Dp = PagerIndicatorDefaults.JumpHeight,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    JumpingDotIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        selectedDotSize = selectedDotSize,
        spacing = spacing,
        jumpHeight = jumpHeight,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun JumpingDotIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    dotSize: Dp,
    selectedDotSize: Dp,
    spacing: Dp,
    jumpHeight: Dp,
    window: DotWindow,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    val slot = maxOf(dotSize, selectedDotSize)
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = Modifier.axisSize(
            orientation,
            slotsLength(window.visibleSlots(pageCount), slot, spacing),
            slot + jumpHeight,
        ),
        orientation = orientation,
        pageCount = pageCount,
        currentPage = currentPage,
        descriptions = descriptions,
        onPageClick = onPageClick,
        hitTest = { _, main -> window.frame(pageCount, position()).indexAt(main, slot.toPx(), spacing.toPx()) },
    ) { axis ->
        if (pageCount <= 0) return@IndicatorCanvas
        val slotPx = slot.toPx()
        val spacingPx = spacing.toPx()
        val at = position()
        val frame = window.frame(pageCount, at)
        // The track sits at the far end of the cross axis (the bottom when horizontal); the dot jumps toward the start.
        val ground = axis.crossLength - slotPx / 2f
        for (dot in frame.dots) {
            drawCircle(
                color = colors.unselected,
                radius = dotSize.toPx() * dot.scale / 2f,
                center = axis.point(frame.center(dot.slot, slotPx, spacingPx), ground),
            )
        }
        val jump = JumpMath.frame(at, pageCount)
        drawCircle(
            color = colors.selected,
            radius = selectedDotSize.toPx() / 2f,
            center = axis.point(
                frame.center(frame.slotOf(jump.position), slotPx, spacingPx),
                ground - jump.lift * jumpHeight.toPx(),
            ),
        )
    }
}
