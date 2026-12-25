package com.thealgothrim.dwellplay.ui

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * DwellPlay's own icons: round-ended strokes on a 24 grid, solid where they mean "play". Drawn for the
 * soft surfaces they sit on, so there are no sharp corners. Colour comes from the tint.
 */
object Icons {
  /** [lines] are stroked, [solids] filled with their corners rounded by a stroke of [round]. */
  private fun icon(name: String, lines: String = "", solids: String = "", weight: Float = 2f, round: Float = 1.6f, dots: String = ""): ImageVector =
      ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
          .apply {
            val ink = SolidColor(Color.White)
            fun stroke(d: String, w: Float, filled: Boolean) {
              if (d.isNotEmpty())
                  addPath(addPathNodes(d), fill = if (filled) ink else null, stroke = ink, strokeLineWidth = w, strokeLineCap = StrokeCap.Round, strokeLineJoin = StrokeJoin.Round)
            }
            stroke(solids, round, true)
            stroke(lines, weight, false)
            stroke(dots, 2.6f, false)
          }
          .build()

  /** A rounded rectangle as path data. */
  private fun box(x: Float, y: Float, w: Float, h: Float, r: Float): String =
      "M${x + r},${y}h${w - 2 * r}a$r,$r 0 0,1 $r,${r}v${h - 2 * r}a$r,$r 0 0,1 -$r,${r}h-${w - 2 * r}a$r,$r 0 0,1 -$r,-${r}v-${h - 2 * r}a$r,$r 0 0,1 $r,-${r}z"

  private fun ring(r: Float) = "M${12 - r},12a$r,$r 0 1,0 ${2 * r},0a$r,$r 0 1,0 -${2 * r},0z"

  private const val SPEAKER = "M4.5,9.7h2.8L11.3,6.4v11.2l-4,-3.3H4.5z"

  val Play = icon("play", solids = "M8.6,6.6v10.8l9,-5.4z", round = 3f)
  val Pause = icon("pause", lines = "M8.6,7v10M15.4,7v10", weight = 4f)
  val Next = icon("next", lines = "M18,7v10", solids = "M6.8,7.6v8.8l7,-4.4z", weight = 2.6f, round = 2.4f)
  val Previous = icon("previous", lines = "M6,7v10", solids = "M17.2,7.6v8.8l-7,-4.4z", weight = 2.6f, round = 2.4f)
  val Replay = icon("replay", lines = "M12,5.5a7.5,7.5 0 1,1 -7.5,7.5M14.3,2.7L11.5,5.5l2.8,2.8", weight = 1.9f)
  val Forward = icon("forward", lines = "M12,5.5a7.5,7.5 0 1,0 7.5,7.5M9.7,2.7l2.8,2.8l-2.8,2.8", weight = 1.9f)
  val Back = icon("back", lines = "M19,12H5.5M11.2,6.2L5.4,12l5.8,5.8", weight = 2.2f)
  val Close = icon("close", lines = "M6.8,6.8l10.4,10.4M17.2,6.8L6.8,17.2", weight = 2.2f)
  val Search = icon("search", lines = "M4.5,10.5a6,6 0 1,0 12,0a6,6 0 1,0 -12,0zM15.1,15.1l4.6,4.6", weight = 2.2f)
  /** The player unit: a screen over its groove and key. */
  val Deck = icon("deck", lines = box(4f, 3.5f, 16f, 10f, 2.8f) + "M4.5,18.5h7", dots = "M18,18.5h0.01M18,18.5h0.01")

  /** Two sliders, the same grooves and knobs the app is made of. */
  val Settings = icon("settings", lines = "M4,8h7.4M16.6,8H20M4,16h3.4M12.6,16H20M11.4,8a2.6,2.6 0 1,0 5.2,0a2.6,2.6 0 1,0 -5.2,0zM7.4,16a2.6,2.6 0 1,0 5.2,0a2.6,2.6 0 1,0 -5.2,0z")
  val Library = icon("library", lines = box(7f, 3.5f, 13.5f, 12.5f, 3f) + "M3.5,8.5V17a3.5,3.5 0 0,0 3.5,3.5h8.5", solids = "M12.6,7.9v3.7l3,-1.85z")
  val Phone = icon("phone", lines = box(6.8f, 3f, 10.4f, 18f, 2.8f) + "M11,17.8h2")
  val Folder =
      icon("folder", lines = "M3.5,16.5V7A2.5,2.5 0 0,1 6,4.5h3.1a2,2 0 0,1 1.5,0.7L12,6.8h6A2.5,2.5 0 0,1 20.5,9.3v7.2A2.5,2.5 0 0,1 18,19H6A2.5,2.5 0 0,1 3.5,16.5z")
  val Link = icon("link", lines = "M10,8H7.5a4,4 0 0,0 0,8H10M14,8h2.5a4,4 0 0,1 0,8H14M9,12h6")

  /** YouTube is named in words next to this; the icon itself stays generic. */
  val Embed = icon("embed", lines = box(3f, 5f, 18f, 14f, 4f), solids = "M10.5,9.8v4.4l3.6,-2.2z")
  val Server = icon("server", lines = box(4f, 4f, 16f, 6.5f, 2.2f) + box(4f, 13.5f, 16f, 6.5f, 2.2f), dots = "M8,7.25h0.01M8,16.75h0.01")
  val Captions = icon("captions", lines = box(3f, 5f, 18f, 14f, 3.6f) + "M10.4,10.6a2,2 0 1,0 0,2.8M16.9,10.6a2,2 0 1,0 0,2.8", weight = 1.8f)
  val Language = icon("language", lines = ring(8.5f) + "M3.8,12h16.4M12,3.5c-4.6,4.8 -4.6,12.2 0,17c4.6,-4.8 4.6,-12.2 0,-17z", weight = 1.8f)
  val Sound = icon("sound", lines = "M14.8,9.4a3.8,3.8 0 0,1 0,5.2M17.5,6.8a7.6,7.6 0 0,1 0,10.4", solids = SPEAKER)
  val Muted = icon("muted", lines = "M15.6,9.8l4.4,4.4M20,9.8l-4.4,4.4", solids = SPEAKER)
  val Fit =
      icon(
          "fit",
          lines = "M3.5,8.5V7A2.5,2.5 0 0,1 6,4.5h1.5M16.5,4.5H18A2.5,2.5 0 0,1 20.5,7v1.5M20.5,15.5V17a2.5,2.5 0 0,1 -2.5,2.5h-1.5M7.5,19.5H6A2.5,2.5 0 0,1 3.5,17v-1.5",
          solids = box(8.2f, 9f, 7.6f, 6f, 1f),
      )
  val Theater = icon("theater", lines = "M9,5H7A2,2 0 0,0 5,7v2M15,5h2a2,2 0 0,1 2,2v2M19,15v2a2,2 0 0,1 -2,2h-2M9,19H7a2,2 0 0,1 -2,-2v-2", weight = 2.2f)
  val TheaterExit = icon("theater_exit", lines = "M9,5v2a2,2 0 0,1 -2,2H5M15,5v2a2,2 0 0,0 2,2h2M19,15h-2a2,2 0 0,0 -2,2v2M9,19v-2a2,2 0 0,0 -2,-2H5", weight = 2.2f)
  val Add = icon("add", lines = "M12,5.5v13M5.5,12h13", weight = 2.4f)
  val Error = icon("error", lines = ring(8.5f) + "M12,7.8v4.8", dots = "M12,16h0.01")
  val Info = icon("info", lines = ring(8.5f) + "M12,11.4v4.8", dots = "M12,8h0.01")
  val Parked = icon("parked", lines = "M8.4,19V5.4h4.7a4.2,4.2 0 0,1 0,8.4H8.4", weight = 2.8f)
  val Car =
      icon(
          "car",
          lines = "M5.2,11l1.3,-4A2.6,2.6 0 0,1 9,5.2h6A2.6,2.6 0 0,1 17.5,7l1.3,4" + box(3.5f, 11f, 17f, 6.5f, 2.2f) + "M6.5,17.8v1.7M17.5,17.8v1.7",
          dots = "M7.4,14.25h0.01M16.6,14.25h0.01",
      )
  val Refresh = icon("refresh", lines = "M19.5,12a7.5,7.5 0 1,1 -2.2,-5.3l1,1M18.6,3.6v4.3h-4.3")
  val Delete =
      icon("delete", lines = "M4.5,7h15M9.2,7V5.7A1.7,1.7 0 0,1 10.9,4h2.2a1.7,1.7 0 0,1 1.7,1.7V7M6.4,7l0.7,10.6A2.2,2.2 0 0,0 9.3,19.7h5.4a2.2,2.2 0 0,0 2.2,-2.1L17.6,7")
  val Queue = icon("queue", lines = "M4,6.8h16M4,12h8.5M4,17.2h8.5", solids = "M16.6,12.9v4.2l3.4,-2.1z")
  val Open = icon("open", lines = "M11,5.5H7.2A2.7,2.7 0 0,0 4.5,8.2v8.6a2.7,2.7 0 0,0 2.7,2.7h8.6a2.7,2.7 0 0,0 2.7,-2.7V13M14.5,4.5h5v5M19.2,4.8L11.5,12.5")

  /** Width over height of the DwellPlay mark. */
  const val MARK_ASPECT = 1.4674f

  /**
   * The DwellPlay mark: an italic D whose stem stands apart and whose counter is a play button.
   * Generated by tools/icon/mark.py, 100 units tall. Drawn white; tint it with the theme's accent.
   */
  val Monogram: ImageVector =
      ImageVector.Builder("monogram", (24 * MARK_ASPECT).dp, 24.dp, 146.74f, 100f)
          .addPath(
              pathData =
                  addPathNodes(
                      "M25.73,34.73A2.12,2.12 0 0,1 27.7,33.4L67.17,33.4A1.06,1.06 0 0,1 68.16,34.85L42.3,99.5A0.8,0.8 0 0,1 41.56,100L0.8,100A0.8,0.8 0 0,1 0.06,98.91Z" +
                          "M39.09,1.33A2.12,2.12 0 0,1 41.06,0L105.06,0A41.68,41.68 0 0,1 146.74,41.68L146.74,44.52A37.84,37.84 0 0,1 126.96,77.78L93.49,95.95A33.47,33.47 0 0,1 77.52,100L48.71,100A0.8,0.8 0 0,1 47.97,98.91L51.82,89.28A10.8,10.8 0 0,1 56.7,83.8L116.2,51.49A4.37,4.37 0 0,0 116.2,43.8L89.62,29.37A33.47,33.47 0 0,0 73.65,25.32L31.45,25.32A1.33,1.33 0 0,1 30.22,23.5Z"
                  ),
              fill = SolidColor(Color.White),
          )
          .build()
}
