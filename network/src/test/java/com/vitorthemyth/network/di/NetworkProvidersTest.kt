package com.vitorthemyth.network.di

import okhttp3.logging.HttpLoggingInterceptor
import org.junit.Test
import kotlin.test.assertEquals

class NetworkProvidersTest {

    @Test
    fun `should use body logging when debug level is DEBUG`() {
        val interceptor = provideLoggingInterceptor(
            isDebug = true
        )

        assertEquals(
            HttpLoggingInterceptor.Level.BODY,
            interceptor.level
        )
    }

    @Test
    fun `should use none logging when debug level is not DEBUG`() {
        val interceptor = provideLoggingInterceptor(
            isDebug = false
        )

        assertEquals(
            HttpLoggingInterceptor.Level.NONE,
            interceptor.level
        )
    }

    @Test
    fun `should properly configure okhttp timeouts`() {
        val userAgentInterceptor = provideUserAgentInterceptor()
        val logging = provideLoggingInterceptor(isDebug = true)
        val client = provideOkhttpClient(
            userAgentInterceptor = userAgentInterceptor,
            loggingInterceptor = logging
        )

        assertEquals(30_000,client.connectTimeoutMillis)
        assertEquals(30_000,client.writeTimeoutMillis)
        assertEquals(30_000,client.readTimeoutMillis)

    }

    //must be the exact order it´s added
    @Test
    fun `should add network interceptors`() {
        val userAgentInterceptor = provideUserAgentInterceptor()
        val logging = provideLoggingInterceptor(isDebug = true)
        val client = provideOkhttpClient(
            userAgentInterceptor = userAgentInterceptor,
            loggingInterceptor = logging
        )

        assertEquals(
            listOf(
                userAgentInterceptor,
                logging
            ),
            client.interceptors
        )
    }
}