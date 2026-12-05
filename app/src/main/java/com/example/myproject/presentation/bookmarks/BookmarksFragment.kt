package com.example.myproject.presentation.bookmarks

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.repository.FavoritesRepository
import com.example.myproject.presentation.car.CarAdapter
import com.example.myproject.presentation.car.CarDetailsFragment
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class BookmarksFragment : Fragment(R.layout.fragment_bookmarks) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val context = requireContext().applicationContext
        if (AuthPreferences(context).getUserEmail() == null) return
        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                BookmarksViewModel(FavoritesRepository()) as T
        })[BookmarksViewModel::class.java]
        val nav = findNavController()
        val adapter = CarAdapter(
            onBookClick = { car -> if (nav.currentDestination?.id == R.id.nav_bookmarks)
                nav.navigate(R.id.nav_booking, Bundle().apply { putInt("carId", car.id) }) },
            onDetailsClick = { car -> if (nav.currentDestination?.id == R.id.nav_bookmarks)
                nav.navigate(R.id.nav_car_details, Bundle().apply {
                    putInt(CarDetailsFragment.ARG_CAR_ID, car.id)
                    putBoolean(CarDetailsFragment.ARG_FROM_FAVORITES, true)
                }) },
            itemLayout = R.layout.item_favorite_car
        )
        val list = view.findViewById<RecyclerView>(R.id.rvFavoriteCars)
        val empty = view.findViewById<TextView>(R.id.tvFavoritesEmpty)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter
        empty.setOnClickListener {
            if (model.state.value.error) {
                viewLifecycleOwner.lifecycleScope.launch { model.refresh() }
            }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch { model.refresh() }
                model.state.collect { state ->
                    adapter.submitList(state.cars)
                    empty.isVisible = state.loading || state.error || state.cars.isEmpty()
                    list.isVisible = !state.loading && !state.error && state.cars.isNotEmpty()

                    empty.setText(when {
                        state.loading -> R.string.lab5_catalog_loading
                        state.error -> R.string.lab5_favorites_retry
                        else -> R.string.lab4_empty_favorites
                    })
                    empty.isClickable = state.error
                }
            }
        }
    }
}
