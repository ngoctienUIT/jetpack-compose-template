package com.ngoctientnt.template.core.designsystem.component

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.ngoctientnt.template.core.designsystem.R
import com.ngoctientnt.template.core.designsystem.component.button.AppTextButton
import com.ngoctientnt.template.core.designsystem.component.dialog.AppAlertDialog
import com.ngoctientnt.template.core.designsystem.component.theme.LocalAppComponentTheme

@Composable
fun NoInternetDialog(
    visible: Boolean,
    onRetry: () -> Unit,
) {
    val theme = LocalAppComponentTheme.current

    AppAlertDialog(
        visible = visible,
        onDismissRequest = {},
        dismissOnBackPress = false,
        dismissOnClickOutside = false,
        title = {
            Text(
                text = stringResource(R.string.no_internet_title),
                style = theme.dialogTitleStyle,
            )
        },
        text = {
            Text(
                text = stringResource(R.string.no_internet_message),
                style = theme.dialogMessageStyle,
            )
        },
        confirmButton = {
            AppTextButton(
                text = stringResource(R.string.action_retry),
                onClick = onRetry,
            )
        },
    )
}
