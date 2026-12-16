package com.hopkins.isbnscanner.data.repository

import io.github.jan.supabase.auth.user.UserInfo

interface AuthRepository {
    suspend fun signIn(email: String, password: String): SignInResult
    suspend fun signUp(email: String, password: String): Result<UserInfo?>
    suspend fun signOut(): Result<Unit>
    suspend fun signInWithGoogle(): Result<Unit>
}

interface SignInResult {
    data object Idle : SignInResult
    data object Loading : SignInResult
    data object Success : SignInResult
    data class Error(val reason: String) : SignInResult
}