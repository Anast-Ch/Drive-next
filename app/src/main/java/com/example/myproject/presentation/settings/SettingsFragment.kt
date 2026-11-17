package com.example.myproject.presentation.settings

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.presentation.booking.MyBookingsActivity
import com.example.myproject.presentation.car.AddCarActivity
import com.example.myproject.presentation.profile.ProfileActivity
import com.example.myproject.presentation.util.AvatarUtils
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.ShapeAppearanceModel

class SettingsFragment : Fragment(R.layout.fragment_settings) {

    private lateinit var authPreferences: AuthPreferences
    private lateinit var ivProfileAvatar: ShapeableImageView
    private lateinit var tvProfileName: TextView
    private lateinit var tvProfileEmail: TextView

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        authPreferences = AuthPreferences(requireContext())
        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar)
        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvProfileEmail = view.findViewById(R.id.tvProfileEmail)
        ivProfileAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
            .setAllCornerSizes(ShapeAppearanceModel.PILL)
            .build()

        view.findViewById<View>(R.id.profileRow).setOnClickListener {
            startActivity(Intent(requireContext(), ProfileActivity::class.java))
        }

        bindMenuRow(view.findViewById(R.id.rowBookings), R.string.menu_my_bookings, R.drawable.ic_car_outline) {
            startActivity(Intent(requireContext(), MyBookingsActivity::class.java))
        }
        bindMenuRow(view.findViewById(R.id.rowTheme), R.string.menu_theme, R.drawable.ic_theme_sun) {}
        bindMenuRow(view.findViewById(R.id.rowNotifications), R.string.menu_notifications, R.drawable.ic_notifications_bell) {}
        bindMenuRow(view.findViewById(R.id.rowConnectCar), R.string.menu_connect_car, R.drawable.ic_money_bill) {
            startActivity(Intent(requireContext(), AddCarActivity::class.java))
        }
        bindMenuRow(view.findViewById(R.id.rowHelp), R.string.menu_help, R.drawable.ic_help_circle) {}
        bindMenuRow(view.findViewById(R.id.rowInvite), R.string.menu_invite_friend, R.drawable.ic_mail_outline) {}
    }

    override fun onResume() {
        super.onResume()
        refreshProfile()
    }

    private fun refreshProfile() {
        tvProfileName.text = authPreferences.getFullName()
        tvProfileEmail.text = authPreferences.getEmailOrDefault()
        AvatarUtils.applyAvatar(ivProfileAvatar, authPreferences.getAvatarFile(), R.drawable.ic_avatar_placeholder)
    }

    private fun bindMenuRow(row: View, titleRes: Int, iconRes: Int, onClick: () -> Unit) {
        row.findViewById<ImageView>(R.id.ivMenuIcon).setImageResource(iconRes)
        row.findViewById<TextView>(R.id.tvMenuTitle).setText(titleRes)
        row.setOnClickListener { onClick() }
    }
}
