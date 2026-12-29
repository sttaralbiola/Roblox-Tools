package com.example.data.network

import com.example.data.model.AccountSnapshot
import com.example.data.model.ApiResult
import com.example.data.model.AssetDetails
import com.example.data.model.BadgeInfo
import com.example.data.model.BirthdateInfo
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
import java.io.IOException
import java.net.URLEncoder
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

class RobloxApiClient {
  private val jsonMediaType = "application/json; charset=utf-8".toMediaType()
  private val cachedCsrfToken = AtomicReference<String?>(null)
  private val lastRetryAfterSeconds = AtomicReference<Int?>(null)

  private val client = OkHttpClient.Builder()
    .connectTimeout(15, TimeUnit.SECONDS)
    .readTimeout(20, TimeUnit.SECONDS)
    .writeTimeout(20, TimeUnit.SECONDS)
    .followRedirects(false)
    .addInterceptor { chain ->
      val req = chain.request()
      val host = req.url.host.lowercase()
      val isHttps = req.url.isHttps
      val allowedHost = host == "roblox.com" || host.endsWith(".roblox.com")
      if (!isHttps || !allowedHost) {
        throw IOException("Blocked request to non-official host")
      }
      chain.proceed(req)
    }
    .build()

  private fun sanitizeError(code: Int, body: String): String {
    val apiMessage = runCatching {
      val root = JSONObject(body)
      val errors = root.optJSONArray("errors")
      if (errors != null && errors.length() > 0) {
        errors.getJSONObject(0).optString("message").takeIf { it.isNotBlank() }
      } else {
        root.optString("message").takeIf { it.isNotBlank() }
      }
    }.getOrNull()
    val retrySec = lastRetryAfterSeconds.get()
    return when {
      code == 429 && retrySec != null && retrySec > 0 ->
        "Rate Limited (429): Too many requests. Wait about ${retrySec}s before trying again."
      code == 429 ->
        "Rate Limited (429): Roblox throttled this request. Wait 1–2 minutes or update directly on roblox.com."
      !apiMessage.isNullOrBlank() -> "HTTP $code: $apiMessage"
      code == 401 -> "Unauthorized (401): Session expired. Please sign in again."
      code == 403 -> "Forbidden (403): Verification challenge, CSRF, or permission required."
      code == 404 -> "Not Found (404): Resource does not exist."
      else -> "Request failed (HTTP $code)."
    }
  }

  private fun executeWithOptionalCsrf(
    url: String,
    method: String = "GET",
    jsonBody: String? = null,
    cookie: String? = null,
  ): Pair<Int, String> {
    fun buildRequest(csrf: String?): Request {
      val builder = Request.Builder()
        .url(url)
        .header("Accept", "application/json")
        .header("User-Agent", "Mozilla/5.0 (Android) RbxForge/1.0")
      if (!cookie.isNullOrBlank()) {
        val clean = SecureCookieVault.normalizeCookie(cookie)
        builder.header("Cookie", ".ROBLOSECURITY=$clean")
      }
      if (!csrf.isNullOrBlank()) {
        builder.header("X-CSRF-TOKEN", csrf)
      }
      when (method) {
        "GET" -> builder.get()
        "POST" -> builder.post((jsonBody ?: "{}").toRequestBody(jsonMediaType))
        "PATCH" -> builder.patch((jsonBody ?: "{}").toRequestBody(jsonMediaType))
        "DELETE" -> {
          if (jsonBody != null) {
            builder.delete(jsonBody.toRequestBody(jsonMediaType))
          } else {
            builder.delete()
          }
        }
      }
      return builder.build()
    }

    val isMutation = method != "GET"
    val firstCsrf = if (isMutation) cachedCsrfToken.get() else null
    lastRetryAfterSeconds.set(null)
    client.newCall(buildRequest(firstCsrf)).execute().use { response ->
      val body = response.body?.string().orEmpty()
      val headerCsrf = response.header("x-csrf-token")
      if (response.code == 429) {
        lastRetryAfterSeconds.set(response.header("Retry-After")?.trim()?.toIntOrNull())
      }
      if (isMutation && response.code == 403 && !headerCsrf.isNullOrBlank()) {
        cachedCsrfToken.set(headerCsrf)
        client.newCall(buildRequest(headerCsrf)).execute().use { retryResponse ->
          val retryBody = retryResponse.body?.string().orEmpty()
          retryResponse.header("x-csrf-token")?.let { cachedCsrfToken.set(it) }
          if (retryResponse.code == 429) {
            lastRetryAfterSeconds.set(retryResponse.header("Retry-After")?.trim()?.toIntOrNull())
          }
          return retryResponse.code to retryBody
        }
      }
      if (!headerCsrf.isNullOrBlank()) {
        cachedCsrfToken.set(headerCsrf)
      }
      return response.code to body
    }
  }

  private suspend fun <T> safeCall(block: () -> ApiResult<T>): ApiResult<T> =
    withContext(Dispatchers.IO) {
      try {
        block()
      } catch (e: IOException) {
        ApiResult.Error("Network error: ${e.message ?: "Unable to reach Roblox API."}")
      } catch (e: Exception) {
        ApiResult.Error("Parse error: ${e.message ?: "Unexpected response format."}")
      }
    }

  suspend fun verifyCookieAndFetchSnapshot(rawCookie: String): ApiResult<AccountSnapshot> = safeCall {
    val clean = SecureCookieVault.normalizeCookie(rawCookie)
    val (authCode, authBody) = executeWithOptionalCsrf(
      url = "https://users.roblox.com/v1/users/authenticated",
      cookie = clean,
    )
    if (authCode !in 200..299) {
      return@safeCall ApiResult.Error(sanitizeError(authCode, authBody), authCode)
    }
    val authJson = JSONObject(authBody)
    val userId = authJson.getLong("id")
    val username = authJson.optString("name", "Unknown")
    val displayName = authJson.optString("displayName", username)

    // Profile details
    var description = ""
    var createdIso = ""
    var isBanned = false
    var hasVerifiedBadge = false
    runCatching {
      val (c, b) = executeWithOptionalCsrf("https://users.roblox.com/v1/users/$userId", cookie = clean)
      if (c in 200..299) {
        val j = JSONObject(b)
        description = j.optString("description", "")
        createdIso = j.optString("created", "")
        isBanned = j.optBoolean("isBanned", false)
        hasVerifiedBadge = j.optBoolean("hasVerifiedBadge", false)
      }
    }

    // Robux currency
    var robux = 0L
    runCatching {
      val (c, b) = executeWithOptionalCsrf("https://economy.roblox.com/v1/users/$userId/currency", cookie = clean)
      if (c in 200..299) {
        robux = JSONObject(b).optLong("robux", 0L)
      }
    }

    // Transaction summary (month)
    var pendingRobux = 0L
    var incomingMonth = 0L
    var outgoingMonth = 0L
    runCatching {
      val (c, b) = executeWithOptionalCsrf(
        "https://economy.roblox.com/v2/users/$userId/transaction-totals?timeFrame=Month&transactionType=summary",
        cookie = clean,
      )
      if (c in 200..299) {
        val j = JSONObject(b)
        pendingRobux = j.optLong("pendingRobuxTotal", 0L)
        incomingMonth = j.optLong("incomingRobuxTotal", 0L)
        outgoingMonth = j.optLong("outgoingRobuxTotal", 0L)
      }
    }

    // Premium check
    var isPremium = false
    runCatching {
      val (c, b) = executeWithOptionalCsrf(
        "https://premiumfeatures.roblox.com/v1/users/$userId/validate-membership",
        cookie = clean,
      )
      if (c in 200..299) {
        isPremium = b.trim().equals("true", ignoreCase = true)
      }
    }

    // Counts
    val friendsCount = fetchCount("https://friends.roblox.com/v1/users/$userId/friends/count", clean)
    val followersCount = fetchCount("https://friends.roblox.com/v1/users/$userId/followers/count", clean)
    val followingsCount = fetchCount("https://friends.roblox.com/v1/users/$userId/followings/count", clean)

    // Friend request count
    var requestCount = 0
    runCatching {
      val (c, b) = executeWithOptionalCsrf("https://friends.roblox.com/v1/user/friend-requests/count", cookie = clean)
      if (c in 200..299) {
        requestCount = JSONObject(b).optInt("count", 0)
      }
    }

    // Group count
    var groupCount = 0
    runCatching {
      val (c, b) = executeWithOptionalCsrf("https://groups.roblox.com/v2/users/$userId/groups/roles", cookie = clean)
      if (c in 200..299) {
        groupCount = JSONObject(b).optJSONArray("data")?.length() ?: 0
      }
    }

    // Email status
    var emailVerified: Boolean? = null
    var maskedEmail: String? = null
    runCatching {
      val (c, b) = executeWithOptionalCsrf("https://accountsettings.roblox.com/v1/email", cookie = clean)
      if (c in 200..299) {
        val j = JSONObject(b)
        emailVerified = j.optBoolean("verified", false)
        maskedEmail = j.optString("emailAddress").takeIf { it.isNotBlank() }
      }
    }

    // Avatar headshot
    val avatarUrl = fetchHeadshotUrls(listOf(userId))[userId].orEmpty()

    // Presence
    val (presenceLabel, presenceLocation) = fetchPresence(userId, clean)

    ApiResult.Success(
      AccountSnapshot(
        userId = userId,
        username = username,
        displayName = displayName,
        description = description,
        createdIso = createdIso,
        isBanned = isBanned,
        hasVerifiedBadge = hasVerifiedBadge,
        isPremium = isPremium,
        robuxBalance = robux,
        pendingRobux = pendingRobux,
        incomingRobuxMonth = incomingMonth,
        outgoingRobuxMonth = outgoingMonth,
        friendsCount = friendsCount,
        followersCount = followersCount,
        followingsCount = followingsCount,
        groupCount = groupCount,
        friendRequestCount = requestCount,
        avatarUrl = avatarUrl,
        emailVerified = emailVerified,
        maskedEmail = maskedEmail,
        presenceStatus = presenceLabel,
        presenceLocation = presenceLocation,
        lastUpdatedMillis = System.currentTimeMillis(),
      )
    )
  }

  private fun fetchCount(url: String, cookie: String? = null): Int {
    return runCatching {
      val (c, b) = executeWithOptionalCsrf(url, cookie = cookie)
      if (c in 200..299) JSONObject(b).optInt("count", 0) else 0
    }.getOrDefault(0)
  }

  private fun fetchPresence(userId: Long, cookie: String? = null): Pair<String, String> {
    return runCatching {
      val payload = JSONObject().put("userIds", JSONArray().put(userId)).toString()
      val (c, b) = executeWithOptionalCsrf(
        url = "https://presence.roblox.com/v1/presence/users",
        method = "POST",
        jsonBody = payload,
        cookie = cookie,
      )
      if (c in 200..299) {
        val arr = JSONObject(b).optJSONArray("userPresences")
        if (arr != null && arr.length() > 0) {
          val p = arr.getJSONObject(0)
          val type = p.optInt("userPresenceType", 0)
          val label = when (type) {
            1 -> "Website"
            2 -> "In Game"
            3 -> "In Studio"
            else -> "Offline"
          }
          val loc = p.optString("lastLocation", "")
          return@runCatching label to loc
        }
      }
      "Offline" to ""
    }.getOrDefault("Offline" to "")
  }

  private fun fetchHeadshotUrls(userIds: List<Long>): Map<Long, String> {
    if (userIds.isEmpty()) return emptyMap()
    val result = mutableMapOf<Long, String>()
    userIds.chunked(50).forEach { chunk ->
      runCatching {
        val ids = chunk.joinToString(",")
        val url = "https://thumbnails.roblox.com/v1/users/avatar-headshot?userIds=$ids&size=150x150&format=Png&isCircular=false"
        val (c, b) = executeWithOptionalCsrf(url)
        if (c in 200..299) {
          val data = JSONObject(b).optJSONArray("data") ?: return@runCatching
          for (i in 0 until data.length()) {
            val item = data.getJSONObject(i)
            val id = item.optLong("targetId", 0L)
            val img = item.optString("imageUrl", "")
            if (id > 0L && img.startsWith("https://")) {
              result[id] = img
            }
          }
        }
      }
    }
    return result
  }

  // ---------- Public Lookup Tools (No cookie required) ----------

  suspend fun lookupUserByUsername(usernameInput: String): ApiResult<RobloxUserLookup> = safeCall {
    val clean = usernameInput.trim()
    if (clean.isBlank()) return@safeCall ApiResult.Error("Enter a Roblox username.")
    val payload = JSONObject()
      .put("usernames", JSONArray().put(clean))
      .put("excludeBannedUsers", false)
      .toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://users.roblox.com/v1/usernames/users",
      method = "POST",
      jsonBody = payload,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data")
    if (data == null || data.length() == 0) {
      return@safeCall ApiResult.Error("No Roblox user found with username \"$clean\".", 404)
    }
    val userId = data.getJSONObject(0).getLong("id")
    val (detailCode, detailBody) = executeWithOptionalCsrf("https://users.roblox.com/v1/users/$userId")
    if (detailCode !in 200..299) return@safeCall ApiResult.Error(sanitizeError(detailCode, detailBody), detailCode)
    val detail = JSONObject(detailBody)
    val avatar = fetchHeadshotUrls(listOf(userId))[userId].orEmpty()
    val (presenceLabel, _) = fetchPresence(userId)
    val prevNames = mutableListOf<String>()
    runCatching {
      val (hc, hb) = executeWithOptionalCsrf(
        "https://users.roblox.com/v1/users/$userId/username-history?limit=15&sortOrder=Desc"
      )
      if (hc in 200..299) {
        val arr = JSONObject(hb).optJSONArray("data")
        if (arr != null) {
          for (i in 0 until arr.length()) {
            val n = arr.getJSONObject(i).optString("name", "")
            if (n.isNotBlank()) prevNames += n
          }
        }
      }
    }

    ApiResult.Success(
      RobloxUserLookup(
        userId = userId,
        username = detail.optString("name", clean),
        displayName = detail.optString("displayName", clean),
        description = detail.optString("description", ""),
        createdIso = detail.optString("created", ""),
        isBanned = detail.optBoolean("isBanned", false),
        hasVerifiedBadge = detail.optBoolean("hasVerifiedBadge", false),
        avatarUrl = avatar,
        friendsCount = fetchCount("https://friends.roblox.com/v1/users/$userId/friends/count"),
        followersCount = fetchCount("https://friends.roblox.com/v1/users/$userId/followers/count"),
        followingsCount = fetchCount("https://friends.roblox.com/v1/users/$userId/followings/count"),
        presenceStatus = presenceLabel,
        previousUsernames = prevNames,
      )
    )
  }

  suspend fun validateUsername(usernameInput: String): ApiResult<UsernameValidation> = safeCall {
    val clean = usernameInput.trim()
    if (clean.isBlank()) return@safeCall ApiResult.Error("Enter a username to check.")
    val encoded = URLEncoder.encode(clean, "UTF-8")
    val url = "https://auth.roblox.com/v1/usernames/validate?request.username=$encoded&request.birthday=2000-01-01"
    val (code, body) = executeWithOptionalCsrf(url)
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val json = JSONObject(body)
    val statusCode = json.optInt("code", -1)
    val msg = json.optString("message", "Unknown")
    ApiResult.Success(
      UsernameValidation(
        username = clean,
        code = statusCode,
        message = msg,
        isAvailable = statusCode == 0,
      )
    )
  }

  suspend fun inspectGameByPlaceId(placeIdInput: String): ApiResult<GameDetails> = safeCall {
    val placeId = placeIdInput.trim().toLongOrNull()
      ?: return@safeCall ApiResult.Error("Enter a valid numeric Place ID.")
    val (uCode, uBody) = executeWithOptionalCsrf(
      "https://apis.roblox.com/universes/v1/places/$placeId/universe"
    )
    if (uCode !in 200..299) return@safeCall ApiResult.Error(sanitizeError(uCode, uBody), uCode)
    val universeId = JSONObject(uBody).optLong("universeId", 0L)
    if (universeId <= 0L) return@safeCall ApiResult.Error("Place ID did not resolve to a universe.")

    val (gCode, gBody) = executeWithOptionalCsrf(
      "https://games.roblox.com/v1/games?universeIds=$universeId"
    )
    if (gCode !in 200..299) return@safeCall ApiResult.Error(sanitizeError(gCode, gBody), gCode)
    val data = JSONObject(gBody).optJSONArray("data")
    if (data == null || data.length() == 0) {
      return@safeCall ApiResult.Error("Game details unavailable for Place ID $placeId.")
    }
    val game = data.getJSONObject(0)
    val creator = game.optJSONObject("creator")
    var thumbUrl = ""
    runCatching {
      val (tCode, tBody) = executeWithOptionalCsrf(
        "https://thumbnails.roblox.com/v1/games/icons?universeIds=$universeId&size=256x256&format=Png&isCircular=false"
      )
      if (tCode in 200..299) {
        val tArr = JSONObject(tBody).optJSONArray("data")
        if (tArr != null && tArr.length() > 0) {
          thumbUrl = tArr.getJSONObject(0).optString("imageUrl", "")
        }
      }
    }

    ApiResult.Success(
      GameDetails(
        placeId = placeId,
        universeId = universeId,
        name = game.optString("name", "Untitled Experience"),
        description = game.optString("description", ""),
        creatorName = creator?.optString("name", "Unknown") ?: "Unknown",
        creatorType = creator?.optString("type", "") ?: "",
        playing = game.optLong("playing", 0L),
        visits = game.optLong("visits", 0L),
        favorites = game.optLong("favoritedCount", 0L),
        maxPlayers = game.optInt("maxPlayers", 0),
        updatedIso = game.optString("updated", ""),
        thumbnailUrl = thumbUrl,
      )
    )
  }

  suspend fun inspectAsset(assetIdInput: String): ApiResult<AssetDetails> = safeCall {
    val assetId = assetIdInput.trim().toLongOrNull()
      ?: return@safeCall ApiResult.Error("Enter a valid numeric Asset ID.")
    val (code, body) = executeWithOptionalCsrf("https://economy.roblox.com/v2/assets/$assetId/details")
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val json = JSONObject(body)
    val creator = json.optJSONObject("Creator")
    val price = if (json.isNull("PriceInRobux")) null else json.optLong("PriceInRobux")
    var thumbUrl = ""
    runCatching {
      val (tCode, tBody) = executeWithOptionalCsrf(
        "https://thumbnails.roblox.com/v1/assets?assetIds=$assetId&size=250x250&format=Png&isCircular=false"
      )
      if (tCode in 200..299) {
        val arr = JSONObject(tBody).optJSONArray("data")
        if (arr != null && arr.length() > 0) {
          thumbUrl = arr.getJSONObject(0).optString("imageUrl", "")
        }
      }
    }

    ApiResult.Success(
      AssetDetails(
        assetId = assetId,
        name = json.optString("Name", "Unknown Item"),
        description = json.optString("Description", ""),
        creatorName = creator?.optString("Name", "Unknown") ?: "Unknown",
        priceRobux = price,
        isForSale = json.optBoolean("IsForSale", false),
        isLimited = json.optBoolean("IsLimited", false) || json.optBoolean("IsLimitedUnique", false),
        sales = json.optLong("Sales", 0L),
        thumbnailUrl = thumbUrl,
      )
    )
  }

  suspend fun measureApiPing(): List<PingResult> = withContext(Dispatchers.IO) {
    val targets = listOf(
      Triple("Users API", "users.roblox.com", "https://users.roblox.com/v1/users/1"),
      Triple("Games API", "games.roblox.com", "https://games.roblox.com/v1/games?universeIds=13058"),
      Triple("Thumbnails", "thumbnails.roblox.com", "https://thumbnails.roblox.com/v1/users/avatar-headshot?userIds=1&size=48x48&format=Png"),
      Triple("Auth API", "auth.roblox.com", "https://auth.roblox.com/v1/usernames/validate?request.username=Roblox&request.birthday=2000-01-01"),
    )
    targets.map { (name, host, url) ->
      val start = System.currentTimeMillis()
      try {
        val (code, _) = executeWithOptionalCsrf(url)
        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
        PingResult(name, host, elapsed, code, code in 200..499)
      } catch (_: Exception) {
        val elapsed = (System.currentTimeMillis() - start).coerceAtLeast(1L)
        PingResult(name, host, elapsed, 0, false)
      }
    }
  }

  // ---------- Authenticated Changers & Managers ----------

  suspend fun updateBio(cookie: String, description: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("description", description).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountinformation.roblox.com/v1/description",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Bio updated successfully.")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }

  suspend fun updateDisplayName(cookie: String, userId: Long, newDisplayName: String): ApiResult<String> = safeCall {
    val clean = newDisplayName.trim()
    if (clean.length < 3 || clean.length > 20) {
      return@safeCall ApiResult.Error("Display name must be between 3 and 20 characters.")
    }
    val payload = JSONObject().put("newDisplayName", clean).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://users.roblox.com/v1/users/$userId/display-names",
      method = "PATCH",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Display name changed to \"$clean\".")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }

  suspend fun updateInventoryPrivacy(cookie: String, privacyLevel: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("whoCanSeeMyInventory", privacyLevel).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://apis.roblox.com/user-settings-api/v1/user-settings",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Inventory privacy updated to $privacyLevel.")
    } else {
      detectChallengeError(code, body)
    }
  }

  suspend fun updateTradePrivacy(cookie: String, privacyLevel: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("tradePrivacy", privacyLevel).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountsettings.roblox.com/v1/trade-privacy",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Trade privacy updated to $privacyLevel.")
    } else {
      detectChallengeError(code, body)
    }
  }

  suspend fun setAvatarType(cookie: String, avatarType: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("playerAvatarType", avatarType).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://avatar.roblox.com/v1/avatar/set-player-avatar-type",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Avatar rig switched to $avatarType.")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }

  suspend fun setAvatarScales(
    cookie: String,
    height: Double,
    width: Double,
    head: Double,
    depth: Double,
    proportion: Double,
    bodyType: Double,
  ): ApiResult<String> = safeCall {
    val payload = JSONObject()
      .put("height", height)
      .put("width", width)
      .put("head", head)
      .put("depth", depth)
      .put("proportion", proportion)
      .put("bodyType", bodyType)
      .toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://avatar.roblox.com/v1/avatar/set-scales",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Avatar scale preset applied.")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }

  suspend fun fetchOutfits(cookie: String, userId: Long): ApiResult<List<OutfitInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://avatar.roblox.com/v1/users/$userId/outfits?itemsPerPage=30&isEditable=true",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val list = mutableListOf<OutfitInfo>()
    val ids = mutableListOf<Long>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      val id = item.optLong("id", 0L)
      if (id > 0L) {
        ids += id
        list += OutfitInfo(
          outfitId = id,
          name = item.optString("name", "Outfit #$id"),
          isEditable = item.optBoolean("isEditable", true),
          thumbnailUrl = "",
        )
      }
    }
    val thumbMap = mutableMapOf<Long, String>()
    if (ids.isNotEmpty()) {
      runCatching {
        val (tc, tb) = executeWithOptionalCsrf(
          "https://thumbnails.roblox.com/v1/users/outfits?userOutfitIds=${ids.take(50).joinToString(",")}&size=150x150&format=Png&isCircular=false"
        )
        if (tc in 200..299) {
          val arr = JSONObject(tb).optJSONArray("data") ?: JSONArray()
          for (i in 0 until arr.length()) {
            val t = arr.getJSONObject(i)
            val tid = t.optLong("targetId", 0L)
            val url = t.optString("imageUrl", "")
            if (tid > 0L && url.startsWith("https://")) thumbMap[tid] = url
          }
        }
      }
    }
    ApiResult.Success(list.map { it.copy(thumbnailUrl = thumbMap[it.outfitId].orEmpty()) })
  }

  suspend fun wearOutfit(cookie: String, outfitId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://avatar.roblox.com/v1/outfits/$outfitId/wear",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Outfit equipped.")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }

  suspend fun fetchFriends(cookie: String, userId: Long): ApiResult<List<FriendInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$userId/friends",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val raw = mutableListOf<FriendInfo>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      raw += FriendInfo(
        userId = item.optLong("id", 0L),
        username = item.optString("name", "Unknown"),
        displayName = item.optString("displayName", item.optString("name", "Unknown")),
        isOnline = item.optBoolean("isOnline", false),
        isBanned = item.optBoolean("isBanned", false),
        avatarUrl = "",
      )
    }
    val avatars = fetchHeadshotUrls(raw.take(100).map { it.userId })
    ApiResult.Success(raw.map { it.copy(avatarUrl = avatars[it.userId].orEmpty()) })
  }

  suspend fun unfriendUser(cookie: String, friendId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$friendId/unfriend",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Removed friend $friendId.")
    else ApiResult.Error(sanitizeError(code, body), code)
  }

  suspend fun fetchFriendRequests(cookie: String): ApiResult<List<FriendRequestInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/my/friends/requests?limit=50&sortOrder=Desc",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val raw = mutableListOf<FriendRequestInfo>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      val fr = item.optJSONObject("friendRequest")
      raw += FriendRequestInfo(
        userId = item.optLong("id", 0L),
        username = item.optString("name", "Unknown"),
        displayName = item.optString("displayName", item.optString("name", "Unknown")),
        sentAtIso = fr?.optString("sentAt", "") ?: "",
        avatarUrl = "",
      )
    }
    val avatars = fetchHeadshotUrls(raw.map { it.userId })
    ApiResult.Success(raw.map { it.copy(avatarUrl = avatars[it.userId].orEmpty()) })
  }

  suspend fun acceptFriendRequest(cookie: String, requesterId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$requesterId/accept-friend-request",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Accepted request from $requesterId.")
    else ApiResult.Error(sanitizeError(code, body), code)
  }

  suspend fun declineFriendRequest(cookie: String, requesterId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$requesterId/decline-friend-request",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Declined request from $requesterId.")
    else ApiResult.Error(sanitizeError(code, body), code)
  }

  suspend fun fetchGroups(cookie: String, userId: Long): ApiResult<List<GroupMembership>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://groups.roblox.com/v2/users/$userId/groups/roles",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val groups = mutableListOf<GroupMembership>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      val g = item.optJSONObject("group") ?: continue
      val r = item.optJSONObject("role")
      groups += GroupMembership(
        groupId = g.optLong("id", 0L),
        name = g.optString("name", "Unknown Group"),
        memberCount = g.optLong("memberCount", 0L),
        roleName = r?.optString("name", "Member") ?: "Member",
        roleRank = r?.optInt("rank", 0) ?: 0,
        isVerified = g.optBoolean("hasVerifiedBadge", false),
      )
    }
    ApiResult.Success(groups)
  }

  suspend fun leaveGroup(cookie: String, groupId: Long, userId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://groups.roblox.com/v1/groups/$groupId/users/$userId",
      method = "DELETE",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Left group $groupId.")
    else detectChallengeError(code, body)
  }

  suspend fun fetchFollowings(cookie: String, userId: Long): ApiResult<List<FollowingInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$userId/followings?sortOrder=Desc&limit=100",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall detectChallengeError(code, body)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val raw = mutableListOf<FollowingInfo>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      raw += FollowingInfo(
        userId = item.optLong("id", 0L),
        username = item.optString("name", "Unknown"),
        displayName = item.optString("displayName", item.optString("name", "Unknown")),
        isBanned = item.optBoolean("isBanned", false),
        avatarUrl = "",
      )
    }
    val avatars = fetchHeadshotUrls(raw.take(100).map { it.userId })
    ApiResult.Success(raw.map { it.copy(avatarUrl = avatars[it.userId].orEmpty()) })
  }

  suspend fun unfollowUser(cookie: String, targetUserId: Long): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://friends.roblox.com/v1/users/$targetUserId/unfollow",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Unfollowed user $targetUserId.")
    else detectChallengeError(code, body)
  }

  suspend fun fetchUserBadges(userId: Long): ApiResult<List<BadgeInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      "https://badges.roblox.com/v1/users/$userId/badges?limit=25&sortOrder=Desc"
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val list = mutableListOf<BadgeInfo>()
    for (i in 0 until data.length()) {
      val item = data.getJSONObject(i)
      val stats = item.optJSONObject("statistics")
      list += BadgeInfo(
        id = item.optLong("id", 0L),
        name = item.optString("name", "Badge"),
        description = item.optString("description", ""),
        awardedCount = stats?.optLong("awardedCount", 0L) ?: 0L,
      )
    }
    ApiResult.Success(list)
  }

  suspend fun fetchPublicServers(placeId: Long): ApiResult<List<PublicServerInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      "https://games.roblox.com/v1/games/$placeId/servers/Public?sortOrder=Desc&limit=25"
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val servers = mutableListOf<PublicServerInfo>()
    for (i in 0 until data.length()) {
      val s = data.getJSONObject(i)
      servers += PublicServerInfo(
        serverId = s.optString("id", ""),
        playing = s.optInt("playing", 0),
        maxPlayers = s.optInt("maxPlayers", 0),
        pingMs = s.optInt("ping", 0),
        fps = s.optDouble("fps", 0.0),
      )
    }
    ApiResult.Success(servers)
  }

  suspend fun fetchGamePasses(universeId: Long): ApiResult<List<GamePassInfo>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      "https://games.roblox.com/v1/games/$universeId/game-passes?limit=25&sortOrder=Asc"
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val passes = mutableListOf<GamePassInfo>()
    for (i in 0 until data.length()) {
      val p = data.getJSONObject(i)
      passes += GamePassInfo(
        id = p.optLong("id", 0L),
        name = p.optString("name", "Game Pass"),
        priceRobux = if (p.isNull("price")) null else p.optLong("price"),
      )
    }
    ApiResult.Success(passes)
  }

  suspend fun lookupPublicGroup(groupIdInput: String): ApiResult<PublicGroupDetails> = safeCall {
    val groupId = groupIdInput.trim().toLongOrNull()
      ?: return@safeCall ApiResult.Error("Enter a valid numeric Group ID.")
    val (code, body) = executeWithOptionalCsrf("https://groups.roblox.com/v1/groups/$groupId")
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val g = JSONObject(body)
    val owner = g.optJSONObject("owner")
    val shout = g.optJSONObject("shout")
    ApiResult.Success(
      PublicGroupDetails(
        groupId = g.optLong("id", groupId),
        name = g.optString("name", "Group #$groupId"),
        description = g.optString("description", ""),
        ownerName = owner?.optString("username", "No Owner") ?: "No Owner",
        memberCount = g.optLong("memberCount", 0L),
        publicEntryAllowed = g.optBoolean("publicEntryAllowed", false),
        hasVerifiedBadge = g.optBoolean("hasVerifiedBadge", false),
        shoutBody = shout?.optString("body")?.takeIf { it.isNotBlank() },
      )
    )
  }

  suspend fun fetchTransactions(
    cookie: String,
    userId: Long,
    transactionType: String = "Sale",
  ): ApiResult<List<TransactionItem>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://economy.roblox.com/v2/users/$userId/transactions?transactionType=$transactionType&limit=25",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val data = JSONObject(body).optJSONArray("data") ?: JSONArray()
    val items = mutableListOf<TransactionItem>()
    for (i in 0 until data.length()) {
      val t = data.getJSONObject(i)
      val currency = t.optJSONObject("currency")
      val agent = t.optJSONObject("agent")
      val details = t.optJSONObject("details")
      items += TransactionItem(
        idHash = t.optString("idHash", "$i"),
        createdIso = t.optString("created", ""),
        type = t.optString("transactionType", transactionType),
        amountRobux = currency?.optLong("amount", 0L) ?: 0L,
        agentName = agent?.optString("name", "Roblox") ?: "Roblox",
        detailsName = details?.optString("name", transactionType) ?: transactionType,
      )
    }
    ApiResult.Success(items)
  }

  suspend fun fetchCurrentlyWearing(userId: Long): ApiResult<List<Long>> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      "https://avatar.roblox.com/v1/users/$userId/currently-wearing"
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val arr = JSONObject(body).optJSONArray("assetIds") ?: JSONArray()
    val ids = mutableListOf<Long>()
    for (i in 0 until arr.length()) {
      ids += arr.optLong(i, 0L)
    }
    ApiResult.Success(ids.filter { it > 0L })
  }

  suspend fun redrawAvatarThumbnail(cookie: String): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://avatar.roblox.com/v1/avatar/redraw-thumbnail",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Avatar thumbnail redraw queued on Roblox.")
    else ApiResult.Error(sanitizeError(code, body), code)
  }

  private fun detectChallengeError(code: Int, body: String): ApiResult.Error {
    val retrySec = if (code == 429) (lastRetryAfterSeconds.get() ?: 60) else null
    val msg = sanitizeError(code, body)
    val isChallenge = code == 403 && (
      body.contains("challenge", ignoreCase = true) ||
        body.contains("TwoStepVerification", ignoreCase = true) ||
        body.contains("reauthentication", ignoreCase = true) ||
        body.contains("password", ignoreCase = true)
      )
    return ApiResult.Error(
      message = when {
        isChallenge -> "$msg — Open roblox.com Account Settings to complete verification/2FA if prompted."
        code == 429 -> "$msg Wait for cooldown or update directly in roblox.com Account Settings."
        else -> msg
      },
      httpCode = code,
      challengeRequired = isChallenge || code == 429,
      retryAfterSeconds = retrySec,
    )
  }

  suspend fun fetchBirthdate(cookie: String): ApiResult<BirthdateInfo> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountinformation.roblox.com/v1/birthdate",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val j = JSONObject(body)
    ApiResult.Success(
      BirthdateInfo(
        birthMonth = j.optInt("birthMonth", 1),
        birthDay = j.optInt("birthDay", 1),
        birthYear = j.optInt("birthYear", 2000),
      )
    )
  }

  suspend fun updateBirthdate(
    cookie: String,
    month: Int,
    day: Int,
    year: Int,
    password: String?,
  ): ApiResult<String> = safeCall {
    val json = JSONObject()
      .put("birthMonth", month)
      .put("birthDay", day)
      .put("birthYear", year)
    if (!password.isNullOrBlank()) {
      json.put("password", password)
    }
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountinformation.roblox.com/v1/birthdate",
      method = "POST",
      jsonBody = json.toString(),
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Birthdate updated on Roblox.")
    else detectChallengeError(code, body)
  }

  suspend fun updateEmail(
    cookie: String,
    emailAddress: String,
    password: String,
  ): ApiResult<String> = safeCall {
    val json = JSONObject()
      .put("emailAddress", emailAddress.trim())
      .put("password", password)
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountsettings.roblox.com/v1/email",
      method = "POST",
      jsonBody = json.toString(),
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Email update request sent. Check your inbox to verify.")
    else detectChallengeError(code, body)
  }

  suspend fun changeAccountPassword(
    cookie: String,
    currentPassword: String,
    newPassword: String,
  ): ApiResult<String> = safeCall {
    val json = JSONObject()
      .put("currentPassword", currentPassword)
      .put("newPassword", newPassword)
    val (code, body) = executeWithOptionalCsrf(
      url = "https://auth.roblox.com/v2/user/passwords/change",
      method = "POST",
      jsonBody = json.toString(),
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Password changed on Roblox. Re-sign in if your session resets.")
    else detectChallengeError(code, body)
  }

  suspend fun changeUsername(
    cookie: String,
    newUsername: String,
    password: String,
  ): ApiResult<String> = safeCall {
    val json = JSONObject()
      .put("username", newUsername.trim())
      .put("password", password)
    val (code, body) = executeWithOptionalCsrf(
      url = "https://auth.roblox.com/v1/usernames",
      method = "POST",
      jsonBody = json.toString(),
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Username changed to @${newUsername.trim()}.")
    else detectChallengeError(code, body)
  }

  suspend fun fetchSocialLinks(cookie: String): ApiResult<SocialLinksInfo> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountinformation.roblox.com/v1/promotion-channels?alwaysReturnUrls=false",
      cookie = cookie,
    )
    if (code !in 200..299) return@safeCall ApiResult.Error(sanitizeError(code, body), code)
    val j = JSONObject(body)
    ApiResult.Success(
      SocialLinksInfo(
        facebook = j.optString("facebook", ""),
        twitter = j.optString("twitter", ""),
        youtube = j.optString("youtube", ""),
        twitch = j.optString("twitch", ""),
        guilded = j.optString("guilded", ""),
      )
    )
  }

  suspend fun updateSocialLinks(cookie: String, links: SocialLinksInfo): ApiResult<String> = safeCall {
    val json = JSONObject()
      .put("facebook", links.facebook.trim())
      .put("twitter", links.twitter.trim())
      .put("youtube", links.youtube.trim())
      .put("twitch", links.twitch.trim())
      .put("guilded", links.guilded.trim())
      .put("promotionChannelsVisibilityPrivacy", "AllUsers")
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountinformation.roblox.com/v1/promotion-channels",
      method = "POST",
      jsonBody = json.toString(),
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Social links updated on profile.")
    else detectChallengeError(code, body)
  }

  suspend fun updatePrivateMessagePrivacy(cookie: String, privacy: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("privateMessagePrivacy", privacy).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://accountsettings.roblox.com/v1/private-message-privacy",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("Message privacy updated to $privacy.")
    else detectChallengeError(code, body)
  }

  suspend fun updateAppChatPrivacy(cookie: String, privacy: String): ApiResult<String> = safeCall {
    val payload = JSONObject().put("whoCanChatWithMeInApp", privacy).toString()
    val (code, body) = executeWithOptionalCsrf(
      url = "https://apis.roblox.com/user-settings-api/v1/user-settings",
      method = "POST",
      jsonBody = payload,
      cookie = cookie,
    )
    if (code in 200..299) ApiResult.Success("App chat privacy updated to $privacy.")
    else detectChallengeError(code, body)
  }

  suspend fun logoutSession(cookie: String): ApiResult<String> = safeCall {
    val (code, body) = executeWithOptionalCsrf(
      url = "https://auth.roblox.com/v2/logout",
      method = "POST",
      jsonBody = "{}",
      cookie = cookie,
    )
    if (code in 200..299) {
      ApiResult.Success("Roblox session invalidated on server.")
    } else {
      ApiResult.Error(sanitizeError(code, body), code)
    }
  }
}
