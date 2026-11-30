package com.example.myproject.presentation.bookmarks

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.model.Car
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.data.repository.FavoritesRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class BookmarksViewModel(favorites: FavoritesRepository) : ViewModel() {
    val cars = favorites.observeIds().map { ids -> CarRepository.getCars().filter { it.id in ids } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000),
            CarRepository.getCars().filter { it.id in favorites.getIds() })
}
