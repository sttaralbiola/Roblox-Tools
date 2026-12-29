package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ContentPaste
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.R
import com.example.data.security.SecureCookieVault
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlatinumAccent
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer

@Composable
fun CookieWarningDialog(
  canDismiss: Boolean,
  onAcknowledge: () -> Unit,
  onDismiss: () -> Unit,
) {
  var checked by remember { mutableStateOf(canDismiss) }
  val previewPainter = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_security_shield)
  } else null

  Dialog(
    onDismissRequest = { if (canDismiss) onDismiss() },
    properties = DialogProperties(
      dismissOnBackPress = canDismiss,
      dismissOnClickOutside = canDismiss,
      usePlatformDefaultWidth = false,
    ),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      shape = RoundedCornerShape(26.dp),
      color = CarbonBase,
      border = BorderStroke(1.dp, WarningAmberBorder),
    ) {
      Column(
        modifier = Modifier
          .verticalScroll(rememberScrollState())
          .padding(20.dp),
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .clip(RoundedCornerShape(18.dp))
            .background(ObsidianVoid)
            .border(1.dp, SteelBorder, RoundedCornerShape(18.dp)),
        ) {
          AsyncImage(
            model = R.drawable.img_security_shield,
            contentDescription = stringResource(R.string.cd_security_shield),
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.85f))
                )
              )
          )
          Row(
            modifier = Modifier
              .align(Alignment.BottomStart)
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StatusPill(text = "Security Notice", tone = PillTone.WARN, withPulse = true)
          }
          if (canDismiss) {
            IconButton(
              onClick = onDismiss,
              modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .testTag("close_warning_button"),
            ) {
              Icon(
                Icons.Rounded.Close,
                contentDescription = "Close",
                tint = SilverText,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        }

        Spacer(Modifier.height(16.dp))

        Text(
          text = "Important Account & Login Notice",
          style = MaterialTheme.typography.headlineSmall,
          color = SilverText,
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Public lookups work without signing in. When using the in-app roblox.com login or password-protected changers, read this carefully:",
          style = MaterialTheme.typography.bodyMedium,
          color = TitaniumMuted,
        )

        Spacer(Modifier.height(14.dp))

        val bullets = listOf(
          Icons.Rounded.WarningAmber to "In-app sign-in loads the official https://www.roblox.com/login page only. Your session token grants full account access — never share it.",
          Icons.Rounded.Lock to "Sensitive APIs (13+ birthday, email, username, password) ask for your Roblox password one time and clear it from memory immediately — it is never saved or logged.",
          Icons.Rounded.Security to "RbxForge encrypts saved sessions locally with Android Keystore (AES-256-GCM) and disables cloud backups. Passwords are never intercepted in the WebView.",
          Icons.Rounded.CheckCircle to "All requests are locked to official https://*.roblox.com APIs. Some changes may require 2FA or a security challenge on roblox.com.",
        )
        bullets.forEach { (icon, text) ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 5.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = icon,
              contentDescription = null,
              tint = if (icon == Icons.Rounded.WarningAmber) WarningAmber else TitaniumMuted,
              modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
              text = text,
              style = MaterialTheme.typography.bodySmall,
              color = SilverText.copy(alpha = 0.9f),
            )
          }
        }

        Spacer(Modifier.height(12.dp))

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(WarningAmberContainer)
            .border(1.dp, WarningAmberBorder, RoundedCornerShape(12.dp))
            .clickable { checked = !checked }
            .padding(horizontal = 8.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = checked,
            onCheckedChange = { checked = it },
            colors = CheckboxDefaults.colors(
              checkedColor = WarningAmber,
              uncheckedColor = WarningAmber.copy(alpha = 0.6f),
              checkmarkColor = ObsidianVoid,
            ),
            modifier = Modifier.testTag("warning_ack_checkbox"),
          )
          Text(
            text = "I understand these security notices and will only use my own Roblox account.",
            style = MaterialTheme.typography.bodySmall,
            color = SilverText,
          )
        }

        Spacer(Modifier.height(16.dp))

        PlatinumActionButton(
          text = stringResource(R.string.action_acknowledge_continue),
          onClick = onAcknowledge,
          enabled = checked,
          icon = Icons.Rounded.Security,
          modifier = Modifier.fillMaxWidth(),
          testTag = "acknowledge_warning_button",
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConnectCookieSheet(
  isConnecting: Boolean,
  errorText: String?,
  onConnect: (rawCookie: String, persistEncrypted: Boolean) -> Unit,
  onDismiss: () -> Unit,
) {
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var rawCookie by remember { mutableStateOf("") }
  var showPlain by remember { mutableStateOf(false) }
  var persistEncrypted by remember { mutableStateOf(true) }
  val clipboard = LocalClipboardManager.current
  val inspection = remember(rawCookie) {
    if (rawCookie.isBlank()) null else SecureCookieVault.inspectFormat(rawCookie)
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
    containerColor = CarbonBase,
    scrimColor = Color.Black.copy(alpha = 0.72f),
    shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    dragHandle = {
      Box(
        modifier = Modifier
          .padding(vertical = 12.dp)
          .width(42.dp)
          .height(4.dp)
          .clip(RoundedCornerShape(2.dp))
          .background(SteelBorder)
      )
    },
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .navigationBarsPadding()
        .imePadding()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp)
        .padding(bottom = 24.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Text(
            text = "Connect Roblox Cookie",
            style = MaterialTheme.typography.headlineSmall,
            color = SilverText,
          )
          Text(
            text = "Direct local verification • HTTPS only",
            style = MaterialTheme.typography.bodySmall,
            color = AshDim,
          )
        }
        IconButton(onClick = onDismiss, modifier = Modifier.testTag("close_connect_sheet")) {
          Icon(Icons.Rounded.Close, contentDescription = "Close", tint = TitaniumMuted)
        }
      }

      Spacer(Modifier.height(14.dp))

      ObsidianCard(
        contentPadding = PaddingValues(12.dp),
        borderColor = WarningAmberBorder,
        gradientTop = WarningAmberContainer,
        gradientBottom = Color(0xFF16120C),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = "Never share this token. Verified directly with users.roblox.com only.",
            style = MaterialTheme.typography.bodySmall,
            color = WarningAmber,
          )
        }
      }

      Spacer(Modifier.height(14.dp))

      ObsidianTextField(
        value = rawCookie,
        onValueChange = { rawCookie = it },
        label = ".ROBLOSECURITY Cookie",
        placeholder = "_|WARNING:-DO-NOT-SHARE-THIS...",
        singleLine = true,
        mono = true,
        visualTransformation = if (showPlain) VisualTransformation.None else PasswordVisualTransformation(),
        leadingIcon = {
          Icon(Icons.Rounded.Key, contentDescription = null, tint = TitaniumMuted, modifier = Modifier.size(18.dp))
        },
        trailingIcon = {
          Row {
            IconButton(
              onClick = { showPlain = !showPlain },
              modifier = Modifier.testTag("toggle_cookie_visibility"),
            ) {
              Icon(
                if (showPlain) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = stringResource(R.string.cd_toggle_visibility),
                tint = TitaniumMuted,
                modifier = Modifier.size(20.dp),
              )
            }
            IconButton(
              onClick = {
                clipboard.getText()?.text?.let { rawCookie = it }
              },
              modifier = Modifier.testTag("paste_cookie_button"),
            ) {
              Icon(
                Icons.Outlined.ContentPaste,
                contentDescription = stringResource(R.string.cd_paste_clipboard),
                tint = SilverText,
                modifier = Modifier.size(20.dp),
              )
            }
          }
        },
        testTag = "cookie_input_field",
      )

      AnimatedVisibility(visible = inspection != null) {
        inspection?.let { info ->
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(GraphiteCard)
              .border(
                1.dp,
                if (info.isValidStructure) StatusEmerald.copy(alpha = 0.4f) else WarningAmberBorder,
                RoundedCornerShape(12.dp),
              )
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              if (info.isValidStructure) Icons.Rounded.CheckCircle else Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = if (info.isValidStructure) StatusEmerald else WarningAmber,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(10.dp))
            Column {
              Text(
                text = if (info.isValidStructure) "Format OK (${info.length} chars)" else "Format check (${info.length} chars)",
                style = MaterialTheme.typography.titleSmall,
                color = SilverText,
              )
              if (info.issues.isNotEmpty()) {
                Text(
                  text = info.issues.first(),
                  style = MaterialTheme.typography.bodySmall,
                  color = WarningAmber,
                )
              }
            }
          }
        }
      }

      Spacer(Modifier.height(14.dp))

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(SlateElevated)
          .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Save in Encrypted Vault",
            style = MaterialTheme.typography.titleSmall,
            color = SilverText,
          )
          Text(
            text = if (persistEncrypted) "AES-256-GCM via Android Keystore" else "RAM only • wiped when app closes",
            style = MaterialTheme.typography.bodySmall,
            color = AshDim,
          )
        }
        Switch(
          checked = persistEncrypted,
          onCheckedChange = { persistEncrypted = it },
          colors = SwitchDefaults.colors(
            checkedThumbColor = ObsidianVoid,
            checkedTrackColor = PlatinumAccent,
            uncheckedThumbColor = TitaniumMuted,
            uncheckedTrackColor = GunmetalSurface,
          ),
          modifier = Modifier.testTag("persist_cookie_switch"),
        )
      }

      AnimatedVisibility(visible = !errorText.isNullOrBlank()) {
        Column {
          Spacer(Modifier.height(12.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(DangerCrimsonContainer)
              .border(1.dp, DangerCrimsonBorder, RoundedCornerShape(12.dp))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              Icons.Rounded.ErrorOutline,
              contentDescription = null,
              tint = DangerCrimson,
              modifier = Modifier.size(18.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = errorText.orEmpty(),
              style = MaterialTheme.typography.bodySmall,
              color = DangerCrimson,
            )
          }
        }
      }

      Spacer(Modifier.height(18.dp))

      PlatinumActionButton(
        text = if (isConnecting) "Verifying..." else "Verify & Connect",
        onClick = { onConnect(rawCookie, persistEncrypted) },
        enabled = rawCookie.isNotBlank() && !isConnecting,
        loading = isConnecting,
        icon = Icons.Rounded.Lock,
        modifier = Modifier.fillMaxWidth(),
        testTag = "verify_connect_cookie_button",
      )
    }
  }
}
