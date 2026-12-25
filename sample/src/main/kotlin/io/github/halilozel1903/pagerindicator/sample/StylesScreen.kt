package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.DotsIndicator
import io.github.halilozel1903.pagerindicator.ExpandingDotsIndicator
import io.github.halilozel1903.pagerindicator.FractionIndicator
import io.github.halilozel1903.pagerindicator.JumpingDotIndicator
import io.github.halilozel1903.pagerindicator.LineIndicator
import io.github.halilozel1903.pagerindicator.NumberedIndicator
import io.github.halilozel1903.pagerindicator.PagerIndicatorDefaults
import io.github.halilozel1903.pagerindicator.WormIndicator
import io.github.halilozel1903.pagerindicator.rememberAutoAdvance

/**
 * Every style following one pager. Screenshot scenes hold the pager at page 3 + 0.4, so each style shows its
 * in-between state.
 */
@Composable
fun StylesScreen(scene: Scene?) {
    val pagerState = rememberPagerState { 8 }
    if (scene != null) {
        LaunchedEffect(Unit) { pagerState.scrollToPage(SCENE_PAGE, SCENE_OFFSET) }
    }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
    ) {
        ScreenHeader("Indicator styles", "One pager, every style. Drag the cards and they all follow.")
        Spacer(Modifier.height(12.dp))
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth().height(132.dp), pageSpacing = 12.dp) { page ->
            DemoPage(seed = page, label = "Demo ${page + 1}", modifier = Modifier.fillMaxSize())
        }
        Spacer(Modifier.height(8.dp))
        StyleRow("Dots") { DotsIndicator(pagerState) }
        StyleRow("Worm") { WormIndicator(pagerState) }
        StyleRow("Expanding") { ExpandingDotsIndicator(pagerState) }
        StyleRow("Jumping") { JumpingDotIndicator(pagerState) }
        StyleRow("Numbered") { NumberedIndicator(pagerState) }
        StyleRow("Line") { LineIndicator(pagerState, Modifier.fillMaxWidth()) }
        StyleRow("Fraction") { FractionIndicator(pagerState) }
        Spacer(Modifier.height(12.dp))
        StoriesCard(scene = scene, modifier = Modifier.fillMaxWidth().height(150.dp))
    }
}

/**
 * Stories: a pager that moves on by itself every four seconds, with a line indicator that fills with the timer.
 * Screenshot scenes pause it with the current segment 60 % full.
 */
@Composable
fun StoriesCard(scene: Scene?, modifier: Modifier = Modifier) {
    val pagerState = rememberPagerState(initialPage = if (scene != null) 1 else 0) { 5 }
    val autoAdvance = rememberAutoAdvance(pagerState, durationMillis = 4_000L, paused = scene != null, loop = true)
    val progress: () -> Float = if (scene != null) { { 0.6f } } else { { autoAdvance.progress } }
    Box(modifier.clip(RoundedCornerShape(20.dp))) {
        HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
            DemoArt(seed = 20 + page, modifier = Modifier.fillMaxSize())
        }
        LineIndicator(
            pagerState,
            modifier = Modifier.fillMaxWidth().padding(12.dp).align(Alignment.TopCenter),
            progress = progress,
            thickness = 3.dp,
            colors = PagerIndicatorDefaults.colors(selected = Color.White, unselected = Color.White.copy(alpha = 0.4f)),
        )
        Text(
            "Stories: auto-advance",
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .background(Color.Black.copy(alpha = 0.35f), RoundedCornerShape(50))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        )
    }
}
