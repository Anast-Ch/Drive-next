package com.example.myproject.data.repository

import com.example.myproject.data.remote.FavoriteDto
import com.example.myproject.data.remote.SupabaseProvider
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Columns

class FavoritesRepository {
    private val client get() = SupabaseProvider.client
    private val owner = UserRepository.currentUserId()

    suspend fun getIds(): Set<Int> {
        check(UserRepository.currentUserId() == owner)

        return client.from("favorites").select(
            columns = Columns.list("user_id", "car_id")
        ) {
            filter { eq("user_id", owner) }
        }.decodeList<FavoriteDto>().map { it.carId }.toSet()
    }

    suspend fun isFavorite(carId: Int): Boolean = carId in getIds()

    suspend fun setFavorite(carId: Int, favorite: Boolean) {
        check(UserRepository.currentUserId() == owner)

        if (favorite) {
            if (!isFavorite(carId)) {
                client.from("favorites").insert(FavoriteDto(owner, carId))
            }
        } else {
            client.from("favorites").delete {
                filter {
                    eq("user_id", owner)
                    eq("car_id", carId)
                }
            }
        }
    }
}
