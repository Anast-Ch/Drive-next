package com.example.myproject.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myproject.data.model.BookingStatus

@Entity(tableName = "bookings", indices = [Index(value = ["ownerEmail", "seedKey"], unique = true)])
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerEmail: String,
    val carId: Int,
    val startAt: String,
    val endAt: String,
    val driverName: String,
    val licenseNumber: String,
    val pricePerDay: Int,
    val insurancePerDay: Int = 300,
    val deposit: Int = 15000,
    val totalPrice: Long,
    val status: BookingStatus = BookingStatus.ACTIVE,
    val cancelledAt: String? = null,
    val seedKey: String? = null
)
