package com.example.myproject

import com.example.myproject.data.model.CarDraft
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Year
import java.time.ZoneId

class CarDraftTest {

    private val valid = CarDraft(
        address = "Москва, Тверская улица, 1",
        year = "2020",
        brand = "Tesla",
        model = "Model 3",
        transmission = "A/T",
        mileage = "0",
        description = "Электромобиль"
    )

    @Test
    fun addressRequiresNonWhitespace() {
        assertFalse(CarDraft().isAddressValid)
        assertFalse(valid.copy(address = "   ").isAddressValid)
        assertTrue(valid.isAddressValid)
    }

    @Test
    fun allInformationFieldsAreRequired() {
        assertTrue(valid.isInfoValid)
        assertTrue(valid.copy(transmission = "M/T").isInfoValid)
        assertFalse(valid.copy(brand = " ").isInfoValid)
        assertFalse(valid.copy(model = "").isInfoValid)
        assertFalse(valid.copy(description = " ").isInfoValid)
        assertFalse(valid.copy(transmission = "").isInfoValid)
        assertFalse(valid.copy(transmission = "Other").isInfoValid)
        assertFalse(valid.copy(year = "").isInfoValid)
        assertFalse(valid.copy(mileage = "").isInfoValid)
    }

    @Test
    fun yearAndMileageMustBeValidIntegers() {
        val currentYear = Year.now(ZoneId.of("Europe/Moscow")).value

        assertTrue(valid.copy(year = currentYear.toString()).isInfoValid)
        assertTrue(valid.copy(year = "1886").isInfoValid)
        assertFalse(valid.copy(year = "1885").isInfoValid)
        assertFalse(valid.copy(year = (currentYear + 1).toString()).isInfoValid)
        assertFalse(valid.copy(mileage = "-1").isInfoValid)
        assertFalse(valid.copy(mileage = "2147483648").isInfoValid)
    }
}
