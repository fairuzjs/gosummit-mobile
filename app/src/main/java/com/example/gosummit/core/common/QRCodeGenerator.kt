package com.example.gosummit.core.common

import android.graphics.Bitmap
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter
import com.google.zxing.common.BitMatrix
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel

object QRCodeGenerator {

    /**
     * Generates a standards-compliant ZXing BitMatrix (pure JVM, unit-testable)
     * with high error correction (Level H), explicit UTF-8 charset, and a clean 2-module quiet margin.
     */
    fun encodeQrBitMatrix(content: String, sizePx: Int = 512): BitMatrix? {
        val normalized = content.trim()
        if (normalized.isEmpty() || sizePx <= 0) return null
        return try {
            val hints = mapOf(
                EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.H,
                EncodeHintType.CHARACTER_SET to "UTF-8",
                EncodeHintType.MARGIN to 2
            )
            MultiFormatWriter().encode(
                normalized,
                BarcodeFormat.QR_CODE,
                sizePx,
                sizePx,
                hints
            )
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Converts a BitMatrix into a high-contrast pure black (#000000) on pure white (#FFFFFF) ImageBitmap
     * so mobile cameras and hardware scanners decode the ticket reliably.
     */
    fun generateQRCodeBitmap(content: String, sizePx: Int = 512): ImageBitmap? {
        val bitMatrix = encodeQrBitMatrix(content, sizePx) ?: return null
        return try {
            val width = bitMatrix.width
            val height = bitMatrix.height
            val pixels = IntArray(width * height)
            for (y in 0 until height) {
                val offset = y * width
                for (x in 0 until width) {
                    pixels[offset + x] = if (bitMatrix.get(x, y)) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                }
            }
            val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
            bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
            bitmap.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }
}
