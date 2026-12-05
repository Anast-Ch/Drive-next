package com.example.myproject.data.remote

import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.model.BookingStatus
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.LocalDateTime
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

object BookingDates {
    val zone: ZoneId = ZoneId.of("Europe/Moscow")

    fun toServer(value: LocalDateTime): String = value.atZone(zone).toOffsetDateTime().toString()

    fun fromServer(value: String): String = OffsetDateTime.parse(value)
        .atZoneSameInstant(zone).toLocalDateTime().toString()
}

@Serializable
data class BookingDto(
    val id: Long,
    @SerialName("user_id") val userId: String,
    @SerialName("car_id") val carId: Int,
    @SerialName("start_at") val startAt: String,
    @SerialName("end_at") val endAt: String,
    @SerialName("driver_name") val driverName: String,
    @SerialName("license_number") val licenseNumber: String,
    @SerialName("price_per_day") val pricePerDay: Int,
    @SerialName("insurance_per_day") val insurancePerDay: Int,
    val deposit: Int,
    @SerialName("total_price") val totalPrice: Long,
    val status: BookingStatus,
    @SerialName("cancelled_at") val cancelledAt: String? = null
) {
    fun toEntity() = BookingEntity(
        id = id, ownerId = userId, carId = carId,
        startAt = BookingDates.fromServer(startAt), endAt = BookingDates.fromServer(endAt),
        driverName = driverName, licenseNumber = licenseNumber,
        pricePerDay = pricePerDay, insurancePerDay = insurancePerDay,
        deposit = deposit, totalPrice = totalPrice, status = status,
        cancelledAt = cancelledAt?.let(BookingDates::fromServer)
    )
}
