package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.components.ConnectCookieSheet
import com.example.ui.components.CookieWarningDialog
import com.example.ui.components.FloatingObsidianNavBar
import com.example.ui.screens.AutoScreen
import com.example.ui.screens.ChangersScreen
import com.example.ui.screens.SafetyScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.screens.VaultScreen
import com.example.ui.state.AppTab
import com.example.ui.state.RbxForgeViewModel
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.DangerCrimson
import com.example.ui.theme.DangerCrimsonBorder
import com.example.ui.theme.DangerCrimsonContainer
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.RbxForgeTheme
import com.example.ui.theme.SilverText
import com.example.ui.theme.StatusEmerald
import com.example.ui.theme.StatusEmeraldBorder
import com.example.ui.theme.StatusEmeraldContainer
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      RbxForgeTheme {
        RbxForgeRoot()
      }
    }
  }
}

@Composable
private fun RbxForgeRoot(vm: RbxForgeViewModel = viewModel()) {
  val uiState by vm.uiState.collectAsStateWithLifecycle()
  val savedAccounts by vm.savedAccounts.collectAsStateWithLifecycle()
  val automationRules by vm.automationRules.collectAsStateWithLifecycle()
  val actionLogs by vm.actionLogs.collectAsStateWithLifecycle()
  val bioPresets by vm.bioPresets.collectAsStateWithLifecycle()
  val protectedItems by vm.protectedItems.collectAsStateWithLifecycle()

  // Handle back button on secondary tabs to return to Vault home
  BackHandler(enabled = uiState.selectedTab != AppTab.VAULT && !uiState.showConnectSheet && !uiState.showWarningModal) {
    vm.selectTab(AppTab.VAULT)
  }

  // Auto-dismiss feedback toast banner
  LaunchedEffect(uiState.feedback?.id) {
    if (uiState.feedback != null) {
      delay(3_200L)
      vm.dismissFeedback()
    }
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(Color(0xFF101014), ObsidianVoid, CarbonBase)
        )
      )
  ) {
    Box(
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
      AnimatedContent(
        targetState = uiState.selectedTab,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "root_tab_transition",
        modifier = Modifier.fillMaxSize(),
      ) { tab ->
        when (tab) {
          AppTab.VAULT -> VaultScreen(
            uiState = uiState,
            savedAccounts = savedAccounts,
            onOpenConnect = { vm.openConnectSheet() },
            onOpenWarning = { vm.openWarningModal() },
            onRefresh = { vm.refreshActiveAccount() },
            onSwitchAccount = { vm.switchAccount(it) },
            onRemoveAccount = { id, name -> vm.removeAccount(id, name) },
            onPanicWipe = { vm.panicWipeVault() },
            onNavigateTab = { vm.selectTab(it) },
          )

          AppTab.TOOLS -> ToolsScreen(
            uiState = uiState,
            protectedItems = protectedItems,
            vm = vm,
            onOpenConnect = { vm.openConnectSheet() },
          )

          AppTab.CHANGERS -> ChangersScreen(
            uiState = uiState,
            vm = vm,
            onOpenConnect = { vm.openConnectSheet() },
          )

          AppTab.AUTO -> AutoScreen(
            uiState = uiState,
            rules = automationRules,
            bioPresets = bioPresets,
            logs = actionLogs,
            vm = vm,
            onOpenConnect = { vm.openConnectSheet() },
          )

          AppTab.SAFETY -> SafetyScreen(
            uiState = uiState,
            onOpenWarning = { vm.openWarningModal() },
            onInvalidateServerSession = { vm.invalidateActiveSessionOnServer() },
            onPanicWipe = { vm.panicWipeVault() },
          )
        }
      }
    }

    // Floating Feedback Toast
    AnimatedVisibility(
      visible = uiState.feedback != null,
      enter = slideInVertically { -it } + fadeIn(),
      exit = slideOutVertically { -it } + fadeOut(),
      modifier = Modifier
        .align(Alignment.TopCenter)
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(horizontal = 20.dp, vertical = 12.dp),
    ) {
      uiState.feedback?.let { fb ->
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(if (fb.isError) DangerCrimsonContainer else StatusEmeraldContainer)
            .border(
              1.dp,
              if (fb.isError) DangerCrimsonBorder else StatusEmeraldBorder,
              RoundedCornerShape(14.dp),
            )
            .padding(horizontal = 14.dp, vertical = 12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Icon(
            if (fb.isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle,
            contentDescription = null,
            tint = if (fb.isError) DangerCrimson else StatusEmerald,
            modifier = Modifier.size(18.dp),
          )
          Spacer(Modifier.width(8.dp))
          Text(
            text = fb.message,
            style = MaterialTheme.typography.bodySmall,
            color = SilverText,
          )
        }
      }
    }

    // Floating Obsidian Bottom Navigation Bar
    FloatingObsidianNavBar(
      selectedTab = uiState.selectedTab,
      engineActive = uiState.engineActive,
      onSelect = { vm.selectTab(it) },
      modifier = Modifier.align(Alignment.BottomCenter),
    )
  }

  // Cookie Security Warning Gate Modal
  if (uiState.showWarningModal) {
    CookieWarningDialog(
      canDismiss = uiState.warningAcknowledged,
      onAcknowledge = { vm.acknowledgeWarning() },
      onDismiss = { vm.closeWarningModal() },
    )
  }

  // Primary In-App roblox.com Login WebView
  if (uiState.showLoginWebView) {
    com.example.ui.components.RobloxLoginWebViewDialog(
      isConnecting = uiState.isConnecting,
      connectError = uiState.connectError,
      onCookieCaptured = { raw, persist -> vm.connectCookie(raw, persist) },
      onSwitchToManualCookie = { vm.switchFromWebViewToManualCookie() },
      onDismiss = { vm.closeLoginWebView() },
    )
  }

  // Official roblox.com Account Settings WebView (for 2FA/Captcha challenges)
  if (uiState.showAccountWebView) {
    com.example.ui.components.RobloxLoginWebViewDialog(
      isConnecting = false,
      connectError = null,
      startUrl = "https://www.roblox.com/my/account#!/info",
      settingsOnlyMode = true,
      onCookieCaptured = { _, _ -> },
      onDismiss = { vm.closeAccountSettingsWebView() },
    )
  }

  // Optional Manual Cookie Fallback Sheet
  if (uiState.showConnectSheet) {
    ConnectCookieSheet(
      isConnecting = uiState.isConnecting,
      errorText = uiState.connectError,
      onConnect = { raw, persist -> vm.connectCookie(raw, persist) },
      onDismiss = { vm.closeConnectSheet() },
    )
  }

  // One-Time Password Confirmation Dialog for Sensitive APIs
  uiState.passwordPrompt?.let { spec ->
    com.example.ui.components.PasswordConfirmDialog(
      spec = spec,
      isBusy = uiState.changerBusy,
      onDismiss = { vm.dismissPasswordPrompt() },
    )
  }
}
