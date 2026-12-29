package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.SavedAccountEntity
import com.example.ui.components.MetricTile
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.ObsidianShimmerBanner
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.PulseDot
import com.example.ui.components.SectionHeader
import com.example.ui.components.StaggeredEntrance
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatIsoDate
import com.example.ui.components.formatShortTime
import com.example.ui.state.AppTab
import com.example.ui.state.MainUiState
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.ChromeHighlight
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.GraphiteCard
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
fun VaultScreen(
  uiState: MainUiState,
  savedAccounts: List<SavedAccountEntity>,
  onOpenConnect: () -> Unit,
  onOpenWarning: () -> Unit,
  onRefresh: () -> Unit,
  onSwitchAccount: (SavedAccountEntity) -> Unit,
  onRemoveAccount: (Long, String) -> Unit,
  onPanicWipe: () -> Unit,
  onNavigateTab: (AppTab) -> Unit,
  modifier: Modifier = Modifier,
) {
  var confirmWipe by remember { mutableStateOf(false) }
  val heroPreview = if (LocalInspectionMode.current) {
    painterResource(R.drawable.img_vault_hero)
  } else null

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
    contentPadding = PaddingValues(top = 12.dp, bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // Top Header
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = "RbxForge",
              style = MaterialTheme.typography.headlineMedium,
              color = SilverText,
            )
            Spacer(Modifier.width(8.dp))
            StatusPill(
              text = if (uiState.activeSnapshot != null) "Online" else "Locked",
              tone = if (uiState.activeSnapshot != null) PillTone.LIVE else PillTone.NEUTRAL,
              withPulse = uiState.activeSnapshot != null,
            )
          }
          Text(
            text = "Obsidian monochrome Roblox utility vault",
            style = MaterialTheme.typography.bodySmall,
            color = AshDim,
          )
        }
        Row {
          IconButton(
            onClick = onOpenWarning,
            modifier = Modifier.testTag("vault_warning_icon_btn"),
          ) {
            Icon(
              Icons.Rounded.WarningAmber,
              contentDescription = stringResource(R.string.cd_warning_info),
              tint = WarningAmber,
              modifier = Modifier.size(22.dp),
            )
          }
          if (uiState.activeSnapshot != null) {
            IconButton(
              onClick = onRefresh,
              enabled = !uiState.isRefreshing,
              modifier = Modifier.testTag("vault_refresh_btn"),
            ) {
              if (uiState.isRefreshing) {
                CircularProgressIndicator(
                  modifier = Modifier.size(18.dp),
                  strokeWidth = 2.dp,
                  color = PlatinumAccent,
                )
              } else {
                Icon(
                  Icons.Rounded.Refresh,
                  contentDescription = stringResource(R.string.cd_refresh),
                  tint = SilverText,
                  modifier = Modifier.size(22.dp),
                )
              }
            }
          }
        }
      }
    }

    // Hero Card (Animated between Connected / Locked)
    item {
      StaggeredEntrance(delayMillis = 30) {
        ObsidianShimmerBanner {
          AsyncImage(
            model = R.drawable.img_vault_hero,
            contentDescription = stringResource(R.string.cd_vault_hero),
            placeholder = heroPreview,
            error = heroPreview,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
          )
          Box(
            modifier = Modifier
              .matchParentSize()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    ObsidianVoid.copy(alpha = 0.45f),
                    ObsidianVoid.copy(alpha = 0.88f),
                    ObsidianVoid.copy(alpha = 0.96f),
                  )
                )
              )
          )

          AnimatedContent(
            targetState = uiState.activeSnapshot,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "hero_state",
          ) { snap ->
            if (snap == null) {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(20.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  StatusPill(text = "AES-256-GCM Local Vault", tone = PillTone.PLATINUM)
                  Icon(
                    Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = TitaniumMuted,
                    modifier = Modifier.size(20.dp),
                  )
                }
                Spacer(Modifier.height(18.dp))
                Text(
                  text = "Sign In via roblox.com",
                  style = MaterialTheme.typography.headlineMedium,
                  color = SilverText,
                )
                Spacer(Modifier.height(6.dp))
                Text(
                  text = "Sign in directly on official roblox.com inside the app to unlock live Robux balance, birthday/account changers, bulk cleaners, and automations — no manual cookie copying needed.",
                  style = MaterialTheme.typography.bodyMedium,
                  color = TitaniumMuted,
                )
                Spacer(Modifier.height(18.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                  PlatinumActionButton(
                    text = "Sign In on roblox.com",
                    icon = Icons.Rounded.Key,
                    onClick = onOpenConnect,
                    modifier = Modifier.weight(1f),
                    testTag = "hero_connect_cookie_button",
                  )
                  ObsidianSecondaryButton(
                    text = "Public Tools",
                    icon = Icons.Rounded.Build,
                    onClick = { onNavigateTab(AppTab.TOOLS) },
                    containerColor = Color(0xCC1C1C22),
                    testTag = "hero_public_tools_button",
                  )
                }
              }
            } else {
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .padding(18.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Box(
                    modifier = Modifier
                      .size(62.dp)
                      .clip(RoundedCornerShape(18.dp))
                      .background(SlateElevated)
                      .border(1.dp, ChromeHighlight, RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center,
                  ) {
                    if (snap.avatarUrl.isNotBlank()) {
                      AsyncImage(
                        model = snap.avatarUrl,
                        contentDescription = stringResource(R.string.cd_avatar_headshot),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                      )
                    } else {
                      Icon(
                        Icons.Rounded.AccountCircle,
                        contentDescription = stringResource(R.string.cd_avatar_headshot),
                        tint = TitaniumMuted,
                        modifier = Modifier.size(34.dp),
                      )
                    }
                  }
                  Spacer(Modifier.width(12.dp))
                  Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Text(
                        text = snap.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = SilverText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                      )
                      if (snap.hasVerifiedBadge) {
                        Spacer(Modifier.width(5.dp))
                        Icon(
                          Icons.Rounded.Verified,
                          contentDescription = "Verified badge",
                          tint = PlatinumAccent,
                          modifier = Modifier.size(16.dp),
                        )
                      }
                    }
                    Text(
                      text = "@${snap.username} • ID ${snap.userId}",
                      style = MaterialTheme.typography.labelSmall,
                      color = TitaniumMuted,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(Modifier.height(5.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                      StatusPill(
                        text = snap.presenceStatus,
                        tone = if (snap.presenceStatus == "Offline") PillTone.NEUTRAL else PillTone.LIVE,
                        withPulse = snap.presenceStatus != "Offline",
                      )
                      if (snap.isPremium) {
                        StatusPill(text = "Premium", tone = PillTone.PLATINUM)
                      }
                      if (snap.isBanned) {
                        StatusPill(text = "Banned", tone = PillTone.ERROR)
                      }
                    }
                  }
                }

                Spacer(Modifier.height(16.dp))

                // Robux Highlight Row
                Row(
                  modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xB80E0E12))
                    .border(1.dp, SteelBorder, RoundedCornerShape(16.dp))
                    .padding(14.dp),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Column {
                    Text(
                      text = "ROBUX BALANCE",
                      style = MaterialTheme.typography.labelSmall,
                      color = AshDim,
                    )
                    Text(
                      text = "R$ ${formatCompactNumber(snap.robuxBalance)}",
                      style = MaterialTheme.typography.displaySmall,
                      color = SilverText,
                    )
                  }
                  Column(horizontalAlignment = Alignment.End) {
                    Text(
                      text = "Pending: R$ ${formatCompactNumber(snap.pendingRobux)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = WarningAmber,
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                      text = "30d In: +${formatCompactNumber(snap.incomingRobuxMonth)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = StatusEmerald,
                    )
                    Text(
                      text = "30d Out: -${formatCompactNumber(snap.outgoingRobuxMonth)}",
                      style = MaterialTheme.typography.labelSmall,
                      color = TitaniumMuted,
                    )
                  }
                }

                Spacer(Modifier.height(10.dp))

                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text = "${if (uiState.isPersistedSession) "Encrypted" else "RAM-only"} • ${uiState.activeMaskedCookie ?: "••••"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = AshDim,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                  )
                  Spacer(Modifier.width(8.dp))
                  Text(
                    text = "Joined ${formatIsoDate(snap.createdIso)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TitaniumMuted,
                  )
                }

                if (snap.emailVerified != null) {
                  Spacer(Modifier.height(4.dp))
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Rounded.MailOutline,
                      contentDescription = null,
                      tint = if (snap.emailVerified) StatusEmerald else WarningAmber,
                      modifier = Modifier.size(13.dp),
                    )
                    Spacer(Modifier.width(5.dp))
                    Text(
                      text = "Email: ${if (snap.emailVerified) "Verified" else "Unverified"} ${snap.maskedEmail?.let { "($it)" } ?: ""}",
                      style = MaterialTheme.typography.labelSmall,
                      color = AshDim,
                      maxLines = 1,
                      overflow = TextOverflow.Ellipsis,
                    )
                  }
                }
              }
            }
          }
        }
      }
    }

    // Security Warning Banner
    item {
      StaggeredEntrance(delayMillis = 70) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(WarningAmberContainer)
            .border(1.dp, WarningAmberBorder, RoundedCornerShape(16.dp))
            .clickable { onOpenWarning() }
            .padding(14.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier.size(20.dp),
          )
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Session & Password Safety Notice",
              style = MaterialTheme.typography.titleSmall,
              color = WarningAmber,
            )
            Text(
              text = "Sign in only on official roblox.com. Passwords for sensitive changes (13+ birthday, email, username) are never stored.",
              style = MaterialTheme.typography.bodySmall,
              color = SilverText.copy(alpha = 0.8f),
            )
          }
          Icon(
            Icons.AutoMirrored.Rounded.ArrowForward,
            contentDescription = null,
            tint = WarningAmber,
            modifier = Modifier.size(18.dp),
          )
        }
      }
    }

    // Account Stats Grid (when connected)
    uiState.activeSnapshot?.let { snap ->
      item {
        StaggeredEntrance(delayMillis = 100) {
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              MetricTile(
                label = "Friends",
                value = formatCompactNumber(snap.friendsCount.toLong()),
                icon = Icons.Rounded.People,
                modifier = Modifier.weight(1f),
              )
              MetricTile(
                label = "Followers",
                value = formatCompactNumber(snap.followersCount.toLong()),
                icon = Icons.Rounded.PersonAdd,
                modifier = Modifier.weight(1f),
              )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              MetricTile(
                label = "Groups",
                value = snap.groupCount.toString(),
                icon = Icons.Rounded.Groups,
                modifier = Modifier.weight(1f),
              )
              MetricTile(
                label = "Pending Req.",
                value = snap.friendRequestCount.toString(),
                icon = Icons.Rounded.MailOutline,
                accent = if (snap.friendRequestCount > 0) WarningAmber else SilverText,
                modifier = Modifier.weight(1f),
              )
            }
          }
        }
      }
    }

    // Quick Suite Shortcuts
    item {
      StaggeredEntrance(delayMillis = 120) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          SectionHeader(
            title = "Command Modules",
            subtitle = "Jump straight into any Roblox utility suite",
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickModuleTile(
              title = "Changers",
              subtitle = "Bio, Name, Rig",
              icon = Icons.Rounded.Tune,
              onClick = { onNavigateTab(AppTab.CHANGERS) },
              modifier = Modifier.weight(1f),
              testTag = "quick_changers_tile",
            )
            QuickModuleTile(
              title = "Automations",
              subtitle = if (uiState.engineActive) "${uiState.activeAutomationCount} Armed" else "Standby",
              icon = Icons.Rounded.AutoAwesome,
              badgeLive = uiState.engineActive,
              onClick = { onNavigateTab(AppTab.AUTO) },
              modifier = Modifier.weight(1f),
              testTag = "quick_auto_tile",
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickModuleTile(
              title = "Lookup & Utils",
              subtitle = "Users, Games, Tax",
              icon = Icons.Rounded.Build,
              onClick = { onNavigateTab(AppTab.TOOLS) },
              modifier = Modifier.weight(1f),
              testTag = "quick_tools_tile",
            )
            QuickModuleTile(
              title = "Safety Center",
              subtitle = "Audit & Logout",
              icon = Icons.Rounded.Shield,
              onClick = { onNavigateTab(AppTab.SAFETY) },
              modifier = Modifier.weight(1f),
              testTag = "quick_safety_tile",
            )
          }
        }
      }
    }

    // Multi-Account Vault List
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        SectionHeader(
          title = "Local Account Vault",
          subtitle = "Switch between locally encrypted Roblox sessions",
          modifier = Modifier.weight(1f),
        )
        ObsidianSecondaryButton(
          text = "Add",
          icon = Icons.Rounded.Add,
          onClick = onOpenConnect,
          testTag = "vault_add_account_btn",
        )
      }
    }

    if (savedAccounts.isEmpty()) {
      item {
        ObsidianCard(modifier = Modifier.fillMaxWidth()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
          ) {
            Icon(
              Icons.Rounded.Lock,
              contentDescription = null,
              tint = AshDim,
              modifier = Modifier.size(30.dp),
            )
            Spacer(Modifier.height(8.dp))
            Text(
              text = "No Roblox sessions saved locally",
              style = MaterialTheme.typography.titleMedium,
              color = SilverText,
            )
            Spacer(Modifier.height(4.dp))
            Text(
              text = "Sign in via roblox.com when you're ready to use Changers or Automations.",
              style = MaterialTheme.typography.bodySmall,
              color = AshDim,
            )
          }
        }
      }
    } else {
      items(savedAccounts, key = { it.userId }) { acc ->
        val isActive = uiState.activeSnapshot?.userId == acc.userId
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isActive) SlateElevated else GraphiteCard)
            .border(
              1.dp,
              if (isActive) PlatinumAccent.copy(alpha = 0.6f) else SteelBorder,
              RoundedCornerShape(16.dp),
            )
            .clickable { onSwitchAccount(acc) }
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier
              .size(44.dp)
              .clip(CircleShape)
              .background(CarbonBase)
              .border(1.dp, SteelBorder, CircleShape),
            contentAlignment = Alignment.Center,
          ) {
            if (acc.avatarUrl.isNotBlank()) {
              AsyncImage(
                model = acc.avatarUrl,
                contentDescription = stringResource(R.string.cd_avatar_headshot),
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
              )
            } else {
              Icon(Icons.Rounded.AccountCircle, contentDescription = null, tint = AshDim)
            }
          }
          Spacer(Modifier.width(12.dp))
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(
                text = acc.displayName,
                style = MaterialTheme.typography.titleSmall,
                color = SilverText,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
              if (isActive) {
                Spacer(Modifier.width(6.dp))
                PulseDot(color = StatusEmerald, size = 5.dp)
              }
            }
            Text(
              text = "@${acc.username} • R$ ${formatCompactNumber(acc.lastRobux)}",
              style = MaterialTheme.typography.labelSmall,
              color = TitaniumMuted,
              maxLines = 1,
            )
            Text(
              text = "${if (acc.persistedEncrypted) "Encrypted" else "RAM-only"} • Synced ${formatShortTime(acc.lastVerifiedAt)}",
              style = MaterialTheme.typography.labelSmall,
              color = AshDim,
            )
          }
          IconButton(
            onClick = { onRemoveAccount(acc.userId, acc.username) },
            modifier = Modifier.testTag("remove_acc_${acc.userId}"),
          ) {
            Icon(
              Icons.Rounded.DeleteOutline,
              contentDescription = stringResource(R.string.cd_remove_account),
              tint = DangerCrimson,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }

    // Panic Wipe Trigger
    if (savedAccounts.isNotEmpty() || uiState.activeSnapshot != null) {
      item {
        Spacer(Modifier.height(4.dp))
        ObsidianSecondaryButton(
          text = stringResource(R.string.action_clear_vault),
          icon = Icons.Rounded.DeleteOutline,
          onClick = { confirmWipe = true },
          tint = DangerCrimson,
          borderColor = DangerCrimsonBorder,
          containerColor = DangerCrimsonContainer,
          modifier = Modifier.fillMaxWidth(),
          testTag = "vault_panic_wipe_btn",
        )
      }
    }
  }

  if (confirmWipe) {
    AlertDialog(
      onDismissRequest = { confirmWipe = false },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Panic Wipe Local Vault?") },
      text = {
        Text("This permanently erases all encrypted cookies, cached account profiles, and automation logs from this device and pauses all automations. Your Roblox account stays untouched.")
      },
      confirmButton = {
        TextButton(
          onClick = {
            confirmWipe = false
            onPanicWipe()
          },
          modifier = Modifier.testTag("confirm_panic_wipe_btn"),
        ) {
          Text("Wipe Everything", color = DangerCrimson, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmWipe = false }) {
          Text("Cancel", color = TitaniumMuted)
        }
      },
    )
  }
}

@Composable
private fun QuickModuleTile(
  title: String,
  subtitle: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
  badgeLive: Boolean = false,
  testTag: String? = null,
) {
  Row(
    modifier = modifier
      .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
      .clip(RoundedCornerShape(16.dp))
      .background(GraphiteCard)
      .border(BorderStroke(1.dp, SteelBorder), RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .padding(14.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    Box(
      modifier = Modifier
        .size(38.dp)
        .clip(RoundedCornerShape(12.dp))
        .background(SlateElevated)
        .border(1.dp, SteelBorder, RoundedCornerShape(12.dp)),
      contentAlignment = Alignment.Center,
    ) {
      Icon(icon, contentDescription = null, tint = PlatinumAccent, modifier = Modifier.size(19.dp))
    }
    Spacer(Modifier.width(10.dp))
    Column(modifier = Modifier.weight(1f)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = SilverText,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        if (badgeLive) {
          Spacer(Modifier.width(5.dp))
          PulseDot(color = StatusEmerald, size = 4.dp)
        }
      }
      Text(
        text = subtitle,
        style = MaterialTheme.typography.labelSmall,
        color = AshDim,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
