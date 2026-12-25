package io.github.halilozel1903.pagerindicator.sample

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.DotsIndicator
import io.github.halilozel1903.pagerindicator.ExpandingDotsIndicator
import io.github.halilozel1903.pagerindicator.FractionIndicator
import io.github.halilozel1903.pagerindicator.JumpingDotIndicator
import io.github.halilozel1903.pagerindicator.NumberedIndicator
import io.github.halilozel1903.pagerindicator.WormIndicator
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.IndicatorOrientation

/**
 * 40 pages: the dot windows scroll with the pager and shrink their edge dots. Below it, a vertical pager with vertical
 * indicators. Screenshot scenes hold the pagers at page 18 + 0.3 and page 13 + 0.5.
 */
@Composable
fun ManyPagesScreen(scene: Scene?, wide: Boolean) {
    val photos = rememberPagerState { 40 }
    val vertical = rememberPagerState { 30 }
    if (scene != null) {
        LaunchedEffect(Unit) {
            photos.scrollToPage(17, 0.3f)
            vertical.scrollToPage(12, 0.5f)
        }
    }
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            Modifier
                .widthIn(max = if (wide) 640.dp else 600.dp)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
        ) {
            ScreenHeader("40 demo photos", "Past a few dots the window scrolls with the pager and its edge dots shrink.")
            Spacer(Modifier.height(12.dp))
            HorizontalPager(state = photos, modifier = Modifier.fillMaxWidth().height(150.dp), pageSpacing = 12.dp) { page ->
                DemoPage(seed = page + 3, label = "Demo photo ${page + 1}", modifier = Modifier.fillMaxSize())
            }
            Spacer(Modifier.height(8.dp))
            StyleRow("Dots, 7") { DotsIndicator(photos) }
            StyleRow("Worm, 9") { WormIndicator(photos, window = DotWindow(maxVisible = 9)) }
            StyleRow("Expanding, 5") { ExpandingDotsIndicator(photos, window = DotWindow(maxVisible = 5)) }
            StyleRow("Numbered, 5") { NumberedIndicator(photos) }
            StyleRow("Fraction") { FractionIndicator(photos) }
            Spacer(Modifier.height(12.dp))
            Text("Vertical", style = MaterialTheme.typography.titleSmall)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth().height(170.dp), verticalAlignment = Alignment.CenterVertically) {
                VerticalPager(state = vertical, modifier = Modifier.weight(1f).fillMaxHeight(), pageSpacing = 8.dp) { page ->
                    DemoPage(seed = page + 11, label = "Demo ${page + 1} of 30", modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(20.dp))
                DotsIndicator(vertical, orientation = IndicatorOrientation.Vertical)
                Spacer(Modifier.width(16.dp))
                WormIndicator(vertical, orientation = IndicatorOrientation.Vertical)
                Spacer(Modifier.width(16.dp))
                JumpingDotIndicator(vertical, orientation = IndicatorOrientation.Vertical)
                Spacer(Modifier.width(8.dp))
            }
        }
    }
}
