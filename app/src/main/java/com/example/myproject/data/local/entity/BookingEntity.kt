package com.example.myproject.data.local.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.myproject.data.model.BookingStatus

@Entity(tableName = "bookings", indices = [Index(value = ["ownerId"])])
data class BookingEntity(
    @PrimaryKey val id: Long,
    val ownerId: String,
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
    val cancelledAt: String? = null
)
