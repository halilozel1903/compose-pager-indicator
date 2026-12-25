package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.DotsIndicator
import io.github.halilozel1903.pagerindicator.ExpandingDotsIndicator
import io.github.halilozel1903.pagerindicator.FractionIndicator
import io.github.halilozel1903.pagerindicator.JumpingDotIndicator
import io.github.halilozel1903.pagerindicator.LineIndicator
import io.github.halilozel1903.pagerindicator.NumberedIndicator
import io.github.halilozel1903.pagerindicator.PagerIndicatorDefaults
import io.github.halilozel1903.pagerindicator.WormIndicator
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation

private class GalleryItem(val title: String, val caption: String, val content: @Composable () -> Unit)

private val PagerHeight = 88.dp
private val IndicatorHeight = 40.dp

/**
 * The tablet layout of the Styles tab: a grid of cards, each its own pager with one indicator, including a vertical
 * pager, a right-to-left pager, a 60 page pager and stories. Screenshot scenes hold every pager at page 3 + 0.4.
 */
@Composable
fun GalleryScreen(scene: Scene?) {
    val items = listOf<GalleryItem>(
        GalleryItem("Dots", "Size and color blend while dragging") { CardPager(scene, seed = 0) { DotsIndicator(it) } },
        GalleryItem("Worm", "The head leads, the tail follows") { CardPager(scene, seed = 6) { WormIndicator(it) } },
        GalleryItem("Expanding", "The pill hands over its length") {
            CardPager(scene, seed = 12) { ExpandingDotsIndicator(it) }
        },
        GalleryItem("Jumping", "Arcs over the dots") { CardPager(scene, seed = 18) { JumpingDotIndicator(it) } },
        GalleryItem("Line", "Fills toward the next page") {
            CardPager(scene, seed = 24) { LineIndicator(it, Modifier.fillMaxWidth().padding(horizontal = 8.dp)) }
        },
        GalleryItem("Numbered", "Tap a number to jump to it") { CardPager(scene, seed = 30) { NumberedIndicator(it) } },
        GalleryItem("Fraction", "Numbers roll while swiping") { CardPager(scene, seed = 36) { FractionIndicator(it) } },
        GalleryItem("Stories", "Auto-advances every 4 seconds") {
            StoriesCard(scene, Modifier.fillMaxWidth().height(PagerHeight + IndicatorHeight))
        },
        GalleryItem("Vertical", "VerticalPager with vertical styles") { VerticalCard(scene) },
        GalleryItem("Right to left", "Mirrors in RTL layouts") {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                Column { CardPager(scene, seed = 42) { WormIndicator(it) } }
            }
        },
        GalleryItem("60 pages", "Seven dots with shrinking edges") {
            CardPager(scene, seed = 48, pageCount = 60, page = 23) { DotsIndicator(it) }
        },
        GalleryItem("Custom", "Your own colors and sizes") {
            CardPager(scene, seed = 54) {
                val tertiary = MaterialTheme.colorScheme.tertiary
                WormIndicator(
                    it,
                    dotSize = 12.dp,
                    spacing = 10.dp,
                    colors = PagerIndicatorDefaults.colors(selected = tertiary, unselected = tertiary.copy(alpha = 0.25f)),
                )
            }
        },
    )
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        ScreenHeader("Indicator gallery", "Every card is its own pager with generated demo art. Swipe any of them.")
        items.chunked(4).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                row.forEach { item -> GalleryCard(item, Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun GalleryCard(item: GalleryItem, modifier: Modifier = Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(12.dp),
    ) {
        Text(item.title, style = MaterialTheme.typography.titleSmall)
        Text(item.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(8.dp))
        item.content()
    }
}

/** A horizontal pager of demo art with [indicator] centered under it. */
@Composable
private fun CardPager(
    scene: Scene?,
    seed: Int,
    pageCount: Int = 6,
    page: Int = SCENE_PAGE,
    indicator: @Composable (PagerState) -> Unit,
) {
    val pagerState = rememberPagerState { pageCount }
    if (scene != null) {
        LaunchedEffect(Unit) { pagerState.scrollToPage(page, SCENE_OFFSET) }
    }
    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().height(PagerHeight), pageSpacing = 8.dp) { index ->
        DemoPage(seed = seed + index, label = "Demo ${index + 1}", modifier = Modifier.fillMaxSize())
    }
    Box(Modifier.fillMaxWidth().height(IndicatorHeight), contentAlignment = Alignment.Center) { indicator(pagerState) }
}

@Composable
private fun VerticalCard(scene: Scene?) {
    val pagerState = rememberPagerState { 6 }
    if (scene != null) {
        LaunchedEffect(Unit) { pagerState.scrollToPage(SCENE_PAGE, SCENE_OFFSET) }
    }
    Row(Modifier.fillMaxWidth().height(PagerHeight + IndicatorHeight), verticalAlignment = Alignment.CenterVertically) {
        VerticalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxHeight(), pageSpacing = 8.dp) { index ->
            DemoPage(seed = 60 + index, label = "Demo ${index + 1}", modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.width(16.dp))
        WormIndicator(pagerState, orientation = IndicatorOrientation.Vertical)
        Spacer(Modifier.width(12.dp))
        ExpandingDotsIndicator(pagerState, orientation = IndicatorOrientation.Vertical)
        Spacer(Modifier.width(4.dp))
    }
}
