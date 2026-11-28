package com.thealgothrim.dwellplay.ui.theme

import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thealgothrim.dwellplay.core.policy.Screen

/** The two looks. Crimson is DwellPlay's own; Doom came over from DepartPlay. */
enum class AppTheme(val label: String, val blurb: String) {
  CRIMSON("Crimson", "Graphite and Algothrim crimson."),
  DOOM("Doom", "Cloak black and stained-glass green.");

  val colors: Colors
    get() =
        when (this) {
          CRIMSON -> CrimsonColors
          DOOM -> DoomColors
        }

  companion object {
    /** Unknown or missing names fall back to Crimson, so an old or edited prefs file never breaks the app. */
    fun from(name: String?): AppTheme = entries.firstOrNull { it.name == name } ?: CRIMSON
  }
}

/**
 * One theme's colours. Both are dark cinema: near-black depth, neutral readable content, the accent
 * for intent (progress, selection, primary actions), never for small text. Safety is never colour alone.
 */
@Immutable
data class Colors(
    val canvas: Color,
    val canvasRaised: Color,
    val surface: Color,
    val surfaceHigh: Color,
    val surfaceTop: Color,
    val hairline: Color,
    val text: Color,
    val text2: Color,
    val text3: Color,
    val accent: Color,
    val onAccent: Color,
) {
  val glass: Color get() = surface.copy(alpha = 0.92f)
  val accentSoft: Color get() = accent.copy(alpha = 0.14f)
  val scrim: Color get() = canvas.copy(alpha = 0.9f)
}

val CrimsonColors =
    Colors(
        canvas = Color(0xFF08090B),
        canvasRaised = Color(0xFF101115),
        surface = Color(0xFF17181C),
        surfaceHigh = Color(0xFF222329),
        surfaceTop = Color(0xFF2D2E35),
        hairline = Color(0x18F2F2F2),
        text = Color(0xFFF2F2F2),
        text2 = Color(0xFFA9ABB2),
        text3 = Color(0xFF94969F),
        accent = Color(0xFFC9183C),
        onAccent = Color(0xFFF2F2F2),
    )

/** Doctor Doom: a green-black cloak and the stained-glass green, as on his Fire TV theme. */
val DoomColors =
    Colors(
        canvas = Color(0xFF070C08),
        canvasRaised = Color(0xFF0D140F),
        surface = Color(0xFF141C16),
        surfaceHigh = Color(0xFF1D271F),
        surfaceTop = Color(0xFF27332A),
        hairline = Color(0x18EEF2EC),
        text = Color(0xFFEEF2EC),
        text2 = Color(0xFFA6AEA5),
        text3 = Color(0xFF929A91),
        accent = Color(0xFF6FCB45),
        // The green is light, so text on it is the cloak's black, not white (contrast 9.6:1).
        onAccent = Color(0xFF070C08),
    )

/**
 * The theme in use, for the whole app. Phone and car windows share it, so a change in Settings on
 * either screen moves both. Snapshot state: anything that reads a colour during composition, layout
 * or drawing is redrawn when it changes, which is what lets [Palette] stay a plain object.
 */
object ThemeState {
  var theme by mutableStateOf(AppTheme.CRIMSON)
}

/**
 * The current theme's colours, under the names every screen already uses. Read them in composable
 * code or in drawing; never capture one in a long-lived value, or it misses a theme change.
 */
object Palette {
  private val c: Colors get() = ThemeState.theme.colors
  val Canvas: Color get() = c.canvas
  val CanvasRaised: Color get() = c.canvasRaised
  val Surface: Color get() = c.surface
  val SurfaceHigh: Color get() = c.surfaceHigh
  val SurfaceTop: Color get() = c.surfaceTop
  val Glass: Color get() = c.glass
  val Hairline: Color get() = c.hairline
  val Text: Color get() = c.text
  val Text2: Color get() = c.text2
  val Text3: Color get() = c.text3
  val Accent: Color get() = c.accent
  val OnAccent: Color get() = c.onAccent
  val AccentSoft: Color get() = c.accentSoft
  val Warning = Color(0xFFFFB85C)
  val Error = Color(0xFFFF6B6B)
  val Scrim: Color get() = c.scrim
}

/** Sizes that change between a phone and a car screen (Google's automotive numbers for the car). */
@Immutable
data class Dims(
    /** Smallest touch target: 76dp in a car. */
    val touch: Dp,
    /** The main play button. */
    val play: Dp,
    val iconLarge: Dp,
    val icon: Dp,
    val iconSmall: Dp,
    val gutter: Dp,
    val gap: Dp,
    val section: Dp,
    val cardWidth: Dp,
    val corner: Dp,
    val sheetCorner: Dp,
    val rail: Dp,
)

@Immutable
data class DwellType(
    val hero: TextStyle,
    val heading: TextStyle,
    val title: TextStyle,
    val body: TextStyle,
    val meta: TextStyle,
    val button: TextStyle,
    val small: TextStyle,
)

private fun style(size: TextUnit, color: Color, weight: FontWeight = FontWeight.Normal, line: TextUnit = size * 1.25f) =
    TextStyle(fontSize = size, fontWeight = weight, lineHeight = line, color = color)

val CarDims = Dims(76.dp, 88.dp, 44.dp, 36.dp, 24.dp, 32.dp, 24.dp, 36.dp, 336.dp, 12.dp, 24.dp, 128.dp)
val PhoneDims = Dims(48.dp, 72.dp, 28.dp, 24.dp, 20.dp, 20.dp, 12.dp, 28.dp, 248.dp, 12.dp, 24.dp, 88.dp)

/** Car: 32sp headings, 28sp titles, 24sp is the floor for anything that matters. */
fun carType(c: Colors) =
    DwellType(
        hero = style(40.sp, c.text, FontWeight.Medium),
        heading = style(32.sp, c.text, FontWeight.Medium),
        title = style(28.sp, c.text, FontWeight.Medium),
        body = style(24.sp, c.text),
        meta = style(24.sp, c.text2),
        button = style(24.sp, c.text, FontWeight.Medium),
        small = style(24.sp, c.text2),
    )

fun phoneType(c: Colors) =
    DwellType(
        hero = style(28.sp, c.text, FontWeight.Medium),
        heading = style(22.sp, c.text, FontWeight.Medium),
        title = style(16.sp, c.text, FontWeight.Medium),
        body = style(16.sp, c.text),
        meta = style(14.sp, c.text2),
        button = style(16.sp, c.text, FontWeight.Medium),
        small = style(12.sp, c.text2),
    )

val LocalDims = staticCompositionLocalOf { PhoneDims }
val LocalType = staticCompositionLocalOf { phoneType(CrimsonColors) }
val LocalScreen = staticCompositionLocalOf { Screen.PHONE }

val Screen.isCar: Boolean
  get() = this != Screen.PHONE

/**
 * Android Auto gives a parked app a display 1.31 times denser than the head unit's own (262 dpi
 * against 200 on the Curvv preset, measured on the head unit 2026-09-30). It does that so
 * phone-sized buttons become car-sized. DwellPlay's car layout is car-sized already, so it lays out
 * at the head unit's own scale, the one Android Auto draws its own screens at.
 */
const val ANDROID_AUTO_ZOOM = 1.31f

/**
 * The two top corners where Android Auto draws its own buttons over a parked app for a few seconds
 * (a back arrow on the left, "Exit" on the right). Nothing of ours that can be tapped goes there.
 * All zero on the phone and on Android Automotive OS.
 */
@Immutable
data class HostCorners(val start: Dp = 0.dp, val end: Dp = 0.dp, val height: Dp = 0.dp)

val LocalHostCorners = staticCompositionLocalOf { HostCorners() }
private val AndroidAutoCorners = HostCorners(start = 88.dp, end = 168.dp, height = 80.dp)

@Composable
fun DwellTheme(screen: Screen, content: @Composable () -> Unit) {
  val car = screen.isCar
  val theme = ThemeState.theme
  val c = theme.colors
  val type = remember(car, theme) { if (car) carType(c) else phoneType(c) }
  val colors =
      darkColorScheme(
          primary = c.accent,
          onPrimary = c.onAccent,
          secondary = c.accent,
          onSecondary = c.onAccent,
          background = c.canvas,
          onBackground = c.text,
          surface = c.surface,
          onSurface = c.text,
          surfaceVariant = c.surfaceHigh,
          onSurfaceVariant = c.text2,
          surfaceContainer = c.surface,
          surfaceContainerHigh = c.surfaceHigh,
          surfaceContainerHighest = c.surfaceTop,
          outline = c.hairline,
          outlineVariant = c.hairline,
          error = Palette.Error,
      )
  val typography =
      Typography(
          displaySmall = type.hero,
          headlineSmall = type.heading,
          titleLarge = type.title,
          titleMedium = type.title,
          bodyLarge = type.body,
          bodyMedium = type.body,
          bodySmall = type.meta,
          labelLarge = type.button,
          labelMedium = type.small,
      )
  val real = LocalDensity.current
  val density = if (screen == Screen.ANDROID_AUTO) Density(real.density / ANDROID_AUTO_ZOOM, real.fontScale) else real
  MaterialTheme(colorScheme = colors, typography = typography) {
    CompositionLocalProvider(
        LocalDensity provides density,
        LocalDims provides if (car) CarDims else PhoneDims,
        LocalType provides type,
        LocalScreen provides screen,
        LocalHostCorners provides if (screen == Screen.ANDROID_AUTO) AndroidAutoCorners else HostCorners(),
        LocalContentColor provides c.text,
        content = content,
    )
  }
}
