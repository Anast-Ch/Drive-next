package com.example.myproject.presentation.bookmarks

import androidx.lifecycle.ViewModel
import com.example.myproject.data.model.Car
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.data.repository.FavoritesRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

data class BookmarksState(
    val cars: List<Car> = emptyList(),
    val loading: Boolean = true,
    val error: Boolean = false
)

class BookmarksViewModel(private val favorites: FavoritesRepository) : ViewModel() {
    private val _state = MutableStateFlow(BookmarksState())
    val state = _state.asStateFlow()

    suspend fun refresh() {
        _state.value = BookmarksState()

        try {
            val ids = favorites.getIds()
            val cars = CarRepository.refresh().filter { it.id in ids }

            _state.value = BookmarksState(cars = cars, loading = false)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            _state.value = BookmarksState(loading = false, error = true)
        }
    }
}
