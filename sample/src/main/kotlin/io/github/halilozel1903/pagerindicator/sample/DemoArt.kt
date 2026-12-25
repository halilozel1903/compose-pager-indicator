package io.github.halilozel1903.pagerindicator.sample

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp

/** The colors of one generated illustration. */
private class ArtPalette(val skyTop: Color, val skyBottom: Color, val sun: Color, val far: Color, val near: Color)

private val Palettes = listOf(
    ArtPalette(Color(0xFF4F57A9), Color(0xFF9EA3F0), Color(0xFFFFC56E), Color(0xFF6E73C9), Color(0xFF2E3482)),
    ArtPalette(Color(0xFF0F6E78), Color(0xFF7FD3CF), Color(0xFFFFF1B8), Color(0xFF2E9A9C), Color(0xFF0B4A51)),
    ArtPalette(Color(0xFFA0412B), Color(0xFFFFB49C), Color(0xFFFFE7A3), Color(0xFFD9694C), Color(0xFF6B2416)),
    ArtPalette(Color(0xFF1E2A44), Color(0xFF55608A), Color(0xFFF3D27A), Color(0xFF3C4A75), Color(0xFF141C30)),
    ArtPalette(Color(0xFF5C7F3A), Color(0xFFC9E4A0), Color(0xFFFFF4C2), Color(0xFF7FA653), Color(0xFF34501D)),
    ArtPalette(Color(0xFF7A3E8E), Color(0xFFE2B3EE), Color(0xFFFFD6A0), Color(0xFFA766BB), Color(0xFF4B2059)),
)

/**
 * A generated illustration: hills, waves, a planet or stacked cards in one of six palettes, picked by [seed]. All
 * sample art is drawn here; there are no bitmap assets.
 */
@Composable
fun DemoArt(seed: Int, modifier: Modifier = Modifier) {
    val palette = Palettes[seed.mod(Palettes.size)]
    Canvas(modifier) {
        drawRect(Brush.verticalGradient(listOf(palette.skyTop, palette.skyBottom)))
        // Moves the sun or planet a little per seed so neighbouring pages differ.
        val shift = ((seed * 37).mod(10)) / 10f
        when (seed.mod(4)) {
            0 -> hills(palette, shift)
            1 -> waves(palette, shift)
            2 -> orbit(palette, shift)
            else -> cards(palette, shift)
        }
    }
}

/** [DemoArt] in a rounded card with a "Demo" label, as a pager page. */
@Composable
fun DemoPage(seed: Int, label: String, modifier: Modifier = Modifier) {
    Box(modifier.clip(RoundedCornerShape(20.dp))) {
        DemoArt(seed, Modifier.fillMaxSize())
        Text(
            label,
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

private fun DrawScope.hills(palette: ArtPalette, shift: Float) {
    val w = size.width
    val h = size.height
    drawCircle(palette.sun, radius = h * 0.16f, center = Offset(w * (0.25f + 0.5f * shift), h * 0.34f))
    val far = Path().apply {
        moveTo(0f, h * 0.68f)
        cubicTo(w * 0.2f, h * 0.48f, w * 0.4f, h * 0.5f, w * 0.58f, h * 0.62f)
        cubicTo(w * 0.75f, h * 0.72f, w * 0.88f, h * 0.5f, w, h * 0.56f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(far, palette.far)
    val near = Path().apply {
        moveTo(0f, h * 0.84f)
        cubicTo(w * 0.3f, h * 0.66f, w * 0.55f, h * 0.9f, w * 0.78f, h * 0.76f)
        cubicTo(w * 0.88f, h * 0.7f, w * 0.95f, h * 0.74f, w, h * 0.78f)
        lineTo(w, h)
        lineTo(0f, h)
        close()
    }
    drawPath(near, palette.near)
}

private fun DrawScope.waves(palette: ArtPalette, shift: Float) {
    val w = size.width
    val h = size.height
    drawCircle(palette.sun, radius = h * 0.13f, center = Offset(w * (0.3f + 0.4f * shift), h * 0.3f))
    listOf(0.55f to palette.far.copy(alpha = 0.7f), 0.68f to palette.far, 0.8f to palette.near).forEachIndexed { i, (top, color) ->
        val wave = Path().apply {
            moveTo(0f, h * top)
            val crest = h * 0.06f
            val segments = 3
            for (s in 0 until segments) {
                val x0 = w * s / segments
                val x1 = w * (s + 1) / segments
                val dir = if ((s + i) % 2 == 0) -1f else 1f
                cubicTo(x0 + (x1 - x0) / 3f, h * top + crest * dir, x0 + (x1 - x0) * 2f / 3f, h * top + crest * dir, x1, h * top)
            }
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(wave, color)
    }
}

private fun DrawScope.orbit(palette: ArtPalette, shift: Float) {
    val w = size.width
    val h = size.height
    for (i in 0 until 14) {
        val x = w * ((i * 0.37f + shift) % 1f)
        val y = h * ((i * 0.53f + 0.1f) % 0.9f)
        drawCircle(Color.White.copy(alpha = 0.55f), radius = if (i % 3 == 0) 2.5f * density else 1.5f * density, center = Offset(x, y))
    }
    val center = Offset(w * (0.38f + 0.24f * shift), h * 0.52f)
    val radius = h * 0.24f
    drawCircle(palette.far, radius = radius, center = center)
    drawCircle(palette.sun.copy(alpha = 0.35f), radius = radius * 0.55f, center = center + Offset(-radius * 0.3f, -radius * 0.3f))
    rotate(degrees = -18f, pivot = center) {
        drawOval(
            color = palette.sun,
            topLeft = Offset(center.x - radius * 1.7f, center.y - radius * 0.38f),
            size = Size(radius * 3.4f, radius * 0.76f),
            style = Stroke(width = 4f * density),
        )
    }
    drawCircle(palette.near, radius = h * 0.06f, center = Offset(w * 0.82f, h * 0.24f))
}

private fun DrawScope.cards(palette: ArtPalette, shift: Float) {
    val w = size.width
    val h = size.height
    drawCircle(palette.sun.copy(alpha = 0.8f), radius = h * 0.1f, center = Offset(w * (0.7f + 0.2f * shift), h * 0.22f))
    val cardW = w * 0.42f
    val cardH = h * 0.46f
    val colors = listOf(palette.far.copy(alpha = 0.6f), palette.far, palette.near)
    colors.forEachIndexed { i, color ->
        val left = w * 0.18f + i * w * 0.1f
        val top = h * 0.3f + i * h * 0.08f
        drawRoundRect(color, topLeft = Offset(left, top), size = Size(cardW, cardH), cornerRadius = CornerRadius(14f * density))
    }
    val left = w * 0.38f
    val top = h * 0.46f
    drawRoundRect(Color.White.copy(alpha = 0.85f), Offset(left + cardW * 0.1f, top + cardH * 0.18f), Size(cardW * 0.6f, cardH * 0.1f), CornerRadius(8f * density))
    drawRoundRect(Color.White.copy(alpha = 0.55f), Offset(left + cardW * 0.1f, top + cardH * 0.36f), Size(cardW * 0.4f, cardH * 0.08f), CornerRadius(8f * density))
}
