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

/** The looks in Settings. The first is DwellPlay's own; the names are stored, so they never change. */
enum class AppTheme(val label: String, val blurb: String) {
  CHAMPAGNE("Champagne Gold", "Warm graphite, soft gold"),
  ICE("Ice Blue", "Cool graphite, clear blue"),
  TITANIUM("Titanium Silver", "Neutral graphite, no colour"),
  AMBER("Warm Amber", "Warm graphite, lamp light"),
  VIOLET("Electric Violet", "Violet graphite, bright violet"),
  CRIMSON("Crimson", "The Algothrim's own red"),
  DOOM("Doom", "Cloak and stained-glass green");

  val colors: Colors
    get() =
        when (this) {
          CHAMPAGNE -> ChampagneColors
          ICE -> IceColors
          TITANIUM -> TitaniumColors
          AMBER -> AmberColors
          VIOLET -> VioletColors
          CRIMSON -> CrimsonColors
          DOOM -> DoomColors
        }

  companion object {
    /** Unknown or missing names fall back to the default, so an old or edited prefs file never breaks the app. */
    fun from(name: String?): AppTheme = entries.firstOrNull { it.name == name } ?: CHAMPAGNE
  }
}

/**
 * One theme's colours. Each is a single soft material: [canvas], the [light] and [shade] that raise
 * things out of it, and the [well] things are pressed into. It is a mid dark on purpose: on near-black
 * the shade has nowhere to go and the relief disappears. The accent is for intent (progress,
 * selection, primary actions), never for small text. Safety is never colour alone.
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
    /** The lit edge, to the upper left of anything raised. */
    val light: Color,
    /** The cast shade, to the lower right. */
    val shade: Color,
    /** A raised face runs from this at the top left to [faceBottom]. */
    val faceTop: Color,
    val faceBottom: Color,
    /** The floor of anything pressed in. */
    val well: Color,
    /** The outline of a text field: 3:1 against the canvas, since a soft shadow alone can't show where to type. */
    val edge: Color,
    /** The accent for icons and thin lines straight on the material, light enough to read there. */
    val accentInk: Color,
    val accentTop: Color,
    val accentBottom: Color,
) {
  val scrim: Color get() = canvas.copy(alpha = 0.9f)
}

// The palettes come from tools/icon/themes.py (--kotlin), which also checks their contrast and draws
// the launcher and splash art from the same numbers. Change them there.

val ChampagneColors =
    Colors(
        canvas = Color(0xFF262321),
        canvasRaised = Color(0xFF2A2725),
        surface = Color(0xFF2A2725),
        surfaceHigh = Color(0xFF302D2B),
        surfaceTop = Color(0xFF393634),
        hairline = Color(0x18F4F2F1),
        text = Color(0xFFF4F2F1),
        text2 = Color(0xFFB9B5B2),
        text3 = Color(0xFF9E9A98),
        accent = Color(0xFFC9AD7F),
        onAccent = Color(0xFF13100D),
        light = Color(0xFF3E3A37),
        shade = Color(0xFF0E0C0A),
        faceTop = Color(0xFF302D2B),
        faceBottom = Color(0xFF211E1C),
        well = Color(0xFF1D1A18),
        edge = Color(0xFF7C7875),
        accentInk = Color(0xFFC9AD7F),
        accentTop = Color(0xFFD8BB8D),
        accentBottom = Color(0xFFB19668),
    )

val IceColors =
    Colors(
        canvas = Color(0xFF1F2429),
        canvasRaised = Color(0xFF23282D),
        surface = Color(0xFF23282D),
        surfaceHigh = Color(0xFF292F34),
        surfaceTop = Color(0xFF32373D),
        hairline = Color(0x18F0F3F5),
        text = Color(0xFFF0F3F5),
        text2 = Color(0xFFB0B7BD),
        text3 = Color(0xFF959CA2),
        accent = Color(0xFF8ABCE8),
        onAccent = Color(0xFF0A1117),
        light = Color(0xFF353B42),
        shade = Color(0xFF090D10),
        faceTop = Color(0xFF292F34),
        faceBottom = Color(0xFF1A1F24),
        well = Color(0xFF171C20),
        edge = Color(0xFF737A80),
        accentInk = Color(0xFF8ABCE8),
        accentTop = Color(0xFF98CAF7),
        accentBottom = Color(0xFF73A4CF),
    )

val TitaniumColors =
    Colors(
        canvas = Color(0xFF222425),
        canvasRaised = Color(0xFF262729),
        surface = Color(0xFF262729),
        surfaceHigh = Color(0xFF2D2E30),
        surfaceTop = Color(0xFF353739),
        hairline = Color(0x18F2F2F3),
        text = Color(0xFFF2F2F3),
        text2 = Color(0xFFB4B6B8),
        text3 = Color(0xFF9A9B9E),
        accent = Color(0xFFD1D5DB),
        onAccent = Color(0xFF0F1113),
        light = Color(0xFF393B3D),
        shade = Color(0xFF0B0C0E),
        faceTop = Color(0xFF2C2E30),
        faceBottom = Color(0xFF1E1F21),
        well = Color(0xFF1A1B1D),
        edge = Color(0xFF77797B),
        accentInk = Color(0xFFD1D5DB),
        accentTop = Color(0xFFE0E4EA),
        accentBottom = Color(0xFFB9BDC3),
    )

val AmberColors =
    Colors(
        canvas = Color(0xFF27231E),
        canvasRaised = Color(0xFF2B2722),
        surface = Color(0xFF2B2722),
        surfaceHigh = Color(0xFF312D29),
        surfaceTop = Color(0xFF3A3631),
        hairline = Color(0x18F4F2F0),
        text = Color(0xFFF4F2F0),
        text2 = Color(0xFFBAB5AF),
        text3 = Color(0xFFA09A95),
        accent = Color(0xFFE8A65D),
        onAccent = Color(0xFF150F0A),
        light = Color(0xFF3F3934),
        shade = Color(0xFF0F0C09),
        faceTop = Color(0xFF322D28),
        faceBottom = Color(0xFF221E1A),
        well = Color(0xFF1E1A16),
        edge = Color(0xFF7D7873),
        accentInk = Color(0xFFE8A65D),
        accentTop = Color(0xFFF7B46B),
        accentBottom = Color(0xFFCF8F45),
    )

val VioletColors =
    Colors(
        canvas = Color(0xFF24222A),
        canvasRaised = Color(0xFF28262E),
        surface = Color(0xFF28262E),
        surfaceHigh = Color(0xFF2E2D34),
        surfaceTop = Color(0xFF37353D),
        hairline = Color(0x18F2F2F6),
        text = Color(0xFFF2F2F6),
        text2 = Color(0xFFB6B4BE),
        text3 = Color(0xFF9B9AA3),
        accent = Color(0xFFA78BFA),
        onAccent = Color(0xFF110F18),
        light = Color(0xFF3B3943),
        shade = Color(0xFF0C0B11),
        faceTop = Color(0xFF2E2C35),
        faceBottom = Color(0xFF1F1E25),
        well = Color(0xFF1B1A21),
        edge = Color(0xFF797781),
        accentInk = Color(0xFFA78BFA),
        accentTop = Color(0xFFB599FF),
        accentBottom = Color(0xFF9074E0),
    )

val CrimsonColors =
    Colors(
        canvas = Color(0xFF232327),
        canvasRaised = Color(0xFF27272B),
        surface = Color(0xFF27272B),
        surfaceHigh = Color(0xFF2D2D32),
        surfaceTop = Color(0xFF36363B),
        hairline = Color(0x18F2F2F4),
        text = Color(0xFFF2F2F4),
        text2 = Color(0xFFB5B5BB),
        text3 = Color(0xFF9B9BA0),
        accent = Color(0xFFC9183C),
        onAccent = Color(0xFFF7F4F5),
        light = Color(0xFF3A3A3F),
        shade = Color(0xFF0C0C0F),
        faceTop = Color(0xFF2D2D32),
        faceBottom = Color(0xFF1E1E23),
        well = Color(0xFF1B1B1F),
        edge = Color(0xFF78787D),
        accentInk = Color(0xFFF64C5F),
        accentTop = Color(0xFFD32744),
        accentBottom = Color(0xFFAE0027),
    )

val DoomColors =
    Colors(
        canvas = Color(0xFF1F261D),
        canvasRaised = Color(0xFF232A21),
        surface = Color(0xFF232A21),
        surfaceHigh = Color(0xFF2A3027),
        surfaceTop = Color(0xFF323930),
        hairline = Color(0x18F0F4EF),
        text = Color(0xFFF0F4EF),
        text2 = Color(0xFFB0B9AE),
        text3 = Color(0xFF969E93),
        accent = Color(0xFF6FCB45),
        onAccent = Color(0xFF0B1308),
        light = Color(0xFF353D32),
        shade = Color(0xFF090E08),
        faceTop = Color(0xFF293027),
        faceBottom = Color(0xFF1B2119),
        well = Color(0xFF171D15),
        edge = Color(0xFF747B71),
        accentInk = Color(0xFF6FCB45),
        accentTop = Color(0xFF7DDA55),
        accentBottom = Color(0xFF57B327),
    )

/**
 * The theme in use, for the whole app. Phone and car windows share it, so a change in Settings on
 * either screen moves both. Snapshot state: anything that reads a colour during composition, layout
 * or drawing is redrawn when it changes, which is what lets [Palette] stay a plain object.
 */
object ThemeState {
  var theme by mutableStateOf(AppTheme.CHAMPAGNE)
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
  val Hairline: Color get() = c.hairline
  val Text: Color get() = c.text
  val Text2: Color get() = c.text2
  val Text3: Color get() = c.text3
  val Accent: Color get() = c.accent
  val OnAccent: Color get() = c.onAccent
  val AccentInk: Color get() = c.accentInk
  val AccentBottom: Color get() = c.accentBottom
  val Shade: Color get() = c.shade
  val Well: Color get() = c.well
  val Edge: Color get() = c.edge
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

val CarDims = Dims(76.dp, 88.dp, 44.dp, 36.dp, 24.dp, 32.dp, 24.dp, 36.dp, 336.dp, 18.dp, 30.dp)
val PhoneDims = Dims(48.dp, 72.dp, 28.dp, 24.dp, 20.dp, 20.dp, 12.dp, 28.dp, 248.dp, 18.dp, 28.dp)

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
val LocalType = staticCompositionLocalOf { phoneType(ChampagneColors) }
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
