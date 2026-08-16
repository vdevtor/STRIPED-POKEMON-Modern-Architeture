package com.vitorthemyth.data.di

import com.vitorthemyth.data.remote.api.PokemonApi
import com.vitorthemyth.data.remote.datasource.PokemonRemoteDataSource
import com.vitorthemyth.data.remote.datasource.PokemonRemoteDataSourceImp
import com.vitorthemyth.data.repository.PokemonRepositoryImp
import com.vitorthemyth.domain.repository.PokemonRepository
import org.koin.dsl.module
import retrofit2.Retrofit

fun dataModule() = module {
    single<PokemonApi> {
        get<Retrofit>().create(PokemonApi::class.java)
    }

    single<PokemonRemoteDataSource> {
        PokemonRemoteDataSourceImp(
            pokemonApi = get()
        )
    }

    //we can share them cause they do have mutable data, it only calls the api
    //we dont really benefit of creating many instances
    //it´s not specific to one screen
    //we dont want some settings being set up many time like our web clients so on
    // use cases are lighter, cheap and most of the time are connected to their caller


    single<PokemonRepository> {
        PokemonRepositoryImp(get())
    }
}