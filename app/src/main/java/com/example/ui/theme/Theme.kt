package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val ColorOutlineSubtle = androidx.compose.ui.graphics.Color(0xFF1F1F26)

private val ObsidianColorScheme = darkColorScheme(
  primary = PlatinumAccent,
  onPrimary = ObsidianVoid,
  primaryContainer = GunmetalSurface,
  onPrimaryContainer = SilverText,
  secondary = TitaniumMuted,
  onSecondary = ObsidianVoid,
  secondaryContainer = SlateElevated,
  onSecondaryContainer = SilverText,
  tertiary = WarningAmber,
  onTertiary = ObsidianVoid,
  tertiaryContainer = WarningAmberContainer,
  onTertiaryContainer = WarningAmber,
  background = ObsidianVoid,
  onBackground = SilverText,
  surface = CarbonBase,
  onSurface = SilverText,
  surfaceVariant = GraphiteCard,
  onSurfaceVariant = TitaniumMuted,
  surfaceContainerLowest = ObsidianVoid,
  surfaceContainerLow = CarbonBase,
  surfaceContainer = GraphiteCard,
  surfaceContainerHigh = SlateElevated,
  surfaceContainerHighest = GunmetalSurface,
  outline = SteelBorder,
  outlineVariant = ColorOutlineSubtle,
  error = DangerCrimson,
  onError = ObsidianVoid,
  errorContainer = DangerCrimsonContainer,
  onErrorContainer = DangerCrimson,
)

val RbxForgeShapes = Shapes(
  extraSmall = RoundedCornerShape(6.dp),
  small = RoundedCornerShape(10.dp),
  medium = RoundedCornerShape(14.dp),
  large = RoundedCornerShape(20.dp),
  extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun RbxForgeTheme(content: @Composable () -> Unit) {
  val view = LocalView.current
  if (!view.isInEditMode) {
    SideEffect {
      val window = (view.context as? Activity)?.window ?: return@SideEffect
      val controller = WindowCompat.getInsetsController(window, view)
      controller.isAppearanceLightStatusBars = false
      controller.isAppearanceLightNavigationBars = false
    }
  }

  MaterialTheme(
    colorScheme = ObsidianColorScheme,
    typography = RbxForgeTypography,
    shapes = RbxForgeShapes,
    content = content,
  )
}
