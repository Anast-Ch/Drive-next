package com.example.myproject.presentation.booking

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.fragment.findNavController
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.repository.BookingRepository
import com.example.myproject.data.repository.CarRepository
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect

class BookingDetailsFragment : Fragment(R.layout.fragment_booking_details) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val context = requireContext().applicationContext
        val email = AuthPreferences(context).getUserEmail()
        val id = arguments?.getLong("bookingId") ?: 0L

        if (email.isNullOrBlank() || id <= 0L) { findNavController().popBackStack(); return }

        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T =
                BookingDetailsViewModel(BookingRepository(context, email), id) as T
        })[BookingDetailsViewModel::class.java]

        fun text(id: Int, value: String) { view.findViewById<TextView>(id).text = value }

        val format = DateTimeFormatter.ofPattern("HH:mm, d MMMM uuuu", Locale("ru", "RU"))

        val cancel = view.findViewById<View>(R.id.detailsCancel)

        view.findViewById<View>(R.id.btnBack).setOnClickListener { findNavController().popBackStack() }
        cancel.setOnClickListener { model.cancel() }

        text(R.id.detailsTitle, "Бронирование # $id")

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { state ->
                    if (state.closed) {
                        if (findNavController().currentDestination?.id == R.id.nav_booking_details) findNavController().popBackStack()
                    } else {
                        val row = state.booking
                        view.findViewById<View>(R.id.detailsContent).isVisible = row != null
                        view.findViewById<View>(R.id.detailsLoading).isVisible = state.loading
                        view.findViewById<View>(R.id.detailsError).isVisible = state.error != null
                        text(R.id.detailsError, state.error.orEmpty())

                        cancel.isVisible = row != null
                        cancel.isEnabled = row != null && !state.saving

                        if (row != null) {
                            val car = CarRepository.findById(row.carId)
                            text(R.id.tvCarModel, car?.model ?: "Автомобиль #${row.carId}")
                            text(R.id.tvCarBrand, car?.brand.orEmpty())
                            text(R.id.tvCarPrice, "${row.pricePerDay}₽ в день")
                            view.findViewById<ImageView>(R.id.ivCarImage).setImageResource(car?.imageRes ?: R.drawable.ic_car_outline)

                            val start = LocalDateTime.parse(row.startAt)
                            val end = LocalDateTime.parse(row.endAt)
                            val days = ChronoUnit.DAYS.between(start.toLocalDate(), end.toLocalDate())

                            text(R.id.detailsAddress, car?.address ?: "—")
                            text(R.id.detailsStart, start.format(format))
                            text(R.id.detailsEnd, end.format(format))

                            text(R.id.detailsDriver, row.driverName)
                            text(R.id.detailsLicense, row.licenseNumber)
                            text(R.id.detailsStatus, "Одобрено")

                            text(R.id.detailsRentLabel, "Аренда ×$days сут.:")
                            text(R.id.detailsRentPrice, "${row.pricePerDay}₽/день")
                            text(R.id.detailsInsuranceLabel, "Страховка ×$days сут.:")
                            text(R.id.detailsInsurancePrice, "${row.insurancePerDay}₽/день")

                            text(R.id.detailsTotal, "${row.totalPrice}₽")
                        }
                    }
                }
            }
        }
    }
}
