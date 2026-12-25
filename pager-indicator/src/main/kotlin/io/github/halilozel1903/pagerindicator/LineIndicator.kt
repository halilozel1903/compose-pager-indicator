package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.LineFill
import io.github.halilozel1903.pagerindicator.core.LineMath
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * A line split into one segment per page, like the bars at the top of stories. It takes the length its modifier gives
 * it (for example `Modifier.fillMaxWidth()`), or [PagerIndicatorDefaults.MinSegmentLength] per segment otherwise.
 *
 * Without [progress], segments fill as you swipe according to [fill]. With [progress] (see [rememberAutoAdvance]), the
 * segments before the current page are full, the current one is `progress()` full and the rest are empty.
 *
 * @param progress How far through the current page an auto-advancing pager is, from 0 to 1. Read while drawing.
 * @param onPageClick Called with the tapped segment; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun LineIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    fill: LineFill = LineFill.Cumulative,
    progress: (() -> Float)? = null,
    thickness: Dp = PagerIndicatorDefaults.LineThickness,
    gap: Dp = PagerIndicatorDefaults.LineGap,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    LineIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        fill = fill,
        progress = progress,
        thickness = thickness,
        gap = gap,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/** A segmented line for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun LineIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    fill: LineFill = LineFill.Cumulative,
    progress: (() -> Float)? = null,
    thickness: Dp = PagerIndicatorDefaults.LineThickness,
    gap: Dp = PagerIndicatorDefaults.LineGap,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    LineIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        fill = fill,
        progress = progress,
        thickness = thickness,
        gap = gap,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun LineIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    fill: LineFill,
    progress: (() -> Float)?,
    thickness: Dp,
    gap: Dp,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    val minLength = slotsLength(pageCount, PagerIndicatorDefaults.MinSegmentLength, gap)
    val sizeModifier = if (orientation == IndicatorOrientation.Horizontal) {
        Modifier.defaultMinSize(minWidth = minLength).height(thickness)
    } else {
        Modifier.defaultMinSize(minHeight = minLength).width(thickness)
    }
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = sizeModifier,
        orientation = orientation,
        pageCount = pageCount,
        currentPage = currentPage,
        descriptions = descriptions,
        onPageClick = onPageClick,
        hitTest = { axis, main -> LineMath.segmentAt(main, pageCount, axis.mainLength, gap.toPx()) },
    ) { axis ->
        val at = position()
        val segments = LineMath.segments(pageCount, axis.mainLength, gap.toPx())
        val fills = if (progress != null) {
            LineMath.storyFills(pageCount, PagePosition.nearestPage(at, pageCount), progress())
        } else {
            LineMath.fills(pageCount, at, fill)
        }
        val crossLength = axis.crossLength
        segments.forEachIndexed { index, segment ->
            val track = axis.rect(segment.start, segment.end, 0f, crossLength)
            val amount = fills[index]
            if (progress == null && fill == LineFill.Current) {
                drawPill(track, lerp(colors.unselected, colors.selected, amount))
                return@forEachIndexed
            }
            drawPill(track, colors.unselected)
            if (amount <= 0f) return@forEachIndexed
            // Clip the fill to the rounded segment so a short fill keeps the segment's shape.
            val radius = minOf(track.width, track.height) / 2f
            val shape = Path().apply { addRoundRect(RoundRect(track, CornerRadius(radius, radius))) }
            clipPath(shape) {
                val filled = axis.rect(segment.start, segment.start + segment.length * amount, 0f, crossLength)
                drawRect(color = colors.selected, topLeft = filled.topLeft, size = filled.size)
            }
        }
    }
}
