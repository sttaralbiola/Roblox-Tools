package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Cake
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LockReset
import androidx.compose.material.icons.rounded.MarkEmailRead
import androidx.compose.material.icons.rounded.OpenInBrowser
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.model.SocialLinksInfo
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.ObsidianTextField
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.state.MainUiState
import com.example.ui.state.RbxForgeViewModel
import com.example.ui.theme.AshDim
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.SilverText
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber
import com.example.ui.theme.WarningAmberBorder
import com.example.ui.theme.WarningAmberContainer

@Composable
fun ChallengeHintBanner(onOpenAccountSettings: () -> Unit) {
  ObsidianCard(
    contentPadding = PaddingValues(14.dp),
    borderColor = WarningAmberBorder,
    gradientTop = WarningAmberContainer,
    gradientBottom = ObsidianVoid,
  ) {
    Row(verticalAlignment = Alignment.CenterVertically) {
      Icon(Icons.Rounded.WarningAmber, null, tint = WarningAmber, modifier = Modifier.size(20.dp))
      Spacer(Modifier.width(10.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text("Roblox Verification Required", style = MaterialTheme.typography.titleSmall, color = WarningAmber)
        Text(
          "This sensitive change triggered a 2FA/security challenge. Open roblox.com Account Settings to complete it.",
          style = MaterialTheme.typography.bodySmall,
          color = SilverText.copy(alpha = 0.88f),
        )
      }
    }
    Spacer(Modifier.height(10.dp))
    ObsidianSecondaryButton(
      text = "Open roblox.com Account Settings",
      icon = Icons.Rounded.OpenInBrowser,
      onClick = onOpenAccountSettings,
      modifier = Modifier.fillMaxWidth(),
      testTag = "open_account_settings_webview_btn",
    )
  }
}

@Composable
fun BirthdayChangerCard(uiState: MainUiState, vm: RbxForgeViewModel) {
  val current = uiState.currentBirthdate
  var monthText by remember { mutableStateOf("") }
  var dayText by remember { mutableStateOf("") }
  var yearText by remember { mutableStateOf("") }

  LaunchedEffect(current) {
    if (current != null && yearText.isBlank()) {
      monthText = current.birthMonth.toString()
      dayText = current.birthDay.toString()
      yearText = current.birthYear.toString()
    }
  }

  val m = monthText.toIntOrNull()
  val d = dayText.toIntOrNull()
  val y = yearText.toIntOrNull()
  val validDate = m != null && d != null && y != null && m in 1..12 && d in 1..31 && y in 1920..2026
  val is13Plus = validDate && vm.isAgeAtLeast13(m, d, y)

  ObsidianCard(borderColor = WarningAmberBorder) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionHeader("Birthday Changer", "13+ Accounts Only • Password Prompt", modifier = Modifier.weight(1f))
      ObsidianSecondaryButton(
        text = if (uiState.birthdateLoading) "..." else "Load",
        icon = Icons.Rounded.Refresh,
        enabled = !uiState.birthdateLoading,
        onClick = { vm.loadBirthdate() },
        testTag = "load_birthdate_btn",
      )
    }

    Spacer(Modifier.height(10.dp))

    // VERY IMPORTANT NOTICE
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(WarningAmberContainer)
        .border(1.dp, WarningAmberBorder, RoundedCornerShape(12.dp))
        .padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Rounded.WarningAmber, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text("VERY IMPORTANT NOTICE (13+ ONLY)", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
      }
      Text(
        "• Eligible 13+ accounts only. Under-13 accounts cannot bypass Roblox parental age locks.\n• Entering a false birthdate may restrict your account or violate Roblox Terms.\n• Password verification will be requested in the next step.",
        style = MaterialTheme.typography.bodySmall,
        color = SilverText.copy(alpha = 0.9f),
      )
    }

    current?.let {
      Spacer(Modifier.height(8.dp))
      val currLabel = "${it.birthYear}-${it.birthMonth.toString().padStart(2, '0')}-${it.birthDay.toString().padStart(2, '0')}"
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(Icons.Rounded.Cake, null, tint = TitaniumMuted, modifier = Modifier.size(15.dp))
        Text("Current birthdate: $currLabel", style = MaterialTheme.typography.labelSmall, color = TitaniumMuted)
        StatusPill(
          text = if (vm.isAgeAtLeast13(it.birthMonth, it.birthDay, it.birthYear)) "13+" else "<13 Locked",
          tone = if (vm.isAgeAtLeast13(it.birthMonth, it.birthDay, it.birthYear)) PillTone.LIVE else PillTone.ERROR,
        )
      }
    }

    Spacer(Modifier.height(10.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ObsidianTextField(
        value = monthText,
        onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
        label = "MM",
        mono = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(0.28f),
        testTag = "bday_month_input",
      )
      ObsidianTextField(
        value = dayText,
        onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
        label = "DD",
        mono = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(0.28f),
        testTag = "bday_day_input",
      )
      ObsidianTextField(
        value = yearText,
        onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
        label = "YYYY",
        mono = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.weight(0.44f),
        testTag = "bday_year_input",
      )
    }

    AnimatedVisibility(visible = validDate && !is13Plus) {
      Column {
        Spacer(Modifier.height(8.dp))
        Text(
          "Blocked: Birthdate must represent age 13 or older.",
          style = MaterialTheme.typography.bodySmall,
          color = DangerCrimson,
        )
      }
    }

    AnimatedVisibility(visible = uiState.birthdateCooldownSeconds > 0 || uiState.lastBirthdateRateLimited) {
      Column(
        modifier = Modifier
          .padding(top = 10.dp)
          .fillMaxWidth()
          .clip(RoundedCornerShape(12.dp))
          .background(DangerCrimsonContainer)
          .border(1.dp, DangerCrimsonBorder, RoundedCornerShape(12.dp))
          .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Text(
          text = if (uiState.birthdateCooldownSeconds > 0) {
            "HTTP 429 Cooldown: wait ${uiState.birthdateCooldownSeconds}s before retrying."
          } else {
            "Tip: Roblox heavily rate-limits the legacy birthdate API (429)."
          },
          style = MaterialTheme.typography.titleSmall,
          color = DangerCrimson,
        )
        Text(
          text = "Don't spam retries — repeated requests extend the limit. Wait for the cooldown or update safely inside official roblox.com Account Settings below.",
          style = MaterialTheme.typography.bodySmall,
          color = SilverText.copy(alpha = 0.88f),
        )
        ObsidianSecondaryButton(
          text = "Open roblox.com Account Info",
          icon = Icons.Rounded.OpenInBrowser,
          onClick = { vm.openAccountSettingsWebView() },
          modifier = Modifier.fillMaxWidth(),
        )
      }
    }

    Spacer(Modifier.height(10.dp))
    val onCooldown = uiState.birthdateCooldownSeconds > 0
    PlatinumActionButton(
      text = if (onCooldown) "Cooldown (${uiState.birthdateCooldownSeconds}s)" else "Update Birthdate (Password Req.)",
      icon = Icons.Rounded.Cake,
      enabled = is13Plus && !uiState.changerBusy && !onCooldown,
      onClick = { vm.requestUpdateBirthdate(m!!, d!!, y!!) },
      modifier = Modifier.fillMaxWidth(),
      testTag = "submit_birthdate_btn",
    )
  }
}

@Composable
fun SensitiveCredentialsChangersCard(uiState: MainUiState, vm: RbxForgeViewModel) {
  var newUsername by remember { mutableStateOf("") }
  var newEmail by remember { mutableStateOf("") }
  var newPassword by remember { mutableStateOf("") }

  ObsidianCard(borderColor = DangerCrimsonBorder) {
    SectionHeader(
      title = "Username, Email & Password",
      subtitle = "Protected by one-time password confirmation",
      badge = "Sensitive",
    )
    Spacer(Modifier.height(8.dp))
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(10.dp))
        .background(DangerCrimsonContainer)
        .border(1.dp, DangerCrimsonBorder, RoundedCornerShape(10.dp))
        .padding(10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(Icons.Rounded.WarningAmber, null, tint = DangerCrimson, modifier = Modifier.size(16.dp))
      Spacer(Modifier.width(8.dp))
      Text(
        "Important: Passwords are requested only per-action, sent once directly to roblox.com, and never saved.",
        style = MaterialTheme.typography.bodySmall,
        color = SilverText.copy(alpha = 0.9f),
      )
    }

    // Username Changer (1,000 Robux)
    Spacer(Modifier.height(14.dp))
    Text("CHANGE USERNAME (COSTS R$ 1,000)", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      ObsidianTextField(
        value = newUsername,
        onValueChange = { if (it.length <= 20) newUsername = it },
        label = "New Username",
        leadingIcon = { Icon(Icons.Rounded.AlternateEmail, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.weight(1f),
        testTag = "changer_username_input",
      )
      ObsidianSecondaryButton(
        text = "Change",
        tint = WarningAmber,
        borderColor = WarningAmberBorder,
        enabled = newUsername.trim().length in 3..20 && !uiState.changerBusy,
        onClick = { vm.requestChangeUsername(newUsername) },
      )
    }

    // Email Changer
    Spacer(Modifier.height(14.dp))
    Text("UPDATE EMAIL ADDRESS", style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      ObsidianTextField(
        value = newEmail,
        onValueChange = { newEmail = it },
        label = "New Email",
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
        leadingIcon = { Icon(Icons.Rounded.MarkEmailRead, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.weight(1f),
        testTag = "changer_email_input",
      )
      ObsidianSecondaryButton(
        text = "Update",
        enabled = newEmail.contains("@") && !uiState.changerBusy,
        onClick = { vm.requestUpdateEmail(newEmail) },
      )
    }

    // Password Changer
    Spacer(Modifier.height(14.dp))
    Text("CHANGE ACCOUNT PASSWORD", style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(6.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      ObsidianTextField(
        value = newPassword,
        onValueChange = { newPassword = it },
        label = "New Password (8+ chars)",
        visualTransformation = PasswordVisualTransformation(),
        leadingIcon = { Icon(Icons.Rounded.LockReset, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.weight(1f),
        testTag = "changer_new_password_input",
      )
      ObsidianSecondaryButton(
        text = "Change",
        tint = DangerCrimson,
        borderColor = DangerCrimsonBorder,
        enabled = newPassword.length >= 8 && !uiState.changerBusy,
        onClick = {
          val pendingNew = newPassword
          newPassword = ""
          vm.requestChangePassword(pendingNew)
        },
      )
    }
  }
}

@Composable
fun SocialAndChatPrivacyCard(uiState: MainUiState, vm: RbxForgeViewModel) {
  val loaded = uiState.socialLinks
  var youtube by remember(loaded) { mutableStateOf(loaded?.youtube.orEmpty()) }
  var twitter by remember(loaded) { mutableStateOf(loaded?.twitter.orEmpty()) }
  var twitch by remember(loaded) { mutableStateOf(loaded?.twitch.orEmpty()) }
  var guilded by remember(loaded) { mutableStateOf(loaded?.guilded.orEmpty()) }

  ObsidianCard {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically,
    ) {
      SectionHeader("Social Links & Chat Privacy", "Profile promotion channels & chat controls", modifier = Modifier.weight(1f))
      ObsidianSecondaryButton(
        text = "Load",
        icon = Icons.Rounded.Link,
        onClick = { vm.loadSocialLinks() },
      )
    }
    Spacer(Modifier.height(10.dp))
    ObsidianTextField(value = youtube, onValueChange = { youtube = it }, label = "YouTube Channel / URL")
    Spacer(Modifier.height(8.dp))
    ObsidianTextField(value = twitter, onValueChange = { twitter = it }, label = "X / Twitter Handle")
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ObsidianTextField(value = twitch, onValueChange = { twitch = it }, label = "Twitch", modifier = Modifier.weight(1f))
      ObsidianTextField(value = guilded, onValueChange = { guilded = it }, label = "Guilded", modifier = Modifier.weight(1f))
    }
    Spacer(Modifier.height(10.dp))
    PlatinumActionButton(
      text = "Save Social Links",
      enabled = !uiState.changerBusy,
      onClick = {
        vm.updateSocialLinks(
          SocialLinksInfo(
            youtube = youtube,
            twitter = twitter,
            twitch = twitch,
            guilded = guilded,
          )
        )
      },
      modifier = Modifier.fillMaxWidth(),
    )

    Spacer(Modifier.height(14.dp))
    Text("Private Messages Privacy", style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("AllUsers" to "Everyone", "Friends" to "Friends", "NoOne" to "Nobody").forEach { (code, label) ->
        ObsidianSecondaryButton(label, enabled = !uiState.changerBusy, onClick = { vm.updateMessagePrivacy(code) })
      }
    }

    Spacer(Modifier.height(10.dp))
    Text("App Chat Privacy", style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(6.dp))
    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      listOf("AllUsers" to "Everyone", "Friends" to "Friends", "NoOne" to "Off").forEach { (code, label) ->
        ObsidianSecondaryButton(label, enabled = !uiState.changerBusy, onClick = { vm.updateAppChatPrivacy(code) })
      }
    }

    Spacer(Modifier.height(10.dp))
    ObsidianSecondaryButton(
      text = "Open Official Account Settings",
      icon = Icons.Rounded.OpenInBrowser,
      tint = StatusEmerald,
      onClick = { vm.openAccountSettingsWebView() },
      modifier = Modifier.fillMaxWidth(),
    )
  }
}
