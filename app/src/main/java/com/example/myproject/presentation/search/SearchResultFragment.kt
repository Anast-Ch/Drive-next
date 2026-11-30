package com.example.myproject.presentation.search

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.TextView
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.data.model.Car
import com.example.myproject.data.repository.CarRepository
import com.example.myproject.presentation.car.CarAdapter
import com.example.myproject.presentation.navigation.AppNavigator

class SearchResultFragment : Fragment(R.layout.fragment_search_result) {

    companion object {
        const val ARG_QUERY = "query"
        const val ARG_CAR_ID = "carId"
        private const val LOADING_DELAY_MS = 600L
    }

    private val handler = Handler(Looper.getMainLooper())
    private val searchRunnable = Runnable { runSearch() }

    private lateinit var authPreferences: AuthPreferences
    private lateinit var connectivityChecker: NetworkConnectivityChecker
    private lateinit var adapter: CarAdapter
    private lateinit var rvCars: RecyclerView
    private lateinit var loaderView: View
    private lateinit var errorView: View
    private lateinit var tvErrorMessage: TextView
    private lateinit var searchView: SearchView
    private var query: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        authPreferences = AuthPreferences(requireContext())
        query = savedInstanceState?.getString(ARG_QUERY)
            ?: arguments?.getString(ARG_QUERY)
            ?: authPreferences.getLastSearchQuery()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(ARG_QUERY, query)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppNavigator.applySystemBarInsets(view.findViewById(R.id.root))

        connectivityChecker = NetworkConnectivityChecker(requireContext())

        rvCars = view.findViewById(R.id.rvCars)
        loaderView = view.findViewById(R.id.loaderView)
        errorView = view.findViewById(R.id.errorView)
        tvErrorMessage = view.findViewById(R.id.tvErrorMessage)
        searchView = view.findViewById(R.id.searchView)

        adapter = CarAdapter(
            onBookClick = { openBooking(it) },
            onDetailsClick = { openDetails(it) }
        )
        rvCars.layoutManager = LinearLayoutManager(requireContext())
        rvCars.adapter = adapter

        // Ставим запрос ДО подключения слушателя, чтобы не запустить лишний поиск.
        searchView.setQuery(query, false)

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }
        view.findViewById<View>(R.id.btnRetry).setOnClickListener { startSearch() }

        setupSearchView()
        startSearch()
    }

    override fun onDestroyView() {
        handler.removeCallbacksAndMessages(null)
        super.onDestroyView()
    }

    private fun setupSearchView() {
        searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(q: String?): Boolean {
                searchView.clearFocus()
                return true
            }

            override fun onQueryTextChange(newText: String?): Boolean {
                query = newText?.trim().orEmpty()
                startSearch()
                return true
            }
        })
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
        val bundle = Bundle().apply { putInt(ARG_CAR_ID, car.id) }
        findNavController().navigate(R.id.nav_booking, bundle)
    }

    private fun openDetails(car: Car) {
        val bundle = Bundle().apply { putInt(ARG_CAR_ID, car.id) }
        findNavController().navigate(R.id.nav_car_details, bundle)
    }
}
