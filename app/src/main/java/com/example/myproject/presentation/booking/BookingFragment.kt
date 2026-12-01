package com.example.myproject.presentation.booking

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.activity.OnBackPressedCallback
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
import androidx.navigation.navOptions
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.repository.BookingRepository
import com.example.myproject.data.repository.CarRepository
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch

class BookingFragment : Fragment(R.layout.fragment_booking) {
    companion object { const val ARG_CAR_ID = "carId" }

    private val format = DateTimeFormatter.ofPattern("HH:mm, d MMMM uuuu", Locale("ru", "RU"))

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val car = CarRepository.findById(arguments?.getInt(ARG_CAR_ID, -1) ?: -1)
        val context = requireContext().applicationContext
        val prefs = AuthPreferences(context)
        val email = prefs.getUserEmail()

        if (car == null || email.isNullOrBlank()) { findNavController().popBackStack(); return }

        val model = ViewModelProvider(this, object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T = BookingViewModel(car,
                BookingRepository(context, email), email, prefs.getFullName(), prefs.getLicenseNumber().orEmpty()) as T
        })[BookingViewModel::class.java]

        fun text(id: Int) = view.findViewById<TextView>(id)

        view.findViewById<ImageView>(R.id.ivCarImage).setImageResource(car.imageRes)
        text(R.id.tvCarModel).text = car.model
        text(R.id.tvCarBrand).text = car.brand
        text(R.id.tvCarPrice).text = "${car.pricePerDay}₽ в день"
        text(R.id.tvCarAddress).text = car.address
        text(R.id.checkoutRentPrice).text = "${car.pricePerDay}₽/день"

        view.findViewById<View>(R.id.btnBack).setOnClickListener { if (!model.state.value.saving) findNavController().popBackStack() }

        val backGuard = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() { /* Wait for the local Room insert to finish. */ }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, backGuard)

        val start = text(R.id.checkoutStart)
        val end = text(R.id.checkoutEnd)
        val submit = text(R.id.checkoutSubmit)

        start.setOnClickListener {
            val s = model.state.value
            pickDate(s.startDate, LocalDate.now()) { date ->
                TimePickerDialog(requireContext(), { _, h, m ->
                    model.setStartDate(date); model.setStartTime(LocalTime.of(h, m))
                }, s.startTime.hour, s.startTime.minute, true).show()
            }
        }

        end.setOnClickListener { val s = model.state.value; pickDate(s.endDate, s.startDate.plusDays(1), model::setEndDate) }

        submit.setOnClickListener { model.submit() }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                model.state.collect { s ->
                    start.text = s.start.format(format); end.text = s.end.format(format)

                    text(R.id.checkoutRentLabel).text = "Аренда автомобиля ×${s.days} сут.:"
                    text(R.id.checkoutInsuranceLabel).text = "Страховка ×${s.days} сут.:"
                    text(R.id.checkoutTotal).text = "${model.total(s.days)}₽"

                    text(R.id.checkoutError).apply { text = s.error; isVisible = s.error != null }

                    backGuard.isEnabled = s.saving
                    start.isEnabled = !s.saving && !s.saved; end.isEnabled = start.isEnabled
                    submit.isEnabled = start.isEnabled
                    submit.text = if (s.saving) "Сохранение…" else "Продолжить"

                    if (s.saved && findNavController().currentDestination?.id == R.id.nav_booking) {
                        findNavController().navigate(R.id.nav_booking_success, null, navOptions { popUpTo(R.id.nav_home) { inclusive = false } })
                    }
                }
            }
        }
    }

    private fun pickDate(initial: LocalDate, minimum: LocalDate, chosen: (LocalDate) -> Unit) {
        val date = if (initial.isBefore(minimum)) minimum else initial
        val dialog = DatePickerDialog(requireContext(), { _, y, m, d -> chosen(LocalDate.of(y, m + 1, d)) }, date.year, date.monthValue - 1, date.dayOfMonth)

        dialog.datePicker.minDate = Calendar.getInstance().apply { clear(); set(minimum.year, minimum.monthValue - 1, minimum.dayOfMonth) }.timeInMillis
        dialog.show()
    }
}
