package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R

class AddCarSuccessFragment : Fragment(R.layout.fragment_add_car_success) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<View>(R.id.btnCarSuccessHome).setOnClickListener {
            findNavController().popBackStack(R.id.nav_home, false)
        }
    }
}
