package com.example.imageloader.transformation

import android.graphics.Bitmap

interface Transformation {
    fun transform(bitmap: Bitmap): Bitmap
}