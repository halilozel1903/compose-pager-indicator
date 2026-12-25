package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.ExpandingMath
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * The current dot is a pill [expandedDotLength] long. While you drag, the pill shrinks and the next dot grows by the
 * same amount, so the indicator keeps its length.
 *
 * @param onPageClick Called with the tapped page; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun ExpandingDotsIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    expandedDotLength: Dp = PagerIndicatorDefaults.ExpandedDotLength,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    ExpandingDotsIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        expandedDotLength = expandedDotLength,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/** Expanding dots for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun ExpandingDotsIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    expandedDotLength: Dp = PagerIndicatorDefaults.ExpandedDotLength,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    ExpandingDotsIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        expandedDotLength = expandedDotLength,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun ExpandingDotsIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    dotSize: Dp,
    expandedDotLength: Dp,
    spacing: Dp,
    window: DotWindow,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    val visible = window.visibleSlots(pageCount)
    val extra = if (visible > 0 && expandedDotLength > dotSize) expandedDotLength - dotSize else 0.dp
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = Modifier.axisSize(orientation, slotsLength(visible, dotSize, spacing) + extra, dotSize),
        orientation = orientation,
        pageCount = pageCount,
        currentPage = currentPage,
        descriptions = descriptions,
        onPageClick = onPageClick,
        hitTest = { _, main ->
            val at = position()
            val dots = ExpandingMath.layout(
                window.frame(pageCount, at), at, dotSize.toPx(), expandedDotLength.toPx(), spacing.toPx(),
            )
            val half = spacing.toPx() / 2f
            dots.firstOrNull { main < it.start + it.length + half }?.index ?: dots.lastOrNull()?.index
        },
    ) { axis ->
        val dotPx = dotSize.toPx()
        val at = position()
        val frame = window.frame(pageCount, at)
        val dots = ExpandingMath.layout(frame, at, dotPx, expandedDotLength.toPx(), spacing.toPx())
        val cross = axis.crossLength / 2f
        for (dot in dots) {
            val thickness = dotPx * dot.scale
            // Shrink the dot itself at the window edges; the expanded part only ever sits away from them.
            val length = thickness + (dot.length - dotPx)
            val center = dot.start + dot.length / 2f
            drawPill(
                axis.rect(center - length / 2f, center + length / 2f, cross - thickness / 2f, cross + thickness / 2f),
                lerp(colors.unselected, colors.selected, dot.selection),
            )
        }
    }
}
