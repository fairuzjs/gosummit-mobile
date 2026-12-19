package com.example.gosummit.core.common

import androidx.compose.runtime.Immutable

@Immutable
sealed class Resource<out T> {
    object Idle : Resource<Nothing>()
    object Loading : Resource<Nothing>()
    @Immutable data class Success<out T>(val data: T) : Resource<T>()
    @Immutable data class Error(val message: String, val cause: Throwable? = null) : Resource<Nothing>()
}
