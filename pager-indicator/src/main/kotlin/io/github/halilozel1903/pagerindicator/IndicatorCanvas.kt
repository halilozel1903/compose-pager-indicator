package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import io.github.halilozel1903.pagerindicator.core.PagePosition
import kotlin.math.min

/** `currentPage + currentPageOffsetFraction`, kept inside the pages. Read it in a draw lambda to skip recomposition. */
public fun PagerState.indicatorPosition(): Float = PagePosition.of(currentPage, currentPageOffsetFraction, pageCount)

/**
 * Maps the indicator's main axis (along the dots) and cross axis onto the canvas, mirroring horizontal indicators in
 * right-to-left layouts.
 */
internal class Axis(
    private val orientation: IndicatorOrientation,
    private val rtl: Boolean,
    private val width: Float,
    private val height: Float,
) {
    private val horizontal get() = orientation == IndicatorOrientation.Horizontal
    val mainLength: Float get() = if (horizontal) width else height
    val crossLength: Float get() = if (horizontal) height else width

    fun rect(mainStart: Float, mainEnd: Float, crossStart: Float, crossEnd: Float): Rect = when {
        !horizontal -> Rect(crossStart, mainStart, crossEnd, mainEnd)
        rtl -> Rect(width - mainEnd, crossStart, width - mainStart, crossEnd)
        else -> Rect(mainStart, crossStart, mainEnd, crossEnd)
    }

    fun point(main: Float, cross: Float): Offset = when {
        !horizontal -> Offset(cross, main)
        rtl -> Offset(width - main, cross)
        else -> Offset(main, cross)
    }

    fun mainOf(offset: Offset): Float = when {
        !horizontal -> offset.y
        rtl -> width - offset.x
        else -> offset.x
    }
}

/** A size given along the main and cross axes. */
internal fun Modifier.axisSize(orientation: IndicatorOrientation, main: Dp, cross: Dp): Modifier =
    if (orientation == IndicatorOrientation.Horizontal) size(main, cross) else size(cross, main)

/** `count` slots of [slot] with [spacing] between them. */
internal fun slotsLength(count: Int, slot: Dp, spacing: Dp): Dp =
    if (count <= 0) 0.dp else slot * count + spacing * (count - 1)

/**
 * The canvas every indicator draws on: semantics ("Page 3 of 8" plus next and previous actions when clickable), taps
 * mapped through [hitTest] to a page (it gets the distance along the main axis in pixels), and an [Axis] for drawing.
 */
@Composable
internal fun IndicatorCanvas(
    modifier: Modifier,
    sizeModifier: Modifier,
    orientation: IndicatorOrientation,
    pageCount: Int,
    currentPage: Int,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
    hitTest: Density.(axis: Axis, main: Float) -> Int?,
    onDraw: DrawScope.(Axis) -> Unit,
) {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val currentHitTest by rememberUpdatedState(hitTest)
    val currentOnClick by rememberUpdatedState(onPageClick)
    val taps = if (onPageClick != null && pageCount > 0) {
        Modifier.pointerInput(orientation, rtl) {
            detectTapGestures { offset ->
                val axis = Axis(orientation, rtl, size.width.toFloat(), size.height.toFloat())
                val page = currentHitTest(this@pointerInput, axis, axis.mainOf(offset))
                if (page != null) currentOnClick?.invoke(page)
            }
        }
    } else {
        Modifier
    }
    Canvas(
        modifier
            .then(sizeModifier)
            .pageSemantics(currentPage, pageCount, descriptions, onPageClick)
            .then(taps),
    ) {
        onDraw(Axis(orientation, rtl, size.width, size.height))
    }
}

/** Describes the indicator as "Page 3 of 8" and, when it is clickable, offers next and previous page actions. */
internal fun Modifier.pageSemantics(
    currentPage: Int,
    pageCount: Int,
    descriptions: PageDescriptions,
    onPageClick: ((Int) -> Unit)?,
): Modifier = semantics {
    contentDescription = descriptions.describe(currentPage, pageCount)
    if (onPageClick != null && pageCount > 1) {
        customActions = buildList<CustomAccessibilityAction> {
            if (currentPage > 0) {
                add(CustomAccessibilityAction(descriptions.previousPage) { onPageClick(currentPage - 1); true })
            }
            if (currentPage < pageCount - 1) {
                add(CustomAccessibilityAction(descriptions.nextPage) { onPageClick(currentPage + 1); true })
            }
        }
    }
}

/** A rectangle with fully rounded ends. */
internal fun DrawScope.drawPill(rect: Rect, color: Color) {
    if (rect.width <= 0f || rect.height <= 0f) return
    val radius = min(rect.width, rect.height) / 2f
    drawRoundRect(color = color, topLeft = rect.topLeft, size = rect.size, cornerRadius = CornerRadius(radius, radius))
}

internal fun mix(start: Float, stop: Float, fraction: Float): Float = start + (stop - start) * fraction
