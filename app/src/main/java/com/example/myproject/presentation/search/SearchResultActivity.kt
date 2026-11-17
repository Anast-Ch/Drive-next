package com.example.myproject.presentation.search

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.data.model.Car
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.presentation.booking.BookingActivity
import com.example.myproject.presentation.car.CarAdapter
import com.example.myproject.presentation.car.CarDetailsActivity
import com.example.myproject.presentation.navigation.AppNavigator

class SearchResultActivity : AppCompatActivity() {

    companion object {
        const val EXTRA_QUERY = "extra_query"
        private const val LOADING_DELAY_MS = 600L
    }

    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable { runSearch() }

    private lateinit var connectivityChecker: NetworkConnectivityChecker
    private lateinit var adapter: CarAdapter
    private lateinit var rvCars: RecyclerView
    private lateinit var loaderView: View
    private lateinit var errorView: View
    private lateinit var tvErrorMessage: TextView
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_search_result)
        AppNavigator.applySystemBarInsets(findViewById(R.id.root))

        val authPreferences = AuthPreferences(this)
        connectivityChecker = NetworkConnectivityChecker(this)

        query = intent.getStringExtra(EXTRA_QUERY) ?: authPreferences.getLastSearchQuery()

        rvCars = findViewById(R.id.rvCars)
        loaderView = findViewById(R.id.loaderView)
        errorView = findViewById(R.id.errorView)
        tvErrorMessage = findViewById(R.id.tvErrorMessage)

        adapter = CarAdapter(
            onBookClick = { car -> openBooking(car) },
            onDetailsClick = { car -> openDetails(car) }
        )
        rvCars.layoutManager = LinearLayoutManager(this)
        rvCars.adapter = adapter

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnRetry).setOnClickListener { startSearch() }

        AppNavigator.setupBottomNav(this, findViewById(R.id.bottomNav), R.id.nav_home)

        startSearch()
    }

    override fun onDestroy() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroy()
    }

    private fun startSearch() {
        handler.removeCallbacks(searchRunnable)
        showLoader()
        handler.postDelayed(searchRunnable, LOADING_DELAY_MS)
    }

    private fun runSearch() {
        if (!connectivityChecker.isConnected()) {
            showError(R.string.error_search_offline)
            return
        }
        val results = CarRepository.search(query)
        if (results.isEmpty()) {
            showError(R.string.search_no_results)
        } else {
            showResults(results)
        }
    }

    private fun showLoader() {
        loaderView.visibility = View.VISIBLE
        errorView.visibility = View.GONE
        rvCars.visibility = View.GONE
    }

    private fun showError(messageRes: Int) {
        loaderView.visibility = View.GONE
        rvCars.visibility = View.GONE
        tvErrorMessage.setText(messageRes)
        errorView.visibility = View.VISIBLE
    }

    private fun showResults(cars: List<Car>) {
        loaderView.visibility = View.GONE
        errorView.visibility = View.GONE
        adapter.submitList(cars)
        rvCars.visibility = View.VISIBLE
    }

    private fun openBooking(car: Car) {
        startActivity(
            Intent(this, BookingActivity::class.java)
                .putExtra(BookingActivity.EXTRA_CAR_ID, car.id)
        )
    }

    private fun openDetails(car: Car) {
        startActivity(
            Intent(this, CarDetailsActivity::class.java)
                .putExtra(CarDetailsActivity.EXTRA_CAR_ID, car.id)
        )
    }
}
