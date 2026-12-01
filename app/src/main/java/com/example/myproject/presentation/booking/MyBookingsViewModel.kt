package com.example.myproject.presentation.booking

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.repository.BookingRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.util.Log

class MyBookingsViewModel(private val repository: BookingRepository, private val driverName: String, private val license: String) : ViewModel() {
    val bookings = repository.observeBookings().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun refresh() { viewModelScope.launch {
        try {
            repository.ensureDemoBookings(driverName, license)
            repository.completeExpired()
        } catch (e: CancellationException) { throw e }
        catch (e: Exception) { Log.e("DriveNext", "Booking refresh failed", e) }
    } }
}
