package com.ngoctientnt.template.core.auth.domain.usecase

import com.ngoctientnt.template.core.auth.domain.model.SessionState
import com.ngoctientnt.template.core.auth.session.SessionManager
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveSessionUseCase @Inject constructor(
    private val sessionManager: SessionManager,
) {
    operator fun invoke(): Flow<SessionState> = sessionManager.observeSession()
}
