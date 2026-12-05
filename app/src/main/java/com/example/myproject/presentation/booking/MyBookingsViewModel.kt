package com.example.myproject.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.repository.BookingRepository
import com.example.myproject.data.repository.CarRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import com.example.myproject.data.local.entity.BookingEntity

data class MyBookingsState(
    val rows: List<BookingEntity> = emptyList(),
    val loading: Boolean = true,
    val error: String? = null
)

class MyBookingsViewModel(private val repository: BookingRepository) : ViewModel() {
    private val loading = MutableStateFlow(true)
    private val error = MutableStateFlow<String?>(null)
    private var refreshJob: Job? = null

    val state = combine(repository.observeBookings(), loading, error) { rows, busy, message ->
        MyBookingsState(rows, busy, message)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), MyBookingsState())

    fun refresh() {
        if (refreshJob?.isActive == true) return

        refreshJob = viewModelScope.launch {
            loading.value = true
            error.value = null

            try {
                if (CarRepository.getCars().isEmpty()) CarRepository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
            }

            try {
                repository.refresh()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error.value = "Не удалось обновить бронирования. Показаны сохранённые данные."
            } finally {
                loading.value = false
            }
        }
    }
}
