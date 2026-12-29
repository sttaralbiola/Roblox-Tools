package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ExitToApp
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Games
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NetworkCheck
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.ProtectedItemEntity
import com.example.data.local.RbxForgeDatabase
import com.example.data.model.FriendInfo
import com.example.data.model.GroupMembership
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
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

private enum class ToolsSubTab(val label: String) {
  LOOKUP("Lookup"),
  ECONOMY("Economy"),
  FRIENDS("Friends"),
  FOLLOWING("Following"),
  REQUESTS("Requests"),
  GROUPS("Groups"),
  PROTECTED("Protected"),
  UTILS("Utils"),
}

@Composable
fun ToolsScreen(
  uiState: MainUiState,
  protectedItems: List<ProtectedItemEntity>,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedSub by remember { mutableStateOf(ToolsSubTab.LOOKUP) }

  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(horizontal = 16.dp),
  ) {
    Spacer(Modifier.height(12.dp))
    Text(
      text = "Tools Suite",
      style = MaterialTheme.typography.headlineMedium,
      color = SilverText,
    )
    Text(
      text = "Public lookups, bulk cleaners, protected whitelist & calculators",
      style = MaterialTheme.typography.bodySmall,
      color = AshDim,
    )
    Spacer(Modifier.height(12.dp))

    // Sub-tab pill bar
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      ToolsSubTab.entries.forEach { tab ->
        val active = tab == selectedSub
        Box(
          modifier = Modifier
            .height(48.dp)
            .testTag("tools_tab_${tab.name.lowercase(Locale.US)}")
            .clip(RoundedCornerShape(14.dp))
            .background(if (active) PlatinumAccent else GraphiteCard)
            .border(1.dp, if (active) PlatinumAccent else SteelBorder, RoundedCornerShape(14.dp))
            .clickable { selectedSub = tab }
            .padding(horizontal = 16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = tab.label,
            style = MaterialTheme.typography.labelLarge,
            color = if (active) ObsidianVoid else TitaniumMuted,
          )
        }
      }
    }

    Spacer(Modifier.height(12.dp))

    AnimatedContent(
      targetState = selectedSub,
      transitionSpec = { fadeIn() togetherWith fadeOut() },
      label = "tools_sub_content",
      modifier = Modifier.weight(1f),
    ) { tab ->
      when (tab) {
        ToolsSubTab.LOOKUP -> LookupToolsSection(uiState, vm)
        ToolsSubTab.ECONOMY -> EconomyLedgerSection(uiState, vm, onOpenConnect)
        ToolsSubTab.FRIENDS -> FriendsManagerSection(uiState, protectedItems, vm, onOpenConnect)
        ToolsSubTab.FOLLOWING -> FollowingManagerSection(uiState, protectedItems, vm, onOpenConnect)
        ToolsSubTab.REQUESTS -> RequestsManagerSection(uiState, vm, onOpenConnect)
        ToolsSubTab.GROUPS -> GroupsManagerSection(uiState, protectedItems, vm, onOpenConnect)
        ToolsSubTab.PROTECTED -> ProtectedWhitelistSection(protectedItems, vm)
        ToolsSubTab.UTILS -> LocalAndPingUtilsSection(uiState, vm)
      }
    }
  }
}

@Composable
private fun LookupToolsSection(uiState: MainUiState, vm: RbxForgeViewModel) {
  var userQuery by remember { mutableStateOf("") }
  var checkNameQuery by remember { mutableStateOf("") }
  var placeIdQuery by remember { mutableStateOf("") }
  var assetIdQuery by remember { mutableStateOf("") }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. User Lookup
    item {
      ObsidianCard {
        SectionHeader("User Lookup", "Works without a cookie • Live Roblox profile", badge = "Public")
        Spacer(Modifier.height(12.dp))
        ObsidianTextField(
          value = userQuery,
          onValueChange = { userQuery = it },
          label = "Username",
          placeholder = "e.g. Roblox or Builderman",
          leadingIcon = { Icon(Icons.Rounded.PersonSearch, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
          testTag = "lookup_user_input",
        )
        Spacer(Modifier.height(10.dp))
        PlatinumActionButton(
          text = "Inspect Profile",
          icon = Icons.Rounded.Search,
          loading = uiState.userLookupLoading,
          enabled = userQuery.isNotBlank(),
          onClick = { vm.lookupUser(userQuery) },
          modifier = Modifier.fillMaxWidth(),
          testTag = "lookup_user_button",
        )
        uiState.userLookupError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
        AnimatedVisibility(visible = uiState.userLookupResult != null) {
          uiState.userLookupResult?.let { u ->
            Column(
              modifier = Modifier
                .padding(top = 12.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(ObsidianVoid)
                .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
                .padding(12.dp),
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                  modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(SlateElevated),
                  contentAlignment = Alignment.Center,
                ) {
                  if (u.avatarUrl.isNotBlank()) {
                    AsyncImage(
                      model = u.avatarUrl,
                      contentDescription = "User avatar",
                      contentScale = ContentScale.Crop,
                      modifier = Modifier.fillMaxSize(),
                    )
                  } else {
                    Icon(Icons.Rounded.AccountCircle, null, tint = AshDim)
                  }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(u.displayName, style = MaterialTheme.typography.titleMedium, color = SilverText)
                    if (u.hasVerifiedBadge) {
                      Spacer(Modifier.width(4.dp))
                      Icon(Icons.Rounded.Verified, null, tint = PlatinumAccent, modifier = Modifier.size(15.dp))
                    }
                  }
                  Text("@${u.username} • ID ${u.userId}", style = MaterialTheme.typography.labelSmall, color = TitaniumMuted)
                  Spacer(Modifier.height(4.dp))
                  Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StatusPill(
                      text = u.presenceStatus,
                      tone = if (u.presenceStatus == "Offline") PillTone.NEUTRAL else PillTone.LIVE,
                    )
                    if (u.isBanned) StatusPill("Banned", PillTone.ERROR)
                  }
                }
              }
              Spacer(Modifier.height(10.dp))
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
              ) {
                Text("Friends: ${formatCompactNumber(u.friendsCount.toLong())}", style = MaterialTheme.typography.labelSmall, color = SilverText)
                Text("Followers: ${formatCompactNumber(u.followersCount.toLong())}", style = MaterialTheme.typography.labelSmall, color = SilverText)
                Text("Joined: ${formatIsoDate(u.createdIso)}", style = MaterialTheme.typography.labelSmall, color = AshDim)
              }
              if (u.description.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                  text = u.description,
                  style = MaterialTheme.typography.bodySmall,
                  color = TitaniumMuted,
                  maxLines = 4,
                  overflow = TextOverflow.Ellipsis,
                )
              }
              Spacer(Modifier.height(10.dp))
              UserHistoryAndBadgesExtra(
                userId = u.userId,
                previousUsernames = u.previousUsernames,
                uiState = uiState,
                vm = vm,
              )
            }
          }
        }
      }
    }

    // 2. Username Availability Checker
    item {
      ObsidianCard {
        SectionHeader("Username Checker", "Verify availability against auth.roblox.com", badge = "Public")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          ObsidianTextField(
            value = checkNameQuery,
            onValueChange = { checkNameQuery = it },
            label = "Desired Username",
            placeholder = "e.g. ObsidianForge99",
            modifier = Modifier.weight(1f),
            testTag = "check_username_input",
          )
          PlatinumActionButton(
            text = "Check",
            loading = uiState.usernameCheckLoading,
            enabled = checkNameQuery.isNotBlank(),
            onClick = { vm.checkUsernameAvailability(checkNameQuery) },
            testTag = "check_username_btn",
          )
        }
        uiState.usernameCheckError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
        uiState.usernameCheckResult?.let { r ->
          Spacer(Modifier.height(10.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(ObsidianVoid)
              .border(1.dp, if (r.isAvailable) StatusEmerald.copy(alpha = 0.45f) else SteelBorder, RoundedCornerShape(12.dp))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(r.username, style = MaterialTheme.typography.titleSmall, color = SilverText)
              Text(r.message, style = MaterialTheme.typography.bodySmall, color = if (r.isAvailable) StatusEmerald else WarningAmber)
            }
            StatusPill(
              text = if (r.isAvailable) "Available" else "Taken/Invalid",
              tone = if (r.isAvailable) PillTone.LIVE else PillTone.WARN,
            )
          }
        }
      }
    }

    // 3. Game / Place Inspector
    item {
      ObsidianCard {
        SectionHeader("Game / Place Inspector", "Resolve Universe ID & live player stats", badge = "Public")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          ObsidianTextField(
            value = placeIdQuery,
            onValueChange = { placeIdQuery = it.filter { ch -> ch.isDigit() } },
            label = "Place ID",
            placeholder = "e.g. 2753915549",
            mono = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = { Icon(Icons.Rounded.Games, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
            modifier = Modifier.weight(1f),
            testTag = "lookup_place_input",
          )
          PlatinumActionButton(
            text = "Scan",
            loading = uiState.gameLookupLoading,
            enabled = placeIdQuery.isNotBlank(),
            onClick = { vm.inspectGame(placeIdQuery) },
            testTag = "lookup_place_btn",
          )
        }
        uiState.gameLookupError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
        uiState.gameLookupResult?.let { g ->
          Spacer(Modifier.height(12.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(ObsidianVoid)
              .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
              .padding(12.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (g.thumbnailUrl.isNotBlank()) {
                AsyncImage(
                  model = g.thumbnailUrl,
                  contentDescription = g.name,
                  contentScale = ContentScale.Crop,
                  modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp)),
                )
                Spacer(Modifier.width(12.dp))
              }
              Column(modifier = Modifier.weight(1f)) {
                Text(g.name, style = MaterialTheme.typography.titleMedium, color = SilverText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Text("by ${g.creatorName} • Universe ${g.universeId}", style = MaterialTheme.typography.labelSmall, color = AshDim)
              }
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              StatMini("Playing", formatCompactNumber(g.playing))
              StatMini("Visits", formatCompactNumber(g.visits))
              StatMini("Favorites", formatCompactNumber(g.favorites))
              StatMini("Max/Srv", g.maxPlayers.toString())
            }
            Spacer(Modifier.height(10.dp))
            GameServersAndPassesExtra(
              placeId = g.placeId,
              universeId = g.universeId,
              uiState = uiState,
              vm = vm,
            )
          }
        }
      }
    }

    // 4. Asset / Catalog Inspector
    item {
      ObsidianCard {
        SectionHeader("Asset / Item Lookup", "Inspect catalog pricing, limited status & sales", badge = "Public")
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          ObsidianTextField(
            value = assetIdQuery,
            onValueChange = { assetIdQuery = it.filter { ch -> ch.isDigit() } },
            label = "Asset ID",
            placeholder = "e.g. 1028606",
            mono = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = { Icon(Icons.Rounded.ShoppingBag, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
            modifier = Modifier.weight(1f),
            testTag = "lookup_asset_input",
          )
          PlatinumActionButton(
            text = "Fetch",
            loading = uiState.assetLookupLoading,
            enabled = assetIdQuery.isNotBlank(),
            onClick = { vm.inspectAsset(assetIdQuery) },
            testTag = "lookup_asset_btn",
          )
        }
        uiState.assetLookupError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
        uiState.assetLookupResult?.let { a ->
          Spacer(Modifier.height(12.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(14.dp))
              .background(ObsidianVoid)
              .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
              .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            if (a.thumbnailUrl.isNotBlank()) {
              AsyncImage(
                model = a.thumbnailUrl,
                contentDescription = a.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(56.dp)
                  .clip(RoundedCornerShape(12.dp)),
              )
              Spacer(Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(a.name, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
              Text("by ${a.creatorName} • Sales: ${formatCompactNumber(a.sales)}", style = MaterialTheme.typography.labelSmall, color = AshDim)
              Spacer(Modifier.height(4.dp))
              Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                StatusPill(
                  text = if (a.priceRobux != null) "R$ ${formatCompactNumber(a.priceRobux)}" else if (a.isForSale) "Free" else "Off-Sale",
                  tone = if (a.isForSale) PillTone.PLATINUM else PillTone.NEUTRAL,
                )
                if (a.isLimited) StatusPill("Limited", PillTone.WARN)
              }
            }
          }
        }
      }
    }

    // 5. Public Group Inspector
    item {
      PublicGroupInspectorCard(uiState = uiState, vm = vm)
    }
  }
}

@Composable
private fun FriendsManagerSection(
  uiState: MainUiState,
  protectedItems: List<ProtectedItemEntity>,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
) {
  if (uiState.activeSnapshot == null) {
    CookieRequiredEmptyCard(
      title = "Friends Manager Locked",
      body = "Sign in on roblox.com inside the app to inspect friends, protect favorites, and run safe throttled bulk unfriends.",
      onConnect = onOpenConnect,
    )
    return
  }
  val protectedIds = remember(protectedItems) {
    protectedItems.filter { it.itemType == RbxForgeDatabase.TYPE_USER }.map { it.itemId }.toSet()
  }
  var search by remember { mutableStateOf("") }
  val selectedIds = remember { mutableStateListOf<Long>() }
  val filtered = remember(uiState.friends, search) {
    uiState.friends.filter {
      search.isBlank() || it.username.contains(search, true) || it.displayName.contains(search, true)
    }
  }
  val selectableFiltered = remember(filtered, protectedIds) {
    filtered.filterNot { it.userId in protectedIds }
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      ObsidianCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader("Friends Cleaner", "${uiState.friends.size} loaded • ${protectedIds.size} protected", modifier = Modifier.weight(1f))
          ObsidianSecondaryButton(
            text = if (uiState.friendsLoading) "Loading" else "Load",
            icon = Icons.Rounded.Refresh,
            enabled = !uiState.friendsLoading,
            onClick = { vm.loadFriends() },
            testTag = "load_friends_btn",
          )
        }
        Spacer(Modifier.height(10.dp))
        ObsidianTextField(
          value = search,
          onValueChange = { search = it },
          label = "Filter username or display name",
          leadingIcon = { Icon(Icons.Rounded.Search, null, tint = AshDim, modifier = Modifier.size(18.dp)) },
        )
        if (filtered.isNotEmpty() && !uiState.bulkProgress.running) {
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ObsidianSecondaryButton(
              text = "Select All (${selectableFiltered.size})",
              enabled = selectableFiltered.isNotEmpty(),
              onClick = {
                selectedIds.clear()
                selectedIds.addAll(selectableFiltered.map { it.userId })
              },
              modifier = Modifier.weight(1f),
              testTag = "select_all_friends_btn",
            )
            ObsidianSecondaryButton(
              text = "Clear (${selectedIds.size})",
              enabled = selectedIds.isNotEmpty(),
              onClick = { selectedIds.clear() },
            )
          }
        }
        if (selectedIds.isNotEmpty() || uiState.bulkProgress.running) {
          Spacer(Modifier.height(10.dp))
          if (uiState.bulkProgress.running) {
            val pct = if (uiState.bulkProgress.total > 0) {
              uiState.bulkProgress.completed.toFloat() / uiState.bulkProgress.total.toFloat()
            } else 0f
            Text(
              "${uiState.bulkProgress.taskLabel}: ${uiState.bulkProgress.completed}/${uiState.bulkProgress.total}",
              style = MaterialTheme.typography.labelSmall,
              color = SilverText,
            )
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
              progress = { pct },
              color = PlatinumAccent,
              trackColor = SlateElevated,
              modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp)),
            )
            Spacer(Modifier.height(8.dp))
            ObsidianSecondaryButton(
              text = "Stop Queue",
              icon = Icons.Rounded.Stop,
              tint = DangerCrimson,
              borderColor = DangerCrimsonBorder,
              containerColor = DangerCrimsonContainer,
              onClick = { vm.stopBulkTask() },
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              ObsidianSecondaryButton(
                text = "Clear (${selectedIds.size})",
                onClick = { selectedIds.clear() },
              )
              ObsidianSecondaryButton(
                text = "Unfriend Selected",
                icon = Icons.Rounded.DeleteOutline,
                tint = DangerCrimson,
                borderColor = DangerCrimsonBorder,
                containerColor = DangerCrimsonContainer,
                onClick = {
                  val targets = uiState.friends.filter { it.userId in selectedIds }
                  selectedIds.clear()
                  vm.bulkUnfriend(targets)
                },
                modifier = Modifier.weight(1f),
                testTag = "bulk_unfriend_btn",
              )
            }
          }
        }
        uiState.friendsError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
      }
    }

    if (filtered.isEmpty() && !uiState.friendsLoading) {
      item {
        ObsidianCard {
          Text(
            "Tap \"Load\" to fetch your Roblox friends list.",
            style = MaterialTheme.typography.bodyMedium,
            color = AshDim,
          )
        }
      }
    } else {
      items(filtered.size, key = { filtered[it].userId }) { idx ->
        val f: FriendInfo = filtered[idx]
        val isProtected = f.userId in protectedIds
        val checked = f.userId in selectedIds && !isProtected
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) SlateElevated else GraphiteCard)
            .border(
              1.dp,
              when {
                isProtected -> StatusEmerald.copy(alpha = 0.55f)
                checked -> ChromeHighlight
                else -> SteelBorder
              },
              RoundedCornerShape(14.dp),
            )
            .clickable(enabled = !isProtected) {
              if (checked) selectedIds.remove(f.userId) else selectedIds.add(f.userId)
            }
            .padding(horizontal = 6.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = checked,
            enabled = !isProtected,
            onCheckedChange = {
              if (it) selectedIds.add(f.userId) else selectedIds.remove(f.userId)
            },
            colors = CheckboxDefaults.colors(checkedColor = PlatinumAccent, checkmarkColor = ObsidianVoid),
          )
          Box(
            modifier = Modifier
              .size(40.dp)
              .clip(CircleShape)
              .background(CarbonBase),
            contentAlignment = Alignment.Center,
          ) {
            if (f.avatarUrl.isNotBlank()) {
              AsyncImage(f.avatarUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
              Icon(Icons.Rounded.AccountCircle, null, tint = AshDim)
            }
          }
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(f.displayName, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              "@${f.username}${if (isProtected) " • Protected" else if (f.isBanned) " • Terminated" else ""}",
              style = MaterialTheme.typography.labelSmall,
              color = if (isProtected) StatusEmerald else if (f.isBanned) DangerCrimson else AshDim,
            )
          }
          IconButton(
            onClick = {
              selectedIds.remove(f.userId)
              vm.toggleProtectUser(f.userId, f.username, f.displayName)
            },
          ) {
            Icon(
              Icons.Rounded.Shield,
              contentDescription = if (isProtected) "Unprotect ${f.username}" else "Protect ${f.username}",
              tint = if (isProtected) StatusEmerald else AshDim,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(enabled = !isProtected, onClick = { vm.unfriendSingle(f) }) {
            Icon(
              Icons.Rounded.DeleteOutline,
              contentDescription = "Unfriend ${f.username}",
              tint = if (isProtected) AshDim.copy(alpha = 0.4f) else DangerCrimson,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun RequestsManagerSection(
  uiState: MainUiState,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
) {
  if (uiState.activeSnapshot == null) {
    CookieRequiredEmptyCard(
      title = "Friend Requests Locked",
      body = "Sign in on roblox.com inside the app to inspect and batch-accept or decline pending requests.",
      onConnect = onOpenConnect,
    )
    return
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      ObsidianCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader("Pending Requests", "${uiState.friendRequests.size} loaded", modifier = Modifier.weight(1f))
          ObsidianSecondaryButton(
            text = if (uiState.requestsLoading) "..." else "Refresh",
            icon = Icons.Rounded.Refresh,
            enabled = !uiState.requestsLoading,
            onClick = { vm.loadFriendRequests() },
            testTag = "load_requests_btn",
          )
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PlatinumActionButton(
            text = "Accept All",
            icon = Icons.Rounded.Check,
            enabled = uiState.friendRequests.isNotEmpty() && !uiState.bulkProgress.running,
            onClick = { vm.bulkHandleRequests(accept = true) },
            modifier = Modifier.weight(1f),
            testTag = "accept_all_req_btn",
          )
          ObsidianSecondaryButton(
            text = "Decline All",
            icon = Icons.Rounded.Close,
            tint = DangerCrimson,
            borderColor = DangerCrimsonBorder,
            containerColor = DangerCrimsonContainer,
            enabled = uiState.friendRequests.isNotEmpty() && !uiState.bulkProgress.running,
            onClick = { vm.bulkHandleRequests(accept = false) },
            modifier = Modifier.weight(1f),
            testTag = "decline_all_req_btn",
          )
        }
        if (uiState.bulkProgress.running) {
          Spacer(Modifier.height(10.dp))
          val pct = if (uiState.bulkProgress.total > 0) uiState.bulkProgress.completed.toFloat() / uiState.bulkProgress.total else 0f
          LinearProgressIndicator(progress = { pct }, color = PlatinumAccent, trackColor = SlateElevated, modifier = Modifier.fillMaxWidth().height(5.dp))
        }
        uiState.requestsError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
      }
    }

    if (uiState.friendRequests.isEmpty() && !uiState.requestsLoading) {
      item {
        ObsidianCard {
          Text("No loaded friend requests. Tap Refresh to check live incoming requests.", style = MaterialTheme.typography.bodyMedium, color = AshDim)
        }
      }
    } else {
      items(uiState.friendRequests.size, key = { uiState.friendRequests[it].userId }) { idx ->
        val req = uiState.friendRequests[idx]
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GraphiteCard)
            .border(1.dp, SteelBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Box(
            modifier = Modifier.size(42.dp).clip(CircleShape).background(CarbonBase),
            contentAlignment = Alignment.Center,
          ) {
            if (req.avatarUrl.isNotBlank()) {
              AsyncImage(req.avatarUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
              Icon(Icons.Rounded.AccountCircle, null, tint = AshDim)
            }
          }
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(req.displayName, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1)
            Text("@${req.username} • ${formatIsoDate(req.sentAtIso)}", style = MaterialTheme.typography.labelSmall, color = AshDim)
          }
          IconButton(onClick = { vm.handleFriendRequest(req, accept = true) }) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Accept", tint = StatusEmerald, modifier = Modifier.size(22.dp))
          }
          IconButton(onClick = { vm.handleFriendRequest(req, accept = false) }) {
            Icon(Icons.Rounded.Close, contentDescription = "Decline", tint = DangerCrimson, modifier = Modifier.size(22.dp))
          }
        }
      }
    }
  }
}

@Composable
private fun GroupsManagerSection(
  uiState: MainUiState,
  protectedItems: List<ProtectedItemEntity>,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
) {
  if (uiState.activeSnapshot == null) {
    CookieRequiredEmptyCard(
      title = "Groups Manager Locked",
      body = "Sign in on roblox.com inside the app to inspect group memberships, protect groups, and bulk leave cleanly.",
      onConnect = onOpenConnect,
    )
    return
  }
  val protectedIds = remember(protectedItems) {
    protectedItems.filter { it.itemType == RbxForgeDatabase.TYPE_GROUP }.map { it.itemId }.toSet()
  }
  var search by remember { mutableStateOf("") }
  val selectedIds = remember { mutableStateListOf<Long>() }
  var pendingLeave by remember { mutableStateOf<GroupMembership?>(null) }
  var confirmBulkLeave by remember { mutableStateOf(false) }

  val filtered = remember(uiState.groups, search) {
    uiState.groups.filter {
      search.isBlank() || it.name.contains(search, true) || it.roleName.contains(search, true)
    }
  }
  val selectableFiltered = remember(filtered, protectedIds) {
    filtered.filterNot { it.groupId in protectedIds || it.roleRank >= 255 }
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      ObsidianCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader("Joined Groups", "${uiState.groups.size} loaded • ${protectedIds.size} protected", modifier = Modifier.weight(1f))
          ObsidianSecondaryButton(
            text = if (uiState.groupsLoading) "..." else "Load",
            icon = Icons.Rounded.Groups,
            enabled = !uiState.groupsLoading,
            onClick = { vm.loadGroups() },
            testTag = "load_groups_btn",
          )
        }
        Spacer(Modifier.height(10.dp))
        ObsidianTextField(
          value = search,
          onValueChange = { search = it },
          label = "Filter group name or role",
          leadingIcon = { Icon(Icons.Rounded.Search, null, tint = AshDim, modifier = Modifier.size(18.dp)) },
        )
        if (filtered.isNotEmpty() && !uiState.bulkProgress.running) {
          Spacer(Modifier.height(10.dp))
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ObsidianSecondaryButton(
              text = "Select All (${selectableFiltered.size})",
              enabled = selectableFiltered.isNotEmpty(),
              onClick = {
                selectedIds.clear()
                selectedIds.addAll(selectableFiltered.map { it.groupId })
              },
              modifier = Modifier.weight(1f),
              testTag = "select_all_groups_btn",
            )
            ObsidianSecondaryButton(
              text = "Clear (${selectedIds.size})",
              enabled = selectedIds.isNotEmpty(),
              onClick = { selectedIds.clear() },
            )
          }
        }
        if (selectedIds.isNotEmpty() || uiState.bulkProgress.running) {
          Spacer(Modifier.height(10.dp))
          if (uiState.bulkProgress.running) {
            val pct = if (uiState.bulkProgress.total > 0) uiState.bulkProgress.completed.toFloat() / uiState.bulkProgress.total else 0f
            Text("${uiState.bulkProgress.taskLabel}: ${uiState.bulkProgress.completed}/${uiState.bulkProgress.total}", style = MaterialTheme.typography.labelSmall, color = SilverText)
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(progress = { pct }, color = PlatinumAccent, trackColor = SlateElevated, modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)))
            Spacer(Modifier.height(8.dp))
            ObsidianSecondaryButton(
              text = "Stop Queue",
              icon = Icons.Rounded.Stop,
              tint = DangerCrimson,
              borderColor = DangerCrimsonBorder,
              containerColor = DangerCrimsonContainer,
              onClick = { vm.stopBulkTask() },
              modifier = Modifier.fillMaxWidth(),
            )
          } else {
            ObsidianSecondaryButton(
              text = "Leave Selected (${selectedIds.size})",
              icon = Icons.AutoMirrored.Rounded.ExitToApp,
              tint = DangerCrimson,
              borderColor = DangerCrimsonBorder,
              containerColor = DangerCrimsonContainer,
              onClick = { confirmBulkLeave = true },
              modifier = Modifier.fillMaxWidth(),
              testTag = "bulk_leave_groups_btn",
            )
          }
        }
        uiState.groupsError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
      }
    }

    if (filtered.isEmpty() && !uiState.groupsLoading) {
      item {
        ObsidianCard {
          Text("Tap Load to fetch joined Roblox groups. Tap the shield icon to protect a group from bulk/auto leave. Owned groups (Rank 255) are automatically protected.", style = MaterialTheme.typography.bodyMedium, color = AshDim)
        }
      }
    } else {
      items(filtered.size, key = { filtered[it].groupId }) { idx ->
        val g = filtered[idx]
        val isOwner = g.roleRank >= 255
        val isProtected = g.groupId in protectedIds || isOwner
        val checked = g.groupId in selectedIds && !isProtected
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (checked) SlateElevated else GraphiteCard)
            .border(
              1.dp,
              when {
                isProtected -> StatusEmerald.copy(alpha = 0.55f)
                checked -> ChromeHighlight
                else -> SteelBorder
              },
              RoundedCornerShape(14.dp),
            )
            .clickable(enabled = !isProtected) {
              if (checked) selectedIds.remove(g.groupId) else selectedIds.add(g.groupId)
            }
            .padding(horizontal = 6.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = checked,
            enabled = !isProtected,
            onCheckedChange = {
              if (it) selectedIds.add(g.groupId) else selectedIds.remove(g.groupId)
            },
            colors = CheckboxDefaults.colors(checkedColor = PlatinumAccent, checkmarkColor = ObsidianVoid),
          )
          Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Text(g.name, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
              if (g.isVerified) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Rounded.Verified, null, tint = PlatinumAccent, modifier = Modifier.size(14.dp))
              }
            }
            Text(
              "Role: ${g.roleName} (${g.roleRank})${if (isOwner) " • Owned" else if (isProtected) " • Protected" else ""} • ${formatCompactNumber(g.memberCount)}",
              style = MaterialTheme.typography.labelSmall,
              color = if (isProtected) StatusEmerald else AshDim,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            enabled = !isOwner,
            onClick = {
              selectedIds.remove(g.groupId)
              vm.toggleProtectGroup(g.groupId, g.name, g.roleName)
            },
          ) {
            Icon(
              Icons.Rounded.Shield,
              contentDescription = if (isProtected) "Protected group" else "Protect ${g.name}",
              tint = if (isProtected) StatusEmerald else AshDim,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(enabled = !isProtected, onClick = { pendingLeave = g }) {
            Icon(
              Icons.AutoMirrored.Rounded.ExitToApp,
              contentDescription = "Leave ${g.name}",
              tint = if (isProtected) AshDim.copy(alpha = 0.4f) else DangerCrimson,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }

  pendingLeave?.let { grp ->
    AlertDialog(
      onDismissRequest = { pendingLeave = null },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Leave Group?") },
      text = { Text("Remove your account from \"${grp.name}\" (ID ${grp.groupId})?") },
      confirmButton = {
        TextButton(onClick = {
          pendingLeave = null
          vm.leaveGroup(grp)
        }) {
          Text("Leave", color = DangerCrimson, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { pendingLeave = null }) { Text("Cancel", color = TitaniumMuted) }
      },
    )
  }

  if (confirmBulkLeave) {
    val count = selectedIds.size
    AlertDialog(
      onDismissRequest = { confirmBulkLeave = false },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Leave $count Groups?") },
      text = { Text("Runs safely at 1.6s per request, skips Protected and owned groups, and stops automatically on HTTP 429.") },
      confirmButton = {
        TextButton(onClick = {
          confirmBulkLeave = false
          val targets = uiState.groups.filter { it.groupId in selectedIds }
          selectedIds.clear()
          vm.bulkLeaveGroups(targets)
        }) {
          Text("Leave Groups", color = DangerCrimson, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmBulkLeave = false }) { Text("Cancel", color = TitaniumMuted) }
      },
    )
  }
}

@Composable
private fun LocalAndPingUtilsSection(uiState: MainUiState, vm: RbxForgeViewModel) {
  var robuxInput by remember { mutableStateOf("1000") }
  var inspectInput by remember { mutableStateOf("") }
  val amount = robuxInput.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
  val afterTax = floor(amount * 0.70).toLong()
  val needBeforeTax = ceil(amount / 0.70).toLong()
  val devExUsd = (amount * 0.0035)

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
  ) {
    // 1. Robux Tax Calculator
    item {
      ObsidianCard {
        SectionHeader("Robux 30% Tax Calculator", "Marketplace fee & DevEx USD estimator", badge = "Offline")
        Spacer(Modifier.height(12.dp))
        ObsidianTextField(
          value = robuxInput,
          onValueChange = { robuxInput = it.filter { ch -> ch.isDigit() } },
          label = "Robux Amount",
          mono = true,
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          leadingIcon = { Icon(Icons.Rounded.Calculate, null, tint = TitaniumMuted, modifier = Modifier.size(18.dp)) },
          testTag = "tax_calc_input",
        )
        Spacer(Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          TaxResultBox("You Receive (-30%)", "R$ ${formatCompactNumber(afterTax)}", Modifier.weight(1f))
          TaxResultBox("List Price Needed", "R$ ${formatCompactNumber(needBeforeTax)}", Modifier.weight(1f))
        }
        Spacer(Modifier.height(8.dp))
        TaxResultBox("Approx. DevEx Value (0.0035/R$)", String.format(Locale.US, "$%.2f USD", devExUsd), Modifier.fillMaxWidth())
      }
    }

    // 1b. Group Payout Split Calculator
    item {
      PayoutSplitCalculatorCard()
    }

    // 1c. Bio Text Styler
    item {
      BioTextStylerCard(
        onApplyBio = if (uiState.activeSnapshot != null) { styled -> vm.updateBio(styled) } else null,
      )
    }

    // 2. API Latency Ping
    item {
      ObsidianCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          SectionHeader("Roblox API Ping", "Live HTTPS latency telemetry", modifier = Modifier.weight(1f))
          PlatinumActionButton(
            text = "Ping",
            icon = Icons.Rounded.NetworkCheck,
            loading = uiState.pingLoading,
            onClick = { vm.runApiPing() },
            testTag = "run_api_ping_btn",
          )
        }
        if (uiState.pingResults.isNotEmpty()) {
          Spacer(Modifier.height(12.dp))
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            uiState.pingResults.forEach { p ->
              Column(
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(12.dp))
                  .background(ObsidianVoid)
                  .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
                  .padding(10.dp),
              ) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("${p.endpointName} (${p.host})", style = MaterialTheme.typography.labelSmall, color = SilverText)
                  StatusPill(
                    text = if (p.reachable) "${p.latencyMs} ms" else "Timeout",
                    tone = when {
                      !p.reachable -> PillTone.ERROR
                      p.latencyMs < 280 -> PillTone.LIVE
                      p.latencyMs < 650 -> PillTone.WARN
                      else -> PillTone.ERROR
                    },
                  )
                }
                Spacer(Modifier.height(6.dp))
                val bar = (p.latencyMs.toFloat() / 1000f).coerceIn(0.05f, 1f)
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(SlateElevated),
                ) {
                  Box(
                    modifier = Modifier
                      .fillMaxWidth(bar)
                      .height(4.dp)
                      .clip(RoundedCornerShape(2.dp))
                      .background(if (p.reachable) PlatinumAccent else DangerCrimson),
                  )
                }
              }
            }
          }
        }
      }
    }

    // 3. Local Cookie Format Inspector
    item {
      ObsidianCard {
        SectionHeader("Cookie Format Inspector", "Checks structure offline — never sends data", badge = "Local")
        Spacer(Modifier.height(12.dp))
        ObsidianTextField(
          value = inspectInput,
          onValueChange = { inspectInput = it },
          label = "Paste cookie sample to validate format",
          mono = true,
          testTag = "inspect_cookie_input",
        )
        Spacer(Modifier.height(10.dp))
        ObsidianSecondaryButton(
          text = "Analyze Format Locally",
          icon = Icons.Rounded.Key,
          onClick = { vm.inspectCookie(inspectInput) },
          modifier = Modifier.fillMaxWidth(),
          testTag = "analyze_cookie_btn",
        )
        uiState.cookieInspection?.let { r ->
          Spacer(Modifier.height(10.dp))
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(12.dp))
              .background(ObsidianVoid)
              .border(1.dp, if (r.isValidStructure) StatusEmerald.copy(alpha = 0.4f) else SteelBorder, RoundedCornerShape(12.dp))
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            StatusPill(
              text = if (r.isValidStructure) "Valid Structure" else "Issues Detected",
              tone = if (r.isValidStructure) PillTone.LIVE else PillTone.WARN,
            )
            Text("Length: ${r.length} chars • Header: ${if (r.hasWarningHeader) "Present" else "Missing"}", style = MaterialTheme.typography.labelSmall, color = SilverText)
            Text("Preview: ${r.normalizedPreview}", style = MaterialTheme.typography.labelSmall, color = AshDim)
            r.issues.forEach { issue ->
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WarningAmber, null, tint = WarningAmber, modifier = Modifier.size(13.dp))
                Spacer(Modifier.width(5.dp))
                Text(issue, style = MaterialTheme.typography.bodySmall, color = WarningAmber)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TaxResultBox(label: String, value: String, modifier: Modifier = Modifier) {
  Column(
    modifier = modifier
      .clip(RoundedCornerShape(12.dp))
      .background(ObsidianVoid)
      .border(1.dp, SteelBorder, RoundedCornerShape(12.dp))
      .padding(12.dp),
  ) {
    Text(label.uppercase(Locale.US), style = MaterialTheme.typography.labelSmall, color = AshDim)
    Spacer(Modifier.height(4.dp))
    Text(value, style = MaterialTheme.typography.titleLarge, color = SilverText)
  }
}

@Composable
private fun StatMini(label: String, value: String) {
  Column(horizontalAlignment = Alignment.CenterHorizontally) {
    Text(value, style = MaterialTheme.typography.titleSmall, color = SilverText, fontWeight = FontWeight.Bold)
    Text(label, style = MaterialTheme.typography.labelSmall, color = AshDim)
  }
}

@Composable
fun CookieRequiredEmptyCard(
  title: String,
  body: String,
  onConnect: () -> Unit,
) {
  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(bottom = 112.dp),
    contentAlignment = Alignment.Center,
  ) {
    ObsidianCard(modifier = Modifier.fillMaxWidth()) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Box(
          modifier = Modifier
            .size(56.dp)
            .clip(CircleShape)
            .background(SlateElevated)
            .border(1.dp, SteelBorder, CircleShape),
          contentAlignment = Alignment.Center,
        ) {
          Icon(Icons.Rounded.Lock, contentDescription = null, tint = TitaniumMuted, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, color = SilverText)
        Spacer(Modifier.height(6.dp))
        Text(body, style = MaterialTheme.typography.bodySmall, color = AshDim)
        Spacer(Modifier.height(16.dp))
        PlatinumActionButton(
          text = "Sign In on roblox.com",
          icon = Icons.Rounded.Key,
          onClick = onConnect,
          modifier = Modifier.fillMaxWidth(),
          testTag = "locked_connect_btn",
        )
      }
    }
  }
}
