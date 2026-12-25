package com.thealgothrim.dwellplay.ui

import androidx.compose.ui.graphics.luminance
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.ui.theme.Colors
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.ui.theme.ThemeState

/*
 * DwellPlay's surfaces. Everything is one soft material lit from the top left. What can be pressed
 * stands out of it, what holds something (a track, a field, a chosen tab's trough) is pressed into
 * it, and a press pushes a key in. The accent is the only colour, on what is on, chosen or primary.
 */

/** Room taken from the foot of a page by what stands there: the slot, or the slab for what is playing. */
@Immutable
data class ChromeInsets(val bottom: Dp = 0.dp)

val LocalChromeInsets = staticCompositionLocalOf { ChromeInsets() }

/** Horizontal gutters for a page. */
@Composable
fun Modifier.gutters(): Modifier = padding(horizontal = LocalDims.current.gutter)

/**
 * The one drawing behind every surface. [level] is 1 raised, 0 flush, -1 pressed in, and anything
 * between while it moves; it is read while drawing, so a press never recomposes. A flush surface has
 * no fill of its own unless it is [accent]. [colors] draws in another theme's material.
 */
fun Modifier.relief(shape: Shape, depth: Dp = 5.dp, accent: Boolean = false, colors: Colors? = null, level: () -> Float): Modifier {
  fun c() = colors ?: ThemeState.theme.colors
  return dropShadow(shape) {
        val up = level().coerceIn(0f, 1f)
        color = c().shade
        radius = depth.toPx() * 2f
        offset = Offset(depth.toPx(), depth.toPx()) * up
        alpha = up
      }
      .dropShadow(shape) {
        val up = level().coerceIn(0f, 1f)
        color = c().light
        radius = depth.toPx()
        offset = Offset(-depth.toPx(), -depth.toPx()) * (0.45f * up)
        // Kept short and faint: a wide one reads as a glow around the key, not as light on it.
        alpha = up * if (accent) 0.2f else 0.5f
      }
      .drawWithCache {
        val outline = shape.createOutline(size, layoutDirection, this)
        val end = Offset(size.width, size.height)
        val k = c()
        val face = Brush.linearGradient(listOf(k.faceTop, k.faceBottom), Offset.Zero, end)
        val key = Brush.linearGradient(listOf(k.accentTop, k.accentBottom), Offset.Zero, end)
        val rim = Brush.linearGradient(0f to Color.White.copy(alpha = if (accent) 0.28f else 0.10f), 0.55f to Color.Transparent, start = Offset.Zero, end = end)
        val line = Stroke(1.dp.toPx())
        onDrawBehind {
          val l = level()
          if (accent) drawOutline(outline, key)
          else {
            if (l > 0f) drawOutline(outline, face, alpha = l.coerceAtMost(1f))
            if (l < 0f) drawOutline(outline, k.well, alpha = (-l).coerceAtMost(1f))
          }
          if (l > 0f) drawOutline(outline, rim, alpha = l.coerceAtMost(1f), style = line)
        }
      }
      .innerShadow(shape) {
        val down = (-level()).coerceIn(0f, 1f)
        color = c().shade
        radius = depth.toPx() * 1.6f
        offset = Offset(depth.toPx(), depth.toPx()) * 0.7f
        alpha = down * if (accent) 0.55f else 1f
      }
      .innerShadow(shape) {
        val down = (-level()).coerceIn(0f, 1f)
        color = c().light
        radius = depth.toPx() * 1.2f
        offset = Offset(-depth.toPx(), -depth.toPx()) * 0.45f
        alpha = down * if (accent) 0f else 0.5f
      }
}

/** A surface standing out of the material. */
fun Modifier.raised(shape: Shape, depth: Dp = 5.dp, accent: Boolean = false, colors: Colors? = null): Modifier =
    relief(shape, depth, accent, colors) { 1f }

/** A surface pressed into the material: tracks, fields and troughs. */
fun Modifier.sunken(shape: Shape, depth: Dp = 4.dp, colors: Colors? = null): Modifier = relief(shape, depth, false, colors) { -1f }

/**
 * A surface that answers a press by sinking. [rest] is where it sits untouched: 1 raised, 0 flush
 * (icons that share a slab), -1 already in.
 */
@Composable
fun Modifier.key(shape: Shape, interaction: InteractionSource, rest: Float = 1f, depth: Dp = 5.dp, accent: Boolean = false): Modifier {
  val pressed by interaction.collectIsPressedAsState()
  val level = animateFloatAsState(if (pressed) -1f else rest, tween(if (pressed) 80 else 200), label = "key")
  return relief(shape, depth, accent) { level.value }
}

/** A raised slab that holds other things: notices, pop-ups, a source. */
fun Modifier.panel(corner: Dp): Modifier = raised(RoundedCornerShape(corner), depth = 6.dp)

/**
 * An icon standing slightly off its surface: the glyph with a soft shade to the lower right, the
 * same light as everything else. Same call as Material's, so every icon in the app gets it.
 */
@Composable
fun Icon(imageVector: ImageVector, contentDescription: String?, modifier: Modifier = Modifier, tint: Color = LocalContentColor.current) {
  val painter = rememberVectorPainter(imageVector)
  val spoken = if (contentDescription == null) Modifier else Modifier.semantics { this.contentDescription = contentDescription; role = Role.Image }
  Box(
      modifier.then(spoken).defaultMinSize(24.dp, 24.dp).drawBehind {
        val side = size.minDimension
        val at = Offset((size.width - side) / 2, (size.height - side) / 2)
        // A dark glyph on a light key is cut into it: its lower edge catches light instead of casting shade.
        val dark = tint.luminance() < 0.2f
        val drop = side / if (dark) 30f else 20f
        translate(at.x + drop, at.y + drop * 1.3f) { with(painter) { draw(Size(side, side), alpha = (if (dark) 0.32f else 0.6f) * tint.alpha, colorFilter = ColorFilter.tint(if (dark) Color.White else Palette.Shade)) } }
        translate(at.x, at.y) { with(painter) { draw(Size(side, side), colorFilter = ColorFilter.tint(tint)) } }
      }
  )
}

/** An icon in its own round seat, raised or pressed in, where it stands for a thing and is no button. */
@Composable
fun IconSeat(icon: ImageVector, modifier: Modifier = Modifier, size: Dp = LocalDims.current.touch * 0.9f, tint: Color = Palette.AccentInk, up: Boolean = false) {
  Box(modifier.size(size).then(if (up) Modifier.raised(CircleShape, 6.dp) else Modifier.sunken(CircleShape, 3.dp)), contentAlignment = Alignment.Center) {
    Icon(icon, null, tint = tint, modifier = Modifier.size(size * 0.5f))
  }
}
