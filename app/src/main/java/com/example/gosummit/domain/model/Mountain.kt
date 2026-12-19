package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName

@Immutable
@IgnoreExtraProperties
data class Mountain(
    val id: String = "",
    val name: String = "",
    val slug: String = "",
    val location: String = "",
    val province: String = "",
    val locationUrl: String = "",
    val basecampLatitude: Double? = null,
    val basecampLongitude: Double? = null,
    val basecampElevation: Double? = null,
    val summitLatitude: Double? = null,
    val summitLongitude: Double? = null,
    val description: String = "",
    @get:PropertyName("elevationMeters") @set:PropertyName("elevationMeters")
    var elevationMeters: Int = 0,
    val difficulty: String = "Sedang",
    val images: List<String> = emptyList(),
    val requirements: List<String> = emptyList(),
    val safetyInformation: String = "",
    val status: String = "active",
    @get:PropertyName("isRecommended") @set:PropertyName("isRecommended")
    var isRecommended: Boolean = false,
    @get:PropertyName("isPopular") @set:PropertyName("isPopular")
    var isPopular: Boolean = false,
    @get:PropertyName("isDeleted") @set:PropertyName("isDeleted")
    var isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val deletedBy: String = "",
    val deletionReason: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
