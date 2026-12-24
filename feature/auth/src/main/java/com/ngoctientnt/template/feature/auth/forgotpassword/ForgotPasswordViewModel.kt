package com.ngoctientnt.template.feature.auth.forgotpassword

import androidx.lifecycle.viewModelScope
import com.ngoctientnt.template.core.auth.domain.usecase.RequestPasswordResetUseCase
import com.ngoctientnt.template.core.common.architecture.BaseViewModel
import com.ngoctientnt.template.core.network.result.handleResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ForgotPasswordViewModel @Inject constructor(
    private val requestPasswordResetUseCase: RequestPasswordResetUseCase,
) : BaseViewModel<ForgotPasswordUiState, ForgotPasswordIntent, ForgotPasswordEffect>(ForgotPasswordUiState()) {

    override fun onIntent(intent: ForgotPasswordIntent) {
        when (intent) {
            is ForgotPasswordIntent.EmailChanged -> reduce { copy(email = intent.value) }
            ForgotPasswordIntent.SubmitClicked -> submit()
        }
    }

    private fun submit() {
        if (currentState.isLoading) return

        val email = currentState.email.trim()
        if (email.isEmpty()) {
            sendEffect(ForgotPasswordEffect.ShowError(ForgotPasswordErrors.EMPTY_EMAIL))
            return
        }

        reduce { copy(isLoading = true) }
        viewModelScope.launch {
            requestPasswordResetUseCase(email).handleResult(
                onSuccess = { reduce { copy(isLoading = false, isSent = true) } },
                onError = { messageKey ->
                    reduce { copy(isLoading = false) }
                    sendEffect(ForgotPasswordEffect.ShowError(messageKey))
                },
            )
        }
    }
}
