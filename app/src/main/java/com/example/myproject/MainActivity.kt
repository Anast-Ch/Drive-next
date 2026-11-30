package com.example.myproject

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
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

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNav)
        bottomNav.setupWithNavController(navController)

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
