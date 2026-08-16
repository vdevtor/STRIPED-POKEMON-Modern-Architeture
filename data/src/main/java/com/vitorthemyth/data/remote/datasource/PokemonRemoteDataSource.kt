package com.vitorthemyth.data.remote.datasource

import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto

internal interface PokemonRemoteDataSource {
    suspend fun getPokemonPage(
        offset: Int,
        limit: Int
    ): PokemonPageResponseDto
}