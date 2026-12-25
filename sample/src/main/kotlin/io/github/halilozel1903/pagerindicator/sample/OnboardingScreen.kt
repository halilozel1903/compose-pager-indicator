package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.ExpandingDotsIndicator
import kotlinx.coroutines.launch

private class OnboardingPage(val title: String, val body: String, val art: Int)

/** Placeholder onboarding copy for a demo; it describes the library, not a real product. */
private val OnboardingPages = listOf(
    OnboardingPage(
        "Swipe to explore",
        "Every page has a generated illustration. Drag slowly and watch the indicator follow your finger.",
        art = 0,
    ),
    OnboardingPage(
        "Dots that keep up",
        "Indicators read the pager's offset on every frame, so they move with the drag instead of jumping when it ends.",
        art = 9,
    ),
    OnboardingPage(
        "Tap to jump",
        "Tap any dot to scroll straight to its page. TalkBack reads the indicator as \"Page 3 of 4\".",
        art = 14,
    ),
    OnboardingPage(
        "That's the demo",
        "This onboarding uses placeholder text and Canvas art. Start over, or try the other tabs.",
        art = 3,
    ),
)

/** A classic onboarding flow: a pager, expanding dots, and Skip, Back and Next buttons. */
@Composable
fun OnboardingScreen(scene: Scene?, wide: Boolean) {
    val pagerState = rememberPagerState(initialPage = if (scene == Scene.Onboarding) 1 else 0) { OnboardingPages.size }
    val scope = rememberCoroutineScope()
    val last = OnboardingPages.lastIndex
    Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            Modifier.fillMaxWidth().padding(start = 24.dp, end = 12.dp, top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Demo onboarding",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f),
            )
            TextButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(last) } },
                enabled = pagerState.currentPage < last,
            ) { Text("Skip") }
        }
        HorizontalPager(state = pagerState, modifier = Modifier.weight(1f).fillMaxWidth()) { index ->
            val page = OnboardingPages[index]
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    Modifier.widthIn(max = if (wide) 560.dp else 600.dp).fillMaxSize().padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DemoArt(
                        seed = page.art,
                        modifier = Modifier.weight(1f).fillMaxWidth().clip(RoundedCornerShape(28.dp)),
                    )
                    Spacer(Modifier.height(28.dp))
                    Text(page.title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Text(
                        page.body,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 12.dp),
                    )
                }
            }
        }
        ExpandingDotsIndicator(pagerState, modifier = Modifier.padding(top = 24.dp, bottom = 8.dp))
        Row(
            Modifier.widthIn(max = 600.dp).fillMaxWidth().padding(horizontal = 24.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = { scope.launch { pagerState.animateScrollToPage(pagerState.currentPage - 1) } },
                enabled = pagerState.currentPage > 0,
            ) { Text("Back") }
            Button(
                onClick = {
                    val target = if (pagerState.currentPage < last) pagerState.currentPage + 1 else 0
                    scope.launch { pagerState.animateScrollToPage(target) }
                },
            ) { Text(if (pagerState.currentPage < last) "Next" else "Start over") }
        }
    }
}
