package com.vitorthemyth.domain.usecase

import com.vitorthemyth.domain.model.ObservePokemonPageParams
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.repository.PokemonRepository
import kotlinx.coroutines.flow.Flow

class ObservePokemonPageUseCase(
    private val repository: PokemonRepository
) : FlowUseCase<ObservePokemonPageParams, PokemonPage>() {

    override fun execute(params: ObservePokemonPageParams): Flow<PokemonPage> {
        require(params.offset >= 0) {
            "Offset must not be negative"
        }

        require(params.limit > 0) {
            "Limit must be greater than 0"
        }

        return repository.observePokemonPage(
            offset = params.offset,
            limit = params.limit
        )
    }
}