package com.ngoctientnt.template.core.auth.domain.repository

import com.ngoctientnt.template.core.auth.domain.model.AuthTokens
import com.ngoctientnt.template.core.auth.domain.model.SocialAuthIntent
import com.ngoctientnt.template.core.auth.domain.model.SocialIdentity
import com.ngoctientnt.template.core.network.result.ApiResult
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    fun observeTokens(): Flow<AuthTokens?>

    suspend fun getAccessToken(): String?

    suspend fun saveTokens(tokens: AuthTokens)

    suspend fun clearTokens()

    suspend fun login(email: String, password: String): ApiResult<AuthTokens>

    suspend fun register(
        email: String,
        password: String,
        displayName: String?,
    ): ApiResult<AuthTokens>

    suspend fun socialAuth(
        identity: SocialIdentity,
        intent: SocialAuthIntent,
    ): ApiResult<AuthTokens>

    suspend fun requestPasswordReset(email: String): ApiResult<Unit>

    suspend fun refreshToken(refreshToken: String): ApiResult<AuthTokens>
}
