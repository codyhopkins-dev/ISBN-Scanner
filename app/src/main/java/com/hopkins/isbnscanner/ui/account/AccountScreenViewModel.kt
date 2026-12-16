package com.hopkins.isbnscanner.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.AuthRepository
import com.hopkins.isbnscanner.data.repository.Result
import com.hopkins.isbnscanner.data.repository.SignInResult
import com.hopkins.isbnscanner.data.service.AuthSessionService
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class AccountScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    authSessionService: AuthSessionService
) : ViewModel() {
    val authSession: StateFlow<SessionStatus> = authSessionService.authStatus

    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email.asStateFlow()

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password.asStateFlow()

    private val _signInResult = MutableStateFlow<SignInResult>(SignInResult.Idle)
    val signInResult: StateFlow<SignInResult> = _signInResult.asStateFlow()

    fun onEmailChange(value: String) {
        _email.value = value
    }

    fun onPasswordChange(value: String) {
        _password.value = value
    }

    init {
        viewModelScope.launch {
            authSession.collect {
                if (it is SessionStatus.Authenticated) {
                    Timber.i("Session: ${it.session.user}")
                }
            }
        }

        viewModelScope.launch {
            delay(1000)
            authRepository.signOut()
        }
    }

    fun signIn() {
        viewModelScope.launch {
            _signInResult.value = SignInResult.Loading
            _signInResult.value = authRepository.signIn(_email.value, password.value)
        }
    }
}