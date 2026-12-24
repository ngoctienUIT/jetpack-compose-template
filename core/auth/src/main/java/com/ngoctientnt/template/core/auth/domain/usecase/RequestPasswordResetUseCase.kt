package com.ngoctientnt.template.core.auth.domain.usecase

import com.ngoctientnt.template.core.auth.domain.repository.AuthRepository
import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.network.result.ApiResult
import javax.inject.Inject

/**
 * Never reveals whether an email has an account: "not found" looks like success, and the server's own
 * error text is dropped.
 */
class RequestPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository,
) {
    suspend operator fun invoke(email: String): ApiResult<Unit> {
        val result = authRepository.requestPasswordReset(email)
        return when {
            result !is ApiResult.HttpError -> result
            result.code in UNKNOWN_EMAIL_CODES -> ApiResult.Success(Unit)
            else -> result.copy(message = ApiUiErrors.UNKNOWN)
        }
    }

    private companion object {
        // Backends commonly answer an unknown address with 404 or 422.
        val UNKNOWN_EMAIL_CODES = setOf(404, 422)
    }
}
