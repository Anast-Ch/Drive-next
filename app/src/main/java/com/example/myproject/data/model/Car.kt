package com.example.myproject.data.model

data class Car(
    val id: Int,
    val model: String,
    val brand: String,
    val pricePerDay: Int,
    val transmission: String,
    val fuelType: String,
    val imageRes: Int,
    val address: String = "",
    val description: String = ""
)
