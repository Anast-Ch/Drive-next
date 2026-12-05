package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R

class AddCarPhotosFragment : Fragment(R.layout.fragment_add_car_photos) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvHostTitle).setText(R.string.host_photos_title)
        view.findViewById<View>(R.id.btnHostBack).setOnClickListener {
            findNavController().popBackStack()
        }
    }
}
