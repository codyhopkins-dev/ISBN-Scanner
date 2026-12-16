package com.hopkins.isbnscanner.data.repository.impl

import com.hopkins.isbnscanner.data.repository.AuthRepository
import com.hopkins.isbnscanner.data.repository.Result
import com.hopkins.isbnscanner.data.repository.SignInResult
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.auth.exception.AuthRestException
import io.github.jan.supabase.auth.providers.Google
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.exceptions.HttpRequestException
import io.github.jan.supabase.exceptions.RestException
import io.ktor.client.plugins.HttpRequestTimeoutException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import timber.log.Timber
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: Auth
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): SignInResult {
        return withContext(Dispatchers.IO) {
            try {
                auth.signInWith(Email) {
                    this.email = email
                    this.password = password
                }
                SignInResult.Success
            } catch (e: AuthRestException) {
                SignInResult.Error(e.errorDescription)
            } catch (e: RestException) {
                SignInResult.Error("Sign in failed")
            }  catch (e: HttpRequestTimeoutException) {
                SignInResult.Error("The request timed out. Please try again.")
            }
            catch (e: HttpRequestException) {
                SignInResult.Error("Unable to connect. Check your internet connection.")
            }
        }
    }

    override suspend fun signUp(email: String, password: String): Result<UserInfo?> {
        return withContext(Dispatchers.IO) {
            try {
                val result = auth.signUpWith(Email) {
                    this.email = email
                    this.password = password
                }
                Result.Success(result)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun signOut(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                auth.signOut()
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }

    override suspend fun signInWithGoogle(): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                auth.signInWith(Google)
                Result.Success(Unit)
            } catch (e: Exception) {
                Result.Error(e)
            }
        }
    }
}