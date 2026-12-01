package com.example.myproject.presentation.booking

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navOptions
import com.example.myproject.R

class BookingSuccessFragment : Fragment(R.layout.fragment_booking_success) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.successHome).setOnClickListener { findNavController().popBackStack(R.id.nav_home, false) }
        view.findViewById<View>(R.id.successBookings).setOnClickListener {
            findNavController().navigate(R.id.nav_my_bookings, null, navOptions { popUpTo(R.id.nav_home) { inclusive = false } })
        }
    }
}
