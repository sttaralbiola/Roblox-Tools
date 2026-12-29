package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sell
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.components.ObsidianCard
import com.example.ui.components.ObsidianSecondaryButton
import com.example.ui.components.ObsidianTextField
import com.example.ui.components.PillTone
import com.example.ui.components.PlatinumActionButton
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.formatCompactNumber
import com.example.ui.components.formatIsoDate
import com.example.ui.state.MainUiState
import com.example.ui.state.RbxForgeViewModel
import com.example.ui.theme.AshDim
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.GunmetalSurface
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.PlatinumAccent
import com.example.ui.theme.SilverText
import com.example.ui.theme.SlateElevated
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.SteelBorder
import com.example.ui.theme.TitaniumMuted
import com.example.ui.theme.WarningAmber
import java.util.Locale
import kotlin.math.floor

@Composable
fun UserHistoryAndBadgesExtra(userId: Long, previousUsernames: List<String>, uiState: MainUiState, vm: RbxForgeViewModel) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (previousUsernames.isNotEmpty()) {
      Text("Past Usernames (${previousUsernames.size})", style = MaterialTheme.typography.labelSmall, color = AshDim)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        previousUsernames.forEach { old ->
          StatusPill(old, PillTone.NEUTRAL)
        }
      }
    }
    ObsidianSecondaryButton(
      text = if (uiState.badgesLoading) "Loading Badges..." else "Load Earned Badges",
      icon = Icons.Rounded.EmojiEvents,
      enabled = !uiState.badgesLoading,
      onClick = { vm.loadUserBadges(userId) },
      modifier = Modifier.fillMaxWidth(),
      testTag = "load_user_badges_btn",
    )
    uiState.badgesError?.let {
      Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
    }
    AnimatedVisibility(visible = uiState.userBadges.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Recent Badges (${uiState.userBadges.size})", style = MaterialTheme.typography.labelSmall, color = SilverText)
        uiState.userBadges.take(8).forEach { badge ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(SlateElevated)
              .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.EmojiEvents, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
              Text(badge.name, style = MaterialTheme.typography.labelLarge, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
              if (badge.description.isNotBlank()) {
                Text(badge.description, style = MaterialTheme.typography.labelSmall, color = AshDim, maxLines = 1, overflow = TextOverflow.Ellipsis)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun GameServersAndPassesExtra(placeId: Long, universeId: Long, uiState: MainUiState, vm: RbxForgeViewModel) {
  val clipboard = LocalClipboardManager.current
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      ObsidianSecondaryButton(
        text = if (uiState.serversLoading) "..." else "Live Servers",
        icon = Icons.Rounded.Dns,
        enabled = !uiState.serversLoading,
        onClick = { vm.loadPublicServers(placeId) },
        modifier = Modifier.weight(1f),
        testTag = "load_servers_btn",
      )
      ObsidianSecondaryButton(
        text = if (uiState.passesLoading) "..." else "Game Passes",
        icon = Icons.Rounded.Sell,
        enabled = !uiState.passesLoading,
        onClick = { vm.loadGamePasses(universeId) },
        modifier = Modifier.weight(1f),
        testTag = "load_passes_btn",
      )
    }
    uiState.serversError?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson) }

    AnimatedVisibility(visible = uiState.publicServers.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Active Public Servers (${uiState.publicServers.size})", style = MaterialTheme.typography.labelSmall, color = SilverText)
        uiState.publicServers.take(6).forEach { srv ->
          val ratio = if (srv.maxPlayers > 0) (srv.playing.toFloat() / srv.maxPlayers).coerceIn(0f, 1f) else 0f
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(SlateElevated)
              .padding(start = 10.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("${srv.playing}/${srv.maxPlayers}", style = MaterialTheme.typography.labelLarge, color = SilverText)
                StatusPill(
                  text = "${srv.pingMs}ms",
                  tone = if (srv.pingMs < 120) PillTone.LIVE else if (srv.pingMs < 240) PillTone.WARN else PillTone.ERROR,
                )
                Text("${srv.fps.toInt()} fps", style = MaterialTheme.typography.labelSmall, color = AshDim)
              }
              Spacer(Modifier.height(4.dp))
              Box(modifier = Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(2.dp)).background(ObsidianVoid)) {
                Box(modifier = Modifier.fillMaxWidth(ratio).height(3.dp).clip(RoundedCornerShape(2.dp)).background(PlatinumAccent))
              }
            }
            IconButton(
              onClick = { clipboard.setText(AnnotatedString(srv.serverId)) },
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy server JobId", tint = TitaniumMuted, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }

    AnimatedVisibility(visible = uiState.gamePasses.isNotEmpty()) {
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Game Passes (${uiState.gamePasses.size})", style = MaterialTheme.typography.labelSmall, color = SilverText)
        uiState.gamePasses.take(8).forEach { pass ->
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(SlateElevated)
              .padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(pass.name, style = MaterialTheme.typography.bodySmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
            Spacer(Modifier.width(8.dp))
            StatusPill(
              text = pass.priceRobux?.let { "R$ ${formatCompactNumber(it)}" } ?: "Off-Sale",
              tone = if (pass.priceRobux != null) PillTone.PLATINUM else PillTone.NEUTRAL,
            )
          }
        }
      }
    }
  }
}

@Composable
fun PublicGroupInspectorCard(uiState: MainUiState, vm: RbxForgeViewModel) {
  var groupIdQuery by remember { mutableStateOf("") }
  ObsidianCard {
    SectionHeader("Group Inspector", "Owner, members, shout & entry status", badge = "Public")
    Spacer(Modifier.height(12.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      ObsidianTextField(
        value = groupIdQuery,
        onValueChange = { groupIdQuery = it.filter { ch -> ch.isDigit() } },
        label = "Group ID",
        placeholder = "e.g. 1200769",
        mono = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        leadingIcon = { Icon(Icons.Rounded.Groups, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
        modifier = Modifier.weight(1f),
        testTag = "lookup_group_input",
      )
      PlatinumActionButton(
        text = "Scan",
        loading = uiState.groupLookupLoading,
        enabled = groupIdQuery.isNotBlank(),
        onClick = { vm.lookupPublicGroup(groupIdQuery) },
        testTag = "lookup_group_btn",
      )
    }
    uiState.groupLookupError?.let {
      Spacer(Modifier.height(8.dp))
      Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
    }
    uiState.publicGroupResult?.let { g ->
      Spacer(Modifier.height(12.dp))
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .clip(RoundedCornerShape(14.dp))
          .background(ObsidianVoid)
          .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Text(g.name, style = MaterialTheme.typography.titleMedium, color = SilverText, modifier = Modifier.weight(1f))
          if (g.hasVerifiedBadge) {
            Icon(Icons.Rounded.Verified, null, tint = PlatinumAccent, modifier = Modifier.size(16.dp))
          }
        }
        Text("Owner: @${g.ownerName} • ${formatCompactNumber(g.memberCount)} members", style = MaterialTheme.typography.labelSmall, color = TitaniumMuted)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          StatusPill(if (g.publicEntryAllowed) "Open Join" else "Approval Req.", if (g.publicEntryAllowed) PillTone.LIVE else PillTone.WARN)
          StatusPill("ID ${g.groupId}", PillTone.NEUTRAL)
        }
        if (!g.shoutBody.isNullOrBlank()) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .background(SlateElevated)
              .padding(8.dp),
          ) {
            Text("LATEST SHOUT", style = MaterialTheme.typography.labelSmall, color = WarningAmber)
            Text(g.shoutBody, style = MaterialTheme.typography.bodySmall, color = SilverText)
          }
        }
      }
    }
  }
}

@Composable
fun EconomyLedgerSection(
  uiState: MainUiState,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
) {
  if (uiState.activeSnapshot == null) {
    CookieRequiredEmptyCard(
      title = "Economy Ledger Locked",
      body = "Connect your Roblox cookie to inspect recent Robux sales, purchases, and pending totals.",
      onConnect = onOpenConnect,
    )
    return
  }
  val snap = uiState.activeSnapshot
  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      ObsidianCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader("Robux Ledger", "Live economy & transaction history", modifier = Modifier.weight(1f))
          Icon(Icons.Rounded.AccountBalanceWallet, null, tint = PlatinumAccent, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          EconomyStatBox("Balance", "R$ ${formatCompactNumber(snap.robuxBalance)}", SilverText, Modifier.weight(1f))
          EconomyStatBox("Pending", "R$ ${formatCompactNumber(snap.pendingRobux)}", WarningAmber, Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          EconomyStatBox("30d Incoming", "+${formatCompactNumber(snap.incomingRobuxMonth)}", StatusEmerald, Modifier.weight(1f))
          EconomyStatBox("30d Outgoing", "-${formatCompactNumber(snap.outgoingRobuxMonth)}", TitaniumMuted, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ObsidianSecondaryButton(
            text = "Sales",
            onClick = { vm.loadTransactions("Sale") },
            containerColor = if (uiState.transactionsType == "Sale") PlatinumAccent else SlateElevated,
            tint = if (uiState.transactionsType == "Sale") ObsidianVoid else SilverText,
            modifier = Modifier.weight(1f),
            testTag = "econ_sales_btn",
          )
          ObsidianSecondaryButton(
            text = "Purchases",
            onClick = { vm.loadTransactions("Purchase") },
            containerColor = if (uiState.transactionsType == "Purchase") PlatinumAccent else SlateElevated,
            tint = if (uiState.transactionsType == "Purchase") ObsidianVoid else SilverText,
            modifier = Modifier.weight(1f),
            testTag = "econ_purchases_btn",
          )
          ObsidianSecondaryButton(
            text = if (uiState.transactionsLoading) "..." else "Load",
            icon = Icons.Rounded.Refresh,
            enabled = !uiState.transactionsLoading,
            onClick = { vm.loadTransactions(uiState.transactionsType) },
          )
        }
        uiState.transactionsError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
      }
    }

    if (uiState.transactions.isEmpty() && !uiState.transactionsLoading) {
      item {
        ObsidianCard {
          Text("Tap Sales or Purchases to load your latest ${uiState.transactionsType.lowercase(Locale.US)} entries.", style = MaterialTheme.typography.bodyMedium, color = AshDim)
        }
      }
    } else {
      items(uiState.transactions.size, key = { "${uiState.transactions[it].idHash}_$it" }) { idx ->
        val tx = uiState.transactions[idx]
        val isPositive = tx.amountRobux >= 0
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ObsidianVoid)
            .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(tx.detailsName, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("${tx.agentName} • ${formatIsoDate(tx.createdIso)}", style = MaterialTheme.typography.labelSmall, color = AshDim)
          }
          Spacer(Modifier.width(8.dp))
          Text(
            text = "${if (isPositive) "+" else ""}R$ ${formatCompactNumber(tx.amountRobux)}",
            style = MaterialTheme.typography.titleSmall,
            color = if (isPositive) StatusEmerald else DangerCrimson,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}

@Composable
private fun EconomyStatBox(label: String, value: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(ObsidianVoid)
      .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
      .padding(10.dp),
  ) {
    Text(label.uppercase(Locale.US), style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(2.dp))
    Text(value, style = MaterialTheme.typography.titleMedium, color = color, fontWeight = FontWeight.Bold)
  }
}

@Composable
fun PayoutSplitCalculatorCard() {
  var poolText by remember { mutableStateOf("5000") }
  var sharePct by remember { mutableFloatStateOf(40f) }
  var deductTax by remember { mutableStateOf(true) }
  val pool = poolText.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
  val netPool = if (deductTax) floor(pool * 0.70).toLong() else pool
  val memberCut = floor(netPool * (sharePct / 100.0)).toLong()
  val remaining = (netPool - memberCut).coerceAtLeast(0L)

  ObsidianCard {
    SectionHeader("Group Payout Splitter", "Calculate % splits with optional 30% tax", badge = "Offline")
    Spacer(Modifier.height(10.dp))
    ObsidianTextField(
      value = poolText,
      onValueChange = { poolText = it.filter { ch -> ch.isDigit() } },
      label = "Total Robux Pool",
      mono = true,
      keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
    )
    Spacer(Modifier.height(10.dp))
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
      Text("Member Split: ${sharePct.toInt()}%", style = MaterialTheme.typography.labelLarge, color = SilverText)
      Row(verticalAlignment = Alignment.CenterVertically) {
        Text("30% Tax", style = MaterialTheme.typography.labelSmall, color = AshDim)
        Spacer(Modifier.width(6.dp))
        Switch(
          checked = deductTax,
          onCheckedChange = { deductTax = it },
          colors = SwitchDefaults.colors(checkedThumbColor = ObsidianVoid, checkedTrackColor = PlatinumAccent, uncheckedTrackColor = GunmetalSurface),
        )
      }
    }
    Slider(
      value = sharePct,
      onValueChange = { sharePct = it },
      valueRange = 1f..100f,
      colors = SliderDefaults.colors(thumbColor = PlatinumAccent, activeTrackColor = PlatinumAccent, inactiveTrackColor = SlateElevated),
    )
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
      EconomyStatBox("Member Gets", "R$ ${formatCompactNumber(memberCut)}", StatusEmerald, Modifier.weight(1f))
      EconomyStatBox("Remaining", "R$ ${formatCompactNumber(remaining)}", SilverText, Modifier.weight(1f))
    }
  }
}

@Composable
fun BioTextStylerCard(onApplyBio: ((String) -> Unit)? = null) {
  var input by remember { mutableStateOf("obsidian builder") }
  val clipboard = LocalClipboardManager.current
  val smallCaps = remember(input) { toSmallCaps(input) }
  val spaced = remember(input) { input.uppercase(Locale.US).toCharArray().joinToString(" ") }

  ObsidianCard {
    SectionHeader("Bio Text Styler", "Generate clean monospace/small-caps bios", badge = "Local")
    Spacer(Modifier.height(10.dp))
    ObsidianTextField(
      value = input,
      onValueChange = { if (it.length <= 60) input = it },
      label = "Your text",
      leadingIcon = { Icon(Icons.Rounded.TextFields, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
    )
    Spacer(Modifier.height(10.dp))
    listOf("Small Caps" to smallCaps, "Spaced" to spaced).forEach { (label, result) ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 3.dp)
          .clip(RoundedCornerShape(10.dp))
          .background(ObsidianVoid)
          .border(1.dp, SteelBorder, RoundedCornerShape(10.dp))
          .clickable { clipboard.setText(AnnotatedString(result)) }
          .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(label.uppercase(Locale.US), style = MaterialTheme.typography.labelSmall, color = AshDim)
          Text(result, style = MaterialTheme.typography.bodyMedium, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        IconButton(onClick = { clipboard.setText(AnnotatedString(result)) }) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy styled text", tint = PlatinumAccent, modifier = Modifier.size(18.dp))
        }
      }
    }
    if (onApplyBio != null) {
      Spacer(Modifier.height(8.dp))
      ObsidianSecondaryButton(
        text = "Apply Small-Caps to Bio",
        onClick = { onApplyBio(smallCaps) },
        modifier = Modifier.fillMaxWidth(),
      )
    }
  }
}

private fun toSmallCaps(input: String): String {
  val map = mapOf(
    'a' to 'ᴀ', 'b' to 'ʙ', 'c' to 'ᴄ', 'd' to 'ᴅ', 'e' to 'ᴇ', 'f' to 'ғ',
    'g' to 'ɢ', 'h' to 'ʜ', 'i' to 'ɪ', 'j' to 'ᴊ', 'k' to 'ᴋ', 'l' to 'ʟ',
    'm' to 'ᴍ', 'n' to 'ɴ', 'o' to 'ᴏ', 'p' to 'ᴘ', 'q' to 'ǫ', 'r' to 'ʀ',
    's' to 'ꜱ', 't' to 'ᴛ', 'u' to 'ᴜ', 'v' to 'ᴠ', 'w' to 'ᴡ', 'x' to 'x',
    'y' to 'ʏ', 'z' to 'ᴢ',
  )
  return buildString {
    input.lowercase(Locale.US).forEach { ch -> append(map[ch] ?: ch) }
  }
}
