package io.github.halilozel1903.pagerindicator

import androidx.compose.foundation.pager.PagerState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.halilozel1903.pagerindicator.core.DotWindow
import io.github.halilozel1903.pagerindicator.core.PageDescriptions
import kotlinx.coroutines.launch

/**
 * The colors of an indicator.
 *
 * @property selected The current page's dot, worm, pill, segment fill or number circle.
 * @property unselected The other dots and the empty part of line segments.
 * @property selectedContent Text on the selected color (the current number of [NumberedIndicator]).
 * @property unselectedContent Text on unselected items, and the total of [FractionIndicator].
 * @property container The background of [FractionIndicator].
 */
@Immutable
public data class PagerIndicatorColors(
    val selected: Color,
    val unselected: Color,
    val selectedContent: Color,
    val unselectedContent: Color,
    val container: Color,
)

/** Default sizes, colors and behaviour shared by the indicators. */
public object PagerIndicatorDefaults {
    /** The size of an unselected dot. */
    public val DotSize: Dp = 8.dp

    /** The size of the current dot in [DotsIndicator] and of the jumping dot. */
    public val SelectedDotSize: Dp = 10.dp

    /** The space between dots. */
    public val Spacing: Dp = 8.dp

    /** The length of the current pill in [ExpandingDotsIndicator]. */
    public val ExpandedDotLength: Dp = 24.dp

    /** How high the dot of [JumpingDotIndicator] jumps between pages. */
    public val JumpHeight: Dp = 10.dp

    /** The thickness of [LineIndicator] segments. */
    public val LineThickness: Dp = 4.dp

    /** The gap between [LineIndicator] segments. */
    public val LineGap: Dp = 4.dp

    /** The shortest a [LineIndicator] segment gets when nothing gives the line a length. */
    public val MinSegmentLength: Dp = 16.dp

    /** The diameter of a [NumberedIndicator] circle. */
    public val NumberSize: Dp = 28.dp

    /** The space between [NumberedIndicator] circles. */
    public val NumberSpacing: Dp = 6.dp

    /** Seven dots at most; with more pages the dots scroll and the two at each edge shrink. */
    public val Window: DotWindow = DotWindow(maxVisible = 7, edgeDots = 2, edgeScale = 0.5f)

    /** Five numbers at most, with one shrinking number at each edge. */
    public val NumberedWindow: DotWindow = DotWindow(maxVisible = 5, edgeDots = 1, edgeScale = 0.6f)

    /** English descriptions: "Page 3 of 8". */
    public val Descriptions: PageDescriptions = PageDescriptions()

    /** Colors from the Material 3 color scheme. */
    @Composable
    public fun colors(
        selected: Color = MaterialTheme.colorScheme.primary,
        unselected: Color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.32f),
        selectedContent: Color = MaterialTheme.colorScheme.onPrimary,
        unselectedContent: Color = MaterialTheme.colorScheme.onSurfaceVariant,
        container: Color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ): PagerIndicatorColors = PagerIndicatorColors(selected, unselected, selectedContent, unselectedContent, container)

    /** A click handler that animates [pagerState] to the clicked page. The default for every pager overload. */
    @Composable
    public fun scrollOnClick(pagerState: PagerState): (page: Int) -> Unit {
        val scope = rememberCoroutineScope()
        return remember(pagerState, scope) {
            val onClick: (Int) -> Unit = { page -> scope.launch { pagerState.animateScrollToPage(page) } }
            onClick
        }
    }
}
