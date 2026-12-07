package com.example.myproject.data.repository

import com.example.myproject.data.model.CarDraft
import com.example.myproject.data.remote.CarPhotoDto
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File

class CarSubmissionRepository {

    private val client get() = SupabaseProvider.client

    @Serializable
    private data class CarId(val id: Int)

    @Serializable
    private data class CarStatus(val status: String)

    private var pendingFinalizationId: Int? = null
    val awaitingFinalization: Boolean get() = pendingFinalizationId != null

    suspend fun submit(draft: CarDraft, photos: List<String>) {
        val owner = UserRepository.currentUserId()
        pendingFinalizationId?.let { id ->
            finalizeCar(id, owner)
            return
        }

        require(draft.isAddressValid && draft.isInfoValid)
        require(photos.size in 1..5 && photos.all { File(it).isFile })

        val carId = client.from("cars").insert(buildJsonObject {
            put("owner_id", owner)
            put("address", draft.address.trim())
            put("year", draft.year.toInt())
            put("brand", draft.brand.trim())
            put("model", draft.model.trim())
            put("transmission", draft.transmission)
            put("mileage", draft.mileage.toInt())
            put("description", draft.description.trim())
            put("status", "DRAFT")
        }) {
            select(Columns.list("id"))
        }.decodeSingle<CarId>().id

        val bucket = client.storage.from("car-photos")
        val rows = photos.mapIndexed { position, _ ->
            CarPhotoDto(carId, "$owner/$carId/photo_$position.jpg", position)
        }

        try {
            for ((position, row) in rows.withIndex()) {
                val bytes = withContext(Dispatchers.IO) { File(photos[position]).readBytes() }
                bucket.upload(row.storagePath, bytes) {
                    contentType = ContentType.Image.JPEG
                }
            }

            client.from("car_photos").insert(rows)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            try {
                bucket.delete(rows.map { it.storagePath })
                client.from("cars").delete {
                    filter {
                        eq("id", carId)
                        eq("owner_id", owner)
                        eq("status", "DRAFT")
                    }
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
            }
            throw e
        }

        pendingFinalizationId = carId
        finalizeCar(carId, owner)
    }

    private suspend fun finalizeCar(carId: Int, owner: String) {
        check(UserRepository.currentUserId() == owner)

        try {
            client.postgrest.rpc("finalize_car_submission", buildJsonObject {
                put("p_car_id", carId)
            })
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val status = client.from("cars").select(columns = Columns.list("status")) {
                filter {
                    eq("id", carId)
                    eq("owner_id", owner)
                }
            }.decodeList<CarStatus>().singleOrNull()?.status

            if (status != "APPROVED") throw e
        }

        pendingFinalizationId = null
    }
}
