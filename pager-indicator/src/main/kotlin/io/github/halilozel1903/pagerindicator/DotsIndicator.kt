package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.Dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * Classic dots. The current dot grows to [selectedDotSize] and takes the selected color, and both blend into the next
 * dot while you drag. With more pages than [window] allows, the dots scroll and the edge dots shrink.
 *
 * @param pagerState The pager to follow. Its position is read while drawing, so dragging redraws without recomposing.
 * @param onPageClick Called with the tapped page; scrolls the pager by default. Pass null to turn taps off.
 */
@Composable
public fun DotsIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    selectedDotSize: Dp = PagerIndicatorDefaults.SelectedDotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = PagerIndicatorDefaults.scrollOnClick(pagerState),
) {
    DotsIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        selectedDotSize = selectedDotSize,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

/**
 * Classic dots for [pageCount] pages at [position] (`2.5f` is halfway between the third and fourth page), for pagers
 * other than `HorizontalPager` or for driving the indicator yourself.
 */
@Composable
public fun DotsIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    orientation: IndicatorOrientation = IndicatorOrientation.Horizontal,
    dotSize: Dp = PagerIndicatorDefaults.DotSize,
    selectedDotSize: Dp = PagerIndicatorDefaults.SelectedDotSize,
    spacing: Dp = PagerIndicatorDefaults.Spacing,
    window: DotWindow = PagerIndicatorDefaults.Window,
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
    onPageClick: ((page: Int) -> Unit)? = null,
) {
    DotsIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        orientation = orientation,
        dotSize = dotSize,
        selectedDotSize = selectedDotSize,
        spacing = spacing,
        window = window,
        colors = colors,
        descriptions = descriptions,
        onPageClick = onPageClick,
    )
}

@Composable
private fun DotsIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    orientation: IndicatorOrientation,
    dotSize: Dp,
    selectedDotSize: Dp,
    spacing: Dp,
    window: DotWindow,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
) {
    val slot = maxOf(dotSize, selectedDotSize)
    IndicatorCanvas(
        modifier = modifier,
        sizeModifier = Modifier.axisSize(orientation, slotsLength(window.visibleSlots(pageCount), slot, spacing), slot),
        orientation = orientation,
        pageCount = pageCount,
        currentPage = currentPage,
        descriptions = descriptions,
        onPageClick = onPageClick,
        hitTest = { _, main ->
            window.frame(pageCount, position()).indexAt(main, slot.toPx(), spacing.toPx())
        },
    ) { axis ->
        val slotPx = slot.toPx()
        val spacingPx = spacing.toPx()
        val dotPx = dotSize.toPx()
        val selectedPx = selectedDotSize.toPx()
        val at = position()
        val frame = window.frame(pageCount, at)
        val cross = axis.crossLength / 2f
        for (dot in frame.dots) {
            val selection = PagePosition.selection(dot.index, at)
            val diameter = mix(dotPx, selectedPx, selection) * dot.scale
            drawCircle(
                color = lerp(colors.unselected, colors.selected, selection),
                radius = diameter / 2f,
                center = axis.point(frame.center(dot.slot, slotPx, spacingPx), cross),
            )
        }
    }
}
