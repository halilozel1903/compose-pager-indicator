package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * Numbered circles, one per page. The current number is filled with the selected color, and the fill passes to the
 * next number while you drag. With more pages than [window] allows, the numbers scroll and the edge ones shrink.
 *
 * @param onPageClick Called with the tapped page; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun NumberedIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    size: Dp = PagerIndicatorDefaults.NumberSize,
    spacing: Dp = PagerIndicatorDefaults.NumberSpacing,
    borderWidth: Dp = 1.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    window: DotWindow = PagerIndicatorDefaults.NumberedWindow,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    NumberedIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        size = size,
        spacing = spacing,
        borderWidth = borderWidth,
        textStyle = textStyle,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/** Numbered circles for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun NumberedIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    size: Dp = PagerIndicatorDefaults.NumberSize,
    spacing: Dp = PagerIndicatorDefaults.NumberSpacing,
    borderWidth: Dp = 1.dp,
    textStyle: TextStyle = MaterialTheme.typography.labelMedium,
    window: DotWindow = PagerIndicatorDefaults.NumberedWindow,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    NumberedIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        size = size,
        spacing = spacing,
        borderWidth = borderWidth,
        textStyle = textStyle,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun NumberedIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    size: Dp,
    spacing: Dp,
    borderWidth: Dp,
    textStyle: TextStyle,
    window: DotWindow,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    // Enough cache for every visible number plus the ones sliding in and out.
    val measurer = rememberTextMeasurer(cacheSize = 24)
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = Modifier.axisSize(orientation, slotsLength(window.visibleSlots(pageCount), size, spacing), size),
        orientation = orientation,
        pageCount = pageCount,
        currentPage = currentPage,
        descriptions = descriptions,
        onPageClick = onPageClick,
        hitTest = { _, main -> window.frame(pageCount, position()).indexAt(main, size.toPx(), spacing.toPx()) },
    ) { axis ->
        val sizePx = size.toPx()
        val spacingPx = spacing.toPx()
        val strokePx = borderWidth.toPx()
        val at = position()
        val frame = window.frame(pageCount, at)
        val cross = axis.crossLength / 2f
        for (dot in frame.dots) {
            val selection = PagePosition.selection(dot.index, at)
            val center = axis.point(frame.center(dot.slot, sizePx, spacingPx), cross)
            val radius = sizePx * dot.scale / 2f
            if (selection < 1f && strokePx > 0f) {
                drawCircle(
                    color = colors.unselected,
                    radius = radius - strokePx / 2f,
                    center = center,
                    alpha = 1f - selection,
                    style = Stroke(width = strokePx),
                )
            }
            if (selection > 0f) {
                drawCircle(color = colors.selected, radius = radius, center = center, alpha = selection)
            }
            val label = measurer.measure((dot.index + 1).toString(), textStyle)
            scale(scale = dot.scale, pivot = center) {
                drawText(
                    textLayoutResult = label,
                    color = lerp(colors.unselectedContent, colors.selectedContent, selection),
                    topLeft = Offset(center.x - label.size.width / 2f, center.y - label.size.height / 2f),
                )
            }
        }
    }
}
