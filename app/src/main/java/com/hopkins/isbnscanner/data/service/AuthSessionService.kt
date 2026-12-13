package com.hopkins.isbnscanner.data.service

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class AuthSessionService @Inject constructor(
    client: SupabaseClient
) {
    val authStatus: StateFlow<SessionStatus> = client.auth.sessionStatus
}