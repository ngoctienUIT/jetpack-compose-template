package com.ngoctientnt.template.feature.explore.data

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.ngoctientnt.template.core.common.paging.PagingDefaults
import com.ngoctientnt.template.feature.explore.domain.ExploreItem
import com.ngoctientnt.template.feature.explore.domain.repository.ExploreRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Provider

class ExploreRepositoryImpl @Inject constructor(
    private val explorePagingSourceProvider: Provider<ExplorePagingSource>,
) : ExploreRepository {

    override fun getExploreItemsPaged(): Flow<PagingData<ExploreItem>> = Pager(
        config = PagingConfig(
            pageSize = PagingDefaults.PAGE_SIZE,
            initialLoadSize = PagingDefaults.PAGE_SIZE,
            enablePlaceholders = false,
        ),
        pagingSourceFactory = { explorePagingSourceProvider.get() },
    ).flow
}
