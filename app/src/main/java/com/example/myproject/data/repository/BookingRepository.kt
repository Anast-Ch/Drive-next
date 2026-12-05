package com.example.myproject.data.repository

import android.content.Context
import android.util.Log
import com.example.myproject.data.local.AppDatabase
import com.example.myproject.data.local.entity.BookingEntity
import com.example.myproject.data.remote.BookingDates
import com.example.myproject.data.remote.BookingDto
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import java.time.LocalDateTime
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class BookingRepository(context: Context) {
    private val owner = UserRepository.currentUserId()
    private val dao = AppDatabase.getInstance(context).bookingDao()
    private val client get() = SupabaseProvider.client

    fun observeBookings() = dao.observeAll(owner)

    fun observeBooking(id: Long) = dao.observeById(owner, id)

    private fun checkOwner() = check(UserRepository.currentUserId() == owner)

    // Ответ RPC может быть объектом или массивом из одной записи.
    private fun decodeBooking(data: String): BookingEntity {
        val json = Json { ignoreUnknownKeys = true }
        val element = json.parseToJsonElement(data)
        val row = if (element is JsonArray) element.single() else element
        val result = json.decodeFromJsonElement(BookingDto.serializer(), row).toEntity()

        check(result.ownerId == owner)
        return result
    }

    private suspend fun cacheConfirmed(booking: BookingEntity) {
        try {
            dao.upsert(booking)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Ошибка кэша не отменяет подтверждённую сервером операцию.
            Log.e("DriveNext", "Booking cache write failed", e)
        }
    }

    suspend fun create(carId: Int, start: LocalDateTime, end: LocalDateTime): Long = operations.withLock {
        checkOwner()

        val response = client.postgrest.rpc("create_booking", buildJsonObject {
            put("p_car_id", carId)
            put("p_start_at", BookingDates.toServer(start))
            put("p_end_at", BookingDates.toServer(end))
        })
        val booking = decodeBooking(response.data)
        cacheConfirmed(booking)
        booking.id
    }

    suspend fun refresh() = operations.withLock {
        checkOwner()
        client.postgrest.rpc("complete_expired_bookings")

        val rows = client.from("bookings").select {
            filter { eq("user_id", owner) }
        }.decodeList<BookingDto>().map { it.toEntity() }

        checkOwner()
        dao.replaceAll(owner, rows)
    }

    suspend fun cancel(id: Long): BookingEntity = operations.withLock {
        checkOwner()

        val response = client.postgrest.rpc("cancel_booking", buildJsonObject {
            put("p_booking_id", id)
        })
        val booking = decodeBooking(response.data)
        cacheConfirmed(booking)
        booking
    }

    companion object {
        private val operations = Mutex()
    }
}
