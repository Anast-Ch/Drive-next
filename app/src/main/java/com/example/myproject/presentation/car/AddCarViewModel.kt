package com.example.myproject.presentation.car

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.example.myproject.data.model.CarDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddCarViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _draft = MutableStateFlow(
        CarDraft(address = savedStateHandle.get<String>("address").orEmpty())
    )
    val draft = _draft.asStateFlow()

    fun setAddress(address: String) {
        _draft.value = _draft.value.copy(address = address)
        savedStateHandle["address"] = address
    }
}
