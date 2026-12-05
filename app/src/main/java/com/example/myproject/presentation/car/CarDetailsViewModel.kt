package com.example.myproject.presentation.car

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.model.Car
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.data.repository.FavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CarDetailsState(
    val loading: Boolean = true,
    val car: Car? = null,
    val favorite: Boolean = false,
    val error: Boolean = false,
    val favoriteSaving: Boolean = false
)

class CarDetailsViewModel(private val carId: Int, private val favorites: FavoritesRepository,
    private val connectivity: NetworkConnectivityChecker) : ViewModel() {
    private val _state = MutableStateFlow(CarDetailsState())
    val state = _state.asStateFlow()
    private var loadingJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (_state.value.favoriteSaving) return
        loadingJob?.cancel()

        loadingJob = viewModelScope.launch {
            _state.value = CarDetailsState()

            try {
                check(connectivity.isConnected())
                val car = CarRepository.refresh().firstOrNull { it.id == carId }
                val favorite = favorites.isFavorite(carId)

                _state.value = CarDetailsState(loading = false, car = car,
                    favorite = favorite, error = car == null)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = CarDetailsState(loading = false, error = true)
            }
        }
    }

    suspend fun toggleFavorite(): Boolean {
        val current = _state.value
        if (current.car == null || current.loading || current.favoriteSaving) return false
        _state.value = current.copy(favoriteSaving = true)

        return try {
            val target = !current.favorite
            favorites.setFavorite(carId, target)
            _state.value = current.copy(favorite = target)
            true
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            false
        } finally {
            _state.value = _state.value.copy(favoriteSaving = false)
        }
    }
}
