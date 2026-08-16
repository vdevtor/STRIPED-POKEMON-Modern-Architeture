package com.vitorthemyth.features.presentation.home.mapper

import com.vitorthemyth.domain.model.PokedexListEntry
import com.vitorthemyth.features.presentation.home.model.PokemonItemStyle
import com.vitorthemyth.features.presentation.home.model.PokemonItemUi

internal fun PokedexListEntry.toUi(index: Int): PokemonItemUi {
    return PokemonItemUi(
        id = id,
        name = name.replaceFirstChar { it.uppercase() },
        imageUrl = imageUrl,
        style = if (index % 2 == 0) {
            PokemonItemStyle.DARK
        } else {
            PokemonItemStyle.LIGHT
        }
    )
}