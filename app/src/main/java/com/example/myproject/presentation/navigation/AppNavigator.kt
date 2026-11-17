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
import com.google.android.material.bottomnavigation.BottomNavigationView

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

    fun openLoginClearingStack(activity: Activity) {
        val intent = Intent(activity, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        activity.startActivity(intent)
        activity.finish()
    }

    fun openMainTab(activity: Activity, tab: Int) {
        val intent = Intent(activity, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_INITIAL_TAB, tab)
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        activity.startActivity(intent)
        activity.finish()
    }

    /**
     * Защищает экран от наезда камеры/шторки сверху и кнопок телефона снизу.
     * Возвращает CONSUMED, чтобы BottomNavigationView не сжимал сам себя повторно.
     */
    fun applySystemBarInsets(root: View) {
        ViewCompat.setOnApplyWindowInsetsListener(root) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            WindowInsetsCompat.CONSUMED
        }
    }

    /**
     * Настройка нижней строки на внешних экранах (Поиск, Профиль).
     */
    fun setupBottomNav(activity: Activity, bottomNav: BottomNavigationView, selectedItemId: Int) {
        // Блокируем внутреннее сжатие иконок самой панелью
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { _, insets -> insets }

        bottomNav.selectedItemId = selectedItemId

        bottomNav.setOnItemSelectedListener { item ->
            navigateFromBottomNav(activity, item.itemId)
        }
        // Срабатывает при клике на уже выбранную иконку (например, домик на поиске)
        bottomNav.setOnItemReselectedListener { item ->
            navigateFromBottomNav(activity, item.itemId)
        }
    }

    private fun navigateFromBottomNav(activity: Activity, menuItemId: Int): Boolean {
        val tab = when (menuItemId) {
            R.id.nav_home -> MainActivity.TAB_HOME
            R.id.nav_bookmarks -> MainActivity.TAB_BOOKMARKS
            R.id.nav_settings -> MainActivity.TAB_SETTINGS
            else -> return false
        }
        openMainTab(activity, tab)
        return true
    }
}
