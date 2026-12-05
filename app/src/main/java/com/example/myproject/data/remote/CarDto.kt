package com.example.myproject.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class CarDto(
    val id: Int,
    val model: String,
    val brand: String,
    @SerialName("price_per_day") val pricePerDay: Int,
    val transmission: String,
    @SerialName("fuel_type") val fuelType: String,
    val address: String,
    val description: String
)

@Serializable
data class CarPhotoDto(
    @SerialName("car_id") val carId: Int,
    @SerialName("storage_path") val storagePath: String,
    val position: Int
)

@Serializable
data class FavoriteDto(
    @SerialName("user_id") val userId: String,
    @SerialName("car_id") val carId: Int
)
