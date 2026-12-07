package com.example.myproject

import android.os.Bundle
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.repository.BookingRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.fragment.NavHostFragment
import androidx.core.view.isVisible
import com.example.myproject.presentation.navigation.AppNavigator
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        AppNavigator.applySystemBarInsets(findViewById(R.id.main))

        val navHostFragment =
            supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHostFragment.navController

        val auth = AuthPreferences(this)
        auth.getUserEmail()?.let {
            lifecycleScope.launch {
                try {
                    BookingRepository(applicationContext).refresh()
                } catch (e: CancellationException) { throw e }
                catch (e: Exception) { Log.e("DriveNext", "Booking initialization failed", e) }
            }
        }

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        navController.addOnDestinationChangedListener { _, destination, arguments ->
            val inAddCarFlow = destination.hierarchy.any { it.id == R.id.nav_add_car }
            bottomNav.isVisible = !inAddCarFlow && destination.id !in setOf(
                R.id.nav_booking, R.id.nav_my_bookings,
                R.id.nav_booking_success, R.id.nav_booking_details, R.id.nav_add_car_success
            )

            val tab = if (inAddCarFlow) R.id.nav_settings else when (destination.id) {
                R.id.nav_bookmarks -> R.id.nav_bookmarks
                R.id.nav_settings, R.id.nav_profile, R.id.nav_my_bookings -> R.id.nav_settings
                R.id.nav_car_details -> if (arguments?.getBoolean("fromFavorites") == true) R.id.nav_bookmarks else R.id.nav_home
                R.id.nav_home, R.id.nav_search_result -> R.id.nav_home
                else -> bottomNav.selectedItemId
            }
            bottomNav.menu.findItem(tab)?.isChecked = true
        }

        fun openMenuScreen(destinationId: Int) {
            if (navController.currentDestination?.id == destinationId) return
            navController.popBackStack(R.id.nav_home, false)
            if (destinationId != R.id.nav_home) {
                navController.navigate(destinationId)
            }
        }

        bottomNav.setOnItemSelectedListener { item ->
            openMenuScreen(item.itemId)
            true
        }
        bottomNav.setOnItemReselectedListener { item ->
            openMenuScreen(item.itemId)
        }
    }
}
