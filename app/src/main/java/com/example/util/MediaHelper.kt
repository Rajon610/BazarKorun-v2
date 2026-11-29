package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.util.Base64
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File

object MediaHelper {

    fun createCameraImageFileUri(context: Context): Uri {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File.createTempFile("bazar_cam_", ".jpg", dir)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    suspend fun compressImageToBase64(
        context: Context,
        uri: Uri,
        maxBytes: Int = 220_000,
        maxDim: Int = 640
    ): String? =
        withContext(Dispatchers.IO) {
            try {
                val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val original = BitmapFactory.decodeStream(input)
                input.close()
                if (original == null) return@withContext null

                val ratio = minOf(
                    maxDim.toFloat() / original.width.coerceAtLeast(1),
                    maxDim.toFloat() / original.height.coerceAtLeast(1),
                    1f
                )
                val targetW = (original.width * ratio).toInt().coerceAtLeast(1)
                val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
                val scaled = if (ratio < 1f) {
                    Bitmap.createScaledBitmap(original, targetW, targetH, true)
                } else original

                var quality = 78
                var bytes: ByteArray
                do {
                    val out = ByteArrayOutputStream()
                    scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                    bytes = out.toByteArray()
                    quality -= 12
                } while (bytes.size > maxBytes && quality >= 30)

                if (bytes.size > maxBytes) return@withContext null
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun compressGalleryImageToBase64(context: Context, uri: Uri, maxBytes: Int = 140_000): String? =
        compressImageToBase64(context = context, uri = uri, maxBytes = maxBytes, maxDim = 520)

    fun decodeBase64ToBitmap(base64: String?): Bitmap? {
        if (base64.isNullOrBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }

    suspend fun readAudioToBase64(context: Context, uri: Uri, maxBytes: Int = 300_000): String? =
        withContext(Dispatchers.IO) {
            try {
                val input = context.contentResolver.openInputStream(uri) ?: return@withContext null
                val bytes = input.use { it.readBytes() }
                if (bytes.size > maxBytes) return@withContext null
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } catch (_: Exception) {
                null
            }
        }

    suspend fun fileToBase64(file: File, maxBytes: Int = 300_000): String? =
        withContext(Dispatchers.IO) {
            try {
                if (!file.exists() || file.length() > maxBytes) return@withContext null
                val bytes = file.readBytes()
                Base64.encodeToString(bytes, Base64.NO_WRAP)
            } catch (_: Exception) {
                null
            }
        }

    fun playBase64Audio(
        context: Context,
        base64: String?,
        fallbackUri: String?,
        onComplete: () -> Unit
    ): MediaPlayer? {
        return try {
            val player = MediaPlayer()
            if (!base64.isNullOrBlank()) {
                val tempFile = File.createTempFile("bazar_audio_", ".m4a", context.cacheDir)
                tempFile.writeBytes(Base64.decode(base64, Base64.DEFAULT))
                player.setDataSource(tempFile.absolutePath)
            } else if (!fallbackUri.isNullOrBlank()) {
                player.setDataSource(context, Uri.parse(fallbackUri))
            } else {
                player.release()
                onComplete()
                return null
            }
            player.setOnCompletionListener {
                it.release()
                onComplete()
            }
            player.setOnErrorListener { mp, _, _ ->
                mp.release()
                onComplete()
                true
            }
            player.prepare()
            player.start()
            player
        } catch (_: Exception) {
            onComplete()
            null
        }
    }
}

class VoiceNoteRecorder(private val context: Context) {
    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    private var startTimeMs: Long = 0L

    fun startRecording(): Boolean {
        return try {
            val file = File.createTempFile("voice_note_", ".m4a", context.cacheDir)
            outputFile = file
            val rec = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                MediaRecorder(context)
            } else {
                @Suppress("DEPRECATION")
                MediaRecorder()
            }
            rec.apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                setAudioEncodingBitRate(48000)
                setAudioSamplingRate(22050)
                setOutputFile(file.absolutePath)
                prepare()
                start()
            }
            recorder = rec
            startTimeMs = System.currentTimeMillis()
            true
        } catch (_: Exception) {
            stopAndRelease()
            false
        }
    }

    fun stopRecording(): Pair<File, Int>? {
        val file = outputFile
        val elapsedSec = (((System.currentTimeMillis() - startTimeMs) / 1000L).toInt()).coerceAtLeast(1)
        return try {
            recorder?.stop()
            recorder?.release()
            recorder = null
            if (file != null && file.exists() && file.length() > 0L) {
                file to elapsedSec
            } else null
        } catch (_: Exception) {
            stopAndRelease()
            null
        }
    }

    fun cancelRecording() {
        stopAndRelease()
        try {
            outputFile?.delete()
        } catch (_: Exception) {
        }
        outputFile = null
    }

    fun stopAndRelease() {
        try {
            recorder?.release()
        } catch (_: Exception) {
        }
        recorder = null
    }
}
