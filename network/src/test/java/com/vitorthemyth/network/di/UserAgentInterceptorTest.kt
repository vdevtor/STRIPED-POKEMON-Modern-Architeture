package com.vitorthemyth.network.di

import okhttp3.Request
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.test.assertEquals

class UserAgentInterceptorTest {
    private lateinit var serverMockWebServer: MockWebServer

    @Before
    fun setup() {
        serverMockWebServer = MockWebServer()
        serverMockWebServer.start()
    }

    @After()
    fun tearDown() {
        serverMockWebServer.shutdown()
    }

    @Test
    fun `should add user agent header to request`() {
        serverMockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setBody("{}")
        )

        val client = provideOkhttpClient(
            userAgentInterceptor = provideUserAgentInterceptor(),
            loggingInterceptor = provideLoggingInterceptor(isDebug = false)
        )

        val request = Request.Builder()
            .url(serverMockWebServer.url("/pokemon/1"))
            .build()

        client.newCall(request)
            .execute()
            .use { response ->
                assertEquals(
                    200,
                    response.code
                )
            }

        val recordRequest = serverMockWebServer.takeRequest()
        assertEquals(
            "PokemonRevolut/1.0",
            recordRequest.getHeader("User-Agent")
        )
    }
}