package com.vitorthemyth.data.remote.datasource

import com.vitorthemyth.data.remote.api.PokemonApi
import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto

internal class PokemonRemoteDataSourceImp(
    private val pokemonApi: PokemonApi
) : PokemonRemoteDataSource {
    override suspend fun getPokemonPage(
        offset: Int,
        limit: Int
    ): PokemonPageResponseDto {
        return pokemonApi.getPokemonPage(
            offset = offset,
            limit = limit
        )
    }
}

//here we got suspend and not flow cause the remote api call
//is on demand punctual