package com.vitorthemyth.data.mapper

import com.vitorthemyth.data.remote.dto.PokemonListItemDto
import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto
import com.vitorthemyth.domain.model.PokedexListEntry
import com.vitorthemyth.domain.model.PokemonPage
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNull
import junit.framework.TestCase.fail
import org.junit.Test

class PokemonPageMapperTest {

    @Test
    fun `should map response dto to domain page`() {
        val response = PokemonPageResponseDto(
            count = 1_302,
            next = "https://pokeapi.co/api/v2/pokemon?offset=20&limit=20",
            previous = null,
            results = listOf(
                PokemonListItemDto(
                    name = "bulbasaur",
                    url = "https://pokeapi.co/api/v2/pokemon/1/"
                ),
                PokemonListItemDto(
                    name = "ivysaur",
                    url = "https://pokeapi.co/api/v2/pokemon/2/"
                )
            )
        )

        val result = response.toDomain(
            currentOffset = 0,
            limit = 20
        )

        val expected = PokemonPage(
            items = listOf(
                PokedexListEntry(
                    id = 1,
                    name = "bulbasaur",
                    imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png"
                ),
                PokedexListEntry(
                    id = 2,
                    name = "ivysaur",
                    imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/2.png"
                )
            ),
            currentOffset = 0,
            nextOffset = 20,
            previousOffset = null,
            totalCount = 1_302
        )

        assertEquals(expected, result)
    }

    @Test
    fun `should calculate previous offset and return null next offset on last page`() {
        val response = PokemonPageResponseDto(
            count = 40,
            next = null,
            previous = "https://pokeapi.co/api/v2/pokemon?offset=0&limit=20",
            results = emptyList()
        )

        val result = response.toDomain(
            currentOffset = 20,
            limit = 20
        )

        assertEquals(20, result.currentOffset)
        assertEquals(0, result.previousOffset)
        assertNull(result.nextOffset)
        assertEquals(40, result.totalCount)
    }

    @Test
    fun `should throw when pokemon url does not contain a valid id`() {
        val response = PokemonPageResponseDto(
            count = 1,
            next = null,
            previous = null,
            results = listOf(
                PokemonListItemDto(
                    name = "bulbasaur",
                    url = "invalid-pokemon-url"
                )
            )
        )

        try {
            response.toDomain(
                currentOffset = 0,
                limit = 20
            )

            fail("Expected IllegalArgumentException")
        } catch (exception: IllegalArgumentException) {
            assertEquals(
                "Unable to extract Pokémon ID from URL: invalid-pokemon-url",
                exception.message
            )
        }
    }
}