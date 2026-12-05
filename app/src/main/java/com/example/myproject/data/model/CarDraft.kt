package com.example.myproject.data.model

import java.time.Year
import java.time.ZoneId

data class CarDraft(
    val address: String = "",
    val year: String = "",
    val brand: String = "",
    val model: String = "",
    val transmission: String = "",
    val mileage: String = "",
    val description: String = ""
) {
    val isAddressValid: Boolean
        get() = address.isNotBlank()

    val isYearValid: Boolean
        get() = year.toIntOrNull()?.let { it in 1886..Year.now(ZoneId.of("Europe/Moscow")).value } == true

    val isMileageValid: Boolean
        get() = mileage.toIntOrNull()?.let { it >= 0 } == true

    val isInfoValid: Boolean
        get() = isYearValid && brand.isNotBlank() && model.isNotBlank() &&
            transmission in listOf("A/T", "M/T") && isMileageValid && description.isNotBlank()
}
