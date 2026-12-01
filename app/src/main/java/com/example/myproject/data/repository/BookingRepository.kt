package com.example.myproject.data.repository

import android.content.Context
import com.example.myproject.data.local.AppDatabase
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.BookingStatus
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

    suspend fun ensureDemoBookings(driverName: String, licenseNumber: String) {
        val today = LocalDateTime.now().toLocalDate().atTime(8, 0)

        fun seed(key: String, carId: Int, start: LocalDateTime, end: LocalDateTime,
                 status: BookingStatus, cancelled: LocalDateTime? = null): BookingEntity {
            val car = requireNotNull(CarRepository.findById(carId))
            val days = java.time.temporal.ChronoUnit.DAYS.between(start.toLocalDate(), end.toLocalDate())

            return BookingEntity(ownerEmail = owner, carId = carId,
                startAt = formatDateTime(start), endAt = formatDateTime(end),
                driverName = driverName, licenseNumber = licenseNumber,
                pricePerDay = car.pricePerDay, totalPrice = days * (car.pricePerDay + 300L),
                status = status, cancelledAt = cancelled?.let { formatDateTime(it) }, seedKey = key)
        }

        insertSeeds(listOf(
            seed("demo_active", 1, today.plusDays(2), today.plusDays(5), BookingStatus.ACTIVE),
            seed("demo_completed", 3, today.minusDays(9), today.minusDays(6), BookingStatus.COMPLETED),
            seed("demo_cancelled", 4, today.minusDays(3), today.plusDays(1), BookingStatus.CANCELLED, today.minusDays(4))
        ))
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
