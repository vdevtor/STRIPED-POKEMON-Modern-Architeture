package com.vitorthemyth.domain.utils

object PokemonImageUrlBuilder {
    fun build(id: Int): String {
        return "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
    }
}

