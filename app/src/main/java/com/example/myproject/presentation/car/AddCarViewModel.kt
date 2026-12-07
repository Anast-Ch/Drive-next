package com.example.myproject.presentation.car

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myproject.data.local.CarPhotoStorage
import com.example.myproject.data.repository.CarSubmissionRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow
import java.io.File
import com.example.myproject.data.model.CarDraft
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AddCarViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {

    private val _draft = MutableStateFlow(
        CarDraft(
            address = savedStateHandle.get<String>("address").orEmpty(),
            year = savedStateHandle.get<String>("year").orEmpty(),
            brand = savedStateHandle.get<String>("brand").orEmpty(),
            model = savedStateHandle.get<String>("model").orEmpty(),
            transmission = savedStateHandle.get<String>("transmission").orEmpty(),
            mileage = savedStateHandle.get<String>("mileage").orEmpty(),
            description = savedStateHandle.get<String>("description").orEmpty()
        )
    )
    val draft = _draft.asStateFlow()

    fun setAddress(address: String) {
        _draft.value = _draft.value.copy(address = address)
        savedStateHandle["address"] = address
    }

    fun setInfo(
        year: String,
        brand: String,
        model: String,
        transmission: String,
        mileage: String,
        description: String
    ) {
        _draft.value = _draft.value.copy(
            year = year,
            brand = brand,
            model = model,
            transmission = transmission,
            mileage = mileage,
            description = description
        )

        savedStateHandle["year"] = year
        savedStateHandle["brand"] = brand
        savedStateHandle["model"] = model
        savedStateHandle["transmission"] = transmission
        savedStateHandle["mileage"] = mileage
        savedStateHandle["description"] = description
    }

    private val _photos = MutableStateFlow(
        savedStateHandle.get<ArrayList<String>>("photos").orEmpty().filter { File(it).isFile }
    )
    val photos = _photos.asStateFlow()

    private val _loadingPhotos = MutableStateFlow(false)
    val loadingPhotos = _loadingPhotos.asStateFlow()

    private val submissionRepository = CarSubmissionRepository()
    private val _submitting = MutableStateFlow(false)
    val submitting = _submitting.asStateFlow()

    private val _awaitingFinalization = MutableStateFlow(false)
    val awaitingFinalization = _awaitingFinalization.asStateFlow()

    private val _submitted = MutableStateFlow(false)
    val submitted = _submitted.asStateFlow()

    private val _submissionErrors = Channel<Unit>(Channel.BUFFERED)
    val submissionErrors = _submissionErrors.receiveAsFlow()

    fun submit() {
        if (_submitting.value || _submitted.value || _loadingPhotos.value) return

        val car = _draft.value
        val paths = _photos.value.toList()
        if (!car.isAddressValid || !car.isInfoValid || paths.isEmpty()) return

        _submitting.value = true
        viewModelScope.launch {
            try {
                submissionRepository.submit(car, paths)
                _submitted.value = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("CarSubmission", "Ошибка сохранения автомобиля", e)
                _submissionErrors.send(Unit)
            } finally {
                _awaitingFinalization.value = submissionRepository.awaitingFinalization
                _submitting.value = false
            }
        }
    }

    private val _photoResults = Channel<PhotoResult>(Channel.BUFFERED)
    val photoResults = _photoResults.receiveAsFlow()

    data class PhotoResult(val selected: Int, val added: Int, val failed: Int, val fromCamera: Boolean)

    val remainingPhotos: Int
        get() = MAX_PHOTOS - _photos.value.size

    var pendingCameraPath: String?
        get() = savedStateHandle["pendingCameraPath"]
        set(value) { savedStateHandle["pendingCameraPath"] = value }

    fun addPhotos(context: Context, uris: List<Uri>, cameraFile: File? = null) {
        if (_awaitingFinalization.value || _submitting.value || _loadingPhotos.value || uris.isEmpty() || remainingPhotos == 0) {
            cameraFile?.delete()
            return
        }

        val selected = uris.take(remainingPhotos)
        val appContext = context.applicationContext
        _loadingPhotos.value = true

        viewModelScope.launch {
            var added = 0
            var failed = 0

            try {
                for (uri in selected) {
                    val path = try {
                        withContext(Dispatchers.IO) { CarPhotoStorage.copyPhoto(appContext, uri) }
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        failed++
                        continue
                    }

                    updatePhotos(_photos.value + path)
                    added++
                }
            } finally {
                cameraFile?.delete()
                _loadingPhotos.value = false
            }

            _photoResults.send(PhotoResult(uris.size, added, failed, cameraFile != null))
        }
    }

    fun removePhoto(position: Int) {
        if (_awaitingFinalization.value || _submitting.value || _loadingPhotos.value) return
        val path = _photos.value.getOrNull(position) ?: return

        updatePhotos(_photos.value.filterIndexed { index, _ -> index != position })
        File(path).delete()
    }

    private fun updatePhotos(paths: List<String>) {
        _photos.value = paths
        savedStateHandle["photos"] = ArrayList(paths)
    }

    override fun onCleared() {
        _photos.value.forEach { File(it).delete() }
        pendingCameraPath?.let { File(it).delete() }
        super.onCleared()
    }

    companion object {
        const val MAX_PHOTOS = 5
    }
}
