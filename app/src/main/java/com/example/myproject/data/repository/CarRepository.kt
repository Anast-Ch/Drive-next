package com.example.myproject.data.repository

import com.example.myproject.R
import com.example.myproject.data.model.Car

object CarRepository {

    private val cars = listOf(
        Car(1, "S 500 Sedan", "Mercedes-Benz", 2500, "A/T", "Бензин", R.drawable.img_car_mercedes),
        Car(2, "S 500 Sedan", "Mercedes-Benz", 2500, "A/T", "Бензин", R.drawable.img_car_mercedes),
        Car(3, "X5", "BMW", 5200, "A/T", "Дизель", R.drawable.img_car_mercedes),
        Car(4, "A6", "Audi", 4300, "A/T", "Бензин", R.drawable.img_car_mercedes),
        Car(5, "Camry", "Toyota", 2500, "A/T", "Гибрид", R.drawable.img_car_mercedes)
    )

    fun getCars(): List<Car> = cars

    fun search(query: String): List<Car> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return cars
        return cars.filter { car ->
            car.brand.contains(normalized, ignoreCase = true) ||
                car.model.contains(normalized, ignoreCase = true)
        }
    }

    fun findById(id: Int): Car? = cars.firstOrNull { it.id == id }
}
