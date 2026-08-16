package com.vitorthemyth.common.ui

import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

fun <T> AppCompatActivity.collectLifecycleFlow(
    flow: Flow<T>,
    collect: suspend (T) -> Unit
) {
    lifecycleScope.launch {
        repeatOnLifecycle(Lifecycle.State.STARTED) {
            flow.collect(collect)
        }
    }
}

fun View.showTopSnackbar(
    message: String,
    duration: Int = Snackbar.LENGTH_LONG
) {
    Snackbar.make(this, message, duration).apply {
        val params = view.layoutParams
        when (params) {
            is FrameLayout.LayoutParams -> params.gravity = Gravity.TOP
            is CoordinatorLayout.LayoutParams -> params.gravity = Gravity.TOP
        }
        view.layoutParams = params
    }
        .show()
}

fun View.applySystemBarInsets() {

    val initialPaddingLeft = paddingLeft
    val initialPaddingTop = paddingTop
    val initialPaddingRight = paddingRight
    val initialPaddingBottom = paddingBottom

    ViewCompat.setOnApplyWindowInsetsListener(this) { view, insets ->

        val systemBars = insets.getInsets(
            WindowInsetsCompat.Type.systemBars()
        )

        view.setPadding(
            initialPaddingLeft + systemBars.left,
            initialPaddingTop + systemBars.top,
            initialPaddingRight + systemBars.right,
            initialPaddingBottom + systemBars.bottom
        )

        insets
    }
}