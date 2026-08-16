package com.vitorthemyth.pokemonrevolut.di

import com.vitorthemyth.data.di.dataModule
import com.vitorthemyth.features.di.featuresModule
import com.vitorthemyth.network.config.NetworkConfig
import com.vitorthemyth.network.di.networkModule
import org.koin.core.module.Module

private const val POKE_API_BASE_URL =
    "https://pokeapi.co/api/v2/"
fun appModules() : List<Module> {
    return listOf(
        networkModule(
            config = NetworkConfig( POKE_API_BASE_URL)
        ),
        dataModule(),
        useCaseModule(),
        featuresModule()
    )
}
//network module gives this retrofit