package com.example.myproject.presentation.util

import android.widget.ImageView
import com.example.myproject.R
import com.example.myproject.data.model.Car

fun ImageView.showCarImage(car: Car?) {
    val bitmap = car?.photo

    if (bitmap != null) {
        setImageBitmap(bitmap)
    } else {
        setImageResource(car?.imageRes ?: R.drawable.ic_car_outline)
    }
}
