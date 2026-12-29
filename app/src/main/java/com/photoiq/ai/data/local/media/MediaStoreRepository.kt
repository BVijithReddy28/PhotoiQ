package com.photoiq.ai.data.local.media

import android.app.PendingIntent
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Paint
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.exifinterface.media.ExifInterface
import com.photoiq.ai.domain.model.ExifMetadata
import com.photoiq.ai.domain.model.LocalGalleryPhoto
import com.photoiq.ai.domain.model.StudioAdjustments
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.roundToInt

@Singleton
class MediaStoreRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun loadLocalPhotos(limit: Int = 200): List<LocalGalleryPhoto> = withContext(Dispatchers.IO) {
        val photos = mutableListOf<LocalGalleryPhoto>()
        val collection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL)
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }

        val projection = arrayOf(
            MediaStore.Images.Media._ID,
            MediaStore.Images.Media.DISPLAY_NAME,
            MediaStore.Images.Media.DATE_TAKEN,
            MediaStore.Images.Media.DATE_ADDED,
            MediaStore.Images.Media.WIDTH,
            MediaStore.Images.Media.HEIGHT,
            MediaStore.Images.Media.SIZE,
            MediaStore.Images.Media.BUCKET_DISPLAY_NAME
        )

        val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

        runCatching {
            context.contentResolver.query(collection, projection, null, null, sortOrder)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DISPLAY_NAME)
                val takenCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_TAKEN)
                val addedCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATE_ADDED)
                val widthCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.WIDTH)
                val heightCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.HEIGHT)
                val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.SIZE)
                val bucketCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.BUCKET_DISPLAY_NAME)

                while (cursor.moveToNext() && photos.size < limit) {
                    val id = cursor.getLong(idCol)
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                        id
                    )
                    val dateTaken = cursor.getLong(takenCol).takeIf { it > 0L }
                        ?: (cursor.getLong(addedCol) * 1000L)
                    photos.add(
                        LocalGalleryPhoto(
                            id = id,
                            uriString = contentUri.toString(),
                            displayName = cursor.getString(nameCol) ?: "Photo_$id",
                            dateTakenMs = dateTaken,
                            width = cursor.getInt(widthCol),
                            height = cursor.getInt(heightCol),
                            sizeBytes = cursor.getLong(sizeCol),
                            bucketName = cursor.getString(bucketCol) ?: "Camera"
                        )
                    )
                }
            }
        }
        photos
    }

    suspend fun readExifMetadata(uri: Uri): ExifMetadata = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                val make = exif.getAttribute(ExifInterface.TAG_MAKE)?.trim().orEmpty()
                val model = exif.getAttribute(ExifInterface.TAG_MODEL)?.trim().orEmpty()
                val camera = "$make $model".trim().ifBlank { null }
                val aperture = exif.getAttribute(ExifInterface.TAG_F_NUMBER)?.let { "f/$it" }
                val exposure = exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME)?.let { raw ->
                    raw.toDoubleOrNull()?.let { sec ->
                        if (sec > 0 && sec < 1) "1/${(1.0 / sec).roundToInt()}s" else "${sec}s"
                    } ?: raw
                }
                val iso = exif.getAttribute(ExifInterface.TAG_PHOTOGRAPHIC_SENSITIVITY)?.let { "ISO $it" }
                val focal = exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH)?.let { raw ->
                    val parts = raw.split("/")
                    if (parts.size == 2) {
                        val num = parts[0].toDoubleOrNull()
                        val den = parts[1].toDoubleOrNull()
                        if (num != null && den != null && den != 0.0) "${(num / den).roundToInt()}mm" else raw
                    } else raw
                }
                val dateTaken = exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL)
                    ?: exif.getAttribute(ExifInterface.TAG_DATETIME)
                val w = exif.getAttributeInt(ExifInterface.TAG_IMAGE_WIDTH, 0)
                val h = exif.getAttributeInt(ExifInterface.TAG_IMAGE_LENGTH, 0)
                val dims = if (w > 0 && h > 0) "${w}×${h}" else null

                ExifMetadata(camera, aperture, exposure, iso, focal, dateTaken, dims)
            }
        }.getOrNull() ?: ExifMetadata(null, null, null, null, null, null, null)
    }

    suspend fun decodeScaledBitmap(uri: Uri, maxEdge: Int = 512): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, boundsOpts)
            }
            val origMax = max(boundsOpts.outWidth, boundsOpts.outHeight).coerceAtLeast(1)
            var sample = 1
            while (origMax / (sample * 2) >= maxEdge) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = sample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            context.contentResolver.openInputStream(uri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            }
        }.getOrNull()
    }

    suspend fun encodeJpegPreview(uri: Uri, maxEdge: Int = 1024, quality: Int = 82): ByteArray? =
        withContext(Dispatchers.IO) {
            val bmp = decodeScaledBitmap(uri, maxEdge) ?: return@withContext null
            ByteArrayOutputStream().use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, quality, out)
                out.toByteArray()
            }
        }

    suspend fun saveEditedCopy(
        sourceUri: Uri,
        adjustments: StudioAdjustments
    ): Uri? = withContext(Dispatchers.IO) {
        val original = decodeScaledBitmap(sourceUri, maxEdge = 2048) ?: return@withContext null
        val edited = Bitmap.createBitmap(original.width, original.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(edited)

        val cm = buildAdjustmentColorMatrix(adjustments)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            colorFilter = ColorMatrixColorFilter(cm)
        }
        if (adjustments.straightenDeg != 0f) {
            canvas.save()
            canvas.rotate(adjustments.straightenDeg, original.width / 2f, original.height / 2f)
            canvas.drawBitmap(original, 0f, 0f, paint)
            canvas.restore()
        } else {
            canvas.drawBitmap(original, 0f, 0f, paint)
        }

        val filename = "PhotoIQ_Studio_${System.currentTimeMillis()}.jpg"
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/PhotoIQ Studio")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }

        val destUri = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            ?: return@withContext null

        context.contentResolver.openOutputStream(destUri)?.use { out ->
            edited.compress(Bitmap.CompressFormat.JPEG, 94, out)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            context.contentResolver.update(destUri, values, null, null)
        }

        destUri
    }

    fun createDeleteRequestIntent(uris: List<Uri>): PendingIntent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R && uris.isNotEmpty()) {
            return MediaStore.createDeleteRequest(context.contentResolver, uris)
        }
        return null
    }

    suspend fun deletePreAndroid11(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.delete(uri, null, null) > 0
        }.getOrDefault(false)
    }

    companion object {
        fun buildAdjustmentColorMatrix(adj: StudioAdjustments): ColorMatrix {
            val matrix = ColorMatrix()

            // Saturation
            val satMatrix = ColorMatrix().apply { setSaturation(adj.saturation) }
            matrix.postConcat(satMatrix)

            // Contrast + Exposure + Warmth
            val c = adj.contrast
            val translate = (-0.5f * c + 0.5f) * 255f + (adj.exposure * 75f) + (adj.shadowsLift * 28f) - (adj.highlightsTrim * 20f)
            val rScale = c * (1f + adj.warmth * 0.25f)
            val bScale = c * (1f - adj.warmth * 0.25f)

            val toneMatrix = ColorMatrix(
                floatArrayOf(
                    rScale, 0f, 0f, 0f, translate,
                    0f, c, 0f, 0f, translate,
                    0f, 0f, bScale, 0f, translate,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            matrix.postConcat(toneMatrix)
            return matrix
        }
    }
}
