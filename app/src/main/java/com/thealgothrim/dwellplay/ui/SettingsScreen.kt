package com.thealgothrim.dwellplay.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.BuildConfig
import com.thealgothrim.dwellplay.car.CarScreens
import com.thealgothrim.dwellplay.core.policy.Screen
import com.thealgothrim.dwellplay.data.PictureFit
import com.thealgothrim.dwellplay.data.SkipChoices
import com.thealgothrim.dwellplay.ui.theme.AppTheme
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalScreen
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.isCar
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.ui.theme.ThemeState
import com.thealgothrim.dwellplay.ui.theme.Themes

/** Settings in a few short tabs rather than one long list, each about a screen tall. */
private enum class SettingsTab(val label: String) {
  PLAYBACK("Playback"),
  LOOK("Look"),
  ONLINE("Online"),
  ABOUT("About"),
}

/** The house curve (the dock's), for state changes in here. */
private val Glide = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

/** [onBack] is null where the rail already shows the way out (wide windows). */
@Composable
fun SettingsScreen(screen: Screen, actions: AppActions, onBack: (() -> Unit)?) {
  val dims = LocalDims.current
  val type = LocalType.current
  var tab by rememberSaveable { mutableStateOf(SettingsTab.PLAYBACK) }

  // Rows read badly stretched across a wide car panel: the content keeps a comfortable width.
  LazyColumn(
      Modifier.fillMaxHeight().widthIn(max = 920.dp + gutterStart()),
      contentPadding = PaddingValues(start = gutterStart(), end = dims.gutter, top = dims.gap / 2, bottom = dims.gutter + LocalChromeInsets.current.bottom),
      verticalArrangement = Arrangement.spacedBy(dims.gap / 2),
  ) {
    item {
      // With a back arrow, the row shifts so the arrow itself (not its touch target) lines up with the content.
      val shift = if (onBack != null) -(dims.touch - dims.icon) / 2 else 0.dp
      Row(Modifier.offset(x = shift), verticalAlignment = Alignment.CenterVertically) {
        if (onBack != null) {
          IconAction(Icons.Back, "Back", onClick = onBack, modifier = Modifier.padding(end = 4.dp))
        }
        Text("Settings", style = type.hero, modifier = Modifier.semantics { heading() })
      }
    }
    item {
      Segmented(
          options = SettingsTab.entries.map { it to it.label },
          selected = tab,
          onPick = { tab = it },
          role = Role.Tab,
          accent = false,
          modifier = Modifier.padding(top = 4.dp, bottom = dims.gap / 2),
      )
    }
    when (tab) {
      SettingsTab.PLAYBACK -> playbackTab()
      SettingsTab.LOOK -> lookTab()
      SettingsTab.ONLINE -> onlineTab()
      SettingsTab.ABOUT -> aboutTab(screen, actions)
    }
  }
}

private fun LazyListScope.playbackTab() {
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    OnOffRow(
        "Keep the sound when the picture hides",
        "Driving or leaving the app, your own videos carry on as audio. YouTube always stops.",
        prefs.soundWhenHidden,
    ) { on -> settings.update { it.copy(soundWhenHidden = on) } }
  }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    OnOffRow("Play the next video automatically", "Handy for music videos.", prefs.autoplayNext) { on -> settings.update { it.copy(autoplayNext = on) } }
  }
  item {
    val prefs by AppGraph.settings.prefs.collectAsState()
    OnOffRow("Captions when available", null, prefs.captions) { on -> AppGraph.hub.setCaptions(on) }
  }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    ChoiceRow("Picture", "Fit shows the whole picture. Fill crops the edges to fill the screen.") {
      Segmented(
          options = listOf(PictureFit.FIT to "Fit", PictureFit.FILL to "Fill"),
          selected = prefs.fit,
          onPick = { f -> settings.update { it.copy(fit = f) } },
      )
    }
  }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    ChoiceRow("Skip length", "For the skip buttons and double-taps on either side of the picture.") {
      Segmented(
          options = SkipChoices.map { it to "$it s" },
          selected = prefs.skipSeconds,
          onPick = { sec -> settings.update { it.copy(skipSeconds = sec) } },
      )
    }
  }
}

private fun LazyListScope.lookTab() {
  item {
    val dims = LocalDims.current
    // Two pictures side by side, each a small DwellPlay in that theme. One tap picks. A car panel is
    // short, so there they stay small enough to leave their names above the mini player.
    val maxRow = if (LocalScreen.current.isCar) 500.dp else 720.dp
    Row(Modifier.widthIn(max = maxRow).fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(dims.gap)) {
      for (t in AppTheme.entries) {
        ThemeTile(t, selected = ThemeState.theme == t, onPick = { Themes.choose(AppGraph.settings, t) }, modifier = Modifier.weight(1f))
      }
    }
  }
  item {
    Text(
        "The home screen icon changes to match once you leave DwellPlay with nothing playing.",
        style = LocalType.current.meta,
        modifier = Modifier.padding(top = LocalDims.current.gap / 2),
    )
  }
}

private fun LazyListScope.onlineTab() {
  item { Group("YouTube search") }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    KeyEditor(
        status = if (prefs.effectiveYouTubeKey != null) "Search is on." else null,
        explainer = "Shared links and playlists work without a key. To search YouTube, add a free YouTube Data API v3 key from Google Cloud Console (about 100 searches a day).",
        label = "YouTube API key",
        saved = prefs.youtubeKey,
        onSave = { key ->
          settings.update { it.copy(youtubeKey = key) }
          AppMessages.say(if (key.isBlank()) "Key removed" else "Key saved")
        },
    )
  }
  item { Group("Film posters") }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    OnOffRow(
        "Official names and artwork for films",
        "Films in your DwellPlay folder get their poster and proper name from TMDB, looked up by the name and year in the file name. Only that is sent.",
        prefs.filmArt,
    ) { on ->
      settings.update { it.copy(filmArt = on) }
      AppGraph.library.refreshAll()
    }
  }
  item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    if (prefs.filmArt) {
      Column(verticalArrangement = Arrangement.spacedBy(LocalDims.current.gap / 2)) {
        KeyEditor(
            status = if (prefs.effectiveTmdbKey != null) "Artwork lookups are on." else null,
            explainer = "Add a free TMDB API key (themoviedb.org, Settings, API) to turn on artwork lookups.",
            label = "TMDB API key",
            saved = prefs.tmdbKey,
            onSave = { key ->
              settings.update { it.copy(tmdbKey = key) }
              AppGraph.library.refreshAll()
              AppMessages.say(if (key.isBlank()) "Key removed" else "Key saved")
            },
            extra = {
              ActionButton("Look up again", {
                AppGraph.films.clear()
                AppGraph.library.refreshAll()
                AppMessages.say("Looking up film artwork again")
              }, icon = Icons.Refresh)
            },
        )
        Text("Film data from TMDB. This product uses the TMDB API but is not endorsed or certified by TMDB.", style = LocalType.current.meta)
      }
    }
  }
}

private fun LazyListScope.aboutTab(screen: Screen, actions: AppActions) {
  item {
    Info(
        "This screen",
        when (screen) {
          Screen.PHONE -> "Phone"
          Screen.ANDROID_AUTO -> "Android Auto car screen"
          Screen.AUTOMOTIVE -> "Android Automotive OS (Google built-in)"
        },
    )
  }
  item {
    Info(
        "How DwellPlay reaches the car",
        if (BuildConfig.CAR_ROUTE == "personal") "Android Auto shows it as a parked app on Android 15 and newer phones, and closes it when the car moves."
        else "A video app for cars with Google built-in, and for Android Auto once Google opens video apps there.",
    )
  }
  item {
    val context = LocalContext.current
    Info(
        "Sound while driving",
        if (CarScreens.vehicleAllowsBackgroundAudio(context, screen)) "Allowed for your own videos, never YouTube." else "This car doesn't offer it, so playback pauses when you drive.",
    )
  }
  item {
    ActionButton("Clear watch history", {
      actions.dialog(AppDialog.Confirm("Clear watch history?", "This empties Continue watching and forgets where you stopped in every video. The videos stay.", "Clear history") {
        AppGraph.library.clearHistory()
        AppMessages.say("History cleared")
      })
    }, icon = Icons.Delete, modifier = Modifier.padding(top = LocalDims.current.gap / 2))
  }
  item {
    Text("DwellPlay ${BuildConfig.VERSION_NAME} (${BuildConfig.CAR_ROUTE})", style = LocalType.current.meta, modifier = Modifier.padding(top = LocalDims.current.gap))
  }
}

@Composable
private fun Group(title: String) {
  Text(title, style = LocalType.current.heading, modifier = Modifier.padding(top = LocalDims.current.gap / 2).semantics { heading() })
}

/**
 * A setting that is on or off. The whole row is the target, and its state is a word in a pill
 * (accent filled when on), never a tick or a switch.
 */
@Composable
private fun OnOffRow(title: String, body: String?, on: Boolean, onChange: (Boolean) -> Unit) {
  val dims = LocalDims.current
  val type = LocalType.current
  Row(
      Modifier.fillMaxWidth()
          .defaultMinSize(minHeight = dims.touch)
          .focusRing(RoundedCornerShape(dims.corner))
          .clip(RoundedCornerShape(dims.corner))
          .toggleable(value = on, role = Role.Switch, onValueChange = onChange)
          .padding(vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(Modifier.weight(1f)) {
      Text(title, style = type.title)
      if (body != null) Text(body, style = type.meta)
    }
    Spacer(Modifier.width(dims.gap))
    StatePill(on)
  }
}

@Composable
fun StatePill(on: Boolean) {
  val dims = LocalDims.current
  val type = LocalType.current
  val fill by animateColorAsState(if (on) Palette.Accent else Palette.SurfaceHigh, tween(220, easing = Glide), label = "pill fill")
  val ink by animateColorAsState(if (on) Palette.OnAccent else Palette.Text2, tween(200), label = "pill ink")
  // The row speaks the state (Switch role); the word here is for the eye.
  Box(
      Modifier.clearAndSetSemantics {}
          .defaultMinSize(minWidth = dims.touch * 1.35f, minHeight = dims.touch * 0.72f)
          .clip(CircleShape)
          .background(fill),
      contentAlignment = Alignment.Center,
  ) {
    Text(if (on) "On" else "Off", style = type.button.copy(color = ink, fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(horizontal = 14.dp))
  }
}

/** A setting with a few named choices: the words above, the choices beneath, so neither wraps. */
@Composable
private fun ChoiceRow(title: String, body: String, choices: @Composable () -> Unit) {
  val type = LocalType.current
  Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
    Text(title, style = type.title)
    Text(body, style = type.meta)
    Spacer(Modifier.height(10.dp))
    choices()
  }
}

/**
 * One-tap choices in a capsule. [accent]: the chosen one fills with the theme's accent (a setting's
 * state). Without it, the chosen one is a lifted surface (which tab is showing), keeping the accent
 * for states.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> Segmented(
    options: List<Pair<T, String>>,
    selected: T,
    onPick: (T) -> Unit,
    modifier: Modifier = Modifier,
    role: Role = Role.RadioButton,
    accent: Boolean = true,
) {
  val dims = LocalDims.current
  val type = LocalType.current
  val shape = RoundedCornerShape(dims.touch / 2 + 4.dp)
  // Wraps onto a second line rather than scrolling sideways when a narrow window can't fit it.
  FlowRow(
      modifier.clip(shape).background(Palette.Surface).border(1.dp, Palette.Hairline, shape).padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    for ((value, label) in options) {
      val on = value == selected
      val fill by animateColorAsState(
          when {
            !on -> Color.Transparent
            accent -> Palette.Accent
            else -> Palette.SurfaceTop
          },
          tween(220, easing = Glide),
          label = "segment fill",
      )
      val ink by animateColorAsState(
          when {
            !on -> Palette.Text2
            accent -> Palette.OnAccent
            else -> Palette.Text
          },
          tween(200),
          label = "segment ink",
      )
      Box(
          Modifier.defaultMinSize(minWidth = dims.touch * 1.4f, minHeight = dims.touch)
              .focusRing(CircleShape)
              .clip(CircleShape)
              .background(fill)
              .selectable(selected = on, role = role, onClick = { onPick(value) })
              .padding(horizontal = dims.gap),
          contentAlignment = Alignment.Center,
      ) {
        Text(label, style = type.button.copy(color = ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), maxLines = 1)
      }
    }
  }
}

/** A small DwellPlay drawn in [theme]'s colours, whatever the current theme: the picture to pick. */
@Composable
private fun ThemeTile(theme: AppTheme, selected: Boolean, onPick: () -> Unit, modifier: Modifier = Modifier) {
  val dims = LocalDims.current
  val type = LocalType.current
  val c = theme.colors
  val outer = RoundedCornerShape(dims.sheetCorner)
  val ring by animateColorAsState(if (selected) c.accent else Palette.Hairline, tween(220, easing = Glide), label = "tile ring")
  Column(
      modifier.focusRing(outer).clip(outer)
          .selectable(selected = selected, role = Role.RadioButton, onClick = onPick)
          .padding(bottom = 8.dp)
  ) {
    BoxWithConstraints(
        Modifier.fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(outer)
            .background(c.canvas)
            .border(if (selected) 2.dp else 1.dp, ring, outer)
    ) {
      // Everything scales with the tile, so it reads the same on a phone and a car panel.
      val u: Dp = maxWidth / 20
      Column(Modifier.padding(u * 1.4f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Image(
              rememberVectorPainter(Icons.Monogram),
              contentDescription = null,
              colorFilter = ColorFilter.tint(c.accent),
              modifier = Modifier.height(u * 1.2f).aspectRatio(Icons.MARK_ASPECT),
          )
          Spacer(Modifier.width(u * 0.6f))
          Box(Modifier.width(u * 5f).height(u * 0.8f).clip(CircleShape).background(c.text))
        }
        Spacer(Modifier.height(u * 1.2f))
        Row(horizontalArrangement = Arrangement.spacedBy(u * 0.8f)) {
          MiniCard(c.surfaceHigh, c.accent, progress = 0.45f, u = u)
          MiniCard(c.surfaceHigh, c.accent, progress = 0f, u = u)
        }
        Spacer(Modifier.height(u * 0.7f))
        Box(Modifier.width(u * 6f).height(u * 0.6f).clip(CircleShape).background(c.text2.copy(alpha = 0.7f)))
      }
      // The dock, with its current tab in the accent.
      Row(
          Modifier.align(Alignment.BottomCenter)
              .padding(bottom = u * 1.1f)
              .clip(CircleShape)
              .background(c.surface)
              .border(1.dp, c.hairline, CircleShape)
              .padding(u * 0.35f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(u * 0.5f),
      ) {
        Box(Modifier.width(u * 3.4f).height(u * 1.4f).clip(CircleShape).background(c.accent))
        repeat(3) { Box(Modifier.padding(horizontal = u * 0.25f).size(u * 0.7f).clip(CircleShape).background(c.text2)) }
      }
    }
    Spacer(Modifier.height(10.dp))
    Text(theme.label, style = type.title, modifier = Modifier.padding(horizontal = 4.dp))
    Text(if (selected) "In use" else theme.blurb, style = type.meta, maxLines = 2, modifier = Modifier.padding(horizontal = 4.dp))
  }
}

@Composable
private fun MiniCard(fill: Color, accent: Color, progress: Float, u: Dp) {
  Box(Modifier.width(u * 7.6f).aspectRatio(16f / 9f).clip(RoundedCornerShape(u * 0.5f)).background(fill)) {
    if (progress > 0f) Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(progress).height(u * 0.3f).background(accent))
  }
}

/**
 * An API key. With one working, only its status and a button to change it show; the field opens on
 * request (or straight away when there is no key yet).
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun KeyEditor(
    status: String?,
    explainer: String,
    label: String,
    saved: String,
    onSave: (String) -> Unit,
    extra: (@Composable () -> Unit)? = null,
) {
  val dims = LocalDims.current
  val type = LocalType.current
  var editing by rememberSaveable { mutableStateOf(false) }
  var draft by remember(saved) { mutableStateOf(saved) }
  Column(verticalArrangement = Arrangement.spacedBy(dims.gap / 2)) {
    Text(status ?: explainer, style = type.body.copy(color = Palette.Text2))
    if (status == null || editing) {
      DwellField(draft, label, { draft = it.trim() }, password = true)
    }
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      if (status == null || editing) {
        ActionButton("Save key", {
          onSave(draft)
          editing = false
        }, primary = draft != saved)
        if (saved.isNotBlank()) {
          ActionButton("Remove key", {
            draft = ""
            onSave("")
            editing = false
          })
        }
      } else {
        ActionButton(if (saved.isNotBlank()) "Change key" else "Use my own key", { editing = true })
      }
      extra?.invoke()
    }
  }
}

@Composable
private fun Info(title: String, value: String) {
  val type = LocalType.current
  Column(Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
    Text(title, style = type.title)
    Text(value, style = type.meta)
  }
}
