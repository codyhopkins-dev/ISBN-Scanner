package com.hopkins.isbnscanner.ui.account

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.hopkins.isbnscanner.data.repository.SignInResult
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun AccountScreen(
    onSignUpClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    viewModel: AccountScreenViewModel = hiltViewModel()
) {
    val authSession = viewModel.authSession.collectAsStateWithLifecycle().value
    val email = viewModel.email.collectAsStateWithLifecycle().value
    val password = viewModel.password.collectAsStateWithLifecycle().value
    val signInResult = viewModel.signInResult.collectAsStateWithLifecycle().value

    when (authSession) {
        is SessionStatus.Authenticated -> {
            Text("Authenticated")
            Button(
                onClick = viewModel::logOut
            ) {
                Text("Log out")
            }
        }
        is SessionStatus.Initializing -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
        else -> {
            SignIn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                email = email,
                password = password,
                onEmailChange = viewModel::onEmailChange,
                onPasswordChange = viewModel::onPasswordChange,
                onSignInClick = viewModel::signIn,
                onSignUpClick = onSignUpClick,
                onForgotPasswordClick = onForgotPasswordClick,
                loading = signInResult == SignInResult.Loading,
                errorMessage = if (signInResult is SignInResult.Error) signInResult.reason else ""
            )
        }
    }
}