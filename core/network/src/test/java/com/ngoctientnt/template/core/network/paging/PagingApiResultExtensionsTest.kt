package com.ngoctientnt.template.core.network.paging

import androidx.paging.PagingSource.LoadResult
import com.ngoctientnt.template.core.common.error.ApiUiErrors
import com.ngoctientnt.template.core.network.error.uiErrorMessage
import com.ngoctientnt.template.core.network.result.ApiResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PagingApiResultExtensionsTest {
    @Test
    fun cursorPagingOnlyMovesForward() {
        val result = ApiResult.Success(PagedResponse(items = listOf("a"), nextCursor = "c2"))
            .toCursorLoadResult() as LoadResult.Page

        assertNull(result.prevKey)
        assertEquals("c2", result.nextKey)
    }

    @Test
    fun networkErrorsHideTechnicalMessage() {
        val result: PagingApiResult<String> = ApiResult.NetworkError("Unable to resolve host api.acme.com")
        val error = (result.toPageLoadResult(1) as LoadResult.Error).throwable

        assertEquals(ApiUiErrors.NETWORK, error.uiErrorMessage())
        assertEquals(ApiUiErrors.UNKNOWN, IllegalStateException("boom").uiErrorMessage())
    }

    @Test
    fun httpErrorsKeepServerMessage() {
        val result: PagingApiResult<String> = ApiResult.HttpError(code = 422, message = "Page is too large")
        val error = (result.toPageLoadResult(1) as LoadResult.Error).throwable

        assertEquals("Page is too large", error.uiErrorMessage())
    }
}
