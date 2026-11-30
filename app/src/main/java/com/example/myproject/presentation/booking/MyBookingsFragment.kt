package com.example.myproject.presentation.booking

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R

class MyBookingsFragment : Fragment(R.layout.fragment_simple_screen) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }
        view.findViewById<TextView>(R.id.tvTopBarTitle).setText(R.string.my_bookings_title)
        view.findViewById<TextView>(R.id.tvPlaceholder).setText(R.string.my_bookings_empty)
    }
}
