package com.thealgothrim.dwellplay.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.view.textclassifier.TextClassifier
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.thealgothrim.dwellplay.AppGraph
import com.thealgothrim.dwellplay.core.links.Links
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.sources.AddResult
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette
import kotlinx.coroutines.launch

/** The whole text on the clipboard. Reading it shows Android's "pasted from your clipboard" notice. */
fun clipboardText(context: Context): String? =
    runCatching { context.getSystemService(ClipboardManager::class.java).primaryClip?.getItemAt(0)?.coerceToText(context)?.toString() }.getOrNull()?.trim()

/** The first link in the clipboard's text, if there is one. Reads the clipboard, so call it on a tap. */
fun clipboardLink(context: Context): String? = clipboardText(context)?.let { Links.firstUrl(it) }

/**
 * What the clipboard holds, judged from its description alone. That never shows the "pasted" notice,
 * so it is safe to check every time Home shows. [likelyLink] uses Android's own text classification
 * (Android 12 and newer); before that, or before it finishes, any text might be a link.
 */
private data class ClipHint(val hasText: Boolean, val likelyLink: Boolean, val stamp: Long)

private fun clipHint(context: Context): ClipHint {
  val d = runCatching { context.getSystemService(ClipboardManager::class.java).primaryClipDescription }.getOrNull()
  if (d == null || !(d.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) || d.hasMimeType("text/*"))) return ClipHint(false, false, 0)
  val link =
      if (Build.VERSION.SDK_INT >= 31 && d.classificationStatus == ClipDescription.CLASSIFICATION_COMPLETE) {
        runCatching { d.getConfidenceScore(TextClassifier.TYPE_URL) >= 0.5f }.getOrDefault(true)
      } else {
        true
      }
  return ClipHint(hasText = true, likelyLink = link, stamp = d.timestamp)
}

/**
 * What the bar last added from the clipboard: the copy (by its timestamp, kept across restarts so the
 * same copy is never offered twice) and the video it became, until that is opened.
 */
private object PastedClip {
  private var known by mutableLongStateOf(-1L)
  var video by mutableStateOf<Video?>(null)

  private fun prefs(context: Context) = context.getSharedPreferences("paste_bar", Context.MODE_PRIVATE)

  fun used(context: Context, stamp: Long): Boolean {
    if (known < 0) known = prefs(context).getLong("stamp", 0L)
    return stamp == known
  }

  fun added(context: Context, stamp: Long, v: Video) {
    known = stamp
    video = v
    prefs(context).edit().putLong("stamp", stamp).apply()
  }
}

private enum class BarState { IDLE, COPIED, ADDING, ADDED }

/**
 * The one-tap add, like a magnet link in a torrent app: copy a YouTube (or stream) link anywhere,
 * open DwellPlay, tap once and it is in the library, with no pasting. The bar then offers to play it.
 * With nothing usable on the clipboard, the same tap opens the box to paste or type a link; without
 * [whenIdle] the bar isn't there at all then.
 */
@Composable
fun PasteLinkBar(actions: AppActions, modifier: Modifier = Modifier, whenIdle: Boolean = true) {
  val dims = LocalDims.current
  val type = LocalType.current
  val context = LocalContext.current
  var busy by remember { mutableStateOf(false) }

  // Android only lets the focused window look at the clipboard, so look again when focus returns
  // (back from the YouTube app with a fresh copy) and whenever the clipboard changes while here.
  val focused = LocalWindowInfo.current.isWindowFocused
  var hint by remember { mutableStateOf(ClipHint(false, false, 0)) }
  DisposableEffect(focused) {
    val cm = context.getSystemService(ClipboardManager::class.java)
    hint = clipHint(context)
    val listener = ClipboardManager.OnPrimaryClipChangedListener { hint = clipHint(context) }
    cm.addPrimaryClipChangedListener(listener)
    onDispose { cm.removePrimaryClipChangedListener(listener) }
  }
  // Read from the library, so a title that arrives late shows here too.
  val saved by AppGraph.library.saved.collectAsState()
  val added = PastedClip.video?.let { v -> saved.firstOrNull { it.id == v.id } }
  val used = PastedClip.used(context, hint.stamp)
  val state =
      when {
        busy -> BarState.ADDING
        hint.hasText && hint.likelyLink && !used -> BarState.COPIED
        added != null -> BarState.ADDED
        else -> BarState.IDLE
      }

  if (state == BarState.IDLE && !whenIdle) return

  val addFromClipboard: () -> Unit = {
    // A copy that is already in the library is not what this tap is for: ask for another link.
    val link = if (used) null else clipboardLink(context)
    if (link == null) {
      actions.dialog(AppDialog.AddYouTube)
    } else {
      busy = true
      val stamp = hint.stamp
      // The app's own scope: switching tabs mid-add must not cancel it.
      AppGraph.scope.launch {
        try {
          when (val r = AppGraph.library.addLink(link)) {
            is AddResult.Added -> PastedClip.added(context.applicationContext, stamp, r.video)
            is AddResult.Rejected -> AppMessages.say(r.reason)
          }
        } finally {
          busy = false
        }
      }
    }
  }
  val onTap: () -> Unit = {
    if (state == BarState.ADDED && added != null) {
      // Opened: the bar goes back to taking the next link.
      PastedClip.video = null
      actions.open(added, listOf(added))
    } else {
      addFromClipboard()
    }
  }

  val lit = state == BarState.COPIED || state == BarState.ADDED
  val chipInk by animateColorAsState(if (lit) Palette.OnAccent else Palette.Text, tween(200), label = "paste ink")
  val interaction = remember { MutableInteractionSource() }
  val well = RoundedCornerShape(dims.touch / 2 + 4.dp)
  Row(
      modifier
          .fillMaxWidth()
          .heightIn(min = dims.touch + 8.dp)
          .focusRing(well)
          // A slot pressed into the page, with the key that fills it at the end.
          .sunken(well)
          .clickable(
              interactionSource = interaction,
              indication = null,
              enabled = !busy,
              role = Role.Button,
              onClickLabel =
                  when (state) {
                    BarState.COPIED -> "Add the copied link"
                    BarState.ADDED -> "Play ${added?.title.orEmpty()}"
                    else -> "Paste a link"
                  },
              onClick = felt(onTap),
          )
          .padding(start = if (state == BarState.ADDED) 8.dp else dims.gap + 4.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
  ) {
    if (state == BarState.ADDED && added != null) {
      // The video's own picture confirms which one went in.
      Artwork(added, Modifier.height(dims.touch - 8.dp).aspectRatio(16f / 9f).clip(CircleShape))
    } else {
      Icon(Icons.Embed, null, tint = if (lit) Palette.AccentInk else Palette.Text2, modifier = Modifier.size(dims.icon))
    }
    Spacer(Modifier.width(12.dp))
    Text(
        when (state) {
          BarState.ADDING -> "Adding the link"
          BarState.COPIED -> "Add the link you copied"
          BarState.ADDED -> "Added · ${added?.title.orEmpty()}"
          BarState.IDLE -> "Paste a YouTube link"
        },
        style = type.body.copy(color = if (state == BarState.IDLE) Palette.Text2 else Palette.Text),
        // Two lines, so large text settings don't cut the instruction short.
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.weight(1f),
    )
    Spacer(Modifier.width(8.dp))
    Box(
        Modifier.clearAndSetSemantics {}.defaultMinSize(minWidth = dims.touch * 1.4f, minHeight = dims.touch - 8.dp).key(CircleShape, interaction, depth = 3.dp, accent = lit),
        contentAlignment = Alignment.Center,
    ) {
      if (busy) {
        CircularProgressIndicator(Modifier.size(dims.iconSmall), color = chipInk, strokeWidth = 2.dp)
      } else {
        Text(
            when (state) {
              BarState.COPIED -> "Add"
              BarState.ADDED -> "Play"
              else -> "Paste"
            },
            style = type.button.copy(color = chipInk, fontWeight = FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 16.dp),
        )
      }
    }
  }
}
