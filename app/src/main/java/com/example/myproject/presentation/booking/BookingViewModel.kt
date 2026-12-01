package com.example.myproject.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.Car
import com.example.myproject.data.repository.BookingRepository
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.temporal.ChronoUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class BookingUiState(
    val startDate: LocalDate = LocalDate.now().plusDays(1),
    val startTime: LocalTime = LocalTime.of(8, 0),
    val endDate: LocalDate = startDate.plusDays(3),
    val saving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null
) {
    val days: Long get() = ChronoUnit.DAYS.between(startDate, endDate)

    val start: LocalDateTime get() = startDate.atTime(startTime)
    val end: LocalDateTime get() = endDate.atTime(startTime)
}

class BookingViewModel(
    val car: Car, private val repository: BookingRepository,
    private val email: String, private val driverName: String, private val license: String
) : ViewModel() {
    private val _state = MutableStateFlow(BookingUiState())
    val state = _state.asStateFlow()

    private fun update(change: (BookingUiState) -> BookingUiState) {
        if (!_state.value.saving && !_state.value.saved) _state.value = change(_state.value).copy(error = null)
    }

    fun setStartDate(date: LocalDate) = update { it.copy(startDate = date,
        endDate = if (it.endDate.isAfter(date)) it.endDate else date.plusDays(1)) }

    fun setStartTime(time: LocalTime) = update { it.copy(startTime = time) }

    fun setEndDate(date: LocalDate) = update { it.copy(endDate = date) }

    fun total(days: Long): Long = days * (car.pricePerDay + 300L)

    fun submit() {
        val s = _state.value
        if (s.saving || s.saved) return

        val error = when {
            s.days < 1 -> "Минимальный срок аренды — одни сутки."
            s.start.isBefore(LocalDateTime.now()) -> "Начало аренды не может быть в прошлом."
            driverName.isBlank() || driverName == "—" || license.isBlank() -> "Заполните данные водителя при регистрации."
            else -> null
        }

        if (error != null) { _state.value = s.copy(error = error); return }

        _state.value = s.copy(saving = true, error = null)

        viewModelScope.launch {
            try {
                repository.create(BookingEntity(ownerEmail = email, carId = car.id,
                    startAt = BookingRepository.formatDateTime(s.start), endAt = BookingRepository.formatDateTime(s.end),
                    driverName = driverName, licenseNumber = license, pricePerDay = car.pricePerDay,
                    totalPrice = total(s.days)))

                _state.value = s.copy(saved = true)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { _state.value = s.copy(error = "Не удалось создать бронирование. Попробуйте снова.") }
        }
    }
}
