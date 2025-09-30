package com.example.imageloader.core


import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalContext
import com.example.imageloader.cache.CacheRepository
import com.example.imageloader.cache.Config
import com.example.imageloader.cache.DiskCache
import com.example.imageloader.cache.MemoryCache
import com.example.imageloader.request.ImageRequest
import com.example.imageloader.transformation.Transformation
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayInputStream
import java.io.IOException

class ImageLoader private constructor(context: Context, config: Config) {
    companion object {
        @Volatile
        private var instance: ImageLoader? = null

        fun getInstance(context: Context, config: Config = Config()): ImageLoader {
            return instance ?: synchronized(this) {
                instance ?: ImageLoader(context.applicationContext, config).also { instance = it }
            }
        }
    }

    private val cacheRepository = CacheRepository(
        memoryCache = MemoryCache(config.memoryCacheSize),
        diskCache = DiskCache(context, config.diskCacheSize)
    )
    private val okHttpClient = OkHttpClient()
    private val tasks = mutableMapOf<String, Job>()
    private val coroutineScope = CoroutineScope(Dispatchers.Main)

    fun load(request: ImageRequest) {
        val url = request.url
        val cachedBitmap = cacheRepository.get(url)

        if (cachedBitmap != null) {
            applyTransformationsAndSet(request, cachedBitmap)
            return
        }

        request.placeholderResId?.let { resId ->
            request.imageView?.setImageResource(resId)
        }

        val job = coroutineScope.launch {
            try {
                val bitmap = downloadBitmap(url, request.reqWidth, request.reqHeight) ?: run {
                    request.onResult?.invoke(null)
                    return@launch
                }
                val transformed = applyTransformations(bitmap, request.transformations)
                cacheRepository.put(url, transformed)
                withContext(Dispatchers.Main) {
                    request.imageView?.setImageBitmap(transformed)
                    request.onResult?.invoke(transformed)
                }
            } catch (e: Exception) {
                Log.d("ImageLoader", "Error loading image from $url: ${e.message}")
                withContext(Dispatchers.Main) {
                    request.onResult?.invoke(null)
                }
            }
        }
        tasks[url] = job
    }

//    private suspend fun downloadBitmap(
//        urlString: String, reqWidth: Int? = null,
//        reqHeight: Int? = null,
//    ): Bitmap? = withContext(Dispatchers.IO) {
//        val request = Request.Builder()
//            .url(urlString)
//            .build()
//        val startTime = System.currentTimeMillis()
//        val response = okHttpClient.newCall(request).execute()
//        if (response.isSuccessful) {
//            response.body?.byteStream()?.use { inputStream ->
//                // Lấy kích thước ảnh gốc
//                val options = BitmapFactory.Options().apply {
//                    inJustDecodeBounds = true
//                    BitmapFactory.decodeStream(inputStream, null, this)
//                    if (!inputStream.markSupported()) {
//                        throw IOException("InputStream does not support mark/reset") as Throwable
//                    }
//                    inputStream.reset()
//                }
//
//                // Tính toán inSampleSize tối ưu
//                val sampleSize = if (reqWidth != null && reqHeight != null) {
//                    calculateInSampleSize(options.outWidth, options.outHeight, reqWidth, reqHeight)
//                } else {
//                    1 // Không downsampling nếu không có kích thước yêu cầu
//                }
//
//                // Decode ảnh với downsampling
//                val decodeOptions = BitmapFactory.Options().apply {
//                    inSampleSize = sampleSize
//                    inPreferredConfig = Bitmap.Config.RGB_565 // Tiết kiệm bộ nhớ
//                }
//
//
//                val bitmap = BitmapFactory.decodeStream(inputStream, null, decodeOptions)
//                val endTime = System.currentTimeMillis()
//                Log.d(
//                    "Cache",
//                    "Download for: $urlString, time: ${endTime - startTime}ms, " +
//                            "sampleSize: $sampleSize, size: ${options.outWidth}x${options.outHeight}"
//                )
//                bitmap
//            }
//        } else {
//            null
//        }
//    }

    private suspend fun downloadBitmap(
        urlString: String, reqWidth: Int? = null, reqHeight: Int? = null,
    ): Bitmap? = withContext(Dispatchers.IO) {
        val request = Request.Builder().url(urlString)
            .header("User-Agent", "Mozilla/5.0")
            .build()
        val startTime = System.currentTimeMillis()
        val response = okHttpClient.newCall(request).execute()
        if (response.isSuccessful) {
            response.body?.bytes()?.let { imageBytes ->
                // First decode bounds
                val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeStream(ByteArrayInputStream(imageBytes), null, options)

                val sampleSize = calculateInSampleSize(
                    width = options.outWidth,
                    height = options.outHeight,
                    reqWidth = reqWidth ?: 1000,
                    reqHeight = reqHeight ?: 1000
                )

                // Decode actual bitmap
                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sampleSize
                    inPreferredConfig = Bitmap.Config.RGB_565
                }
                val bitmap = BitmapFactory.decodeStream(
                    ByteArrayInputStream(imageBytes),
                    null,
                    decodeOptions
                )
                val endTime = System.currentTimeMillis()
                Log.d(
                    "Cache",
                    "Download for: $urlString, time: ${endTime - startTime}ms, sampleSize: $sampleSize, size: ${options.outWidth}x${options.outHeight}"
                )
                bitmap
            }
        } else {
            null
        }
    }

    private fun calculateInSampleSize2(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        // Tính tỷ lệ để kích thước sau downsampling gần với yêu cầu mà không nhỏ hơn
        var inSampleSize = 1
        if (width > reqWidth || height > reqHeight) {
            val widthRatio = width.toFloat() / reqWidth
            val heightRatio = height.toFloat() / reqHeight
            // Chọn tỷ lệ nhỏ hơn để đảm bảo ảnh không bị nhỏ quá
            inSampleSize = (minOf(widthRatio, heightRatio)).toInt().coerceAtLeast(1)
            // Chỉ lấy lũy thừa của 2 (BitmapFactory chỉ hỗ trợ 1, 2, 4, 8,...)
            var powerOfTwo = 1
            while (powerOfTwo < inSampleSize) {
                powerOfTwo *= 2
            }
            inSampleSize = powerOfTwo
        }
        return inSampleSize
    }

   private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        // Raw height and width of image
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {

            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2

            // Calculate the largest inSampleSize value that is a power of 2 and keeps both
            // height and width larger than the requested height and width.
            while (halfHeight / inSampleSize >= reqHeight && halfWidth / inSampleSize >= reqWidth) {
                inSampleSize *= 2
            }
        }

        return inSampleSize
    }

    private fun applyTransformations(
        bitmap: Bitmap,
        transformations: List<Transformation>,
    ): Bitmap {
        if (transformations.isEmpty()) {
            return bitmap
        }

        var result = bitmap
        transformations.forEach { trans ->
            result = trans.transform(result)
        }
        return result
    }

    private fun applyTransformationsAndSet(request: ImageRequest, bitmap: Bitmap) {
        val transformed = applyTransformations(bitmap, request.transformations)
        request.imageView?.setImageBitmap(transformed)
        request.onResult?.invoke(transformed)
    }

    fun cancel(url: String) {
        tasks[url]?.cancel()
        tasks.remove(url)
    }

    fun cancelAll() {
        tasks.values.forEach { it.cancel() }
        tasks.clear()
    }

    fun clearCache() {
        cacheRepository.clear()
    }

    class Builder(private val context: Context) {
        private var memoryCacheSize: Int = Config().memoryCacheSize
        private var diskCacheSize: Long = Config().diskCacheSize

        fun memoryCacheSize(sizeKb: Int) = apply { memoryCacheSize = sizeKb }
        fun diskCacheSize(sizeBytes: Long) = apply { diskCacheSize = sizeBytes }

        fun build(): ImageLoader {
            val config = Config(memoryCacheSize, diskCacheSize)
            return getInstance(context, config)
        }
    }
}

sealed class ImageState {
    object Loading : ImageState()
    object Success : ImageState()
    object Error : ImageState()
}


@Composable
fun NamImage(
    model: String,
    modifier: Modifier = Modifier,
    placeholder: Painter? = null,
    error: Painter? = null,
    transformations: List<Transformation> = emptyList(),
    contentDescription: String? = null,
    reqWidth: Int? = null,
    reqHeight: Int? = null,
) {
    val context = LocalContext.current
    val imageLoader = remember { ImageLoader.getInstance(context) }
    val bitmapState = remember { mutableStateOf<ImageBitmap?>(null) }
    val state = remember { mutableStateOf<ImageState>(ImageState.Loading) }

    LaunchedEffect(model) {
        imageLoader.load(
            ImageRequest(
                url = model,
                placeholderPainter = placeholder,
                errorPainter = error,
                transformations = transformations,
                reqWidth = reqWidth,
                reqHeight = reqHeight,
                onResult = { bitmap ->
                    if (bitmap != null) {
                        bitmapState.value = bitmap.asImageBitmap()
                        state.value = ImageState.Success
                    } else {
                        state.value = ImageState.Error
                    }
                }
            )
        )
    }

    when (state.value) {
        is ImageState.Loading -> placeholder?.let {
            Image(
                painter = it,
                contentDescription = "Loading",
                modifier = modifier
            )
        }

        is ImageState.Success -> bitmapState.value?.let {
            Image(
                bitmap = it,
                contentDescription = contentDescription,
                modifier = modifier
            )
        }

        is ImageState.Error -> error?.let {
            Image(
                painter = it,
                contentDescription = "Error",
                modifier = modifier
            )
        }
    }
}