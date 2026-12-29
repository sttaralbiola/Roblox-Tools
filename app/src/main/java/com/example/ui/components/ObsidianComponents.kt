package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.state.AppTab
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.ChromeHighlight
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlatinumAccent
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldContainer
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
fun ObsidianCard(
  modifier: Modifier = Modifier,
  shape: Shape = RoundedCornerShape(18.dp),
  borderColor: Color = SteelBorder,
  gradientTop: Color = Color(0xFF1A1A20),
  gradientBottom: Color = GraphiteCard,
  contentPadding: PaddingValues = PaddingValues(16.dp),
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    modifier = modifier
      .clip(shape)
      .background(
        Brush.verticalGradient(listOf(gradientTop, gradientBottom))
      )
      .border(BorderStroke(1.dp, borderColor), shape)
      .padding(contentPadding),
    content = content,
  )
}

@Composable
fun StaggeredEntrance(
  delayMillis: Int = 0,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit,
) {
  var visible by remember { mutableStateOf(false) }
  LaunchedEffect(Unit) {
    if (delayMillis > 0) delay(delayMillis.toLong())
    visible = true
  }
  val alpha by animateFloatAsState(
    targetValue = if (visible) 1f else 0f,
    animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
    label = "entrance_alpha",
  )
  val offsetY by animateDpAsState(
    targetValue = if (visible) 0.dp else 14.dp,
    animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
    label = "entrance_offset",
  )
  Box(
    modifier = modifier.graphicsLayer {
      this.alpha = alpha
      this.translationY = offsetY.toPx()
    }
  ) {
    content()
  }
}

@Composable
fun PlatinumActionButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  enabled: Boolean = true,
  loading: Boolean = false,
  testTag: String? = null,
  shimmer: Boolean = true,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed && enabled) 0.97f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "btn_scale",
  )

  val infinite = rememberInfiniteTransition(label = "sheen_tx")
  val sheen by infinite.animateFloat(
    initialValue = -1f,
    targetValue = 2f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 3200, easing = LinearEasing),
      repeatMode = RepeatMode.Restart,
    ),
    label = "sheen_pos",
  )

  val shape = RoundedCornerShape(14.dp)
  Box(
    modifier = modifier
      .scale(scale)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .height(50.dp)
      .clip(shape)
      .background(
        if (enabled) PlatinumAccent else GunmetalSurface
      )
      .drawBehind {
        if (enabled && shimmer) {
          val x = size.width * sheen
          drawRect(
            brush = Brush.linearGradient(
              colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.42f),
                Color.Transparent,
              ),
              start = Offset(x - size.width * 0.35f, 0f),
              end = Offset(x + size.width * 0.15f, size.height),
            )
          )
        }
      }
      .clickable(
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        indication = ripple(color = ObsidianVoid.copy(alpha = 0.2f)),
        onClick = onClick,
      )
      .padding(horizontal = 18.dp),
    contentAlignment = Alignment.Center,
  ) {
    if (loading) {
      CircularProgressIndicator(
        modifier = Modifier.size(20.dp),
        strokeWidth = 2.dp,
        color = ObsidianVoid,
      )
    } else {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
      ) {
        if (icon != null) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (enabled) ObsidianVoid else AshDim,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
        }
        Text(
          text = text,
          style = MaterialTheme.typography.labelLarge,
          color = if (enabled) ObsidianVoid else AshDim,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
fun ObsidianSecondaryButton(
  text: String,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  icon: ImageVector? = null,
  enabled: Boolean = true,
  tint: Color = SilverText,
  borderColor: Color = SteelBorder,
  containerColor: Color = SlateElevated,
  testTag: String? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val pressed by interactionSource.collectIsPressedAsState()
  val scale by animateFloatAsState(
    targetValue = if (pressed && enabled) 0.97f else 1f,
    animationSpec = spring(stiffness = Spring.StiffnessHigh),
    label = "sec_btn_scale",
  )
  val shape = RoundedCornerShape(14.dp)
  Box(
    modifier = modifier
      .scale(scale)
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .height(48.dp)
      .clip(shape)
      .background(if (enabled) containerColor else CarbonBase)
      .border(1.dp, if (enabled) borderColor else Color(0xFF1F1F26), shape)
      .clickable(
        enabled = enabled,
        interactionSource = interactionSource,
        indication = ripple(color = SilverText.copy(alpha = 0.14f)),
        onClick = onClick,
      )
      .padding(horizontal = 14.dp),
    contentAlignment = Alignment.Center,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.Center,
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = if (enabled) tint else AshDim,
          modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(7.dp))
      }
      Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = if (enabled) tint else AshDim,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}

@Composable
fun PulseDot(
  color: Color,
  size: Dp = 8.dp,
  modifier: Modifier = Modifier,
) {
  val infinite = rememberInfiniteTransition(label = "pulse_tx")
  val scale by infinite.animateFloat(
    initialValue = 0.78f,
    targetValue = 1.25f,
    animationSpec = infiniteRepeatable(
      animation = tween(1050, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_scale",
  )
  val haloAlpha by infinite.animateFloat(
    initialValue = 0.45f,
    targetValue = 0.08f,
    animationSpec = infiniteRepeatable(
      animation = tween(1050, easing = FastOutSlowInEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "pulse_alpha",
  )
  Box(modifier = modifier.size(size * 2), contentAlignment = Alignment.Center) {
    Box(
      modifier = Modifier
        .size(size * 1.9f)
        .scale(scale)
        .clip(CircleShape)
        .background(color.copy(alpha = haloAlpha))
    )
    Box(
      modifier = Modifier
        .size(size)
        .clip(CircleShape)
        .background(color)
    )
  }
}

@Composable
fun StatusPill(
  text: String,
  tone: PillTone = PillTone.NEUTRAL,
  modifier: Modifier = Modifier,
  withPulse: Boolean = false,
) {
  val (bg, fg, border) = when (tone) {
    PillTone.LIVE -> Triple(StatusEmeraldContainer, StatusEmerald, StatusEmerald.copy(alpha = 0.35f))
    PillTone.WARN -> Triple(WarningAmberContainer, WarningAmber, WarningAmber.copy(alpha = 0.38f))
    PillTone.ERROR -> Triple(DangerCrimsonContainer, DangerCrimson, DangerCrimson.copy(alpha = 0.38f))
    PillTone.PLATINUM -> Triple(PlatinumAccent.copy(alpha = 0.14f), SilverText, ChromeHighlight)
    PillTone.NEUTRAL -> Triple(SlateElevated, TitaniumMuted, SteelBorder)
  }
  Row(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(bg)
      .border(1.dp, border, RoundedCornerShape(8.dp))
      .padding(horizontal = 8.dp, vertical = 4.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    if (withPulse) {
      PulseDot(color = fg, size = 5.dp)
      Spacer(Modifier.width(4.dp))
    }
    Text(
      text = text.uppercase(Locale.US),
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      fontWeight = FontWeight.SemiBold,
      maxLines = 1,
    )
  }
}

enum class PillTone { LIVE, WARN, ERROR, PLATINUM, NEUTRAL }

@Composable
fun SectionHeader(
  title: String,
  subtitle: String? = null,
  badge: String? = null,
  modifier: Modifier = Modifier,
) {
  Row(
    modifier = modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Column(modifier = Modifier.weight(1f)) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleLarge,
        color = SilverText,
      )
      if (!subtitle.isNullOrBlank()) {
        Spacer(Modifier.height(2.dp))
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = AshDim,
        )
      }
    }
    if (!badge.isNullOrBlank()) {
      StatusPill(text = badge, tone = PillTone.NEUTRAL)
    }
  }
}

@Composable
fun MetricTile(
  label: String,
  value: String,
  icon: ImageVector,
  modifier: Modifier = Modifier,
  accent: Color = SilverText,
) {
  ObsidianCard(
    modifier = modifier,
    shape = RoundedCornerShape(16.dp),
    contentPadding = PaddingValues(14.dp),
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Text(
        text = label.uppercase(Locale.US),
        style = MaterialTheme.typography.labelSmall,
        color = AshDim,
      )
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = TitaniumMuted,
        modifier = Modifier.size(16.dp),
      )
    }
    Spacer(Modifier.height(8.dp))
    Text(
      text = value,
      style = MaterialTheme.typography.headlineSmall,
      color = accent,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
    )
  }
}

@Composable
fun ObsidianTextField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  modifier: Modifier = Modifier,
  placeholder: String = "",
  singleLine: Boolean = true,
  minLines: Int = 1,
  maxLines: Int = if (singleLine) 1 else 6,
  mono: Boolean = false,
  trailingIcon: @Composable (() -> Unit)? = null,
  leadingIcon: @Composable (() -> Unit)? = null,
  visualTransformation: VisualTransformation = VisualTransformation.None,
  keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
  keyboardActions: KeyboardActions = KeyboardActions.Default,
  testTag: String? = null,
) {
  OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    label = { Text(label, style = MaterialTheme.typography.bodySmall) },
    placeholder = if (placeholder.isNotEmpty()) {
      { Text(placeholder, color = AshDim, style = MaterialTheme.typography.bodyMedium) }
    } else null,
    singleLine = singleLine,
    minLines = minLines,
    maxLines = maxLines,
    textStyle = MaterialTheme.typography.bodyMedium.copy(
      fontFamily = if (mono) JetBrainsMonoFontFamily else MaterialTheme.typography.bodyMedium.fontFamily,
      color = SilverText,
    ),
    leadingIcon = leadingIcon,
    trailingIcon = trailingIcon,
    visualTransformation = visualTransformation,
    keyboardOptions = keyboardOptions,
    keyboardActions = keyboardActions,
    shape = RoundedCornerShape(14.dp),
    colors = OutlinedTextFieldDefaults.colors(
      focusedBorderColor = PlatinumAccent.copy(alpha = 0.7f),
      unfocusedBorderColor = SteelBorder,
      focusedContainerColor = ObsidianVoid,
      unfocusedContainerColor = CarbonBase,
      focusedLabelColor = SilverText,
      unfocusedLabelColor = AshDim,
      cursorColor = PlatinumAccent,
    ),
    modifier = modifier
      .fillMaxWidth()
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier),
  )
}

@Composable
fun ObsidianShimmerBanner(
  modifier: Modifier = Modifier,
  content: @Composable BoxScope.() -> Unit,
) {
  Box(
    modifier = modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(22.dp))
      .border(1.dp, ChromeHighlight.copy(alpha = 0.55f), RoundedCornerShape(22.dp))
      .background(ObsidianVoid),
    content = content,
  )
}

@Composable
fun FloatingObsidianNavBar(
  selectedTab: AppTab,
  engineActive: Boolean,
  onSelect: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .navigationBarsPadding()
      .padding(horizontal = 14.dp, vertical = 10.dp),
    shape = RoundedCornerShape(24.dp),
    color = Color(0xEB111115),
    tonalElevation = 0.dp,
    border = BorderStroke(1.dp, SteelBorder),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 6.dp, vertical = 6.dp),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      AppTab.entries.forEach { tab ->
        val selected = tab == selectedTab
        val (activeIcon, idleIcon) = when (tab) {
          AppTab.VAULT -> Icons.Rounded.Lock to Icons.Outlined.Lock
          AppTab.TOOLS -> Icons.Rounded.Build to Icons.Outlined.Build
          AppTab.CHANGERS -> Icons.Rounded.Tune to Icons.Outlined.Tune
          AppTab.AUTO -> Icons.Rounded.AutoAwesome to Icons.Outlined.AutoAwesome
          AppTab.SAFETY -> Icons.Rounded.Shield to Icons.Outlined.Shield
        }
        val bg by animateColorAsState(
          targetValue = if (selected) PlatinumAccent else Color.Transparent,
          animationSpec = spring(stiffness = Spring.StiffnessMedium),
          label = "nav_bg_${tab.name}",
        )
        val fg by animateColorAsState(
          targetValue = if (selected) ObsidianVoid else TitaniumMuted,
          animationSpec = spring(stiffness = Spring.StiffnessMedium),
          label = "nav_fg_${tab.name}",
        )
        Box(
          modifier = Modifier
            .weight(1f)
            .height(50.dp)
            .testTag("nav_${tab.name.lowercase(Locale.US)}")
            .clip(RoundedCornerShape(18.dp))
            .background(bg)
            .clickable(
              indication = ripple(color = if (selected) ObsidianVoid.copy(alpha = 0.15f) else SilverText.copy(alpha = 0.1f)),
              interactionSource = remember { MutableInteractionSource() },
              onClick = { onSelect(tab) },
            ),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box {
              Icon(
                imageVector = if (selected) activeIcon else idleIcon,
                contentDescription = tab.label,
                tint = fg,
                modifier = Modifier.size(20.dp),
              )
              if (tab == AppTab.AUTO && engineActive && !selected) {
                Box(
                  modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(StatusEmerald)
                )
              }
            }
            Spacer(Modifier.height(2.dp))
            Text(
              text = tab.label,
              style = MaterialTheme.typography.labelSmall,
              color = fg,
              fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

fun formatCompactNumber(value: Long): String {
  return when {
    value >= 1_000_000_000L -> String.format(Locale.US, "%.1fB", value / 1_000_000_000.0)
    value >= 1_000_000L -> String.format(Locale.US, "%.1fM", value / 1_000_000.0)
    value >= 10_000L -> String.format(Locale.US, "%.1fK", value / 1_000.0)
    else -> String.format(Locale.US, "%,d", value)
  }
}

fun formatShortTime(millis: Long): String {
  if (millis <= 0L) return "Never"
  return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(millis))
}

fun formatIsoDate(iso: String): String {
  if (iso.length >= 10) return iso.take(10)
  return iso.ifBlank { "—" }
}
