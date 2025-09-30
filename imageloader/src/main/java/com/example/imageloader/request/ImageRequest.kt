package com.example.imageloader.request


import android.graphics.Bitmap
import android.widget.ImageView
import androidx.compose.ui.graphics.painter.Painter
import com.example.imageloader.transformation.Transformation

class ImageRequest(
    val url: String,
    val imageView: ImageView? = null,
    val onResult: ((Bitmap?) -> Unit)? = null,
    val placeholderResId: Int? = null,
    val placeholderPainter: Painter? = null,
    val errorPainter: Painter? = null,
    val transformations: List<Transformation> = emptyList(),
    val reqWidth: Int? = null,
    val reqHeight: Int? = null
) {
    class Builder(private val url: String) {
        private var imageView: ImageView? = null
        private var onResult: ((Bitmap?) -> Unit)? = null
        private var placeholderResId: Int? = null
        private var placeholderPainter: Painter? = null
        private var errorPainter: Painter? = null
        private val transformations = mutableListOf<Transformation>()
        private var reqWidth: Int? = null
        private var reqHeight: Int? = null

        fun target(imageView: ImageView) = apply { this.imageView = imageView }
        fun onResult(callback: (Bitmap?) -> Unit) = apply { this.onResult = callback }
        fun placeholder(resId: Int) = apply { this.placeholderResId = resId }
        fun placeholder(painter: Painter?) = apply { this.placeholderPainter = painter }
        fun error(painter: Painter?) = apply { this.errorPainter = painter }
        fun addTransformation(trans: Transformation) = apply { transformations.add(trans) }
        fun size(width: Int, height: Int) = apply {
            this.reqWidth = width
            this.reqHeight = height
        }

        fun build(): ImageRequest = ImageRequest(
            url = url,
            imageView = imageView,
            onResult = onResult,
            placeholderResId = placeholderResId,
            placeholderPainter = placeholderPainter,
            errorPainter = errorPainter,
            transformations = transformations,
            reqWidth = reqWidth,
            reqHeight = reqHeight
        )
    }
}