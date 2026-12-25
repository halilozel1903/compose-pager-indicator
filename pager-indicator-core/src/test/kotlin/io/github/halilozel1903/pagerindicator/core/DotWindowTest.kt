package io.github.halilozel1903.pagerindicator.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNull
import kotlin.test.assertTrue

class DotWindowTest {

    private val window = DotWindow(maxVisible = 5, edgeDots = 2, edgeScale = 0.5f)

    @Test
    fun fewPagesShowEveryDotAtFullSize() {
        val frame = window.frame(pageCount = 4, position = 2.3f)
        assertEquals(0f, frame.start)
        assertEquals(4, frame.visibleSlots)
        assertEquals(listOf(0, 1, 2, 3), frame.dots.map { it.index })
        assertTrue(frame.dots.all { it.scale == 1f })
        assertEquals(listOf(0f, 1f, 2f, 3f), frame.dots.map { it.slot })
    }

    @Test
    fun windowKeepsTheCurrentPageCentered() {
        assertEquals(0f, window.start(pageCount = 20, position = 1f))
        assertEquals(8f, window.start(pageCount = 20, position = 10f))
        assertEquals(8.5f, window.start(pageCount = 20, position = 10.5f))
        assertEquals(15f, window.start(pageCount = 20, position = 19f))
    }

    @Test
    fun edgeDotsShrinkWhenPagesAreHiddenBehindThem() {
        val frame = window.frame(pageCount = 20, position = 10f)
        assertEquals(listOf(8, 9, 10, 11, 12), frame.dots.map { it.index })
        assertEquals(listOf(0.5f, 0.75f, 1f, 0.75f, 0.5f), frame.dots.map { it.scale })
    }

    @Test
    fun noShrinkingAtTheStartOfTheList() {
        val frame = window.frame(pageCount = 20, position = 0f)
        assertEquals(listOf(0, 1, 2, 3, 4), frame.dots.map { it.index })
        // Nothing is hidden before the first dot, so only the end shrinks.
        assertEquals(listOf(1f, 1f, 1f, 0.75f, 0.5f), frame.dots.map { it.scale })
    }

    @Test
    fun scrollingWindowSlidesADotInAndOut() {
        val frame = window.frame(pageCount = 20, position = 10.5f)
        assertEquals(8.5f, frame.start)
        assertEquals(listOf(8, 9, 10, 11, 12, 13), frame.dots.map { it.index })
        val leaving = frame.dots.first()
        assertEquals(-0.5f, leaving.slot)
        assertEquals(0.25f, leaving.scale)
        val entering = frame.dots.last()
        assertEquals(4.5f, entering.slot)
        assertEquals(0.25f, entering.scale)
    }

    @Test
    fun scaleIsContinuousWhileDragging() {
        var previous = window.frame(20, 6f).dots.associate { it.index to it.scale }
        var position = 6f
        while (position < 9f) {
            position += 0.01f
            val current = window.frame(20, position).dots.associate { it.index to it.scale }
            for ((index, scale) in current) {
                val before = previous[index] ?: 0f
                assertTrue(kotlin.math.abs(scale - before) < 0.03f, "dot $index jumped from $before to $scale at $position")
            }
            previous = current
        }
    }

    @Test
    fun tapsHitTheNearestSlot() {
        val frame = window.frame(pageCount = 20, position = 10f)
        // Slots are 10 px with 6 px between them: centers at 5, 21, 37, 53, 69.
        assertEquals(8, frame.indexAt(main = 2f, slotSize = 10f, spacing = 6f))
        assertEquals(10, frame.indexAt(main = 40f, slotSize = 10f, spacing = 6f))
        assertEquals(12, frame.indexAt(main = 80f, slotSize = 10f, spacing = 6f))
        assertEquals(37f, frame.center(2f, slotSize = 10f, spacing = 6f))
        assertEquals(74f, frame.length(slotSize = 10f, spacing = 6f))
    }

    @Test
    fun emptyPagerHasNoDots() {
        val frame = window.frame(pageCount = 0, position = 0f)
        assertTrue(frame.dots.isEmpty())
        assertNull(frame.indexAt(10f, 10f, 6f))
        assertEquals(0f, frame.length(10f, 6f))
    }

    @Test
    fun unlimitedShowsEveryPage() {
        val frame = DotWindow.Unlimited.frame(pageCount = 30, position = 17.5f)
        assertEquals(30, frame.dots.size)
        assertTrue(frame.dots.all { it.scale == 1f })
    }

    @Test
    fun rejectsInvalidSettings() {
        assertFailsWith<IllegalArgumentException> { DotWindow(maxVisible = 0) }
        assertFailsWith<IllegalArgumentException> { DotWindow(edgeScale = 1.5f) }
    }
}
