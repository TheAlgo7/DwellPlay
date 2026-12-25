package com.thealgothrim.dwellplay.ui

import androidx.compose.ui.semantics.heading
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.core.links.LinkKind
import com.thealgothrim.dwellplay.core.links.Links
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.core.search.LocalSearch
import com.thealgothrim.dwellplay.sources.AddResult
import com.thealgothrim.dwellplay.sources.SearchResults
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalHostCorners
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import kotlinx.coroutines.launch

/** A search as it stands: what was typed, what came back and whether something is still being asked. */
class SearchState {
  var query by mutableStateOf("")
  var results by mutableStateOf<SearchResults?>(null)
  var searching by mutableStateOf(false)
}

/**
 * One slot for everything: words to look for, or a link to play. What's on the device answers as you type; YouTube and servers
 * are asked when you press search (each YouTube search costs API quota).
 */
@Composable
fun FindScreen(state: SearchState, actions: AppActions, onBack: () -> Unit) {
  val library = AppGraph.library
  val dims = LocalDims.current
  val type = LocalType.current
  val scope = rememberCoroutineScope()
  val focus = LocalFocusManager.current
  val keyboard = LocalSoftwareKeyboardController.current
  val focusRequester = remember { FocusRequester() }
  var query by state::query
  var results by state::results
  var searching by state::searching
  val phone by library.phone.collectAsState()
  val saved by library.saved.collectAsState()
  val prefs by AppGraph.settings.prefs.collectAsState()

  val local = remember(query, phone, saved) { if (query.isBlank()) emptyList() else LocalSearch.search(phone + saved + AppGraph.library.history.value, query) }

  // A pasted YouTube or stream link is something to play, not words to search for.
  val isLink = remember(query) { query.isNotBlank() && Links.classify(query) !is LinkKind.Unsupported }

  fun runSearch() {
    val q = query.trim()
    if (q.isEmpty()) return
    focus.clearFocus()
    keyboard?.hide()
    // One at a time, and never the same words twice: every YouTube search uses up the daily allowance.
    if (searching || (!isLink && results?.query == q)) return
    searching = true
    scope.launch {
      try {
        if (isLink) {
          when (val added = library.addLink(q)) {
            is AddResult.Added -> actions.open(added.video, listOf(added.video))
            is AddResult.Rejected -> AppMessages.say(added.reason)
          }
        } else {
          val found = library.search(q)
          // An answer to words that have changed since is not this search's answer.
          if (query.trim() == q) results = found
        }
      } finally {
        searching = false
      }
    }
  }

  // Straight to typing when the box is empty; coming back to results leaves the keyboard down.
  LaunchedEffect(Unit) { if (query.isBlank()) runCatching { focusRequester.requestFocus() } }

  Column(Modifier.fillMaxSize()) {
    Row(Modifier.padding(start = (dims.gutter - 10.dp).coerceAtLeast(0.dp)), verticalAlignment = Alignment.CenterVertically) {
    IconAction(Icons.Back, "Back", onClick = onBack)
    OutlinedTextField(
        value = query,
        onValueChange = {
          query = it
          if (results?.query != it.trim()) results = null
        },
        // Stops short of Android Auto's Exit button, which would cover the clear button.
        modifier =
            Modifier.weight(1f)
                .padding(start = 6.dp, end = dims.gutter + LocalHostCorners.current.end, top = dims.gap, bottom = dims.gap)
                .sunken(RoundedCornerShape(dims.touch / 2 + 6.dp))
                .focusRequester(focusRequester),
        textStyle = type.title,
        singleLine = true,
        placeholder = { Text("Search, or paste a link", style = type.body.copy(color = Palette.Text3), maxLines = 1) },
        leadingIcon = { Icon(Icons.Search, null, modifier = Modifier.size(dims.icon)) },
        trailingIcon = {
          if (query.isNotEmpty()) IconAction(Icons.Close, "Clear", onClick = { query = ""; results = null })
        },
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions(onSearch = { runSearch() }),
        shape = RoundedCornerShape(dims.touch / 2 + 6.dp),
        colors = wellFieldColors(),
    )
    }
    val r = results
    if (query.isBlank()) {
      Column(Modifier.gutters().padding(top = 4.dp), verticalArrangement = Arrangement.spacedBy(dims.gap + 6.dp)) {
        PasteLinkBar(actions)
        Text(
            if (prefs.effectiveYouTubeKey != null) "Your own titles show as you type. Press search on the keyboard to look on YouTube and your servers too."
            else "Your own titles show as you type. To look on YouTube as well, add a free key in Settings, Online.",
            style = type.body.copy(color = Palette.Text2),
            modifier = Modifier.padding(horizontal = 4.dp),
        )
      }
      return@Column
    }
    LazyColumn(
        Modifier.widthIn(max = 920.dp),
        contentPadding = PaddingValues(start = dims.gutter, end = dims.gutter, top = 6.dp, bottom = dims.section * 2 + LocalChromeInsets.current.bottom),
        verticalArrangement = Arrangement.spacedBy(dims.gap + 4.dp),
    ) {
      item {
        Row(verticalAlignment = Alignment.CenterVertically) {
          ActionButton(
              when {
                isLink && searching -> "Adding"
                isLink -> "Play this link"
                searching -> "Searching"
                else -> "Search YouTube and servers"
              },
              ::runSearch,
              icon = if (isLink) Icons.Play else Icons.Search,
              primary = r == null,
              enabled = !searching,
          )
          if (searching) {
            Spacer(Modifier.width(12.dp))
            Spinner()
          }
        }
      }
      found("Yours", local, actions)
      if (r != null) {
        found("Your servers", r.servers, actions)
        found("YouTube", r.youtube, actions)
        r.youtubeNote?.let { note -> item { Notice(note, "Settings") { actions.goTo(Tab.SETTINGS) } } }
        if (local.isEmpty() && r.servers.isEmpty() && r.youtube.isEmpty()) {
          item { Text("Nothing matched \"${r.query}\".", style = type.body.copy(color = Palette.Text2), modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        }
      }
    }
  }
}

/** One kind of result: a heading, then its videos as on the deck. */
private fun LazyListScope.found(title: String, videos: List<Video>, actions: AppActions) {
  if (videos.isEmpty()) return
  item(key = "h-$title") { Text(title, style = LocalType.current.heading, modifier = Modifier.padding(top = 8.dp).semantics { heading() }) }
  items(videos, key = { "$title-${it.id}" }) { v -> Tape(v, { actions.open(v, videos) }) }
}
