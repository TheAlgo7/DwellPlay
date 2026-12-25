package com.thealgothrim.dwellplay.ui

import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.clickable
import android.content.Context
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot

/** Small things the hardware remembers: the source key left in, whether the wheel has been found. */
object DeckMemory {
  private fun prefs(c: Context) = c.getSharedPreferences("deck", Context.MODE_PRIVATE)

  fun source(c: Context): String? = prefs(c).getString("source", null)

  fun keepSource(c: Context, id: String) = prefs(c).edit().putString("source", id).apply()

  fun wheelUsed(c: Context): Boolean = prefs(c).getBoolean("wheel", false)

  fun keepWheelUsed(c: Context) = prefs(c).edit().putBoolean("wheel", true).apply()
}

/**
 * A key that latches, like a source button on a car stereo: pressed, it stays in and its lamp lights.
 * [label] is what it is; [say] what it does, for screen readers, where the word alone isn't enough.
 */
@Composable
fun LatchKey(icon: ImageVector, label: String, on: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, role: Role = Role.Switch, say: String? = null, enabled: Boolean = true) {
  val dims = LocalDims.current
  val type = LocalType.current
  val interaction = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(dims.corner + 4.dp)
  Column(
      modifier
          .defaultMinSize(minWidth = dims.touch, minHeight = dims.touch * 1.45f)
          .focusRing(shape)
          .key(shape, interaction, rest = if (on) -1f else 1f, depth = 5.dp)
          .then(
              // Said for what it is: one of a set, on or off, or simply a button.
              when (role) {
                Role.Tab -> Modifier.selectable(selected = on, interactionSource = interaction, indication = null, enabled = enabled, role = role, onClick = onClick)
                Role.Switch -> Modifier.toggleable(value = on, interactionSource = interaction, indication = null, enabled = enabled, role = role, onValueChange = { onClick() })
                else -> Modifier.clickable(interactionSource = interaction, indication = null, enabled = enabled, role = role, onClick = onClick)
              }
          )
          .then(if (say != null) Modifier.semantics { contentDescription = say } else Modifier)
          .padding(horizontal = 4.dp, vertical = 9.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
  ) {
    // A key that only does something has no lamp; the space is shared so its icon sits in the middle.
    val latches = role != Role.Button
    if (latches) Lamp(on)
    Spacer(Modifier.height(if (latches) 7.dp else 5.5.dp))
    Icon(icon, null, tint = if (!enabled) Palette.Text3 else if (on) Palette.AccentInk else Palette.Text, modifier = Modifier.size(dims.icon))
    Spacer(Modifier.height(5.dp))
    Text(label, style = type.small.copy(color = if (on) Palette.Text else Palette.Text2), maxLines = if (label.contains(' ')) 2 else 1, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
    if (!latches) Spacer(Modifier.height(5.5.dp))
  }
}

/**
 * A bank of [count] keys in even rows. How many go across follows the text size, so a one-word label is
 * never broken; the last key takes whatever is left of its row.
 */
@Composable
fun KeyBank(count: Int, modifier: Modifier = Modifier, key: @Composable (Int, Modifier) -> Unit) {
  val gap = 12.dp
  BoxWithConstraints(modifier.fillMaxWidth()) {
    val fits = ((maxWidth + gap) / (keyWidth() + gap)).toInt().coerceAtLeast(2)
    val perRow = if (count <= fits) count else ((count + 1) / 2).coerceAtMost(fits)
    Column(verticalArrangement = Arrangement.spacedBy(gap)) {
      for (row in (0 until count).chunked(perRow)) {
        Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
          for (i in row) key(i, Modifier.weight(if (i == count - 1) 1f + perRow - row.size else 1f).fillMaxHeight())
        }
      }
    }
  }
}

/** The least width that holds a word like "Subtitles" at the current text size. */
@Composable
fun keyWidth(): Dp {
  val label = with(LocalDensity.current) { LocalType.current.small.fontSize.toDp() }
  return maxOf(label * 4.4f + 10.dp, 64.dp)
}

/** The little bar that is lit while something is on. */
@Composable
fun Lamp(on: Boolean, modifier: Modifier = Modifier, width: Dp = 18.dp) {
  Box(
      modifier.width(width).height(4.dp).drawBehind {
        val r = size.height / 2
        if (on) drawLine(Palette.AccentInk.copy(alpha = 0.28f), Offset(r, r), Offset(size.width - r, r), size.height * 3f, StrokeCap.Round)
        drawLine(if (on) Palette.AccentInk else Palette.Shade, Offset(r, r), Offset(size.width - r, r), size.height, StrokeCap.Round)
      }
  )
}

/**
 * The jog wheel. Turning it moves through the film, a set stretch per turn, so any moment in a three
 * hour film can be found without hitting a thin line; play sits in the middle. [onTurn] gets the
 * stretch turned so far while the finger is down, [onLetGo] ends it.
 *
 * Screen readers and rotary knobs use the seek groove and the skip keys, which do the same job.
 */
@Composable
fun JogWheel(size: Dp, perTurnMs: Long, enabled: Boolean, onTurn: (Long) -> Unit, onLetGo: () -> Unit, modifier: Modifier = Modifier, hub: @Composable () -> Unit) {
  var angle by remember { mutableFloatStateOf(-40f) }
  val turn by rememberUpdatedState(onTurn)
  val letGo by rememberUpdatedState(onLetGo)
  val per by rememberUpdatedState(perTurnMs)
  val haptics = LocalHapticFeedback.current
  Box(
      modifier.size(size).raised(CircleShape, depth = 8.dp).pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitEachGesture {
          val c = Offset(this.size.width / 2f, this.size.height / 2f)
          fun at(p: Offset) = (atan2(p.y - c.y, p.x - c.x) * 180 / PI).toFloat()
          val down = awaitFirstDown()
          val reach = hypot(down.position.x - c.x, down.position.y - c.y)
          // The middle is the play key's, the corners of the square are nobody's.
          if (reach < c.x * 0.44f || reach > c.x * 1.05f) return@awaitEachGesture
          var last = at(down.position)
          var turned = 0f
          var clicks = 0
          var moving = false
          try {
            while (true) {
              val change = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
              if (!change.pressed) break
              val now = at(change.position)
              var step = now - last
              if (step > 180) step -= 360 else if (step < -180) step += 360
              last = now
              turned += step
              // The page must not scroll under a turning finger.
              change.consume()
              if (!moving && abs(turned) < 4f) continue
              moving = true
              angle += step
              turn((turned / 360f * per).toLong())
              val click = (turned / CLICK).toInt()
              if (click != clicks) {
                clicks = click
                haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
              }
            }
          } finally {
            if (moving) letGo()
          }
        }
      },
      contentAlignment = Alignment.Center,
  ) {
    // The grip: fine cuts around the rim that turn with it, so the wheel is seen to move.
    Box(
        Modifier.size(size).graphicsLayer { rotationZ = angle }.drawBehind {
          val r = this.size.width / 2
          val from = r - 6.dp.toPx()
          val to = r - 13.dp.toPx()
          for (i in 0 until GRIPS) rotate(i * 360f / GRIPS) {
            drawLine(Palette.Shade.copy(alpha = 0.75f), Offset(r, r - from), Offset(r, r - to), 1.4.dp.toPx(), StrokeCap.Round)
          }
        }
    )
    // The finger dimple. Its place turns; its light doesn't.
    val travel = size * 0.345f
    Box(
        Modifier.offset {
              val a = angle * PI / 180
              androidx.compose.ui.unit.IntOffset((kotlin.math.cos(a) * travel.toPx()).toInt(), (kotlin.math.sin(a) * travel.toPx()).toInt())
            }
            .size(size * 0.135f).sunken(CircleShape, 3.dp)
    )
    // The play key sits in its own cut-out.
    Box(Modifier.size(size * 0.47f).sunken(CircleShape, 3.dp), contentAlignment = Alignment.Center) { hub() }
  }
}

private const val CLICK = 12f
private const val GRIPS = 72

/** A dark screen set into the unit: the one place that isn't the material, so pictures sit on black. */
fun Modifier.screenWell(corner: Dp): Modifier = sunken(RoundedCornerShape(corner), 5.dp).padding(4.dp)
