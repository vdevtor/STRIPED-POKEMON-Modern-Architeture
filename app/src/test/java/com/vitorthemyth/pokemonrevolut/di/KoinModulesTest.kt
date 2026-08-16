package com.vitorthemyth.pokemonrevolut.di

import org.junit.Test
import org.koin.core.annotation.KoinExperimentalAPI
import org.koin.test.verify.verify
import org.koin.test.verify.verifyAll

class KoinModulesTest {

    @OptIn(KoinExperimentalAPI::class)
    @Test
    fun `should verify dependency injection graph`() {
        appModules().verifyAll()
    }
}