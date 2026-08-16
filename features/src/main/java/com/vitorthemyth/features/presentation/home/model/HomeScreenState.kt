package com.vitorthemyth.features.presentation.home.model

internal sealed interface HomeScreenState {

    data object Loading : HomeScreenState

    data class Success(
        val items: List<PokemonItemUi>
    ) : HomeScreenState

    data class Error(
        val message: String
    ) : HomeScreenState
}