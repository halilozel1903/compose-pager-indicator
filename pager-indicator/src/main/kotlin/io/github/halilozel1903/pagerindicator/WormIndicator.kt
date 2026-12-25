package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition
import io.github.halilozel1903.pagerindicator.core.WormMath

/**
 * A worm that stretches from the current dot toward the next one, then pulls its tail after it. The track dots stay
 * in place; with more pages than [window] allows they scroll and the edge dots shrink.
 *
 * @param wormThickness How thick the worm is; by default as thick as a dot.
 * @param onPageClick Called with the tapped page; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun WormIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    wormThickness: Dp = dotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    WormIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        wormThickness = wormThickness,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/** A worm indicator for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun WormIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    wormThickness: Dp = dotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    WormIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        wormThickness = wormThickness,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun WormIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    dotSize: Dp,
    wormThickness: Dp,
    spacing: Dp,
    window: DotWindow,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    val slot = maxOf(dotSize, wormThickness)
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = Modifier.axisSize(orientation, slotsLength(window.visibleSlots(pageCount), slot, spacing), slot),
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
        val dotPx = dotSize.toPx()
        val wormPx = wormThickness.toPx()
        val at = position()
        val frame = window.frame(pageCount, at)
        val cross = axis.crossLength / 2f
        for (dot in frame.dots) {
            drawCircle(
                color = colors.unselected,
                radius = dotPx * dot.scale / 2f,
                center = axis.point(frame.center(dot.slot, slotPx, spacingPx), cross),
            )
        }
        val span = WormMath.span(at, pageCount)
        val tail = frame.center(frame.slotOf(span.start), slotPx, spacingPx) - wormPx / 2f
        val head = frame.center(frame.slotOf(span.end), slotPx, spacingPx) + wormPx / 2f
        drawPill(axis.rect(tail, head, cross - wormPx / 2f, cross + wormPx / 2f), colors.selected)
    }
}
