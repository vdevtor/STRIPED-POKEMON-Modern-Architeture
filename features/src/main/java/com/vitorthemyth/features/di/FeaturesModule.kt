package com.vitorthemyth.features.di

import com.vitorthemyth.features.presentation.home.HomeScreenViewModel
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

fun featuresModule() = module {

    viewModel {
        HomeScreenViewModel(
            useCase = get()
        )
    }
}