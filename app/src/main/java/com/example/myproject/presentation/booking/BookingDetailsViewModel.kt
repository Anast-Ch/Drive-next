package com.example.myproject.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.BookingStatus
import com.example.myproject.data.repository.BookingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

data class BookingDetailsState(val booking: BookingEntity? = null, val loading: Boolean = true,
    val saving: Boolean = false, val closed: Boolean = false, val error: String? = null)

class BookingDetailsViewModel(private val repository: BookingRepository, private val id: Long) : ViewModel() {
    private val _state = MutableStateFlow(BookingDetailsState())
    val state = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.completeExpired()
                repository.observeBooking(id).collect { row ->
                    if (row == null || row.status != BookingStatus.ACTIVE) {
                        _state.value = BookingDetailsState(loading = false, closed = true)
                    } else if (!_state.value.closed) {
                        _state.value = _state.value.copy(booking = row, loading = false)
                    }
                }
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = BookingDetailsState(loading = false, error = "Не удалось загрузить бронирование.") }
        }
    }

    fun cancel() {
        val s = _state.value
        if (s.loading || s.saving || s.closed || s.booking == null) return

        _state.value = s.copy(saving = true, error = null)

        viewModelScope.launch {
            try {
                repository.cancel(id)
                _state.value = BookingDetailsState(loading = false, closed = true)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) {
                if (!_state.value.closed) _state.value = s.copy(error = "Не удалось отменить бронирование. Попробуйте снова.")
            }
        }
    }
}
