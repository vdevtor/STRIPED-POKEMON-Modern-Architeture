package com.vitorthemyth.domain.model

data class PokemonPage(
    val items: List<PokedexListEntry>,
    val currentOffset: Int,
    val nextOffset: Int?,
    val previousOffset: Int?,
    val totalCount: Int
)