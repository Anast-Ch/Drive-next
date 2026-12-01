package com.example.myproject.presentation.car

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.model.Car
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.data.repository.FavoritesRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

data class CarDetailsState(val loading: Boolean = true, val car: Car? = null,
    val favorite: Boolean = false, val error: Boolean = false)

class CarDetailsViewModel(private val carId: Int, private val favorites: FavoritesRepository,
    private val connectivity: NetworkConnectivityChecker) : ViewModel() {
    private val _state = MutableStateFlow(CarDetailsState())
    val state = _state.asStateFlow()
    private var loadingJob: Job? = null

    init {
        load()
        viewModelScope.launch {
            favorites.observeIds().collect { ids ->
                _state.value = _state.value.copy(favorite = carId in ids)
            }
        }
    }

    fun load() {
        loadingJob?.cancel()
        loadingJob = viewModelScope.launch {
            _state.value = CarDetailsState(favorite = favorites.isFavorite(carId))

            delay(300)

            val car = if (connectivity.isConnected()) CarRepository.findById(carId) else null

            _state.value = CarDetailsState(loading = false, car = car,
                favorite = favorites.isFavorite(carId), error = car == null)
        }
    }

    fun toggleFavorite(): Boolean {
        if (_state.value.car == null) return false
        return try {
            favorites.setFavorite(carId, !favorites.isFavorite(carId))
            true
        } catch (_: Exception) { false }
    }
}
