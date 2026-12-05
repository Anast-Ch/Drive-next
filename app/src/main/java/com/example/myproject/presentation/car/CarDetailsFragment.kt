package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.data.repository.FavoritesRepository
import com.example.myproject.presentation.util.showCarImage
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class CarDetailsFragment : Fragment(R.layout.fragment_car_details) {
    companion object {
        const val ARG_CAR_ID = "carId"
        const val ARG_FROM_FAVORITES = "fromFavorites"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val carId = arguments?.getInt(ARG_CAR_ID, -1) ?: -1
        val context = requireContext().applicationContext
        val email = AuthPreferences(context).getUserEmail()
        if (email.isNullOrBlank()) { findNavController().popBackStack(); return }
        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                CarDetailsViewModel(carId, FavoritesRepository(),
                    NetworkConnectivityChecker(context)) as T
        })[CarDetailsViewModel::class.java]
        val heart = view.findViewById<ImageButton>(R.id.btnFavorite)
        val content = view.findViewById<View>(R.id.detailsContent)
        val footer = view.findViewById<View>(R.id.detailsFooter)
        val loader = view.findViewById<View>(R.id.detailsLoader)
        val error = view.findViewById<View>(R.id.detailsError)
        view.findViewById<View>(R.id.btnBack).setOnClickListener { findNavController().popBackStack() }
        view.findViewById<View>(R.id.btnRetry).setOnClickListener { model.load() }
        error.findViewById<TextView>(R.id.tvErrorMessage).setText(R.string.lab4_load_error)
        heart.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                if (!model.toggleFavorite()) {
                    Toast.makeText(requireContext(), R.string.lab4_favorite_error, Toast.LENGTH_SHORT).show()
                }
            }
        }
        view.findViewById<View>(R.id.btnBook).setOnClickListener {
            if (model.state.value.car != null && findNavController().currentDestination?.id == R.id.nav_car_details)
                findNavController().navigate(R.id.nav_booking, Bundle().apply { putInt(ARG_CAR_ID, carId) })
        }
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { state ->
                    loader.isVisible = state.loading
                    error.isVisible = state.error
                    content.isVisible = state.car != null && !state.loading
                    footer.isVisible = content.isVisible
                    heart.isEnabled = content.isVisible && !state.favoriteSaving
                    heart.setImageResource(if (state.favorite) R.drawable.ic_favorite_filled else R.drawable.ic_favorite_outline)
                    heart.contentDescription = getString(if (state.favorite) R.string.lab4_remove_favorite else R.string.lab4_add_favorite)
                    state.car?.let { car ->
                        view.findViewById<ImageView>(R.id.ivCarImage).apply {
                            showCarImage(car)
                            scaleType = if (car.brand.equals("Tesla", ignoreCase = true) && car.photo != null) ImageView.ScaleType.CENTER_CROP else ImageView.ScaleType.FIT_CENTER
                        }
                        view.findViewById<TextView>(R.id.tvCarModel).text = "${car.brand} ${car.model}"
                        view.findViewById<TextView>(R.id.tvCarPrice).text = getString(R.string.lab4_daily_price, car.pricePerDay)
                        view.findViewById<TextView>(R.id.tvCarAddress).text = car.address
                        view.findViewById<TextView>(R.id.tvCarDescription).text = car.description
                    }
                }
            }
        }
    }
}
