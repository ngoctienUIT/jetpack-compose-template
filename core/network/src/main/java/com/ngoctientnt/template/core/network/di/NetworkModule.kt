package com.ngoctientnt.template.core.network.di

import com.ngoctientnt.template.core.appinfo.network.AppInfoInterceptor
import com.ngoctientnt.template.core.common.config.AppConfig
import com.ngoctientnt.template.core.common.config.NetworkConfig
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

/** Unauthenticated networking. :core:auth builds the authenticated client on top of it. */
@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    @PublicOkHttpClient
    fun providePublicOkHttpClient(
        networkConfig: NetworkConfig,
        appInfoInterceptor: AppInfoInterceptor,
    ): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(networkConfig.connectTimeoutSeconds, TimeUnit.SECONDS)
        .readTimeout(networkConfig.readTimeoutSeconds, TimeUnit.SECONDS)
        .writeTimeout(networkConfig.writeTimeoutSeconds, TimeUnit.SECONDS)
        .callTimeout(networkConfig.callTimeoutSeconds, TimeUnit.SECONDS)
        .apply {
            if (networkConfig.attachAppInfoHeaders) addInterceptor(appInfoInterceptor)
            if (networkConfig.enableHttpLogging) addInterceptor(loggingInterceptor())
        }
        .build()

    @Provides
    @Singleton
    @PublicRetrofit
    fun providePublicRetrofit(
        @PublicOkHttpClient okHttpClient: OkHttpClient,
        json: Json,
        appConfig: AppConfig,
    ): Retrofit = Retrofit.Builder()
        .baseUrl(appConfig.apiBaseUrl)
        .client(okHttpClient)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()

    private fun loggingInterceptor() = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
        redactHeader("Authorization")
    }
}
