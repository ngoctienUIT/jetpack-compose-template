package com.ngoctientnt.template.core.database.domain.usecase

import androidx.paging.PagingData
import com.ngoctientnt.template.core.database.domain.model.User
import com.ngoctientnt.template.core.database.domain.repository.UserRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class ObserveUsersPagedUseCase @Inject constructor(
    private val userRepository: UserRepository,
) {
    operator fun invoke(): Flow<PagingData<User>> = userRepository.getUsersPaged()
}
