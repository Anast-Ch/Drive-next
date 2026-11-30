package com.example.myproject.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.repository.BookingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MyBookingsViewModel(private val repository: BookingRepository) : ViewModel() {
    val bookings = repository.observeBookings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    fun refresh() { viewModelScope.launch { repository.completeExpired() } }
}
