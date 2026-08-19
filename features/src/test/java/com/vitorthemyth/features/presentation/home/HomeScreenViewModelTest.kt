package com.vitorthemyth.features.presentation.home

import app.cash.turbine.test
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.result.Resource
import com.vitorthemyth.domain.usecase.ObservePokemonPageUseCase
import com.vitorthemyth.features.presentation.home.model.HomeScreenState
import com.vitorthemyth.features.utils.MainDispatcherRule
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class HomeScreenViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val observePokemonPageUseCase: ObservePokemonPageUseCase = mockk()

    private lateinit var sut: HomeScreenViewModel

    @Test
    fun `initial state must be loading`() {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        // When
        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        // Then
        assertIs<HomeScreenState.Loading>(
            sut.screenState.value
        )
    }

    @Test
    fun `initialization must request first page`() {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        // When
        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        // Then
        verify(exactly = 1) {
            observePokemonPageUseCase(
                match { params ->
                    params.offset == 0 &&
                            params.limit == 20
                }
            )
        }
    }

    @Test
    fun `success must update state to success turbine`() = runTest {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        sut.screenState.test {

            // Estado inicial do StateFlow
            assertIs<HomeScreenState.Loading>(
                awaitItem()
            )

            runCurrent()
            val page = createPage(
                nextOffset = 20
            )

            // When
            flow.emit(
                Resource.Success(page)
            )

            // Then
            val state =
                assertIs<HomeScreenState.Success>(
                    awaitItem()
                )

            assertTrue(state.items.isEmpty())
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `success must update state to success`() = runTest {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        val page = createPage(
            nextOffset = 20
        )

        /*
         * Executa o launchIn(viewModelScope),
         * fazendo o ViewModel começar a coletar o Flow.
         */
        runCurrent()

        // When
        flow.emit(
            Resource.Success(page)
        )

        runCurrent()

        // Then
        val state = assertIs<HomeScreenState.Success>(
            sut.screenState.value
        )

        assertTrue(state.items.isEmpty())
    }

    @Test
    fun `error must update state to error`() = runTest {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        runCurrent()

        // When
        flow.emit(
            Resource.Error(
                IllegalStateException("Network error")
            )
        )

        runCurrent()

        // Then
        val state = assertIs<HomeScreenState.Error>(
            sut.screenState.value
        )

        assertEquals(
            "Network error",
            state.message
        )
    }

    @Test
    fun `error without message must use default error message`() = runTest {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        runCurrent()

        // When
        flow.emit(
            Resource.Error(
                Throwable()
            )
        )

        runCurrent()

        // Then
        val state = assertIs<HomeScreenState.Error>(
            sut.screenState.value
        )

        assertEquals(
            "Something went wrong",
            state.message
        )
    }

    @Test
    fun `loadNextPage must request next offset after success`() = runTest {

        // Given
        val firstPageFlow =
            MutableSharedFlow<Resource<PokemonPage>>()

        val secondPageFlow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(
                match { it.offset == 0 }
            )
        } returns firstPageFlow

        every {
            observePokemonPageUseCase(
                match { it.offset == 20 }
            )
        } returns secondPageFlow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        runCurrent()

        val firstPage = createPage(
            nextOffset = 20
        )

        firstPageFlow.emit(
            Resource.Success(firstPage)
        )

        runCurrent()

        // When
        sut.loadNextPage()

        runCurrent()

        // Then
        verify(exactly = 1) {
            observePokemonPageUseCase(
                match { params ->
                    params.offset == 20 &&
                            params.limit == 20
                }
            )
        }
    }

    @Test
    fun `loadNextPage must not request another page while loading`() {

        // Given
        val flow =
            MutableSharedFlow<Resource<PokemonPage>>()

        every {
            observePokemonPageUseCase(any())
        } returns flow

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        /*
         * O init já chamou loadNextPage().
         *
         * Como nenhuma resposta Success ou Error
         * foi recebida, isLoading continua true.
         */

        // When
        sut.loadNextPage()
        sut.loadNextPage()
        sut.loadNextPage()

        // Then
        verify(exactly = 1) {
            observePokemonPageUseCase(any())
        }
    }

    @Test
    fun `loadNextPage must not request another page when next offset is null`() =
        runTest {

            // Given
            val flow =
                MutableSharedFlow<Resource<PokemonPage>>()

            every {
                observePokemonPageUseCase(any())
            } returns flow

            sut = HomeScreenViewModel(
                useCase = observePokemonPageUseCase
            )

            runCurrent()

            val lastPage = createPage(
                nextOffset = null
            )

            flow.emit(
                Resource.Success(lastPage)
            )

            runCurrent()

            // When
            sut.loadNextPage()

            runCurrent()

            // Then
            verify(exactly = 1) {
                observePokemonPageUseCase(any())
            }
        }

    @Test
    fun `error must allow retrying same page`() = runTest {

        // Given
        val firstFlow =
            MutableSharedFlow<Resource<PokemonPage>>()

        val retryFlow =
            MutableSharedFlow<Resource<PokemonPage>>()

        var invocation = 0

        every {
            observePokemonPageUseCase(
                match { it.offset == 0 }
            )
        } answers {
            if (invocation++ == 0) {
                firstFlow
            } else {
                retryFlow
            }
        }

        sut = HomeScreenViewModel(
            useCase = observePokemonPageUseCase
        )

        runCurrent()

        firstFlow.emit(
            Resource.Error(
                IllegalStateException("Network error")
            )
        )

        runCurrent()

        // When
        sut.loadNextPage()

        runCurrent()

        // Then
        verify(exactly = 2) {
            observePokemonPageUseCase(
                match { params ->
                    params.offset == 0 &&
                            params.limit == 20
                }
            )
        }
    }

    private fun createPage(
        nextOffset: Int?
    ): PokemonPage {

        val page = mockk<PokemonPage>()

        every {
            page.items
        } returns emptyList()

        every {
            page.nextOffset
        } returns nextOffset

        return page
    }
}