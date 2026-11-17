package com.example.myproject.presentation.home

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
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
import com.example.myproject.presentation.search.SearchResultActivity
import com.google.android.material.button.MaterialButton

class HomeFragment : Fragment(R.layout.fragment_home) {

    private lateinit var authPreferences: AuthPreferences
    private lateinit var connectivityChecker: NetworkConnectivityChecker
    private lateinit var searchView: SearchView
    private lateinit var rvCars: RecyclerView
    private lateinit var loaderView: View
    private lateinit var errorView: View
    private lateinit var tvErrorMessage: TextView
    private lateinit var btnRetry: MaterialButton
    private lateinit var adapter: CarAdapter
    private val handler = Handler(Looper.getMainLooper())

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authPreferences = AuthPreferences(requireContext())
        connectivityChecker = NetworkConnectivityChecker(requireContext())
        
        searchView = view.findViewById(R.id.searchView)
        rvCars = view.findViewById(R.id.rvCars)
        loaderView = view.findViewById(R.id.loaderView)
        errorView = view.findViewById(R.id.errorView)
        tvErrorMessage = view.findViewById(R.id.tvErrorMessage)
        btnRetry = view.findViewById(R.id.btnRetry)

        adapter = CarAdapter(
            onBookClick = { openBooking(it) },
            onDetailsClick = { openDetails(it) }
        )
        rvCars.layoutManager = LinearLayoutManager(requireContext())
        rvCars.adapter = adapter

        setupSearchView()
        btnRetry.setOnClickListener { startLoading() }
        startLoading()
    }

    override fun onDestroyView() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
    }

    private fun setupSearchView() {
        searchView.isSubmitButtonEnabled = true
        
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean {
                val text = query?.trim().orEmpty()
                if (text.isNotEmpty()) {
                    authPreferences.saveLastSearchQuery(text)
                    searchView.clearFocus()
                    startActivity(
                        Intent(requireContext(), SearchResultActivity::class.java)
                            .putExtra(SearchResultActivity.EXTRA_QUERY, text)
                    )
                }
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean = false
        })
    }

    private fun startLoading() {
        showLoader()
        handler.removeCallbacksAndMessages(null)
        handler.postDelayed({ loadCars() }, LOADING_DELAY_MS)
    }

    private fun loadCars() {
        if (!connectivityChecker.isConnected()) {
            showError(R.string.error_load_data)
            return
        }
        adapter.submitList(CarRepository.getCars())
        showList()
    }

    private fun showLoader() {
        loaderView.visibility = View.VISIBLE
        errorView.visibility = View.GONE
        rvCars.visibility = View.GONE
    }

    private fun showList() {
        loaderView.visibility = View.GONE
        errorView.visibility = View.GONE
        rvCars.visibility = View.VISIBLE
    }

    private fun showError(messageRes: Int) {
        loaderView.visibility = View.GONE
        errorView.visibility = View.VISIBLE
        rvCars.visibility = View.GONE
        tvErrorMessage.setText(messageRes)
    }

    private fun openBooking(car: Car) {
        startActivity(
            Intent(requireContext(), BookingActivity::class.java)
                .putExtra(BookingActivity.EXTRA_CAR_ID, car.id)
        )
    }

    private fun openDetails(car: Car) {
        startActivity(
            Intent(requireContext(), CarDetailsActivity::class.java)
                .putExtra(CarDetailsActivity.EXTRA_CAR_ID, car.id)
        )
    }

    companion object {
        private const val LOADING_DELAY_MS = 600L
    }
}
