<p align="center">
  <img src="docs/banner.svg" alt="compose-pager-indicator: pager indicators for Jetpack Compose" width="100%">
</p>

<p align="center">
  <a href="https://github.com/halilozel1903/compose-pager-indicator/actions/workflows/ci.yml"><img src="https://github.com/halilozel1903/compose-pager-indicator/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="https://jitpack.io/#halilozel1903/compose-pager-indicator"><img src="https://jitpack.io/v/halilozel1903/compose-pager-indicator.svg" alt="JitPack"></a>
  <img src="https://img.shields.io/badge/Kotlin-2.5-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin 2.5">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-BOM%202026.12-4285F4?logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/minSdk-24-3DDC84?logo=android&logoColor=white" alt="minSdk 24">
  <img src="https://img.shields.io/badge/phone%20%26%20tablet-ready-4F57A9" alt="Phone and tablet">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="MIT License"></a>
</p>

**compose-pager-indicator** gives Jetpack Compose pagers seven indicator styles: dots, worm, expanding, jumping, line (with a stories-style auto-advance mode), fraction ("3 / 8") and numbered. Each one reads `PagerState.currentPage + currentPageOffsetFraction` while drawing, so it moves with your finger instead of jumping when the swipe ends, and dragging redraws the indicator without recomposing it. Each style also has an overload that takes a page count and a `Float` position, so you can use it without a pager. Long pagers get a scrolling window of dots with shrinking edges. Indicators can be vertical, mirror in right-to-left layouts, scroll the pager when you tap a dot, and read as "Page 3 of 8" in TalkBack. The geometry lives in a pure Kotlin module with unit tests.

```kotlin
val pagerState = rememberPagerState { pages.size }

HorizontalPager(state = pagerState) { page -> PageContent(pages[page]) }
WormIndicator(pagerState)            // or DotsIndicator, ExpandingDotsIndicator, JumpingDotIndicator,
                                     // LineIndicator, FractionIndicator, NumberedIndicator
```

## Screenshots

CI captures these from the sample app on Android emulators. **All content in the sample is generated demo content:** the illustrations are drawn on a `Canvas` in [`DemoArt.kt`](sample/src/main/kotlin/io/github/halilozel1903/pagerindicator/sample/DemoArt.kt), the pages are labeled "Demo 1", "Demo photo 18" and so on, and the onboarding text is placeholder copy about the library. No real photos, products or people appear. Screenshot scenes hold their pagers at fixed positions so the in-between states are always the same: the styles screen sits 40 % of the way from page 3 to page 4.

| Onboarding | All styles, mid-swipe | 40 pages |
| :---: | :---: | :---: |
| <img src="docs/screenshots/phone-onboarding.png" alt="A demo onboarding screen on its second page, Dots that keep up, with a generated landscape illustration, expanding dots and Back and Next buttons" width="250"> | <img src="docs/screenshots/phone-styles.png" alt="One pager of demo cards held between page 3 and page 4, with dots, worm, expanding, jumping, numbered, line and fraction indicators stacked below it, each showing its in-between state, and a stories card with a segmented progress line" width="250"> | <img src="docs/screenshots/phone-many.png" alt="A pager of 40 demo photos with dots, worm, expanding and numbered indicators whose windows have scrolled to page 18 and whose edge dots shrink, an 18 / 40 counter rolling toward 19, and a vertical pager with vertical dots, worm and jumping indicators" width="250"> |

**Tablet:** on a Pixel Tablet in landscape the Styles tab becomes a gallery. Every card is its own pager: the seven styles, stories, a vertical pager, a right-to-left pager, 60 pages and custom colors.

<img src="docs/screenshots/tablet-gallery.png" alt="A tablet in landscape with a navigation rail and a grid of twelve cards, each a small pager of demo art with a different indicator held mid-swipe" width="800">

## Styles

| Composable | What it draws |
| --- | --- |
| `DotsIndicator` | Dots. The current dot grows and takes the selected color; both blend into the next dot while dragging. |
| `WormIndicator` | A worm over the track dots. Its leading end stretches to the next dot in the first half of a swipe and its tail follows in the second half. |
| `ExpandingDotsIndicator` | The current dot is a pill. It hands its length to the next dot while dragging, so the total length stays the same. |
| `JumpingDotIndicator` | A dot that jumps in an arc from page to page, highest halfway through the swipe. |
| `LineIndicator` | One segment per page. Segments fill up to the current page (`LineFill.Cumulative`) or only the current one lights up (`LineFill.Current`). With `progress`, it works like stories. |
| `FractionIndicator` | A "3 / 8" counter whose number rolls to the next one while dragging. Digits are tabular, so it keeps its width. |
| `NumberedIndicator` | Numbered circles. The fill moves to the next number while dragging. |

## Features

- **Follows the drag.** Every style is a pure function of the pager position, read in the draw phase. There are no internal animations to lag behind or to finish after the pager has settled.
- **Not tied to the pager.** Every indicator has a `(pageCount: Int, position: Float)` overload for `VerticalPager`-like custom layouts, carousels, tests or previews. `position = 2.5f` is halfway between the third and fourth page.
- **Large page counts.** `DotWindow(maxVisible = 7, edgeDots = 2, edgeScale = 0.5f)` keeps the current page centered in a window that glides with the drag, and shrinks the dots near an edge that has more pages behind it. Dots, worm, expanding, jumping and numbered all use it. `DotWindow.Unlimited` turns it off.
- **Vertical and right to left.** `orientation = IndicatorOrientation.Vertical` lays indicators out top to bottom for a `VerticalPager`. Horizontal indicators mirror automatically in RTL layouts, like `HorizontalPager` does.
- **Tap to scroll.** Tapping a dot, segment or number animates the pager to that page. Pass `onPageClick = null` to turn it off, or your own handler.
- **Accessibility.** Each indicator is one node described as "Page 3 of 8", with "Previous page" and "Next page" actions when it is clickable. Pass `PageDescriptions(format = { page, count -> ... })` to translate it.
- **Stories.** `rememberAutoAdvance(pagerState, durationMillis = 5_000)` moves the pager on by itself, pauses while the user drags, and gives the `LineIndicator` its progress. It counts frame time itself, so it keeps its pace when the system animation scale is changed.
- **Material 3 defaults.** Colors come from the color scheme and can be changed per indicator with `PagerIndicatorDefaults.colors(...)`.
- **Pure Kotlin core** (`compose-pager-indicator-core`): positions, dot windows, worm, expanding, jump, line and fraction math, hit testing and descriptions, all unit tested.

## Installation

Add JitPack to `settings.gradle.kts`:

```kotlin
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}
```

Then add the dependency:

```kotlin
dependencies {
    implementation("com.github.halilozel1903.compose-pager-indicator:compose-pager-indicator:1.0.0")

    // Pure Kotlin geometry only (no Android, no Compose):
    // implementation("com.github.halilozel1903.compose-pager-indicator:compose-pager-indicator-core:1.0.0")
}
```

> The build is also set up for Maven Central (`io.github.halilozel1903:compose-pager-indicator`) through the vanniktech publish plugin.

## Usage

**Onboarding**

```kotlin
val pagerState = rememberPagerState { onboardingPages.size }

Column {
    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page -> OnboardingPage(page) }
    ExpandingDotsIndicator(
        pagerState,
        modifier = Modifier.align(Alignment.CenterHorizontally).padding(16.dp),
    )
}
```

**Long pagers**

```kotlin
WormIndicator(
    pagerState,                                         // 40 pages
    window = DotWindow(maxVisible = 9, edgeDots = 2, edgeScale = 0.4f),
)
```

**Vertical**

```kotlin
Row {
    VerticalPager(state = pagerState, modifier = Modifier.weight(1f)) { page -> Card(page) }
    DotsIndicator(pagerState, orientation = IndicatorOrientation.Vertical)
}
```

**Stories**

```kotlin
val pagerState = rememberPagerState { stories.size }
val autoAdvance = rememberAutoAdvance(pagerState, durationMillis = 5_000L, paused = isHolding, loop = false)

Box {
    HorizontalPager(state = pagerState) { page -> Story(stories[page]) }
    LineIndicator(
        pagerState,
        modifier = Modifier.fillMaxWidth().padding(12.dp),
        progress = { autoAdvance.progress },
        colors = PagerIndicatorDefaults.colors(selected = Color.White, unselected = Color.White.copy(alpha = 0.4f)),
    )
}
```

**Without a pager**

```kotlin
var position by remember { mutableFloatStateOf(0f) }   // from your own scroll state
DotsIndicator(pageCount = 5, position = position, onPageClick = { page -> scrollTo(page) })
FractionIndicator(pageCount = 5, position = position)
```

### Parameters

Every indicator takes either `pagerState: PagerState` or `pageCount: Int, position: Float`, then:

| Parameter | Default | Styles | What it does |
| --- | --- | --- | --- |
| `modifier` | `Modifier` | all | Applied before the indicator's own size |
| `orientation` | `Horizontal` | all but fraction | `Horizontal` or `Vertical` |
| `dotSize` | `8.dp` | dots, worm, expanding, jumping | Unselected dot size |
| `selectedDotSize` | `10.dp` | dots, jumping | Current dot size |
| `wormThickness` | `dotSize` | worm | How thick the worm is |
| `expandedDotLength` | `24.dp` | expanding | Length of the current pill |
| `jumpHeight` | `10.dp` | jumping | How high the dot jumps |
| `spacing` | `8.dp` (`6.dp` numbered) | dot styles, numbered | Space between dots |
| `window` | 7 dots (5 numbers) | dot styles, numbered | `DotWindow`: visible count and edge shrinking |
| `fill` | `Cumulative` | line | `LineFill.Cumulative` or `LineFill.Current` |
| `progress` | `null` | line | `() -> Float` for stories mode |
| `thickness`, `gap` | `4.dp`, `4.dp` | line | Segment thickness and gap |
| `size`, `borderWidth`, `textStyle` | `28.dp`, `1.dp`, `labelMedium` | numbered | Circle size, ring and number style |
| `separator`, `textStyle`, `shape`, `contentPadding` | `" / "`, `labelLarge`, pill | fraction | Counter text and container |
| `colors` | `PagerIndicatorDefaults.colors()` | all | Selected, unselected, content and container colors |
| `descriptions` | English | all | `PageDescriptions`: "Page 3 of 8", action labels |
| `onPageClick` | scrolls the pager (`null` without a pager) | all but fraction | Tap handler; `null` turns taps off |

### Other API

| API | What it does |
| --- | --- |
| `rememberAutoAdvance(pagerState, durationMillis, paused, loop)` | Stories timer; `AutoAdvanceState.progress` goes from 0 to 1 per page |
| `PagerIndicatorDefaults` | Sizes, windows, `colors()`, `scrollOnClick(pagerState)` |
| `PagerState.indicatorPosition()` | `currentPage + currentPageOffsetFraction`, kept inside the pages |
| `PageDescriptions(format, nextPage, previousPage)` | Accessibility strings, translatable |

## The core module

`compose-pager-indicator-core` doesn't depend on Android or Compose. The composables are built on it, and you can use it to build your own indicator:

```kotlin
PagePosition.of(currentPage = 3, offsetFraction = -0.25f, pageCount = 8)  // 2.75
PagePosition.selection(index = 3, position = 2.75f)                       // 0.75
WormMath.span(2.25f, pageCount = 8)                                       // Span(2.0, 2.5): head leads
WormMath.span(2.75f, pageCount = 8)                                       // Span(2.5, 3.0): tail follows
DotWindow(maxVisible = 5).frame(pageCount = 20, position = 10f).dots      // pages 8..12, scales 0.5, 0.75, 1, 0.75, 0.5
ExpandingMath.layout(frame, 1.25f, dotSize = 8f, expandedSize = 24f, spacing = 4f)
JumpMath.frame(2.5f, pageCount = 5)                                       // Jump(2.5, lift = 1.0)
LineMath.fills(4, 1.5f)                                                   // 1, 1, 0.5, 0
LineMath.storyFills(5, page = 2, progress = 0.4f)                         // 1, 1, 0.4, 0, 0
FractionMath.roll(2.25f, pageCount = 8)                                   // Roll(3, next = 4, fraction = 0.25)
PageDescriptions().describe(2, 8)                                         // "Page 3 of 8"
```

## Sample app

The `sample` module has three tabs, all with generated demo art:

- **Welcome**: a demo onboarding flow with expanding dots and Skip, Back and Next buttons.
- **Styles**: one pager followed by every style, plus a stories card that auto-advances. On screens 840 dp and wider it becomes a gallery of twelve cards, each its own pager (vertical, right to left, 60 pages and custom colors among them).
- **Many pages**: 40 demo photos with scrolling dot windows, and a vertical pager with vertical indicators.

The sample opens a fixed screen from an intent extra, which `scripts/screenshots.sh` uses:

```bash
./gradlew :sample:installDebug
adb shell am start -n io.github.halilozel1903.pagerindicator.sample/.MainActivity --es scene styles
```

`scene` is one of `onboarding`, `styles`, `many` or `tablet-gallery`. Each scene moves its pagers to a fixed offset, pauses the stories timer and logs `SCENE_READY <scene>` once it has settled. CI waits for that line, captures the phone scenes on a Pixel 7 and `tablet-gallery` on a Pixel Tablet in landscape, checks each capture for the screen's text and fails on blank images.

## Project structure

| Module | What it is |
| --- | --- |
| `pager-indicator-core` | Pure Kotlin: positions, dot windows, worm, expanding, jump, line and fraction math. Published as `compose-pager-indicator-core` |
| `pager-indicator` | Compose: the seven indicators, `rememberAutoAdvance`, `PagerIndicatorDefaults`. Published as `compose-pager-indicator` |
| `sample` | Onboarding, all styles, many pages and a tablet gallery, with screenshot scenes |

## Tech stack

Kotlin 2.5 · AGP 9.5 with built-in Kotlin · Gradle 9.9 · Jetpack Compose (BOM 2026.12) and Material 3 · `HorizontalPager` / `VerticalPager` and `Canvas` drawing · GitHub Actions with Android emulators

## License

MIT. See [LICENSE](LICENSE).
