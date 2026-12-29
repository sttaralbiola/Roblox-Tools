package com.example.ui.state

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.RbxForgeApp
import com.example.data.local.ActionLogEntity
import com.example.data.local.AutomationRuleEntity
import com.example.data.local.BioPresetEntity
import com.example.data.local.ProtectedItemEntity
import com.example.data.local.RbxForgeDatabase
import com.example.data.local.SavedAccountEntity
import com.example.data.model.AccountSnapshot
import com.example.data.model.ApiResult
import com.example.data.model.AssetDetails
import com.example.data.model.BadgeInfo
import com.example.data.model.BirthdateInfo
import com.example.data.model.CookieInspection
import com.example.data.model.FollowingInfo
import com.example.data.model.FriendInfo
import com.example.data.model.FriendRequestInfo
import com.example.data.model.GameDetails
import com.example.data.model.GamePassInfo
import com.example.data.model.GroupMembership
import com.example.data.model.OutfitInfo
import com.example.data.model.PingResult
import com.example.data.model.PublicGroupDetails
import com.example.data.model.PublicServerInfo
import com.example.data.model.RobloxUserLookup
import com.example.data.model.SocialLinksInfo
import com.example.data.model.TransactionItem
import com.example.data.model.UsernameValidation
import com.example.data.security.SecureCookieVault
import com.example.ui.components.PasswordPromptSpec
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

enum class AppTab(val label: String) {
  VAULT("Vault"),
  TOOLS("Tools"),
  CHANGERS("Changers"),
  AUTO("Auto"),
  SAFETY("Safety"),
}

data class BulkProgress(
  val running: Boolean = false,
  val taskLabel: String = "",
  val completed: Int = 0,
  val total: Int = 0,
  val failed: Int = 0,
)

data class FeedbackBanner(
  val message: String,
  val isError: Boolean = false,
  val id: Long = System.currentTimeMillis(),
)

data class MainUiState(
  val selectedTab: AppTab = AppTab.VAULT,
  val warningAcknowledged: Boolean = false,
  val showWarningModal: Boolean = false,
  val showLoginWebView: Boolean = false,
  val showAccountWebView: Boolean = false,
  val showConnectSheet: Boolean = false,
  val passwordPrompt: PasswordPromptSpec? = null,
  val lastChallengeHint: Boolean = false,
  val currentBirthdate: BirthdateInfo? = null,
  val birthdateLoading: Boolean = false,
  val birthdateCooldownSeconds: Int = 0,
  val lastBirthdateRateLimited: Boolean = false,
  val socialLinks: SocialLinksInfo? = null,
  val activeSnapshot: AccountSnapshot? = null,
  val isConnecting: Boolean = false,
  val isRefreshing: Boolean = false,
  val connectError: String? = null,
  val activeMaskedCookie: String? = null,
  val isPersistedSession: Boolean = false,
  val feedback: FeedbackBanner? = null,

  // Public Tools
  val userLookupLoading: Boolean = false,
  val userLookupResult: RobloxUserLookup? = null,
  val userLookupError: String? = null,

  val usernameCheckLoading: Boolean = false,
  val usernameCheckResult: UsernameValidation? = null,
  val usernameCheckError: String? = null,

  val gameLookupLoading: Boolean = false,
  val gameLookupResult: GameDetails? = null,
  val gameLookupError: String? = null,

  val assetLookupLoading: Boolean = false,
  val assetLookupResult: AssetDetails? = null,
  val assetLookupError: String? = null,

  val badgesLoading: Boolean = false,
  val userBadges: List<BadgeInfo> = emptyList(),
  val badgesError: String? = null,

  val serversLoading: Boolean = false,
  val publicServers: List<PublicServerInfo> = emptyList(),
  val serversError: String? = null,

  val passesLoading: Boolean = false,
  val gamePasses: List<GamePassInfo> = emptyList(),

  val groupLookupLoading: Boolean = false,
  val publicGroupResult: PublicGroupDetails? = null,
  val groupLookupError: String? = null,

  val transactionsLoading: Boolean = false,
  val transactions: List<TransactionItem> = emptyList(),
  val transactionsError: String? = null,
  val transactionsType: String = "Sale",

  val wearingLoading: Boolean = false,
  val wearingAssetIds: List<Long> = emptyList(),

  val pingLoading: Boolean = false,
  val pingResults: List<PingResult> = emptyList(),

  val cookieInspection: CookieInspection? = null,

  // Authenticated Managers
  val friendsLoading: Boolean = false,
  val friends: List<FriendInfo> = emptyList(),
  val friendsError: String? = null,

  val requestsLoading: Boolean = false,
  val friendRequests: List<FriendRequestInfo> = emptyList(),
  val requestsError: String? = null,

  val groupsLoading: Boolean = false,
  val groups: List<GroupMembership> = emptyList(),
  val groupsError: String? = null,

  val followingsLoading: Boolean = false,
  val followings: List<FollowingInfo> = emptyList(),
  val followingsError: String? = null,

  val outfitsLoading: Boolean = false,
  val outfits: List<OutfitInfo> = emptyList(),
  val outfitsError: String? = null,

  val changerBusy: Boolean = false,
  val bulkProgress: BulkProgress = BulkProgress(),
  val engineActive: Boolean = false,
  val activeAutomationCount: Int = 0,
  val lastKnownRobux: Long? = null,
)

class RbxForgeViewModel(application: Application) : AndroidViewModel(application) {
  private val app = application as RbxForgeApp
  private val db = app.database
  private val vault = app.cookieVault
  private val api = app.apiClient

  private val _uiState = MutableStateFlow(
    MainUiState(
      warningAcknowledged = vault.isWarningAcknowledged(),
      showWarningModal = !vault.isWarningAcknowledged(),
    )
  )
  val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

  val savedAccounts: StateFlow<List<SavedAccountEntity>> =
    db.savedAccountDao().observeAccounts()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val automationRules: StateFlow<List<AutomationRuleEntity>> =
    db.automationRuleDao().observeRules()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val actionLogs: StateFlow<List<ActionLogEntity>> =
    db.actionLogDao().observeRecent()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val bioPresets: StateFlow<List<BioPresetEntity>> =
    db.bioPresetDao().observePresets()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val protectedItems: StateFlow<List<ProtectedItemEntity>> =
    db.protectedItemDao().observeAll()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private var automationLoopJob: Job? = null
  private var bulkJob: Job? = null
  private var birthdateCooldownJob: Job? = null
  private val bioRotationIndex = ConcurrentHashMap<String, Int>()
  private val lastTickSeconds = ConcurrentHashMap<String, Long>()

  init {
    viewModelScope.launch {
      seedDefaultAutomationRules()
      restoreLastActiveSession()
      startAutomationScheduler()
    }
  }

  private suspend fun seedDefaultAutomationRules() {
    val defaults = listOf(
      AutomationRuleEntity(
        id = RULE_AUTO_ACCEPT,
        title = "Auto-Accept Requests",
        description = "Accepts pending friend requests matching optional keyword filter (leave blank for all).",
        isEnabled = false,
        intervalSeconds = 60,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_AUTO_DECLINE,
        title = "Auto-Decline Requests",
        description = "Declines incoming friend requests whose name contains comma-separated keywords (blank = all).",
        isEnabled = false,
        intervalSeconds = 60,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_BIO_ROTATOR,
        title = "Auto Bio Rotator",
        description = "Cycles through your saved Bio Presets on schedule using accountinformation API.",
        isEnabled = false,
        intervalSeconds = 600,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_SESSION_MONITOR,
        title = "Session & Robux Monitor",
        description = "Periodically validates your cookie and logs Robux balance changes or session expiry.",
        isEnabled = false,
        intervalSeconds = 180,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_SALES_WATCH,
        title = "Robux Sales Watcher",
        description = "Checks recent incoming Robux sales via economy API and logs new transactions.",
        isEnabled = false,
        intervalSeconds = 240,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_AUTO_UNFRIEND,
        title = "Auto-Unfriend Unprotected",
        description = "Removes up to 3 friends per cycle. Always skips Protected Users. Auto-pauses on 429.",
        isEnabled = false,
        intervalSeconds = 180,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_AUTO_UNFOLLOW,
        title = "Auto-Unfollow Unprotected",
        description = "Unfollows up to 3 users per cycle. Always skips Protected Following. Auto-pauses on 429.",
        isEnabled = false,
        intervalSeconds = 180,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
      AutomationRuleEntity(
        id = RULE_AUTO_LEAVE_GROUPS,
        title = "Auto-Leave Unprotected Groups",
        description = "Leaves up to 2 groups per cycle. Skips Protected Groups & owned groups (rank 255).",
        isEnabled = false,
        intervalSeconds = 240,
        configText = "",
        lastRunAt = 0L,
        runCount = 0,
        lastStatus = "Idle",
      ),
    )
    db.automationRuleDao().insertDefaults(defaults)
  }

  private suspend fun restoreLastActiveSession() {
    val lastId = vault.getLastActiveUserId() ?: return
    val cookie = vault.getCookie(lastId) ?: return
    val persisted = vault.hasPersistedCookie(lastId)
    _uiState.update {
      it.copy(
        isRefreshing = true,
        activeMaskedCookie = SecureCookieVault.maskCookie(cookie),
        isPersistedSession = persisted,
      )
    }
    when (val res = api.verifyCookieAndFetchSnapshot(cookie)) {
      is ApiResult.Success -> {
        val snap = res.data
        _uiState.update {
          it.copy(
            activeSnapshot = snap,
            lastKnownRobux = snap.robuxBalance,
            isRefreshing = false,
          )
        }
        saveAccountCache(snap, persisted)
        log("OK", "VAULT", "users/authenticated", "Restored encrypted session for @${snap.username}")
      }
      is ApiResult.Error -> {
        _uiState.update { it.copy(isRefreshing = false) }
        log("WARN", "VAULT", "users/authenticated", "Saved session check failed: ${res.message}")
      }
    }
  }

  fun selectTab(tab: AppTab) {
    _uiState.update { it.copy(selectedTab = tab) }
  }

  fun acknowledgeWarning() {
    vault.setWarningAcknowledged(true)
    _uiState.update { it.copy(warningAcknowledged = true, showWarningModal = false) }
    viewModelScope.launch {
      log("INFO", "SAFETY", "local", "User acknowledged .ROBLOSECURITY risk notice.")
    }
  }

  fun openWarningModal() {
    _uiState.update { it.copy(showWarningModal = true) }
  }

  fun closeWarningModal() {
    if (_uiState.value.warningAcknowledged) {
      _uiState.update { it.copy(showWarningModal = false) }
    }
  }

  fun openLoginWebView() {
    if (!_uiState.value.warningAcknowledged) {
      _uiState.update { it.copy(showWarningModal = true) }
      return
    }
    _uiState.update { it.copy(showLoginWebView = true, showConnectSheet = false, connectError = null) }
  }

  fun closeLoginWebView() {
    _uiState.update { it.copy(showLoginWebView = false, connectError = null) }
  }

  fun switchFromWebViewToManualCookie() {
    _uiState.update { it.copy(showLoginWebView = false, showConnectSheet = true, connectError = null) }
  }

  fun openAccountSettingsWebView() {
    _uiState.update { it.copy(showAccountWebView = true) }
  }

  fun closeAccountSettingsWebView() {
    _uiState.update { it.copy(showAccountWebView = false, lastChallengeHint = false) }
  }

  fun openConnectSheet() {
    if (!_uiState.value.warningAcknowledged) {
      _uiState.update { it.copy(showWarningModal = true) }
      return
    }
    // Primary flow is in-app login directly on roblox.com
    _uiState.update { it.copy(showLoginWebView = true, connectError = null) }
  }

  fun openManualCookieSheet() {
    if (!_uiState.value.warningAcknowledged) {
      _uiState.update { it.copy(showWarningModal = true) }
      return
    }
    _uiState.update { it.copy(showConnectSheet = true, showLoginWebView = false, connectError = null) }
  }

  fun closeConnectSheet() {
    _uiState.update { it.copy(showConnectSheet = false, connectError = null) }
  }

  fun dismissPasswordPrompt() {
    _uiState.update { it.copy(passwordPrompt = null) }
  }

  fun requestPasswordPrompt(spec: PasswordPromptSpec) {
    _uiState.update { it.copy(passwordPrompt = spec) }
  }

  fun dismissFeedback() {
    _uiState.update { it.copy(feedback = null) }
  }

  private fun notifyUser(message: String, isError: Boolean = false) {
    _uiState.update { it.copy(feedback = FeedbackBanner(message, isError)) }
  }

  private suspend fun log(level: String, category: String, endpoint: String, message: String) {
    db.actionLogDao().insert(
      ActionLogEntity(
        timestamp = System.currentTimeMillis(),
        level = level,
        category = category,
        endpoint = endpoint,
        message = message,
      )
    )
  }

  private suspend fun saveAccountCache(snap: AccountSnapshot, persisted: Boolean) {
    db.savedAccountDao().upsert(
      SavedAccountEntity(
        userId = snap.userId,
        username = snap.username,
        displayName = snap.displayName,
        avatarUrl = snap.avatarUrl,
        lastRobux = snap.robuxBalance,
        isPremium = snap.isPremium,
        lastVerifiedAt = System.currentTimeMillis(),
        persistedEncrypted = persisted,
      )
    )
  }

  private fun getActiveCookieOrNotify(): Pair<Long, String>? {
    val uid = _uiState.value.activeSnapshot?.userId
    if (uid == null) {
      notifyUser("Connect a Roblox cookie in Vault first.", isError = true)
      return null
    }
    val ck = vault.getCookie(uid)
    if (ck.isNullOrBlank()) {
      notifyUser("Session cookie unavailable. Reconnect in Vault.", isError = true)
      return null
    }
    return uid to ck
  }

  // ---------- Vault & Multi-Account ----------

  fun inspectCookie(raw: String) {
    val report = SecureCookieVault.inspectFormat(raw)
    _uiState.update { it.copy(cookieInspection = report) }
  }

  fun connectCookie(rawInput: String, persistEncrypted: Boolean) {
    val cleaned = SecureCookieVault.normalizeCookie(rawInput)
    if (cleaned.length < 40) {
      _uiState.update { it.copy(connectError = "Cookie appears invalid or too short. Copy the full .ROBLOSECURITY value.") }
      return
    }
    viewModelScope.launch {
      _uiState.update { it.copy(isConnecting = true, connectError = null) }
      when (val res = api.verifyCookieAndFetchSnapshot(cleaned)) {
        is ApiResult.Success -> {
          val snap = res.data
          vault.storeCookie(snap.userId, cleaned, persistEncrypted)
          vault.setLastActiveUserId(snap.userId)
          saveAccountCache(snap, persistEncrypted)
          _uiState.update {
            it.copy(
              isConnecting = false,
              showConnectSheet = false,
              showLoginWebView = false,
              activeSnapshot = snap,
              lastKnownRobux = snap.robuxBalance,
              activeMaskedCookie = SecureCookieVault.maskCookie(cleaned),
              isPersistedSession = persistEncrypted,
              friends = emptyList(),
              friendRequests = emptyList(),
              groups = emptyList(),
              followings = emptyList(),
              outfits = emptyList(),
              currentBirthdate = null,
              socialLinks = null,
              lastChallengeHint = false,
              lastBirthdateRateLimited = false,
            )
          }
          val mode = if (persistEncrypted) "encrypted local vault" else "memory-only session"
          log("OK", "VAULT", "users/authenticated", "Connected @${snap.username} (${snap.userId}) in $mode")
          notifyUser("Connected @${snap.username}")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(isConnecting = false, connectError = res.message) }
          log("ERR", "VAULT", "users/authenticated", res.message)
        }
      }
    }
  }

  fun switchAccount(account: SavedAccountEntity) {
    val cookie = vault.getCookie(account.userId)
    if (cookie.isNullOrBlank()) {
      notifyUser("No local cookie stored for @${account.username}. Please reconnect.", isError = true)
      return
    }
    viewModelScope.launch {
      vault.setLastActiveUserId(account.userId)
      _uiState.update {
        it.copy(
          isRefreshing = true,
          activeMaskedCookie = SecureCookieVault.maskCookie(cookie),
          isPersistedSession = vault.hasPersistedCookie(account.userId),
        )
      }
      when (val res = api.verifyCookieAndFetchSnapshot(cookie)) {
        is ApiResult.Success -> {
          val snap = res.data
          saveAccountCache(snap, vault.hasPersistedCookie(account.userId))
          _uiState.update {
            it.copy(
              isRefreshing = false,
              activeSnapshot = snap,
              lastKnownRobux = snap.robuxBalance,
              friends = emptyList(),
              friendRequests = emptyList(),
              groups = emptyList(),
              followings = emptyList(),
              outfits = emptyList(),
            )
          }
          log("OK", "VAULT", "users/authenticated", "Switched active session to @${snap.username}")
          notifyUser("Switched to @${snap.username}")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(isRefreshing = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "VAULT", "switch", res.message)
        }
      }
    }
  }

  fun removeAccount(userId: Long, username: String) {
    viewModelScope.launch {
      vault.removeCookie(userId)
      db.savedAccountDao().deleteById(userId)
      if (_uiState.value.activeSnapshot?.userId == userId) {
        vault.setLastActiveUserId(null)
        _uiState.update {
          it.copy(
            activeSnapshot = null,
            activeMaskedCookie = null,
            isPersistedSession = false,
            friends = emptyList(),
            friendRequests = emptyList(),
            groups = emptyList(),
            followings = emptyList(),
            outfits = emptyList(),
          )
        }
      }
      log("INFO", "VAULT", "local", "Removed @$username from local vault.")
      notifyUser("Removed @$username")
    }
  }

  fun refreshActiveAccount() {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true) }
      when (val res = api.verifyCookieAndFetchSnapshot(cookie)) {
        is ApiResult.Success -> {
          val snap = res.data
          val prev = _uiState.value.lastKnownRobux
          saveAccountCache(snap, vault.hasPersistedCookie(snap.userId))
          _uiState.update {
            it.copy(
              isRefreshing = false,
              activeSnapshot = snap,
              lastKnownRobux = snap.robuxBalance,
            )
          }
          val deltaText = if (prev != null && prev != snap.robuxBalance) {
            val d = snap.robuxBalance - prev
            " (delta ${if (d > 0) "+$d" else "$d"} R$)"
          } else ""
          log("OK", "VAULT", "refresh", "Refreshed @${snap.username}: ${snap.robuxBalance} R$$deltaText")
          notifyUser("Account refreshed")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(isRefreshing = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "VAULT", "refresh", res.message)
        }
      }
    }
  }

  fun invalidateActiveSessionOnServer() {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    val name = _uiState.value.activeSnapshot?.username ?: "$uid"
    viewModelScope.launch {
      _uiState.update { it.copy(isRefreshing = true) }
      when (val res = api.logoutSession(cookie)) {
        is ApiResult.Success -> {
          vault.removeCookie(uid)
          db.savedAccountDao().deleteById(uid)
          vault.setLastActiveUserId(null)
          db.automationRuleDao().disableAll()
          _uiState.update {
            it.copy(
              isRefreshing = false,
              activeSnapshot = null,
              activeMaskedCookie = null,
              isPersistedSession = false,
              friends = emptyList(),
              friendRequests = emptyList(),
              groups = emptyList(),
              followings = emptyList(),
              outfits = emptyList(),
            )
          }
          log("WARN", "SAFETY", "auth/v2/logout", "Invalidated session for @$name on Roblox servers.")
          notifyUser("Session invalidated and removed.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(isRefreshing = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "SAFETY", "auth/v2/logout", res.message)
        }
      }
    }
  }

  fun panicWipeVault() {
    viewModelScope.launch {
      bulkJob?.cancel()
      vault.panicWipe()
      db.savedAccountDao().clearAll()
      db.automationRuleDao().disableAll()
      db.actionLogDao().clearAll()
      _uiState.update {
        it.copy(
          activeSnapshot = null,
          activeMaskedCookie = null,
          isPersistedSession = false,
          friends = emptyList(),
          friendRequests = emptyList(),
          groups = emptyList(),
          followings = emptyList(),
          outfits = emptyList(),
          cookieInspection = null,
          bulkProgress = BulkProgress(),
        )
      }
      log("WARN", "SAFETY", "local", "Panic wipe executed. All local encrypted cookies purged.")
      notifyUser("All local cookies and vault cache wiped.")
    }
  }

  // ---------- Public Tools ----------

  fun lookupUser(username: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(userLookupLoading = true, userLookupError = null) }
      when (val res = api.lookupUserByUsername(username)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(userLookupLoading = false, userLookupResult = res.data) }
          log("OK", "TOOLS", "users/usernames", "Looked up @${res.data.username} (${res.data.userId})")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(userLookupLoading = false, userLookupError = res.message, userLookupResult = null) }
        }
      }
    }
  }

  fun checkUsernameAvailability(username: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(usernameCheckLoading = true, usernameCheckError = null) }
      when (val res = api.validateUsername(username)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(usernameCheckLoading = false, usernameCheckResult = res.data) }
          log("INFO", "TOOLS", "auth/validate", "Checked \"$username\": ${res.data.message}")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(usernameCheckLoading = false, usernameCheckError = res.message, usernameCheckResult = null) }
        }
      }
    }
  }

  fun inspectGame(placeId: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(gameLookupLoading = true, gameLookupError = null) }
      when (val res = api.inspectGameByPlaceId(placeId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(gameLookupLoading = false, gameLookupResult = res.data) }
          log("OK", "TOOLS", "games/v1/games", "Inspected game \"${res.data.name}\" (${res.data.playing} playing)")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(gameLookupLoading = false, gameLookupError = res.message, gameLookupResult = null) }
        }
      }
    }
  }

  fun inspectAsset(assetId: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(assetLookupLoading = true, assetLookupError = null) }
      when (val res = api.inspectAsset(assetId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(assetLookupLoading = false, assetLookupResult = res.data) }
          log("OK", "TOOLS", "economy/assets", "Inspected asset \"${res.data.name}\"")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(assetLookupLoading = false, assetLookupError = res.message, assetLookupResult = null) }
        }
      }
    }
  }

  fun runApiPing() {
    viewModelScope.launch {
      _uiState.update { it.copy(pingLoading = true) }
      val results = api.measureApiPing()
      _uiState.update { it.copy(pingLoading = false, pingResults = results) }
      val avg = results.filter { it.reachable }.map { it.latencyMs }.takeIf { it.isNotEmpty() }?.average()?.toInt() ?: 0
      log("INFO", "TOOLS", "ping", "Completed Roblox API RTT check (avg ${avg}ms)")
    }
  }

  // ---------- Authenticated Managers ----------

  fun loadFriends() {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(friendsLoading = true, friendsError = null) }
      when (val res = api.fetchFriends(cookie, uid)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(friendsLoading = false, friends = res.data) }
          log("OK", "TOOLS", "friends/list", "Loaded ${res.data.size} friends.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(friendsLoading = false, friendsError = res.message) }
        }
      }
    }
  }

  fun unfriendSingle(friend: FriendInfo) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      when (val res = api.unfriendUser(cookie, friend.userId)) {
        is ApiResult.Success -> {
          _uiState.update { state ->
            state.copy(friends = state.friends.filterNot { it.userId == friend.userId })
          }
          notifyUser("Unfriended @${friend.username}")
          log("OK", "TOOLS", "friends/unfriend", "Unfriended @${friend.username}")
        }
        is ApiResult.Error -> {
          notifyUser(res.message, isError = true)
          log("ERR", "TOOLS", "friends/unfriend", res.message)
        }
      }
    }
  }

  fun bulkUnfriend(targets: List<FriendInfo>) {
    if (targets.isEmpty()) return
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    if (_uiState.value.bulkProgress.running) return
    bulkJob = viewModelScope.launch {
      val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_USER).toSet()
      val filtered = targets.filterNot { it.userId in protectedIds }
      val skipped = targets.size - filtered.size
      if (filtered.isEmpty()) {
        notifyUser("All selected friends are Protected.")
        return@launch
      }
      var done = 0
      var failed = 0
      _uiState.update {
        it.copy(bulkProgress = BulkProgress(true, "Bulk Unfriend", 0, filtered.size, 0))
      }
      for (f in filtered) {
        if (!isActive) break
        when (val res = api.unfriendUser(cookie, f.userId)) {
          is ApiResult.Success -> {
            _uiState.update { st -> st.copy(friends = st.friends.filterNot { it.userId == f.userId }) }
            log("OK", "BULK", "friends/unfriend", "Removed @${f.username}")
          }
          is ApiResult.Error -> {
            failed++
            log("WARN", "BULK", "friends/unfriend", "@${f.username}: ${res.message}")
            if (res.httpCode == 429) {
              notifyUser(res.message, isError = true)
              break
            }
          }
        }
        done++
        _uiState.update {
          it.copy(bulkProgress = BulkProgress(true, "Bulk Unfriend", done, filtered.size, failed))
        }
        delay(1_400L) // Safe rate-limit throttle
      }
      _uiState.update {
        it.copy(bulkProgress = BulkProgress(false, "Bulk Unfriend", done, filtered.size, failed))
      }
      val skipNote = if (skipped > 0) ", $skipped protected skipped" else ""
      notifyUser("Bulk unfriend done: $done processed, $failed failed$skipNote.")
    }
  }

  fun stopBulkTask() {
    bulkJob?.cancel()
    bulkJob = null
    _uiState.update { it.copy(bulkProgress = it.bulkProgress.copy(running = false)) }
    viewModelScope.launch { log("WARN", "BULK", "queue", "Bulk operation stopped by user.") }
  }

  fun loadFriendRequests() {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(requestsLoading = true, requestsError = null) }
      when (val res = api.fetchFriendRequests(cookie)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(requestsLoading = false, friendRequests = res.data) }
          log("OK", "TOOLS", "friends/requests", "Loaded ${res.data.size} pending requests.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(requestsLoading = false, requestsError = res.message) }
        }
      }
    }
  }

  fun handleFriendRequest(req: FriendRequestInfo, accept: Boolean) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      val res = if (accept) api.acceptFriendRequest(cookie, req.userId)
      else api.declineFriendRequest(cookie, req.userId)
      when (res) {
        is ApiResult.Success -> {
          _uiState.update { st ->
            st.copy(friendRequests = st.friendRequests.filterNot { it.userId == req.userId })
          }
          val verb = if (accept) "Accepted" else "Declined"
          notifyUser("$verb @${req.username}")
          log("OK", "TOOLS", if (accept) "friends/accept" else "friends/decline", "$verb @${req.username}")
        }
        is ApiResult.Error -> {
          notifyUser(res.message, isError = true)
          log("ERR", "TOOLS", "friends/request", res.message)
        }
      }
    }
  }

  fun bulkHandleRequests(accept: Boolean) {
    val targets = _uiState.value.friendRequests
    if (targets.isEmpty()) {
      notifyUser("No pending requests loaded.", isError = true)
      return
    }
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    if (_uiState.value.bulkProgress.running) return
    val label = if (accept) "Bulk Accept Requests" else "Bulk Decline Requests"
    bulkJob = viewModelScope.launch {
      var done = 0
      var failed = 0
      _uiState.update { it.copy(bulkProgress = BulkProgress(true, label, 0, targets.size, 0)) }
      for (req in targets) {
        if (!isActive) break
        val res = if (accept) api.acceptFriendRequest(cookie, req.userId)
        else api.declineFriendRequest(cookie, req.userId)
        when (res) {
          is ApiResult.Success -> {
            _uiState.update { st ->
              st.copy(friendRequests = st.friendRequests.filterNot { it.userId == req.userId })
            }
          }
          is ApiResult.Error -> {
            failed++
            if (res.httpCode == 429) {
              notifyUser("Rate limited (429). Queue paused.", isError = true)
              break
            }
          }
        }
        done++
        _uiState.update { it.copy(bulkProgress = BulkProgress(true, label, done, targets.size, failed)) }
        delay(900L)
      }
      _uiState.update { it.copy(bulkProgress = BulkProgress(false, label, done, targets.size, failed)) }
      log("OK", "BULK", "friends/requests", "$label complete: $done/$failed failed")
      notifyUser("$label finished ($done processed).")
    }
  }

  fun loadGroups() {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(groupsLoading = true, groupsError = null) }
      when (val res = api.fetchGroups(cookie, uid)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(groupsLoading = false, groups = res.data) }
          log("OK", "TOOLS", "groups/roles", "Loaded ${res.data.size} groups.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(groupsLoading = false, groupsError = res.message) }
        }
      }
    }
  }

  fun leaveGroup(group: GroupMembership) {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_GROUP).toSet()
      if (group.groupId in protectedIds) {
        notifyUser("\"${group.name}\" is Protected. Remove shield first to leave.", isError = true)
        return@launch
      }
      when (val res = api.leaveGroup(cookie, group.groupId, uid)) {
        is ApiResult.Success -> {
          _uiState.update { st -> st.copy(groups = st.groups.filterNot { it.groupId == group.groupId }) }
          notifyUser("Left ${group.name}")
          log("OK", "TOOLS", "groups/leave", "Left group ${group.name} (${group.groupId})")
        }
        is ApiResult.Error -> {
          notifyUser(res.message, isError = true)
          log("ERR", "TOOLS", "groups/leave", res.message)
        }
      }
    }
  }

  fun bulkLeaveGroups(targets: List<GroupMembership>) {
    if (targets.isEmpty()) return
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    if (_uiState.value.bulkProgress.running) return
    bulkJob = viewModelScope.launch {
      val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_GROUP).toSet()
      val filtered = targets.filterNot { it.groupId in protectedIds || it.roleRank >= 255 }
      val skipped = targets.size - filtered.size
      if (filtered.isEmpty()) {
        notifyUser("All selected groups are Protected or owned by you.")
        return@launch
      }
      var done = 0
      var failed = 0
      _uiState.update { it.copy(bulkProgress = BulkProgress(true, "Bulk Leave Groups", 0, filtered.size, 0)) }
      for (g in filtered) {
        if (!isActive) break
        when (val res = api.leaveGroup(cookie, g.groupId, uid)) {
          is ApiResult.Success -> {
            _uiState.update { st -> st.copy(groups = st.groups.filterNot { it.groupId == g.groupId }) }
            log("OK", "BULK", "groups/leave", "Left ${g.name}")
          }
          is ApiResult.Error -> {
            failed++
            log("WARN", "BULK", "groups/leave", "${g.name}: ${res.message}")
            if (res.httpCode == 429) {
              notifyUser(res.message, isError = true)
              break
            }
          }
        }
        done++
        _uiState.update { it.copy(bulkProgress = BulkProgress(true, "Bulk Leave Groups", done, filtered.size, failed)) }
        delay(1_600L)
      }
      _uiState.update { it.copy(bulkProgress = BulkProgress(false, "Bulk Leave Groups", done, filtered.size, failed)) }
      val skipNote = if (skipped > 0) ", $skipped protected/owned skipped" else ""
      notifyUser("Bulk leave done: $done processed, $failed failed$skipNote.")
    }
  }

  // ---------- Following Manager ----------

  fun loadFollowings() {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(followingsLoading = true, followingsError = null) }
      when (val res = api.fetchFollowings(cookie, uid)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(followingsLoading = false, followings = res.data) }
          log("OK", "TOOLS", "friends/followings", "Loaded ${res.data.size} following.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(followingsLoading = false, followingsError = res.message) }
        }
      }
    }
  }

  fun unfollowSingle(target: FollowingInfo) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_FOLLOWING).toSet()
      if (target.userId in protectedIds) {
        notifyUser("@${target.username} is Protected. Remove shield first.", isError = true)
        return@launch
      }
      when (val res = api.unfollowUser(cookie, target.userId)) {
        is ApiResult.Success -> {
          _uiState.update { st -> st.copy(followings = st.followings.filterNot { it.userId == target.userId }) }
          notifyUser("Unfollowed @${target.username}")
          log("OK", "TOOLS", "friends/unfollow", "Unfollowed @${target.username}")
        }
        is ApiResult.Error -> {
          notifyUser(res.message, isError = true)
          log("ERR", "TOOLS", "friends/unfollow", res.message)
        }
      }
    }
  }

  fun bulkUnfollow(targets: List<FollowingInfo>) {
    if (targets.isEmpty()) return
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    if (_uiState.value.bulkProgress.running) return
    bulkJob = viewModelScope.launch {
      val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_FOLLOWING).toSet()
      val filtered = targets.filterNot { it.userId in protectedIds }
      val skipped = targets.size - filtered.size
      if (filtered.isEmpty()) {
        notifyUser("All selected following are Protected.")
        return@launch
      }
      var done = 0
      var failed = 0
      _uiState.update { it.copy(bulkProgress = BulkProgress(true, "Bulk Unfollow", 0, filtered.size, 0)) }
      for (u in filtered) {
        if (!isActive) break
        when (val res = api.unfollowUser(cookie, u.userId)) {
          is ApiResult.Success -> {
            _uiState.update { st -> st.copy(followings = st.followings.filterNot { it.userId == u.userId }) }
            log("OK", "BULK", "friends/unfollow", "Unfollowed @${u.username}")
          }
          is ApiResult.Error -> {
            failed++
            log("WARN", "BULK", "friends/unfollow", "@${u.username}: ${res.message}")
            if (res.httpCode == 429) {
              notifyUser(res.message, isError = true)
              break
            }
          }
        }
        done++
        _uiState.update { it.copy(bulkProgress = BulkProgress(true, "Bulk Unfollow", done, filtered.size, failed)) }
        delay(1_400L)
      }
      _uiState.update { it.copy(bulkProgress = BulkProgress(false, "Bulk Unfollow", done, filtered.size, failed)) }
      val skipNote = if (skipped > 0) ", $skipped protected skipped" else ""
      notifyUser("Bulk unfollow done: $done processed, $failed failed$skipNote.")
    }
  }

  // ---------- Protected Whitelist ----------

  fun toggleProtectUser(userId: Long, username: String, displayName: String) {
    viewModelScope.launch {
      val existing = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_USER)
      if (userId in existing) {
        db.protectedItemDao().delete(RbxForgeDatabase.TYPE_USER, userId)
        notifyUser("Unprotected friend @$username")
      } else {
        db.protectedItemDao().upsert(
          ProtectedItemEntity(
            itemType = RbxForgeDatabase.TYPE_USER,
            itemId = userId,
            label = displayName.ifBlank { username },
            subtitle = "@$username",
            addedAt = System.currentTimeMillis(),
          )
        )
        notifyUser("Protected friend @$username")
      }
    }
  }

  fun toggleProtectGroup(groupId: Long, name: String, roleName: String) {
    viewModelScope.launch {
      val existing = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_GROUP)
      if (groupId in existing) {
        db.protectedItemDao().delete(RbxForgeDatabase.TYPE_GROUP, groupId)
        notifyUser("Unprotected group \"$name\"")
      } else {
        db.protectedItemDao().upsert(
          ProtectedItemEntity(
            itemType = RbxForgeDatabase.TYPE_GROUP,
            itemId = groupId,
            label = name,
            subtitle = "Role: $roleName",
            addedAt = System.currentTimeMillis(),
          )
        )
        notifyUser("Protected group \"$name\"")
      }
    }
  }

  fun toggleProtectFollowing(userId: Long, username: String, displayName: String) {
    viewModelScope.launch {
      val existing = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_FOLLOWING)
      if (userId in existing) {
        db.protectedItemDao().delete(RbxForgeDatabase.TYPE_FOLLOWING, userId)
        notifyUser("Unprotected following @$username")
      } else {
        db.protectedItemDao().upsert(
          ProtectedItemEntity(
            itemType = RbxForgeDatabase.TYPE_FOLLOWING,
            itemId = userId,
            label = displayName.ifBlank { username },
            subtitle = "@$username",
            addedAt = System.currentTimeMillis(),
          )
        )
        notifyUser("Protected following @$username")
      }
    }
  }

  fun addProtectedManual(itemType: String, itemId: Long, label: String) {
    viewModelScope.launch {
      db.protectedItemDao().upsert(
        ProtectedItemEntity(
          itemType = itemType,
          itemId = itemId,
          label = label.ifBlank { "ID $itemId" },
          subtitle = "ID $itemId",
          addedAt = System.currentTimeMillis(),
        )
      )
      notifyUser("Added to Protected list.")
    }
  }

  fun removeProtectedItem(itemType: String, itemId: Long) {
    viewModelScope.launch {
      db.protectedItemDao().delete(itemType, itemId)
      notifyUser("Removed from Protected list.")
    }
  }

  fun clearProtectedByType(itemType: String) {
    viewModelScope.launch {
      db.protectedItemDao().clearType(itemType)
      notifyUser("Cleared Protected $itemType list.")
    }
  }

  // ---------- New Power Tools Actions ----------

  fun loadUserBadges(userId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(badgesLoading = true, badgesError = null) }
      when (val res = api.fetchUserBadges(userId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(badgesLoading = false, userBadges = res.data) }
          log("OK", "TOOLS", "badges/v1", "Loaded ${res.data.size} badges for user $userId")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(badgesLoading = false, badgesError = res.message) }
        }
      }
    }
  }

  fun loadPublicServers(placeId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(serversLoading = true, serversError = null) }
      when (val res = api.fetchPublicServers(placeId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(serversLoading = false, publicServers = res.data) }
          log("OK", "TOOLS", "games/servers", "Loaded ${res.data.size} public servers for place $placeId")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(serversLoading = false, serversError = res.message) }
        }
      }
    }
  }

  fun loadGamePasses(universeId: Long) {
    viewModelScope.launch {
      _uiState.update { it.copy(passesLoading = true) }
      when (val res = api.fetchGamePasses(universeId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(passesLoading = false, gamePasses = res.data) }
          log("OK", "TOOLS", "games/game-passes", "Loaded ${res.data.size} game passes.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(passesLoading = false) }
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  fun lookupPublicGroup(groupId: String) {
    viewModelScope.launch {
      _uiState.update { it.copy(groupLookupLoading = true, groupLookupError = null) }
      when (val res = api.lookupPublicGroup(groupId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(groupLookupLoading = false, publicGroupResult = res.data) }
          log("OK", "TOOLS", "groups/v1", "Inspected group ${res.data.name} (${res.data.groupId})")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(groupLookupLoading = false, groupLookupError = res.message, publicGroupResult = null) }
        }
      }
    }
  }

  fun loadTransactions(type: String = _uiState.value.transactionsType) {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(transactionsLoading = true, transactionsError = null, transactionsType = type) }
      when (val res = api.fetchTransactions(cookie, uid, type)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(transactionsLoading = false, transactions = res.data) }
          log("OK", "ECONOMY", "economy/transactions", "Loaded ${res.data.size} $type entries.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(transactionsLoading = false, transactionsError = res.message) }
        }
      }
    }
  }

  fun loadCurrentlyWearing() {
    val uid = _uiState.value.activeSnapshot?.userId ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(wearingLoading = true) }
      when (val res = api.fetchCurrentlyWearing(uid)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(wearingLoading = false, wearingAssetIds = res.data) }
          log("OK", "AVATAR", "currently-wearing", "Loaded ${res.data.size} equipped asset IDs.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(wearingLoading = false) }
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  fun redrawAvatarThumbnail() {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.redrawAvatarThumbnail(cookie)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "AVATAR", "redraw-thumbnail", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "AVATAR", "redraw-thumbnail", res.message)
        }
      }
    }
  }

  fun pauseAllAutomations() {
    viewModelScope.launch {
      db.automationRuleDao().disableAll()
      log("INFO", "AUTO", "engine", "All automation rules paused.")
      notifyUser("All automations paused.")
    }
  }

  // ---------- Sensitive Account Changers (13+ & Password-Protected) ----------

  fun loadBirthdate() {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(birthdateLoading = true) }
      when (val res = api.fetchBirthdate(cookie)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(birthdateLoading = false, currentBirthdate = res.data) }
          log("OK", "ACCOUNT", "birthdate", "Loaded current birthdate from Roblox.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(birthdateLoading = false) }
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  fun isAgeAtLeast13(month: Int, day: Int, year: Int): Boolean {
    val now = Calendar.getInstance()
    val currY = now.get(Calendar.YEAR)
    val currM = now.get(Calendar.MONTH) + 1
    val currD = now.get(Calendar.DAY_OF_MONTH)
    var age = currY - year
    if (currM < month || (currM == month && currD < day)) age--
    return age >= 13
  }

  fun requestUpdateBirthdate(month: Int, day: Int, year: Int) {
    if (month !in 1..12 || day !in 1..31 || year < 1920) {
      notifyUser("Enter a valid birthdate (MM / DD / YYYY).", isError = true)
      return
    }
    if (!isAgeAtLeast13(month, day, year)) {
      notifyUser("13+ Only: Roblox restricts changing birthdates below age 13 or from under-13 accounts.", isError = true)
      return
    }
    requestPasswordPrompt(
      PasswordPromptSpec(
        title = "Confirm Birthdate Change",
        subtitle = "New birthdate: $year-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')} (13+)",
        notice = "VERY IMPORTANT NOTICE:\n• Roblox only allows birthdate changes on eligible 13+ accounts.\n• Accounts set under 13 cannot bypass parental controls or age locks via API.\n• Using a false birthdate can restrict or lock your account.\n• Roblox may require your password or 2FA challenge to complete this change.",
        confirmLabel = "Update Birthdate",
        isDestructive = false,
        onConfirm = { password -> executeUpdateBirthdate(month, day, year, password) },
      )
    )
  }

  private fun startBirthdateCooldown(seconds: Int) {
    val safeSec = seconds.coerceIn(15, 300)
    birthdateCooldownJob?.cancel()
    birthdateCooldownJob = viewModelScope.launch {
      for (remaining in safeSec downTo 1) {
        _uiState.update { it.copy(birthdateCooldownSeconds = remaining) }
        delay(1_000L)
      }
      _uiState.update { it.copy(birthdateCooldownSeconds = 0) }
    }
  }

  private fun executeUpdateBirthdate(month: Int, day: Int, year: Int, password: String) {
    if (_uiState.value.birthdateCooldownSeconds > 0) {
      notifyUser("Cooldown active (${_uiState.value.birthdateCooldownSeconds}s left) to avoid HTTP 429.", isError = true)
      return
    }
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateBirthdate(cookie, month, day, year, password)) {
        is ApiResult.Success -> {
          _uiState.update {
            it.copy(
              changerBusy = false,
              passwordPrompt = null,
              currentBirthdate = com.example.data.model.BirthdateInfo(month, day, year),
              lastChallengeHint = false,
              lastBirthdateRateLimited = false,
            )
          }
          notifyUser(res.data)
          log("OK", "ACCOUNT", "birthdate", "Updated account birthdate.")
        }
        is ApiResult.Error -> {
          val hit429 = res.httpCode == 429
          if (hit429) {
            startBirthdateCooldown(res.retryAfterSeconds ?: 60)
          }
          _uiState.update {
            it.copy(
              changerBusy = false,
              passwordPrompt = null,
              lastChallengeHint = res.challengeRequired,
              lastBirthdateRateLimited = hit429,
            )
          }
          notifyUser(res.message, isError = true)
          log(if (hit429) "WARN" else "ERR", "ACCOUNT", "birthdate", res.message)
        }
      }
    }
  }

  fun requestUpdateEmail(newEmail: String) {
    val clean = newEmail.trim()
    if (!clean.contains("@") || !clean.contains(".")) {
      notifyUser("Enter a valid email address.", isError = true)
      return
    }
    requestPasswordPrompt(
      PasswordPromptSpec(
        title = "Confirm Email Change",
        subtitle = "New email: $clean",
        notice = "VERY IMPORTANT NOTICE:\n• Roblox requires your current password to update account email.\n• A verification link will be sent to the new address.\n• Your account may be placed in a temporary security hold if email changes repeatedly.",
        confirmLabel = "Update Email",
        isDestructive = true,
        onConfirm = { password -> executeUpdateEmail(clean, password) },
      )
    )
  }

  private fun executeUpdateEmail(email: String, password: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateEmail(cookie, email, password)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false, passwordPrompt = null, lastChallengeHint = false) }
          notifyUser(res.data)
          log("OK", "ACCOUNT", "email", "Submitted email change request.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, passwordPrompt = null, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
          log("ERR", "ACCOUNT", "email", res.message)
        }
      }
    }
  }

  fun requestChangePassword(newPassword: String) {
    if (newPassword.length < 8) {
      notifyUser("New password must be at least 8 characters.", isError = true)
      return
    }
    requestPasswordPrompt(
      PasswordPromptSpec(
        title = "Confirm Password Change",
        subtitle = "Updates your Roblox account password",
        notice = "VERY IMPORTANT NOTICE:\n• Changing your password may invalidate active sessions on all devices including this app.\n• Make sure you remember your new password.\n• Neither your old nor new password is ever stored locally.",
        confirmLabel = "Change Password",
        isDestructive = true,
        onConfirm = { currentPw -> executeChangePassword(currentPw, newPassword) },
      )
    )
  }

  private fun executeChangePassword(currentPw: String, newPw: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.changeAccountPassword(cookie, currentPw, newPw)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false, passwordPrompt = null, lastChallengeHint = false) }
          notifyUser(res.data)
          log("OK", "ACCOUNT", "passwords/change", "Account password updated.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, passwordPrompt = null, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
          log("ERR", "ACCOUNT", "passwords/change", res.message)
        }
      }
    }
  }

  fun requestChangeUsername(newUsername: String) {
    val clean = newUsername.trim()
    if (clean.length !in 3..20) {
      notifyUser("Username must be 3–20 characters.", isError = true)
      return
    }
    requestPasswordPrompt(
      PasswordPromptSpec(
        title = "Confirm Username Change",
        subtitle = "New username: @$clean • Costs R$ 1,000",
        notice = "VERY IMPORTANT NOTICE:\n• Changing a Roblox username costs 1,000 Robux immediately.\n• This action cannot be undone without paying again.\n• Your current password is required by Roblox to authorize the purchase.",
        confirmLabel = "Pay R$ 1,000 & Change",
        isDestructive = true,
        onConfirm = { password -> executeChangeUsername(clean, password) },
      )
    )
  }

  private fun executeChangeUsername(newUsername: String, password: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.changeUsername(cookie, newUsername, password)) {
        is ApiResult.Success -> {
          _uiState.update { st ->
            st.copy(
              changerBusy = false,
              passwordPrompt = null,
              lastChallengeHint = false,
              activeSnapshot = st.activeSnapshot?.copy(username = newUsername),
            )
          }
          notifyUser(res.data)
          log("OK", "ACCOUNT", "auth/usernames", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, passwordPrompt = null, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
          log("ERR", "ACCOUNT", "auth/usernames", res.message)
        }
      }
    }
  }

  fun loadSocialLinks() {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      when (val res = api.fetchSocialLinks(cookie)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(socialLinks = res.data) }
          log("OK", "ACCOUNT", "promotion-channels", "Loaded profile social links.")
        }
        is ApiResult.Error -> {
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  fun updateSocialLinks(links: SocialLinksInfo) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateSocialLinks(cookie, links)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false, socialLinks = links) }
          notifyUser(res.data)
          log("OK", "ACCOUNT", "promotion-channels", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
          log("ERR", "ACCOUNT", "promotion-channels", res.message)
        }
      }
    }
  }

  fun updateMessagePrivacy(level: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updatePrivateMessagePrivacy(cookie, level)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "CHANGER", "private-message-privacy", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  fun updateAppChatPrivacy(level: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateAppChatPrivacy(cookie, level)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "CHANGER", "user-settings/app-chat", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false, lastChallengeHint = res.challengeRequired) }
          notifyUser(res.message, isError = true)
        }
      }
    }
  }

  // ---------- Changers ----------

  fun updateBio(newBio: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateBio(cookie, newBio)) {
        is ApiResult.Success -> {
          _uiState.update { st ->
            st.copy(
              changerBusy = false,
              activeSnapshot = st.activeSnapshot?.copy(description = newBio),
            )
          }
          notifyUser(res.data)
          log("OK", "CHANGER", "accountinformation/description", "Updated bio (${newBio.length} chars)")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "CHANGER", "accountinformation/description", res.message)
        }
      }
    }
  }

  fun updateDisplayName(newName: String) {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateDisplayName(cookie, uid, newName)) {
        is ApiResult.Success -> {
          _uiState.update { st ->
            st.copy(
              changerBusy = false,
              activeSnapshot = st.activeSnapshot?.copy(displayName = newName.trim()),
            )
          }
          notifyUser(res.data)
          log("OK", "CHANGER", "users/display-names", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "CHANGER", "users/display-names", res.message)
        }
      }
    }
  }

  fun updateInventoryPrivacy(level: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateInventoryPrivacy(cookie, level)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "CHANGER", "accountsettings/inventory", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "CHANGER", "accountsettings/inventory", res.message)
        }
      }
    }
  }

  fun updateTradePrivacy(level: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.updateTradePrivacy(cookie, level)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "CHANGER", "accountsettings/trade", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "CHANGER", "accountsettings/trade", res.message)
        }
      }
    }
  }

  fun switchAvatarType(type: String) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.setAvatarType(cookie, type)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.data)
          log("OK", "AVATAR", "set-player-avatar-type", res.data)
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "AVATAR", "set-player-avatar-type", res.message)
        }
      }
    }
  }

  fun applyScalePreset(presetName: String, h: Double, w: Double, head: Double, d: Double, prop: Double, body: Double) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.setAvatarScales(cookie, h, w, head, d, prop, body)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser("Applied \"$presetName\" scale preset.")
          log("OK", "AVATAR", "set-scales", "Applied scale preset: $presetName")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "AVATAR", "set-scales", res.message)
        }
      }
    }
  }

  fun loadOutfits() {
    val (uid, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(outfitsLoading = true, outfitsError = null) }
      when (val res = api.fetchOutfits(cookie, uid)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(outfitsLoading = false, outfits = res.data) }
          log("OK", "AVATAR", "outfits", "Loaded ${res.data.size} saved outfits.")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(outfitsLoading = false, outfitsError = res.message) }
        }
      }
    }
  }

  fun wearOutfit(outfit: OutfitInfo) {
    val (_, cookie) = getActiveCookieOrNotify() ?: return
    viewModelScope.launch {
      _uiState.update { it.copy(changerBusy = true) }
      when (val res = api.wearOutfit(cookie, outfit.outfitId)) {
        is ApiResult.Success -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser("Equipped \"${outfit.name}\"")
          log("OK", "AVATAR", "outfits/wear", "Wore outfit \"${outfit.name}\"")
        }
        is ApiResult.Error -> {
          _uiState.update { it.copy(changerBusy = false) }
          notifyUser(res.message, isError = true)
          log("ERR", "AVATAR", "outfits/wear", res.message)
        }
      }
    }
  }

  // ---------- Bio Presets & Automations ----------

  fun addBioPreset(label: String, content: String) {
    if (content.isBlank()) return
    viewModelScope.launch {
      db.bioPresetDao().insert(
        BioPresetEntity(
          label = label.ifBlank { "Preset" },
          content = content.trim(),
          createdAt = System.currentTimeMillis(),
        )
      )
      notifyUser("Saved bio preset.")
    }
  }

  fun deleteBioPreset(id: Long) {
    viewModelScope.launch {
      db.bioPresetDao().deleteById(id)
    }
  }

  fun toggleAutomationRule(rule: AutomationRuleEntity, enabled: Boolean) {
    if (enabled && _uiState.value.activeSnapshot == null) {
      notifyUser("Connect a cookie in Vault before enabling automations.", isError = true)
      return
    }
    viewModelScope.launch {
      db.automationRuleDao().upsert(
        rule.copy(
          isEnabled = enabled,
          lastStatus = if (enabled) "Armed" else "Idle",
        )
      )
      if (enabled) lastTickSeconds[rule.id] = 0L
      log("INFO", "AUTO", rule.id, "${rule.title} ${if (enabled) "enabled" else "paused"}")
    }
  }

  fun updateAutomationRuleConfig(rule: AutomationRuleEntity, intervalSeconds: Int, configText: String) {
    viewModelScope.launch {
      val safeInterval = intervalSeconds.coerceIn(30, 3600)
      db.automationRuleDao().upsert(
        rule.copy(intervalSeconds = safeInterval, configText = configText.trim())
      )
      notifyUser("Updated ${rule.title} settings.")
    }
  }

  fun runAutomationNow(rule: AutomationRuleEntity) {
    viewModelScope.launch {
      executeAutomationRule(rule, manualTrigger = true)
    }
  }

  fun clearLogs() {
    viewModelScope.launch {
      db.actionLogDao().clearAll()
      notifyUser("Console logs cleared.")
    }
  }

  private fun startAutomationScheduler() {
    automationLoopJob?.cancel()
    automationLoopJob = viewModelScope.launch {
      var elapsedSec = 0L
      while (isActive) {
        delay(5_000L)
        elapsedSec += 5L
        val rules = db.automationRuleDao().getAll()
        val enabledRules = rules.filter { it.isEnabled }
        _uiState.update {
          it.copy(
            engineActive = enabledRules.isNotEmpty() && it.activeSnapshot != null,
            activeAutomationCount = enabledRules.size,
          )
        }
        if (enabledRules.isEmpty() || _uiState.value.activeSnapshot == null) continue
        for (rule in enabledRules) {
          val last = lastTickSeconds[rule.id] ?: 0L
          if (elapsedSec - last >= rule.intervalSeconds) {
            lastTickSeconds[rule.id] = elapsedSec
            executeAutomationRule(rule, manualTrigger = false)
          }
        }
      }
    }
  }

  private suspend fun executeAutomationRule(rule: AutomationRuleEntity, manualTrigger: Boolean) {
    val uid = _uiState.value.activeSnapshot?.userId
    val cookie = uid?.let { vault.getCookie(it) }
    if (uid == null || cookie.isNullOrBlank()) {
      if (manualTrigger) notifyUser("Connect a cookie in Vault first.", isError = true)
      return
    }

    val now = System.currentTimeMillis()
    val statusSummary: String
    when (rule.id) {
      RULE_AUTO_ACCEPT -> {
        val filters = rule.configText.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        when (val res = api.fetchFriendRequests(cookie)) {
          is ApiResult.Success -> {
            val matches = res.data.filter { req ->
              filters.isEmpty() || filters.any { f ->
                req.username.lowercase().contains(f) || req.displayName.lowercase().contains(f)
              }
            }.take(5)
            var accepted = 0
            for (req in matches) {
              if (api.acceptFriendRequest(cookie, req.userId) is ApiResult.Success) {
                accepted++
              }
              delay(400L)
            }
            statusSummary = "Accepted $accepted/${matches.size}"
            log("OK", "AUTO", "auto_accept", "Run complete: $statusSummary")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "auto_accept", res.message)
          }
        }
      }

      RULE_AUTO_DECLINE -> {
        val filters = rule.configText.split(",").map { it.trim().lowercase() }.filter { it.isNotEmpty() }
        when (val res = api.fetchFriendRequests(cookie)) {
          is ApiResult.Success -> {
            val matches = res.data.filter { req ->
              filters.isEmpty() || filters.any { f ->
                req.username.lowercase().contains(f) || req.displayName.lowercase().contains(f)
              }
            }.take(5)
            var declined = 0
            for (req in matches) {
              if (api.declineFriendRequest(cookie, req.userId) is ApiResult.Success) {
                declined++
              }
              delay(400L)
            }
            statusSummary = "Declined $declined/${matches.size}"
            log("OK", "AUTO", "auto_decline", "Run complete: $statusSummary")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "auto_decline", res.message)
          }
        }
      }

      RULE_BIO_ROTATOR -> {
        val presets = db.bioPresetDao().getAll()
        if (presets.isEmpty()) {
          statusSummary = "No bio presets"
          log("WARN", "AUTO", "bio_rotator", "Add at least one Bio Preset in Changers or Auto first.")
        } else {
          val idx = (bioRotationIndex[rule.id] ?: 0) % presets.size
          val chosen = presets[idx]
          bioRotationIndex[rule.id] = (idx + 1) % presets.size
          when (val res = api.updateBio(cookie, chosen.content)) {
            is ApiResult.Success -> {
              _uiState.update { st ->
                st.copy(activeSnapshot = st.activeSnapshot?.copy(description = chosen.content))
              }
              statusSummary = "Set \"${chosen.label}\""
              log("OK", "AUTO", "bio_rotator", "Rotated bio to preset \"${chosen.label}\"")
            }
            is ApiResult.Error -> {
              statusSummary = "Error (${res.httpCode})"
              log("ERR", "AUTO", "bio_rotator", res.message)
            }
          }
        }
      }

      RULE_SESSION_MONITOR -> {
        when (val res = api.verifyCookieAndFetchSnapshot(cookie)) {
          is ApiResult.Success -> {
            val snap = res.data
            val prev = _uiState.value.lastKnownRobux
            val delta = if (prev != null) snap.robuxBalance - prev else 0L
            _uiState.update { it.copy(activeSnapshot = snap, lastKnownRobux = snap.robuxBalance) }
            saveAccountCache(snap, vault.hasPersistedCookie(snap.userId))
            statusSummary = if (delta == 0L) "Valid • ${snap.robuxBalance} R$" else "Delta ${if (delta > 0) "+$delta" else "$delta"} R$"
            log("OK", "AUTO", "session_monitor", "Session valid for @${snap.username} ($statusSummary)")
          }
          is ApiResult.Error -> {
            statusSummary = "Session Alert!"
            log("ERR", "AUTO", "session_monitor", "ALERT: ${res.message}")
          }
        }
      }

      RULE_SALES_WATCH -> {
        when (val res = api.fetchTransactions(cookie, uid, "Sale")) {
          is ApiResult.Success -> {
            _uiState.update { it.copy(transactions = res.data, transactionsType = "Sale") }
            val latest = res.data.firstOrNull()
            statusSummary = if (latest != null) "Last: +${latest.amountRobux} R$" else "No sales yet"
            log("OK", "AUTO", "sales_watch", "Checked ${res.data.size} recent sales ($statusSummary)")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "sales_watch", res.message)
          }
        }
      }

      RULE_AUTO_UNFRIEND -> {
        val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_USER).toSet()
        when (val res = api.fetchFriends(cookie, uid)) {
          is ApiResult.Success -> {
            val targets = res.data.filterNot { it.userId in protectedIds }.take(3)
            var removed = 0
            var hit429 = false
            for (f in targets) {
              when (val ur = api.unfriendUser(cookie, f.userId)) {
                is ApiResult.Success -> {
                  removed++
                  _uiState.update { st -> st.copy(friends = st.friends.filterNot { it.userId == f.userId }) }
                }
                is ApiResult.Error -> {
                  if (ur.httpCode == 429) {
                    hit429 = true
                    break
                  }
                }
              }
              delay(1_400L)
            }
            if (hit429) {
              db.automationRuleDao().upsert(rule.copy(isEnabled = false, lastRunAt = now, runCount = rule.runCount + 1, lastStatus = "Paused (429)"))
              log("WARN", "AUTO", "auto_unfriend", "Paused due to HTTP 429 rate limit.")
              return
            }
            statusSummary = if (targets.isEmpty()) "All friends protected" else "Removed $removed/${targets.size}"
            log("OK", "AUTO", "auto_unfriend", "Run complete: $statusSummary")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "auto_unfriend", res.message)
          }
        }
      }

      RULE_AUTO_UNFOLLOW -> {
        val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_FOLLOWING).toSet()
        when (val res = api.fetchFollowings(cookie, uid)) {
          is ApiResult.Success -> {
            val targets = res.data.filterNot { it.userId in protectedIds }.take(3)
            var removed = 0
            var hit429 = false
            for (u in targets) {
              when (val ur = api.unfollowUser(cookie, u.userId)) {
                is ApiResult.Success -> {
                  removed++
                  _uiState.update { st -> st.copy(followings = st.followings.filterNot { it.userId == u.userId }) }
                }
                is ApiResult.Error -> {
                  if (ur.httpCode == 429) {
                    hit429 = true
                    break
                  }
                }
              }
              delay(1_400L)
            }
            if (hit429) {
              db.automationRuleDao().upsert(rule.copy(isEnabled = false, lastRunAt = now, runCount = rule.runCount + 1, lastStatus = "Paused (429)"))
              log("WARN", "AUTO", "auto_unfollow", "Paused due to HTTP 429 rate limit.")
              return
            }
            statusSummary = if (targets.isEmpty()) "All following protected" else "Unfollowed $removed/${targets.size}"
            log("OK", "AUTO", "auto_unfollow", "Run complete: $statusSummary")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "auto_unfollow", res.message)
          }
        }
      }

      RULE_AUTO_LEAVE_GROUPS -> {
        val protectedIds = db.protectedItemDao().getIdsByType(RbxForgeDatabase.TYPE_GROUP).toSet()
        when (val res = api.fetchGroups(cookie, uid)) {
          is ApiResult.Success -> {
            val targets = res.data.filterNot { it.groupId in protectedIds || it.roleRank >= 255 }.take(2)
            var left = 0
            var hit429 = false
            for (g in targets) {
              when (val lr = api.leaveGroup(cookie, g.groupId, uid)) {
                is ApiResult.Success -> {
                  left++
                  _uiState.update { st -> st.copy(groups = st.groups.filterNot { it.groupId == g.groupId }) }
                }
                is ApiResult.Error -> {
                  if (lr.httpCode == 429) {
                    hit429 = true
                    break
                  }
                }
              }
              delay(1_600L)
            }
            if (hit429) {
              db.automationRuleDao().upsert(rule.copy(isEnabled = false, lastRunAt = now, runCount = rule.runCount + 1, lastStatus = "Paused (429)"))
              log("WARN", "AUTO", "auto_leave_groups", "Paused due to HTTP 429 rate limit.")
              return
            }
            statusSummary = if (targets.isEmpty()) "All groups protected" else "Left $left/${targets.size}"
            log("OK", "AUTO", "auto_leave_groups", "Run complete: $statusSummary")
          }
          is ApiResult.Error -> {
            statusSummary = "Error (${res.httpCode})"
            log("ERR", "AUTO", "auto_leave_groups", res.message)
          }
        }
      }

      else -> statusSummary = "Unknown"
    }

    db.automationRuleDao().upsert(
      rule.copy(
        lastRunAt = now,
        runCount = rule.runCount + 1,
        lastStatus = statusSummary,
      )
    )
    if (manualTrigger) {
      notifyUser("${rule.title}: $statusSummary")
    }
  }

  override fun onCleared() {
    super.onCleared()
    automationLoopJob?.cancel()
    bulkJob?.cancel()
    birthdateCooldownJob?.cancel()
  }

  companion object {
    const val RULE_AUTO_ACCEPT = "auto_accept_requests"
    const val RULE_AUTO_DECLINE = "auto_decline_spam"
    const val RULE_BIO_ROTATOR = "bio_rotator"
    const val RULE_SESSION_MONITOR = "session_monitor"
    const val RULE_SALES_WATCH = "sales_watch"
    const val RULE_AUTO_UNFRIEND = "auto_unfriend_unprotected"
    const val RULE_AUTO_UNFOLLOW = "auto_unfollow_unprotected"
    const val RULE_AUTO_LEAVE_GROUPS = "auto_leave_unprotected_groups"
  }
}
