package com.example.myproject.data.model

import android.graphics.Bitmap

data class Car(
    val id: Int,
    val model: String,
    val brand: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuelType: String,
    val imageRes: Int,
    val address: String = "",
    val description: String = "",
    val photo: Bitmap? = null
)
