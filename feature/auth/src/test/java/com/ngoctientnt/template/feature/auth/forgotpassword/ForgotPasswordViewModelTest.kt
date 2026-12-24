package com.ngoctientnt.template.feature.auth.forgotpassword

import com.ngoctientnt.template.core.auth.domain.model.AuthTokens
import com.ngoctientnt.template.core.auth.domain.model.SocialAuthIntent
import com.ngoctientnt.template.core.auth.domain.model.SocialIdentity
import com.ngoctientnt.template.core.auth.domain.repository.AuthRepository
import com.ngoctientnt.template.core.auth.domain.usecase.RequestPasswordResetUseCase
import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.network.result.ApiResult
import com.ngoctientnt.template.core.testing.MainDispatcherRule
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ForgotPasswordViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repository = FakeAuthRepository()
    private val viewModel = ForgotPasswordViewModel(RequestPasswordResetUseCase(repository))

    @Test
    fun blankEmailShowsErrorWithoutCallingApi() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("   "))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        advanceUntilIdle()

        assertEquals(ForgotPasswordEffect.ShowError(ForgotPasswordErrors.EMPTY_EMAIL), viewModel.effect.first())
        assertTrue(repository.requestedEmails.isEmpty())
    }

    @Test
    fun successTrimsEmailAndShowsConfirmation() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged(" a@b.co "))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        repository.response.complete(ApiResult.Success(Unit))
        advanceUntilIdle()

        assertEquals(listOf("a@b.co"), repository.requestedEmails)
        assertTrue(viewModel.uiState.value.isSent)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun networkFailureLetsUserRetry() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("a@b.co"))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        repository.response.complete(ApiResult.NetworkError("offline"))
        advanceUntilIdle()

        assertEquals(ForgotPasswordEffect.ShowError(ApiUiErrors.NETWORK), viewModel.effect.first())
        assertFalse(viewModel.uiState.value.isSent)
        assertFalse(viewModel.uiState.value.isLoading)
    }

    @Test
    fun unknownEmailLooksTheSameAsAKnownOne() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("a@b.co"))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        repository.response.complete(ApiResult.HttpError(code = 404, message = "User not found"))
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.isSent)
    }

    @Test
    fun serverTextIsNeverShown() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("a@b.co"))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        repository.response.complete(ApiResult.HttpError(code = 500, message = "No user a@b.co"))
        advanceUntilIdle()

        assertEquals(ForgotPasswordEffect.ShowError(ApiUiErrors.UNKNOWN), viewModel.effect.first())
    }

    @Test
    fun doubleTapSendsOneRequest() = runTest {
        viewModel.onIntent(ForgotPasswordIntent.EmailChanged("a@b.co"))
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        viewModel.onIntent(ForgotPasswordIntent.SubmitClicked)
        repository.response.complete(ApiResult.Success(Unit))
        advanceUntilIdle()

        assertEquals(1, repository.requestedEmails.size)
    }
}

private class FakeAuthRepository : AuthRepository {
    val requestedEmails = mutableListOf<String>()
    val response = CompletableDeferred<ApiResult<Unit>>()

    override suspend fun requestPasswordReset(email: String): ApiResult<Unit> {
        requestedEmails += email
        return response.await()
    }

    override fun observeTokens(): Flow<AuthTokens?> = flowOf(null)
    override suspend fun getAccessToken(): String? = null
    override suspend fun saveTokens(tokens: AuthTokens) = Unit
    override suspend fun clearTokens() = Unit
    override suspend fun login(email: String, password: String) = error("unused")
    override suspend fun register(email: String, password: String, displayName: String?) = error("unused")
    override suspend fun socialAuth(identity: SocialIdentity, intent: SocialAuthIntent) = error("unused")
    override suspend fun refreshToken(refreshToken: String) = error("unused")
}
