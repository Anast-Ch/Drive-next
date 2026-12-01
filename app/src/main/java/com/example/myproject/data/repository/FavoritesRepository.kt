package com.example.myproject.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.myproject.data.local.FavoritesPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

class FavoritesRepository(context: Context, email: String) {
    private val preferences = FavoritesPreferences(context, email)

    fun getIds(): Set<Int> = preferences.getIds()
    fun isFavorite(carId: Int): Boolean = carId in getIds()
    fun setFavorite(carId: Int, favorite: Boolean) = preferences.setFavorite(carId, favorite)

    fun observeIds(): Flow<Set<Int>> = callbackFlow {
        val listener = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            trySend(preferences.getIds())
        }

        preferences.register(listener)
        trySend(preferences.getIds())

        awaitClose { preferences.unregister(listener) }
    }.distinctUntilChanged()
}
