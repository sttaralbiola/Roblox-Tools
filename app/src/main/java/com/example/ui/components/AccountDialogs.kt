package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverText
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer

data class PasswordPromptSpec(
  val title: String,
  val subtitle: String,
  val notice: String,
  val confirmLabel: String = "Confirm & Submit",
  val isDestructive: Boolean = false,
  val onConfirm: (password: String) -> Unit,
)

@Composable
fun PasswordConfirmDialog(
  spec: PasswordPromptSpec,
  isBusy: Boolean,
  onDismiss: () -> Unit,
) {
  var password by remember { mutableStateOf("") }
  var showPassword by remember { mutableStateOf(false) }
  var acknowledged by remember { mutableStateOf(false) }

  Dialog(
    onDismissRequest = {
      password = ""
      onDismiss()
    },
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 20.dp),
      shape = RoundedCornerShape(24.dp),
      color = CarbonBase,
      border = BorderStroke(1.dp, if (spec.isDestructive) DangerCrimsonBorder else WarningAmberBorder),
    ) {
      Column(modifier = Modifier.padding(20.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          StatusPill(
            text = "Important Notice",
            tone = if (spec.isDestructive) PillTone.ERROR else PillTone.WARN,
            withPulse = true,
          )
          IconButton(
            onClick = {
              password = ""
              onDismiss()
            },
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Cancel", tint = TitaniumMuted)
          }
        }
        Spacer(Modifier.height(8.dp))
        Text(spec.title, style = MaterialTheme.typography.headlineSmall, color = SilverText)
        Spacer(Modifier.height(4.dp))
        Text(spec.subtitle, style = MaterialTheme.typography.bodySmall, color = TitaniumMuted)
        Spacer(Modifier.height(12.dp))

        ObsidianCard(
          contentPadding = PaddingValues(12.dp),
          borderColor = if (spec.isDestructive) DangerCrimsonBorder else WarningAmberBorder,
          gradientTop = if (spec.isDestructive) DangerCrimsonContainer else WarningAmberContainer,
          gradientBottom = ObsidianVoid,
        ) {
          Row(verticalAlignment = Alignment.Top) {
            Icon(
              Icons.Rounded.WarningAmber,
              contentDescription = null,
              tint = if (spec.isDestructive) DangerCrimson else WarningAmber,
              modifier = Modifier.size(18.dp).padding(top = 2.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
              text = spec.notice,
              style = MaterialTheme.typography.bodySmall,
              color = SilverText.copy(alpha = 0.92f),
            )
          }
        }

        Spacer(Modifier.height(14.dp))

        ObsidianTextField(
          value = password,
          onValueChange = { password = it },
          label = "Current Roblox Password",
          placeholder = "Sent once directly to roblox.com",
          visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
          leadingIcon = { Icon(Icons.Rounded.Lock, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
          trailingIcon = {
            IconButton(onClick = { showPassword = !showPassword }) {
              Icon(
                if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                contentDescription = "Toggle password",
                tint = TitaniumMuted,
              )
            }
          },
          testTag = "password_confirm_input",
        )
        Spacer(Modifier.height(6.dp))
        Text(
          text = "Your password is never saved, never cached, and cleared from memory right after this request.",
          style = MaterialTheme.typography.labelSmall,
          color = AshDim,
        )

        Spacer(Modifier.height(10.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(ObsidianVoid)
            .padding(horizontal = 4.dp, vertical = 4.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = acknowledged,
            onCheckedChange = { acknowledged = it },
            colors = CheckboxDefaults.colors(
              checkedColor = if (spec.isDestructive) DangerCrimson else WarningAmber,
              checkmarkColor = ObsidianVoid,
            ),
            modifier = Modifier.testTag("password_notice_ack_checkbox"),
          )
          Text(
            text = "I understand this action modifies sensitive account settings on Roblox.",
            style = MaterialTheme.typography.bodySmall,
            color = SilverText,
          )
        }

        Spacer(Modifier.height(14.dp))
        AnimatedVisibility(visible = isBusy) {
          Text("Submitting securely over HTTPS...", style = MaterialTheme.typography.labelSmall, color = TitaniumMuted)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ObsidianSecondaryButton(
            text = "Cancel",
            onClick = {
              password = ""
              onDismiss()
            },
            modifier = Modifier.weight(0.42f),
          )
          PlatinumActionButton(
            text = spec.confirmLabel,
            enabled = password.isNotBlank() && acknowledged && !isBusy,
            loading = isBusy,
            onClick = {
              val oneTimePassword = password
              password = ""
              spec.onConfirm(oneTimePassword)
            },
            modifier = Modifier.weight(0.58f),
            testTag = "password_confirm_submit_btn",
          )
        }
      }
    }
  }
}
