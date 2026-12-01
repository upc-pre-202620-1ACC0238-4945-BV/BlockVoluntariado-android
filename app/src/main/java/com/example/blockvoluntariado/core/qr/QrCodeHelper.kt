package com.example.blockvoluntariado.core.qr

import android.graphics.Bitmap
import android.graphics.Color
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.MultiFormatWriter

object QrPayloadParser {
    private const val CERT_PREFIX = "BV-CERT:"
    private const val ACTIVITY_PREFIX = "BV-ACT:"
    private val HEX_64_REGEX = Regex("^[a-fA-F0-9]{64}$")

    fun buildCertificatePayload(verificationHash: String): String = "$CERT_PREFIX$verificationHash"

    fun buildActivityPayload(activityId: Long): String = "$ACTIVITY_PREFIX$activityId"

    fun extractCertificateHash(rawValue: String): String? {
        val trimmed = rawValue.trim()
        if (trimmed.isEmpty()) return null
        if (trimmed.startsWith(CERT_PREFIX, ignoreCase = true)) {
            return trimmed.substring(CERT_PREFIX.length).trim().takeIf { it.isNotEmpty() }
        }
        val verifyPathToken = "/verificar/"
        val idx = trimmed.indexOf(verifyPathToken)
        if (idx >= 0) {
            return trimmed.substring(idx + verifyPathToken.length)
                .substringBefore("?")
                .trim()
                .takeIf { it.isNotEmpty() }
        }
        if (HEX_64_REGEX.matches(trimmed)) {
            return trimmed
        }
        return trimmed.takeIf { it.length >= 8 && !it.startsWith(ACTIVITY_PREFIX, ignoreCase = true) }
    }

    fun extractActivityId(rawValue: String): Long? {
        val trimmed = rawValue.trim()
        if (!trimmed.startsWith(ACTIVITY_PREFIX, ignoreCase = true)) return null
        return trimmed.substring(ACTIVITY_PREFIX.length).trim().toLongOrNull()
    }
}

object QrCodeHelper {
    fun generateQrBitmap(content: String, sizePx: Int = 512): Bitmap? {
        if (content.isBlank()) return null
        return runCatching {
            val hints = mapOf(EncodeHintType.MARGIN to 1)
            val matrix = MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints)
            val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.RGB_565)
            for (x in 0 until sizePx) {
                for (y in 0 until sizePx) {
                    bitmap.setPixel(x, y, if (matrix[x, y]) Color.BLACK else Color.WHITE)
                }
            }
            bitmap
        }.getOrNull()
    }
}
