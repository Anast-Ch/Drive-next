package com.example.myproject.presentation.car

import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R

class AddCarFragment : Fragment(R.layout.fragment_become_host) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvHostTitle).setText(R.string.host_title)

        bindInfo(
            view.findViewById(R.id.hostHowItWorks),
            R.drawable.ic_host_settings,
            R.string.host_how_title,
            R.string.host_how_description
        )
        bindInfo(
            view.findViewById(R.id.hostInsurance),
            R.drawable.ic_host_insurance,
            R.string.host_insurance_title,
            R.string.host_insurance_description
        )
        bindInfo(
            view.findViewById(R.id.hostSupport),
            R.drawable.ic_host_support,
            R.string.host_support_title,
            R.string.host_support_description
        )

        view.findViewById<View>(R.id.btnHostBack).setOnClickListener {
            findNavController().popBackStack()
        }

        view.findViewById<View>(R.id.btnHostStart).setOnClickListener {
            val navController = findNavController()
            if (navController.currentDestination?.id == R.id.nav_become_host) {
                navController.navigate(R.id.nav_add_car_address)
            }
        }
    }

    private fun bindInfo(row: View, iconRes: Int, titleRes: Int, descriptionRes: Int) {
        row.findViewById<ImageView>(R.id.ivHostInfoIcon).setImageResource(iconRes)
        row.findViewById<TextView>(R.id.tvHostInfoTitle).setText(titleRes)
        row.findViewById<TextView>(R.id.tvHostInfoDescription).setText(descriptionRes)
    }
}
