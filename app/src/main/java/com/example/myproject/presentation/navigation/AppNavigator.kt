package com.example.myproject.presentation.navigation

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.myproject.MainActivity
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.OnboardingPreferences
import com.example.myproject.presentation.auth.GettingStartedActivity
import com.example.myproject.presentation.auth.LoginActivity
import com.example.myproject.presentation.onboarding.OnboardingActivity

object AppNavigator {

    fun getStartDestination(context: Context): Class<out Activity> {
        val onboardingPreferences = OnboardingPreferences(context)
        val authPreferences = AuthPreferences(context)

        return when {
            !onboardingPreferences.isOnboardingCompleted() -> OnboardingActivity::class.java
            !authPreferences.isLoggedIn() -> GettingStartedActivity::class.java
            else -> MainActivity::class.java
        }
    }

    fun openStartDestination(activity: Activity) {
        val intent = Intent(activity, getStartDestination(activity))
        activity.startActivity(intent)
        activity.finish()
    }

    fun openMainClearingStack(activity: Activity) {
        val intent = Intent(activity, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        activity.startActivity(intent)
    }

    // Единственный «выход из аккаунта»: чистим стек и уходим на Login.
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
