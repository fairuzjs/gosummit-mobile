package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@Immutable
@IgnoreExtraProperties
data class UserProfile(
    val uid: String = "",
    val fullName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val role: String = "user",
    val managedMountainIds: List<String> = emptyList(),
    val accountStatus: String = "active", // "active", "banned", "deleted"
    @get:PropertyName("isBanned") @set:PropertyName("isBanned")
    var isBanned: Boolean = false,
    val banReason: String = "",
    val bannedAt: Long = 0L,
    val bannedBy: String = "",
    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val deletedBy: String = "",
    val deletionReason: String = "",
    val instagramUrl: String = "",
    val tiktokUrl: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val bannerUrl: String = "",
    val savedHikers: List<HikerMember> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val isAdmin: Boolean
        get() = role.equals("admin", ignoreCase = true)

    val isBasecampManager: Boolean
        get() = role.equals("basecamp_manager", ignoreCase = true)

    val isOperationalStaff: Boolean
        get() = isAdmin || isBasecampManager

    fun canManageMountain(mountainId: String): Boolean =
        isAccountActive && (isAdmin || (isBasecampManager && mountainId.isNotBlank() && mountainId in managedMountainIds))

    val isAccountDeleted: Boolean
        get() = isDeleted || accountStatus.equals("deleted", ignoreCase = true)

    val isAccountBanned: Boolean
        get() = !isAccountDeleted && (isBanned || accountStatus.equals("banned", ignoreCase = true))

    val isAccountActive: Boolean
        get() = !isAccountDeleted && !isAccountBanned

    val effectiveAccountStatus: String
        get() = when {
            isAccountDeleted -> "deleted"
            isAccountBanned -> "banned"
            else -> "active"
        }
}
