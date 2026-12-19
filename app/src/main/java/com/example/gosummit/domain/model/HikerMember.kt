package com.example.gosummit.domain.model

import androidx.compose.runtime.Immutable
import com.google.firebase.firestore.IgnoreExtraProperties
import java.util.UUID

@Immutable
@IgnoreExtraProperties
data class HikerMember(
    val id: String = UUID.randomUUID().toString().take(8),
    val name: String = "",
    val idNumber: String = "", // 16-digit NIK KTP / Passport
    val phone: String = "",
    val email: String = "",
    val isLeader: Boolean = false
)

