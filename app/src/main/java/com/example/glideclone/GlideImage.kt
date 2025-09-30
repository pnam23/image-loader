package com.example.glideclone

import android.graphics.drawable.Drawable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bumptech.glide.integration.compose.ExperimentalGlideComposeApi
import com.bumptech.glide.integration.compose.GlideImage
import com.bumptech.glide.integration.compose.placeholder
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.target.Target

@OptIn(ExperimentalGlideComposeApi::class)
@Composable
fun GlideImageCl(modifier: Modifier = Modifier) {
    val imageUrl = "https://svs.gsfc.nasa.gov/vis/a020000/a020200/a020255/frames/3840x2160_16x9_60p/Shot48/Shot48Frames/Shot48.00001.png"
    var loadTime by remember { mutableStateOf<Long?>(null) }
    var loadFrom by remember { mutableStateOf<DataSource?>(null) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(20.dp)
    ) {
        GlideImage(
            model = imageUrl,
            contentDescription = "Glide Image",
            loading = placeholder(android.R.drawable.ic_menu_gallery),
            failure = placeholder(R.drawable.ic_error),
            requestBuilderTransform = { requestBuilder ->
                val startTime = System.currentTimeMillis()
                requestBuilder
                    .placeholder(R.drawable.ic_loading) // Ảnh placeholder khi đang load
                    .error(R.drawable.ic_error) // Ảnh hiển thị khi lỗi
                    .circleCrop() // Cắt ảnh theo kiểu centerCrop
                    .listener(object :
                        com.bumptech.glide.request.RequestListener<android.graphics.drawable.Drawable> {

                        override fun onLoadFailed(
                            e: GlideException?,
                            model: Any?,
                            target: Target<Drawable?>,
                            isFirstResource: Boolean,
                        ): Boolean {
                            loadTime = System.currentTimeMillis() - startTime
                            return false // Để Glide xử lý lỗi hiển thị ảnh lỗi
                        }

                        override fun onResourceReady(
                            resource: Drawable,
                            model: Any,
                            target: Target<Drawable?>?,
                            dataSource: DataSource,
                            isFirstResource: Boolean,
                        ): Boolean {
                            loadTime = System.currentTimeMillis() - startTime
                            loadFrom = dataSource
                            return false // Để Glide hiển thị ảnh như bình thường
                        }
                    })
            },
            modifier = modifier.size(300.dp)
        )

        loadTime?.let {
            androidx.compose.material3.Text(text = "Load time: $it ms", modifier = Modifier.padding(top = 16.dp))
        }

        loadFrom?.let {
            androidx.compose.material3.Text(text = "Load from: $it", modifier = Modifier.padding(top = 8.dp))
        }

    }
}