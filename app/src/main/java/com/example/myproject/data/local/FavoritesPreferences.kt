package com.example.myproject.data.local

import android.content.Context
import android.content.SharedPreferences

class FavoritesPreferences(context: Context, email: String) {
    private val owner = AuthPreferences.normalizeEmail(email).also { require(it.isNotBlank()) }
    private val prefs = context.applicationContext.getSharedPreferences(
        "favorites_${AuthPreferences.accountKey(owner)}", Context.MODE_PRIVATE
    )

    fun getIds(): Set<Int> = prefs.getStringSet(KEY_IDS, emptySet()).orEmpty()
        .mapNotNull { it.toIntOrNull() }.toSet()

    fun setFavorite(carId: Int, favorite: Boolean) {
        val ids = getIds().toMutableSet()

        if (favorite) ids.add(carId) else ids.remove(carId)

        prefs.edit().putStringSet(KEY_IDS, ids.map { it.toString() }.toSet()).apply()
    }

    fun register(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.registerOnSharedPreferenceChangeListener(listener)

    fun unregister(listener: SharedPreferences.OnSharedPreferenceChangeListener) =
        prefs.unregisterOnSharedPreferenceChangeListener(listener)

    private companion object { const val KEY_IDS = "car_ids" }
}
