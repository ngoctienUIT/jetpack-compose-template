package com.ngoctientnt.template.core.network.error

import com.ngoctientnt.template.core.common.error.ApiUiErrors
import kotlinx.serialization.json.Json
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response

class HttpErrorMapperTest {
    private val mapper = HttpErrorMapper(Json { ignoreUnknownKeys = true })

    @Test
    fun http2ErrorWithoutBodyStillHasAMessage() {
        assertEquals(ApiUiErrors.UNKNOWN, mapper.map(http2Error(body = "")).message)
    }

    @Test
    fun serverMessageWins() {
        assertEquals("Out of stock", mapper.map(http2Error(body = """{"message":"Out of stock"}""")).message)
    }

    /** HTTP/2 has no reason phrase, so OkHttp reports an empty message. */
    private fun http2Error(body: String): HttpException {
        val raw = okhttp3.Response.Builder()
            .request(Request.Builder().url("https://api.example.com/").build())
            .protocol(Protocol.HTTP_2)
            .code(500)
            .message("")
            .build()
        return HttpException(Response.error<Unit>(body.toResponseBody(), raw))
    }
}
