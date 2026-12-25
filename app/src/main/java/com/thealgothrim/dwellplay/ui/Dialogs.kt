package com.thealgothrim.dwellplay.ui

import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.material3.TextFieldColors
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.thealgothrim.dwellplay.core.films.FilmChoice
import coil3.compose.AsyncImage
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.core.jellyfin.JellyfinAuthException
import com.thealgothrim.dwellplay.core.model.MediaRef
import com.thealgothrim.dwellplay.core.model.SourceType
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.sources.AddResult
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.youtube.openInYouTube
import kotlinx.coroutines.launch

@Composable
fun DialogHost(dialog: AppDialog, onDismiss: () -> Unit, actions: AppActions) {
  Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
    val dims = LocalDims.current
    Column(
        Modifier.padding(dims.gutter)
            .widthIn(max = 760.dp)
            .fillMaxWidth()
            .panel(dims.sheetCorner)
            .verticalScroll(rememberScrollState())
            .padding(dims.gap + 6.dp),
        verticalArrangement = Arrangement.spacedBy(dims.gap / 2),
    ) {
      when (dialog) {
        AppDialog.AddYouTube -> AddLink(youtube = true, onDismiss)
        AppDialog.AddStream -> AddLink(youtube = false, onDismiss)
        AppDialog.AddSource -> AddSource(onDismiss, actions)
        is AppDialog.Jellyfin -> JellyfinSignIn(dialog.address, onDismiss)
        is AppDialog.Manage -> Manage(dialog.video, onDismiss, actions)
        is AppDialog.Confirm -> Confirm(dialog, onDismiss)
      }
    }
  }
}

@Composable
private fun Confirm(d: AppDialog.Confirm, onDismiss: () -> Unit) {
  val type = LocalType.current
  Text(d.title, style = type.heading, modifier = Modifier.semantics { heading() })
  Text(d.body, style = type.body.copy(color = Palette.Text2))
  ButtonRow {
    ActionButton("Cancel", onDismiss)
    ActionButton(d.action, {
      onDismiss()
      d.onConfirm()
    }, primary = true)
  }
}

/** The Add key: what can go in, each one press away. */
@Composable
private fun AddSource(onDismiss: () -> Unit, actions: AppActions) {
  val type = LocalType.current
  val dims = LocalDims.current
  Text("Add to DwellPlay", style = type.heading, modifier = Modifier.semantics { heading() })
  Column(Modifier.padding(vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(dims.gap)) {
    AddRow(Icons.Embed, "YouTube link", "A video or a whole playlist") { actions.dialog(AppDialog.AddYouTube) }
    AddRow(Icons.Link, "Stream or file link", "HLS, DASH or a video file you own") { actions.dialog(AppDialog.AddStream) }
    AddRow(Icons.Folder, "Folder or USB drive", "Only the folder you pick is read") {
      onDismiss()
      actions.pickFolder()
    }
    AddRow(Icons.Server, "Jellyfin server", "Your own films, shows and music videos") { actions.dialog(AppDialog.Jellyfin()) }
  }
  Text("Netflix, Prime Video and other subscriptions only play in their own apps.", style = type.meta)
  ButtonRow { ActionButton("Close", onDismiss) }
}

@Composable
private fun AddRow(icon: ImageVector, title: String, body: String, onClick: () -> Unit) {
  val type = LocalType.current
  val dims = LocalDims.current
  val interaction = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(dims.corner + 4.dp)
  Row(
      Modifier.fillMaxWidth().focusRing(shape).key(shape, interaction, depth = 4.dp)
          .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = felt(onClick))
          .heightIn(min = dims.touch + 16.dp).padding(horizontal = dims.gap, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    IconSeat(icon)
    Spacer(Modifier.padding(start = dims.gap))
    Column(Modifier.weight(1f)) {
      Text(title, style = type.title)
      Text(body, style = type.meta)
    }
  }
}

@Composable
private fun AddLink(youtube: Boolean, onDismiss: () -> Unit) {
  val type = LocalType.current
  val dims = LocalDims.current
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  // Starts empty on purpose. Pre-filling it from the clipboard put the cursor at the start of the
  // link, so pasting again (the natural thing to do) spliced a second link into the first.
  var url by remember { mutableStateOf("") }
  var name by remember { mutableStateOf("") }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }
  // The keyboard comes up with the dialog, so the dialog settles once instead of jumping on the first tap.
  val focus = remember { FocusRequester() }
  LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
  val add = {
    if (url.isNotBlank() && !busy) {
      busy = true
      scope.launch {
        when (val r = AppGraph.library.addLink(url, name)) {
          is AddResult.Added -> {
            AppMessages.say("Added ${r.video.title}")
            onDismiss()
          }
          is AddResult.Rejected -> error = r.reason
        }
        busy = false
      }
    }
  }

  Text(if (youtube) "Add a YouTube video or playlist" else "Add a stream or file link", style = type.heading, modifier = Modifier.semantics { heading() })
  Text(
      if (youtube) "Paste a youtube.com or youtu.be link. Next time, share it from the YouTube app instead: tap Share, then DwellPlay."
      else "An HLS (.m3u8), DASH (.mpd) or video file link that you own or have rights to.",
      style = type.meta,
  )
  DwellField(
      url,
      if (youtube) "YouTube link" else "Link",
      { url = it; error = null },
      keyboardType = KeyboardType.Uri,
      modifier = Modifier.focusRequester(focus),
      imeAction = if (youtube) ImeAction.Go else ImeAction.Next,
      onImeAction = if (youtube) add else null,
  )
  if (!youtube) DwellField(name, "Name (optional)", { name = it }, imeAction = ImeAction.Go, onImeAction = add)
  error?.let { Text(it, style = type.body.copy(color = Palette.Error), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }) }
  ButtonRow {
    // Replaces what is in the box rather than adding to it, and keeps just the link from shared text.
    ActionButton("Paste", { (clipboardLink(context) ?: clipboardText(context))?.let { url = it; error = null } })
    ActionButton("Cancel", onDismiss)
    ActionButton(if (busy) "Adding" else "Add", enabled = url.isNotBlank() && !busy, primary = true, onClick = add)
  }
}

@Composable
private fun JellyfinSignIn(address: String?, onDismiss: () -> Unit) {
  val type = LocalType.current
  val dims = LocalDims.current
  val scope = rememberCoroutineScope()
  var server by remember { mutableStateOf(address.orEmpty()) }
  var user by remember { mutableStateOf("") }
  var password by remember { mutableStateOf("") }
  var busy by remember { mutableStateOf(false) }
  var error by remember { mutableStateOf<String?>(null) }

  Text("Connect a Jellyfin server", style = type.heading, modifier = Modifier.semantics { heading() })
  Text("The address you open Jellyfin with, like 192.168.1.20:8096 or jellyfin.example.com. The sign-in is stored encrypted on ${com.thealgothrim.dwellplay.car.Device.here}.", style = type.meta)
  DwellField(server, "Server address", { server = it; error = null }, keyboardType = KeyboardType.Uri)
  DwellField(user, "User name", { user = it; error = null })
  DwellField(password, "Password", { password = it; error = null }, password = true)
  error?.let { Text(it, style = type.body.copy(color = Palette.Error), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Assertive }) }
  Text(
      "Try Jellyfin's public demo server",
      style = type.body.copy(color = Palette.Text),
      modifier =
          Modifier.focusRing(RoundedCornerShape(dims.corner)).clickable(role = Role.Button, onClick = felt {
                server = "https://demo.jellyfin.org/stable"
                user = "demo"
                password = ""
              })
              .heightIn(min = dims.touch)
              .wrapContentHeight(),
  )
  ButtonRow {
    ActionButton("Cancel", onDismiss)
    ActionButton(if (busy) "Connecting" else "Connect", enabled = server.isNotBlank() && user.isNotBlank() && !busy, primary = true, onClick = {
      busy = true
      scope.launch {
        try {
          val login = AppGraph.jellyfin.signIn(server, user.trim(), password)
          val s = AppGraph.library.addServer(login)
          AppMessages.say("Connected to ${s.name}")
          onDismiss()
        } catch (e: JellyfinAuthException) {
          error = e.message
        } catch (e: Exception) {
          error = e.message ?: "Couldn't connect."
        }
        busy = false
      }
    })
  }
}

@Composable
private fun Manage(video: Video, onDismiss: () -> Unit, actions: AppActions) {
  val type = LocalType.current
  val dims = LocalDims.current
  val context = LocalContext.current
  val library = AppGraph.library
  val saved by library.saved.collectAsState()
  val isSaved = saved.any { it.id == video.id }
  var choosing by remember { mutableStateOf(false) }
  if (choosing) {
    ChooseFilm(video, onDone = onDismiss, onBack = { choosing = false })
    return
  }
  Row(verticalAlignment = Alignment.CenterVertically) {
    Artwork(video, Modifier.height(dims.touch * 1.4f).aspectRatio(16f / 9f))
    Spacer(Modifier.padding(start = dims.gap / 2))
    Column(Modifier.weight(1f)) {
      Text(video.title, style = type.title, maxLines = 2)
      Text(video.subtitle ?: video.type.label(), style = type.meta, maxLines = 1)
    }
  }
  ButtonRow {
    ActionButton("Play", {
      onDismiss()
      actions.open(video, listOf(video))
    }, icon = Icons.Play, primary = true)
    if (video.type == SourceType.YOUTUBE) {
      val ref = video.ref as? MediaRef.YouTube
      ActionButton("Open in YouTube", { openInYouTube(context, ref?.videoId, ref?.playlistId) }, icon = Icons.Open)
    }
    if ((video.type == SourceType.PHONE || video.type == SourceType.FOLDER) && AppGraph.filmCatalog.enabled) {
      ActionButton("Change artwork", { choosing = true })
    }
    if (isSaved) {
      ActionButton("Remove", {
        library.removeSaved(video.id)
        AppMessages.say("Removed ${video.title}")
        onDismiss()
      }, icon = Icons.Delete)
    }
    ActionButton("Close", onDismiss)
  }
}

/**
 * Picks the film a video is, or comes from, when the automatic match is wrong or missing. Searches
 * TMDB; "Part of this film" keeps the video's own name and uses a plain still from the film.
 */
@Composable
private fun ChooseFilm(video: Video, onDone: () -> Unit, onBack: () -> Unit) {
  val type = LocalType.current
  val dims = LocalDims.current
  val scope = rememberCoroutineScope()
  var query by remember { mutableStateOf(video.subtitle?.substringBefore(" · ")?.takeIf { it.any(Char::isLetter) } ?: video.title) }
  var results by remember { mutableStateOf<List<FilmChoice>>(emptyList()) }
  var clip by remember { mutableStateOf(video.title.contains(" - ")) }
  var busy by remember { mutableStateOf(false) }
  // What the list is doing, in words: silence looked the same whether it was slow, empty or offline.
  var note by remember { mutableStateOf<String?>(null) }
  LaunchedEffect(query) {
    results = emptyList()
    note = null
    if (query.length < 2) return@LaunchedEffect
    note = "Searching"
    kotlinx.coroutines.delay(350)
    try {
      results = AppGraph.filmCatalog.search(query)
      note = if (results.isEmpty()) "No film called \"$query\". Try a shorter name." else null
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (e: Exception) {
      note = "Couldn't reach TMDB. Check the connection."
    }
  }
  Text("Which film is this?", style = type.heading, modifier = Modifier.semantics { heading() })
  Text(video.title, style = type.meta, maxLines = 2)
  DwellField(query, "Search films", { query = it })
  Row(
      Modifier.fillMaxWidth().heightIn(min = dims.touch).focusRing(RoundedCornerShape(dims.corner)).toggleable(value = clip, role = Role.Switch, onValueChange = feltSwitch { clip = it }),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text("Part of this film (keep the video's own name)", style = type.body, modifier = Modifier.weight(1f))
    Spacer(Modifier.padding(start = dims.gap))
    StatePill(clip)
  }
  note?.let { Text(it, style = type.body.copy(color = Palette.Text2), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
  results.forEach { f ->
    Row(
        Modifier.fillMaxWidth().focusRing(RoundedCornerShape(dims.corner)).clip(RoundedCornerShape(dims.corner)).clickable(enabled = !busy, role = Role.Button, onClick = felt {
          busy = true
          scope.launch {
            val art = runCatching { AppGraph.filmCatalog.artFor(f, clip) }.getOrNull()
            if (art != null) {
              AppGraph.films.choose(video, art)
              AppMessages.say("Artwork from ${f.title}")
              onDone()
            } else {
              AppMessages.say("Couldn't reach TMDB")
              busy = false
            }
          }
        }).padding(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      AsyncImage(model = f.posterUrl, contentDescription = null, modifier = Modifier.height(dims.touch).aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)))
      Spacer(Modifier.padding(start = dims.gap / 2))
      Column(Modifier.weight(1f)) {
        Text(f.title, style = type.body, maxLines = 2)
        f.year?.let { Text(it.toString(), style = type.meta) }
      }
    }
  }
  ButtonRow {
    ActionButton("Use the video's own picture", {
      AppGraph.films.choose(video, null)
      onDone()
    })
    ActionButton("Back", onBack)
  }
}

/** Dialog buttons, right-aligned, wrapping to a second line on narrow phones. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ButtonRow(content: @Composable FlowRowScope.() -> Unit) {
  val dims = LocalDims.current
  FlowRow(
      Modifier.fillMaxWidth().padding(top = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(dims.gap, Alignment.End),
      verticalArrangement = Arrangement.spacedBy(dims.gap),
      content = content,
  )
}

@Composable
fun DwellField(
    value: String,
    label: String,
    onChange: (String) -> Unit,
    password: Boolean = false,
    keyboardType: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier,
    imeAction: ImeAction = ImeAction.Default,
    onImeAction: (() -> Unit)? = null,
) {
  val type = LocalType.current
  val dims = LocalDims.current
  Column(modifier.fillMaxWidth()) {
    Text(label, style = type.meta, modifier = Modifier.padding(start = 6.dp, bottom = 6.dp).clearAndSetSemantics {})
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        modifier = Modifier.fillMaxWidth().sunken(RoundedCornerShape(dims.corner)).semantics { contentDescription = label },
        textStyle = type.body,
        singleLine = true,
        visualTransformation = if (password) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(keyboardType = if (password) KeyboardType.Password else keyboardType, autoCorrectEnabled = false, imeAction = imeAction),
        keyboardActions = KeyboardActions(onAny = { onImeAction?.invoke() ?: defaultKeyboardAction(imeAction) }),
        shape = RoundedCornerShape(dims.corner),
        colors = wellFieldColors(),
    )
  }
}

/** A text field pressed into the surface. The outline is what makes it findable; the shade is only depth. */
@Composable
fun wellFieldColors(): TextFieldColors =
    OutlinedTextFieldDefaults.colors(
        focusedBorderColor = Palette.AccentInk,
        unfocusedBorderColor = Palette.Edge,
        cursorColor = Palette.AccentInk,
    )
