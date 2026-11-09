package com.example.myproject.presentation.navigation

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.example.myproject.MainActivity
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.data.local.OnboardingPreferences
import com.example.myproject.presentation.auth.GettingStartedActivity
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
}