package com.ngoctientnt.template.core.appinfo.network

import com.ngoctientnt.template.core.appinfo.AppInfoManager
import com.ngoctientnt.template.core.appinfo.config.AppInfoConfig
import com.ngoctientnt.template.core.common.config.NetworkConfig
import com.ngoctientnt.template.core.common.logging.AppLogger
import okhttp3.Interceptor
import okhttp3.Response
import java.text.Normalizer
import javax.inject.Inject

class AppInfoInterceptor @Inject constructor(
    private val appInfoManager: AppInfoManager,
    private val appInfoConfig: AppInfoConfig,
    private val networkConfig: NetworkConfig,
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        if (!networkConfig.attachAppInfoHeaders || !appInfoConfig.includeHttpHeaders) {
            return chain.proceed(chain.request())
        }

        val appInfo = appInfoManager.peekAppInfo()
        if (appInfo == null) {
            AppLogger.w(TAG, "AppInfo not ready — proceeding without metadata headers")
            return chain.proceed(chain.request())
        }

        val requestBuilder = chain.request().newBuilder()
            .header("User-Agent", appInfo.toUserAgent().toHeaderValue())

        appInfo.toHttpHeaders(appInfoConfig).forEach { (key, value) ->
            requestBuilder.header(key, value.toHeaderValue())
        }

        return chain.proceed(requestBuilder.build())
    }

    companion object {
        private const val TAG = "AppInfoInterceptor"
    }
}

/** OkHttp throws, which crashes the app, on any header character outside printable ASCII. */
internal fun String.toHeaderValue(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD)
        .replace(COMBINING_MARKS, "")
        .replace(NOT_PRINTABLE_ASCII, "?")

private val COMBINING_MARKS = Regex("\\p{Mn}+")
private val NOT_PRINTABLE_ASCII = Regex("[^ -~]")
