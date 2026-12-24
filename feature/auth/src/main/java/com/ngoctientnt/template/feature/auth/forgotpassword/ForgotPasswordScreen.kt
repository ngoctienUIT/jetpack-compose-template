package com.ngoctientnt.template.feature.auth.forgotpassword

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.designsystem.component.button.AppFilledButton
import com.ngoctientnt.template.core.designsystem.component.button.AppTextButton
import com.ngoctientnt.template.core.designsystem.component.input.AppTextField
import com.ngoctientnt.template.core.designsystem.component.toast.LocalAppToastController
import com.ngoctientnt.template.core.designsystem.theme.AppTheme
import com.ngoctientnt.template.core.navigation.LocalAppNavigator
import com.ngoctientnt.template.feature.auth.R
import com.ngoctientnt.template.core.designsystem.R as DesignsystemR

@Composable
fun ForgotPasswordScreen(
    viewModel: ForgotPasswordViewModel = hiltViewModel(),
) {
    val navigator = LocalAppNavigator.current
    val toast = LocalAppToastController.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val emptyEmailMessage = stringResource(R.string.forgot_password_error_empty_email)
    val networkMessage = stringResource(DesignsystemR.string.error_network)
    val unknownMessage = stringResource(DesignsystemR.string.error_unknown)

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                is ForgotPasswordEffect.ShowError -> toast.showError(
                    when (effect.messageKey) {
                        ForgotPasswordErrors.EMPTY_EMAIL -> emptyEmailMessage
                        ApiUiErrors.NETWORK -> networkMessage
                        ApiUiErrors.UNKNOWN -> unknownMessage
                        else -> effect.messageKey
                    },
                )
            }
        }
    }

    ForgotPasswordContent(state = state, onIntent = viewModel::onIntent, onBack = navigator::pop)
}

@Composable
private fun ForgotPasswordContent(
    state: ForgotPasswordUiState,
    onIntent: (ForgotPasswordIntent) -> Unit,
    onBack: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.forgot_password_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(
                if (state.isSent) R.string.forgot_password_sent else R.string.forgot_password_subtitle,
            ),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 8.dp),
        )
        if (!state.isSent) {
            AppTextField(
                value = state.email,
                onValueChange = { onIntent(ForgotPasswordIntent.EmailChanged(it)) },
                label = stringResource(R.string.login_email),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 24.dp),
            )
            AppFilledButton(
                text = stringResource(R.string.forgot_password_submit),
                onClick = { onIntent(ForgotPasswordIntent.SubmitClicked) },
                enabled = !state.isLoading,
                loading = state.isLoading,
                fullWidth = true,
                modifier = Modifier.padding(top = 24.dp),
            )
        }
        AppTextButton(
            text = stringResource(DesignsystemR.string.action_back),
            onClick = onBack,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ForgotPasswordPreview() {
    AppTheme {
        ForgotPasswordContent(state = ForgotPasswordUiState(email = "a@b.co"), onIntent = {}, onBack = {})
    }
}
