package com.example.glideclone

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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

//class MainActivity : ComponentActivity() {
//    private lateinit var imageLoader: ImageLoader
//    private val imageUrl = "https://i1.sndcdn.com/avatars-JUvAAPvAA86fmbVE-SH0i6g-t240x240.jpg"
//
//    override fun onCreate(savedInstanceState: Bundle?) {
//        super.onCreate(savedInstanceState)
//        setContentView(R.layout.activity_main)
//
//        imageLoader = ImageLoader.Builder(this)
//            .memoryCacheSize(16 * 1024) // 16MB memory cache
//            .diskCacheSize(100 * 1024 * 1024) // 100MB disk cache
//            .build()
//
//        // Tìm các view
//        val imageView = findViewById<ImageView>(R.id.imageView)
//        val loadButton = findViewById<Button>(R.id.loadButton)
//        val cancelButton = findViewById<Button>(R.id.cancelButton)
//        val clearCacheButton = findViewById<Button>(R.id.clearCacheButton)
//
//        // Xử lý nút Load Image
//        loadButton.setOnClickListener {
//            val request = ImageRequest.Builder(imageUrl, imageView)
//                .placeholder(android.R.drawable.ic_menu_gallery)
//                .addTransformation(RoundedCornersTransformation(16f))
//                .addTransformation(CircleCropTransformation())
//                .build()
//            imageLoader.load(request)
//        }
//
//        // Xử lý nút Cancel
//        cancelButton.setOnClickListener {
//            imageLoader.cancel(imageUrl)
//        }
//
//        // Xử lý nút Clear Cache
//        clearCacheButton.setOnClickListener {
//            imageLoader.clearCache()
//            imageView.setImageDrawable(null) // Xóa ảnh hiển thị
//        }
//    }
//
//    override fun onDestroy() {
//        super.onDestroy()
//        imageLoader.cancelAll() // Hủy tất cả request khi Activity bị hủy
//    }
//}


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                MainScreen()
            }
        }
    }
}

@Composable
fun MainScreen() {
    var selectedScreen by remember { mutableStateOf("list") }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
//            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
//            Button(onClick = { selectedScreen = "list" }) {
//                Text("List Images")
//            }
//            Button(onClick = { selectedScreen = "one" }) {
//                Text("One Image")
//            }
            Button(onClick = { selectedScreen = "glide" }) {
                Text("Glide Image")
            }
            Button(onClick = { selectedScreen = "nam" }) {
                Text("Nam Image")
            }
        }
        when (selectedScreen) {
            "list" -> ListImages()
            "one" -> OneImage()
            "glide" -> GlideImageCl()
            "nam" -> NamImageDemo()
        }
    }
}



