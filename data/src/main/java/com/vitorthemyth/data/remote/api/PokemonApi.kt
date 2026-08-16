package com.vitorthemyth.data.remote.api

import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto
import retrofit2.http.GET
import retrofit2.http.Query


internal interface PokemonApi {
    @GET("pokemon")
    suspend fun getPokemonPage(
        @Query("offset") offset: Int,
        @Query("limit") limit: Int,
    ): PokemonPageResponseDto
}

//we use directly the dto here cause it retorn the dto on 2xx
//handle invalid request  with HttpException
//so the flow can catch it then convert to Resource.Error
//retrofit supports suspend functions that returns directly the response
