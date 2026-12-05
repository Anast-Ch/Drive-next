package com.example.myproject.presentation.car

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.myproject.data.model.CarDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddCarViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _draft = MutableStateFlow(
        CarDraft(
            address = savedStateHandle.get<String>("address").orEmpty(),
            year = savedStateHandle.get<String>("year").orEmpty(),
            brand = savedStateHandle.get<String>("brand").orEmpty(),
            model = savedStateHandle.get<String>("model").orEmpty(),
            transmission = savedStateHandle.get<String>("transmission").orEmpty(),
            mileage = savedStateHandle.get<String>("mileage").orEmpty(),
            description = savedStateHandle.get<String>("description").orEmpty()
        )
    )
    val draft = _draft.asStateFlow()

    fun setAddress(address: String) {
        _draft.value = _draft.value.copy(address = address)
        savedStateHandle["address"] = address
    }

    fun setInfo(
        year: String,
        brand: String,
        model: String,
        transmission: String,
        mileage: String,
        description: String
    ) {
        _draft.value = _draft.value.copy(
            year = year,
            brand = brand,
            model = model,
            transmission = transmission,
            mileage = mileage,
            description = description
        )

        savedStateHandle["year"] = year
        savedStateHandle["brand"] = brand
        savedStateHandle["model"] = model
        savedStateHandle["transmission"] = transmission
        savedStateHandle["mileage"] = mileage
        savedStateHandle["description"] = description
    }
}
