package com.ngoctientnt.template.core.network.error

import com.ngoctientnt.template.core.common.error.ApiUiErrors

/** Message key or server message that is safe to show; never the raw technical message. */
fun Throwable.uiErrorMessage(): String = when (this) {
    is ApiException.Http -> message ?: ApiUiErrors.UNKNOWN
    is ApiException.Network -> ApiUiErrors.NETWORK
    else -> ApiUiErrors.UNKNOWN
}

sealed class ApiException(
    message: String,
) : Exception(message) {

    class Http(
        val code: Int,
        message: String,
        val errorCode: String? = null,
        val rawBody: String? = null,
    ) : ApiException(message)

    class Network(
        message: String,
    ) : ApiException(message)

    class Unknown(
        message: String,
    ) : ApiException(message)
}
