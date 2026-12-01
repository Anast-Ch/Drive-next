package com.example.myproject.presentation.bookmarks

import android.os.Bundle
import android.view.View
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
        val email = AuthPreferences(context).getUserEmail() ?: return
        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                BookmarksViewModel(FavoritesRepository(context, email)) as T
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
        val empty = view.findViewById<View>(R.id.tvFavoritesEmpty)
        list.layoutManager = LinearLayoutManager(requireContext())
        list.adapter = adapter

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.cars.collect { cars ->
                    adapter.submitList(cars)
                    empty.isVisible = cars.isEmpty()
                    list.isVisible = cars.isNotEmpty()
                }
            }
        }
    }
}
