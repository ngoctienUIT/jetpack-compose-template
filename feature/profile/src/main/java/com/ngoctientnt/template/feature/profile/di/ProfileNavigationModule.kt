package com.ngoctientnt.template.feature.profile.di

import com.ngoctientnt.template.core.navigation.LanguageSettingsRoute
import com.ngoctientnt.template.core.navigation.NavEntryInstaller
import com.ngoctientnt.template.core.navigation.ThemeSettingsRoute
import com.ngoctientnt.template.feature.profile.settings.LanguageSettingsScreen
import com.ngoctientnt.template.feature.profile.settings.ThemeSettingsScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object ProfileNavigationModule {

    @Provides
    @IntoSet
    fun provideProfileEntries(): NavEntryInstaller = {
        entry<ThemeSettingsRoute> { ThemeSettingsScreen() }
        entry<LanguageSettingsRoute> { LanguageSettingsScreen() }
    }
}
