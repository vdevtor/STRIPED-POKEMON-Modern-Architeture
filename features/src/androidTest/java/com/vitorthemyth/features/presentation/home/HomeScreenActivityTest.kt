package com.vitorthemyth.features.presentation.home

import androidx.test.core.app.ApplicationProvider
import androidx.test.core.app.launchActivity
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vitorthemyth.domain.model.ObservePokemonPageParams
import com.vitorthemyth.domain.model.PokedexListEntry
import com.vitorthemyth.domain.model.PokemonPage
import com.vitorthemyth.domain.result.Resource
import com.vitorthemyth.domain.usecase.ObservePokemonPageUseCase
import com.vitorthemyth.features.R
import io.mockk.clearAllMocks
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

@RunWith(AndroidJUnit4::class)
class HomeScreenActivityTest {

    private val flow =
        MutableStateFlow<Resource<PokemonPage>>(
            Resource.Loading
        )

    private val useCase: ObservePokemonPageUseCase =
        mockk()

    private val testModule = module {
        single<ObservePokemonPageUseCase> {
            useCase
        }
        viewModelOf(::HomeScreenViewModel)
    }

    @Before
    fun setup() {
        flow.value = Resource.Loading

        every {
            useCase(
                any<ObservePokemonPageParams>()
            )
        } returns flow

        stopKoin()

        startKoin {

            androidContext(
                ApplicationProvider.getApplicationContext()
            )

            modules(testModule)
        }
    }

    @After
    fun tearDown() {
        stopKoin()
        clearAllMocks()
    }

    @Test
    fun loadStateMustShowLoader() {
        launchActivity<HomeScreenActivity>().use {
            onView(
                withId(R.id.loader)
            ).check(
                matches(isDisplayed())
            )

            onView(
                withId(R.id.recyclerView)
            ).check(
                matches(
                    withEffectiveVisibility(ViewMatchers.Visibility.GONE)
                )
            )
        }
    }

    @Test
    fun successStateMustShowPokemonItems() {
        launchActivity<HomeScreenActivity>().use {

            flow.value = Resource.Success(
                createPokemonPage()
            )

            onView(
                withId(R.id.loader)
            ).check(
                matches(
                    withEffectiveVisibility(
                        ViewMatchers.Visibility.GONE
                    )
                )
            )

            onView(
                withId(R.id.recyclerView)
            ).check(
                matches(isDisplayed())
            )

            onView(
                withText("Bulbasaur")
            ).check(
                matches(isDisplayed())
            )
        }
    }
    @Test
    fun errorStateMustHideLoader() {
        launchActivity<HomeScreenActivity>().use {

            flow.value = Resource.Error(
                RuntimeException("Error loading Pokémon")
            )

            onView(
                withId(R.id.loader)
            ).check(
                matches(
                    withEffectiveVisibility(
                        ViewMatchers.Visibility.GONE
                    )
                )
            )
        }
    }
}



private fun createPokemonPage(): PokemonPage {
    return PokemonPage(
        items = listOf(
            PokedexListEntry(
                id = 3139,
                name = "bulbasaur",
                imageUrl = "https://pokeapi.co/api/v2/pokemon/41/"
            )
        ),
        nextOffset = 20,
        currentOffset = 0,
        previousOffset = null,
        totalCount = 550
    )
}