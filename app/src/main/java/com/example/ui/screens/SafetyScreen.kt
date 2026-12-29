package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverText
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber

@Composable
fun SafetyScreen(
  uiState: MainUiState,
  onOpenWarning: () -> Unit,
  onInvalidateServerSession: () -> Unit,
  onPanicWipe: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var showLogoutConfirm by remember { mutableStateOf(false) }
  var showWipeConfirm by remember { mutableStateOf(false) }
  val shieldPreview = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_security_shield)
  } else null

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    item {
      Column {
        Text("Safety Center", style = MaterialTheme.typography.headlineMedium, color = SilverText)
        Text("Device security posture, cookie audit & session controls", style = MaterialTheme.typography.bodySmall, color = AshDim)
      }
    }

    item {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .aspectRatio(16f / 9f)
          .clip(RoundedCornerShape(22.dp))
          .background(ObsidianVoid)
          .border(1.dp, SteelBorder, RoundedCornerShape(22.dp)),
      ) {
        AsyncImage(
          model = R.drawable.img_security_shield,
          contentDescription = stringResource(R.string.cd_security_shield),
          placeholder = shieldPreview,
          error = shieldPreview,
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.92f))
              )
            )
        )
        Column(
          modifier = Modifier
            .align(Alignment.BottomStart)
            .padding(16.dp),
        ) {
          StatusPill("Local-Only Architecture", PillTone.LIVE, withPulse = true)
          Spacer(Modifier.height(6.dp))
          Text(
            "Zero Cloud Cookie Storage",
            style = MaterialTheme.typography.titleLarge,
            color = SilverText,
          )
        }
      }
    }

    item {
      ObsidianCard {
        SectionHeader("Verified Safeguards", "Active protections enforced in this build")
        Spacer(Modifier.height(12.dp))
        val checks = listOf(
          "Official roblox.com WebView Lock" to "In-app login only allows HTTPS Roblox & CAPTCHA hosts with zero JS password sniffing.",
          "One-Time Password Prompts" to "Passwords for sensitive changers are cleared from RAM immediately and never saved or logged.",
          "Android Keystore AES-256-GCM" to "Saved sessions are encrypted with a hardware-backed device key.",
          "Strict *.roblox.com HTTPS Allowlist" to "Network interceptor blocks any non-Roblox or cleartext HTTP host.",
          "Cloud Backup Disabled" to "allowBackup=false and backup XML rules exclude vault & database.",
          "Zero Secret Logging" to "No HTTP body/header logger; console masks tokens and strips CSRF.",
        )
        checks.forEach { (title, desc) ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 6.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(Icons.Rounded.CheckCircle, null, tint = StatusEmerald, modifier = Modifier.size(18.dp).padding(top = 2.dp))
            Spacer(Modifier.width(10.dp))
            Column {
              Text(title, style = MaterialTheme.typography.titleSmall, color = SilverText)
              Text(desc, style = MaterialTheme.typography.bodySmall, color = AshDim)
            }
          }
        }
      }
    }

    item {
      ObsidianCard {
        SectionHeader("Session & Emergency Controls", "Manage or revoke your active cookie")
        Spacer(Modifier.height(12.dp))
        PlatinumActionButton(
          text = "Review Cookie Warning Notice",
          icon = Icons.Rounded.WarningAmber,
          onClick = onOpenWarning,
          modifier = Modifier.fillMaxWidth(),
          testTag = "safety_review_warning_btn",
        )
        Spacer(Modifier.height(10.dp))
        ObsidianSecondaryButton(
          text = "Invalidate Session on Roblox (Logout)",
          icon = Icons.AutoMirrored.Rounded.Logout,
          enabled = uiState.activeSnapshot != null,
          tint = WarningAmber,
          onClick = { showLogoutConfirm = true },
          modifier = Modifier.fillMaxWidth(),
          testTag = "safety_invalidate_session_btn",
        )
        Spacer(Modifier.height(10.dp))
        ObsidianSecondaryButton(
          text = "Panic Wipe Local Vault & Logs",
          icon = Icons.Rounded.DeleteForever,
          tint = DangerCrimson,
          borderColor = DangerCrimsonBorder,
          containerColor = DangerCrimsonContainer,
          onClick = { showWipeConfirm = true },
          modifier = Modifier.fillMaxWidth(),
          testTag = "safety_panic_wipe_btn",
        )
      }
    }

    item {
      ObsidianCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Info, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Disclaimer", style = MaterialTheme.typography.titleSmall, color = SilverText)
        }
        Spacer(Modifier.height(6.dp))
        Text(
          "RbxForge is an independent utility suite and is not affiliated with, endorsed by, or sponsored by Roblox Corporation. Excessive automated requests may trigger Roblox rate limits (HTTP 429) or security challenges. Always use only your own account responsibly.",
          style = MaterialTheme.typography.bodySmall,
          color = AshDim,
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(Icons.Rounded.Security, null, tint = AshDim, modifier = Modifier.size(14.dp))
          Spacer(Modifier.width(6.dp))
          Text("RbxForge v1.0 • Obsidian Steel Edition", style = MaterialTheme.typography.labelSmall, color = AshDim)
        }
      }
    }
  }

  if (showLogoutConfirm) {
    AlertDialog(
      onDismissRequest = { showLogoutConfirm = false },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Invalidate Cookie on Roblox?") },
      text = {
        Text("This calls auth.roblox.com/v2/logout so the current .ROBLOSECURITY cookie stops working everywhere, then removes it from this device. Recommended if you ever suspect a leak.")
      },
      confirmButton = {
        TextButton(onClick = {
          showLogoutConfirm = false
          onInvalidateServerSession()
        }) {
          Text("Invalidate", color = WarningAmber, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showLogoutConfirm = false }) { Text("Cancel", color = TitaniumMuted) }
      },
    )
  }

  if (showWipeConfirm) {
    AlertDialog(
      onDismissRequest = { showWipeConfirm = false },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Panic Wipe All Local Data?") },
      text = { Text("Clears the Android Keystore encryption key, all stored cookies, saved account metadata, and automation logs from this device.") },
      confirmButton = {
        TextButton(onClick = {
          showWipeConfirm = false
          onPanicWipe()
        }) {
          Text("Wipe Now", color = DangerCrimson, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { showWipeConfirm = false }) { Text("Cancel", color = TitaniumMuted) }
      },
    )
  }
}
