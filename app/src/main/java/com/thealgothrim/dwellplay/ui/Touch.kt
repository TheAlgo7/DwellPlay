package com.thealgothrim.dwellplay.ui

import android.content.Context
import android.os.Build
import android.os.VibrationAttributes
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.ui.theme.LocalScreen
import com.thealgothrim.dwellplay.ui.theme.isCar

/**
 * What a touch feels like. DwellPlay has its own switch for this (Settings > Playback), so it runs the
 * motor itself: Android's touch feedback would stay silent whenever the phone's touch vibration is off.
 */
class Feel(context: Context) {
  private val motor: Vibrator? = context.getSystemService(Vibrator::class.java)?.takeIf { it.hasVibrator() }

  /** A key going in. */
  fun press() = play(VibrationEffect.EFFECT_CLICK)

  /** Something switched: on is the firmer of the two. */
  fun switched(on: Boolean) = play(if (on) VibrationEffect.EFFECT_CLICK else VibrationEffect.EFFECT_TICK)

  /** A key held down until it does its other job. */
  fun held() = play(VibrationEffect.EFFECT_HEAVY_CLICK)

  /** One cut of the jog wheel passing. */
  fun notch() = play(VibrationEffect.EFFECT_TICK)

  private fun play(effect: Int) {
    // Read at the touch, so the switch counts from the very next one.
    if (motor == null || !AppGraph.settings.current.vibrate) return
    val feel = VibrationEffect.createPredefined(effect)
    // Marked as touch, Android would drop it along with the phone's own touch vibration.
    if (Build.VERSION.SDK_INT >= 33) motor.vibrate(feel, VibrationAttributes.createForUsage(VibrationAttributes.USAGE_MEDIA))
    else motor.vibrate(feel)
  }
}

/** Null on a car screen: a tap there would only buzz the phone in a pocket. */
@Composable
fun rememberFeel(): Feel? {
  val context = LocalContext.current
  val car = LocalScreen.current.isCar
  return remember(context, car) { if (car) null else Feel(context) }
}

/** [action] with the short tick of a key going in. */
@Composable
fun felt(action: () -> Unit): () -> Unit {
  val feel = rememberFeel()
  return {
    feel?.press()
    action()
  }
}

/** [action] for a long press. Pair it with `hapticFeedbackEnabled = false`, or the phone may add its own. */
@Composable
fun feltHold(action: () -> Unit): () -> Unit {
  val feel = rememberFeel()
  return {
    feel?.held()
    action()
  }
}

/** [action] for something that switches. */
@Composable
fun feltSwitch(action: (Boolean) -> Unit): (Boolean) -> Unit {
  val feel = rememberFeel()
  return { on ->
    feel?.switched(on)
    action(on)
  }
}
