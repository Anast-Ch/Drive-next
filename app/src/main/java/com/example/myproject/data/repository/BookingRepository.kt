package com.example.myproject.data.repository

import android.content.Context
import com.example.myproject.data.local.AppDatabase
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.entity.BookingEntity
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

class BookingRepository(context: Context, email: String) {
    private val owner = AuthPreferences.normalizeEmail(email).also { require(it.isNotBlank()) }
    private val dao = AppDatabase.getInstance(context).bookingDao()

    fun observeBookings() = dao.observeAll(owner)
    fun observeBooking(id: Long) = dao.observeById(owner, id)

    suspend fun create(booking: BookingEntity): Long = dao.insert(
        booking.copy(id = 0, ownerEmail = owner, seedKey = null)
    )

    suspend fun insertSeeds(bookings: List<BookingEntity>) {
        require(bookings.all { !it.seedKey.isNullOrBlank() })
        dao.insertSeeds(bookings.map { it.copy(id = 0, ownerEmail = owner) })
    }

    suspend fun completeExpired(): Int = dao.completeExpired(owner, formatDateTime(LocalDateTime.now()))

    suspend fun cancel(id: Long): Boolean {
        val now = formatDateTime(LocalDateTime.now())
        dao.completeExpired(owner, now)
        return dao.cancel(owner, id, now) > 0
    }

    companion object {
        // Fixed-width ISO strings can be compared chronologically by SQLite.
        private val formatter = DateTimeFormatter.ofPattern("uuuu-MM-dd'T'HH:mm:ss", Locale.ROOT)
        fun formatDateTime(value: LocalDateTime): String = value.format(formatter)
    }
}
