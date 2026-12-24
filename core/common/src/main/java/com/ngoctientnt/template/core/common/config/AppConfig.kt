package com.ngoctientnt.template.core.common.config

import java.net.URI

enum class AppEnvironment {
    STAGING,
    PRODUCTION,
}

/** Immutable, validated runtime configuration assembled once by the DI composition root. */
data class AppConfig(
    val apiBaseUrl: String,
    val environment: AppEnvironment,
    val buildType: String,
    val versionName: String,
    val versionCode: Int,
    val isDebug: Boolean,
    val splashDelayMs: Long,
    val imageDiskCacheDir: String,
) {
    init {
        val baseUri = runCatching { URI(apiBaseUrl) }.getOrNull()
        require(baseUri?.scheme == "https" && !baseUri.host.isNullOrBlank()) {
            "API base URL must be an absolute HTTPS URL"
        }
        require(apiBaseUrl.endsWith('/')) { "API base URL must end with '/'" }
        require(splashDelayMs in 0..10_000) { "Splash delay must be between 0 and 10 seconds" }
        require(imageDiskCacheDir.matches(Regex("[a-zA-Z0-9_-]+"))) {
            "Image cache directory must be a simple directory name"
        }
    }

    val isProduction: Boolean
        get() = environment == AppEnvironment.PRODUCTION

    companion object {
        const val MIN_PASSWORD_LENGTH = 8
    }
}
