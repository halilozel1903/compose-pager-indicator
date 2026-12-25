package io.github.halilozel1903.pagerindicator.sample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier

/**
 * The compose-pager-indicator sample: an onboarding pager, every indicator style on one pager, a 40 page pager with
 * scrolling dot windows, and a gallery of separate pagers on tablets. All art is generated on a Canvas.
 * `scripts/screenshots.sh` starts it with `--es scene <scene>`:
 *
 * - `onboarding`: the onboarding pager on its second page
 * - `styles`: all styles stacked, held mid-swipe at page 3 + 0.4
 * - `many`: 40 pages held at page 18 + 0.3, plus a vertical pager
 * - `tablet-gallery`: the gallery of cards (tablets in landscape)
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val scene = Scene.from(intent.getStringExtra(EXTRA_SCENE))
        setContent {
            SampleTheme(dark = isSystemInDarkTheme()) {
                // The Surface makes text default to onBackground, so it stays readable in dark mode.
                Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
                    SampleApp(scene = scene)
                }
            }
        }
    }

    companion object {
        const val EXTRA_SCENE = "scene"
    }
}
