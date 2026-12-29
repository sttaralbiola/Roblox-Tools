package com.example.ui.screens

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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonRemove
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import com.example.data.model.FollowingInfo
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

@Composable
fun FollowingManagerSection(
  uiState: MainUiState,
  protectedItems: List<ProtectedItemEntity>,
  vm: RbxForgeViewModel,
  onOpenConnect: () -> Unit,
) {
  if (uiState.activeSnapshot == null) {
    CookieRequiredEmptyCard(
      title = "Following Manager Locked",
      body = "Sign in on roblox.com inside the app to inspect following, protect favorites, and run throttled bulk unfollows.",
      onConnect = onOpenConnect,
    )
    return
  }

  val protectedIds = remember(protectedItems) {
    protectedItems.filter { it.itemType == RbxForgeDatabase.TYPE_FOLLOWING }.map { it.itemId }.toSet()
  }
  var search by remember { mutableStateOf("") }
  val selectedIds = remember { mutableStateListOf<Long>() }
  var confirmBulk by remember { mutableStateOf(false) }

  val filtered = remember(uiState.followings, search) {
    uiState.followings.filter {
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
          SectionHeader(
            title = "Following Cleaner",
            subtitle = "${uiState.followings.size} loaded • ${protectedIds.size} protected",
            modifier = Modifier.weight(1f),
          )
          ObsidianSecondaryButton(
            text = if (uiState.followingsLoading) "..." else "Load",
            icon = Icons.Rounded.Refresh,
            enabled = !uiState.followingsLoading,
            onClick = { vm.loadFollowings() },
            testTag = "load_followings_btn",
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
              testTag = "select_all_following_btn",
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
              modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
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
            ObsidianSecondaryButton(
              text = "Unfollow Selected (${selectedIds.size})",
              icon = Icons.Rounded.PersonRemove,
              tint = DangerCrimson,
              borderColor = DangerCrimsonBorder,
              containerColor = DangerCrimsonContainer,
              onClick = { confirmBulk = true },
              modifier = Modifier.fillMaxWidth(),
              testTag = "bulk_unfollow_btn",
            )
          }
        }
        uiState.followingsError?.let {
          Spacer(Modifier.height(8.dp))
          Text(it, style = MaterialTheme.typography.bodySmall, color = DangerCrimson)
        }
      }
    }

    if (filtered.isEmpty() && !uiState.followingsLoading) {
      item {
        ObsidianCard {
          Text(
            "Tap \"Load\" to fetch accounts you follow. Tap the shield icon to protect anyone from bulk/auto unfollow.",
            style = MaterialTheme.typography.bodyMedium,
            color = AshDim,
          )
        }
      }
    } else {
      items(filtered.size, key = { filtered[it].userId }) { idx ->
        val u: FollowingInfo = filtered[idx]
        val isProtected = u.userId in protectedIds
        val checked = u.userId in selectedIds && !isProtected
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
              if (checked) selectedIds.remove(u.userId) else selectedIds.add(u.userId)
            }
            .padding(horizontal = 6.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Checkbox(
            checked = checked,
            enabled = !isProtected,
            onCheckedChange = {
              if (it) selectedIds.add(u.userId) else selectedIds.remove(u.userId)
            },
            colors = CheckboxDefaults.colors(checkedColor = PlatinumAccent, checkmarkColor = ObsidianVoid),
          )
          Box(
            modifier = Modifier.size(40.dp).clip(CircleShape).background(CarbonBase),
            contentAlignment = Alignment.Center,
          ) {
            if (u.avatarUrl.isNotBlank()) {
              AsyncImage(u.avatarUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
              Icon(Icons.Rounded.AccountCircle, null, tint = AshDim)
            }
          }
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(u.displayName, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
              "@${u.username}${if (isProtected) " • Protected" else if (u.isBanned) " • Terminated" else ""}",
              style = MaterialTheme.typography.labelSmall,
              color = if (isProtected) StatusEmerald else if (u.isBanned) DangerCrimson else AshDim,
            )
          }
          IconButton(
            onClick = {
              selectedIds.remove(u.userId)
              vm.toggleProtectFollowing(u.userId, u.username, u.displayName)
            },
          ) {
            Icon(
              Icons.Rounded.Shield,
              contentDescription = if (isProtected) "Unprotect ${u.username}" else "Protect ${u.username}",
              tint = if (isProtected) StatusEmerald else AshDim,
              modifier = Modifier.size(20.dp),
            )
          }
          IconButton(
            enabled = !isProtected,
            onClick = { vm.unfollowSingle(u) },
          ) {
            Icon(
              Icons.Rounded.PersonRemove,
              contentDescription = "Unfollow ${u.username}",
              tint = if (isProtected) AshDim.copy(alpha = 0.4f) else DangerCrimson,
              modifier = Modifier.size(20.dp),
            )
          }
        }
      }
    }
  }

  if (confirmBulk) {
    val count = selectedIds.size
    AlertDialog(
      onDismissRequest = { confirmBulk = false },
      containerColor = CarbonBase,
      titleContentColor = SilverText,
      textContentColor = TitaniumMuted,
      title = { Text("Unfollow $count Users?") },
      text = { Text("Runs safely at 1.4s per request and automatically skips Protected accounts. Stops immediately if Roblox sends HTTP 429.") },
      confirmButton = {
        TextButton(onClick = {
          confirmBulk = false
          val targets = uiState.followings.filter { it.userId in selectedIds }
          selectedIds.clear()
          vm.bulkUnfollow(targets)
        }) {
          Text("Unfollow", color = DangerCrimson, fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(onClick = { confirmBulk = false }) { Text("Cancel", color = TitaniumMuted) }
      },
    )
  }
}

@Composable
fun ProtectedWhitelistSection(
  protectedItems: List<ProtectedItemEntity>,
  vm: RbxForgeViewModel,
) {
  var selectedType by remember { mutableStateOf(RbxForgeDatabase.TYPE_USER) }
  var idInput by remember { mutableStateOf("") }
  var labelInput by remember { mutableStateOf("") }

  val filtered = remember(protectedItems, selectedType) {
    protectedItems.filter { it.itemType == selectedType }
  }

  LazyColumn(
    contentPadding = PaddingValues(bottom = 112.dp),
    verticalArrangement = Arrangement.spacedBy(10.dp),
  ) {
    item {
      ObsidianCard {
        SectionHeader(
          title = "Protected Whitelist",
          subtitle = "Shielded users, groups & following are skipped by ALL bulk and auto actions",
          badge = "${protectedItems.size} Saved",
        )
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          listOf(
            RbxForgeDatabase.TYPE_USER to "Users",
            RbxForgeDatabase.TYPE_GROUP to "Groups",
            RbxForgeDatabase.TYPE_FOLLOWING to "Following",
          ).forEach { (type, label) ->
            val active = selectedType == type
            val count = protectedItems.count { it.itemType == type }
            ObsidianSecondaryButton(
              text = "$label ($count)",
              containerColor = if (active) PlatinumAccent else SlateElevated,
              tint = if (active) ObsidianVoid else SilverText,
              onClick = { selectedType = type },
              modifier = Modifier.weight(1f),
              testTag = "protected_tab_${type.lowercase()}",
            )
          }
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          ObsidianTextField(
            value = idInput,
            onValueChange = { idInput = it.filter(Char::isDigit) },
            label = "Roblox ID",
            mono = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(0.45f),
            testTag = "protected_add_id_input",
          )
          ObsidianTextField(
            value = labelInput,
            onValueChange = { labelInput = it },
            label = "Label (optional)",
            modifier = Modifier.weight(0.55f),
          )
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          PlatinumActionButton(
            text = "Add Protected",
            icon = Icons.Rounded.Add,
            enabled = idInput.toLongOrNull() != null,
            onClick = {
              val id = idInput.toLongOrNull() ?: return@PlatinumActionButton
              vm.addProtectedManual(selectedType, id, labelInput.trim())
              idInput = ""
              labelInput = ""
            },
            modifier = Modifier.weight(1f),
            testTag = "protected_add_btn",
          )
          if (filtered.isNotEmpty()) {
            ObsidianSecondaryButton(
              text = "Clear",
              tint = DangerCrimson,
              borderColor = DangerCrimsonBorder,
              onClick = { vm.clearProtectedByType(selectedType) },
            )
          }
        }
      }
    }

    if (filtered.isEmpty()) {
      item {
        ObsidianCard {
          Text(
            "No protected entries in this category yet. Tap the shield icon in Friends, Following, or Groups — or add an ID above.",
            style = MaterialTheme.typography.bodyMedium,
            color = AshDim,
          )
        }
      }
    } else {
      items(filtered, key = { "${it.itemType}_${it.itemId}" }) { item ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GraphiteCard)
            .border(1.dp, StatusEmerald.copy(alpha = 0.4f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(Icons.Rounded.Shield, null, tint = StatusEmerald, modifier = Modifier.size(20.dp))
          Spacer(Modifier.width(10.dp))
          Column(modifier = Modifier.weight(1f)) {
            Text(item.label, style = MaterialTheme.typography.titleSmall, color = SilverText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              Text(item.subtitle, style = MaterialTheme.typography.labelSmall, color = AshDim)
              StatusPill("ID ${item.itemId}", PillTone.NEUTRAL)
            }
          }
          IconButton(onClick = { vm.removeProtectedItem(item.itemType, item.itemId) }) {
            Icon(Icons.Rounded.DeleteOutline, contentDescription = "Remove protection", tint = DangerCrimson, modifier = Modifier.size(20.dp))
          }
        }
      }
    }
  }
}
