package com.example.data.model

data class CookieInspection(
  val isValidStructure: Boolean,
  val hasWarningHeader: Boolean,
  val length: Int,
  val normalizedPreview: String,
  val issues: List<String>,
)

data class AccountSnapshot(
  val userId: Long,
  val username: String,
  val displayName: String,
  val description: String,
  val createdIso: String,
  val isBanned: Boolean,
  val hasVerifiedBadge: Boolean,
  val isPremium: Boolean,
  val robuxBalance: Long,
  val pendingRobux: Long,
  val incomingRobuxMonth: Long,
  val outgoingRobuxMonth: Long,
  val friendsCount: Int,
  val followersCount: Int,
  val followingsCount: Int,
  val groupCount: Int,
  val friendRequestCount: Int,
  val avatarUrl: String,
  val emailVerified: Boolean?,
  val maskedEmail: String?,
  val presenceStatus: String,
  val presenceLocation: String,
  val lastUpdatedMillis: Long,
)

data class RobloxUserLookup(
  val userId: Long,
  val username: String,
  val displayName: String,
  val description: String,
  val createdIso: String,
  val isBanned: Boolean,
  val hasVerifiedBadge: Boolean,
  val avatarUrl: String,
  val friendsCount: Int,
  val followersCount: Int,
  val followingsCount: Int,
  val presenceStatus: String,
  val previousUsernames: List<String> = emptyList(),
)

data class BadgeInfo(
  val id: Long,
  val name: String,
  val description: String,
  val awardedCount: Long,
)

data class PublicServerInfo(
  val serverId: String,
  val playing: Int,
  val maxPlayers: Int,
  val pingMs: Int,
  val fps: Double,
)

data class GamePassInfo(
  val id: Long,
  val name: String,
  val priceRobux: Long?,
)

data class PublicGroupDetails(
  val groupId: Long,
  val name: String,
  val description: String,
  val ownerName: String,
  val memberCount: Long,
  val publicEntryAllowed: Boolean,
  val hasVerifiedBadge: Boolean,
  val shoutBody: String?,
)

data class TransactionItem(
  val idHash: String,
  val createdIso: String,
  val type: String,
  val amountRobux: Long,
  val agentName: String,
  val detailsName: String,
)

data class UsernameValidation(
  val username: String,
  val code: Int,
  val message: String,
  val isAvailable: Boolean,
)

data class GameDetails(
  val placeId: Long,
  val universeId: Long,
  val name: String,
  val description: String,
  val creatorName: String,
  val creatorType: String,
  val playing: Long,
  val visits: Long,
  val favorites: Long,
  val maxPlayers: Int,
  val updatedIso: String,
  val thumbnailUrl: String,
)

data class AssetDetails(
  val assetId: Long,
  val name: String,
  val description: String,
  val creatorName: String,
  val priceRobux: Long?,
  val isForSale: Boolean,
  val isLimited: Boolean,
  val sales: Long,
  val thumbnailUrl: String,
)

data class FriendInfo(
  val userId: Long,
  val username: String,
  val displayName: String,
  val isOnline: Boolean,
  val isBanned: Boolean,
  val avatarUrl: String,
)

data class FriendRequestInfo(
  val userId: Long,
  val username: String,
  val displayName: String,
  val sentAtIso: String,
  val avatarUrl: String,
)

data class GroupMembership(
  val groupId: Long,
  val name: String,
  val memberCount: Long,
  val roleName: String,
  val roleRank: Int,
  val isVerified: Boolean,
)

data class OutfitInfo(
  val outfitId: Long,
  val name: String,
  val isEditable: Boolean,
  val thumbnailUrl: String,
)

data class PingResult(
  val endpointName: String,
  val host: String,
  val latencyMs: Long,
  val statusCode: Int,
  val reachable: Boolean,
)

data class FollowingInfo(
  val userId: Long,
  val username: String,
  val displayName: String,
  val isBanned: Boolean,
  val avatarUrl: String,
)

data class BirthdateInfo(
  val birthMonth: Int,
  val birthDay: Int,
  val birthYear: Int,
)

data class SocialLinksInfo(
  val facebook: String = "",
  val twitter: String = "",
  val youtube: String = "",
  val twitch: String = "",
  val guilded: String = "",
)

sealed interface ApiResult<out T> {
  data class Success<T>(val data: T) : ApiResult<T>
  data class Error(
    val message: String,
    val httpCode: Int = 0,
    val challengeRequired: Boolean = false,
    val retryAfterSeconds: Int? = null,
  ) : ApiResult<Nothing>
}
