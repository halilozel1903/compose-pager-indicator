package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.core.FractionMath
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition

/**
 * A "3 / 8" counter. While you drag, the current number rolls up and the next one rolls in. Digits are tabular, so
 * the counter keeps its width.
 *
 * The current number uses [PagerIndicatorColors.selected], the rest [PagerIndicatorColors.unselectedContent], on a
 * [PagerIndicatorColors.container] background.
 */
@Composable
public fun FractionIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
    separator: String = " / ",
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
) {
    FractionIndicatorImpl(
        pageCount = pagerState.pageCount,
        currentPage = pagerState.currentPage,
        position = { pagerState.indicatorPosition() },
        modifier = modifier,
        separator = separator,
        textStyle = textStyle,
        shape = shape,
        contentPadding = contentPadding,
        colors = colors,
        descriptions = descriptions,
    )
}

/** A "3 / 8" counter for [pageCount] pages at [position], not tied to a `PagerState`. */
@Composable
public fun FractionIndicator(
    pageCount: Int,
    position: Float,
    modifier: Modifier = Modifier,
    separator: String = " / ",
    textStyle: TextStyle = MaterialTheme.typography.labelLarge,
    shape: Shape = CircleShape,
    contentPadding: PaddingValues = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
    colors: PagerIndicatorColors = PagerIndicatorDefaults.colors(),
    descriptions: PageDescriptions = PagerIndicatorDefaults.Descriptions,
) {
    FractionIndicatorImpl(
        pageCount = pageCount,
        currentPage = PagePosition.nearestPage(position, pageCount),
        position = { position },
        modifier = modifier,
        separator = separator,
        textStyle = textStyle,
        shape = shape,
        contentPadding = contentPadding,
        colors = colors,
        descriptions = descriptions,
    )
}

@Composable
private fun FractionIndicatorImpl(
    pageCount: Int,
    currentPage: Int,
    position: () -> Float,
    modifier: Modifier,
    separator: String,
    textStyle: TextStyle,
    shape: Shape,
    contentPadding: PaddingValues,
    colors: PagerIndicatorColors,
    descriptions: PageDescriptions,
) {
    val measurer = rememberTextMeasurer()
    val style = remember(textStyle) { textStyle.merge(TextStyle(fontFeatureSettings = "tnum")) }
    // With tabular digits, the page count is as wide as the widest page number.
    val widest = remember(measurer, style, pageCount) { measurer.measure(maxOf(pageCount, 1).toString(), style) }
    val total = remember(measurer, style, pageCount, separator) { measurer.measure("$separator$pageCount", style) }
    val numberWidth = widest.size.width.toFloat()
    val lineHeight = maxOf(widest.size.height, total.size.height).toFloat()
    val density = LocalDensity.current
    Box(
        modifier
            .pageSemantics(currentPage, pageCount, descriptions, onPageClick = null)
            .background(colors.container, shape)
            .padding(contentPadding),
    ) {
        Canvas(
            Modifier.size(
                width = with(density) { (numberWidth + total.size.width).toDp() },
                height = with(density) { lineHeight.toDp() },
            ),
        ) {
            val roll = FractionMath.roll(position(), pageCount)
            clipRect(left = 0f, top = 0f, right = numberWidth, bottom = lineHeight) {
                val current = measurer.measure(roll.current.toString(), style)
                drawText(
                    textLayoutResult = current,
                    color = colors.selected,
                    topLeft = Offset(numberWidth - current.size.width, -roll.fraction * lineHeight),
                )
                val next = roll.next
                if (next != null && roll.fraction > 0f) {
                    val layout = measurer.measure(next.toString(), style)
                    drawText(
                        textLayoutResult = layout,
                        color = colors.selected,
                        topLeft = Offset(numberWidth - layout.size.width, (1f - roll.fraction) * lineHeight),
                    )
                }
            }
            drawText(textLayoutResult = total, color = colors.unselectedContent, topLeft = Offset(numberWidth, 0f))
        }
    }
}
