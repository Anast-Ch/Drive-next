package com.example.myproject.presentation.booking

import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import com.example.myproject.R

class MyBookingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_simple_screen)
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<TextView>(R.id.tvTopBarTitle).setText(R.string.my_bookings_title)
        findViewById<TextView>(R.id.tvPlaceholder).setText(R.string.my_bookings_empty)
    }
}
