package com.thealgothrim.dwellplay.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.inset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import coil3.compose.AsyncImage
import com.thealgothrim.dwellplay.core.model.MediaRef
import com.thealgothrim.dwellplay.core.model.SourceType
import com.thealgothrim.dwellplay.core.model.Video
import com.thealgothrim.dwellplay.core.policy.formatClock
import com.thealgothrim.dwellplay.sources.VideoFrame
import com.thealgothrim.dwellplay.ui.theme.LocalDims
import com.thealgothrim.dwellplay.ui.theme.LocalType
import com.thealgothrim.dwellplay.ui.theme.Palette

/** The mark in the theme's accent and the name, as on the brand board. The mark follows the text's font scale. */
@Composable
fun Wordmark(modifier: Modifier = Modifier) {
  val style = LocalType.current.heading.copy(fontWeight = FontWeight.Bold, letterSpacing = (-0.01).em)
  val markHeight = with(LocalDensity.current) { style.fontSize.toDp() } * 0.86f
  Row(modifier, verticalAlignment = Alignment.CenterVertically) {
    Image(
        rememberVectorPainter(Icons.Monogram),
        contentDescription = null,
        colorFilter = ColorFilter.tint(Palette.AccentInk),
        modifier = Modifier.height(markHeight).aspectRatio(Icons.MARK_ASPECT),
    )
    Spacer(Modifier.width(markHeight * 0.42f))
    Text("DwellPlay", style = style, maxLines = 1)
  }
}

fun SourceType.icon(): ImageVector =
    when (this) {
      SourceType.PHONE -> Icons.Phone
      SourceType.FOLDER -> Icons.Folder
      SourceType.YOUTUBE -> Icons.Embed
      SourceType.JELLYFIN -> Icons.Server
      SourceType.STREAM -> Icons.Link
    }

fun SourceType.label(): String =
    when (this) {
      SourceType.PHONE -> com.thealgothrim.dwellplay.car.Device.label
      SourceType.FOLDER -> "Folder"
      SourceType.YOUTUBE -> "YouTube"
      SourceType.JELLYFIN -> "Jellyfin"
      SourceType.STREAM -> "Link"
    }

/** What Coil should draw for a video: its artwork URL, or a still from the file itself. */
fun artworkModel(v: Video): Any? = v.artworkUrl ?: (v.ref as? MediaRef.Content)?.let { VideoFrame(it.uri) }

/** 16:9 art with the source icon underneath while it loads (or if there's none). */
@Composable
fun Artwork(video: Video, modifier: Modifier = Modifier, crop: Boolean = true) {
  val dims = LocalDims.current
  Box(modifier.clip(RoundedCornerShape(dims.corner)).background(Palette.Well), contentAlignment = Alignment.Center) {
    Icon(video.type.icon(), contentDescription = null, tint = Palette.Text3, modifier = Modifier.size(dims.iconLarge))
    AsyncImage(
        model = artworkModel(video),
        contentDescription = null,
        contentScale = if (crop) ContentScale.Crop else ContentScale.Fit,
        modifier = Modifier.fillMaxSize(),
    )
  }
}

/** A video card: the picture set into a raised frame that sinks under a press, then its title and where it's from. */
@Composable
fun MediaCard(
    video: Video,
    progress: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp? = LocalDims.current.cardWidth,
    onLongClick: (() -> Unit)? = null,
) {
  val dims = LocalDims.current
  val type = LocalType.current
  val interaction = remember { MutableInteractionSource() }
  val frame = RoundedCornerShape(dims.corner + FrameEdge)
  Column(
      modifier
          .then(if (width != null) Modifier.width(width) else Modifier)
          .focusRing(frame)
          .combinedClickable(interactionSource = interaction, indication = null, onClick = felt(onClick), onLongClick = onLongClick?.let { feltHold(it) }, hapticFeedbackEnabled = false, onLongClickLabel = "Remove, change artwork and more", role = Role.Button)
          .semantics { contentDescription = "${video.title}, ${video.type.label()}" }
  ) {
    Box(Modifier.fillMaxWidth().key(frame, interaction).padding(FrameEdge).aspectRatio(16f / 9f)) {
      Artwork(video, Modifier.fillMaxSize())
      if (video.isFolder) {
        Icon(Icons.Folder, null, tint = Palette.Text, modifier = Modifier.align(Alignment.TopStart).padding(8.dp).size(dims.icon))
      }
      video.durationMs?.let {
        Text(
            formatClock(it),
            style = type.small.copy(color = Palette.Text),
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 8.dp, bottom = if (progress != null) 18.dp else 8.dp).background(Palette.Scrim, CircleShape).padding(horizontal = 8.dp, vertical = 2.dp),
        )
      }
      if (progress != null) {
        // A groove with the watched part filled, clear of the picture's rounded corners.
        Box(Modifier.align(Alignment.BottomStart).padding(horizontal = 10.dp, vertical = 8.dp).fillMaxWidth().height(5.dp).clip(CircleShape).background(Palette.Scrim)) {
          Box(Modifier.fillMaxWidth(progress.coerceIn(0f, 1f)).height(5.dp).background(Palette.AccentInk, CircleShape))
        }
      }
    }
    Spacer(Modifier.height(12.dp))
    Text(video.title, style = type.title, maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 4.dp))
    Row(Modifier.padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
      Icon(video.type.icon(), null, tint = Palette.Text3, modifier = Modifier.size(dims.iconSmall).padding(end = 4.dp))
      Text(video.subtitle ?: video.type.label(), style = type.meta, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
  }
}

/** How much of the raised frame shows around a card's picture. */
private val FrameEdge = 5.dp

/** A button with a label, at least the car's 76dp touch target in a car. */
@Composable
fun ActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
  val dims = LocalDims.current
  val type = LocalType.current
  val interaction = remember { MutableInteractionSource() }
  val shape = RoundedCornerShape(dims.touch / 2)
  val fg = if (primary) Palette.OnAccent else Palette.Text
  Row(
      modifier
          .defaultMinSize(minHeight = dims.touch)
          .focusRing(shape)
          // Switched off, it lies flush with the surface: nothing there to push.
          .then(if (enabled) Modifier.key(shape, interaction, accent = primary) else Modifier.border(1.dp, Palette.Hairline, shape))
          .clip(shape)
          .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = felt(onClick))
          .padding(horizontal = dims.gap + 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
  ) {
    if (icon != null) {
      Icon(icon, null, tint = if (enabled) fg else Palette.Text3, modifier = Modifier.size(dims.icon))
      Spacer(Modifier.width(10.dp))
    }
    Text(label, style = type.button.copy(color = if (enabled) fg else Palette.Text3), maxLines = 2, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(vertical = 10.dp))
  }
}

/**
 * An icon-only button. Always labelled for TalkBack and rotary focus. [raised] stands out of the
 * surface; otherwise the icon lies flush and only its press sinks. The disc is drawn a little inside
 * the touch target, so neighbouring keys keep their shade without giving up any reach.
 */
@Composable
fun IconAction(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = LocalDims.current.touch,
    iconSize: Dp = LocalDims.current.icon,
    tint: Color = Palette.Text,
    raised: Boolean = false,
    /** The one main action, as a raised key in the accent. */
    primary: Boolean = false,
    enabled: Boolean = true,
    /** For options that switch on and off: on is an accent key, a shape and not only a colour. */
    on: Boolean = false,
) {
  val interaction = remember { MutableInteractionSource() }
  val accent = (primary || on) && enabled
  Box(
      modifier
          .size(size)
          .focusRing(CircleShape)
          .clickable(interactionSource = interaction, indication = null, enabled = enabled, role = Role.Button, onClick = felt(onClick))
          .semantics { contentDescription = label },
      contentAlignment = Alignment.Center,
  ) {
    KeyDisc(size, interaction, if (raised || primary || on) 1f else 0f, accent)
    Icon(
        icon,
        contentDescription = null,
        tint = if (!enabled) Palette.Text3.copy(alpha = 0.45f) else if (accent) Palette.OnAccent else tint,
        modifier = Modifier.size(iconSize),
    )
  }
}

/** A calm full-width message with optional actions: empty states, errors, the driving notice. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MessagePanel(
    icon: ImageVector,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    iconTint: Color = Palette.Text2,
    /** Something went wrong: screen readers say it as soon as it shows. */
    announce: Boolean = false,
    actions: @Composable FlowRowScope.() -> Unit = {},
) {
  val dims = LocalDims.current
  val type = LocalType.current
  BoxWithConstraints(modifier.padding(dims.gutter), contentAlignment = Alignment.Center) {
    val room = maxHeight
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
      // Only the words scroll when large text needs more room than there is; the buttons stay in view.
      Column(Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()).padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        if (room / LocalDensity.current.fontScale > 120.dp) {
          IconSeat(icon, size = dims.iconLarge * 2.4f, tint = iconTint, up = true)
          Spacer(Modifier.height(dims.gap))
        }
        Text(title, style = type.heading, textAlign = TextAlign.Center, modifier = if (announce) Modifier.semantics { liveRegion = LiveRegionMode.Assertive } else Modifier)
        if (body != null) {
          Spacer(Modifier.height(8.dp))
          Text(body, style = type.body.copy(color = Palette.Text2), textAlign = TextAlign.Center)
        }
      }
      FlowRow(
          // The padding inside the scroll keeps the keys' shade from being cut at its edge.
          Modifier.heightIn(max = room / 2).verticalScroll(rememberScrollState()).padding(vertical = dims.gap, horizontal = 8.dp),
          horizontalArrangement = Arrangement.spacedBy(dims.gap),
          verticalArrangement = Arrangement.spacedBy(dims.gap),
          content = actions,
      )
    }
  }
}

@Composable
fun Spinner(modifier: Modifier = Modifier) {
  CircularProgressIndicator(modifier.semantics { contentDescription = "Loading" }.size(LocalDims.current.iconLarge), color = Palette.AccentInk, trackColor = Palette.Well, strokeWidth = 4.dp)
}

/** The disc under an icon button: pressed in, flush or raised. */
@Composable
fun KeyDisc(size: Dp, interaction: MutableInteractionSource, rest: Float, accent: Boolean) {
  Box(Modifier.size(size - 8.dp).key(CircleShape, interaction, rest, depth = if (size > 80.dp) 6.dp else 4.dp, accent = accent))
}

/**
 * Shows which control a keyboard, remote or car knob is on: a light ring with a dark line inside it,
 * so it stands out on artwork and on the accent alike. Goes before the clip of a clickable element.
 * Touch never focuses a button, so it never shows for touch.
 */
@Composable
fun Modifier.focusRing(shape: Shape): Modifier {
  var focused by remember { mutableStateOf(false) }
  return onFocusChanged { focused = it.isFocused }
      .drawWithContent {
        drawContent()
        if (!focused) return@drawWithContent
        fun ring(inset: Float, width: Float, color: Color) =
            inset(inset + width / 2) { drawOutline(shape.createOutline(size, layoutDirection, this), color, style = Stroke(width)) }
        val line = 3.dp.toPx()
        ring(0f, line, Palette.Text)
        ring(line, 2.dp.toPx(), Palette.Canvas)
      }
}
