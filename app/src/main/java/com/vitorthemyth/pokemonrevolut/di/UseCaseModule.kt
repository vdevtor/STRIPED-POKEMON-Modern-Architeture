package com.vitorthemyth.pokemonrevolut.di

import com.vitorthemyth.domain.usecase.ObservePokemonPageUseCase
import org.koin.dsl.module

fun useCaseModule() = module {
    factory {
        ObservePokemonPageUseCase(
            repository = get()
        )
    }
}