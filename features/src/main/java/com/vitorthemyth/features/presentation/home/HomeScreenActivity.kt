package com.vitorthemyth.features.presentation.home

import android.view.LayoutInflater
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import com.vitorthemyth.common.ui.BaseActivity
import com.vitorthemyth.common.ui.collectLifecycleFlow
import com.vitorthemyth.common.ui.createPaginationScrollListener
import com.vitorthemyth.common.ui.showTopSnackbar
import com.vitorthemyth.features.databinding.ActivityHomeScreenBinding
import com.vitorthemyth.features.presentation.home.adapter.HomeScreenAdapter
import com.vitorthemyth.features.presentation.home.model.HomeScreenState
import org.koin.androidx.viewmodel.ext.android.viewModel

internal class HomeScreenActivity : BaseActivity<ActivityHomeScreenBinding>() {

    private val viewModel: HomeScreenViewModel by viewModel()
    private val pokemonAdapter by lazy { HomeScreenAdapter() }

    override fun inflateBinding(inflater: LayoutInflater): ActivityHomeScreenBinding {
        return ActivityHomeScreenBinding.inflate(layoutInflater)
    }

    override fun setupViews() { setupRecyclerView() }

    override fun observeData() {
        collectLifecycleFlow(viewModel.screenState) { state ->
            binding.loader.isVisible = state is HomeScreenState.Loading
            binding.recyclerView.isVisible = state is HomeScreenState.Success
            when (state) {
                HomeScreenState.Loading -> Unit
                is HomeScreenState.Success -> pokemonAdapter.submitList(state.items)
                is HomeScreenState.Error -> binding.root.showTopSnackbar(
                    message = state.message
                )
            }
        }
    }
    private fun setupRecyclerView() {
        val layoutManager =
            LinearLayoutManager(this)

        binding.recyclerView.apply {
            adapter = pokemonAdapter
            this.layoutManager = layoutManager

            setHasFixedSize(true)

            addOnScrollListener(
                createPaginationScrollListener(layoutManager) {
                    viewModel.loadNextPage()
                }
            )
        }
    }
}