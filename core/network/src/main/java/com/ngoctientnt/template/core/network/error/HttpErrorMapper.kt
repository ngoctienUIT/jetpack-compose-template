package com.ngoctientnt.template.core.network.error

import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.network.dto.ApiErrorResponseDto
import com.ngoctientnt.template.core.network.result.ApiResult
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HttpErrorMapper @Inject constructor(
    private val json: Json,
) {

    fun map(httpException: HttpException): ApiResult.HttpError {
        val rawBody = httpException.response()?.errorBody()?.string()
        val parsedError = rawBody?.let { body ->
            runCatching { json.decodeFromString<ApiErrorResponseDto>(body) }.getOrNull()
        }

        return ApiResult.HttpError(
            code = httpException.code(),
            // HTTP/2 has no reason phrase, so message() is often empty.
            message = listOf(parsedError?.message, httpException.message())
                .firstOrNull { !it.isNullOrBlank() } ?: ApiUiErrors.UNKNOWN,
            errorCode = parsedError?.code,
            rawBody = rawBody,
        )
    }
}
