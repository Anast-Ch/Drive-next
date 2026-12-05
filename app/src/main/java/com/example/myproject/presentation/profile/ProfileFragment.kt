package com.example.myproject.presentation.profile

import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.CancellationException
import android.widget.Toast
import com.example.myproject.data.repository.UserRepository
import android.net.Uri
import android.os.Bundle
import androidx.core.os.BundleCompat
import android.view.View
import android.widget.TextView
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.myproject.R
import com.example.myproject.data.local.AuthPreferences
import com.example.myproject.presentation.navigation.AppNavigator
import com.example.myproject.presentation.util.AvatarUtils
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.imageview.ShapeableImageView
import com.google.android.material.shape.ShapeAppearanceModel
import java.io.File

class ProfileFragment : Fragment(R.layout.fragment_profile) {

    private lateinit var authPreferences: AuthPreferences
    private lateinit var ivProfileAvatar: ShapeableImageView
    private lateinit var tvProfileName: TextView
    private lateinit var tvEmailValue: TextView
    private lateinit var tvPasswordValue: TextView
    private lateinit var tvGenderValue: TextView
    private lateinit var tvGoogleValue: TextView
    private var cameraUri: Uri? = null
    private var isBusy = false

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
        cameraUri = savedInstanceState?.let {
            BundleCompat.getParcelable(it, KEY_CAMERA_URI, Uri::class.java)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putParcelable(KEY_CAMERA_URI, cameraUri)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppNavigator.applySystemBarInsets(view.findViewById(R.id.root))

        authPreferences = AuthPreferences(requireContext())
        ivProfileAvatar = view.findViewById(R.id.ivProfileAvatar)
        tvProfileName = view.findViewById(R.id.tvProfileName)
        tvEmailValue = view.findViewById(R.id.tvEmailValue)
        tvPasswordValue = view.findViewById(R.id.tvPasswordValue)
        tvGenderValue = view.findViewById(R.id.tvGenderValue)
        tvGoogleValue = view.findViewById(R.id.tvGoogleValue)

        ivProfileAvatar.shapeAppearanceModel = ShapeAppearanceModel.builder()
            .setAllCornerSizes(ShapeAppearanceModel.PILL)
            .build()

        view.findViewById<View>(R.id.btnBack).setOnClickListener {
            findNavController().popBackStack()
        }
        view.findViewById<View>(R.id.ivAvatarPlus).setOnClickListener { showPhotoSourceDialog() }
        ivProfileAvatar.setOnClickListener { showPhotoSourceDialog() }

        tvPasswordValue.setOnClickListener {
            android.widget.Toast.makeText(
                requireContext(),
                R.string.change_password,
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }

        view.findViewById<View>(R.id.tvLogout).setOnClickListener {
            if (isBusy) return@setOnClickListener
            isBusy = true

            viewLifecycleOwner.lifecycleScope.launch {
                try {
                    UserRepository.signOut(requireContext())
                    AppNavigator.openLoginClearingStack(requireActivity())
                } catch (e: CancellationException) {
                    throw e
                } catch (_: Exception) {
                    Toast.makeText(requireContext(), "Не удалось выйти. Повторите попытку.", Toast.LENGTH_SHORT).show()
                } finally {
                    isBusy = false
                }
            }
        }

        renderProfile()
    }

    override fun onResume() {
        super.onResume()
        if (::authPreferences.isInitialized) renderProfile()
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
        if (isBusy) return

        val options = arrayOf(
            getString(R.string.photo_source_gallery),
            getString(R.string.photo_source_camera)
        )
        MaterialAlertDialogBuilder(requireContext())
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
        val dir = File(requireContext().cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "photo_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            requireContext(),
            "${requireContext().packageName}.fileprovider",
            file
        )
        cameraUri = uri
        takePicture.launch(uri)
    }

    private fun applyNewAvatar(uri: Uri) {
        if (isBusy || view == null) return
        isBusy = true

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                UserRepository.updateAvatar(requireContext().applicationContext, uri)
                renderProfile()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                Toast.makeText(requireContext(), "Не удалось сохранить аватар", Toast.LENGTH_SHORT).show()
            } finally {
                isBusy = false
            }
        }
    }

    companion object {
        private const val KEY_CAMERA_URI = "key_camera_uri"
    }
}
