package com.example.myproject.data.repository

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import android.util.LruCache
import com.example.myproject.R
import com.example.myproject.data.model.Car
import com.example.myproject.data.remote.CarDto
import com.example.myproject.data.remote.CarPhotoDto
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

object CarRepository {
    private val client get() = SupabaseProvider.client
    private val refreshMutex = Mutex()
    private val photos = object : LruCache<String, Bitmap>(12 * 1024 * 1024) {
        override fun sizeOf(key: String, value: Bitmap): Int = value.byteCount
    }

    @Volatile private var cars: List<Car> = emptyList()

    suspend fun refresh(): List<Car> = refreshMutex.withLock {
        val userId = UserRepository.currentUserId()
        val rows = client.from("cars").select(
            columns = Columns.list("id", "model", "brand", "price_per_day", "transmission", "fuel_type", "address", "description")
        ) {
            filter { eq("status", "PUBLISHED") }
        }.decodeList<CarDto>().sortedBy { it.id }

        val paths = client.from("car_photos").select(
            columns = Columns.list("car_id", "storage_path", "position")
        ) {
            filter { eq("position", 0) }
        }.decodeList<CarPhotoDto>().associateBy { it.carId }

        val loaded = rows.map { row ->
            val path = paths[row.id]?.storagePath
            val photo = path?.let { loadPhoto(it) }

            Car(row.id, row.model, row.brand, row.pricePerDay, row.transmission,
                row.fuelType, R.drawable.ic_car_outline, row.address, row.description, photo)
        }

        check(UserRepository.currentUserId() == userId)
        cars = loaded
        loaded
    }

    private suspend fun loadPhoto(path: String): Bitmap? {
        photos.get(path)?.let { return it }

        return try {
            val bytes = client.storage.from("car-photos").downloadAuthenticated(path)
            val bitmap = withContext(Dispatchers.IO) {
                BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
            }
            bitmap?.also { photos.put(path, it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("DriveNext", "Could not load catalog photo", e)
            null
        }
    }

    fun getCars(): List<Car> = cars

    fun search(query: String, source: List<Car> = cars): List<Car> {
        val words = query.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return source.filter { car ->
            words.all { "${car.brand} ${car.model}".contains(it, ignoreCase = true) }
        }
    }

    fun findById(id: Int): Car? = cars.firstOrNull { it.id == id }
}
