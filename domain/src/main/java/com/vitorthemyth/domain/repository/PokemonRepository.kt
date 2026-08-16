package com.vitorthemyth.domain.repository

import com.vitorthemyth.domain.model.PokemonPage
import kotlinx.coroutines.flow.Flow

interface PokemonRepository {
    fun observePokemonPage(
        offset: Int,
        limit: Int
    ): Flow<PokemonPage>
}