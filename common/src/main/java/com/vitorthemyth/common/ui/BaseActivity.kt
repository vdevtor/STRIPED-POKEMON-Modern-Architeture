package com.vitorthemyth.common.ui

import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.viewbinding.ViewBinding

abstract class BaseActivity<VB : ViewBinding> : AppCompatActivity() {

    protected lateinit var binding: VB
        private set

    protected abstract fun inflateBinding(
        inflater: LayoutInflater
    ): VB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = inflateBinding(layoutInflater)
        setContentView(binding.root)
        setupInsets()
        setupViews()
        observeData()
    }

    protected open fun setupViews() = Unit
    protected open fun observeData() = Unit

    protected open fun setupInsets() {
        binding.root.applySystemBarInsets()
    }
}