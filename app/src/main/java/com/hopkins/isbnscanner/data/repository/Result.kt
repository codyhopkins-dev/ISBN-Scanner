package com.hopkins.isbnscanner.data.repository

sealed class Result<T> {
    class Success<T>(val data: T) : Result<T>()
    class Error<T>(val e: Throwable) : Result<T>()
    class Loading<T> : Result<T>()
}