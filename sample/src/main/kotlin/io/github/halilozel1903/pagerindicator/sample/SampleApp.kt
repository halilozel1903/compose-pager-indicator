package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

/** A bottom bar on phones and a navigation rail on screens 840 dp and wider. */
@Composable
fun SampleApp(scene: Scene?) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 840.dp
        var tab by rememberSaveable { mutableStateOf(scene?.tab ?: if (wide) Tab.Styles else Tab.Welcome) }
        if (scene != null) SceneReady(scene)
        if (wide) {
            Row(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                NavigationRail(Modifier.fillMaxHeight()) {
                    Tab.entries.forEach { entry ->
                        NavigationRailItem(
                            selected = tab == entry,
                            onClick = { tab = entry },
                            icon = { TabIcon(entry) },
                            label = { Text(entry.label) },
                        )
                    }
                }
                VerticalDivider()
                Box(Modifier.fillMaxSize()) { TabContent(tab, wide = true, scene = scene) }
            }
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        Tab.entries.forEach { entry ->
                            NavigationBarItem(
                                selected = tab == entry,
                                onClick = { tab = entry },
                                icon = { TabIcon(entry) },
                                label = { Text(entry.label) },
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) { TabContent(tab, wide = false, scene = scene) }
            }
        }
    }
}

@Composable
private fun TabContent(tab: Tab, wide: Boolean, scene: Scene?) {
    when (tab) {
        Tab.Welcome -> OnboardingScreen(scene = scene, wide = wide)
        Tab.Styles -> if (wide) GalleryScreen(scene = scene) else StylesScreen(scene = scene)
        Tab.Many -> ManyPagesScreen(scene = scene, wide = wide)
    }
}

@Composable
private fun TabIcon(tab: Tab) {
    val icon: ImageVector = when (tab) {
        Tab.Welcome -> DemoIcons.Sparkle
        Tab.Styles -> DemoIcons.Dots
        Tab.Many -> DemoIcons.Grid
    }
    Image(icon, contentDescription = null, colorFilter = ColorFilter.tint(LocalContentColor.current), modifier = Modifier.size(24.dp))
}
