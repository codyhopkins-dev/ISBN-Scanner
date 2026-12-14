package com.hopkins.isbnscanner.ui.account

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun AccountScreen(
    viewModel: AccountScreenViewModel = hiltViewModel()
) {
    val authSession = viewModel.authSession.collectAsStateWithLifecycle().value

    when (authSession) {
        is SessionStatus.Authenticated -> {
            Text("Authenticated")
        }
        is SessionStatus.RefreshFailure -> {
            Text("Refresh Failure")
        }
        is SessionStatus.Initializing -> {
            Text("initializing")
        }
        is SessionStatus.NotAuthenticated -> {
            Text("Not Authenticated")
        }
        else -> {
            Text("Unknown")
        }
    }
}