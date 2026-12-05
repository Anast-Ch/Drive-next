package com.example.myproject.presentation.registration

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.myproject.R
import com.example.myproject.presentation.navigation.AppNavigator
import com.google.android.material.button.MaterialButton

class CongratulationsActivity : AppCompatActivity() {

    private lateinit var root: View
    private lateinit var btnNext: MaterialButton
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_congratulations)

        findViews()
        applySystemBarsInsets()
        blockBackNavigation()

        btnNext.setOnClickListener { onNextClicked() }
    }

    private fun findViews() {
        root = findViewById(R.id.root)
        btnNext = findViewById(R.id.btnNext)
    }

    private fun applySystemBarsInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(root) { view, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.updatePadding(
                left = bars.left,
                top = bars.top,
                right = bars.right,
                bottom = bars.bottom
            )
            insets
        }
    }

    private fun blockBackNavigation() {
        onBackPressedDispatcher.addCallback(
            this,
            object : OnBackPressedCallback(true) {
                override fun handleOnBackPressed() {
                }
            }
        )
    }

    private fun onNextClicked() {
        btnNext.isEnabled = false

        AppNavigator.openMainClearingStack(this)
    }
}
