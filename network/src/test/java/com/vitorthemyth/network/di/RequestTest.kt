package com.vitorthemyth.network.di


import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before

class RequestTest {

    private lateinit var server: MockWebServer

    @Before
    fun setup() {
        server = MockWebServer()
        server.start()
    }

    @After
    fun tearDown(){
        server.shutdown()
    }
}