package com.ngoctientnt.template.core.appinfo.network

import okhttp3.Headers
import org.junit.Assert.assertEquals
import org.junit.Test

class HeaderValueTest {
    @Test
    fun vietnameseAppNameIsAcceptedByOkHttp() {
        val value = "Tom & Jerry's Cửa hàng/1.0".toHeaderValue()

        assertEquals("Tom & Jerry's Cua hang/1.0", Headers.headersOf("User-Agent", value)["User-Agent"])
    }

    @Test
    fun charactersWithoutAnAsciiFormAreReplaced() {
        assertEquals("??? ?1", "日本語 \n1".toHeaderValue())
    }
}
