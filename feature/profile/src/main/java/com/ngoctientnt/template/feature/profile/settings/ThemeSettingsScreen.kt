package com.ngoctientnt.template.feature.profile.settings

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ngoctientnt.template.core.designsystem.component.button.AppTextButton
import com.ngoctientnt.template.core.designsystem.component.toast.LocalAppToastController
import com.ngoctientnt.template.core.navigation.LocalAppNavigator
import com.ngoctientnt.template.feature.profile.R
import com.ngoctientnt.template.core.designsystem.R as DesignsystemR

@Composable
fun ThemeSettingsScreen(
    viewModel: ThemeViewModel = hiltViewModel(),
) {
    val navigator = LocalAppNavigator.current
    val toast = LocalAppToastController.current
    val selected by viewModel.pendingThemeMode.collectAsStateWithLifecycle()
    val canApply by viewModel.canApplyTheme.collectAsStateWithLifecycle()
    val appliedMessage = stringResource(R.string.toast_theme_applied)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
    ) {
        ThemeSelector(
            selectedThemeMode = selected,
            onThemeModeSelected = viewModel::selectThemeMode,
            onApply = {
                viewModel.applyThemeMode()
                toast.showSuccess(appliedMessage)
            },
            canApply = canApply,
            modifier = Modifier.fillMaxWidth(),
        )
        AppTextButton(
            text = stringResource(DesignsystemR.string.action_back),
            onClick = navigator::pop,
            fullWidth = true,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}
