package io.github.halilozel1903.pagerindicator.core

import kotlin.test.Test
import kotlin.test.assertEquals

class ExpandingMathTest {

    private val window = DotWindow.Unlimited

    @Test
    fun currentDotIsExpanded() {
        val frame = window.frame(4, 1f)
        val dots = ExpandingMath.layout(frame, 1f, dotSize = 8f, expandedSize = 24f, spacing = 4f)
        assertEquals(listOf(8f, 24f, 8f, 8f), dots.map { it.length })
        assertEquals(listOf(0f, 12f, 40f, 52f), dots.map { it.start })
        assertEquals(listOf(0f, 1f, 0f, 0f), dots.map { it.selection })
    }

    @Test
    fun extraLengthMovesToTheNextDotWhileSwiping() {
        val frame = window.frame(4, 1.25f)
        val dots = ExpandingMath.layout(frame, 1.25f, dotSize = 8f, expandedSize = 24f, spacing = 4f)
        assertEquals(listOf(8f, 20f, 12f, 8f), dots.map { it.length })
        assertEquals(listOf(0f, 12f, 36f, 52f), dots.map { it.start })
    }

    @Test
    fun totalLengthStaysTheSame() {
        val expected = ExpandingMath.length(window.frame(5, 0f), 8f, 24f, 4f)
        assertEquals(5 * 8f + 4 * 4f + 16f, expected)
        var position = 0f
        while (position <= 4f) {
            val dots = ExpandingMath.layout(window.frame(5, position), position, 8f, 24f, 4f)
            val end = dots.last().start + dots.last().length
            assertEquals(expected, end, 1e-3f)
            position += 0.1f
        }
    }

    @Test
    fun windowScaleIsPassedThrough() {
        val frame = DotWindow(maxVisible = 5).frame(20, 10f)
        val dots = ExpandingMath.layout(frame, 10f, 8f, 24f, 4f)
        assertEquals(frame.dots.map { it.scale }, dots.map { it.scale })
        assertEquals(10, dots.single { it.selection == 1f }.index)
    }
}
