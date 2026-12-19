package com.example.gosummit.feature.admin.ui

import com.example.gosummit.core.common.GoSummitDialog
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

enum class CropAspectRatio(val label: String, val ratio: Float) {
    LANDSCAPE_16_9("16:9 Cover", 16f / 9f),
    STANDARD_4_3("4:3 Foto", 4f / 3f),
    SQUARE_1_1("1:1 Persegi", 1f)
}

@Composable
fun ImageCropperDialog(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onCropSuccess: (ByteArray) -> Unit,
    onUploadOriginal: () -> Unit
) {
    val context = LocalContext.current

    var originalBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingBitmap by remember { mutableStateOf(true) }
    var loadErrorMessage by remember { mutableStateOf<String?>(null) }

    // Asynchronous memory-safe decoding with sub-sampling (avoids OutOfMemoryError on 10MB+ images)
    LaunchedEffect(imageUri) {
        isLoadingBitmap = true
        loadErrorMessage = null
        val decoded = decodeSampledBitmapSafe(context, imageUri, maxDimension = 1920)
        if (decoded != null) {
            originalBitmap = decoded
            isLoadingBitmap = false
        } else {
            loadErrorMessage = "Gagal memproses gambar. Ukuran terlalu besar atau format tidak didukung."
            isLoadingBitmap = false
        }
    }

    var selectedRatio by remember { mutableStateOf(CropAspectRatio.LANDSCAPE_16_9) }
    var rotationDegrees by remember { mutableIntStateOf(0) }
    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    GoSummitDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.96f)
                .fillMaxHeight(0.92f)
                .clip(RoundedCornerShape(20.dp)),
            color = Color(0xFF0F172A),
            tonalElevation = 6.dp
        ) {
            if (isLoadingBitmap) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        CircularProgressIndicator(color = Color(0xFF38BDF8))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Mengoptimalkan foto resolusi tinggi...",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Menyesuaikan alokasi memori agar tidak memberatkan ponsel",
                            color = Color(0xFF94A3B8),
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else if (originalBitmap == null || loadErrorMessage != null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = Color(0xFFF87171),
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = loadErrorMessage ?: "Gagal memuat foto",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = onDismiss,
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF94A3B8))
                            ) {
                                Text("Batal")
                            }
                            Button(
                                onClick = onUploadOriginal,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7))
                            ) {
                                Text("Coba Unggah Langsung")
                            }
                        }
                    }
                }
            } else {
                val currentBmp = originalBitmap!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp)
                ) {
                    // Header Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF1E293B)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Crop,
                                    contentDescription = null,
                                    tint = Color(0xFF38BDF8),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Sesuaikan & Potong Foto",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp
                                )
                                Text(
                                    text = "Geser dan perbesar untuk komposisi terbaik",
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Tutup",
                                tint = Color(0xFF94A3B8)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Aspect Ratio Selector
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CropAspectRatio.values().forEach { aspect ->
                            val isSelected = selectedRatio == aspect
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedRatio = aspect
                                    panOffset = Offset.Zero
                                    zoomScale = 1f
                                },
                                label = {
                                    Text(
                                        text = aspect.label,
                                        fontSize = 11.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFF0284C7),
                                    selectedLabelColor = Color.White,
                                    containerColor = Color(0xFF1E293B),
                                    labelColor = Color(0xFF94A3B8)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = Color(0xFF334155),
                                    selectedBorderColor = Color(0xFF38BDF8)
                                )
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Crop Viewport Container
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFF020617))
                            .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // The Interactive Crop Frame Box
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.92f)
                                .aspectRatio(selectedRatio.ratio)
                                .clip(RoundedCornerShape(8.dp))
                                .border(2.dp, Color(0xFF38BDF8), RoundedCornerShape(8.dp))
                                .clipToBounds()
                                .pointerInput(selectedRatio, rotationDegrees) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        zoomScale = (zoomScale * zoom).coerceIn(1f, 3.5f)
                                        panOffset = Offset(
                                            x = panOffset.x + pan.x,
                                            y = panOffset.y + pan.y
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            // Render Image with Scale, Translation, & Rotation
                            androidx.compose.foundation.Image(
                                bitmap = currentBmp.asImageBitmap(),
                                contentDescription = "Pratinjau Foto",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = zoomScale
                                        scaleY = zoomScale
                                        translationX = panOffset.x
                                        translationY = panOffset.y
                                        rotationZ = rotationDegrees.toFloat()
                                    }
                            )

                            // Rule of thirds grid lines
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val w = size.width
                                val h = size.height

                                drawLine(
                                    color = Color.White.copy(alpha = 0.35f),
                                    start = Offset(w / 3f, 0f),
                                    end = Offset(w / 3f, h),
                                    strokeWidth = 1.dp.toPx()
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.35f),
                                    start = Offset(2 * w / 3f, 0f),
                                    end = Offset(2 * w / 3f, h),
                                    strokeWidth = 1.dp.toPx()
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.35f),
                                    start = Offset(0f, h / 3f),
                                    end = Offset(w, h / 3f),
                                    strokeWidth = 1.dp.toPx()
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.35f),
                                    start = Offset(0f, 2 * h / 3f),
                                    end = Offset(w, 2 * h / 3f),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }
                        }

                        // Floating Rotate Action
                        IconButton(
                            onClick = {
                                rotationDegrees = (rotationDegrees + 90) % 360
                            },
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B).copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                contentDescription = "Putar 90 Derajat",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Floating Reset Action
                        IconButton(
                            onClick = {
                                zoomScale = 1f
                                panOffset = Offset.Zero
                                rotationDegrees = 0
                            },
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(12.dp)
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFF1E293B).copy(alpha = 0.85f))
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset Posisi",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Zoom slider row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                        Slider(
                            value = zoomScale,
                            onValueChange = { zoomScale = it },
                            valueRange = 1f..3.5f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 8.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF38BDF8),
                                activeTrackColor = Color(0xFF0284C7),
                                inactiveTrackColor = Color(0xFF334155)
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = null,
                            tint = Color(0xFF94A3B8),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Action Buttons Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onUploadOriginal,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = Color(0xFF94A3B8)
                            ),
                            border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF334155))
                        ) {
                            Text("Unggah Asli", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }

                        Button(
                            onClick = {
                                val croppedBytes = executeCropBitmapSafe(
                                    source = currentBmp,
                                    targetRatio = selectedRatio.ratio,
                                    rotation = rotationDegrees,
                                    zoom = zoomScale,
                                    panOffset = panOffset
                                )
                                if (croppedBytes != null) {
                                    onCropSuccess(croppedBytes)
                                } else {
                                    onUploadOriginal()
                                }
                            },
                            modifier = Modifier.weight(1.3f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF0284C7)
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Crop,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Potong & Simpan", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

/**
 * Memory-safe bitmap decoding using sub-sampling and EXIF orientation handling.
 * Avoids OutOfMemoryError on 10MB+ images by downsampling before allocating full memory.
 */
suspend fun decodeSampledBitmapSafe(
    context: Context,
    uri: Uri,
    maxDimension: Int = 1920
): Bitmap? = withContext(Dispatchers.IO) {
    try {
        // Step 1: Decode image dimensions without loading pixel data into RAM
        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, boundsOptions)
        }

        val outW = boundsOptions.outWidth
        val outH = boundsOptions.outHeight
        if (outW <= 0 || outH <= 0) return@withContext null

        // Step 2: Calculate inSampleSize (powers of 2)
        var sampleSize = 1
        val maxSide = maxOf(outW, outH)
        while (maxSide / sampleSize > maxDimension) {
            sampleSize *= 2
        }

        // Step 3: Decode bitmap using calculated sample size
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val decoded = context.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOptions)
        } ?: return@withContext null

        // Step 4: Handle camera EXIF rotation (many camera photos are rotated 90 degrees)
        val orientation = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
            } ?: ExifInterface.ORIENTATION_NORMAL
        } catch (_: Throwable) {
            ExifInterface.ORIENTATION_NORMAL
        }

        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        }

        if (!matrix.isIdentity) {
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
        } else {
            decoded
        }
    } catch (_: Throwable) {
        // Gracefully catches both Exception and OutOfMemoryError without crashing!
        null
    }
}

/**
 * Computes and extracts the cropped sub-bitmap according to the selected aspect ratio,
 * rotation, zoom factor, and pan offset. Scales down to max 1280px and outputs JPEG bytes.
 */
private fun executeCropBitmapSafe(
    source: Bitmap,
    targetRatio: Float,
    rotation: Int,
    zoom: Float,
    panOffset: Offset
): ByteArray? {
    return try {
        // Step 1: Handle rotation
        val rotatedBitmap = if (rotation % 360 != 0) {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
        } else {
            source
        }

        val rw = rotatedBitmap.width.toFloat()
        val rh = rotatedBitmap.height.toFloat()

        // Step 2: Determine base crop bounds fitting targetRatio
        val baseCropWidth: Float
        val baseCropHeight: Float

        if (rw / rh > targetRatio) {
            baseCropHeight = rh
            baseCropWidth = rh * targetRatio
        } else {
            baseCropWidth = rw
            baseCropHeight = rw / targetRatio
        }

        // Step 3: Apply zoom (higher zoom = smaller crop window in the original image)
        val finalCropW = (baseCropWidth / zoom).coerceIn(10f, rw)
        val finalCropH = (baseCropHeight / zoom).coerceIn(10f, rh)

        // Step 4: Apply pan offset
        val panSensitivity = (baseCropWidth / 400f) / zoom
        val centerX = (rw / 2f) - (panOffset.x * panSensitivity)
        val centerY = (rh / 2f) - (panOffset.y * panSensitivity)

        val cropX = (centerX - finalCropW / 2f).toInt().coerceIn(0, (rw - finalCropW).toInt().coerceAtLeast(0))
        val cropY = (centerY - finalCropH / 2f).toInt().coerceIn(0, (rh - finalCropH).toInt().coerceAtLeast(0))

        val cropWInt = finalCropW.toInt().coerceIn(1, (rotatedBitmap.width - cropX))
        val cropHInt = finalCropH.toInt().coerceIn(1, (rotatedBitmap.height - cropY))

        val cropped = Bitmap.createBitmap(rotatedBitmap, cropX, cropY, cropWInt, cropHInt)

        // Step 5: Downscale if image is larger than 1280px for performance & bandwidth efficiency
        val maxDim = maxOf(cropped.width, cropped.height)
        val finalBitmap = if (maxDim > 1280) {
            val scaleFactor = 1280f / maxDim
            Bitmap.createScaledBitmap(
                cropped,
                (cropped.width * scaleFactor).toInt().coerceAtLeast(1),
                (cropped.height * scaleFactor).toInt().coerceAtLeast(1),
                true
            )
        } else {
            cropped
        }

        val outputStream = ByteArrayOutputStream()
        finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, outputStream)
        outputStream.toByteArray()
    } catch (_: Throwable) {
        null
    }
}
