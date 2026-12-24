package com.ngoctientnt.template.feature.home.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.ngoctientnt.template.core.designsystem.component.button.AppFilledButton
import com.ngoctientnt.template.core.navigation.LocalAppNavigator
import com.ngoctientnt.template.feature.home.R
import com.ngoctientnt.template.core.designsystem.R as DesignsystemR

@Composable
fun DetailScreen(id: String) {
    val navigator = LocalAppNavigator.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = stringResource(R.string.detail_title, id),
            style = MaterialTheme.typography.headlineMedium,
        )
        AppFilledButton(
            onClick = navigator::pop,
            modifier = Modifier.padding(top = 16.dp),
            text = stringResource(DesignsystemR.string.action_back),
        )
    }
}
