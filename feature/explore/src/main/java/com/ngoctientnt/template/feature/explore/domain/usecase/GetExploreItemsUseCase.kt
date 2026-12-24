package com.ngoctientnt.template.feature.explore.domain.usecase

import androidx.paging.PagingData
import com.ngoctientnt.template.feature.explore.domain.ExploreItem
import com.ngoctientnt.template.feature.explore.domain.repository.ExploreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetExploreItemsUseCase @Inject constructor(
    private val repository: ExploreRepository,
) {
    operator fun invoke(): Flow<PagingData<ExploreItem>> = repository.getExploreItemsPaged()
}
