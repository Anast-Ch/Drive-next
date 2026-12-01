package com.example.myproject.presentation.booking

import android.os.Bundle
import android.view.View
import androidx.core.view.isVisible
import androidx.core.os.bundleOf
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
import com.example.myproject.data.repository.BookingRepository
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class MyBookingsFragment : Fragment(R.layout.fragment_my_bookings) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext().applicationContext
        val email = AuthPreferences(context).getUserEmail()

        if (email.isNullOrBlank()) { findNavController().popBackStack(); return }

        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = MyBookingsViewModel(BookingRepository(context, email), AuthPreferences(context).getFullName(), AuthPreferences(context).getLicenseNumber().orEmpty()) as T
        })[MyBookingsViewModel::class.java]

        view.findViewById<View>(R.id.btnBack).setOnClickListener { findNavController().popBackStack() }

        val adapter = BookingAdapter { id ->
            val nav = findNavController()
            if (nav.currentDestination?.id == R.id.nav_my_bookings) {
                nav.navigate(R.id.nav_booking_details, bundleOf("bookingId" to id))
            }
        }

        view.findViewById<RecyclerView>(R.id.bookingList).apply { layoutManager = LinearLayoutManager(context); this.adapter = adapter }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.refresh()
                model.bookings.collect { rows -> adapter.submitList(rows); view.findViewById<View>(R.id.bookingEmpty).isVisible = rows.isEmpty() }
            }
        }
    }
}
