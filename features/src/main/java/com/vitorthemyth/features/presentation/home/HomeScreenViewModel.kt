package com.vitorthemyth.features.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vitorthemyth.domain.model.ObservePokemonPageParams
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.result.Resource
import com.vitorthemyth.domain.usecase.ObservePokemonPageUseCase
import com.vitorthemyth.features.presentation.home.mapper.toUi
import com.vitorthemyth.features.presentation.home.model.HomeScreenState
import com.vitorthemyth.features.presentation.home.model.PokemonItemUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach

    internal class HomeScreenViewModel(
        private val useCase: ObservePokemonPageUseCase
    ) : ViewModel() {

        private val _screenState = MutableStateFlow<HomeScreenState>(
            HomeScreenState.Loading
        )

        val screenState = _screenState.asStateFlow()

        private val currentItems =
            mutableListOf<PokemonItemUi>()

        private var nextOffset: Int? = INITIAL_OFFSET

        private var isLoading = false

        init {
            loadNextPage()
        }

        fun loadNextPage() {
            val offset = nextOffset ?: return

            if (isLoading) return

            isLoading = true

            useCase(
                ObservePokemonPageParams(
                    offset = offset,
                    limit = PAGE_SIZE
                )
            )
                .onEach { resource ->
                    handleResource(
                        requestedOffset = offset,
                        resource = resource
                    )
                }
                .launchIn(viewModelScope)
        }

        private fun handleResource(
            requestedOffset: Int,
            resource: Resource<PokemonPage>
        ) {
            when (resource) {

                Resource.Loading -> {
                    if (currentItems.isEmpty()) {
                        _screenState.value =
                            HomeScreenState.Loading
                    }
                }

                is Resource.Success -> {
                    handleSuccess(
                        requestedOffset = requestedOffset,
                        page = resource.data
                    )
                }

                is Resource.Error -> {
                    isLoading = false

                    _screenState.value =
                        HomeScreenState.Error(
                            message = resource.throwable.message
                                ?: DEFAULT_ERROR_MESSAGE
                        )
                }
            }
        }

        private fun handleSuccess(
            requestedOffset: Int,
            page: PokemonPage
        ) {
            val startIndex = currentItems.size

            val newItems = page.items.mapIndexed { index, entry ->
                entry.toUi(
                    index = startIndex + index
                )
            }

            currentItems.addAll(newItems)

            nextOffset = page.nextOffset
            isLoading = false

            _screenState.value =
                HomeScreenState.Success(
                    items = currentItems.toList()
                )
        }

        private companion object {
            const val INITIAL_OFFSET = 0
            const val PAGE_SIZE = 20
            const val DEFAULT_ERROR_MESSAGE =
                "Something went wrong"
        }
    }