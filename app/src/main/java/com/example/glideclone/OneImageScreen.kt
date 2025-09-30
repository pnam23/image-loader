package com.example.glideclone

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.imageloader.core.ImageLoader
import com.example.imageloader.request.ImageRequest
import com.example.imageloader.transformation.CircleCropTransformation
import com.example.imageloader.transformation.RoundedCornersTransformation
import kotlinx.coroutines.launch

@Composable
fun OneImage() {
    val context = LocalContext.current
    val ImageLoader = remember {
        ImageLoader.Builder(context)
            .memoryCacheSize(16 * 1024) // 16MB memory cache
            .diskCacheSize(100 * 1024 * 1024) // 100MB disk cache
            .build()
    }
    val imageUrl = "https://c.files.bbci.co.uk/ff90/live/7c1ed5e0-5e22-11f0-bbf2-09f80948283f.png"
    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    val coroutineScope = rememberCoroutineScope()
    var loadTime by remember { mutableStateOf<Long?>(null) }
    var dataSource by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap!!.asImageBitmap(),
                contentDescription = "Loaded image",
                modifier = Modifier.size(200.dp)
            )
        } else {
            Image(
                painter = androidx.compose.ui.res.painterResource(android.R.drawable.ic_menu_gallery),
                contentDescription = "Placeholder",
                modifier = Modifier.size(200.dp)
            )
        }

        Button(
            onClick = {
                coroutineScope.launch {
                    val startTime = System.currentTimeMillis()
                    val request = ImageRequest.Builder(imageUrl)
                        .onResult { bmp ->
                            bitmap = bmp
                            val endTime = System.currentTimeMillis()
                            loadTime = endTime - startTime
                        }
                        .placeholder(android.R.drawable.ic_menu_gallery)
//                        .addTransformation(RoundedCornersTransformation(32f))
//                        .addTransformation(CircleCropTransformation())
                        .build()
                    ImageLoader.load(request)
                }
            },
            modifier = Modifier.padding(top = 16.dp)
        ) {
            Text("Load Image")
        }

        loadTime?.let {
            Text("Load time: ${it}ms ", modifier = Modifier.padding(top = 8.dp))
        }

        dataSource?.let {
            Text("From: $it", modifier = Modifier.padding(top = 8.dp))
        }
    }
}