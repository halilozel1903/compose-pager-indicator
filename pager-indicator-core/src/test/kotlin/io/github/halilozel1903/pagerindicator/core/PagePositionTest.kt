package io.github.halilozel1903.pagerindicator.core

import kotlin.test.Test
import kotlin.test.assertEquals

class PagePositionTest {

    @Test
    fun positionAddsTheOffsetFraction() {
        assertEquals(2.25f, PagePosition.of(currentPage = 2, offsetFraction = 0.25f, pageCount = 8))
        // PagerState reports page 3 with a negative offset once a swipe passes halfway.
        assertEquals(2.75f, PagePosition.of(currentPage = 3, offsetFraction = -0.25f, pageCount = 8))
    }

    @Test
    fun positionIsClampedToThePages() {
        assertEquals(0f, PagePosition.of(0, -0.3f, 5))
        assertEquals(4f, PagePosition.of(4, 0.4f, 5))
        assertEquals(0f, PagePosition.clamp(3f, 0))
        assertEquals(0f, PagePosition.clamp(Float.NaN, 5))
    }

    @Test
    fun nearestPageRoundsHalfwayUp() {
        assertEquals(2, PagePosition.nearestPage(2.49f, 8))
        assertEquals(3, PagePosition.nearestPage(2.5f, 8))
        assertEquals(7, PagePosition.nearestPage(42f, 8))
        assertEquals(0, PagePosition.nearestPage(-3f, 8))
    }

    @Test
    fun selectionOfNeighboursAddsUpToOne() {
        assertEquals(0.75f, PagePosition.selection(2, 2.25f))
        assertEquals(0.25f, PagePosition.selection(3, 2.25f))
        assertEquals(0f, PagePosition.selection(4, 2.25f))
        assertEquals(1f, PagePosition.selection(5, 5f))
    }

    @Test
    fun splitSeparatesPageAndFraction() {
        assertEquals(PageSplit(2, 0.5f), PagePosition.split(2.5f, 8))
        assertEquals(PageSplit(7, 0f), PagePosition.split(7f, 8))
        assertEquals(PageSplit(0, 0f), PagePosition.split(-1f, 8))
    }

    @Test
    fun descriptionsSayPageXofY() {
        val descriptions = PageDescriptions()
        assertEquals("Page 3 of 8", descriptions.describe(2, 8))
        assertEquals("Page 8 of 8", descriptions.describe(12, 8))
        val turkish = PageDescriptions(format = { page, count -> "Sayfa ${page + 1} / $count" })
        assertEquals("Sayfa 1 / 4", turkish.describe(0, 4))
    }
}
