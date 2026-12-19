package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties

@Immutable
@IgnoreExtraProperties
data class CommunityReview(
    val id: String = "",
    val bookingId: String = "",
    val userId: String = "",
    val userName: String = "",
    val userPhotoUrl: String = "",
    val mountainId: String = "",
    val mountainName: String = "",
    val trailName: String = "",
    val rating: Int = 5,
    val storyText: String = "",
    val photoUrls: List<String> = emptyList(),
    val climbingDate: String = "",
    val isPinned: Boolean = true,
    val pinnedAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)
