package com.vitorthemyth.domain.usecase

import app.cash.turbine.test
import com.vitorthemyth.domain.model.ObservePokemonPageParams
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.repository.PokemonRepository
import com.vitorthemyth.domain.result.Resource
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

class ObserverPokemonPageUseCaseTest {
    private val repository: PokemonRepository = mock()
    private lateinit var useCase: ObservePokemonPageUseCase


    @Before
    fun setup() {
        useCase = ObservePokemonPageUseCase(repository)
    }

    @Test
    fun `should delegate params to repository`() = runTest {
        val params = ObservePokemonPageParams(0, 20)

        whenever(repository.observePokemonPage(any(), any()))
            .thenReturn(
                flow { emit(providePokemonPage()) }
            )

        useCase(params).test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }

        verify(repository).observePokemonPage(
            offset = 0,
            limit = 20
        )
    }

    @Test
    fun `should emit loading followed by success`() = runTest {
        val page = providePokemonPage()
        val params = ObservePokemonPageParams(0, 20)

        whenever(repository.observePokemonPage(any(), any())).thenReturn(
            flow { emit(page) }
        )

        useCase(params).test {
            assertIs<Resource.Loading>(awaitItem())

            val successItem = awaitItem()
            assertIs<Resource.Success<PokemonPage>>(successItem)
            assertEquals(page, successItem.data)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should return error when repository flow fails`() = runTest {
        val params = ObservePokemonPageParams(0, 20)
        val exception = RuntimeException("Network Error")
        whenever(repository.observePokemonPage(any(), any()))
            .thenReturn(
                flow {
                    throw exception
                }
            )

        useCase(params).test {
            assertIs<Resource.Loading>(awaitItem())
            val error = awaitItem()
            assertIs<Resource.Error>(error)
            assertEquals(exception.message, error.throwable.message)
            cancelAndIgnoreRemainingEvents()
        }
    }


    @Test
    fun `should throw when offset is negative`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            useCase(
                ObservePokemonPageParams(
                    -30,
                    40
                )
            ).test {
                awaitItem()
                cancelAndIgnoreRemainingEvents()
            }
        }

        verifyNoInteractions(repository)
    }

    @Test
    fun `should throw when limit is smaller than 0`() = runTest {
        assertFailsWith<IllegalArgumentException> {
            useCase(
                ObservePokemonPageParams(
                    10,
                    -3
                )
            ).test {
                awaitItem()
                cancelAndIgnoreRemainingEvents()
            }
        }

        verifyNoInteractions(repository)
    }

    private fun providePokemonPage() = PokemonPage(
        items = listOf(),
        currentOffset = 4482,
        nextOffset = 2590,
        previousOffset = 5387,
        totalCount = 1167
    )
}