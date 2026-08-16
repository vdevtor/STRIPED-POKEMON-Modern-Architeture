package com.vitorthemyth.features.presentation.home.mapper

import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.result.Resource
import com.vitorthemyth.features.presentation.home.model.HomeScreenState


private const val DEFAULT_ERROR_MESSAGE = "Something went wrong"

internal fun Resource<PokemonPage>.toScreenState(): HomeScreenState {
    return when (this) {
        Resource.Loading ->
            HomeScreenState.Loading

        is Resource.Success ->
            HomeScreenState.Success(
                items = data.items.mapIndexed { index, entry ->
                    entry.toUi(index)
                }
            )

        is Resource.Error ->
            HomeScreenState.Error(
                message = throwable.message
                    ?: DEFAULT_ERROR_MESSAGE
            )
    }
}