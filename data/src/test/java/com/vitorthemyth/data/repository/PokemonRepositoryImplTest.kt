package com.vitorthemyth.data.repository

import android.net.http.NetworkException
import app.cash.turbine.test
import com.vitorthemyth.data.remote.datasource.PokemonRemoteDataSource
import com.vitorthemyth.data.remote.dto.PokemonListItemDto
import com.vitorthemyth.data.remote.dto.PokemonPageResponseDto
import com.vitorthemyth.domain.model.PokedexListEntry
import com.vitorthemyth.domain.model.PokemonPage
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.single
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import retrofit2.HttpException
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame
import kotlin.test.fail

class PokemonRepositoryImplTest {
    private lateinit var remoteDataSource: PokemonRemoteDataSource
    private lateinit var repository: PokemonRepositoryImp


    @Before
    fun setup() {
        remoteDataSource = mock()
        repository = PokemonRepositoryImp(remoteDataSource)
    }

    @Test
    fun `should request remote page and emit mapped domain page`() = runTest {
        val response = createResponseDto()
        whenever(remoteDataSource.getPokemonPage(any(), any()))
            .thenReturn(response)

        repository.observePokemonPage(0, 20).test {
            val result = awaitItem()
            assertEquals(expectedItem(),result)
            verify(remoteDataSource).getPokemonPage(0,20)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should propagate exception when remote data source fails`() = runTest {
        val exception = IllegalStateException("Remote request failed")
        whenever(remoteDataSource.getPokemonPage(any(),any()))
            .thenThrow(exception)

        repository.observePokemonPage(0,20).test {
           val error = awaitError()
            assertIs<IllegalStateException>(error)
            assertEquals("Remote request failed",error.message)
            assertSame(exception,error)
        }
    }

    @Test
    fun `should propagate exception when remote data source fails standard`() = runTest {
        val exception = IllegalStateException("Remote request failed")
        whenever(remoteDataSource.getPokemonPage(any(),any()))
            .thenThrow(exception)

        try {
            repository.observePokemonPage(0,20).single()
            fail("Expected IllegalStateException")
        }catch (e: IllegalStateException){
            assertEquals(exception,e)
        }
    }

    private fun createResponseDto(): PokemonPageResponseDto {
        return PokemonPageResponseDto(
            count = 1_302,
            next = "https://pokeapi.co/api/v2/pokemon?offset=20&limit=20",
            previous = null,
            results = listOf(
                PokemonListItemDto(
                    name = "bulbasaur",
                    url = "https://pokeapi.co/api/v2/pokemon/1/"
                )
            )
        )
    }

    private fun expectedItem() = PokemonPage(
        items = listOf(
            PokedexListEntry(
                id = 1,
                name = "bulbasaur",
                imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/1.png"
            )
        ),
        currentOffset = 0,
        nextOffset = 20,
        previousOffset = null,
        totalCount = 1_302
    )
}