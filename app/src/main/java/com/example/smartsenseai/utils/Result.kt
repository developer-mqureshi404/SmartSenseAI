package com.example.smartsenseai.utils

sealed class Result<out T> {
    data class Success<out T>(val data: T) : Result<T>()
    data class Error(val exception: Exception) : Result<Nothing>() {
        val message: String get() = exception.message ?: "Unknown error"
    }
    object Loading : Result<Nothing>()
}
