package com.vitorthemyth.features.presentation.home.model

import androidx.annotation.ColorRes
import com.vitorthemyth.common.R

internal data class PokemonItemUi(
    val id: Int,
    val name: String,
    val imageUrl: String,
    val style: PokemonItemStyle
)

internal enum class PokemonItemStyle(
    @ColorRes val backgroundColor: Int,
    @ColorRes val textColor: Int
) {
    LIGHT(
        backgroundColor = R.color.white,
        textColor = R.color.black
    ),

    DARK(
        backgroundColor = R.color.black,
        textColor = R.color.white
    )
}