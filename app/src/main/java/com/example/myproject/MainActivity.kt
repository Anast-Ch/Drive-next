package com.example.myproject

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import com.example.myproject.presentation.bookmarks.BookmarksFragment
import com.example.myproject.presentation.home.HomeFragment
import com.example.myproject.presentation.navigation.AppNavigator
import com.example.myproject.presentation.settings.SettingsFragment
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {

    private lateinit var bottomNav: BottomNavigationView
    private var currentTab = NO_TAB

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        AppNavigator.applySystemBarInsets(findViewById(R.id.main))

        bottomNav = findViewById(R.id.bottomNav)
        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { _, insets -> insets }

        bottomNav.setOnItemSelectedListener { item ->
            showTab(tabForMenuItem(item.itemId))
            true
        }

        if (savedInstanceState == null) {
            selectTab(intent.getIntExtra(EXTRA_INITIAL_TAB, TAB_HOME))
        } else {
            currentTab = savedInstanceState.getInt(KEY_CURRENT_TAB, TAB_HOME)
            bottomNav.selectedItemId = menuItemForTab(currentTab)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        selectTab(intent.getIntExtra(EXTRA_INITIAL_TAB, TAB_HOME))
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(KEY_CURRENT_TAB, currentTab)
    }

    private fun selectTab(tab: Int) {
        bottomNav.selectedItemId = menuItemForTab(tab)
        showTab(tab)
    }

    private fun showTab(tab: Int) {
        if (tab == currentTab) return
        currentTab = tab
        val fragment = when (tab) {
            TAB_BOOKMARKS -> BookmarksFragment()
            TAB_SETTINGS -> SettingsFragment()
            else -> HomeFragment()
        }
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    companion object {
        const val EXTRA_INITIAL_TAB = "extra_initial_tab"
        const val TAB_HOME = 0
        const val TAB_BOOKMARKS = 1
        const val TAB_SETTINGS = 2
        private const val NO_TAB = -1
        private const val KEY_CURRENT_TAB = "key_current_tab"

        fun tabForMenuItem(itemId: Int): Int = when (itemId) {
            R.id.nav_bookmarks -> TAB_BOOKMARKS
            R.id.nav_settings -> TAB_SETTINGS
            else -> TAB_HOME
        }

        fun menuItemForTab(tab: Int): Int = when (tab) {
            TAB_BOOKMARKS -> R.id.nav_bookmarks
            TAB_SETTINGS -> R.id.nav_settings
            else -> R.id.nav_home
        }
    }
}
