package com.thealgothrim.dwellplay.ui

import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.animation.togetherWith
import androidx.compose.animation.AnimatedContent
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.ui.graphics.Brush
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.car.app.connection.CarConnection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.car.CarScreens
import com.thealgothrim.dwellplay.core.model.SourceType
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.core.policy.Screen
import com.thealgothrim.dwellplay.core.policy.formatClock
import com.thealgothrim.dwellplay.sources.PhoneVideos
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalHostCorners
import com.thealgothrim.dwellplay.ui.theme.LocalScreen
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import com.thealgothrim.dwellplay.ui.theme.isCar
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow

/** The deck is the app; the other two open over it and close with Back. */
enum class Tab {
  HOME,
  FIND,
  SETTINGS,
}

/** A Jellyfin folder being browsed on the deck. */
data class BrowseTarget(val sourceId: String, val parentId: String?, val title: String)

sealed interface AppDialog {
  data object AddYouTube : AppDialog
  data object AddStream : AppDialog

  /** Everything that can be added, from the last source key. */
  data object AddSource : AppDialog
  data class Jellyfin(val address: String? = null) : AppDialog
  data class Manage(val video: Video) : AppDialog

  /** Asks before something that can't be undone. */
  data class Confirm(val title: String, val body: String, val action: String, val onConfirm: () -> Unit) : AppDialog
}

/** Where the user is: the deck, find or settings, with the player over them and a drill-down on the deck. */
class AppNav {
  var tab by mutableStateOf(Tab.HOME)
  var playerOpen by mutableStateOf(false)
  var librarySource by mutableStateOf<String?>(null)
  val browse = mutableStateListOf<BrowseTarget>()
  var dialog by mutableStateOf<AppDialog?>(null)
  /** Kept here so opening a result and coming back finds the search as it was. */
  val search = SearchState()
}

/** One-line messages shown at the bottom ("Added to DwellPlay"). */
object AppMessages {
  val flow = MutableSharedFlow<String>(extraBufferCapacity = 8)

  fun say(message: String) {
    flow.tryEmit(message)
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DwellApp(screen: Screen, restricted: Boolean, nav: AppNav) {
  val hub = AppGraph.hub
  val library = AppGraph.library
  val now by hub.now.collectAsState()
  val connection by CarScreens.connection.collectAsState()
  // While Android Auto is connected the phone is the remote and the picture belongs to the car.
  val pictureOnCar = screen == Screen.PHONE && (connection == CarConnection.CONNECTION_TYPE_PROJECTION || CarScreens.pretendProjecting)

  val phonePermission =
      rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { library.refreshPhone() }
  val folderPicker =
      rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        if (uri != null) {
          val s = library.addFolder(uri)
          AppMessages.say("Added ${s.name}")
        }
      }
  val actions =
      remember(nav, screen) {
        AppActions(
            open = { video, queue ->
              if (video.isFolder && video.type == SourceType.JELLYFIN) {
                nav.tab = Tab.HOME
                nav.librarySource = video.sourceId
                val id = (video.ref as? com.thealgothrim.dwellplay.core.model.MediaRef.Jellyfin)?.itemId
                nav.browse.add(BrowseTarget(video.sourceId, id, video.title))
                nav.playerOpen = false
              } else {
                hub.play(video, queue)
                nav.playerOpen = true
                if (screen == Screen.PHONE && CarScreens.projecting) hub.sendPictureToCar()
              }
            },
            askPhoneAccess = { phonePermission.launch(PhoneVideos.permissions()) },
            pickFolder = { folderPicker.launch(null) },
            dialog = { nav.dialog = it },
            goTo = { nav.tab = it; nav.playerOpen = false },
        )
      }

  // The car window opens its player for a title picked on the phone.
  if (screen.isCar) {
    val wanted by hub.carPlayerWanted.collectAsState()
    LaunchedEffect(wanted, now) {
      if (wanted && now != null) {
        nav.playerOpen = true
        nav.dialog = null
        hub.carPlayerOpened()
      }
    }
  }
  // Leaving the phone's remote never stops what the car is showing.
  val leavePlayer = {
    if (!pictureOnCar) hub.leftPlayerScreen()
    nav.playerOpen = false
  }

  BackHandler(enabled = nav.playerOpen || nav.browse.isNotEmpty() || nav.tab != Tab.HOME) {
    when {
      nav.playerOpen -> {
        leavePlayer()
        nav.playerOpen = false
      }
      nav.tab == Tab.HOME && nav.browse.isNotEmpty() -> nav.browse.removeAt(nav.browse.lastIndex)
      else -> nav.tab = Tab.HOME
    }
  }

  // Browsing content runs under the gesture bar; the floating chrome keeps clear of it. The keyboard
  // still pushes everything up. The player handles the system bars itself: full screen hides them.
  val playerShown = nav.playerOpen && now != null
  BoxWithConstraints(
      Modifier.fillMaxSize().background(Palette.Canvas)
          .then(
              if (playerShown) Modifier
              else Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)).windowInsetsPadding(WindowInsets.ime)
          )
  ) {
    // Landscape windows with room for it get the unit on the left and its sources on the right.
    val tall = maxHeight >= if (screen.isCar) 360.dp else 240.dp
    val wide = tall && if (screen.isCar) maxWidth >= 700.dp && maxWidth > maxHeight
        else maxWidth >= 840.dp || (maxWidth > maxHeight && maxWidth >= 600.dp)
    val current = now
    val density = LocalDensity.current
    val corners = LocalHostCorners.current
    // Height of whatever floats at the bottom (the slot, the mini player), so lists can scroll clear of it.
    var chromeHeight by remember { mutableStateOf(0.dp) }
    if (nav.playerOpen && current != null) {
      PlayerScreen(screen = screen, wide = wide, onClose = leavePlayer, actions = actions, pictureOnCar = pictureOnCar)
    } else {
      // The deck is the player already, so the slab shows only on the other pages.
      val slab = current != null && nav.tab != Tab.HOME
      val slot = !wide && nav.tab == Tab.HOME
      CompositionLocalProvider(LocalChromeInsets provides ChromeInsets(bottom = chromeHeight)) {
        Column(Modifier.fillMaxSize()) {
          // On compact projected windows, reserve both host corners for every browsing screen.
          // The deck puts its header in that band itself.
          if (nav.tab != Tab.HOME) Spacer(Modifier.height(corners.height))
          Box(Modifier.weight(1f)) { Pages(nav, screen, actions, wide) }
        }
      }
      if (slab || slot) ChromeFade(chromeHeight)
      Column(
          Modifier.align(Alignment.BottomCenter).fillMaxWidth()
              .onSizeChanged { chromeHeight = with(density) { it.height.toDp() } }
              .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom)),
          horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        if (slab) MiniPlayer(onOpen = { nav.playerOpen = true })
        if (slot) FindSlot(actions, Modifier.padding(top = 14.dp).padding(horizontal = LocalDims.current.gutter).widthIn(max = 640.dp))
        if (slab || slot) Spacer(Modifier.height(14.dp))
      }
    }

    // Dialog has its own Android window, so a Compose driving cover cannot hide it.
    // Keep the pending dialog in navigation state and restore it only once restrictions clear.
    if (!restricted) nav.dialog?.let { d -> DialogHost(d, onDismiss = { nav.dialog = null }, actions = actions) }

    MessageBar(
        Modifier.align(Alignment.BottomCenter).padding(bottom = if (nav.playerOpen) 24.dp else chromeHeight + 8.dp),
        visible = !nav.playerOpen || current?.isYouTube != true,
    )

    // Android Automotive OS driving restrictions: nothing to browse or watch until the car stops.
    if (restricted) DrivingCover()
  }
}

/** What screens can ask the app to do. */
class AppActions(
    val open: (Video, List<Video>) -> Unit,
    val askPhoneAccess: () -> Unit,
    val pickFolder: () -> Unit,
    val dialog: (AppDialog) -> Unit,
    val goTo: (Tab) -> Unit,
)

/** The deck, and the two pages that open over it. Each keeps its place while another is up. */
@Composable
private fun Pages(nav: AppNav, screen: Screen, actions: AppActions, wide: Boolean) {
  val kept = rememberSaveableStateHolder()
  AnimatedContent(nav.tab, transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(110)) }, label = "page") { page ->
    kept.SaveableStateProvider(page.name) {
      val back = { nav.tab = Tab.HOME }
      when (page) {
        Tab.HOME -> DeckScreen(screen, nav, actions, wide)
        Tab.FIND -> FindScreen(nav.search, actions, back)
        Tab.SETTINGS -> SettingsScreen(screen, actions, back)
      }
    }
  }
}

/**
 * Content sinks into the canvas before it reaches the slot, so it always lies on plain material:
 * raised shapes over a moving picture lose their shade, and text on them its contrast.
 */
@Composable
private fun BoxScope.ChromeFade(bottom: Dp) {
  val canvas = Palette.Canvas
  Box(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(bottom + 28.dp).background(Brush.verticalGradient(0f to canvas.copy(alpha = 0f), 0.34f to canvas.copy(alpha = 0.94f), 0.5f to canvas)))
}

/**
 * The unit's one slot: words to look for or a link to play go in here. With the Settings key beside
 * it, this is all the navigation there is. On a phone it lies where the thumb is.
 */
@Composable
fun FindSlot(actions: AppActions, modifier: Modifier = Modifier, height: Dp = LocalDims.current.touch + 6.dp) {
  val dims = LocalDims.current
  val type = LocalType.current
  Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
    Row(
        Modifier.weight(1f).heightIn(min = height).focusRing(CircleShape).sunken(CircleShape, 5.dp).clip(CircleShape)
            .clickable(role = Role.Button, onClick = felt { actions.goTo(Tab.FIND) })
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Search, null, tint = Palette.AccentInk, modifier = Modifier.size(dims.icon))
      Text("Search or paste a link", style = type.body.copy(color = Palette.Text2), maxLines = 3, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(start = 12.dp))
    }
    IconAction(Icons.Settings, "Settings", onClick = { actions.goTo(Tab.SETTINGS) }, modifier = Modifier.padding(start = 14.dp), size = height, raised = true)
  }
}

/** What's playing, a raised slab at the foot of the page, when the player screen is closed. */
@Composable
private fun MiniPlayer(onOpen: () -> Unit, modifier: Modifier = Modifier) {
  val hub = AppGraph.hub
  val dims = LocalDims.current
  val type = LocalType.current
  val now by hub.now.collectAsState()
  val ui by hub.ui.collectAsState()
  val np = now ?: return
  val car = LocalScreen.current.isCar
  val slab = RoundedCornerShape(dims.sheetCorner)
  val interaction = remember { MutableInteractionSource() }
  Box(modifier.padding(horizontal = dims.gutter).widthIn(max = if (car) 760.dp else 560.dp).fillMaxWidth().raised(slab, depth = 7.dp)) {
    Row(
        Modifier.fillMaxWidth().focusRing(slab).clickable(interactionSource = interaction, indication = null, onClickLabel = "Open the player", role = Role.Button, onClick = felt(onOpen)).padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
      Artwork(np.video, Modifier.height(dims.touch - 4.dp).aspectRatio(16f / 9f))
      Spacer(Modifier.width(dims.gap))
      Column(Modifier.weight(1f)) {
        Text(np.video.title, style = type.title, maxLines = 1, overflow = TextOverflow.Ellipsis)
        val status =
            when {
              np.isYouTube && !ui.playing -> "YouTube · open to play"
              ui.playing -> "Playing · ${formatClock(ui.positionMs)}"
              else -> "Paused · ${formatClock(ui.positionMs)}"
            }
        Text(status, style = type.meta, maxLines = 1, overflow = TextOverflow.Ellipsis)
      }
      if (!np.isYouTube) IconAction(if (ui.playing) Icons.Pause else Icons.Play, if (ui.playing) "Pause" else "Play", onClick = { hub.togglePlay() }, raised = true)
      IconAction(Icons.Close, "Stop and close", onClick = { hub.close() }, tint = Palette.Text2)
    }
  }
}

@Composable
private fun MessageBar(modifier: Modifier, visible: Boolean) {
  val type = LocalType.current
  val dims = LocalDims.current
  var message by remember { mutableStateOf<String?>(null) }
  // What the bar says while it fades out: the message itself is gone by then.
  var words by remember { mutableStateOf("") }
  val showMessages by rememberUpdatedState(visible)
  // Keep collecting while a YouTube player is shown, but discard rather than defer those toasts.
  LaunchedEffect(Unit) { AppMessages.flow.collect { said -> message = said.takeIf { showMessages }?.also { words = it } } }
  LaunchedEffect(visible) { if (!visible) message = null }
  // Longer when the phone's accessibility settings ask for more time to read.
  val readingTime = LocalAccessibilityManager.current?.calculateRecommendedTimeoutMillis(3_500, containsText = true) ?: 3_500
  LaunchedEffect(message) {
    if (message != null) {
      delay(readingTime)
      message = null
    }
  }
  // Remove an existing toast immediately; even its exit fade must not overlay a live embed.
  if (!visible) return
  AnimatedVisibility(message != null, modifier, enter = fadeIn(), exit = fadeOut()) {
    Text(
        words,
        style = type.body,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }.padding(horizontal = dims.gutter).panel(dims.sheetCorner).padding(horizontal = dims.gap + 4.dp, vertical = 14.dp),
    )
  }
}

/** Covers everything while Android Automotive OS says the car is moving. No buttons on purpose. */
@Composable
private fun DrivingCover() {
  val hub = AppGraph.hub
  val type = LocalType.current
  val dims = LocalDims.current
  val now by hub.now.collectAsState()
  val ui by hub.ui.collectAsState()
  Box(Modifier.fillMaxSize().background(Palette.Canvas).clickable(enabled = true, onClick = {}), contentAlignment = Alignment.Center) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      IconSeat(Icons.Car, size = dims.iconLarge * 2.4f, tint = Palette.Text2, up = true)
      Spacer(Modifier.height(dims.gap))
      Text("Video is paused while driving", style = type.hero)
      Spacer(Modifier.height(8.dp))
      Text("DwellPlay is available when the car is parked.", style = type.body.copy(color = Palette.Text2))
      if (now != null && ui.positionMs > 0) {
        Spacer(Modifier.height(8.dp))
        Text("Your place is saved at ${formatClock(ui.positionMs)}.", style = type.body.copy(color = Palette.Text2))
      }
      Spacer(Modifier.height(8.dp))
      Text("No action is needed.", style = type.meta)
    }
  }
}
