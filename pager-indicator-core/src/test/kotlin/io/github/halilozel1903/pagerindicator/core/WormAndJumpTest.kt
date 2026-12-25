package io.github.halilozel1903.pagerindicator.core

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class WormAndJumpTest {

    @Test
    fun wormRestsOnTheCurrentPage() {
        assertEquals(Span(3f, 3f), WormMath.span(3f, 8))
        assertEquals(Span(7f, 7f), WormMath.span(9f, 8))
    }

    @Test
    fun headLeadsInTheFirstHalf() {
        assertEquals(Span(2f, 2.5f), WormMath.span(2.25f, 8))
        assertEquals(Span(2f, 3f), WormMath.span(2.5f, 8))
    }

    @Test
    fun tailFollowsInTheSecondHalf() {
        assertEquals(Span(2.5f, 3f), WormMath.span(2.75f, 8))
        val almost = WormMath.span(2.99f, 8)
        assertEquals(3f, almost.end)
        assertTrue(almost.start > 2.95f)
    }

    @Test
    fun wormNeverInvertsAndIsContinuous() {
        var previous = WormMath.span(0f, 6)
        var position = 0f
        while (position < 5f) {
            position += 0.005f
            val span = WormMath.span(position, 6)
            assertTrue(span.start <= span.end)
            assertTrue(span.length <= 1f + 1e-4f)
            assertTrue(kotlin.math.abs(span.start - previous.start) < 0.02f, "tail jumped at $position")
            assertTrue(kotlin.math.abs(span.end - previous.end) < 0.02f, "head jumped at $position")
            previous = span
        }
    }

    @Test
    fun jumpingDotArcsBetweenPages() {
        assertEquals(Jump(2f, 0f), JumpMath.frame(2f, 5))
        val halfway = JumpMath.frame(2.5f, 5)
        assertEquals(2.5f, halfway.position)
        assertEquals(1f, halfway.lift, 1e-5f)
        assertEquals(JumpMath.frame(1.25f, 5).lift, JumpMath.frame(1.75f, 5).lift, 1e-5f)
        assertEquals(0f, JumpMath.frame(10f, 5).lift)
    }
}
