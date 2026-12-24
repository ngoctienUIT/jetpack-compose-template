package com.ngoctientnt.template.feature.auth.forgotpassword

data class ForgotPasswordUiState(
    val email: String = "",
    val isLoading: Boolean = false,
    val isSent: Boolean = false,
)

sealed interface ForgotPasswordIntent {
    data class EmailChanged(val value: String) : ForgotPasswordIntent
    data object SubmitClicked : ForgotPasswordIntent
}

sealed interface ForgotPasswordEffect {
    data class ShowError(val messageKey: String) : ForgotPasswordEffect
}

object ForgotPasswordErrors {
    const val EMPTY_EMAIL = "empty_email"
}
