package io.github.halilozel1903.pagerindicator.core

import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNull

class LineAndFractionTest {

    @Test
    fun segmentsShareTheLength() {
        assertEquals(
            listOf(Span(0f, 20f), Span(30f, 50f), Span(60f, 80f), Span(90f, 110f)),
            LineMath.segments(pageCount = 4, length = 110f, gap = 10f),
        )
        assertEquals(0f, LineMath.segmentLength(pageCount = 10, length = 20f, gap = 4f))
    }

    @Test
    fun cumulativeFillGrowsTowardTheNextPage() {
        assertContentEquals(floatArrayOf(1f, 1f, 0f, 0f), LineMath.fills(4, 1f))
        assertContentEquals(floatArrayOf(1f, 1f, 0.5f, 0f), LineMath.fills(4, 1.5f))
        assertContentEquals(floatArrayOf(1f, 1f, 1f, 1f), LineMath.fills(4, 3f))
    }

    @Test
    fun currentFillCrossFades() {
        assertContentEquals(floatArrayOf(0f, 0.75f, 0.25f, 0f), LineMath.fills(4, 1.25f, LineFill.Current))
    }

    @Test
    fun storyFillsUseProgress() {
        assertContentEquals(floatArrayOf(1f, 1f, 0.4f, 0f, 0f), LineMath.storyFills(5, page = 2, progress = 0.4f))
        assertContentEquals(floatArrayOf(0f, 0f), LineMath.storyFills(2, page = 0, progress = Float.NaN))
        assertContentEquals(floatArrayOf(1f, 1f, 1f), LineMath.storyFills(3, page = 9, progress = 1.5f))
    }

    @Test
    fun tapsHitASegment() {
        assertEquals(0, LineMath.segmentAt(5f, 4, 110f, 10f))
        assertEquals(1, LineMath.segmentAt(35f, 4, 110f, 10f))
        assertEquals(3, LineMath.segmentAt(500f, 4, 110f, 10f))
        assertNull(LineMath.segmentAt(5f, 0, 110f, 10f))
    }

    @Test
    fun fractionRollsToTheNextNumber() {
        assertEquals(Roll(current = 3, next = 4, fraction = 0f), FractionMath.roll(2f, 8))
        assertEquals(Roll(current = 3, next = 4, fraction = 0.25f), FractionMath.roll(2.25f, 8))
        assertEquals(Roll(current = 8, next = null, fraction = 0f), FractionMath.roll(7f, 8))
        assertEquals(Roll(current = 0, next = null, fraction = 0f), FractionMath.roll(1f, 0))
        assertEquals("3 / 8", FractionMath.label(2, 8))
        assertEquals("3 of 8", FractionMath.label(2, 8, separator = " of "))
    }

    @Test
    fun autoAdvanceProgressAndNextPage() {
        assertEquals(0.5f, AutoAdvanceMath.progress(0f, elapsedMillis = 2_500, durationMillis = 5_000))
        assertEquals(1f, AutoAdvanceMath.progress(0.8f, elapsedMillis = 2_500, durationMillis = 5_000))
        assertEquals(1f, AutoAdvanceMath.progress(0f, elapsedMillis = 10, durationMillis = 0))
        assertEquals(3, AutoAdvanceMath.nextPage(2, 5, loop = false))
        assertNull(AutoAdvanceMath.nextPage(4, 5, loop = false))
        assertEquals(0, AutoAdvanceMath.nextPage(4, 5, loop = true))
        assertNull(AutoAdvanceMath.nextPage(0, 0, loop = true))
    }
}
