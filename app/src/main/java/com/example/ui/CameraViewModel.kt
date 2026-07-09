package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.net.Uri
import android.os.Environment
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.SelfiePhoto
import com.example.data.SelfieRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraViewModel(private val repository: SelfieRepository) : ViewModel() {

    // Filter Selection
    private val _selectedFilter = MutableStateFlow(SelfieFilter.ORIGINAL)
    val selectedFilter: StateFlow<SelfieFilter> = _selectedFilter.asStateFlow()

    // Beauty Levels
    private val _skinSmoothLevel = MutableStateFlow(50)
    val skinSmoothLevel: StateFlow<Int> = _skinSmoothLevel.asStateFlow()

    private val _eyeEnlargeLevel = MutableStateFlow(30)
    val eyeEnlargeLevel: StateFlow<Int> = _eyeEnlargeLevel.asStateFlow()

    private val _faceThinLevel = MutableStateFlow(40)
    val faceThinLevel: StateFlow<Int> = _faceThinLevel.asStateFlow()

    // Soft Light Fill settings
    private val _fillLightMode = MutableStateFlow(FillLightMode.OFF)
    val fillLightMode: StateFlow<FillLightMode> = _fillLightMode.asStateFlow()

    private val _fillLightBrightness = MutableStateFlow(0.8f)
    val fillLightBrightness: StateFlow<Float> = _fillLightBrightness.asStateFlow()

    // Camera Mode (Real vs Simulator)
    private val _isSimulatorMode = MutableStateFlow(false)
    val isSimulatorMode: StateFlow<Boolean> = _isSimulatorMode.asStateFlow()

    // Captured / Review Photo
    private val _capturedPhoto = MutableStateFlow<SelfiePhoto?>(null)
    val capturedPhoto: StateFlow<SelfiePhoto?> = _capturedPhoto.asStateFlow()

    // Share Dialog State
    private val _showShareSheet = MutableStateFlow(false)
    val showShareSheet: StateFlow<Boolean> = _showShareSheet.asStateFlow()

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    // Get all photos reactive list from Room
    val takenPhotos: StateFlow<List<SelfiePhoto>> = repository.allPhotos
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectFilter(filter: SelfieFilter) {
        _selectedFilter.value = filter
    }

    fun setSkinSmoothLevel(level: Int) {
        _skinSmoothLevel.value = level
    }

    fun setEyeEnlargeLevel(level: Int) {
        _eyeEnlargeLevel.value = level
    }

    fun setFaceThinLevel(level: Int) {
        _faceThinLevel.value = level
    }

    fun setFillLightMode(mode: FillLightMode) {
        _fillLightMode.value = mode
    }

    fun setFillLightBrightness(brightness: Float) {
        _fillLightBrightness.value = brightness
    }

    fun setSimulatorMode(isSim: Boolean) {
        _isSimulatorMode.value = isSim
    }

    fun setReviewPhoto(photo: SelfiePhoto?) {
        _capturedPhoto.value = photo
    }

    fun setShowShareSheet(show: Boolean) {
        _showShareSheet.value = show
    }

    fun setIsSaving(saving: Boolean) {
        _isSaving.value = saving
    }

    // Save a photo taken in the app
    fun saveCapturedSelfie(context: Context, realPhotoFile: File? = null, simulatedBitmap: Bitmap? = null) {
        viewModelScope.launch {
            _isSaving.value = true
            try {
                // Ensure unique file name
                val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss_SSS", Locale.getDefault()).format(Date())
                val fileName = "SOMI_SELFIE_$timeStamp.jpg"
                
                // Get output directory
                val mediaDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
                val photoFile = File(mediaDir, fileName)

                val decodedBitmap = if (realPhotoFile != null) {
                    try {
                        val rawBitmap = android.graphics.BitmapFactory.decodeFile(realPhotoFile.absolutePath)
                        if (rawBitmap != null) {
                            val exifInterface = android.media.ExifInterface(realPhotoFile.absolutePath)
                            val orientation = exifInterface.getAttributeInt(
                                android.media.ExifInterface.TAG_ORIENTATION,
                                android.media.ExifInterface.ORIENTATION_NORMAL
                            )
                            val rotationDegrees = when (orientation) {
                                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90
                                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180
                                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270
                                else -> 0
                            }

                            val matrix = android.graphics.Matrix()
                            if (rotationDegrees != 0) {
                                matrix.postRotate(rotationDegrees.toFloat())
                            }
                            // Mirror horizontally so it matches front camera preview experience
                            matrix.postScale(-1f, 1f)

                            val rotated = Bitmap.createBitmap(
                                rawBitmap, 0, 0, rawBitmap.width, rawBitmap.height, matrix, true
                            )
                            if (rotated != rawBitmap) {
                                rawBitmap.recycle()
                            }
                            rotated
                        } else {
                            null
                        }
                    } catch (e: Exception) {
                        e.printStackTrace()
                        null
                    }
                } else {
                    null
                }

                val finalBitmap = if (decodedBitmap != null) {
                    val width = decodedBitmap.width
                    val height = decodedBitmap.height
                    val mutableBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(mutableBitmap)
                    val paint = Paint().apply { isAntiAlias = true }

                    // 1. Draw base captured image
                    canvas.drawBitmap(decodedBitmap, 0f, 0f, paint)

                    // 2. Apply Soft Light Fill overlay
                    val fillMode = _fillLightMode.value
                    if (fillMode != FillLightMode.OFF) {
                        val fillPaint = Paint().apply {
                            isAntiAlias = true
                            color = android.graphics.Color.parseColor(fillMode.colorHex)
                            alpha = (_fillLightBrightness.value * 50).toInt().coerceIn(0, 80)
                            style = Paint.Style.FILL
                        }
                        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fillPaint)
                    }

                    // 3. Apply selected Color Filter
                    val currentFilter = _selectedFilter.value
                    if (currentFilter != SelfieFilter.ORIGINAL) {
                        val filterPaint = Paint().apply {
                            isAntiAlias = true
                            colorFilter = android.graphics.ColorMatrixColorFilter(currentFilter.colorMatrix)
                        }
                        val copy = mutableBitmap.copy(Bitmap.Config.ARGB_8888, true)
                        canvas.drawBitmap(copy, 0f, 0f, filterPaint)
                    }

                    decodedBitmap.recycle()
                    mutableBitmap
                } else if (simulatedBitmap != null) {
                    simulatedBitmap
                } else {
                    // Create a simulated high-fidelity selfie bitmap if no camera capture bitmap provided
                    createSimulatedSelfieBitmap()
                }

                // Compress and write to file
                FileOutputStream(photoFile).use { out ->
                    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 95, out)
                }

                // Clean up the temporary cache file if we used one
                if (realPhotoFile != null && realPhotoFile.exists()) {
                    realPhotoFile.delete()
                }

                // Save record to database
                val newSelfie = SelfiePhoto(
                    filePath = photoFile.absolutePath,
                    filterName = _selectedFilter.value.displayName,
                    beautyLevelSmooth = _skinSmoothLevel.value,
                    beautyLevelEnlarge = _eyeEnlargeLevel.value,
                    beautyLevelThin = _faceThinLevel.value
                )
                repository.insert(newSelfie)
                
                // Set captured photo for instant review
                _capturedPhoto.value = newSelfie
            } catch (e: Exception) {
                e.printStackTrace()
            } finally {
                _isSaving.value = false
            }
        }
    }

    fun deleteSelfie(photo: SelfiePhoto) {
        viewModelScope.launch {
            try {
                // Delete actual physical file
                val file = File(photo.filePath)
                if (file.exists()) {
                    file.delete()
                }
                // Delete database record
                repository.deleteById(photo.id)
                // If it was being reviewed, close the review overlay
                if (_capturedPhoto.value?.id == photo.id) {
                    _capturedPhoto.value = null
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    // Generate a beautiful, high-quality, simulated selfie bitmap matching the user's selected parameters
    private fun createSimulatedSelfieBitmap(): Bitmap {
        val width = 1080
        val height = 1440
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        
        // 1. Draw Korean Pink-Grey Gradient Background
        val bgPaint = Paint().apply { isAntiAlias = true }
        canvas.drawColor(android.graphics.Color.parseColor("#FFF5F6")) // soft base pink
        
        // Diagonal gradient overlay
        val gradPaint = Paint().apply {
            isAntiAlias = true
            shader = android.graphics.LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                android.graphics.Color.parseColor("#FFE8EC"),
                android.graphics.Color.parseColor("#D4D4D8"),
                android.graphics.Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), gradPaint)

        // 2. Draw Simulated Portrait (Stylized Face Structure)
        val centerX = width / 2f
        val centerY = height / 2f
        
        // Head shape affected by faceThinLevel
        val chinWidthAdjustment = (_faceThinLevel.value * 2.2f)
        val headWidth = 380f
        val headHeight = 520f
        
        // Draw head base
        val headPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#FFF0EB") // porcelain skin tone
        }
        
        // Apply smooth shading on skin proportional to skinSmoothLevel
        val smoothOpacity = 255 - (_skinSmoothLevel.value * 1.5).toInt().coerceIn(0, 150)
        
        // Main face structure
        val facePath = android.graphics.Path().apply {
            moveTo(centerX - headWidth/2, centerY - headHeight/2)
            cubicTo(
                centerX - headWidth/2, centerY - headHeight/4,
                centerX - headWidth/2 + chinWidthAdjustment, centerY + headHeight/2,
                centerX, centerY + headHeight/2 + 30f // chin
            )
            cubicTo(
                centerX + headWidth/2 - chinWidthAdjustment, centerY + headHeight/2,
                centerX + headWidth/2, centerY - headHeight/4,
                centerX + headWidth/2, centerY - headHeight/2
            )
            close()
        }
        canvas.drawPath(facePath, headPaint)

        // Hair Base (Elegant Korean style dark charcoal hair)
        val hairPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#2C2C30")
        }
        canvas.drawCircle(centerX, centerY - 240f, 260f, hairPaint)
        canvas.drawRect(centerX - 190f, centerY - 240f, centerX + 190f, centerY + 180f, hairPaint)
        
        // Skin details: rosy cheeks (blush gets smoother and softer with skinSmoothLevel)
        val blushRadius = 80f
        val blushPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#FFFFB3C1")
            alpha = (60 + (_skinSmoothLevel.value * 0.4)).toInt().coerceIn(0, 150)
            style = Paint.Style.FILL
            maskFilter = android.graphics.BlurMaskFilter(40f, android.graphics.BlurMaskFilter.Blur.NORMAL)
        }
        canvas.drawCircle(centerX - 130f, centerY + 80f, blushRadius, blushPaint)
        canvas.drawCircle(centerX + 130f, centerY + 80f, blushRadius, blushPaint)

        // Eyes: size scaled by eyeEnlargeLevel
        val baseEyeRadius = 35f
        val eyeScale = 1.0f + (_eyeEnlargeLevel.value / 100f) * 0.4f
        val eyeRadius = baseEyeRadius * eyeScale
        
        val eyePaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#1C1B1F")
        }
        val eyeHighlightPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.WHITE
        }
        
        // Draw left eye
        canvas.drawCircle(centerX - 110f, centerY, eyeRadius, eyePaint)
        canvas.drawCircle(centerX - 118f, centerY - 8f, eyeRadius * 0.35f, eyeHighlightPaint) // gloss reflection
        
        // Draw right eye
        canvas.drawCircle(centerX + 110f, centerY, eyeRadius, eyePaint)
        canvas.drawCircle(centerX + 102f, centerY - 8f, eyeRadius * 0.35f, eyeHighlightPaint)

        // Beautiful soft-pink lips
        val lipPaint = Paint().apply {
            isAntiAlias = true
            color = android.graphics.Color.parseColor("#FFF95B7E") // cherry tint
        }
        val lipPath = android.graphics.Path().apply {
            moveTo(centerX - 60f, centerY + 200f)
            quadTo(centerX - 20f, centerY + 180f, centerX, centerY + 195f)
            quadTo(centerX + 20f, centerY + 180f, centerX + 60f, centerY + 200f)
            quadTo(centerX, centerY + 250f, centerX - 60f, centerY + 200f)
            close()
        }
        canvas.drawPath(lipPath, lipPaint)

        // 3. Apply Soft Light Fill overlay
        val fillMode = _fillLightMode.value
        if (fillMode != FillLightMode.OFF) {
            val fillPaint = Paint().apply {
                isAntiAlias = true
                color = android.graphics.Color.parseColor(fillMode.colorHex)
                alpha = (_fillLightBrightness.value * 50).toInt().coerceIn(0, 80)
                style = Paint.Style.FILL
            }
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), fillPaint)
        }

        // 4. Apply selected Color Filter
        val currentFilter = _selectedFilter.value
        if (currentFilter != SelfieFilter.ORIGINAL) {
            // Apply filter colors to entire canvas bitmap
            val filterPaint = Paint().apply {
                isAntiAlias = true
                colorFilter = android.graphics.ColorMatrixColorFilter(currentFilter.colorMatrix)
            }
            // Draw self on self with filter
            val copy = bitmap.copy(Bitmap.Config.ARGB_8888, true)
            canvas.drawBitmap(copy, 0f, 0f, filterPaint)
        }

        return bitmap
    }
}

class CameraViewModelFactory(private val repository: SelfieRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CameraViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CameraViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
