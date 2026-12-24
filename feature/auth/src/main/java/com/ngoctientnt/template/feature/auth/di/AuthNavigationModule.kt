package com.ngoctientnt.template.feature.auth.di

import com.ngoctientnt.template.core.navigation.ForgotPasswordRoute
import com.ngoctientnt.template.core.navigation.LoginRoute
import com.ngoctientnt.template.core.navigation.NavEntryInstaller
import com.ngoctientnt.template.core.navigation.SignUpRoute
import com.ngoctientnt.template.feature.auth.forgotpassword.ForgotPasswordScreen
import com.ngoctientnt.template.feature.auth.login.LoginScreen
import com.ngoctientnt.template.feature.auth.signup.SignUpScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object AuthNavigationModule {

    @Provides
    @IntoSet
    fun provideAuthEntries(): NavEntryInstaller = {
        entry<LoginRoute> { LoginScreen() }
        entry<SignUpRoute> { SignUpScreen() }
        entry<ForgotPasswordRoute> { ForgotPasswordScreen() }
    }
}
