package com.example.myproject.presentation.car

import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.navGraphViewModels
import androidx.navigation.navOptions
import androidx.navigation.fragment.findNavController
import com.example.myproject.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.combine
import java.io.File

class AddCarPhotosFragment : Fragment(R.layout.fragment_add_car_photos) {

    private val viewModel: AddCarViewModel by navGraphViewModels(R.id.nav_add_car)

    private val pickPhotos = registerForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(AddCarViewModel.MAX_PHOTOS)
    ) { uris ->
        viewModel.addPhotos(requireContext(), uris)
    }

    private val pickPhoto = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.addPhotos(requireContext(), listOf(uri))
    }

    private val takePhoto = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val file = viewModel.pendingCameraPath?.let { File(it) }
        viewModel.pendingCameraPath = null

        if (file != null) {
            if (success) {
                viewModel.addPhotos(requireContext(), listOf(Uri.fromFile(file)), file)
            } else {
                file.delete()
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<TextView>(R.id.tvHostTitle).setText(R.string.host_photos_title)
        view.findViewById<View>(R.id.btnHostBack).setOnClickListener {
            goBack()
        }

        val slots = listOf(R.id.ivCarPhoto0, R.id.ivCarPhoto1, R.id.ivCarPhoto2,
            R.id.ivCarPhoto3, R.id.ivCarPhoto4).map { view.findViewById<ImageView>(it) }
        val removeButtons = listOf(R.id.btnRemovePhoto0, R.id.btnRemovePhoto1, R.id.btnRemovePhoto2,
            R.id.btnRemovePhoto3, R.id.btnRemovePhoto4).map { view.findViewById<View>(it) }
        val next = view.findViewById<View>(R.id.btnCarPhotosNext)
        val progress = view.findViewById<View>(R.id.carSubmissionProgress)
        val back = view.findViewById<View>(R.id.btnHostBack)
        val blockBack = object : OnBackPressedCallback(viewModel.submitting.value) {
            override fun handleOnBackPressed() { goBack() }
        }
        requireActivity().onBackPressedDispatcher.addCallback(viewLifecycleOwner, blockBack)
        next.setOnClickListener { viewModel.submit() }

        slots.forEachIndexed { index, slot ->
            slot.setOnClickListener {
                if (index >= viewModel.photos.value.size && !viewModel.loadingPhotos.value && !viewModel.submitting.value && !viewModel.awaitingFinalization.value) {
                    showPhotoSource()
                }
            }
            removeButtons[index].setOnClickListener { viewModel.removePhoto(index) }
        }

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    combine(viewModel.photos, viewModel.loadingPhotos, viewModel.submitting, viewModel.awaitingFinalization) { photos, loading, submitting, awaiting ->
                        photos to Triple(loading, submitting, awaiting)
                    }.collect { (photos, flags) ->
                        val (loading, submitting, awaiting) = flags
                        val busy = loading || submitting
                        progress.isVisible = submitting
                        back.isEnabled = !submitting
                        blockBack.isEnabled = submitting || awaiting
                        slots.forEachIndexed { index, slot ->
                            val path = photos.getOrNull(index)
                            if (slot.tag != path || path == null) {
                                slot.tag = path
                                if (path == null) {
                                    slot.scaleType = ImageView.ScaleType.CENTER
                                    slot.setImageResource(R.drawable.ic_car_photo_add)
                                    slot.contentDescription = getString(R.string.host_photo_slot)
                                } else {
                                    slot.scaleType = ImageView.ScaleType.CENTER_CROP
                                    val options = BitmapFactory.Options().apply { inSampleSize = 2 }
                                    slot.setImageBitmap(BitmapFactory.decodeFile(path, options))
                                    slot.contentDescription = getString(R.string.host_photo_number, index + 1)
                                }
                            }
                            slot.isClickable = path == null && !busy && !awaiting
                            removeButtons[index].isVisible = path != null
                            removeButtons[index].isEnabled = !busy && !awaiting
                        }
                        next.isEnabled = photos.isNotEmpty() && !busy
                    }
                }

                launch {
                    viewModel.submitted.collect { submitted ->
                        if (submitted && findNavController().currentDestination?.id == R.id.nav_add_car_photos) {
                            findNavController().navigate(R.id.nav_add_car_success, null, navOptions {
                                popUpTo(R.id.nav_home) { inclusive = false }
                            })
                        }
                    }
                }

                launch {
                    viewModel.submissionErrors.collect {
                        toast(getString(R.string.host_submission_error))
                    }
                }

                launch {
                    viewModel.photoResults.collect { result ->
                        if (result.failed > 0) {
                            toast(getString(R.string.host_photo_error))
                        }
                        if (result.selected > result.added + result.failed) {
                            toast(getString(R.string.host_photo_limit, result.added, result.selected))
                        }
                        if (result.fromCamera && result.added > 0 && viewModel.remainingPhotos > 0) {
                            MaterialAlertDialogBuilder(requireContext())
                                .setMessage(R.string.host_photo_another)
                                .setPositiveButton(R.string.host_photo_camera) { _, _ -> launchCamera() }
                                .setNegativeButton(android.R.string.cancel, null)
                                .show()
                        }
                    }
                }
            }
        }
    }

    private fun goBack() {
        if (viewModel.submitting.value) return

        if (viewModel.awaitingFinalization.value) {
            MaterialAlertDialogBuilder(requireContext())
                .setMessage(R.string.host_submission_leave)
                .setPositiveButton(R.string.host_submission_exit) { _, _ ->
                    findNavController().popBackStack(R.id.nav_settings, false)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        } else {
            findNavController().popBackStack()
        }
    }

    private fun showPhotoSource() {
        if (viewModel.remainingPhotos == 0) return

        MaterialAlertDialogBuilder(requireContext())
            .setItems(arrayOf(getString(R.string.host_photo_gallery), getString(R.string.host_photo_camera))) { _, index ->
                if (index == 0) launchGallery() else launchCamera()
            }
            .show()
    }

    private fun launchGallery() {
        val request = PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        try {
            when (viewModel.remainingPhotos) {
                0 -> return
                1 -> pickPhoto.launch(request)
                else -> pickPhotos.launch(request)
            }
        } catch (e: Exception) {
            toast(getString(R.string.host_photo_error))
        }
    }

    private fun launchCamera() {
        if (viewModel.remainingPhotos == 0) return

        try {
            val directory = File(requireContext().cacheDir, "camera").apply { mkdirs() }
            val file = File.createTempFile("car_", ".jpg", directory)
            viewModel.pendingCameraPath = file.absolutePath
            val uri = FileProvider.getUriForFile(requireContext(), "${requireContext().packageName}.fileprovider", file)
            takePhoto.launch(uri)
        } catch (e: Exception) {
            viewModel.pendingCameraPath?.let { File(it).delete() }
            viewModel.pendingCameraPath = null
            toast(getString(R.string.host_photo_error))
        }
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
