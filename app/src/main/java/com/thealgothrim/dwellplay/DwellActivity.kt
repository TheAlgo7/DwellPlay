package com.thealgothrim.dwellplay

import android.content.Intent
import android.app.SearchManager
import android.content.res.Configuration
import android.net.Uri
import android.os.Bundle
import android.provider.OpenableColumns
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withStarted
import com.thealgothrim.dwellplay.car.AutomotiveRestrictions
import com.thealgothrim.dwellplay.car.CarScreens
import com.thealgothrim.dwellplay.core.model.MediaRef
import com.thealgothrim.dwellplay.core.model.SourceType
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.core.policy.Screen
import com.thealgothrim.dwellplay.core.search.LocalSearch
import com.thealgothrim.dwellplay.sources.AddResult
import com.thealgothrim.dwellplay.sources.PhoneVideos
import com.thealgothrim.dwellplay.ui.AppMessages
import com.thealgothrim.dwellplay.ui.AppNav
import com.thealgothrim.dwellplay.ui.DwellApp
import com.thealgothrim.dwellplay.ui.Tab
import com.thealgothrim.dwellplay.ui.theme.DwellTheme
import com.thealgothrim.dwellplay.ui.theme.ThemeState
import com.thealgothrim.dwellplay.ui.theme.Themes
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job

/**
 * The one activity, on whichever screen it's shown: the phone, Android Auto's car screen (as a
 * parked app), or an Android Automotive OS car. It tells the player hub when it's visible and, on
 * Android Automotive OS, when driving restrictions are on; the hub's safety rules do the rest.
 */
open class DwellActivity : ComponentActivity() {
  private var screen by mutableStateOf(Screen.PHONE)
  private var restricted by mutableStateOf(false)
  private var visible = false
  private var restrictions: AutomotiveRestrictions? = null
  private val nav = AppNav()
  private var voiceRequest: Job? = null
  private val windowId: Int
    get() = System.identityHashCode(this)

  override fun onCreate(savedInstanceState: Bundle?) {
    // Always dark: light icons on the dark canvas, whatever the system theme.
    enableEdgeToEdge(SystemBarStyle.dark(android.graphics.Color.TRANSPARENT), SystemBarStyle.dark(android.graphics.Color.TRANSPARENT))
    super.onCreate(savedInstanceState)
    AppGraph.init(application)
    screen = CarScreens.detect(this)
    // A recreated window goes back to the player it was showing.
    if (savedInstanceState?.getBoolean(KEY_PLAYER_OPEN) == true && AppGraph.hub.now.value != null) nav.playerOpen = true
    if (screen == Screen.AUTOMOTIVE) {
      val r = AutomotiveRestrictions(this).also { restrictions = it }
      r.start()
      lifecycleScope.launch {
        r.restricted.collect {
          restricted = it
          report()
        }
      }
    }
    // Android Auto's connection state loads a moment after start: look again when it does.
    lifecycleScope.launch { CarScreens.connection.collect { redetect() } }
    // The next cold start's splash wears the theme picked in Settings.
    lifecycleScope.launch { snapshotFlow { ThemeState.theme }.collect { Themes.syncSplash(this@DwellActivity) } }
    AppGraph.hub.connect()
    handleIntent(intent)
    setContent { DwellTheme(screen) { DwellApp(screen, restricted && screen == Screen.AUTOMOTIVE, nav) } }
  }

  override fun onStart() {
    super.onStart()
    visible = true
    report()
    // The player service may have gone while the app was away: connect again (a no-op if connected).
    AppGraph.hub.connect()
    // New downloads show up without a manual refresh.
    AppGraph.library.refreshPhone()
  }

  override fun onStop() {
    visible = false
    report()
    AppGraph.store.flush()
    super.onStop()
  }

  override fun onDestroy() {
    AppGraph.hub.forgetWindow(windowId)
    restrictions?.stop()
    super.onDestroy()
  }

  override fun onSaveInstanceState(outState: Bundle) {
    outState.putBoolean(KEY_PLAYER_OPEN, nav.playerOpen)
    super.onSaveInstanceState(outState)
  }

  override fun onConfigurationChanged(newConfig: Configuration) {
    super.onConfigurationChanged(newConfig)
    redetect()
  }

  override fun onNewIntent(intent: Intent) {
    super.onNewIntent(intent)
    setIntent(intent)
    handleIntent(intent)
  }

  private fun redetect() {
    val s = CarScreens.detect(this)
    if (s != screen) {
      screen = s
      report()
    }
  }

  private fun report() = AppGraph.hub.reportWindow(windowId, screen, visible, restricted)

  private fun handleIntent(intent: Intent?) {
    voiceRequest?.cancel()
    voiceRequest = null
    when (intent?.action) {
      MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH -> playFromSearch(intent)
      // Shared from the YouTube app or a browser.
      Intent.ACTION_SEND -> {
        val text = intent.getStringExtra(Intent.EXTRA_TEXT) ?: return
        val subject = intent.getStringExtra(Intent.EXTRA_SUBJECT)
        lifecycleScope.launch {
          when (val r = AppGraph.library.addLink(text, subject)) {
            is AddResult.Added -> {
              AppMessages.say("Added ${r.video.title}")
              nav.playerOpen = false
              nav.tab = Tab.HOME
            }
            is AddResult.Rejected -> AppMessages.say(r.reason)
          }
        }
      }
      // "Open with DwellPlay" on a video file.
      Intent.ACTION_VIEW -> {
        val uri = intent.data ?: return
        val video =
            Video(
                id = "opened:$uri",
                sourceId = PhoneVideos.SOURCE_ID,
                type = SourceType.PHONE,
                title = displayName(uri) ?: "Video",
                ref = MediaRef.Content(uri.toString(), intent.type),
            )
        nav.playerOpen = true
        // A cold start must report this window before playback asks whether a picture may show.
        lifecycleScope.launch {
          lifecycle.withStarted {
            report()
            AppGraph.hub.play(video)
            if (screen == Screen.PHONE && CarScreens.projecting) AppGraph.hub.sendPictureToCar()
          }
        }
      }
      else ->
          // Android Auto reopens a parked app that has something playing with this action
          // (seen on the head unit): go straight to the player, which waits on "Resume video".
          if (intent?.action?.endsWith("MEDIA_SHOW_PLAYBACK_VIEW") == true && AppGraph.hub.now.value != null) nav.playerOpen = true
    }
  }

  /** Legacy voice intents search the native inventory; YouTube requires its visible official player. */
  private fun playFromSearch(intent: Intent) {
    val query =
        intent.getStringExtra(MediaStore.EXTRA_MEDIA_TITLE)?.trim()?.takeIf { it.isNotEmpty() }
            ?: intent.getStringExtra(SearchManager.QUERY).orEmpty().trim()
    voiceRequest = lifecycleScope.launch {
      // A cold launch must publish its screen/restrictions before playback is requested.
      lifecycle.withStarted { report() }
      if (query.isNotEmpty() && LocalSearch.tokens(query).isEmpty()) {
        AppMessages.say("No matching video in your library.")
        return@launch
      }
      val library = AppGraph.library
      val native =
          (library.history.value + library.phone.value + library.folders.value.values.flatten() +
              library.saved.value + library.shelves.value.values.flatMap { it.resume + it.latest })
              .filter { !it.isFolder && it.type != SourceType.YOUTUBE && it.ref !is MediaRef.YouTube }
              .distinctBy { it.id }
      val video =
          if (query.isEmpty()) {
            AppGraph.hub.now.value?.video?.takeIf { it.type != SourceType.YOUTUBE && it.ref !is MediaRef.YouTube }
                ?: native.firstOrNull()
          } else {
            native.firstOrNull { LocalSearch.normalize(it.title) == LocalSearch.normalize(query) }
                ?: LocalSearch.search(native, query, limit = 1).firstOrNull()
          }
      if (video == null) {
        AppMessages.say(if (query.isEmpty()) "No native videos are available to play." else "No matching video in your library.")
        return@launch
      }
      AppGraph.hub.playFromSearch(video)
      // Voice playback starts sound; opening the picture remains an in-app action.
      nav.playerOpen = false
      AppMessages.say("Selected ${video.title}")
    }
  }

  private fun displayName(uri: Uri): String? =
      runCatching {
            contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { if (it.moveToFirst()) it.getString(0) else null }
          }
          .getOrNull()
          ?.let { PhoneVideos.niceTitle(null, it) }

  private companion object {
    const val KEY_PLAYER_OPEN = "playerOpen"
  }
}
