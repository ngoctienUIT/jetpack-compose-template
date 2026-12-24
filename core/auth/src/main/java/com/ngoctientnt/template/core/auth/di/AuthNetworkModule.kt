package com.ngoctientnt.template.core.auth.di

import com.ngoctientnt.template.core.auth.data.remote.AuthApiService
import com.ngoctientnt.template.core.auth.network.AuthInterceptor
import com.ngoctientnt.template.core.auth.network.ForbiddenInterceptor
import com.ngoctientnt.template.core.auth.network.TokenAuthenticator
import com.ngoctientnt.template.core.network.di.AuthenticatedOkHttpClient
import com.ngoctientnt.template.core.network.di.AuthenticatedRetrofit
import com.ngoctientnt.template.core.network.di.PublicOkHttpClient
import com.ngoctientnt.template.core.network.di.PublicRetrofit
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.Dispatcher
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthNetworkModule {

    @Provides
    @Singleton
    @AuthenticatedOkHttpClient
    fun provideAuthenticatedOkHttpClient(
        @PublicOkHttpClient publicClient: OkHttpClient,
        authInterceptor: AuthInterceptor,
        forbiddenInterceptor: ForbiddenInterceptor,
        tokenAuthenticator: TokenAuthenticator,
    ): OkHttpClient = publicClient.newBuilder()
        // Own dispatcher: ForbiddenInterceptor cancels every call on it, which must not hit public calls.
        .dispatcher(Dispatcher())
        .addInterceptor(authInterceptor)
        .addNetworkInterceptor(forbiddenInterceptor)
        .authenticator(tokenAuthenticator)
        .build()

    @Provides
    @Singleton
    @AuthenticatedRetrofit
    fun provideAuthenticatedRetrofit(
        @PublicRetrofit publicRetrofit: Retrofit,
        @AuthenticatedOkHttpClient okHttpClient: OkHttpClient,
    ): Retrofit = publicRetrofit.newBuilder().client(okHttpClient).build()

    @Provides
    @Singleton
    fun provideAuthApiService(
        @PublicRetrofit retrofit: Retrofit,
    ): AuthApiService = retrofit.create(AuthApiService::class.java)
}
