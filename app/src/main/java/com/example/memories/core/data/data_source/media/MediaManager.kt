package com.example.memories.core.data.data_source.media

import android.R
import android.R.attr.bitmap
import android.R.attr.type
import android.content.ContentResolver
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Picture
import android.graphics.RuntimeShader
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.util.Size
import android.webkit.MimeTypeMap
import androidx.annotation.RequiresApi
import androidx.core.content.FileProvider
import androidx.core.net.toUri
import com.example.memories.core.domain.model.Result
import com.example.memories.core.domain.model.Type
import com.example.memories.core.domain.model.UriType
import com.example.memories.core.util.createTempFile
import com.example.memories.core.util.createVideoFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.lang.UnsupportedOperationException
import com.example.memories.core.util.TAG
import kotlinx.coroutines.CoroutineDispatcher
import java.net.URI
import java.net.URL

private const val DOWNLOAD_TIMEOUT_MILLIS = 15_000

class MediaManager(
    val context: Context,
    val dispatcher : CoroutineDispatcher = Dispatchers.IO
) {

//    companion object {
//        private const val TAG = "MediaManager"
//    }



    suspend fun saveToInternalStorage(
        uriList: List<Uri>,
    ): Result<List<Uri>> = withContext(dispatcher) {
        val createdFiles = mutableListOf<File>()
        val resolver = context.contentResolver
        val baseDir = context.getExternalFilesDir(null)
            ?: throw IllegalStateException("External files dir not available")
        runCatching {
            uriList.map { uri ->

                val mimeType = getMimeType(uri)

                val extension = getExtension(mimeType)

                val type = getType(mimeType)
                if (type == Type.UNKNOWN_TYPE) throw IllegalArgumentException("Unknown type")

//                if (type == Type.VIDEO_MP4) throw UnsupportedOperationException("Video saving not implemented")


                Log.i(
                    TAG,
                    "saveToInternalStorage: mimeType -> $mimeType extension -> $extension type -> $type"
                )
                val dirName = if (type.isImageFile()) "images" else "videos"
                val prefix = if (type.isImageFile()) "IMG_" else "VID_"

                val targetDir = File(baseDir, dirName).apply {
                    if (!exists()) {
                        mkdirs()
                    }

                }
                val file = File(
                    targetDir,
                    "$prefix${System.currentTimeMillis()}.$extension"
                )

                if(type.isImageFile()){
                    val bitmap = uriToBitmap(uri).getOrNull()
                        ?: throw IllegalStateException("Bitmap is null")
                    val size = getBitmapSize(bitmap)
                    Log.i(TAG, "saveToInternalStorage: bitmap size -> ${size.toFloat() / 1024 / 1024}")

                    resolver.openOutputStream(file.toUri())?.use { output ->
                        val format = when {
                            type == Type.IMAGE_JPG -> Bitmap.CompressFormat.JPEG
                            type == Type.IMAGE_PNG -> Bitmap.CompressFormat.PNG
                            else -> Bitmap.CompressFormat.JPEG
                        }
                        bitmap.compress(format, 80, output)
                        Log.i(
                            TAG,
                            "saveToInternalStorage: bitmap size after compression -> ${
                                file.length().toFloat() / 1024 / 1024
                            }"
                        )
                    } ?: throw IllegalStateException("Unable to open output stream")
                    Log.d(TAG, "saveToInternalStorage: file name : ${file.name} at ${file.path}")

                    createdFiles.add(file)

                    bitmap.recycle()
                }else{
                    resolver.openInputStream(uri)?.use { input ->
                        FileOutputStream(file)?.use { output ->
                            input.copyTo(output)
                        }
                    } ?: throw IllegalStateException("Unable to open input stream")
                    createdFiles.add(file)
                    Log.d(TAG, "saveToInternalStorage: file : ${file.name} : ${file.path}")
                }

                file.toUri()
            }
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { throwable ->
                Log.w(TAG, "saveToInternalStorage failed! Cleaning up ${createdFiles.size} partial files.")
                createdFiles.forEach { file ->
                    runCatching {
                        if (file.exists()) file.delete()
                    }
                }
                Result.Error(throwable)

            }
        )
    }

    suspend fun saveToCacheStorage(
        uri: Uri,
        bitmap: Bitmap
    ): Result<UriType> = withContext(dispatcher) {

        val resolver = context.contentResolver
        val baseDir = context.cacheDir
            ?: throw IllegalStateException("Cache files dir not available")
        runCatching {
            val mimeType = getMimeType(uri)

            val extension = getExtension(mimeType)

            val type = getType(mimeType)
            if (type == Type.UNKNOWN_TYPE) throw IllegalArgumentException("Unknown type")

            if (type == Type.VIDEO_MP4) throw UnsupportedOperationException("Video saving not implemented")


            Log.i(
                TAG,
                "saveToCacheStorage: mimeType -> $mimeType extension -> $extension type -> $type"
            )
            val dirName = if (type.isImageFile()) "images" else "videos"
            val prefix = if (type.isImageFile()) "IMG_" else "VID_"

            val targetDir = File(baseDir, dirName).apply {
                if (!exists()) {
                    mkdirs()
                }

            }
            val file = File(
                targetDir,
                "$prefix${System.currentTimeMillis()}.$extension"
            )
//            val bitmap = uriToBitmap(uri).getOrNull()
////                ?: throw IllegalStateException("Bitmap is null")
//            val size = getBitmapSize(bitmap)
//            Log.i(TAG, "saveToCacheStorage: bitmap size -> ${size.toFloat() / 1024 / 1024}")

//            val contentUri = FileProvider.getUriForFile(
//                context,
//                "com.example.memories.fileprovider",
//                file
//            )

            file.outputStream()?.use { output ->
                val format = when (type) {
                    Type.IMAGE_PNG -> Bitmap.CompressFormat.PNG
                    else -> Bitmap.CompressFormat.JPEG
                }
                bitmap.compress(format, 100, output)
                Log.i(
                    TAG,
                    "saveToCacheStorage: bitmap size after compression -> ${
                        file.length().toFloat() / 1024 / 1024
                    }"
                )
            } ?: throw IllegalStateException("Unable to open output stream")

//            resolver.openOutputStream(contentUri)?.use { output ->
//                val format = when {
//                    type == Type.IMAGE_JPG -> Bitmap.CompressFormat.JPEG
//                    type == Type.IMAGE_PNG -> Bitmap.CompressFormat.PNG
//                    else -> Bitmap.CompressFormat.JPEG
//                }
//                bitmap.compress(format, 100, output)
//                Log.i(
//                    TAG,
//                    "saveToCacheStorage: bitmap size after compression -> ${
//                        file.length().toFloat() / 1024 / 1024
//                    }"
//                )
//            } ?: throw IllegalStateException("Unable to open output stream")
            Log.d(TAG, "saveToCacheStorage  : file name : ${file.name} at ${file.path}")
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            bitmap.recycle()

            UriType(
                uri = contentUri.toString(),
                type = type
            )
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(it) }
        )
    }

    suspend fun saveToCacheStorageWithUri(
        uri: Uri,
    ): Result<Uri> = withContext(dispatcher) {

        val resolver = context.contentResolver
        val baseDir = context.cacheDir
            ?: throw IllegalStateException("Cache files dir not available")
        runCatching {
            val mimeType = getMimeType(uri)
            val extension = getExtension(mimeType)
            val type = getType(mimeType)
            if (type == Type.UNKNOWN_TYPE) throw IllegalArgumentException("Unknown type")

            Log.i(
                TAG,
                "saveToCacheStorage: mimeType -> $mimeType extension -> $extension type -> $type"
            )
            val dirName = if (type.isImageFile()) "images" else "videos"
            val prefix = if (type.isImageFile()) "IMG_" else "VID_"

            val targetDir = File(baseDir, dirName).apply {
                if (!exists()) {
                    mkdirs()
                }

            }
            val file = File(
                targetDir,
                "$prefix${System.currentTimeMillis()}.$extension"
            )

            resolver.openInputStream(uri)?.use { input ->
                FileOutputStream(file)?.use { output ->
                    input.copyTo(output)
                }

            }
            Log.d(TAG, "saveToCacheStorage  : file name : ${file.name} at ${file.path}")
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )

            contentUri
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(it) }
        )
    }

    /**
     * Downloads a remote http(s) media [url] (e.g. a Pexels image/video link) into the cache
     * `images/`/`videos/` dir and returns a shareable [FileProvider] content [UriType]. The raw URL
     * is streamed straight to disk — no auth header is attached, since these are public CDN links.
     */
    suspend fun saveRemoteMediaToCache(
        url: String,
        isImage: Boolean
    ): Result<UriType> = withContext(dispatcher) {
        runCatching {
            val file = createMediaFile(isImage = isImage)
            // Without timeouts a stalled download never ends.
            val connection = URL(url).openConnection().apply {
                connectTimeout = DOWNLOAD_TIMEOUT_MILLIS
                readTimeout = DOWNLOAD_TIMEOUT_MILLIS
            }
            connection.getInputStream().use { input ->
                FileOutputStream(file).use { output ->
                    input.copyTo(output)
                }
            }
            Log.d(TAG, "saveRemoteMediaToCache: saved $url to ${file.path}")
            val contentUri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
            UriType(
                uri = contentUri.toString(),
                type = if (isImage) Type.IMAGE_JPG else Type.VIDEO_MP4
            )
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = {
                Log.e(TAG, "saveRemoteMediaToCache: error ${it.message}")
                Result.Error(it)
            }
        )
    }

    /**
     * Writes an in-memory [bitmap] to the cache `images/` dir and returns a shareable
     * [FileProvider] content URI. Unlike [saveToCacheStorage] it needs no source URI — used for
     * bitmaps rendered in-app (e.g. a "share memory as image" card).
     */
    suspend fun saveBitmapToCacheStorage(
        bitmap: Bitmap
    ): Result<Uri> = withContext(dispatcher) {
        runCatching {
            val file = createMediaFile(isImage = true)
            file.outputStream().use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 100, output)
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file
            )
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(it) }
        )
    }

    internal fun getMimeType(
        uri: Uri
    ): String {
        val resolver = context.contentResolver
        return when (uri.scheme) {
            ContentResolver.SCHEME_CONTENT -> {
                resolver.getType(uri)
            }

            ContentResolver.SCHEME_FILE -> {
                val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
                extension?.let { it ->
                    MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
                }
            }

            else -> null
        } ?: throw IllegalArgumentException("Unable to determine mimetype")
    }

    internal fun getExtension(mimeType: String): String {
        return MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(mimeType)
            ?: throw IllegalArgumentException("Unable to determine extension from mimetype")
    }

    internal fun getType(mimeType: String): Type {
        return when (mimeType) {
            "image/jpeg" -> Type.IMAGE_JPG
            "image/jpg" -> Type.IMAGE_JPG
            "image/png" -> Type.IMAGE_PNG
            "video/mp4" -> Type.VIDEO_MP4
            else -> Type.UNKNOWN_TYPE
        }
    }

    internal fun getBitmapSize(bitmap: Bitmap): Int = bitmap.allocationByteCount


    suspend fun uriToBitmap(
        uri: Uri,
        degrees: Float = 0f
    ): Result<Bitmap> = withContext(dispatcher) {
        if (uri == null) throw IllegalArgumentException("Uri is null")

        try {
            val source = if (Build.VERSION.SDK_INT < 28) {
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            } else {
                val source = ImageDecoder.createSource(context.contentResolver, uri)
                ImageDecoder.decodeBitmap(source)
            }

            val normalizedRotation = degrees.normalizeRotation()
            val bitmap = if (normalizedRotation != 0f && source != null) {
                val matrix = Matrix().apply {
                    postRotate(
                        normalizedRotation,
                        source.width / 2f,
                        source.height / 2f

                    )
                }

                val rotated = Bitmap.createBitmap(
                    source,
                    0,
                    0,
                    source.width,
                    source.height,
                    matrix,
                    true
                )
                if (rotated != source) source.recycle()

                rotated

            } else {
                source
            }

            return@withContext Result.Success(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext Result.Error(e)
        }
    }

    suspend fun downloadImageWithBitmap(
        bitmap: Bitmap
    ): Result<String> = withContext(dispatcher) {
        val resolver = context.contentResolver
        val imageCollection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Images.Media.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY
            )
        } else {
            MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        }
        val imageDetails = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "image_${System.currentTimeMillis()}")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.IS_PENDING, 1)
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/Memories")
        }
        val sharedImageUri =
            resolver.insert(imageCollection, imageDetails) ?: return@withContext Result.Error(
                NullPointerException("Destination uri is null")
            )

        try {
            resolver.openOutputStream(sharedImageUri)?.use { output ->
                bitmap.compress(
                    Bitmap.CompressFormat.JPEG,
                    100,
                    output
                )
            }
            imageDetails.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(sharedImageUri, imageDetails, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
            resolver.delete(sharedImageUri, null, null)
            return@withContext Result.Error(e)
        }
        Log.d(TAG, "sharedImageUri:${sharedImageUri} ")

        return@withContext Result.Success("Image Saved Successfully")

    }

    suspend fun downloadVideo(
        uri: Uri
    ): Result<String> = withContext(dispatcher) {
        val resolver = context.contentResolver
        val videoCollection = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            MediaStore.Video.Media.getContentUri(
                MediaStore.VOLUME_EXTERNAL_PRIMARY
            )
        } else {
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        }
        val videoDetails = ContentValues().apply {
            put(MediaStore.Video.Media.DISPLAY_NAME, "video_${System.currentTimeMillis()}")
            put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
            put(MediaStore.Video.Media.IS_PENDING, 1)
            put(MediaStore.Video.Media.RELATIVE_PATH, "DCIM/Memories")
        }
        val sharedVideoUri =
            resolver.insert(videoCollection, videoDetails) ?: return@withContext Result.Error(
                NullPointerException("Destination uri is null")
            )

        try {
            resolver.openOutputStream(sharedVideoUri)?.use { output ->
                resolver.openInputStream(uri)?.use { input ->
                    input.copyTo(output)
                }
            }
            videoDetails.put(MediaStore.Video.Media.IS_PENDING, 0)
            resolver.update(sharedVideoUri, videoDetails, null, null)
        } catch (e: Exception) {
            e.printStackTrace()
            resolver.delete(sharedVideoUri, null, null)
            return@withContext Result.Error(e)
        }
        Log.d(TAG, "sharedVideoUri:${sharedVideoUri} ")

        return@withContext Result.Success("Video Saved Successfully")

    }

        suspend fun saveBitmapToInternalStorage(
            bitmap: Bitmap?,
        ): Result<Uri> =
            withContext(dispatcher) {
                if (bitmap == null) {
                    return@withContext Result.Error(Throwable("Bitmap is Null"))
                }

                val file = createTempFile(context = context)
                try {
                    FileOutputStream(file)?.use { output ->

                        bitmap?.let {
                            it.compress(
                                Bitmap.CompressFormat.JPEG,
                                100,
                                output
                            )
                        }

                    }


                    val uri = Uri.fromFile(file)
                    Log.i(TAG, "internal bitmap uri : ${uri.toString()}")
                    return@withContext Result.Success(uri)
                } catch (e: Exception) {
                    e.printStackTrace()
                    return@withContext Result.Error(e)
                }
            }

    private fun getCollection(): Uri {
        val collection =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                MediaStore.Images.Media.getContentUri(
                    MediaStore.VOLUME_EXTERNAL
                )
            } else {
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI
            }
        return collection
    }


    suspend fun deleteMedia(
        uri: Uri
    ) = withContext(Dispatchers.IO) {
        Log.d(TAG, "deleteMedia: uri to be delete : ${uri.toString()}")
        try {
            val resolver = context.contentResolver
            resolver.delete(uri, null, null)
            Log.d(TAG, "deleteMedia: deleted ")
        } catch (e: Exception) {
            Log.e(TAG, "deleteMedia: Error : ${e.message}")
            e.printStackTrace()
        }
    }

    suspend fun deleteMedias(
        uriList: List<Uri>
    ) = withContext(Dispatchers.IO) {

        uriList.forEach { uri ->
            Log.d(TAG, "deleteMedia: uri to be delete : ${uri.toString()}")
            try {
                val resolver = context.contentResolver
                resolver.delete(uri, null, null)
                Log.d(TAG, "deleteMedia: deleted ")
            } catch (e: Exception) {
                Log.e(TAG, "deleteMedia: Error : ${e.message}")
                e.printStackTrace()
            }
        }

    }

    suspend fun deleteInternalMedia(
        uriList: List<Uri>
    ): Result<String> = withContext(dispatcher) {
        runCatching {
            uriList.forEach { uri ->
                uri.path?.let { path ->
                    val file = File(path)
                    if (file.exists()) file.delete()
                }
            }
            "Media Deleted Successfully"
        }.fold(
            onSuccess = { Result.Success(it) },
            onFailure = { Result.Error(it) }
        )
    }


    /** Deletes one saved photo or video. Returns false if the file is still there. */
    suspend fun deleteInternalFile(uri: Uri): Boolean = withContext(dispatcher) {
        val file = uri.path?.let { File(it) } ?: return@withContext true
        file.delete() || !file.exists()
    }

    /** Length of the video in milliseconds, or null if it can't be read. */
    suspend fun getVideoDuration(uri: Uri): Long? = withContext(dispatcher) {
        runCatching {
            MediaMetadataRetriever().use { retriever ->
                retriever.setDataSource(context, uri)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLong()
            }
        }.getOrNull()
    }

    /** Total bytes of the saved photos and videos; a missing file counts as 0. */
    suspend fun getInternalFilesSize(uriList: List<Uri>): Long = withContext(dispatcher) {
        uriList.sumOf { uri -> uri.path?.let { File(it).length() } ?: 0L }
    }

    @RequiresApi(Build.VERSION_CODES.Q)
    suspend fun getMediaThumbnail(
        uri: Uri,
        size: Size
    ): Result<Bitmap> = withContext(Dispatchers.IO) {
        try {
            val bitmap = context.contentResolver.loadThumbnail(
                uri, size, null
            )

            return@withContext Result.Success(bitmap)
        } catch (e: Exception) {
            e.printStackTrace()
            return@withContext Result.Error(e)
        }

    }


    @RequiresApi(Build.VERSION_CODES.TIRAMISU)
    suspend fun applyFilter(
        uri: Uri,
        shaderCode: String,
        rotationDegrees: Float = 0f
    ): Bitmap? = withContext(dispatcher) {
        try {
            val source = ImageDecoder.decodeBitmap(
                ImageDecoder.createSource(context.contentResolver, uri)
            )

            // Convert to software bitmap for shader processing
            var bitmap = source.copy(Bitmap.Config.ARGB_8888, true)
            if (bitmap != source) source.recycle()

            val normalizedRotation = rotationDegrees.normalizeRotation()
            if (normalizedRotation != 0f && bitmap != null) {
                val matrix = Matrix().apply {
                    postRotate(normalizedRotation, bitmap.width / 2f, bitmap.height / 2f)
                }
                val rotatedBitmap = Bitmap.createBitmap(
                    bitmap,
                    0, 0,
                    bitmap.width, bitmap.height,
                    matrix,
                    true
                )
                if (rotatedBitmap != bitmap) {
                    bitmap.recycle()
                    bitmap = rotatedBitmap
                }
            }

            if (bitmap == null) return@withContext null


            val runtimeShader = RuntimeShader(shaderCode.trimIndent())
            bitmap?.let {
                runtimeShader.setInputShader(
                    "inputShader",
                    BitmapShader(bitmap, Shader.TileMode.CLAMP, Shader.TileMode.CLAMP)
                )
            }
            // Adjustment shaders (e.g. vignette) declare a `resolution` uniform that must be set.
            if (shaderCode.contains("resolution")) {
                runtimeShader.setFloatUniform(
                    "resolution",
                    source.width.toFloat(),
                    source.height.toFloat()
                )
            }

//            val output = if(bitmap != null){
//                Bitmap.createBitmap(
//                    bitmap.width,
//                    bitmap.height,
//                    Bitmap.Config.ARGB_8888
//                )
//            }else{
//                null
//            }

//            output?.let{
//                Canvas(output!!)
//                    .drawRect(0f,0f,it.width.toFloat(),it.height.toFloat(), Paint().apply { shader = runtimeShader })
//                // Convert Picture to Bitma
//            }

            val paint = Paint().apply { shader = runtimeShader }

            // Use Picture for hardware accelerated recording
            val picture = Picture()
            val canvas = picture.beginRecording(source.width, source.height)
            canvas.drawRect(0f, 0f, source.width.toFloat(), source.height.toFloat(), paint)
            picture.endRecording()

            // Convert Picture to Bitmap
            val output = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                Bitmap.createBitmap(picture)
            } else {
                val bitmap =
                    Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
                Canvas(bitmap).drawPicture(picture)
                bitmap
            }

            bitmap?.recycle()
            output
        } catch (e: Exception) {
            Log.e(TAG, "applyFilter: error ${e}")
            e.printStackTrace()
            null

        }

    }


    fun Float.normalizeRotation(): Float {
        val normalized = this % 360f
        return if (normalized < 0) normalized + 360f else normalized
    }


    suspend fun generateShareableUri(isImage: Boolean? = true,uri : Uri? = null): Uri? = withContext(
        Dispatchers.IO) {

        if(uri != null){
            return@withContext generateSharableUri(uri)
        }

        if(isImage == null) return@withContext null

        val dirName = if (isImage) "images" else "videos"
        val prefix = if (isImage) "IMG_" else "VID_"
        val extension = if (isImage) "jpg" else "mp4"
        val baseDir = context.cacheDir
        val targetDir = File(baseDir, dirName).apply {
            if (!exists()) {
                mkdirs()
            }

        }
        val file = File(
            targetDir,
            "$prefix${System.currentTimeMillis()}.$extension"
        )

        return@withContext FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun generateSharableUri(uri : Uri) : Uri?{
        val path = uri.path ?: return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            File(path)
        )
    }


    fun createMediaFile(
        isImage: Boolean = true,
        baseDir: File = context.cacheDir
    ): File {
        val dirName = if (isImage) "images" else "videos"
        val prefix = if (isImage) "IMG_" else "VID_"
        val extension = if (isImage) "jpg" else "mp4"

        val targetDir = File(baseDir, dirName).apply {
            if (!exists()) mkdirs()
        }

        return File(targetDir, "$prefix${System.currentTimeMillis()}.$extension")
    }


}