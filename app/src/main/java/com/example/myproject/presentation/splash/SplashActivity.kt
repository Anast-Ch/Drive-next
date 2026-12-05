package com.example.myproject.presentation.splash

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myproject.R
import com.example.myproject.data.local.NetworkConnectivityChecker
import com.example.myproject.presentation.navigation.AppNavigator
import com.example.myproject.presentation.no_connection.NoConnectionActivity

class SplashActivity : AppCompatActivity() {

    private val splashDelayMillis = 2500L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)

        lifecycleScope.launch {
            delay(splashDelayMillis)
            navigateNext()
        }
    }

    private fun navigateNext() {
        val connectivityChecker = NetworkConnectivityChecker(this)

        if (!connectivityChecker.isConnected()) {
            val intent = Intent(this, NoConnectionActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        AppNavigator.openStartDestination(this)
    }
}
