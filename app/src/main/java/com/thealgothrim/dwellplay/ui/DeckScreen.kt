package com.thealgothrim.dwellplay.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.car.Device
import com.thealgothrim.dwellplay.core.jellyfin.JellyfinAuthException
import com.thealgothrim.dwellplay.core.model.MediaRef
import com.thealgothrim.dwellplay.core.model.Source
import com.thealgothrim.dwellplay.core.model.SourceType
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.core.policy.ResumeRules
import com.thealgothrim.dwellplay.core.policy.Screen
import com.thealgothrim.dwellplay.core.policy.formatClock
import com.thealgothrim.dwellplay.core.youtube.YOUTUBE_SOURCE_ID
import com.thealgothrim.dwellplay.sources.PhoneVideos
import com.thealgothrim.dwellplay.sources.STREAMS_SOURCE_ID
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalHostCorners
import com.thealgothrim.dwellplay.ui.theme.LocalScreen
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.ui.theme.isCar

/*
 * The deck: DwellPlay as one player unit. Its screen shows what is on or was last on, with the key
 * that carries on. Under it are the source keys, one of them always in, and that source's videos.
 * There is no separate library to go to and no page for managing sources.
 */

private data class SourceEntry(val id: String, val name: String, val key: String, val type: SourceType, val source: Source? = null)

@Composable
fun DeckScreen(screen: Screen, nav: AppNav, actions: AppActions, wide: Boolean) {
  val library = AppGraph.library
  val context = LocalContext.current
  val dims = LocalDims.current
  val sources by library.sources.collectAsState()
  val phone by library.phone.collectAsState()
  val saved by library.saved.collectAsState()
  val folders by library.folders.collectAsState()

  val entries =
      listOf(
          SourceEntry(YOUTUBE_SOURCE_ID, "YouTube", "YouTube", SourceType.YOUTUBE),
          SourceEntry(PhoneVideos.SOURCE_ID, if (Device.isCar) "In this car" else "On this phone", if (Device.isCar) "Car" else "Phone", SourceType.PHONE),
          SourceEntry(STREAMS_SOURCE_ID, "Links", "Links", SourceType.STREAM),
      ) + sources.map { SourceEntry(it.id, it.name, it.name, it.type, it) }
  // The key left in last time, or the first source with something in it.
  val lastSource = remember { DeckMemory.source(context) }
  val wantedSource = nav.librarySource ?: lastSource
  val selected =
      entries.firstOrNull { it.id == wantedSource }
          ?: when {
            saved.any { it.type == SourceType.YOUTUBE } -> entries[0]
            phone.isNotEmpty() -> entries[1]
            else -> entries.firstOrNull { it.type == SourceType.JELLYFIN } ?: entries[0]
          }
  val select = { id: String ->
    if (nav.librarySource != id) {
      nav.librarySource = id
      DeckMemory.keepSource(context, id)
    }
    nav.browse.clear()
  }
  val server = if (selected.type == SourceType.JELLYFIN) rememberListing(selected, nav) else null
  var filter by remember(selected.id) { mutableStateOf<String?>(null) }
  val videos =
      when (selected.type) {
        SourceType.YOUTUBE, SourceType.STREAM -> saved.filter { it.type == selected.type }
        SourceType.PHONE -> phone
        SourceType.FOLDER -> folders[selected.id].orEmpty()
        SourceType.JELLYFIN -> server?.items.orEmpty()
      }

  BoxWithConstraints(Modifier.fillMaxSize()) {
    val room = maxWidth
    val corners = LocalHostCorners.current
    val bottom = dims.section + LocalChromeInsets.current.bottom
    if (wide) {
      // Two halves of one unit: the screen and its key stay put on the left, sources on the right.
      // A 7-inch car screen has no height to spare: the slot goes up between Android Auto's corner
      // buttons and the source keys stay on one row, so videos show without scrolling.
      val short = screen.isCar && maxHeight < 540.dp
      val header = !short && maxHeight - dims.gap > 420.dp
      val top =
          when {
            short -> maxOf(corners.height, dims.touch + 8.dp) + 12.dp
            header -> maxOf(dims.touch, corners.height) + dims.gap
            else -> corners.height
          }
      // As large as the height allows, and no wider than its half, so no gap opens beside it.
      val foot = dims.play + 76.dp
      val picture = minOf(room * (if (short) 0.44f else 0.46f) - dims.gutter - 28.dp, (maxHeight - dims.gap - top - foot) * 16f / 9f).coerceAtLeast(160.dp)
      val left = picture + 28.dp
      Column(Modifier.fillMaxSize()) {
        if (short) {
          Box(Modifier.fillMaxWidth().height(top - 12.dp).padding(start = maxOf(corners.start, dims.gutter), end = maxOf(corners.end, dims.gutter)), contentAlignment = Alignment.Center) {
            FindSlot(actions, height = dims.touch)
          }
        }
        Row(Modifier.weight(1f)) {
          Column(Modifier.width(left + dims.gutter).fillMaxHeight().padding(start = dims.gutter, top = if (short) 12.dp else 0.dp, bottom = dims.gap), verticalArrangement = if (short) Arrangement.Top else Arrangement.Center) {
            if (header) {
              DeckHeader(screen, wide = true)
              Spacer(Modifier.height(dims.gap))
            } else if (!short) Spacer(Modifier.height(corners.height))
            PlayerUnit(nav, actions, screenWidth = picture, tight = short)
          }
          Column(Modifier.weight(1f).fillMaxHeight()) {
            if (!short) FindSlot(actions, Modifier.padding(start = dims.gutter, end = dims.gutter, top = corners.height + dims.gap, bottom = dims.gap / 2))
            val start = if (short) dims.gap else dims.gutter
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(start = start, end = dims.gutter, top = if (short) 12.dp else dims.gap, bottom = bottom),
                verticalArrangement = Arrangement.spacedBy(if (short) dims.gap / 2 else dims.gap + 4.dp),
            ) {
              item(key = "keys") { SourceKeys(entries, selected, select, oneRow = short) { actions.dialog(AppDialog.AddSource) } }
              shelf(selected, videos, server, filter, { filter = it }, nav, actions, columns = ((room - left - dims.gutter * 2 - start) / 260.dp).toInt().coerceIn(1, 3))
            }
          }
        }
      }
    } else {
      val columns = if (room >= 600.dp) (room / 300.dp).toInt() else 1
      LazyColumn(
          Modifier.fillMaxSize(),
          contentPadding = PaddingValues(start = dims.gutter, end = dims.gutter, top = dims.gap / 2, bottom = bottom),
          verticalArrangement = Arrangement.spacedBy(dims.gap + 6.dp),
      ) {
        item(key = "header") {
          DeckHeader(screen)
          // Only while there is a copied link to take, or one just taken: an empty slot is just noise.
          if (!screen.isCar) PasteLinkBar(actions, Modifier.padding(top = dims.gap / 2), whenIdle = false)
        }
        item(key = "unit") { PlayerUnit(nav, actions, screenWidth = if (room >= 600.dp) minOf(room * 0.45f, 420.dp) else room - dims.gutter * 2 - 28.dp, beside = room >= 600.dp) }
        item(key = "keys") { SourceKeys(entries, selected, select) { actions.dialog(AppDialog.AddSource) } }
        shelf(selected, videos, server, filter, { filter = it }, nav, actions, columns)
      }
    }
  }
}

@Composable
private fun DeckHeader(screen: Screen, wide: Boolean = false) {
  val dims = LocalDims.current
  val type = LocalType.current
  val corners = LocalHostCorners.current
  val narrow = corners.height > 0.dp
  // On a compact Android Auto screen this sits in the band between Android Auto's corner buttons.
  Row(
      Modifier.fillMaxWidth().height(if (narrow) corners.height else dims.touch).padding(start = if (narrow) (corners.start - dims.gutter).coerceAtLeast(0.dp) else 0.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Wordmark()
    Spacer(Modifier.weight(1f))
    if (screen.isCar && (wide || !narrow)) {
      Icon(Icons.Parked, null, tint = Palette.Text2, modifier = Modifier.size(dims.icon))
      Spacer(Modifier.width(6.dp))
      Text("Parked", style = type.meta, maxLines = 1)
    }
  }
}

/**
 * The player unit: the screen, the groove with how far in you are, the title and the key. Swiping the
 * screen goes through what was being watched; what is playing now always comes first.
 */
@Composable
private fun PlayerUnit(nav: AppNav, actions: AppActions, screenWidth: Dp, beside: Boolean = false, tight: Boolean = false) {
  val hub = AppGraph.hub
  val library = AppGraph.library
  val dims = LocalDims.current
  val now by hub.now.collectAsState()
  val history by library.continueWatching.collectAsState()
  val shelves by library.shelves.collectAsState()
  val saved by library.saved.collectAsState()
  val phone by library.phone.collectAsState()
  val current = now?.video
  val reel =
      remember(current, history, shelves, saved, phone) {
        val watched = listOfNotNull(current) + history + shelves.values.flatMap { it.resume }
        watched.ifEmpty { saved + phone }.distinctBy { it.id }.take(8)
      }
  val pager = rememberPagerState { reel.size }
  // Something newly put on comes to the front.
  LaunchedEffect(current?.id) { if (reel.isNotEmpty()) pager.scrollToPage(0) }
  val shown = reel.getOrNull(pager.currentPage.coerceIn(0, (reel.size - 1).coerceAtLeast(0)))
  val corner = dims.sheetCorner

  val picture: @Composable () -> Unit = {
    Box(Modifier.width(screenWidth).aspectRatio(16f / 9f).screenWell(corner - 6.dp)) {
      Box(Modifier.fillMaxSize().clip(RoundedCornerShape(corner - 10.dp)).background(Color.Black)) {
        if (reel.isEmpty()) EmptyScreen()
        else
            HorizontalPager(pager, Modifier.fillMaxSize(), key = { reel.getOrNull(it)?.id ?: it }) { i ->
              val v = reel.getOrNull(i) ?: return@HorizontalPager
              Box(
                  Modifier.fillMaxSize()
                      .focusRing(RoundedCornerShape(corner - 10.dp))
                      .combinedClickable(
                          interactionSource = null,
                          indication = null,
                          role = Role.Button,
                          onClickLabel = if (v.id == current?.id) "Open the player" else "Play",
                          onLongClickLabel = "Remove, change artwork and more",
                          onLongClick = feltHold { actions.dialog(AppDialog.Manage(v)) },
                          hapticFeedbackEnabled = false,
                          onClick = felt { if (v.id == current?.id) nav.playerOpen = true else actions.open(v, reel) },
                      )
                      .semantics { contentDescription = v.title }
              ) {
                Artwork(v, Modifier.fillMaxSize())
              }
            }
        if (reel.size > 1) {
          // Which of them the screen is on.
          Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp).background(Color.Black.copy(alpha = 0.55f), CircleShape).padding(horizontal = 8.dp, vertical = 5.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            repeat(reel.size) { i ->
              Box(Modifier.width(if (i == pager.currentPage) 14.dp else 5.dp).height(5.dp).background(if (i == pager.currentPage) Palette.AccentInk else Color.White.copy(alpha = 0.55f), CircleShape))
            }
          }
        }
      }
    }
  }
  val slab = Modifier.raised(RoundedCornerShape(corner + 4.dp), depth = 8.dp).padding(14.dp)
  if (beside) {
    Row(Modifier.fillMaxWidth().then(slab), verticalAlignment = Alignment.CenterVertically) {
      picture()
      Spacer(Modifier.width(dims.gap))
      Column(Modifier.weight(1f)) { UnitFoot(shown, current?.id == shown?.id && shown != null, reel, nav, actions) }
    }
  } else {
    Column(Modifier.width(screenWidth + 28.dp).then(slab)) {
      picture()
      UnitFoot(shown, current?.id == shown?.id && shown != null, reel, nav, actions, tight)
    }
  }
}

@Composable
private fun UnitFoot(v: Video?, live: Boolean, reel: List<Video>, nav: AppNav, actions: AppActions, tight: Boolean = false) {
  val hub = AppGraph.hub
  val dims = LocalDims.current
  val type = LocalType.current
  val ui by hub.ui.collectAsState()
  val data by AppGraph.library.data.collectAsState()
  if (v == null) {
    Row(Modifier.padding(top = 14.dp), horizontalArrangement = Arrangement.spacedBy(dims.gap)) {
      ActionButton("Add something to watch", { actions.dialog(AppDialog.AddSource) }, icon = Icons.Add, primary = true, modifier = Modifier.weight(1f))
    }
    return
  }
  val progress = data.progress[v.id]
  val fraction = if (live && ui.durationMs > 0) (ui.positionMs.toFloat() / ui.durationMs).coerceIn(0f, 1f) else ResumeRules.fraction(progress) ?: 0f
  val playing = live && ui.playing
  Box(Modifier.padding(top = 14.dp).fillMaxWidth().height(9.dp).sunken(CircleShape, 2.dp).padding(2.dp)) {
    if (fraction > 0f) Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Palette.AccentInk, CircleShape))
  }
  Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
    Column(Modifier.weight(1f).padding(start = 2.dp)) {
      Text(v.title, style = type.title.copy(fontWeight = FontWeight.SemiBold), maxLines = 2, overflow = TextOverflow.Ellipsis)
      Text(
          when {
            playing -> "Playing · ${formatClock(ui.positionMs)}"
            live && ui.positionMs > 0 -> "Paused · ${formatClock(ui.positionMs)}"
            else -> progress?.takeIf { fraction > 0f }?.let { ResumeRules.remainingLabel(it) } ?: v.subtitle ?: v.type.label()
          },
          style = type.meta,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
    }
    // On a 7-inch screen the title needs this room; pausing does the job there.
    if (live && !tight) IconAction(Icons.Close, "Stop and close", onClick = { hub.close() }, tint = Palette.Text2)
    Spacer(Modifier.width(6.dp))
    IconAction(
        if (playing) Icons.Pause else Icons.Play,
        if (playing) "Pause" else if (fraction > 0f) "Carry on watching ${v.title}" else "Play ${v.title}",
        onClick = {
          when {
            !live -> actions.open(v, reel)
            // YouTube only plays in its own player, which has to be on the screen.
            v.type == SourceType.YOUTUBE -> nav.playerOpen = true
            else -> hub.togglePlay()
          }
        },
        size = dims.play,
        iconSize = dims.iconLarge,
        primary = true,
    )
  }
}

/** First run: the screen says what the unit is for. */
@Composable
private fun EmptyScreen() {
  val type = LocalType.current
  Column(Modifier.fillMaxSize().padding(18.dp), verticalArrangement = Arrangement.Center) {
    Text("Nothing on yet", style = type.heading)
    Spacer(Modifier.height(6.dp))
    Text(
        if (Device.isCar) "Your videos, YouTube and your own server, on this screen while you're parked." else "Your videos, YouTube and your own server, on the car's screen while you're parked.",
        style = type.meta,
    )
  }
}

/**
 * The source keys, one of them always in, and a last one that adds another source or a link.
 * [oneRow] keeps them to a single row that slides, with the next key always showing part of itself.
 */
@Composable
private fun SourceKeys(entries: List<SourceEntry>, selected: SourceEntry, onSelect: (String) -> Unit, oneRow: Boolean = false, onAdd: () -> Unit) {
  val key: @Composable (Int, Modifier) -> Unit = { i, m ->
    val e = entries.getOrNull(i)
    if (e == null) LatchKey(Icons.Add, "Add", on = false, onClick = onAdd, modifier = m, role = Role.Button, say = "Add a link, folder or server")
    else LatchKey(e.type.icon(), e.key, on = e.id == selected.id, onClick = { onSelect(e.id) }, modifier = m, role = Role.Tab)
  }
  if (!oneRow) {
    KeyBank(entries.size + 1, key = key)
    return
  }
  val gap = 12.dp
  val width = keyWidth()
  val slide = rememberScrollState()
  val step = with(LocalDensity.current) { (width + gap).roundToPx() }
  // The key that is in is never left out of sight.
  LaunchedEffect(selected.id) {
    val at = entries.indexOfFirst { it.id == selected.id }
    if (at >= 2) slide.animateScrollTo((at - 1) * step)
  }
  // Runs on past the list's own margins to the screen edge, so the next key is plainly there.
  val before = LocalDims.current.gap
  val after = LocalDims.current.gutter
  val relief = 16.dp // room for the keys' own light and shade inside the layer
  val bleed =
      Modifier.layout { measurable, space ->
        val row = measurable.measure(space.copy(minWidth = 0, maxWidth = space.maxWidth + (before + after).roundToPx()))
        layout(space.maxWidth, row.height - (relief * 2).roundToPx()) { row.place(-before.roundToPx(), -relief.roundToPx()) }
      }
          // Keys melt away at either end instead of being sliced off beside the player.
          .graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
          .drawWithContent {
            drawContent()
            val w = size.width
            if (slide.canScrollBackward) drawRect(Brush.horizontalGradient(listOf(Color.Transparent, Color.Black), 0f, before.toPx() * 1.6f), blendMode = BlendMode.DstIn)
            if (slide.canScrollForward) drawRect(Brush.horizontalGradient(listOf(Color.Black, Color.Transparent), w - after.toPx() * 1.6f, w), blendMode = BlendMode.DstIn)
          }
  Row(bleed.horizontalScroll(slide).padding(start = before, end = after, top = relief, bottom = relief).height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
    for (i in 0..entries.size) key(i, Modifier.width(width).fillMaxHeight())
  }
}

/** What a Jellyfin source is showing, and how loading it is going. */
@Stable
private class Listing(val target: BrowseTarget) {
  var items by mutableStateOf<List<Video>?>(null)
  var error by mutableStateOf<String?>(null)
  var signIn by mutableStateOf(false)
  var loading by mutableStateOf(false)
  var attempt by mutableIntStateOf(0)
}

@Composable
private fun rememberListing(entry: SourceEntry, nav: AppNav): Listing {
  val target = nav.browse.lastOrNull { it.sourceId == entry.id } ?: BrowseTarget(entry.id, null, entry.name)
  val listing = remember(target) { Listing(target) }
  // Again when asked to, and by itself after a fresh sign-in.
  LaunchedEffect(listing, listing.attempt, entry.source?.server) {
    listing.error = null
    listing.signIn = false
    listing.loading = true
    try {
      listing.items = AppGraph.library.browseServer(target.sourceId, target.parentId)
    } catch (e: JellyfinAuthException) {
      listing.signIn = true
      listing.error = "Sign in to ${entry.name} again."
    } catch (e: kotlinx.coroutines.CancellationException) {
      throw e
    } catch (e: Exception) {
      listing.error = "Can't reach ${entry.name}. Check the connection."
    } finally {
      listing.loading = false
    }
  }
  return listing
}

/** The chosen source's videos, with its own tools beside its name. */
private fun LazyListScope.shelf(
    entry: SourceEntry,
    videos: List<Video>,
    server: Listing?,
    filter: String?,
    onFilter: (String?) -> Unit,
    nav: AppNav,
    actions: AppActions,
    columns: Int,
) {
  val inside = server?.target?.parentId != null
  item(key = "title-${entry.id}") {
    ShelfTitle(entry, if (inside) server!!.target.title else entry.name, if (server == null) videos.size else null, inside, server, nav, actions)
    if (entry.type == SourceType.PHONE && videos.isNotEmpty()) PhoneAccessNote(actions)
  }

  // Folders inside DwellPlay's own folder, when there are any.
  val folderOf = { v: Video -> v.subtitle?.substringAfterLast(" · ") }
  val groups = if (entry.type == SourceType.PHONE) videos.mapNotNull(folderOf).distinct() else emptyList()
  if (groups.size > 1) item(key = "groups") { Groups(groups, filter, onFilter) }
  val list = if (filter == null || groups.size <= 1) videos else videos.filter { folderOf(it) == filter }

  when {
    server?.error != null ->
        item(key = "error") {
          Notice(server.error!!, if (server.signIn) "Sign in" else "Try again", announce = true) {
            if (server.signIn) actions.dialog(AppDialog.Jellyfin(entry.source?.server?.baseUrl)) else server.attempt++
          }
        }
    server != null && server.items == null -> item(key = "loading") { Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) { Spinner() } }
    list.isEmpty() -> item(key = "empty") { EmptyShelf(entry, actions) }
    else -> {
      val open = { v: Video ->
        if (v.isFolder) nav.browse.add(BrowseTarget(entry.id, (v.ref as MediaRef.Jellyfin).itemId, v.title)) else actions.open(v, list.filter { !it.isFolder })
      }
      val manage: ((Video) -> Unit)? = if (entry.type == SourceType.JELLYFIN) null else ({ v -> actions.dialog(AppDialog.Manage(v)) })
      if (columns == 1) items(list, key = { "v-${it.id}" }) { v -> Tape(v, { open(v) }, manage?.let { { it(v) } }) }
      else
          items(list.chunked(columns), key = { "r-${it.first().id}" }) { row ->
            val dims = LocalDims.current
            val data by AppGraph.library.data.collectAsState()
            Row(horizontalArrangement = Arrangement.spacedBy(dims.gap + 4.dp)) {
              for (v in row) MediaCard(v, ResumeRules.fraction(data.progress[v.id]), onClick = { open(v) }, width = null, onLongClick = manage?.let { { it(v) } }, modifier = Modifier.weight(1f))
              repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
          }
    }
  }
}

@Composable
private fun ShelfTitle(entry: SourceEntry, title: String, count: Int?, inside: Boolean, server: Listing?, nav: AppNav, actions: AppActions) {
  val library = AppGraph.library
  val type = LocalType.current
  Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    if (inside) IconAction(Icons.Back, "Back", onClick = { nav.browse.removeAt(nav.browse.lastIndex) })
    Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
      Text(title, style = type.heading, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f, fill = false).semantics { heading() })
      if (count != null && count > 0) Text("$count", style = type.meta, modifier = Modifier.padding(start = 8.dp))
    }
    when (entry.type) {
      SourceType.YOUTUBE -> IconAction(Icons.Add, "Add a YouTube link", onClick = { actions.dialog(AppDialog.AddYouTube) }, raised = true)
      SourceType.STREAM -> IconAction(Icons.Add, "Add a stream or file link", onClick = { actions.dialog(AppDialog.AddStream) }, raised = true)
      SourceType.PHONE -> IconAction(Icons.Refresh, "Look for new videos", onClick = { library.refreshPhone() }, raised = true)
      SourceType.FOLDER, SourceType.JELLYFIN -> {
        val s = entry.source ?: return@Row
        IconAction(Icons.Delete, "Remove ${s.name}", onClick = { actions.dialog(removal(s)) }, tint = Palette.Text2)
        if (server?.loading == true) Box(Modifier.size(LocalDims.current.touch), contentAlignment = Alignment.Center) { Spinner() }
        else
            IconAction(
                Icons.Refresh,
                "Refresh ${s.name}",
                onClick = {
                  library.refresh(s)
                  if (server != null) server.attempt++
                },
                raised = true,
            )
      }
    }
  }
}

private fun removal(s: Source) =
    AppDialog.Confirm(
        "Remove ${s.name}?",
        if (s.type == SourceType.JELLYFIN) "You'll need to sign in again to use this server. Nothing on the server is deleted." else "DwellPlay stops showing this folder. The files stay where they are.",
        "Remove",
    ) {
      AppGraph.library.removeSource(s.id)
      AppMessages.say("Removed ${s.name}")
    }

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Groups(groups: List<String>, filter: String?, onFilter: (String?) -> Unit) {
  FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Chip("All", filter == null) { onFilter(null) }
    for (g in groups) Chip(g, filter == g) { onFilter(g) }
  }
}

@Composable
private fun PhoneAccessNote(actions: AppActions) {
  val access by AppGraph.library.phoneAccess.collectAsState()
  if (access == PhoneVideos.Access.SOME) Notice("Showing only the videos you picked.", "Allow all", Modifier.padding(top = 10.dp), onAction = actions.askPhoneAccess)
}

@Composable
private fun EmptyShelf(entry: SourceEntry, actions: AppActions) {
  val access by AppGraph.library.phoneAccess.collectAsState()
  when (entry.type) {
    SourceType.YOUTUBE -> Notice("Copy a link and it shows up here to add. Or in the YouTube app, tap Share, then DwellPlay.", "Add a link") { actions.dialog(AppDialog.AddYouTube) }
    SourceType.STREAM -> Notice("HLS, DASH or video file links you own or have rights to.", "Add a link") { actions.dialog(AppDialog.AddStream) }
    SourceType.PHONE ->
        if (access == PhoneVideos.Access.NONE) Notice("DwellPlay lists only the videos in ${PhoneVideos.FOLDER_LABEL}. Nothing leaves ${Device.here}.", "Allow", onAction = actions.askPhoneAccess)
        else Notice("Put videos in ${PhoneVideos.FOLDER_LABEL} with any file manager. Add other folders with the Add key.", null) {}
    SourceType.FOLDER -> Notice("Nothing playable in ${entry.name} yet. If it's a USB drive, check it's plugged in.", "Look again") { entry.source?.let(AppGraph.library::refresh) }
    SourceType.JELLYFIN -> Notice("Nothing in here.", null) {}
  }
}

/** One video as a tape on the shelf: picture, title and how much is left, sinking as one piece when pressed. */
@Composable
fun Tape(v: Video, onClick: () -> Unit, onLongClick: (() -> Unit)? = null) {
  val dims = LocalDims.current
  val type = LocalType.current
  val data by AppGraph.library.data.collectAsState()
  val progress = data.progress[v.id]
  val fraction = ResumeRules.fraction(progress)
  val interaction = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(dims.corner + 4.dp)
  Row(
      Modifier.fillMaxWidth()
          .focusRing(shape)
          .key(shape, interaction, depth = 5.dp)
          .combinedClickable(interactionSource = interaction, indication = null, role = Role.Button, onLongClickLabel = "Remove, change artwork and more", onLongClick = onLongClick?.let { feltHold(it) }, hapticFeedbackEnabled = false, onClick = felt(onClick))
          .padding(8.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Artwork(v, Modifier.width(if (LocalScreen.current.isCar) 168.dp else 128.dp).aspectRatio(16f / 9f))
    Spacer(Modifier.width(14.dp))
    Column(Modifier.weight(1f).padding(end = 6.dp)) {
      Text(v.title, style = type.title, maxLines = 2, overflow = TextOverflow.Ellipsis)
      Text(
          progress?.takeIf { fraction != null }?.let { ResumeRules.remainingLabel(it) } ?: listOfNotNull(v.durationMs?.let { formatClock(it) }, v.subtitle).joinToString(" · ").ifEmpty { v.type.label() },
          style = type.meta,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
      )
      if (fraction != null) {
        Box(Modifier.padding(top = 7.dp).fillMaxWidth().height(6.dp).sunken(CircleShape, 1.dp).padding(1.dp)) {
          Box(Modifier.fillMaxWidth(fraction).fillMaxHeight().background(Palette.AccentInk, CircleShape))
        }
      }
    }
    if (v.isFolder) Icon(Icons.Folder, null, tint = Palette.Text2, modifier = Modifier.padding(end = 8.dp).size(dims.icon))
  }
}

@Composable
fun Chip(label: String, selected: Boolean, onClick: () -> Unit) {
  val dims = LocalDims.current
  val type = LocalType.current
  val interaction = remember { MutableInteractionSource() }
  Row(
      Modifier.focusRing(CircleShape)
          .key(CircleShape, interaction, rest = if (selected) -1f else 1f, depth = 4.dp)
          .clickable(interactionSource = interaction, indication = null, role = Role.Tab, onClick = felt(onClick))
          .semantics { this[androidx.compose.ui.semantics.SemanticsProperties.Selected] = selected }
          .height(dims.touch)
          .padding(horizontal = 18.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    Text(label, style = type.button.copy(color = if (selected) Palette.AccentInk else Palette.Text), maxLines = 1)
  }
}

/** A line of help or trouble, with the one thing to do about it. */
@Composable
fun Notice(text: String, action: String?, modifier: Modifier = Modifier, announce: Boolean = false, onAction: () -> Unit) {
  val dims = LocalDims.current
  val type = LocalType.current
  Column(modifier.fillMaxWidth().sunken(RoundedCornerShape(dims.corner + 4.dp)).padding(dims.gap + 6.dp)) {
    // Trouble is read out as soon as it shows; plain help waits to be reached.
    Text(text, style = type.body.copy(color = Palette.Text2), modifier = if (announce) Modifier.semantics { liveRegion = LiveRegionMode.Polite } else Modifier)
    if (action != null) ActionButton(action, onAction, modifier = Modifier.padding(top = dims.gap + 2.dp))
  }
}
