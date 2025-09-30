package com.example.glideclone

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.imageloader.core.ImageLoader
import com.example.imageloader.request.ImageRequest
import com.example.imageloader.transformation.CircleCropTransformation
import com.example.imageloader.transformation.RoundedCornersTransformation

@Composable
fun ListImages() {
    val context = LocalContext.current
    val photon = remember {
        ImageLoader.Builder(context)
            .memoryCacheSize(16 * 1024) // 16MB memory cache
            .diskCacheSize(100 * 1024 * 1024) // 100MB disk cache
            .build()
    }
    // Danh sách trạng thái cho 100 ảnh
    val imageStates = remember { mutableStateMapOf<Int, android.graphics.Bitmap?>() }
    val imageUrls = List(100) { "https://picsum.photos/id/${it + 1}/200" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("100 images")
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(imageUrls.size) { index ->
                val bitmap = imageStates[index]
                if (bitmap != null) {
                    Image(
                        bitmap = bitmap.asImageBitmap(),
                        contentDescription = "Image $index",
                        modifier = Modifier
                            .size(120.dp)
                            .aspectRatio(1f)
                    )
                } else {
                    Image(
                        painter = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery),
                        contentDescription = "Placeholder",
                        modifier = Modifier
                            .size(120.dp)
                            .aspectRatio(1f)
                    )
                }


                LaunchedEffect(index) {
                    val request = ImageRequest.Builder(imageUrls[index])
                        .onResult { bmp -> imageStates[index] = bmp }
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .apply {
                            if (index % 3 == 0) {
                                addTransformation(RoundedCornersTransformation(16f))
                            } else if (index % 5 == 0) {
                                addTransformation(CircleCropTransformation())
                            }
                        }
                        .build()
                    photon.load(request)
                }
            }
        }
    }
}