package com.vitorthemyth.data.mapper

import com.vitorthemyth.data.remote.dto.PokemonListItemDto
import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto
import com.vitorthemyth.domain.model.PokedexListEntry
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.utils.PokemonImageUrlBuilder

internal fun PokemonPageResponseDto.toDomain(
    currentOffset: Int,
    limit: Int
): PokemonPage {
    return PokemonPage(
        items = results.map(PokemonListItemDto::toDomain),
        currentOffset = currentOffset,
        nextOffset = if (next != null) {
            currentOffset + limit
        } else {
            null
        },
        previousOffset = if (previous != null) {
            (currentOffset - limit).coerceAtLeast(0)
        } else {
            null
        },
        totalCount = count
    )
}

private fun PokemonListItemDto.toDomain(): PokedexListEntry {
    val pokemonId = extractPokemonId(url)

    return PokedexListEntry(
        id = pokemonId,
        name = name,
        imageUrl = PokemonImageUrlBuilder.build(pokemonId)
    )
}

private fun extractPokemonId(url: String): Int {
    return url
        .trimEnd('/')
        .substringAfterLast('/')
        .toIntOrNull()
        ?: throw IllegalArgumentException(
            "Unable to extract Pokémon ID from URL: $url"
        )
}

// constructed by pure functions so it doesn't need injection on koin
