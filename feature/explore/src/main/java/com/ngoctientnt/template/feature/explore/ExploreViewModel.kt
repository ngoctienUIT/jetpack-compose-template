package com.ngoctientnt.template.feature.explore

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.ngoctientnt.template.feature.explore.domain.ExploreItem
import com.ngoctientnt.template.feature.explore.domain.usecase.GetExploreItemsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Paging owns loading, error and retry state, so this list needs no MVI contract of its own. */
@HiltViewModel
class ExploreViewModel @Inject constructor(
    getExploreItemsUseCase: GetExploreItemsUseCase,
) : ViewModel() {
    val items: Flow<PagingData<ExploreItem>> = getExploreItemsUseCase().cachedIn(viewModelScope)
}
