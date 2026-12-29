package com.example.ui.components

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.net.Uri
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.security.SecureCookieVault
import com.example.ui.theme.AshDim
import com.example.ui.theme.CarbonBase
import com.example.ui.theme.GunmetalSurface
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
import kotlinx.coroutines.delay

private const val ROBLOX_LOGIN_URL = "https://www.roblox.com/login"

private fun isAllowedRobloxWebHost(uri: Uri?): Boolean {
  if (uri == null || uri.scheme != "https") return false
  val host = uri.host?.lowercase() ?: return false
  val allowedSuffixes = listOf(
    "roblox.com",
    "rbxcdn.com",
    "arkoselabs.com",
    "funcaptcha.com",
    "hcaptcha.com",
    "robloxlabs.com",
  )
  if (allowedSuffixes.any { host == it || host.endsWith(".$it") }) return true
  if ((host == "www.google.com" || host == "www.gstatic.com") &&
    (uri.path?.contains("recaptcha") == true || host == "www.gstatic.com")
  ) {
    return true
  }
  return false
}

private fun extractRobloSecurityCookie(): String? {
  val cm = CookieManager.getInstance()
  val candidates = listOf(
    cm.getCookie("https://www.roblox.com"),
    cm.getCookie("https://roblox.com"),
    cm.getCookie("https://users.roblox.com"),
  )
  for (cookieStr in candidates) {
    if (cookieStr.isNullOrBlank()) continue
    val match = cookieStr.split(";")
      .map { it.trim() }
      .firstOrNull { it.startsWith(".ROBLOSECURITY=", ignoreCase = true) }
    if (match != null) {
      val value = match.substringAfter("=").trim()
      if (value.length >= 40) return SecureCookieVault.normalizeCookie(value)
    }
  }
  return null
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
fun RobloxLoginWebViewDialog(
  isConnecting: Boolean,
  connectError: String?,
  startUrl: String = ROBLOX_LOGIN_URL,
  settingsOnlyMode: Boolean = false,
  onCookieCaptured: (rawCookie: String, persistEncrypted: Boolean) -> Unit,
  onSwitchToManualCookie: () -> Unit = {},
  onDismiss: () -> Unit,
) {
  var currentUrl by remember { mutableStateOf(startUrl) }
  var progress by remember { mutableIntStateOf(0) }
  var persistEncrypted by remember { mutableStateOf(true) }
  var captureTriggered by remember { mutableStateOf(false) }
  var webViewRef by remember { mutableStateOf<WebView?>(null) }
  var statusNote by remember {
    mutableStateOf(
      if (settingsOnlyMode) "Complete verification directly on roblox.com"
      else "Sign in directly on official roblox.com • password never read by app"
    )
  }

  // Periodically check CookieManager after user completes login + 2FA/CAPTCHA
  LaunchedEffect(settingsOnlyMode, captureTriggered) {
    if (settingsOnlyMode) return@LaunchedEffect
    while (!captureTriggered) {
      delay(1_200L)
      val urlHost = runCatching { Uri.parse(currentUrl).host?.lowercase() }.getOrNull().orEmpty()
      val isOnLogin = currentUrl.contains("/login", ignoreCase = true)
      if (!isOnLogin && urlHost.endsWith("roblox.com")) {
        val found = extractRobloSecurityCookie()
        if (!found.isNullOrBlank()) {
          captureTriggered = true
          statusNote = "Session detected! Verifying account with Roblox API..."
          onCookieCaptured(found, persistEncrypted)
          break
        }
      }
    }
  }

  // Allow retry if verification returned an error
  LaunchedEffect(connectError) {
    if (!connectError.isNullOrBlank()) {
      captureTriggered = false
      statusNote = connectError
    }
  }

  DisposableEffect(Unit) {
    onDispose {
      runCatching {
        webViewRef?.stopLoading()
        webViewRef?.destroy()
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(
      usePlatformDefaultWidth = false,
      dismissOnClickOutside = false,
    ),
  ) {
    Surface(
      modifier = Modifier
        .fillMaxSize()
        .background(ObsidianVoid),
      color = ObsidianVoid,
    ) {
      Column(
        modifier = Modifier
          .fillMaxSize()
          .statusBarsPadding()
          .navigationBarsPadding(),
      ) {
        // Obsidian SSL Browser Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(CarbonBase)
            .border(BorderStroke(0.5.dp, SteelBorder))
            .padding(horizontal = 8.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("close_roblox_webview"),
          ) {
            Icon(Icons.Rounded.Close, contentDescription = "Close login", tint = SilverText)
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .clip(RoundedCornerShape(10.dp))
              .background(ObsidianVoid)
              .border(1.dp, SteelBorder, RoundedCornerShape(10.dp))
              .padding(horizontal = 10.dp, vertical = 6.dp),
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Rounded.Lock,
                contentDescription = "HTTPS",
                tint = StatusEmerald,
                modifier = Modifier.size(13.dp),
              )
              Spacer(Modifier.width(5.dp))
              Text(
                text = if (settingsOnlyMode) "roblox.com • Account Verification" else "roblox.com/login • Official HTTPS",
                style = MaterialTheme.typography.labelSmall,
                color = SilverText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text = statusNote,
              style = MaterialTheme.typography.labelSmall,
              color = if (!connectError.isNullOrBlank()) WarningAmber else AshDim,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
          IconButton(
            onClick = { webViewRef?.reload() },
            modifier = Modifier.testTag("reload_roblox_webview"),
          ) {
            Icon(Icons.Rounded.Refresh, contentDescription = "Reload page", tint = TitaniumMuted)
          }
        }

        AnimatedVisibility(visible = progress in 1..99 || isConnecting) {
          LinearProgressIndicator(
            progress = { if (isConnecting) 0.85f else progress / 100f },
            color = PlatinumAccent,
            trackColor = SlateElevated,
            modifier = Modifier
              .fillMaxWidth()
              .height(3.dp),
          )
        }

        // Security Notice Strip
        if (!settingsOnlyMode) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(WarningAmberContainer)
              .border(BorderStroke(0.5.dp, WarningAmberBorder))
              .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(Icons.Rounded.WarningAmber, null, tint = WarningAmber, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(8.dp))
            Text(
              text = "You log in directly on Roblox's page. RbxForge never sees or stores your password.",
              style = MaterialTheme.typography.labelSmall,
              color = WarningAmber,
              modifier = Modifier.weight(1f),
            )
          }
        }

        // WebView
        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
          AndroidView(
            factory = { ctx ->
              WebView(ctx).apply {
                if (!settingsOnlyMode) {
                  // Start clean so the user can choose which account to sign into
                  val cm = CookieManager.getInstance()
                  cm.setAcceptCookie(true)
                  cm.setAcceptThirdPartyCookies(this, true)
                }
                settings.apply {
                  javaScriptEnabled = true
                  domStorageEnabled = true
                  allowFileAccess = false
                  allowContentAccess = false
                  mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                  useWideViewPort = true
                  loadWithOverviewMode = true
                  setSupportZoom(true)
                  builtInZoomControls = true
                  displayZoomControls = false
                }
                webChromeClient = object : WebChromeClient() {
                  override fun onProgressChanged(view: WebView?, newProgress: Int) {
                    progress = newProgress
                  }
                }
                webViewClient = object : WebViewClient() {
                  override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean {
                    val uri = request?.url
                    return !isAllowedRobloxWebHost(uri)
                  }

                  override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                    if (!url.isNullOrBlank()) currentUrl = url
                  }

                  override fun onPageFinished(view: WebView?, url: String?) {
                    if (!url.isNullOrBlank()) currentUrl = url
                    CookieManager.getInstance().flush()
                    if (!settingsOnlyMode && !captureTriggered) {
                      val onLogin = url?.contains("/login", ignoreCase = true) == true
                      if (!onLogin) {
                        val found = extractRobloSecurityCookie()
                        if (!found.isNullOrBlank()) {
                          captureTriggered = true
                          statusNote = "Session captured! Loading your account..."
                          onCookieCaptured(found, persistEncrypted)
                        }
                      }
                    }
                  }
                }
                webViewRef = this
                loadUrl(startUrl)
              }
            },
            modifier = Modifier.fillMaxSize(),
          )
        }

        // Bottom Controls Bar
        if (!settingsOnlyMode) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(CarbonBase)
              .border(BorderStroke(0.5.dp, SteelBorder))
              .padding(horizontal = 14.dp, vertical = 10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Save session encrypted (Keystore)", style = MaterialTheme.typography.titleSmall, color = SilverText)
                Text(
                  if (persistEncrypted) "AES-256-GCM local only" else "RAM only • wiped on app exit",
                  style = MaterialTheme.typography.labelSmall,
                  color = AshDim,
                )
              }
              Switch(
                checked = persistEncrypted,
                onCheckedChange = { persistEncrypted = it },
                colors = SwitchDefaults.colors(
                  checkedThumbColor = ObsidianVoid,
                  checkedTrackColor = PlatinumAccent,
                  uncheckedThumbColor = TitaniumMuted,
                  uncheckedTrackColor = GunmetalSurface,
                ),
              )
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              PlatinumActionButton(
                text = if (isConnecting) "Verifying..." else "Finish & Connect",
                loading = isConnecting,
                icon = Icons.Rounded.Lock,
                onClick = {
                  val found = extractRobloSecurityCookie()
                  if (!found.isNullOrBlank()) {
                    captureTriggered = true
                    onCookieCaptured(found, persistEncrypted)
                  } else {
                    statusNote = "Not signed in yet. Complete login on roblox.com first."
                  }
                },
                modifier = Modifier.weight(1f),
                testTag = "finish_roblox_login_btn",
              )
              ObsidianSecondaryButton(
                text = "Cookie",
                icon = Icons.Rounded.Key,
                onClick = onSwitchToManualCookie,
                testTag = "switch_manual_cookie_btn",
              )
            }
          }
        }
      }
    }
  }
}
