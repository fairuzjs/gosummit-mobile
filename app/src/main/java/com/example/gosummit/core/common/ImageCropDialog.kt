package com.example.gosummit.core.common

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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.DialogProperties
import com.example.gosummit.ui.theme.AlpineBlueAccent
import com.example.gosummit.ui.theme.AlpineBlueLight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max
import kotlin.math.min

enum class ImageCropMode {
    AVATAR_CIRCLE,
    PROFILE_BANNER
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImageCropDialog(
    imageUri: Uri,
    onCropSuccess: (croppedUri: Uri, compressedBytes: ByteArray) -> Unit,
    onDismiss: () -> Unit,
    cropMode: ImageCropMode = ImageCropMode.AVATAR_CIRCLE
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isBanner = cropMode == ImageCropMode.PROFILE_BANNER

    var sourceBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isLoadingBitmap by remember { mutableStateOf(true) }
    var isProcessingCrop by remember { mutableStateOf(false) }

    var scale by remember { mutableFloatStateOf(1f) }
    var offset by remember { mutableStateOf(Offset.Zero) }
    var rotation by remember { mutableIntStateOf(0) }
    var viewportSizePx by remember { mutableStateOf(IntSize.Zero) }

    // Load and normalize bitmap orientation
    LaunchedEffect(imageUri, cropMode) {
        isLoadingBitmap = true
        scale = 1f
        offset = Offset.Zero
        rotation = 0
        withContext(Dispatchers.IO) {
            try {
                val maxDim = if (isBanner) 1920 else 1200
                val bitmap = loadOptimizedBitmap(context, imageUri, maxDimension = maxDim)
                withContext(Dispatchers.Main) {
                    sourceBitmap = bitmap
                    isLoadingBitmap = false
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    isLoadingBitmap = false
                }
            }
        }
    }

    val displayBitmap = remember(sourceBitmap, rotation) {
        val src = sourceBitmap ?: return@remember null
        if (rotation % 360 == 0) {
            src
        } else {
            val matrix = Matrix().apply { postRotate(rotation.toFloat()) }
            runCatching {
                Bitmap.createBitmap(src, 0, 0, src.width, src.height, matrix, true)
            }.getOrDefault(src)
        }
    }

    // Auto-fit initial scale so the crop aperture is cleanly filled without empty bars
    LaunchedEffect(displayBitmap, viewportSizePx, cropMode) {
        val bmp = displayBitmap ?: return@LaunchedEffect
        if (viewportSizePx.width <= 0 || viewportSizePx.height <= 0) return@LaunchedEffect
        val viewW = viewportSizePx.width.toFloat()
        val viewH = viewportSizePx.height.toFloat()
        val aperture = calculateCropAperture(viewW, viewH, cropMode)
        val baseScale = min(viewW / bmp.width.toFloat(), viewH / bmp.height.toFloat())
        val fitW = bmp.width * baseScale
        val fitH = bmp.height * baseScale
        val coverScale = max(aperture.width / fitW.coerceAtLeast(1f), aperture.height / fitH.coerceAtLeast(1f))
        scale = coverScale.coerceIn(1f, 3.5f)
        offset = Offset.Zero
    }

    GoSummitDialog(
        onDismissRequest = { if (!isProcessingCrop) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
        edgeToEdge = true
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color(0xFF0B132B)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // 1. Top Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        enabled = !isProcessingCrop
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Batal",
                            tint = Color.White
                        )
                    }

                    Text(
                        text = if (isBanner) "Sesuaikan Banner Profil" else "Sesuaikan Foto Profil",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )

                    Row {
                        IconButton(
                            onClick = { rotation = (rotation + 90) % 360 },
                            enabled = !isProcessingCrop && sourceBitmap != null
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.RotateRight,
                                contentDescription = "Putar",
                                tint = Color.White
                            )
                        }
                        IconButton(
                            onClick = {
                                scale = 1f
                                offset = Offset.Zero
                                rotation = 0
                            },
                            enabled = !isProcessingCrop && sourceBitmap != null
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = "Reset",
                                tint = Color.White
                            )
                        }
                    }
                }

                // 2. Interactive Crop Canvas Area
                val viewportModifier = if (isBanner) {
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(1.22f)
                } else {
                    Modifier.size(300.dp)
                }

                Box(
                    modifier = viewportModifier
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black)
                        .onSizeChanged { viewportSizePx = it },
                    contentAlignment = Alignment.Center
                ) {
                    if (isLoadingBitmap) {
                        CircularProgressIndicator(
                            color = AlpineBlueLight,
                            strokeWidth = 3.dp
                        )
                    } else if (displayBitmap != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clipToBounds()
                                .pointerInput(cropMode) {
                                    detectTransformGestures { _, pan, zoom, _ ->
                                        scale = (scale * zoom).coerceIn(1f, 4.5f)
                                        offset = Offset(
                                            x = offset.x + pan.x,
                                            y = offset.y + pan.y
                                        )
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.foundation.Image(
                                bitmap = displayBitmap.asImageBitmap(),
                                contentDescription = if (isBanner) "Banner yang akan dipotong" else "Foto yang akan dipotong",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offset.x
                                        translationY = offset.y
                                    }
                            )
                        }

                        // Aperture Overlay (Circle for Avatar, 2:1 Rounded Rectangle + Fade Hint for Banner)
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val aperture = calculateCropAperture(size.width, size.height, cropMode)

                            val aperturePath = Path().apply {
                                if (isBanner) {
                                    addRoundRect(
                                        RoundRect(
                                            rect = aperture,
                                            cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx())
                                        )
                                    )
                                } else {
                                    addOval(aperture)
                                }
                            }

                            // Dimmed outside area
                            clipPath(aperturePath, clipOp = ClipOp.Difference) {
                                drawRect(color = Color.Black.copy(alpha = 0.68f))
                            }

                            // Inside guides
                            clipPath(aperturePath) {
                                val stepX = aperture.width / 3f
                                val stepY = aperture.height / 3f
                                // Rule-of-thirds vertical lines
                                drawLine(
                                    color = Color.White.copy(alpha = 0.24f),
                                    start = Offset(aperture.left + stepX, aperture.top),
                                    end = Offset(aperture.left + stepX, aperture.bottom),
                                    strokeWidth = 1f
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.24f),
                                    start = Offset(aperture.left + stepX * 2f, aperture.top),
                                    end = Offset(aperture.left + stepX * 2f, aperture.bottom),
                                    strokeWidth = 1f
                                )
                                // Rule-of-thirds horizontal lines
                                drawLine(
                                    color = Color.White.copy(alpha = 0.24f),
                                    start = Offset(aperture.left, aperture.top + stepY),
                                    end = Offset(aperture.right, aperture.top + stepY),
                                    strokeWidth = 1f
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.24f),
                                    start = Offset(aperture.left, aperture.top + stepY * 2f),
                                    end = Offset(aperture.right, aperture.top + stepY * 2f),
                                    strokeWidth = 1f
                                )

                                // Soft bottom fade hint on banner cropper so user knows lower edge melts into bg
                                if (isBanner) {
                                    val fadeTop = aperture.top + aperture.height * 0.58f
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.Transparent,
                                                Color(0xFF080E1E).copy(alpha = 0.62f)
                                            ),
                                            startY = fadeTop,
                                            endY = aperture.bottom
                                        ),
                                        topLeft = Offset(aperture.left, fadeTop),
                                        size = Size(aperture.width, aperture.bottom - fadeTop)
                                    )
                                }
                            }

                            // Crisp Aperture Outline
                            if (isBanner) {
                                drawRoundRect(
                                    color = Color.White.copy(alpha = 0.92f),
                                    topLeft = aperture.topLeft,
                                    size = aperture.size,
                                    cornerRadius = CornerRadius(16.dp.toPx(), 16.dp.toPx()),
                                    style = Stroke(width = 2.dp.toPx())
                                )
                            } else {
                                drawCircle(
                                    color = Color.White,
                                    radius = aperture.width / 2f,
                                    center = aperture.center,
                                    style = Stroke(width = 2.5f)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "Gagal memuat gambar",
                            color = Color.White.copy(alpha = 0.7f),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // 3. Zoom Controls & Instruction
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isBanner) {
                            "Geser atau cubit untuk mengatur posisi banner.\nBagian bawah akan memudar halus menyatu dengan latar."
                        } else {
                            "Geser atau cubit untuk menyesuaikan posisi foto"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.78f),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomOut,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Slider(
                            value = scale,
                            onValueChange = { scale = it },
                            valueRange = 1f..4.5f,
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 10.dp),
                            colors = SliderDefaults.colors(
                                thumbColor = AlpineBlueLight,
                                activeTrackColor = AlpineBlueLight,
                                inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                            )
                        )
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                // 4. Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        enabled = !isProcessingCrop,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.12f),
                            contentColor = Color.White
                        )
                    ) {
                        Text("Batal", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = {
                            val bitmap = displayBitmap ?: return@Button
                            isProcessingCrop = true
                            coroutineScope.launch {
                                withContext(Dispatchers.Default) {
                                    val vw = viewportSizePx.width.toFloat().takeIf { it > 0f } ?: 300f
                                    val vh = viewportSizePx.height.toFloat().takeIf { it > 0f } ?: 300f
                                    val croppedResult = performCrop(
                                        context = context,
                                        rotatedSource = bitmap,
                                        scale = scale,
                                        offset = offset,
                                        viewportWidth = vw,
                                        viewportHeight = vh,
                                        cropMode = cropMode
                                    )
                                    withContext(Dispatchers.Main) {
                                        isProcessingCrop = false
                                        if (croppedResult != null) {
                                            onCropSuccess(croppedResult.first, croppedResult.second)
                                        }
                                        onDismiss()
                                    }
                                }
                            }
                        },
                        enabled = !isProcessingCrop && displayBitmap != null,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AlpineBlueAccent,
                            contentColor = Color.White
                        )
                    ) {
                        if (isProcessingCrop) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isBanner) "Gunakan Banner" else "Gunakan Foto",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun calculateCropAperture(
    viewW: Float,
    viewH: Float,
    cropMode: ImageCropMode
): Rect {
    return when (cropMode) {
        ImageCropMode.AVATAR_CIRCLE -> {
            val radius = min(viewW, viewH) * 0.44f
            Rect(
                center = Offset(viewW / 2f, viewH / 2f),
                radius = radius
            )
        }
        ImageCropMode.PROFILE_BANNER -> {
            val targetAspect = 2f
            val maxW = viewW * 0.92f
            val maxH = viewH * 0.72f
            val apertureH = min(maxW / targetAspect, maxH)
            val apertureW = apertureH * targetAspect
            val left = (viewW - apertureW) / 2f
            val top = (viewH - apertureH) / 2f
            Rect(left, top, left + apertureW, top + apertureH)
        }
    }
}

/**
 * Loads and downsamples a bitmap from URI to avoid OutOfMemory, rotating it based on EXIF tags.
 */
private fun loadOptimizedBitmap(
    context: Context,
    uri: Uri,
    maxDimension: Int = 1200
): Bitmap? {
    val options = BitmapFactory.Options().apply {
        inJustDecodeBounds = true
    }
    context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }

    var inSampleSize = 1
    if (options.outHeight > maxDimension || options.outWidth > maxDimension) {
        val halfHeight = options.outHeight / 2
        val halfWidth = options.outWidth / 2
        while ((halfHeight / inSampleSize) >= maxDimension && (halfWidth / inSampleSize) >= maxDimension) {
            inSampleSize *= 2
        }
    }

    val decodeOptions = BitmapFactory.Options().apply {
        this.inSampleSize = inSampleSize
    }

    val decoded = context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, decodeOptions)
    } ?: return null

    // Check EXIF orientation
    val orientation = try {
        context.contentResolver.openInputStream(uri)?.use {
            val exif = ExifInterface(it)
            exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        } ?: ExifInterface.ORIENTATION_NORMAL
    } catch (_: Exception) {
        ExifInterface.ORIENTATION_NORMAL
    }

    val matrix = Matrix()
    when (orientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        else -> return decoded
    }

    return Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
}

/**
 * Performs pixel-accurate crop, scaling, and JPEG compression for either:
 * - Avatar (512x512, 85% JPEG)
 * - Profile Banner (1280x640, 84% JPEG)
 */
private fun performCrop(
    context: Context,
    rotatedSource: Bitmap,
    scale: Float,
    offset: Offset,
    viewportWidth: Float,
    viewportHeight: Float,
    cropMode: ImageCropMode
): Pair<Uri, ByteArray>? {
    return try {
        val aperture = calculateCropAperture(viewportWidth, viewportHeight, cropMode)

        // ContentScale.Fit renders rotatedSource centered in viewport at baseScale
        val baseScale = min(
            viewportWidth / rotatedSource.width.toFloat(),
            viewportHeight / rotatedSource.height.toFloat()
        )
        val finalScale = (baseScale * scale).coerceAtLeast(0.001f)

        val renderedW = rotatedSource.width * finalScale
        val renderedH = rotatedSource.height * finalScale
        val renderedLeft = (viewportWidth - renderedW) / 2f + offset.x
        val renderedTop = (viewportHeight - renderedH) / 2f + offset.y

        val srcLeftF = ((aperture.left - renderedLeft) / finalScale).coerceIn(0f, (rotatedSource.width - 1).toFloat())
        val srcTopF = ((aperture.top - renderedTop) / finalScale).coerceIn(0f, (rotatedSource.height - 1).toFloat())
        val srcRightF = ((aperture.right - renderedLeft) / finalScale).coerceIn(srcLeftF + 1f, rotatedSource.width.toFloat())
        val srcBottomF = ((aperture.bottom - renderedTop) / finalScale).coerceIn(srcTopF + 1f, rotatedSource.height.toFloat())

        val cropX = srcLeftF.toInt().coerceIn(0, rotatedSource.width - 1)
        val cropY = srcTopF.toInt().coerceIn(0, rotatedSource.height - 1)
        val cropW = (srcRightF - srcLeftF).toInt().coerceIn(1, rotatedSource.width - cropX)
        val cropH = (srcBottomF - srcTopF).toInt().coerceIn(1, rotatedSource.height - cropY)

        val rawCropped = Bitmap.createBitmap(rotatedSource, cropX, cropY, cropW, cropH)

        val (targetW, targetH, quality, prefix) = when (cropMode) {
            ImageCropMode.AVATAR_CIRCLE -> CropOutputSpec(512, 512, 85, "avatar")
            ImageCropMode.PROFILE_BANNER -> CropOutputSpec(1280, 640, 84, "banner")
        }

        val scaledBitmap = Bitmap.createScaledBitmap(rawCropped, targetW, targetH, true)

        val outputStream = ByteArrayOutputStream()
        scaledBitmap.compress(Bitmap.CompressFormat.JPEG, quality, outputStream)
        val compressedBytes = outputStream.toByteArray()

        val cacheFile = File(context.cacheDir, "${prefix}_${System.currentTimeMillis()}.jpg")
        cacheFile.writeBytes(compressedBytes)
        val croppedUri = Uri.fromFile(cacheFile)

        Pair(croppedUri, compressedBytes)
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

private data class CropOutputSpec(
    val width: Int,
    val height: Int,
    val jpegQuality: Int,
    val filePrefix: String
)
