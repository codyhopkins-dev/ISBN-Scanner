package com.hopkins.isbnscanner.ui.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.hopkins.isbnscanner.data.repository.AuthRepository
import com.hopkins.isbnscanner.data.service.AuthSessionService
import dagger.hilt.android.lifecycle.HiltViewModel
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import timber.log.Timber
import javax.inject.Inject

@HiltViewModel
class AccountScreenViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    authSessionService: AuthSessionService
) : ViewModel() {
    val authSession: StateFlow<SessionStatus> = authSessionService.authStatus

    init {
        viewModelScope.launch {
            authSession.collect {
                if (it is SessionStatus.Authenticated) {
                    Timber.i("Session: ${it.session.user?.email}")
                }
            }
        }

        viewModelScope.launch {
            delay(3000)
            val result = authRepository.signIn("hi", "password")
            Timber.i("Result: ${result}")
            delay(2000)
            authRepository.signOut()
        }
    }
}