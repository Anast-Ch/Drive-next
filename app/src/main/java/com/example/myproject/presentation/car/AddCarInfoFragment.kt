package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.example.myproject.R

class AddCarInfoFragment : Fragment(R.layout.fragment_add_car_info) {

    private val viewModel: AddCarViewModel by navGraphViewModels(R.id.nav_add_car)
    private val transmissionValues = listOf("", "A/T", "M/T")

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvHostTitle).setText(R.string.add_car_title)
        view.findViewById<View>(R.id.btnHostBack).setOnClickListener {
            findNavController().popBackStack()
        }

        val year = view.findViewById<EditText>(R.id.etCarYear)
        val brand = view.findViewById<EditText>(R.id.etCarBrand)
        val model = view.findViewById<EditText>(R.id.etCarModel)
        val mileage = view.findViewById<EditText>(R.id.etCarMileage)
        val description = view.findViewById<EditText>(R.id.etCarDescription)
        val transmission = view.findViewById<Spinner>(R.id.spinnerCarTransmission)
        val submit = view.findViewById<View>(R.id.btnCarInfoSubmit)

        val draft = viewModel.draft.value
        year.setText(draft.year)
        brand.setText(draft.brand)
        model.setText(draft.model)
        mileage.setText(draft.mileage)
        description.setText(draft.description)
        bindTransmission(transmission, draft.transmission)

        fun updateForm() {
            viewModel.setInfo(
                year = year.text.toString(),
                brand = brand.text.toString(),
                model = model.text.toString(),
                transmission = transmissionValues.getOrElse(transmission.selectedItemPosition) { "" },
                mileage = mileage.text.toString(),
                description = description.text.toString()
            )

            val current = viewModel.draft.value
            submit.isEnabled = current.isAddressValid && current.isInfoValid
        }

        listOf(year, brand, model, mileage, description).forEach { field ->
            field.doAfterTextChanged { updateForm() }
        }

        transmission.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, item: View?, position: Int, id: Long) {
                updateForm()
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                updateForm()
            }
        }

        submit.isEnabled = draft.isAddressValid && draft.isInfoValid
        submit.setOnClickListener {
            val current = viewModel.draft.value
            val navController = findNavController()
            if (current.isAddressValid && current.isInfoValid &&
                navController.currentDestination?.id == R.id.nav_add_car_info
            ) {
                ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
                navController.navigate(R.id.nav_add_car_photos)
            }
        }
    }

    private fun bindTransmission(spinner: Spinner, selected: String) {
        val labels = listOf(getString(R.string.host_transmission_hint), "A/T", "M/T")
        val adapter = object : ArrayAdapter<String>(requireContext(), R.layout.item_car_transmission, labels) {
            override fun areAllItemsEnabled(): Boolean = false

            override fun isEnabled(position: Int): Boolean = position != 0

            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val item = super.getView(position, convertView, parent) as TextView
                val color = if (position == 0) R.color.text_secondary_color else R.color.text_primary_color
                item.setTextColor(ContextCompat.getColor(requireContext(), color))
                return item
            }
        }

        adapter.setDropDownViewResource(R.layout.item_car_transmission)
        spinner.adapter = adapter
        spinner.setSelection(transmissionValues.indexOf(selected).coerceAtLeast(0))
    }
}
