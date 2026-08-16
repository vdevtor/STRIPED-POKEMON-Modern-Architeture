package com.vitorthemyth.common.ui

import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

fun createPaginationScrollListener(
    layoutManager: LinearLayoutManager,
    onLoadNextRequested : () -> Unit
): RecyclerView.OnScrollListener {

    return object : RecyclerView.OnScrollListener() {

        override fun onScrolled(
            recyclerView: RecyclerView,
            dx: Int,
            dy: Int
        ) {
            super.onScrolled(
                recyclerView,
                dx,
                dy
            )

            if (dy <= 0) return

            val lastVisiblePosition =
                layoutManager
                    .findLastVisibleItemPosition()

            val itemCount =
                layoutManager.itemCount

            val shouldLoadNextPage =
                lastVisiblePosition >=
                        itemCount - LOAD_MORE_THRESHOLD

            if (shouldLoadNextPage) {
                onLoadNextRequested()
            }
        }
    }
}

private const val LOAD_MORE_THRESHOLD = 5