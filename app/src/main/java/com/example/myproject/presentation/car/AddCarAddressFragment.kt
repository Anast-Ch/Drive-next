package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.TextView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.navigation.navGraphViewModels
import com.example.myproject.R

class AddCarAddressFragment : Fragment(R.layout.fragment_add_car_address) {

    private val viewModel: AddCarViewModel by navGraphViewModels(R.id.nav_add_car)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvHostTitle).setText(R.string.add_car_title)
        view.findViewById<View>(R.id.btnHostBack).setOnClickListener {
            findNavController().popBackStack()
        }

        val address = view.findViewById<EditText>(R.id.etCarAddress)
        val next = view.findViewById<View>(R.id.btnCarAddressNext)

        address.setText(viewModel.draft.value.address)
        next.isEnabled = viewModel.draft.value.isAddressValid

        address.doAfterTextChanged { text ->
            viewModel.setAddress(text?.toString().orEmpty())
            next.isEnabled = viewModel.draft.value.isAddressValid
        }

        next.setOnClickListener {
            val navController = findNavController()
            if (viewModel.draft.value.isAddressValid &&
                navController.currentDestination?.id == R.id.nav_add_car_address
            ) {
                ViewCompat.getWindowInsetsController(view)?.hide(WindowInsetsCompat.Type.ime())
                navController.navigate(R.id.nav_add_car_info)
            }
        }
    }
}
