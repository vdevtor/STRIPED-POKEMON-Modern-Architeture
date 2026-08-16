package com.vitorthemyth.domain.usecase

import app.cash.turbine.test
import com.vitorthemyth.domain.model.ObservePokemonPageParams
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.repository.PokemonRepository
import com.vitorthemyth.domain.result.Resource
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertSame

class FlowUseCaseTest {
    private val repository: PokemonRepository = mock()
    private val useCase = ObservePokemonPageUseCase(repository)

    @Test
    fun `flow should emit loading before success turbine`() = runTest {

        val fakePage = PokemonPage(
            items = listOf(),
            currentOffset = 0,
            nextOffset = 0,
            previousOffset = 0,
            totalCount = 0
        )

        whenever(repository.observePokemonPage(any(), any()))
            .thenReturn(flowOf(fakePage))

        useCase(ObservePokemonPageParams(offset = 0, limit = 20)).test {

            assertEquals(Resource.Loading, awaitItem())
            assertIs<Resource.Success<PokemonPage>>(awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `should emit error when throws`() = runTest {
        val exception = IllegalStateException("Database Error")

        whenever(repository.observePokemonPage(any(), any()))
            .thenReturn(
                flow {
                    throw exception
                }
            )

        useCase(ObservePokemonPageParams(offset = 0, limit = 20)).test {

            // Loading deve vir primeiro
            assertEquals(Resource.Loading, awaitItem())

            // Depois o erro
            val emittedError = awaitItem() as Resource.Error
            assertEquals("Database Error", emittedError.throwable.message)
            assertSame(exception, emittedError.throwable)
            cancelAndIgnoreRemainingEvents()
        }
    }


    @Test
    fun `flow should emit loading before success`() = runTest {
        val useCase = FlowUseCaseFake(
            resultFlow = flowOf("bulbasaur")
        )

        val emissions = useCase(Unit).toList()
        assertEquals(
            listOf(
                Resource.Loading,
                Resource.Success("bulbasaur")
            ),
            emissions
        )
    }

    @Test
    fun `should emit Error when throws`() = runTest {
        val exception = IllegalStateException("Database error")
        val useCase = FlowUseCaseFake(
            resultFlow = flow {
                throw exception
            }
        )

        val emissions = useCase(Unit).toList()
        assertEquals(Resource.Loading, emissions[0])
        val error = emissions[1] as Resource.Error
        assertSame(exception, error.throwable)
    }
}