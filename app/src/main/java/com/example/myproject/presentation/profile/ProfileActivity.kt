package com.example.myproject.presentation.profile

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.presentation.navigation.AppNavigator
import com.example.myproject.presentation.util.AvatarUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.ShapeAppearanceModel
import java.io.File

class ProfileActivity : AppCompatActivity() {

    private lateinit var authPreferences: AuthPreferences
    private lateinit var ivProfileAvatar: ShapeableImageView
    private lateinit var tvProfileName: TextView
    private lateinit var tvEmailValue: TextView
    private lateinit var tvPasswordValue: TextView
    private lateinit var tvGenderValue: TextView
    private lateinit var tvGoogleValue: TextView
    private var cameraUri: Uri? = null

    private val pickMedia =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            uri?.let { applyNewAvatar(it) }
        }

    private val takePicture =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            if (success) {
                cameraUri?.let { applyNewAvatar(it) }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)
        AppNavigator.applySystemBarInsets(findViewById(R.id.root))

        authPreferences = AuthPreferences(this)
        ivProfileAvatar = findViewById(R.id.ivProfileAvatar)
        tvProfileName = findViewById(R.id.tvProfileName)
        tvEmailValue = findViewById(R.id.tvEmailValue)
        tvPasswordValue = findViewById(R.id.tvPasswordValue)
        tvGenderValue = findViewById(R.id.tvGenderValue)
        tvGoogleValue = findViewById(R.id.tvGoogleValue)

        ivProfileAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
            .setAllCornerSizes(ShapeAppearanceModel.PILL)
            .build()

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.ivAvatarPlus).setOnClickListener { showPhotoSourceDialog() }
        ivProfileAvatar.setOnClickListener { showPhotoSourceDialog() }

        tvPasswordValue.setOnClickListener {
            android.widget.Toast.makeText(
                this,
                R.string.change_password,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        findViewById<View>(R.id.tvLogout).setOnClickListener {
            authPreferences.clearSession()
            AppNavigator.openLoginClearingStack(this)
        }

        AppNavigator.setupBottomNav(this, findViewById(R.id.bottomNav), R.id.nav_settings)
    }

    override fun onResume() {
        super.onResume()
        renderProfile()
    }

    private fun renderProfile() {
        tvProfileName.text = authPreferences.getFullName()
        tvEmailValue.text = authPreferences.getEmailOrDefault()
        tvGenderValue.text = authPreferences.getGenderOrDefault()
        tvPasswordValue.text = getString(R.string.change_password)
        tvGoogleValue.text = getString(R.string.profile_google_email)
        AvatarUtils.applyAvatar(
            ivProfileAvatar,
            authPreferences.getAvatarFile(),
            R.drawable.ic_avatar_placeholder
        )
    }

    private fun showPhotoSourceDialog() {
        val options = arrayOf(
            getString(R.string.photo_source_gallery),
            getString(R.string.photo_source_camera)
        )
        MaterialAlertDialogBuilder(this)
            .setTitle(R.string.photo_source_title)
            .setItems(options) { _, which ->
                if (which == 0) openGallery() else openCamera()
            }
            .show()
    }

    private fun openGallery() {
        pickMedia.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    private fun openCamera() {
        val dir = File(cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(this, "$packageName.fileprovider", file)
        cameraUri = uri
        takePicture.launch(uri)
    }

    private fun applyNewAvatar(uri: Uri) {
        if (authPreferences.saveAvatarFromUri(uri)) {
            AvatarUtils.applyAvatar(
                ivProfileAvatar,
                authPreferences.getAvatarFile(),
                R.drawable.ic_avatar_placeholder
            )
        }
    }
}
