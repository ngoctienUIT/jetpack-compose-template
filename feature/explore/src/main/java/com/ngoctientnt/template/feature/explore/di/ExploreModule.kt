package com.ngoctientnt.template.feature.explore.di

import com.ngoctientnt.template.core.network.di.AuthenticatedRetrofit
import com.ngoctientnt.template.feature.explore.data.ExploreRepositoryImpl
import com.ngoctientnt.template.feature.explore.data.remote.ExploreApiService
import com.ngoctientnt.template.feature.explore.domain.repository.ExploreRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ExploreModule {

    @Binds
    @Singleton
    abstract fun bindExploreRepository(impl: ExploreRepositoryImpl): ExploreRepository

    companion object {
        @Provides
        @Singleton
        fun provideExploreApiService(@AuthenticatedRetrofit retrofit: Retrofit): ExploreApiService =
            retrofit.create(ExploreApiService::class.java)
    }
}
