package com.thealgothrim.dwellplay.ui.theme

import android.app.Activity
import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import android.content.pm.PackageManager.ComponentEnabledSetting
import android.os.Build
import android.util.Log
import com.thealgothrim.dwellplay.R
import com.thealgothrim.dwellplay.data.Settings

/**
 * Applies the chosen theme everywhere it shows: the app (at once), the splash screen and the
 * launcher icon.
 *
 * The launcher icon is one of several activity aliases (AndroidManifest.xml), each with its own icon.
 * Switching them removes the task the old one started (measured on Android 16: the process and its
 * sound live on, the window goes), so [syncLauncherIcon] runs only once the app has left the screen,
 * and waits while something plays so a film in progress is never closed under the user.
 *
 * The splash is chosen per theme on Android 13 and newer; older phones keep the default one. Android
 * Auto's car-screen entry keeps the app icon either way.
 */
object Themes {
  fun load(settings: Settings) {
    ThemeState.theme = AppTheme.from(settings.current.theme)
  }

  fun choose(settings: Settings, theme: AppTheme) {
    ThemeState.theme = theme
    settings.update { it.copy(theme = theme.name) }
  }

  /** The splash the next cold start shows. */
  fun syncSplash(activity: Activity) {
    if (Build.VERSION.SDK_INT < 33) return
    val style =
        when (ThemeState.theme) {
          AppTheme.CHAMPAGNE -> R.style.Theme_DwellPlay
          AppTheme.ICE -> R.style.Theme_DwellPlay_Ice
          AppTheme.TITANIUM -> R.style.Theme_DwellPlay_Titanium
          AppTheme.AMBER -> R.style.Theme_DwellPlay_Amber
          AppTheme.VIOLET -> R.style.Theme_DwellPlay_Violet
          AppTheme.CRIMSON -> R.style.Theme_DwellPlay_Crimson
          AppTheme.DOOM -> R.style.Theme_DwellPlay_Doom
        }
    runCatching { activity.splashScreen.setSplashScreenTheme(style) }.onFailure { Log.w(TAG, "Splash theme not set", it) }
  }

  /** Points the home screen at the icon of the current theme. Call while no DwellPlay window shows. */
  fun syncLauncherIcon(context: Context, playing: Boolean) {
    if (playing) return
    val pm = context.packageManager
    val wanted = ThemeState.theme
    val changes =
        AppTheme.entries.mapNotNull { t ->
          val component = ComponentName(context, launcherAlias(t))
          val on = t == wanted
          val state = if (on) PackageManager.COMPONENT_ENABLED_STATE_ENABLED else PackageManager.COMPONENT_ENABLED_STATE_DISABLED
          // The default is enabled in the manifest, so its default state counts as on.
          val current = pm.getComponentEnabledSetting(component)
          val isOn = current == PackageManager.COMPONENT_ENABLED_STATE_ENABLED || (current == PackageManager.COMPONENT_ENABLED_STATE_DEFAULT && t == AppTheme.CHAMPAGNE)
          if (isOn == on) null else component to state
        }
    if (changes.isEmpty()) return
    // The new icon is enabled before the old one goes, so the app never has no launcher entry.
    val ordered = changes.sortedByDescending { it.second == PackageManager.COMPONENT_ENABLED_STATE_ENABLED }
    runCatching {
      if (Build.VERSION.SDK_INT >= 33) {
        pm.setComponentEnabledSettings(ordered.map { (c, s) -> ComponentEnabledSetting(c, s, PackageManager.DONT_KILL_APP) })
      } else {
        ordered.forEach { (c, s) -> pm.setComponentEnabledSetting(c, s, PackageManager.DONT_KILL_APP) }
      }
    }.onFailure { Log.w(TAG, "Launcher icon not switched", it) }
  }

  private fun launcherAlias(t: AppTheme): String =
      "com.thealgothrim.dwellplay." +
          when (t) {
            AppTheme.CHAMPAGNE -> "MainActivity"
            AppTheme.ICE -> "LauncherIce"
            AppTheme.TITANIUM -> "LauncherTitanium"
            AppTheme.AMBER -> "LauncherAmber"
            AppTheme.VIOLET -> "LauncherViolet"
            AppTheme.CRIMSON -> "LauncherCrimson"
            AppTheme.DOOM -> "LauncherDoom"
          }

  private const val TAG = "Themes"
}
