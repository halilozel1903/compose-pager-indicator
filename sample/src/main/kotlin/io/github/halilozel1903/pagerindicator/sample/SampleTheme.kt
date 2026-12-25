package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** An indigo theme with a coral accent for the sample. */
@Composable
fun SampleTheme(dark: Boolean, content: @Composable () -> Unit) {
    val colors = if (dark) {
        darkColorScheme(
            primary = Color(0xFFBFC2FF),
            onPrimary = Color(0xFF1E2578),
            primaryContainer = Color(0xFF363E90),
            onPrimaryContainer = Color(0xFFE0E0FF),
            secondary = Color(0xFFC5C4DD),
            onSecondary = Color(0xFF2E2F42),
            secondaryContainer = Color(0xFF444559),
            onSecondaryContainer = Color(0xFFE2E0F9),
            tertiary = Color(0xFFFFB4A3),
            onTertiary = Color(0xFF5F1606),
            tertiaryContainer = Color(0xFF7E2C19),
            onTertiaryContainer = Color(0xFFFFDAD2),
            background = Color(0xFF131318),
            onBackground = Color(0xFFE4E1E9),
            surface = Color(0xFF131318),
            onSurface = Color(0xFFE4E1E9),
            surfaceVariant = Color(0xFF46464F),
            onSurfaceVariant = Color(0xFFC7C5D0),
            surfaceContainerLowest = Color(0xFF0E0E13),
            surfaceContainerLow = Color(0xFF1B1B21),
            surfaceContainer = Color(0xFF1F1F25),
            surfaceContainerHigh = Color(0xFF2A292F),
            surfaceContainerHighest = Color(0xFF35343A),
            outline = Color(0xFF91909A),
            outlineVariant = Color(0xFF46464F),
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF4F57A9),
            onPrimary = Color.White,
            primaryContainer = Color(0xFFE0E0FF),
            onPrimaryContainer = Color(0xFF060E62),
            secondary = Color(0xFF5C5D72),
            onSecondary = Color.White,
            secondaryContainer = Color(0xFFE2E0F9),
            onSecondaryContainer = Color(0xFF191A2C),
            tertiary = Color(0xFFA0412B),
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFFFDAD2),
            onTertiaryContainer = Color(0xFF3D0600),
            background = Color(0xFFFBF8FF),
            onBackground = Color(0xFF1B1B21),
            surface = Color(0xFFFBF8FF),
            onSurface = Color(0xFF1B1B21),
            surfaceVariant = Color(0xFFE3E1EC),
            onSurfaceVariant = Color(0xFF46464F),
            surfaceContainerLowest = Color(0xFFFFFFFF),
            surfaceContainerLow = Color(0xFFF5F2FA),
            surfaceContainer = Color(0xFFEFEDF4),
            surfaceContainerHigh = Color(0xFFE9E7EF),
            surfaceContainerHighest = Color(0xFFE4E1E9),
            outline = Color(0xFF777680),
            outlineVariant = Color(0xFFC7C5D0),
        )
    }
    MaterialTheme(colorScheme = colors, content = content)
}
