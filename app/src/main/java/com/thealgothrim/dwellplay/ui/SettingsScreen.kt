package com.thealgothrim.dwellplay.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.ui.theme.isCar
import com.thealgothrim.dwellplay.ui.theme.ThemeState
import com.thealgothrim.dwellplay.ui.theme.Themes

/** Settings in a few short tabs rather than one long list, each about a screen tall. */
private enum class SettingsTab(val label: String) {
  PLAYBACK("Playback"),
  LOOK("Look"),
  ONLINE("Online"),
  ABOUT("About"),
}

/** The house curve, for state changes in here. */
private val Glide = CubicBezierEasing(0.22f, 1f, 0.36f, 1f)

@Composable
fun SettingsScreen(screen: Screen, actions: AppActions, onBack: () -> Unit) {
  val dims = LocalDims.current
  val type = LocalType.current
  var tab by rememberSaveable { mutableStateOf(SettingsTab.PLAYBACK) }

  // Rows read badly stretched across a wide car panel: the content keeps a comfortable width.
  LazyColumn(
      Modifier.fillMaxHeight().widthIn(max = 920.dp),
      contentPadding = PaddingValues(start = dims.gutter, end = dims.gutter, top = dims.gap / 2, bottom = dims.gutter + LocalChromeInsets.current.bottom),
      verticalArrangement = Arrangement.spacedBy(dims.gap / 2),
  ) {
    item {
      // With a back arrow, the row shifts so the arrow itself (not its touch target) lines up with the content.
      val shift = -(dims.touch - dims.icon) / 2
      Row(Modifier.offset(x = shift), verticalAlignment = Alignment.CenterVertically) {
        IconAction(Icons.Back, "Back", onClick = onBack, modifier = Modifier.padding(end = 4.dp))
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
      SettingsTab.PLAYBACK -> playbackTab(screen)
      SettingsTab.LOOK -> lookTab()
      SettingsTab.ONLINE -> onlineTab()
      SettingsTab.ABOUT -> aboutTab(screen, actions)
    }
  }
}

private fun LazyListScope.playbackTab(screen: Screen) {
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
  // Only the phone vibrates, so only the phone offers it.
  if (!screen.isCar) item {
    val settings = AppGraph.settings
    val prefs by settings.prefs.collectAsState()
    val feel = rememberFeel()
    OnOffRow("Vibrate on taps", "Works even if touch vibration is off on your phone.", prefs.vibrate) { on ->
      settings.update { it.copy(vibrate = on) }
      // Switched on, it shows straight away what it feels like.
      if (on) feel?.switched(true)
    }
  }
}

private fun LazyListScope.lookTab() {
  item {
    val dims = LocalDims.current
    // Each a small DwellPlay in that theme's own material. One tap picks.
    BoxWithConstraints(Modifier.fillMaxWidth()) {
      // Fewer across at large text, so "Champagne" is never broken in two.
      val word = with(LocalDensity.current) { LocalType.current.title.fontSize.toDp() } * 5.6f
      val fits = (maxWidth / (word + dims.gap + 4.dp)).toInt().coerceAtLeast(1)
      val across = (if (maxWidth >= 760.dp) 4 else if (maxWidth >= 520.dp) 3 else 2).coerceAtMost(fits)
      Column(verticalArrangement = Arrangement.spacedBy(dims.gap + 6.dp)) {
        for (row in AppTheme.entries.chunked(across)) {
          Row(horizontalArrangement = Arrangement.spacedBy(dims.gap + 4.dp)) {
            for (t in row) ThemeTile(t, selected = ThemeState.theme == t, onPick = { Themes.choose(AppGraph.settings, t) }, modifier = Modifier.weight(1f))
            repeat(across - row.size) { Spacer(Modifier.weight(1f)) }
          }
        }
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
 * (a raised accent key when on, pressed in when off), never a tick or a switch.
 */
@Composable
private fun OnOffRow(title: String, body: String?, on: Boolean, onChange: (Boolean) -> Unit) {
  val interaction = remember { MutableInteractionSource() }
  val dims = LocalDims.current
  val type = LocalType.current
  Row(
      Modifier.fillMaxWidth()
          .defaultMinSize(minHeight = dims.touch)
          .focusRing(RoundedCornerShape(dims.corner))
          .toggleable(value = on, interactionSource = interaction, indication = null, role = Role.Switch, onValueChange = feltSwitch(onChange))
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
  val ink by animateColorAsState(if (on) Palette.OnAccent else Palette.Text2, tween(200), label = "pill ink")
  // The row speaks the state (Switch role); the word here is for the eye.
  Box(
      Modifier.clearAndSetSemantics {}
          .defaultMinSize(minWidth = dims.touch * 1.35f, minHeight = dims.touch * 0.72f)
          .then(if (on) Modifier.raised(CircleShape, 4.dp, accent = true) else Modifier.sunken(CircleShape, 3.dp)),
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
 * One-tap choices in a trough, the chosen one a raised key. [accent]: in the accent (a setting's
 * state). Without it, in plain material (which tab is showing), keeping the accent for states.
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
      modifier.sunken(shape).padding(4.dp),
      horizontalArrangement = Arrangement.spacedBy(2.dp),
  ) {
    for ((value, label) in options) {
      val on = value == selected
      val interaction = remember(value) { MutableInteractionSource() }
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
              .key(CircleShape, interaction, rest = if (on) 1f else 0f, depth = 3.dp, accent = on && accent)
              .selectable(selected = on, interactionSource = interaction, indication = null, role = role, onClick = felt { onPick(value) })
              .padding(horizontal = dims.gap),
          contentAlignment = Alignment.Center,
      ) {
        Text(label, style = type.button.copy(color = ink, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Medium), maxLines = 1)
      }
    }
  }
}

/** A small DwellPlay in [theme]'s own material, whatever the current theme: the picture to pick. */
@Composable
private fun ThemeTile(theme: AppTheme, selected: Boolean, onPick: () -> Unit, modifier: Modifier = Modifier) {
  val dims = LocalDims.current
  val type = LocalType.current
  val c = theme.colors
  val outer = RoundedCornerShape(dims.sheetCorner)
  val ring by animateColorAsState(if (selected) c.accentInk else Color.Transparent, tween(220, easing = Glide), label = "tile ring")
  val interaction = remember { MutableInteractionSource() }
  Column(
      modifier.focusRing(outer)
          .selectable(selected = selected, interactionSource = interaction, indication = null, role = Role.RadioButton, onClick = felt(onPick))
          .padding(bottom = 4.dp)
  ) {
    Box(Modifier.key(outer, interaction).border(2.dp, ring, outer).padding(5.dp)) {
      BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(4f / 3f).clip(RoundedCornerShape(dims.sheetCorner - 5.dp)).background(c.canvas)) {
        // Everything scales with the tile, so it reads the same on a phone and a car panel.
        val u: Dp = maxWidth / 20
        Column(Modifier.padding(u * 1.6f)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                rememberVectorPainter(Icons.Monogram),
                contentDescription = null,
                colorFilter = ColorFilter.tint(c.accentInk),
                modifier = Modifier.height(u * 1.4f).aspectRatio(Icons.MARK_ASPECT),
            )
            Spacer(Modifier.width(u * 0.6f))
            Box(Modifier.width(u * 5f).height(u * 0.8f).clip(CircleShape).background(c.text))
          }
          Spacer(Modifier.height(u))
          // The player unit: its screen, the groove and the play key.
          Row(Modifier.fillMaxWidth().raised(RoundedCornerShape(u * 1.4f), u * 0.45f, colors = c).padding(u * 0.7f), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f).height(u * 5.4f).sunken(RoundedCornerShape(u * 0.9f), u * 0.3f, colors = c)) {
              Box(Modifier.align(Alignment.BottomCenter).padding(u * 0.7f).fillMaxWidth().height(u * 0.45f).clip(CircleShape).background(c.shade)) {
                Box(Modifier.fillMaxWidth(0.45f).height(u * 0.45f).clip(CircleShape).background(c.accentInk))
              }
            }
            Box(Modifier.padding(start = u * 0.9f, end = u * 0.2f).size(u * 3.2f).raised(CircleShape, u * 0.25f, accent = true, colors = c))
          }
          Spacer(Modifier.height(u * 0.9f))
          // Its source keys, the first one in and lit.
          Row(horizontalArrangement = Arrangement.spacedBy(u * 0.8f)) {
            repeat(4) { i ->
              val key = RoundedCornerShape(u * 0.7f)
              Box(Modifier.weight(1f).height(u * 2f).then(if (i == 0) Modifier.sunken(key, u * 0.25f, colors = c) else Modifier.raised(key, u * 0.3f, colors = c)), contentAlignment = Alignment.Center) {
                Box(Modifier.width(u * 1.2f).height(u * 0.4f).clip(CircleShape).background(if (i == 0) c.accentInk else c.text2))
              }
            }
          }
        }
      }
    }
    Spacer(Modifier.height(12.dp))
    Text(theme.label, style = type.title, modifier = Modifier.padding(horizontal = 4.dp))
    Text(if (selected) "In use" else theme.blurb, style = type.meta, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp))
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
    FlowRow(horizontalArrangement = Arrangement.spacedBy(dims.gap), verticalArrangement = Arrangement.spacedBy(dims.gap)) {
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
