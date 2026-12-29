package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.ObsidianTextField
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.state.RbxForgeViewModel
import com.example.ui.theme.AshDim
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlatinumAccent
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber

@Composable
fun ChangersScreen(
  uiState: MainUiState,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
  ) {
    Spacer(Modifier.height(12.dp))
    Text(
      text = "Changers",
      style = MaterialTheme.typography.headlineMedium,
      color = SilverText,
    )
    Text(
      text = "Birthday (13+), username, email, password, privacy & avatar controls",
      style = MaterialTheme.typography.bodySmall,
      color = AshDim,
    )
    Spacer(Modifier.height(12.dp))

    if (uiState.activeSnapshot == null) {
      CookieRequiredEmptyCard(
        title = "Changers Locked",
        body = "Sign in via roblox.com inside the app to access Birthday Changer (13+ only), Username/Email/Password prompts, social links, privacy, bio, and avatar controls.",
        onConnect = onOpenConnect,
      )
      return@Column
    }

    val snap = uiState.activeSnapshot
    var bioText by remember(snap.userId) { mutableStateOf(snap.description) }
    var presetLabel by remember { mutableStateOf("") }
    var displayNameText by remember(snap.userId) { mutableStateOf(snap.displayName) }

    LaunchedEffect(snap.description) {
      if (bioText.isEmpty() && snap.description.isNotEmpty()) {
        bioText = snap.description
      }
    }

    LazyColumn(
      contentPadding = PaddingValues(bottom = 112.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      if (uiState.lastChallengeHint) {
        item {
          ChallengeHintBanner(onOpenAccountSettings = { vm.openAccountSettingsWebView() })
        }
      }

      // Birthday Changer (13+ Only + Important Notice)
      item {
        StaggeredEntrance(delayMillis = 10) {
          BirthdayChangerCard(uiState = uiState, vm = vm)
        }
      }

      // Username / Email / Password (Password Confirmation Required)
      item {
        SensitiveCredentialsChangersCard(uiState = uiState, vm = vm)
      }

      // Social Links & Chat/Message Privacy
      item {
        SocialAndChatPrivacyCard(uiState = uiState, vm = vm)
      }

      // Bio / Description Changer
      item {
        StaggeredEntrance(delayMillis = 20) {
          ObsidianCard {
            SectionHeader(
              title = "Bio / Description Changer",
              subtitle = "Update live profile bio (${bioText.length}/1000 chars)",
              badge = "Live API",
            )
            Spacer(Modifier.height(12.dp))
            ObsidianTextField(
              value = bioText,
              onValueChange = { if (it.length <= 1000) bioText = it },
              label = "Profile Description",
              singleLine = false,
              minLines = 3,
              maxLines = 5,
              leadingIcon = { Icon(Icons.Rounded.EditNote, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
              testTag = "changer_bio_input",
            )
            Spacer(Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              val templates = listOf(
                "Minimal" to "less talk, more builds.",
                "Status" to "active • trading & studio",
                "Clear Bio" to "",
              )
              templates.forEach { (label, body) ->
                Box(
                  modifier = Modifier
                    .height(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(SlateElevated)
                    .border(1.dp, SteelBorder, RoundedCornerShape(10.dp))
                    .clickable { bioText = body }
                    .padding(horizontal = 12.dp),
                  contentAlignment = Alignment.Center,
                ) {
                  Text(label, style = MaterialTheme.typography.labelSmall, color = TitaniumMuted)
                }
              }
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              PlatinumActionButton(
                text = "Apply Bio",
                loading = uiState.changerBusy,
                onClick = { vm.updateBio(bioText) },
                modifier = Modifier.weight(1f),
                testTag = "apply_bio_btn",
              )
              ObsidianSecondaryButton(
                text = "Save Preset",
                icon = Icons.Rounded.BookmarkAdd,
                enabled = bioText.isNotBlank(),
                onClick = {
                  vm.addBioPreset(presetLabel.ifBlank { "Bio #${(bioText.hashCode() and 0xFF)}" }, bioText)
                  presetLabel = ""
                },
                testTag = "save_bio_preset_btn",
              )
            }
          }
        }
      }

      // Display Name Changer
      item {
        StaggeredEntrance(delayMillis = 50) {
          ObsidianCard {
            SectionHeader(
              title = "Display Name Changer",
              subtitle = "Current: ${snap.displayName} • 7-day Roblox cooldown applies",
            )
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(ObsidianVoid)
                .border(1.dp, WarningAmber.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                .padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              StatusPill("7d Cooldown", PillTone.WARN)
              Spacer(Modifier.width(8.dp))
              Text(
                "3–20 characters. Letters, numbers & underscore only.",
                style = MaterialTheme.typography.bodySmall,
                color = TitaniumMuted,
              )
            }
            Spacer(Modifier.height(10.dp))
            ObsidianTextField(
              value = displayNameText,
              onValueChange = { if (it.length <= 20) displayNameText = it },
              label = "New Display Name",
              leadingIcon = { Icon(Icons.Rounded.Badge, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
              testTag = "changer_display_name_input",
            )
            Spacer(Modifier.height(10.dp))
            PlatinumActionButton(
              text = "Change Display Name",
              loading = uiState.changerBusy,
              enabled = displayNameText.trim().length in 3..20,
              onClick = { vm.updateDisplayName(displayNameText) },
              modifier = Modifier.fillMaxWidth(),
              testTag = "apply_display_name_btn",
            )
          }
        }
      }

      // Gender & Privacy Changers
      item {
        StaggeredEntrance(delayMillis = 80) {
          ObsidianCard {
            SectionHeader("Account & Privacy Changers", "Instant accountsettings & gender API toggles")
            Spacer(Modifier.height(12.dp))
            Text("Profile Gender", style = MaterialTheme.typography.labelSmall, color = AshDim)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ObsidianSecondaryButton("Male", { vm.updateGender(2) }, Modifier.weight(1f), enabled = !uiState.changerBusy)
              ObsidianSecondaryButton("Female", { vm.updateGender(3) }, Modifier.weight(1f), enabled = !uiState.changerBusy)
              ObsidianSecondaryButton("Hidden", { vm.updateGender(1) }, Modifier.weight(1f), enabled = !uiState.changerBusy)
            }

            Spacer(Modifier.height(14.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(Icons.Rounded.PrivacyTip, null, tint = TitaniumMuted, modifier = Modifier.size(15.dp))
              Spacer(Modifier.width(6.dp))
              Text("Inventory Visibility", style = MaterialTheme.typography.labelSmall, color = AshDim)
            }
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("AllUsers" to "Everyone", "Friends" to "Friends", "NoOne" to "Private").forEach { (code, label) ->
                ObsidianSecondaryButton(
                  text = label,
                  enabled = !uiState.changerBusy,
                  onClick = { vm.updateInventoryPrivacy(code) },
                )
              }
            }

            Spacer(Modifier.height(14.dp))
            Text("Trade Requests Privacy", style = MaterialTheme.typography.labelSmall, color = AshDim)
            Spacer(Modifier.height(6.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              listOf("All" to "All", "Friends" to "Friends", "NoOne" to "Off").forEach { (code, label) ->
                ObsidianSecondaryButton(
                  text = label,
                  enabled = !uiState.changerBusy,
                  onClick = { vm.updateTradePrivacy(code) },
                )
              }
            }
          }
        }
      }

      // Avatar Rig & Scale Presets + Custom Sliders
      item {
        var heightVal by remember { mutableFloatStateOf(1.0f) }
        var widthVal by remember { mutableFloatStateOf(1.0f) }
        var headVal by remember { mutableFloatStateOf(1.0f) }
        var propVal by remember { mutableFloatStateOf(0.0f) }
        var bodyVal by remember { mutableFloatStateOf(0.0f) }

        StaggeredEntrance(delayMillis = 100) {
          ObsidianCard {
            SectionHeader("Avatar Rig & Scale Tuner", "Switch R6/R15, presets, or fine-tune sliders")
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              PlatinumActionButton(
                text = "Set R6 Rig",
                icon = Icons.Rounded.AccessibilityNew,
                enabled = !uiState.changerBusy,
                onClick = { vm.switchAvatarType("R6") },
                modifier = Modifier.weight(1f),
                testTag = "set_r6_btn",
              )
              ObsidianSecondaryButton(
                text = "Set R15 Rig",
                icon = Icons.Rounded.AccessibilityNew,
                enabled = !uiState.changerBusy,
                onClick = { vm.switchAvatarType("R15") },
                modifier = Modifier.weight(1f),
                testTag = "set_r15_btn",
              )
            }
            Spacer(Modifier.height(12.dp))
            Text("Scale Presets (R15)", style = MaterialTheme.typography.labelSmall, color = AshDim)
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ObsidianSecondaryButton(
                text = "Classic",
                enabled = !uiState.changerBusy,
                onClick = { vm.applyScalePreset("Classic", 1.0, 1.0, 1.0, 1.0, 0.0, 0.0) },
                modifier = Modifier.weight(1f),
              )
              ObsidianSecondaryButton(
                text = "Mini",
                enabled = !uiState.changerBusy,
                onClick = { vm.applyScalePreset("Mini", 0.9, 0.7, 0.95, 0.8, 0.0, 0.0) },
                modifier = Modifier.weight(1f),
              )
              ObsidianSecondaryButton(
                text = "Tall",
                enabled = !uiState.changerBusy,
                onClick = { vm.applyScalePreset("Tall", 1.05, 0.95, 1.0, 1.0, 1.0, 0.8) },
                modifier = Modifier.weight(1f),
              )
            }
            Spacer(Modifier.height(14.dp))
            ScaleSliderRow("Height", heightVal, 0.9f..1.05f) { heightVal = it }
            ScaleSliderRow("Width", widthVal, 0.7f..1.0f) { widthVal = it }
            ScaleSliderRow("Head", headVal, 0.95f..1.0f) { headVal = it }
            ScaleSliderRow("Proportions", propVal, 0.0f..1.0f) { propVal = it }
            ScaleSliderRow("Body Type", bodyVal, 0.0f..1.0f) { bodyVal = it }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              PlatinumActionButton(
                text = "Apply Custom Scales",
                enabled = !uiState.changerBusy,
                onClick = {
                  vm.applyScalePreset(
                    "Custom",
                    heightVal.toDouble(),
                    widthVal.toDouble(),
                    headVal.toDouble(),
                    widthVal.toDouble(),
                    propVal.toDouble(),
                    bodyVal.toDouble(),
                  )
                },
                modifier = Modifier.weight(1f),
              )
              ObsidianSecondaryButton(
                text = "Redraw",
                icon = Icons.Rounded.Refresh,
                enabled = !uiState.changerBusy,
                onClick = { vm.redrawAvatarThumbnail() },
                testTag = "redraw_avatar_btn",
              )
            }
          }
        }
      }

      // Currently Wearing Asset IDs Inspector
      item {
        ObsidianCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SectionHeader("Currently Wearing", "${uiState.wearingAssetIds.size} equipped items", modifier = Modifier.weight(1f))
            ObsidianSecondaryButton(
              text = if (uiState.wearingLoading) "..." else "Scan",
              icon = Icons.Rounded.Inventory2,
              enabled = !uiState.wearingLoading,
              onClick = { vm.loadCurrentlyWearing() },
              testTag = "load_wearing_btn",
            )
          }
          if (uiState.wearingAssetIds.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
              uiState.wearingAssetIds.forEach { assetId ->
                StatusPill("#$assetId", PillTone.NEUTRAL)
              }
            }
          }
        }
      }

      // Saved Outfits Wardrobe Switcher
      item {
        ObsidianCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            SectionHeader("Wardrobe Outfits", "${uiState.outfits.size} loaded", modifier = Modifier.weight(1f))
            ObsidianSecondaryButton(
              text = if (uiState.outfitsLoading) "..." else "Load",
              icon = Icons.Rounded.Refresh,
              enabled = !uiState.outfitsLoading,
              onClick = { vm.loadOutfits() },
              testTag = "load_outfits_btn",
            )
          }
          uiState.outfitsError?.let {
            Spacer(Modifier.height(8.dp))
            Text(it, style = MaterialTheme.typography.bodySmall, color = com.example.ui.theme.DangerCrimson)
          }
          if (uiState.outfits.isEmpty() && !uiState.outfitsLoading) {
            Spacer(Modifier.height(8.dp))
            Text("Tap Load to pull your saved Roblox outfits for one-tap swapping.", style = MaterialTheme.typography.bodySmall, color = AshDim)
          } else {
            Spacer(Modifier.height(12.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              uiState.outfits.forEach { outfit ->
                Column(
                  modifier = Modifier
                    .width(120.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(ObsidianVoid)
                    .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
                    .clickable(enabled = !uiState.changerBusy) { vm.wearOutfit(outfit) }
                    .padding(8.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                  Box(
                    modifier = Modifier
                      .size(92.dp)
                      .clip(RoundedCornerShape(10.dp))
                      .background(GraphiteCard),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (outfit.thumbnailUrl.isNotBlank()) {
                      AsyncImage(
                        model = outfit.thumbnailUrl,
                        contentDescription = outfit.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                    } else {
                      Icon(Icons.Rounded.Checkroom, null, tint = AshDim)
                    }
                  }
                  Spacer(Modifier.height(6.dp))
                  Text(
                    outfit.name,
                    style = MaterialTheme.typography.labelSmall,
                    color = SilverText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Spacer(Modifier.height(2.dp))
                  Text("Tap to Wear", style = MaterialTheme.typography.labelSmall, color = PlatinumAccent.copy(alpha = 0.7f))
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun ScaleSliderRow(
  label: String,
  value: Float,
  range: ClosedFloatingPointRange<Float>,
  onValueChange: (Float) -> Unit,
) {
  Column(modifier = Modifier.fillMaxWidth()) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Text(label, style = MaterialTheme.typography.labelSmall, color = AshDim)
      Text(String.format(java.util.Locale.US, "%.2f", value), style = MaterialTheme.typography.labelSmall, color = SilverText)
    }
    Slider(
      value = value,
      onValueChange = onValueChange,
      valueRange = range,
      colors = SliderDefaults.colors(
        thumbColor = PlatinumAccent,
        activeTrackColor = PlatinumAccent,
        inactiveTrackColor = SlateElevated,
      ),
    )
  }
}
