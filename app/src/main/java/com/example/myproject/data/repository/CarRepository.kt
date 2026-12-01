package com.example.myproject.data.repository

import com.example.myproject.R
import com.example.myproject.data.model.Car

object CarRepository {
    private val cars = listOf(
        Car(1, "S 500 Sedan", "Mercedes-Benz", 2500, "A/T", "Бензин", R.drawable.img_car_mercedes,
            "Авиамоторная ул., 8, стр. 2", "Комфортный седан представительского класса с автоматической коробкой передач."),
        Car(2, "Model 3 2019", "Tesla", 2500, "A/T", "Электро", R.drawable.img_car_tesla,
            "Авиамоторная ул., 8, стр. 2", "Tesla Model 3 оснащена электрическим двигателем, который обеспечивает 460 лошадиных сил. Полный привод"),
        Car(3, "3 Series", "BMW", 3200, "A/T", "Бензин", R.drawable.ic_car_outline,
            "Лефортовский Вал, 5", "Динамичный седан с комфортным салоном."),
        Car(4, "A4", "Audi", 2800, "A/T", "Бензин", R.drawable.ic_car_outline,
            "Красноказарменная ул., 13", "Удобный автомобиль для городских и загородных поездок."),
        Car(5, "Camry", "Toyota", 2300, "A/T", "Гибрид", R.drawable.ic_car_outline,
            "Авиамоторная ул., 8, стр. 2", "Просторный седан для повседневных поездок."),
        Car(6, "X5", "BMW", 5200, "A/T", "Дизель", R.drawable.ic_car_outline,
            "Лефортовский Вал, 5", "Просторный кроссовер для длительных поездок.")
    )

    fun getCars(): List<Car> = cars

    fun search(query: String): List<Car> {
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return cars.filter { car -> words.all { "${car.brand} ${car.model}".contains(it, ignoreCase = true) } }
    }

    fun findById(id: Int): Car? = cars.firstOrNull { it.id == id }
}
