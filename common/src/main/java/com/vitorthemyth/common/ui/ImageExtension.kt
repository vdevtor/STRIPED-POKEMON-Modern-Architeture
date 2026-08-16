package com.vitorthemyth.common.ui

import android.widget.ImageView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.RoundedCorners
import com.vitorthemyth.common.R

fun ImageView.loadImage(url: String) {
    Glide
        .with(this)
        .load(url)
        .placeholder(R.drawable.loading_placeholder)
        .error(R.drawable.image_error_placeholder)
        .transform(
            RoundedCorners(24)
        )
        .into(this)
}

fun ImageView.recycle() {
    Glide
        .with(this)
        .clear(this)
}