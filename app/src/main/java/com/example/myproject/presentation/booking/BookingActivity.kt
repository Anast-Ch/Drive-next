package com.example.myproject.presentation.booking

import android.os.Bundle
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myproject.R
import com.example.myproject.data.repository.CarRepository

class BookingActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_car_info)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvTopBarTitle).setText(R.string.booking_title)

        val car = CarRepository.findById(intent.getIntExtra(EXTRA_CAR_ID, -1))
        if (car == null) {
            finish()
            return
        }
        findViewById<ImageView>(R.id.ivCarImage).setImageResource(car.imageRes)
        findViewById<TextView>(R.id.tvCarModel).text = car.model
        findViewById<TextView>(R.id.tvCarBrand).text = car.brand
        findViewById<TextView>(R.id.tvCarPrice).text =
            "${car.pricePerDay}₽" + getString(R.string.car_per_day_suffix)
        findViewById<TextView>(R.id.tvCarTransmission).text = car.transmission
        findViewById<TextView>(R.id.tvCarFuel).text = car.fuelType
    }

    companion object {
        const val EXTRA_CAR_ID = "extra_car_id"
    }
}
