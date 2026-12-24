package com.ngoctientnt.template.core.auth.network

import com.ngoctientnt.template.core.auth.session.SessionManager
import com.ngoctientnt.template.core.common.logging.AppLogger
import com.ngoctientnt.template.core.network.di.AuthenticatedOkHttpClient
import dagger.Lazy
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ForbiddenInterceptor @Inject constructor(
    @AuthenticatedOkHttpClient private val authenticatedClient: Lazy<OkHttpClient>,
    private val sessionManager: SessionManager,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val response = chain.proceed(chain.request())

        if (response.code == HTTP_FORBIDDEN && !chain.request().url.encodedPath.contains(AUTH_PATH_SEGMENT)) {
            AppLogger.w(TAG, "403 Forbidden — cancelling in-flight calls and logging out")
            authenticatedClient.get().dispatcher.cancelAll()
            sessionManager.forceLogout()
        }

        return response
    }

    companion object {
        private const val TAG = "ForbiddenInterceptor"
        private const val HTTP_FORBIDDEN = 403
        private const val AUTH_PATH_SEGMENT = "/auth/"
    }
}
