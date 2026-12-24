package com.ngoctientnt.template.core.designsystem.component.network

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.designsystem.R

@Composable
fun resolveApiErrorMessage(errorMessage: String): String {
    return when (errorMessage) {
        ApiUiErrors.NETWORK -> stringResource(R.string.error_network)
        ApiUiErrors.UNKNOWN -> stringResource(R.string.error_unknown)
        else -> errorMessage
    }
}
