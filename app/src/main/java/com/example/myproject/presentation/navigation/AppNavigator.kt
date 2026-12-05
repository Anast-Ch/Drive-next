package com.example.myproject.presentation.navigation

import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.widget.Toast
import com.example.myproject.data.repository.UserRepository
import com.example.myproject.presentation.registration.SignUpStep2Activity
import com.example.myproject.presentation.no_connection.NoConnectionActivity
import android.app.Activity
import android.content.Intent
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myproject.MainActivity
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.OnboardingPreferences
import com.example.myproject.presentation.auth.GettingStartedActivity
import com.example.myproject.presentation.auth.LoginActivity
import com.example.myproject.presentation.onboarding.OnboardingActivity

object AppNavigator {

    fun openStartDestination(activity: ComponentActivity) {
        activity.lifecycleScope.launch {
            try {
                if (!OnboardingPreferences(activity).isOnboardingCompleted()) {
                    activity.startActivity(Intent(activity, OnboardingActivity::class.java))
                    activity.finish()
                    return@launch
                }

                if (UserRepository.restoreSession() == null) {
                    AuthPreferences(activity).clearSession()
                    activity.startActivity(Intent(activity, GettingStartedActivity::class.java))
                    activity.finish()
                } else {
                    openAuthenticatedDestination(activity)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast.makeText(activity, "Не удалось загрузить профиль. Повторите попытку.", Toast.LENGTH_LONG).show()
                if (activity !is NoConnectionActivity) {
                    activity.startActivity(Intent(activity, NoConnectionActivity::class.java))
                    activity.finish()
                }
            }
        }
    }

    suspend fun openAuthenticatedDestination(activity: Activity) {
        checkNotNull(UserRepository.restoreSession())
        if (UserRepository.syncProfile(activity)) {
            openMainClearingStack(activity)
        } else {
            val intent = Intent(activity, SignUpStep2Activity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            activity.startActivity(intent)
            activity.finish()
        }
    }

    fun openMainClearingStack(activity: Activity) {
        val intent = Intent(activity, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        activity.startActivity(intent)
    }

    fun openLoginClearingStack(activity: Activity) {
        val intent = Intent(activity, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        activity.startActivity(intent)
        activity.finish()
    }

    fun applySystemBarInsets(root: View) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }
}
