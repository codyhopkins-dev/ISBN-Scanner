package com.hopkins.isbnscanner.data.repository

sealed class Result<T> {
    data object Idle : Result<Unit>()
    data object Loading : Result<Unit>()
    data class Success<T>(val data: T) : Result<T>()
    data class Error<T>(val e: Throwable) : Result<T>()
}