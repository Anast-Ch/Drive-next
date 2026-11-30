package com.example.myproject.presentation.booking

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R
import com.example.myproject.data.repository.CarRepository

class BookingFragment : Fragment(R.layout.fragment_car_info) {

    companion object {
        const val ARG_CAR_ID = "carId"
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.findViewById<ImageButton>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }
        view.findViewById<TextView>(R.id.tvTopBarTitle).setText(R.string.booking_title)

        val carId = arguments?.getInt(ARG_CAR_ID, -1) ?: -1
        val car = CarRepository.findById(carId)
        if (car == null) {
            findNavController().popBackStack()
            return
        }
        view.findViewById<ImageView>(R.id.ivCarImage).setImageResource(car.imageRes)
        view.findViewById<TextView>(R.id.tvCarModel).text = car.model
        view.findViewById<TextView>(R.id.tvCarBrand).text = car.brand
        view.findViewById<TextView>(R.id.tvCarPrice).text =
            "${car.pricePerDay}₽" + getString(R.string.car_per_day_suffix)
        view.findViewById<TextView>(R.id.tvCarTransmission).text = car.transmission
        view.findViewById<TextView>(R.id.tvCarFuel).text = car.fuelType
    }
}
