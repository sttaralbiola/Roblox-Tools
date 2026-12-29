package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ActionLogEntity
import com.example.data.local.AutomationRuleEntity
import com.example.data.local.BioPresetEntity
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.ObsidianShimmerBanner
import com.example.ui.components.ObsidianTextField
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatShortTime
import com.example.ui.state.MainUiState
import com.example.ui.state.RbxForgeViewModel
import com.example.ui.theme.AshDim
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlatinumAccent
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber

@Composable
fun AutoScreen(
  uiState: MainUiState,
  rules: List<AutomationRuleEntity>,
  bioPresets: List<BioPresetEntity>,
  logs: List<ActionLogEntity>,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val bgPreview = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_automation_bg)
  } else null
  var newPresetLabel by remember { mutableStateOf("") }
  var newPresetBody by remember { mutableStateOf("") }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Automation Banner Header
    item {
      ObsidianShimmerBanner {
        AsyncImage(
          model = R.drawable.img_automation_bg,
          contentDescription = stringResource(R.string.cd_automation_bg),
          placeholder = bgPreview,
          error = bgPreview,
          contentScale = ContentScale.Crop,
          modifier = Modifier.matchParentSize(),
        )
        Box(
          modifier = Modifier
            .matchParentSize()
            .background(
              Brush.verticalGradient(
                listOf(ObsidianVoid.copy(alpha = 0.55f), ObsidianVoid.copy(alpha = 0.94f))
              )
            )
        )
        Column(modifier = Modifier.padding(18.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            StatusPill(
              text = if (uiState.engineActive) "Engine Armed" else "Standby",
              tone = if (uiState.engineActive) PillTone.LIVE else PillTone.NEUTRAL,
              withPulse = uiState.engineActive,
            )
            StatusPill(
              text = "${rules.count { it.isEnabled }} Active",
              tone = PillTone.PLATINUM,
            )
          }
          Spacer(Modifier.height(12.dp))
          Text(
            text = "Automations Engine",
            style = MaterialTheme.typography.headlineMedium,
            color = SilverText,
          )
          Spacer(Modifier.height(4.dp))
          Text(
            text = "Foreground rate-limited routines running directly from your device. Active while RbxForge is open.",
            style = MaterialTheme.typography.bodySmall,
            color = TitaniumMuted,
          )
          if (uiState.activeSnapshot == null) {
            Spacer(Modifier.height(12.dp))
            PlatinumActionButton(
              text = "Sign In to Arm",
              onClick = onOpenConnect,
              modifier = Modifier.fillMaxWidth(),
              testTag = "auto_connect_cookie_btn",
            )
          } else if (rules.any { it.isEnabled }) {
            Spacer(Modifier.height(12.dp))
            ObsidianSecondaryButton(
              text = "Pause All Armed Rules",
              icon = Icons.Rounded.Pause,
              tint = WarningAmber,
              onClick = { vm.pauseAllAutomations() },
              modifier = Modifier.fillMaxWidth(),
              testTag = "pause_all_auto_btn",
            )
          }
        }
      }
    }

    // Rule Cards
    items(rules, key = { it.id }) { rule ->
      AutomationRuleCard(
        rule = rule,
        connected = uiState.activeSnapshot != null,
        onToggle = { enabled -> vm.toggleAutomationRule(rule, enabled) },
        onRunNow = { vm.runAutomationNow(rule) },
        onSaveConfig = { interval, cfg -> vm.updateAutomationRuleConfig(rule, interval, cfg) },
      )
    }

    // Bio Rotator Presets Manager
    item {
      ObsidianCard {
        SectionHeader(
          title = "Bio Rotator Presets",
          subtitle = "${bioPresets.size} templates saved locally",
          badge = "Rotator",
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ObsidianTextField(
            value = newPresetLabel,
            onValueChange = { newPresetLabel = it },
            label = "Label",
            modifier = Modifier.weight(0.4f),
          )
          ObsidianTextField(
            value = newPresetBody,
            onValueChange = { newPresetBody = it },
            label = "Bio Text",
            modifier = Modifier.weight(0.6f),
          )
        }
        Spacer(Modifier.height(8.dp))
        ObsidianSecondaryButton(
          text = "Add Bio Preset",
          icon = Icons.Rounded.Add,
          enabled = newPresetBody.isNotBlank(),
          onClick = {
            vm.addBioPreset(newPresetLabel, newPresetBody)
            newPresetLabel = ""
            newPresetBody = ""
          },
          modifier = Modifier.fillMaxWidth(),
          testTag = "add_bio_preset_btn",
        )
        if (bioPresets.isNotEmpty()) {
          Spacer(Modifier.height(10.dp))
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            bioPresets.forEach { preset ->
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(ObsidianVoid)
                  .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
                  .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(preset.label, style = MaterialTheme.typography.titleSmall, color = SilverText)
                  Text(preset.content, style = MaterialTheme.typography.bodySmall, color = AshDim, maxLines = 1)
                }
                IconButton(onClick = { vm.deleteBioPreset(preset.id) }) {
                  Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete preset", tint = DangerCrimson, modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }
      }
    }

    // Live Sanitized Console Feed
    item {
      ObsidianCard(
        gradientTop = Color(0xFF0E0E12),
        gradientBottom = ObsidianVoid,
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Rounded.Terminal, null, tint = PlatinumAccent, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Live Console", style = MaterialTheme.typography.titleLarge, color = SilverText)
          }
          if (logs.isNotEmpty()) {
            val clipboard = LocalClipboardManager.current
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              IconButton(
                onClick = {
                  val text = logs.take(50).joinToString("\n") {
                    "${formatShortTime(it.timestamp)} [${it.level}] ${it.message}"
                  }
                  clipboard.setText(AnnotatedString(text))
                },
                modifier = Modifier.testTag("copy_logs_btn"),
              ) {
                Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy console logs", tint = TitaniumMuted, modifier = Modifier.size(18.dp))
              }
              ObsidianSecondaryButton(
                text = "Clear",
                icon = Icons.Rounded.DeleteOutline,
                onClick = { vm.clearLogs() },
                testTag = "clear_logs_btn",
              )
            }
          }
        }
        Spacer(Modifier.height(4.dp))
        Text("Sanitized telemetry — cookies & CSRF tokens are never logged.", style = MaterialTheme.typography.labelSmall, color = AshDim)
        Spacer(Modifier.height(10.dp))

        if (logs.isEmpty()) {
          Text("No activity logged yet. Trigger a lookup, changer, or automation rule.", style = MaterialTheme.typography.labelSmall, color = AshDim)
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            logs.take(35).forEach { entry ->
              val levelColor = when (entry.level) {
                "OK" -> StatusEmerald
                "WARN" -> WarningAmber
                "ERR" -> DangerCrimson
                else -> TitaniumMuted
              }
              Row(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xFF0A0A0D))
                  .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Top,
              ) {
                Text(
                  text = "${formatShortTime(entry.timestamp)} ",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = AshDim,
                )
                Text(
                  text = "[${entry.level}] ",
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = levelColor,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = entry.message,
                  fontFamily = JetBrainsMonoFontFamily,
                  style = MaterialTheme.typography.labelSmall,
                  color = SilverText.copy(alpha = 0.88f),
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AutomationRuleCard(
  rule: AutomationRuleEntity,
  connected: Boolean,
  onToggle: (Boolean) -> Unit,
  onRunNow: () -> Unit,
  onSaveConfig: (intervalSeconds: Int, configText: String) -> Unit,
) {
  var expanded by remember { mutableStateOf(false) }
  var intervalInput by remember(rule.intervalSeconds) { mutableStateOf(rule.intervalSeconds.toString()) }
  var configInput by remember(rule.configText) { mutableStateOf(rule.configText) }

  ObsidianCard(
    borderColor = if (rule.isEnabled) StatusEmerald.copy(alpha = 0.45f) else SteelBorder,
    modifier = Modifier.animateContentSize(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(rule.title, style = MaterialTheme.typography.titleMedium, color = SilverText)
          Spacer(Modifier.width(8.dp))
          StatusPill(
            text = if (rule.isEnabled) "Armed" else "Off",
            tone = if (rule.isEnabled) PillTone.LIVE else PillTone.NEUTRAL,
            withPulse = rule.isEnabled,
          )
        }
        Spacer(Modifier.height(2.dp))
        Text(rule.description, style = MaterialTheme.typography.bodySmall, color = AshDim)
      }
      Spacer(Modifier.width(8.dp))
      Switch(
        checked = rule.isEnabled,
        onCheckedChange = onToggle,
        colors = SwitchDefaults.colors(
          checkedThumbColor = ObsidianVoid,
          checkedTrackColor = StatusEmerald,
          uncheckedThumbColor = TitaniumMuted,
          uncheckedTrackColor = GunmetalSurface,
        ),
        modifier = Modifier.testTag("switch_${rule.id}"),
      )
    }

    Spacer(Modifier.height(10.dp))

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Text(
        text = "Every ${rule.intervalSeconds}s • Runs: ${rule.runCount} • ${rule.lastStatus}",
        style = MaterialTheme.typography.labelSmall,
        color = TitaniumMuted,
        modifier = Modifier.weight(1f),
      )
      Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(
          onClick = { expanded = !expanded },
          modifier = Modifier.testTag("expand_${rule.id}"),
        ) {
          Icon(
            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
            contentDescription = "Configure rule",
            tint = TitaniumMuted,
          )
        }
        ObsidianSecondaryButton(
          text = "Run",
          icon = Icons.Rounded.PlayArrow,
          enabled = connected,
          onClick = onRunNow,
          testTag = "run_${rule.id}",
        )
      }
    }

    AnimatedVisibility(visible = expanded) {
      Column(modifier = Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        ObsidianTextField(
          value = intervalInput,
          onValueChange = { intervalInput = it.filter { ch -> ch.isDigit() } },
          label = "Interval (seconds, min 30)",
          mono = true,
        )
        if (rule.id == RbxForgeViewModel.RULE_AUTO_ACCEPT || rule.id == RbxForgeViewModel.RULE_AUTO_DECLINE) {
          ObsidianTextField(
            value = configInput,
            onValueChange = { configInput = it },
            label = "Username keyword filter (comma-separated, blank = all)",
          )
        }
        PlatinumActionButton(
          text = "Save Rule Settings",
          onClick = {
            val sec = intervalInput.toIntOrNull()?.coerceIn(30, 3600) ?: 60
            onSaveConfig(sec, configInput)
            expanded = false
          },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }
  }
}
