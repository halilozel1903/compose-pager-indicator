package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.withFrameNanos
import kotlinx.coroutines.delay

/**
 * Logs `SCENE_READY <scene>` once a few frames have been drawn and the screens have moved their pagers to the scene's
 * fixed offsets, so `scripts/screenshots.sh` captures a settled screen. Everything is generated, so nothing loads.
 */
@Composable
fun SceneReady(scene: Scene) {
    LaunchedEffect(scene) {
        repeat(3) { withFrameNanos { } }
        delay(2_000)
        repeat(3) { withFrameNanos { } }
        logScene("SCENE_READY ${scene.key}")
    }
}
