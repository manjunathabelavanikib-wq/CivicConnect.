package com.civic.grievance.complaint

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.ParcelFileDescriptor
import android.util.Base64
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileNotFoundException
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.nio.ByteBuffer
import java.util.UUID

internal object ComplaintImages {
    private const val CACHE_DIR = "complaint_images"
    const val DATA_URL_PREFIX = "data:image/jpeg;base64,"
    const val MAX_UPLOAD_DIMENSION = 720
    const val INITIAL_JPEG_QUALITY = 60
    const val MAX_COMPRESSED_BYTES = 180 * 1024
    const val MAX_DATA_URL_CHARS = 260_000
    private const val HTTP_TIMEOUT_MS = 10_000

    /**
     * Gallery picker and camera results are content URIs, not files.
     * Copy the bytes into app cache before review or upload. Picker grants
     * expire, and decoding the content stream fails when the image needs to
     * be rewound (common for camera JPEGs and HEIC photos).
     */
    fun persistSelection(context: Context, source: Uri): Uri {
        val file = File(
            cacheDirectory(context),
            "selected_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.img"
        )
        try {
            copyInto(context, source, file)
            if (file.length() <= 0L || !canDecode(file)) {
                error("The selected file is not a valid image. Choose a different photo.")
            }
        } catch (error: OutOfMemoryError) {
            file.delete()
            throw IllegalStateException("That photo is too large. Choose a smaller one.", error)
        } catch (error: Exception) {
            file.delete()
            throw error
        }
        deleteCameraCapture(context, source)
        return Uri.fromFile(file)
    }

    fun createCameraCaptureUri(context: Context): Uri {
        val file = File(
            cacheDirectory(context),
            "capture_${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    fun deleteOwnedCopy(context: Context, source: Uri) {
        ownedCacheFile(context, source)?.delete()
    }

    fun encodeToDataUrl(context: Context, source: Uri): String {
        val original = try {
            decode(context, source, maxSize = MAX_UPLOAD_DIMENSION)
        } catch (error: IllegalStateException) {
            throw error
        } catch (error: OutOfMemoryError) {
            throw IllegalStateException(
                "That photo is too large to process. Choose a smaller one.",
                error
            )
        } catch (error: Exception) {
            throw IllegalStateException(
                "Could not read the selected photo. Choose it again, then submit.",
                error
            )
        }

        val initialSoftware = try {
            original.asSoftware()
        } catch (error: Exception) {
            original.recycle()
            throw error
        }
        if (initialSoftware != original) {
            original.recycle()
        }

        var working = initialSoftware
        try {
            var compressed = tryCompressWithinLimit(
                working,
                intArrayOf(INITIAL_JPEG_QUALITY, 50, 40, 35, 30, 25)
            )
            if (compressed == null) {
                for (maxDim in intArrayOf(600, 480, 360)) {
                    val resized = scaleDownKeepingCopy(working, maxDim)
                    if (resized != working) {
                        working.recycle()
                        working = resized
                    }
                    compressed = tryCompressWithinLimit(working, intArrayOf(50, 40, 30, 25))
                    if (compressed != null) {
                        break
                    }
                }
            }

            val bytes = compressed
                ?: throw IllegalStateException(
                    "This photo is too large to save with the complaint even after compression (max 180 KB). Choose a smaller or simpler photo."
                )

            if (bytes.isEmpty()) {
                throw IllegalStateException(
                    "Could not convert the selected photo to JPEG. Choose another photo and try again."
                )
            }

            val encoded = Base64.encodeToString(bytes, Base64.NO_WRAP)
            val dataUrl = "$DATA_URL_PREFIX$encoded"
            if (dataUrl.length > MAX_DATA_URL_CHARS) {
                throw IllegalStateException(
                    "This photo is too large to save in Firestore. Choose a smaller or simpler photo."
                )
            }
            return dataUrl
        } catch (error: OutOfMemoryError) {
            throw IllegalStateException(
                "That photo is too large to process. Choose a smaller one.",
                error
            )
        } finally {
            working.recycle()
        }
    }

    fun isDataUrl(model: String): Boolean {
        return model.startsWith("data:image/", ignoreCase = true) &&
            model.contains(";base64,", ignoreCase = true)
    }

    fun isHttpUrl(model: String): Boolean {
        return model.startsWith("http://", ignoreCase = true) ||
            model.startsWith("https://", ignoreCase = true)
    }

    fun loadDisplayBitmap(context: Context, model: String, maxSize: Int = 900): Bitmap? {
        if (model.isBlank()) {
            return null
        }
        return runCatching {
            when {
                isDataUrl(model) -> decodeDataUrl(model)
                isHttpUrl(model) -> decodeHttpUrl(model)
                else -> decode(context, Uri.parse(model), maxSize)
            }
        }.getOrNull()
    }

    private fun decodeDataUrl(dataUrl: String): Bitmap? {
        val marker = ";base64,"
        val idx = dataUrl.indexOf(marker, ignoreCase = true)
        if (idx < 0) {
            return null
        }
        val base64Part = dataUrl.substring(idx + marker.length)
        if (base64Part.isBlank()) {
            return null
        }
        val bytes = Base64.decode(base64Part, Base64.DEFAULT)
        if (bytes.isEmpty()) {
            return null
        }
        return BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
    }

    private fun decodeHttpUrl(urlString: String): Bitmap? {
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = HTTP_TIMEOUT_MS
            readTimeout = HTTP_TIMEOUT_MS
            instanceFollowRedirects = true
        }
        return try {
            if (connection.responseCode !in 200..299) {
                return null
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            if (bytes.isEmpty()) null else BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } finally {
            connection.disconnect()
        }
    }

    private fun tryCompressWithinLimit(bitmap: Bitmap, qualities: IntArray): ByteArray? {
        for (quality in qualities) {
            val output = ByteArrayOutputStream()
            if (!bitmap.compress(Bitmap.CompressFormat.JPEG, quality, output)) {
                throw IllegalStateException("Could not prepare the photo for saving.")
            }
            val bytes = output.toByteArray()
            if (bytes.isNotEmpty() && bytes.size <= MAX_COMPRESSED_BYTES) {
                return bytes
            }
        }
        return null
    }

    private fun scaleDownKeepingCopy(bitmap: Bitmap, maxSize: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxSize || largest <= 0) {
            return bitmap
        }
        val scale = maxSize.toFloat() / largest
        return Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true
        )
    }

    fun decode(context: Context, source: Uri, maxSize: Int): Bitmap {
        val local = readableFile(source)
        if (local != null) {
            if (local.length() <= 0L) {
                error("Could not read the selected photo.")
            }
            return decodeCachedFile(local, maxSize)
        }
        val temp = File(cacheDirectory(context), "read_${UUID.randomUUID()}.img")
        try {
            copyInto(context, source, temp)
            if (temp.length() <= 0L) {
                error("Could not read the selected photo.")
            }
            return decodeCachedFile(temp, maxSize)
        } finally {
            temp.delete()
        }
    }

    private fun copyInto(context: Context, source: Uri, destination: File) {
        readableFile(source)?.let { file ->
            file.inputStream().use { input -> writeAll(input, destination) }
            return
        }

        var streamError: Exception? = null
        try {
            openInput(context, source)?.use { input -> writeAll(input, destination) }
            if (destination.length() > 0L) {
                return
            }
        } catch (error: IllegalStateException) {
            destination.delete()
            if (error.message?.contains("cannot read this photo") == true) {
                throw error
            }
            streamError = error
        } catch (error: Exception) {
            streamError = error
            destination.delete()
        }

        try {
            openDescriptor(context, source).use { input -> writeAll(input, destination) }
            if (destination.length() <= 0L) {
                error("Could not read the selected photo.")
            }
        } catch (error: IllegalStateException) {
            destination.delete()
            throw error
        } catch (error: Exception) {
            destination.delete()
            val cause = streamError ?: error
            throw IllegalStateException(
                cause.message ?: "Could not read the selected photo.",
                cause
            )
        }
    }

    private fun openInput(context: Context, source: Uri): InputStream? {
        return try {
            context.contentResolver.openInputStream(source)
        } catch (error: SecurityException) {
            throw IllegalStateException(
                "The app cannot read this photo. Choose it again from the gallery or camera.",
                error
            )
        } catch (_: FileNotFoundException) {
            null
        }
    }

    private fun openDescriptor(context: Context, source: Uri): InputStream {
        return try {
            val descriptor = context.contentResolver.openFileDescriptor(source, "r")
                ?: throw IllegalStateException("Could not read the selected photo.")
            ParcelFileDescriptor.AutoCloseInputStream(descriptor)
        } catch (error: SecurityException) {
            throw IllegalStateException(
                "The app cannot read this photo. Choose it again from the gallery or camera.",
                error
            )
        } catch (error: IllegalStateException) {
            throw error
        } catch (error: Exception) {
            throw IllegalStateException("Could not read the selected photo.", error)
        }
    }

    private fun writeAll(input: InputStream, destination: File) {
        try {
            FileOutputStream(destination).use { output ->
                if (input.copyTo(output) <= 0L) {
                    error("Could not read the selected photo.")
                }
            }
        } catch (error: Exception) {
            destination.delete()
            if (error is IllegalStateException) {
                throw error
            }
            throw IllegalStateException("Could not read the selected photo.", error)
        }
    }

    private fun canDecode(file: File): Boolean {
        if (hasBounds(file)) {
            return true
        }
        if (Build.VERSION.SDK_INT < 28) {
            return false
        }
        val preview = decodeWithImageDecoder(file, 32) ?: return false
        preview.recycle()
        return true
    }

    private fun decodeCachedFile(file: File, maxSize: Int): Bitmap {
        try {
            if (Build.VERSION.SDK_INT >= 28) {
                decodeWithImageDecoder(file, maxSize)?.let { return it }
            }
            if (!hasBounds(file)) {
                error("Could not read the selected photo.")
            }
            return decodeWithBitmapFactory(file, maxSize)
        } catch (error: OutOfMemoryError) {
            throw IllegalStateException("That photo is too large. Choose a smaller one.", error)
        }
    }

    @RequiresApi(28)
    private fun decodeWithImageDecoder(file: File, maxSize: Int): Bitmap? {
        return try {
            val source = if (Build.VERSION.SDK_INT >= 29) {
                ImageDecoder.createSource(file)
            } else {
                ImageDecoder.createSource(ByteBuffer.wrap(file.readBytes()))
            }
            val bitmap = ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val sample = sampleSize(info.size.width, info.size.height, maxSize)
                if (sample > 1) {
                    decoder.setTargetSampleSize(sample)
                }
            }
            val software = bitmap.asSoftware()
            try {
                scaleDown(software, maxSize)
            } finally {
                if (software != bitmap) {
                    bitmap.recycle()
                }
            }
        } catch (_: IOException) {
            null
        }
    }

    private fun decodeWithBitmapFactory(file: File, maxSize: Int): Bitmap {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            error("Could not read the selected photo.")
        }
        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxSize)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, options)
            ?: error("Could not read the selected photo.")
        return scaleDown(applyExif(decoded, file), maxSize)
    }

    private fun hasBounds(file: File): Boolean {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        return bounds.outWidth > 0 && bounds.outHeight > 0
    }

    private fun applyExif(bitmap: Bitmap, file: File): Bitmap {
        val orientation = try {
            ExifInterface(file.absolutePath).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Exception) {
            return bitmap
        }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.preScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.preScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.preScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.preScale(-1f, 1f)
            }
            else -> return bitmap
        }
        val transformed = Bitmap.createBitmap(
            bitmap,
            0,
            0,
            bitmap.width,
            bitmap.height,
            matrix,
            true
        )
        if (transformed != bitmap) {
            bitmap.recycle()
        }
        return transformed
    }

    private fun scaleDown(bitmap: Bitmap, maxSize: Int): Bitmap {
        val largest = maxOf(bitmap.width, bitmap.height)
        if (largest <= maxSize || largest <= 0) {
            return bitmap
        }
        val scale = maxSize.toFloat() / largest
        val scaled = Bitmap.createScaledBitmap(
            bitmap,
            (bitmap.width * scale).toInt().coerceAtLeast(1),
            (bitmap.height * scale).toInt().coerceAtLeast(1),
            true
        )
        if (scaled != bitmap) {
            bitmap.recycle()
        }
        return scaled
    }

    private fun sampleSize(width: Int, height: Int, maxSize: Int): Int {
        var sample = 1
        val limit = maxSize * 2
        while (width / sample > limit || height / sample > limit) {
            val next = sample * 2
            if (next <= 0) {
                break
            }
            sample = next
        }
        return sample.coerceAtLeast(1)
    }

    private fun Bitmap.asSoftware(): Bitmap {
        if (config != Bitmap.Config.HARDWARE) {
            return this
        }
        return copy(Bitmap.Config.ARGB_8888, false)
            ?: error("Could not prepare the photo for upload.")
    }

    private fun cacheDirectory(context: Context): File {
        val directory = File(context.cacheDir, CACHE_DIR)
        if (!directory.isDirectory && !directory.mkdirs()) {
            error("Could not prepare the photo for upload.")
        }
        return directory
    }

    private fun readableFile(source: Uri): File? {
        if (source.scheme != "file") {
            return null
        }
        val path = source.path ?: return null
        val file = File(path)
        return file.takeIf { it.isFile }
    }

    private fun ownedCacheFile(context: Context, source: Uri): File? {
        val file = readableFile(source) ?: return null
        return try {
            val root = cacheDirectory(context).canonicalFile
            val candidate = file.canonicalFile
            val rootPath = root.path + File.separator
            if (!candidate.path.startsWith(rootPath) || !candidate.name.startsWith("selected_")) {
                null
            } else {
                candidate
            }
        } catch (_: IOException) {
            null
        }
    }

    private fun deleteCameraCapture(context: Context, source: Uri) {
        val name = source.lastPathSegment ?: return
        if (!name.startsWith("capture_") || !name.endsWith(".jpg")) {
            return
        }
        val file = File(cacheDirectory(context), name)
        if (file.isFile) {
            file.delete()
        }
    }
}
