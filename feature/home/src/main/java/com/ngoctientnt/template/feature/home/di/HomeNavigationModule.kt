package com.ngoctientnt.template.feature.home.di

import com.ngoctientnt.template.core.navigation.DetailRoute
import com.ngoctientnt.template.core.navigation.FavoriteRoute
import com.ngoctientnt.template.core.navigation.NavEntryInstaller
import com.ngoctientnt.template.feature.home.detail.DetailScreen
import com.ngoctientnt.template.feature.home.favorite.FavoriteScreen
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
object HomeNavigationModule {

    @Provides
    @IntoSet
    fun provideHomeEntries(): NavEntryInstaller = {
        entry<DetailRoute> { route -> DetailScreen(id = route.id) }
        entry<FavoriteRoute> { FavoriteScreen() }
    }
}
